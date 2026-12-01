package net.ltxprogrammer.changed.block;

import java.util.Optional;
import net.ltxprogrammer.changed.block.entity.DroppedSyringeBlockEntity;
import net.ltxprogrammer.changed.entity.TransfurCause;
import net.ltxprogrammer.changed.entity.TransfurContext;
import net.ltxprogrammer.changed.entity.ai.LatexAssimilationDecision;
import net.ltxprogrammer.changed.init.ChangedBlockEntities;
import net.ltxprogrammer.changed.process.ProcessTransfur;
import net.ltxprogrammer.changed.util.LevelUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

public class DroppedSyringe extends Block implements EntityBlock, SimpleWaterloggedBlock {
   public static final IntegerProperty ROTATION = BlockStateProperties.ROTATION_16;
   public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
   protected static final VoxelShape SHAPE = Block.box(3.0, 0.0, 3.0, 13.0, 2.0, 13.0);

   public DroppedSyringe() {
      super(Properties.of().sound(SoundType.CANDLE).instabreak());
      this.registerDefaultState(this.stateDefinition.any().setValue(ROTATION, 0).setValue(WATERLOGGED, false));
   }

   protected LatexAssimilationDecision<?> makeAssimilationDecision(DroppedSyringeBlockEntity blockEntity, LivingEntity target) {
      return LatexAssimilationDecision.fromBlockOrItem(blockEntity.getVariant(), TransfurContext.hazard(TransfurCause.LATEX_SYRINGE_FLOOR), 6.0F);
   }

   @Override
   public void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
      if (!level.isClientSide && entity instanceof LivingEntity livingEntity && LevelUtil.isTouchingBlockCollision(level, pos, state, livingEntity)) {
         level.getBlockEntity(pos, (BlockEntityType<DroppedSyringeBlockEntity>)ChangedBlockEntities.DROPPED_SYRINGE.get()).ifPresent(droppedSyringeBlockEntity -> {
            if (ProcessTransfur.progressTransfur(livingEntity, this.makeAssimilationDecision(droppedSyringeBlockEntity, livingEntity))) {
               level.removeBlock(pos, false);
            }
         });
      }
   }

   @Override
   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      builder.add(ROTATION, WATERLOGGED);
   }

   @Override
   public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
      return SHAPE;
   }

   @Override
   public void neighborChanged(BlockState blockState, Level level, BlockPos pos, Block source, BlockPos sourcePos, boolean simulate) {
      super.neighborChanged(blockState, level, pos, source, sourcePos, simulate);
      if (!blockState.canSurvive(level, pos)) {
         BlockEntity blockentity = blockState.hasBlockEntity() ? level.getBlockEntity(pos) : null;
         dropResources(blockState, level, pos, blockentity);
         level.getBlockEntity(pos, (BlockEntityType<DroppedSyringeBlockEntity>)ChangedBlockEntities.DROPPED_SYRINGE.get()).ifPresent(droppedSyringeBlockEntity -> {
            popResource(level, pos, droppedSyringeBlockEntity.getSyringe());
            level.removeBlock(pos, false);
         });
      }
   }

   @Override
   public boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
      return level.getBlockState(pos.below()).isFaceSturdy(level, pos.below(), Direction.UP);
   }

   @Override
   public VoxelShape getOcclusionShape(BlockState state, BlockGetter level, BlockPos pos) {
      return Shapes.empty();
   }

   @Override
   public RenderShape getRenderShape(BlockState state) {
      return super.getRenderShape(state);
   }

   @Override
   public boolean onDestroyedByPlayer(BlockState state, Level level, BlockPos pos, Player player, boolean willHarvest, FluidState fluid) {
      if (!player.isCreative()) {
         level.getBlockEntity(pos, (BlockEntityType<DroppedSyringeBlockEntity>)ChangedBlockEntities.DROPPED_SYRINGE.get())
            .ifPresent(droppedSyringeBlockEntity -> popResource(level, pos, droppedSyringeBlockEntity.getSyringe()));
      }

      return super.onDestroyedByPlayer(state, level, pos, player, willHarvest, fluid);
   }

   @Override
   public PushReaction getPistonPushReaction(BlockState state) {
      return PushReaction.DESTROY;
   }

   @Nullable
   @Override
   public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
      return new DroppedSyringeBlockEntity(pos, state);
   }

   @Override
   public BlockState getStateForPlacement(BlockPlaceContext context) {
      return this.defaultBlockState().setValue(ROTATION, Mth.floor((double)(context.getRotation() * 16.0F / 360.0F) + 0.5) & 15);
   }

   @Override
   public BlockState rotate(BlockState state, Rotation rotation) {
      return state.setValue(ROTATION, rotation.rotate(state.getValue(ROTATION), 16));
   }

   @Override
   public BlockState mirror(BlockState state, Mirror mirror) {
      return state.setValue(ROTATION, mirror.mirror(state.getValue(ROTATION), 16));
   }

   @Override
   public FluidState getFluidState(BlockState state) {
      return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
   }

   @Override
   public BlockState updateShape(BlockState state, Direction direction, BlockState otherState, LevelAccessor level, BlockPos pos, BlockPos otherPos) {
      if (state.getValue(WATERLOGGED)) {
         level.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
      }

      return super.updateShape(state, direction, otherState, level, pos, otherPos);
   }

   @Override
   public ItemStack getCloneItemStack(BlockState state, HitResult target, LevelReader level, BlockPos pos, Player player) {
      Optional<DroppedSyringeBlockEntity> blockEntity = level.getBlockEntity(pos, (BlockEntityType<DroppedSyringeBlockEntity>)ChangedBlockEntities.DROPPED_SYRINGE.get());
      return blockEntity.isPresent() ? blockEntity.get().getSyringe() : super.getCloneItemStack(state, target, level, pos, player);
   }
}

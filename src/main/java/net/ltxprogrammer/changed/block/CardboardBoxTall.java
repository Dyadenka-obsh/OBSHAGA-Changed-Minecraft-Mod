package net.ltxprogrammer.changed.block;

import javax.annotation.Nullable;
import net.ltxprogrammer.changed.block.entity.CardboardBoxTallBlockEntity;
import net.ltxprogrammer.changed.init.ChangedBlockEntities;
import net.ltxprogrammer.changed.init.ChangedBlocks;
import net.ltxprogrammer.changed.init.ChangedSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.NotNull;

public class CardboardBoxTall extends AbstractCustomShapeTallEntityBlock implements SeatableBlock, SimpleWaterloggedBlock {
   public static BooleanProperty OPEN = BlockStateProperties.OPEN;
   public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
   private static final Vec3 SIT_OFFSET = Vec3.ZERO;

   public CardboardBoxTall() {
      super(Properties.of().strength(1.0F).isSuffocating(ChangedBlocks::never).isViewBlocking(ChangedBlocks::never).sound(SoundType.SCAFFOLDING));
      this.registerDefaultState(
         (BlockState)((BlockState)((BlockState)((BlockState)this.stateDefinition.any()).setValue(HALF, DoubleBlockHalf.LOWER)).setValue(WATERLOGGED, false))
            .setValue(OPEN, false)
      );
   }

   protected BlockEntity getBlockEntityForBlock(BlockGetter level, BlockPos pos, BlockState state) {
      if (((DoubleBlockHalf)state.getValue(HALF)).equals(DoubleBlockHalf.LOWER)) {
         pos = pos.above();
      }

      return level.getBlockEntity(pos);
   }

   @Override
   protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult result) {
      if (this.getBlockEntityForBlock(level, pos, state) instanceof CardboardBoxTallBlockEntity blockEntity) {
         return blockEntity.hideEntity(player) ? InteractionResult.sidedSuccess(level.isClientSide) : InteractionResult.FAIL;
      } else {
         return InteractionResult.FAIL;
      }
   }

   public boolean onDestroyedByPlayer(BlockState state, Level level, BlockPos pos, Player player, boolean willHarvest, FluidState fluid) {
      if (this.getBlockEntityForBlock(level, pos, state) instanceof CardboardBoxTallBlockEntity blockEntity && blockEntity.getSeatedEntity() == player) {
         return false;
      }

      return super.onDestroyedByPlayer(state, level, pos, player, willHarvest, fluid);
   }

   public boolean canEntityDestroy(BlockState state, BlockGetter level, BlockPos pos, Entity entity) {
      if (this.getBlockEntityForBlock(level, pos, state) instanceof CardboardBoxTallBlockEntity blockEntity && blockEntity.getSeatedEntity() == entity) {
         return false;
      }

      return super.canEntityDestroy(state, level, pos, entity);
   }

   public PushReaction getPistonPushReaction(BlockState p_52814_) {
      return PushReaction.DESTROY;
   }

   @Override
   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      super.createBlockStateDefinition(builder);
      builder.add(new Property[]{OPEN, WATERLOGGED});
   }

   @Override
   protected BlockState updateShape(BlockState state, Direction direction, BlockState dState, LevelAccessor level, BlockPos pos, BlockPos otherPos) {
      if ((Boolean)state.getValue(WATERLOGGED)) {
         level.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
      }

      if (!this.isDoubleBlock(state)) {
         return state;
      } else {
         DoubleBlockHalf half = (DoubleBlockHalf)state.getValue(HALF);
         return direction.getAxis() == Axis.Y
                  && half == DoubleBlockHalf.LOWER == (direction == Direction.UP)
                  && (dState.getBlock() != this || dState.getValue(HALF) == half)
               || half == DoubleBlockHalf.LOWER && direction == Direction.DOWN && !state.canSurvive(level, pos)
            ? Blocks.AIR.defaultBlockState()
            : state;
      }
   }

   private boolean isDoubleBlock(BlockState state) {
      return state.hasProperty(HALF);
   }

   @Nullable
   @Override
   public BlockState getStateForPlacement(BlockPlaceContext context) {
      Level level = context.getLevel();
      BlockPos pos = context.getClickedPos();
      FluidState fluidState = level.getFluidState(pos);
      return pos.getY() < level.getHeight() - 1 && level.getBlockState(pos.above()).canBeReplaced(context)
         ? (BlockState)((BlockState)this.defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite()))
            .setValue(WATERLOGGED, fluidState.getType() == Fluids.WATER)
         : null;
   }

   public FluidState getFluidState(BlockState state) {
      return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
   }

   @Override
   public boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
      if (!this.isDoubleBlock(state)) {
         return true;
      } else if (state.getValue(HALF) == DoubleBlockHalf.LOWER) {
         return true;
      } else {
         BlockState below = level.getBlockState(pos.below());
         return below.getBlock() == this && below.getValue(HALF) == DoubleBlockHalf.LOWER;
      }
   }

   @Override
   public VoxelShape getInteractionShape(BlockState p_60547_, BlockGetter p_60548_, BlockPos p_60549_) {
      return p_60547_.getValue(HALF) == DoubleBlockHalf.LOWER
         ? Block.box(2.0, 0.0, 2.0, 14.0, 24.0, 14.0)
         : Block.box(2.0, -16.0, 2.0, 14.0, 8.0, 14.0);
   }

   @Nullable
   public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
      return new CardboardBoxTallBlockEntity(pos, state);
   }

   @Override
   public boolean stateHasBlockEntity(BlockState blockState) {
      return ((DoubleBlockHalf)blockState.getValue(HALF)).equals(DoubleBlockHalf.UPPER);
   }

   @Nullable
   public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
      return ((DoubleBlockHalf)state.getValue(HALF)).equals(DoubleBlockHalf.LOWER)
         ? null
         : createTickerHelper(type, (BlockEntityType)ChangedBlockEntities.CARDBOARD_BOX_TALL.get(), CardboardBoxTallBlockEntity::tick);
   }

   @Override
   public Vec3 getSitOffset(BlockGetter level, BlockState state, BlockPos pos) {
      return SIT_OFFSET;
   }

   @Override
   public void onEnterSeat(BlockGetter level, BlockState state, BlockPos pos, @NotNull Entity entity) {
      SeatableBlock.super.onEnterSeat(level, state, pos, entity);
      if (this.getBlockEntityForBlock(level, pos, state) instanceof CardboardBoxTallBlockEntity blockEntity) {
         entity.level()
            .playLocalSound(
               (double)pos.getX() + 0.5,
               (double)pos.getY() + 0.5,
               (double)pos.getZ() + 0.5,
               (SoundEvent)ChangedSounds.CARDBOARD_BOX_OPEN.get(),
               SoundSource.BLOCKS,
               1.0F,
               1.0F,
               true
            );
         blockEntity.ticksSinceChange = 0;
      }
   }

   @Override
   public void onExitSeat(BlockGetter level, BlockState state, BlockPos pos, @NotNull Entity entity) {
      SeatableBlock.super.onExitSeat(level, state, pos, entity);
      if (this.getBlockEntityForBlock(level, pos, state) instanceof CardboardBoxTallBlockEntity blockEntity) {
         entity.level()
            .playLocalSound(
               (double)pos.getX() + 0.5,
               (double)pos.getY() + 0.5,
               (double)pos.getZ() + 0.5,
               (SoundEvent)ChangedSounds.CARDBOARD_BOX_OPEN.get(),
               SoundSource.BLOCKS,
               1.0F,
               1.0F,
               true
            );
         blockEntity.ticksSinceChange = 0;
      }
   }
}

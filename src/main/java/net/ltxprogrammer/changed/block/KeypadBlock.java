package net.ltxprogrammer.changed.block;

import net.ltxprogrammer.changed.block.entity.KeypadBlockEntity;
import net.ltxprogrammer.changed.init.ChangedSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LeverBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class KeypadBlock extends AbstractCustomShapeEntityBlock {
   public static final BooleanProperty POWERED = LeverBlock.POWERED;
   public static final VoxelShape SHAPE_MAIN = Block.box(1.0, 1.0, 11.0, 15.0, 10.0, 16.0);
   public static final VoxelShape SHAPE_PIPE1 = Block.box(4.0, 10.0, 12.0, 7.0, 15.0, 16.0);
   public static final VoxelShape SHAPE_PIPE2 = Block.box(9.0, 10.0, 12.0, 12.0, 15.0, 16.0);
   public static final VoxelShape SHAPE_WHOLE = Shapes.or(SHAPE_MAIN, new VoxelShape[]{SHAPE_PIPE1, SHAPE_PIPE2});

   public KeypadBlock() {
      super(Properties.of().sound(SoundType.METAL).strength(3.0F, 3.0F));
      this.registerDefaultState((BlockState)((BlockState)((BlockState)this.stateDefinition.any()).setValue(FACING, Direction.NORTH)).setValue(POWERED, Boolean.FALSE));
   }

   @Nullable
   public BlockEntity newBlockEntity(BlockPos blockPos, BlockState blockState) {
      return new KeypadBlockEntity(blockPos, blockState);
   }

   @Override
   @NotNull
   protected InteractionResult useWithoutItem(
      @NotNull BlockState state,
      @NotNull Level level,
      @NotNull BlockPos pos,
      @NotNull Player player,
      @NotNull BlockHitResult hitResult
   ) {
      if (level.isClientSide) {
         return InteractionResult.SUCCESS;
      } else if (level.getBlockEntity(pos) instanceof MenuProvider provider) {
         if ((Boolean)state.getValue(POWERED)) {
            ChangedSounds.broadcastSound((ServerLevel)level, ChangedSounds.KEYPAD_LOCK, pos, 1.0F, 1.0F);
            level.setBlockAndUpdate(pos, (BlockState)state.setValue(POWERED, Boolean.FALSE));
            this.updateNeighbours(state, level, pos);
         } else {
            player.openMenu(provider);
         }

         return InteractionResult.CONSUME;
      } else {
         return InteractionResult.FAIL;
      }
   }

   public void setPlacedBy(Level level, BlockPos blockPos, BlockState blockState, @Nullable LivingEntity entity, ItemStack itemStack) {
      super.setPlacedBy(level, blockPos, blockState, entity, itemStack);
      if (entity instanceof Player player) {
         player.openMenu(this.getMenuProvider(blockState, level, blockPos));
      }
   }

   public void onRemove(BlockState state, Level level, BlockPos blockPos, BlockState blockState, boolean noUpdate) {
      if (!noUpdate && !state.is(blockState.getBlock())) {
         if ((Boolean)state.getValue(POWERED)) {
            this.updateNeighbours(state, level, blockPos);
         }

         super.onRemove(state, level, blockPos, blockState, noUpdate);
      }
   }

   public int getSignal(BlockState blockState, BlockGetter level, BlockPos blockPos, Direction direction) {
      return blockState.getValue(POWERED) ? 15 : super.getSignal(blockState, level, blockPos, direction);
   }

   public int getDirectSignal(BlockState blockState, BlockGetter level, BlockPos blockPos, Direction direction) {
      return blockState.getValue(POWERED) && blockState.getValue(FACING) == direction ? 15 : 0;
   }

   public boolean hasAnalogOutputSignal(BlockState state) {
      return (Boolean)state.getValue(POWERED);
   }

   public boolean isSignalSource(BlockState state) {
      return true;
   }

   public void updateNeighbours(BlockState state, Level level, BlockPos blockPos) {
      level.updateNeighborsAt(blockPos, this);
      level.updateNeighborsAt(blockPos.relative(((Direction)state.getValue(FACING)).getOpposite()), this);
   }

   @Override
   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      super.createBlockStateDefinition(builder);
      builder.add(new Property[]{POWERED});
   }

   public void neighborChanged(BlockState blockState, Level level, BlockPos blockPos, Block source, BlockPos sourcePos, boolean simulate) {
      super.neighborChanged(blockState, level, blockPos, source, sourcePos, simulate);
      if (!blockState.canSurvive(level, blockPos)) {
         BlockEntity blockentity = blockState.hasBlockEntity() ? level.getBlockEntity(blockPos) : null;
         dropResources(blockState, level, blockPos, blockentity);
         level.removeBlock(blockPos, false);

         for (Direction direction : Direction.values()) {
            level.updateNeighborsAt(blockPos.relative(direction), this);
         }
      }
   }

   public boolean canSurvive(BlockState blockState, LevelReader level, BlockPos blockPos) {
      return level.getBlockState(blockPos.relative(((Direction)blockState.getValue(FACING)).getOpposite()))
         .isFaceSturdy(level, blockPos.relative(((Direction)blockState.getValue(FACING)).getOpposite()), (Direction)blockState.getValue(FACING));
   }

   public void tick(BlockState blockState, ServerLevel level, BlockPos blockPos, RandomSource random) {
      super.tick(blockState, level, blockPos, random);
      ChangedSounds.broadcastSound(level, ChangedSounds.KEYPAD_UNLOCK_SUCCESS, blockPos, 1.0F, 1.0F);
   }

   public RenderShape getRenderShape(BlockState p_49232_) {
      return RenderShape.MODEL;
   }

   public VoxelShape getOcclusionShape(BlockState blockState, BlockGetter level, BlockPos blockPos) {
      return this.getInteractionShape(blockState, level, blockPos);
   }

   public VoxelShape getCollisionShape(BlockState blockState, BlockGetter level, BlockPos blockPos, CollisionContext context) {
      return this.getInteractionShape(blockState, level, blockPos);
   }

   public VoxelShape getInteractionShape(BlockState blockState, BlockGetter level, BlockPos blockPos) {
      return calculateShapes((Direction)blockState.getValue(FACING), SHAPE_WHOLE);
   }

   public VoxelShape getShape(BlockState blockState, BlockGetter level, BlockPos blockPos, CollisionContext context) {
      return this.getInteractionShape(blockState, level, blockPos);
   }
}

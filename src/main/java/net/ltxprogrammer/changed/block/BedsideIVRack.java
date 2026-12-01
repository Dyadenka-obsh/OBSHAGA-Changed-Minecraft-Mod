package net.ltxprogrammer.changed.block;

import javax.annotation.Nullable;
import net.ltxprogrammer.changed.init.ChangedBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.SoundType;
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
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class BedsideIVRack extends AbstractCustomShapeTallBlock implements SimpleWaterloggedBlock {
   public static final BooleanProperty FULL = BooleanProperty.create("full");
   public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
   public static final VoxelShape SHAPE_BASE = Block.box(1.0, 0.0, 1.0, 15.0, 4.0, 15.0);
   public static final VoxelShape SHAPE_STEM = Block.box(7.5, 4.0, 7.5, 8.5, 25.0, 8.5);
   public static final VoxelShape SHAPE_TOP = Block.box(2.5, 25.0, 7.5, 13.5, 30.0, 8.5);
   public static final VoxelShape SHAPE_WHOLE = Shapes.or(SHAPE_BASE, new VoxelShape[]{SHAPE_STEM, SHAPE_TOP});

   public BedsideIVRack() {
      super(Properties.of().sound(SoundType.METAL).dynamicShape().strength(3.0F, 5.0F).isSuffocating(ChangedBlocks::never).isViewBlocking(ChangedBlocks::never));
      this.registerDefaultState(
         (BlockState)((BlockState)((BlockState)((BlockState)this.stateDefinition.any()).setValue(HALF, DoubleBlockHalf.LOWER)).setValue(WATERLOGGED, false))
            .setValue(FULL, false)
      );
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

   @Override
   public void setPlacedBy(Level level, BlockPos pos, BlockState state, LivingEntity entity, ItemStack itemStack) {
      BlockPos blockpos = pos.above();
      level.setBlock(
         blockpos, (BlockState)((BlockState)this.defaultBlockState().setValue(HALF, DoubleBlockHalf.UPPER)).setValue(FACING, (Direction)state.getValue(FACING)), 3
      );
   }

   public PushReaction getPistonPushReaction(BlockState p_52814_) {
      return PushReaction.BLOCK;
   }

   @Override
   protected void createBlockStateDefinition(Builder<Block, BlockState> state) {
      super.createBlockStateDefinition(state);
      state.add(new Property[]{FULL, WATERLOGGED});
   }

   @Override
   public BlockState updateShape(BlockState state, Direction direction, BlockState dState, LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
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

   public FluidState getFluidState(BlockState state) {
      return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
   }

   @Override
   public RenderShape getRenderShape(BlockState state) {
      return RenderShape.MODEL;
   }

   @Override
   public VoxelShape getOcclusionShape(BlockState p_54584_, BlockGetter p_54585_, BlockPos p_54586_) {
      return this.getInteractionShape(p_54584_, p_54585_, p_54586_);
   }

   @Override
   public VoxelShape getCollisionShape(BlockState p_54577_, BlockGetter p_54578_, BlockPos p_54579_, CollisionContext p_54580_) {
      return this.getInteractionShape(p_54577_, p_54578_, p_54579_);
   }

   @Override
   public VoxelShape getInteractionShape(BlockState p_60547_, BlockGetter p_60548_, BlockPos p_60549_) {
      VoxelShape shape = calculateShapes((Direction)p_60547_.getValue(FACING), SHAPE_WHOLE);
      switch ((DoubleBlockHalf)p_60547_.getValue(HALF)) {
         case LOWER:
            return shape;
         case UPPER:
            return shape.move(0.0, -1.0, 0.0);
         default:
            return shape;
      }
   }

   @Override
   public VoxelShape getShape(BlockState p_54561_, BlockGetter p_54562_, BlockPos p_54563_, CollisionContext p_54564_) {
      return this.getInteractionShape(p_54561_, p_54562_, p_54563_);
   }
}

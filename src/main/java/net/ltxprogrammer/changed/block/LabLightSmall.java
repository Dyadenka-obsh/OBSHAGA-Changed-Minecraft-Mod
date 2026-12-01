package net.ltxprogrammer.changed.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class LabLightSmall extends AbstractCustomShapeBlock implements SimpleWaterloggedBlock {
   public static final VoxelShape SHAPE_WHOLE = Block.box(0.0, 14.0, 0.0, 16.0, 16.0, 16.0);
   public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;

   public LabLightSmall(Properties properties) {
      super(properties.lightLevel(state -> state.getValue(LabLight.POWERED) ? 15 : 0).emissiveRendering((state, level, pos) -> (Boolean)state.getValue(LabLight.POWERED)));
      this.registerDefaultState((BlockState)((BlockState)((BlockState)this.stateDefinition.any()).setValue(LabLight.POWERED, false)).setValue(WATERLOGGED, false));
   }

   @Override
   public BlockState getStateForPlacement(BlockPlaceContext context) {
      BlockState state = super.getStateForPlacement(context);
      return state != null ? (BlockState)state.setValue(LabLight.POWERED, context.getLevel().hasNeighborSignal(context.getClickedPos())) : null;
   }

   public PushReaction getPistonPushReaction(BlockState p_52814_) {
      return PushReaction.BLOCK;
   }

   @Override
   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      super.createBlockStateDefinition(builder);
      builder.add(new Property[]{LabLight.POWERED});
      builder.add(new Property[]{WATERLOGGED});
   }

   public void neighborChanged(BlockState state, Level level, BlockPos pos, Block otherBlock, BlockPos otherPos, boolean p_52781_) {
      boolean flag = level.hasNeighborSignal(pos);
      if (!this.defaultBlockState().is(otherBlock) && flag != (Boolean)state.getValue(LabLight.POWERED)) {
         level.setBlock(pos, (BlockState)state.setValue(LabLight.POWERED, flag), 2);
      }
   }

   public boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
      return level.getBlockState(pos.above()).isFaceSturdy(level, pos.above(), Direction.DOWN);
   }

   @Override
   public VoxelShape getOcclusionShape(BlockState p_54584_, BlockGetter p_54585_, BlockPos p_54586_) {
      return this.getInteractionShape(p_54584_, p_54585_, p_54586_);
   }

   @Override
   public VoxelShape getCollisionShape(BlockState p_54577_, BlockGetter p_54578_, BlockPos p_54579_, CollisionContext p_54580_) {
      return this.getInteractionShape(p_54577_, p_54578_, p_54579_);
   }

   public VoxelShape getInteractionShape(BlockState p_60547_, BlockGetter p_60548_, BlockPos p_60549_) {
      return SHAPE_WHOLE;
   }

   public VoxelShape getShape(BlockState p_54561_, BlockGetter p_54562_, BlockPos p_54563_, CollisionContext p_54564_) {
      return this.getInteractionShape(p_54561_, p_54562_, p_54563_);
   }

   public FluidState getFluidState(BlockState state) {
      return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
   }

   public BlockState updateShape(BlockState state, Direction direction, BlockState otherState, LevelAccessor level, BlockPos pos, BlockPos otherPos) {
      if ((Boolean)state.getValue(WATERLOGGED)) {
         level.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
      }

      return super.updateShape(state, direction, otherState, level, pos, otherPos);
   }
}

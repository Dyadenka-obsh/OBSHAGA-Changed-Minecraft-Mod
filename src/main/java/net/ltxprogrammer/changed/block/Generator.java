package net.ltxprogrammer.changed.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class Generator extends AbstractLargePanel {
   public static final BooleanProperty POWERED = BlockStateProperties.POWERED;
   public static final VoxelShape SHAPE_WHOLE = Block.box(-14.0, 0.0, 8.0, 30.0, 45.0, 16.0);

   public Generator() {
      super(Properties.of().sound(SoundType.METAL).requiresCorrectToolForDrops().strength(6.5F, 7.0F));
      this.registerDefaultState((BlockState)((BlockState)this.stateDefinition.any()).setValue(POWERED, false));
   }

   @Override
   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      super.createBlockStateDefinition(builder);
      builder.add(new Property[]{POWERED});
   }

   @Override
   public VoxelShape getInteractionShape(BlockState state, BlockGetter level, BlockPos pos) {
      VoxelShape shape = AbstractCustomShapeBlock.calculateShapes((Direction)state.getValue(FACING), SHAPE_WHOLE);
      double x = 0.0;
      double z = 0.0;
      switch ((Direction)state.getValue(FACING)) {
         case NORTH:
            x = 1.0;
            break;
         case EAST:
            z = 1.0;
            break;
         case SOUTH:
            x = -1.0;
            break;
         case WEST:
            z = -1.0;
      }

      switch ((NineSection)state.getValue(SECTION)) {
         case BOTTOM_LEFT:
            return shape.move(-x, 0.0, -z);
         case MIDDLE_LEFT:
            return shape.move(-x, -1.0, -z);
         case TOP_LEFT:
            return shape.move(-x, -2.0, -z);
         case BOTTOM_MIDDLE:
            return shape.move(0.0, 0.0, 0.0);
         case CENTER:
            return shape.move(0.0, -1.0, 0.0);
         case TOP_MIDDLE:
            return shape.move(0.0, -2.0, 0.0);
         case BOTTOM_RIGHT:
            return shape.move(x, 0.0, z);
         case MIDDLE_RIGHT:
            return shape.move(x, -1.0, z);
         case TOP_RIGHT:
            return shape.move(x, -2.0, z);
         default:
            return shape;
      }
   }

   @Override
   public VoxelShape getOcclusionShape(BlockState state, BlockGetter level, BlockPos pos) {
      return this.getInteractionShape(state, level, pos);
   }

   @Override
   public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
      return this.getInteractionShape(state, level, pos);
   }

   @Override
   public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
      return this.getInteractionShape(state, level, pos);
   }
}

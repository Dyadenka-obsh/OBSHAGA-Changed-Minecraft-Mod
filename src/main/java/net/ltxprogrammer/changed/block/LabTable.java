package net.ltxprogrammer.changed.block;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class LabTable extends ConnectedRectangleBlock {
   public static final Map<Integer, VoxelShape> TABLE_SHAPE_MAP = new HashMap<>();
   public static final VoxelShape SHAPE_TOP = Block.box(0.0, 14.0, 0.0, 16.0, 16.0, 16.0);

   public LabTable(Properties properties) {
      super(properties);
      STATE.getPossibleValues().forEach(state -> {
         VoxelShape builder = SHAPE_TOP;
         if (this.hasNorthWestCorner(state)) {
            builder = Shapes.or(builder, Block.box(2.0, 0.0, 2.0, 4.0, 14.0, 4.0));
         }

         if (this.hasNorthEastCorner(state)) {
            builder = Shapes.or(builder, Block.box(12.0, 0.0, 2.0, 14.0, 14.0, 4.0));
         }

         if (this.hasSouthWestCorner(state)) {
            builder = Shapes.or(builder, Block.box(2.0, 0.0, 12.0, 4.0, 14.0, 14.0));
         }

         if (this.hasSouthEastCorner(state)) {
            builder = Shapes.or(builder, Block.box(12.0, 0.0, 12.0, 14.0, 14.0, 14.0));
         }

         TABLE_SHAPE_MAP.put(state, builder.optimize());
      });
   }

   public boolean canSurvive(BlockState p_52783_, LevelReader p_52784_, BlockPos p_52785_) {
      return p_52784_.getBlockState(p_52785_.below()).isFaceSturdy(p_52784_, p_52785_.below(), Direction.UP);
   }

   public VoxelShape getInteractionShape(BlockState p_60547_, BlockGetter p_60548_, BlockPos p_60549_) {
      return TABLE_SHAPE_MAP.get(p_60547_.getValue(STATE));
   }

   public VoxelShape getOcclusionShape(BlockState p_54584_, BlockGetter p_54585_, BlockPos p_54586_) {
      return this.getInteractionShape(p_54584_, p_54585_, p_54586_);
   }

   public VoxelShape getCollisionShape(BlockState p_54577_, BlockGetter p_54578_, BlockPos p_54579_, CollisionContext p_54580_) {
      return this.getInteractionShape(p_54577_, p_54578_, p_54579_);
   }

   public VoxelShape getShape(BlockState p_54561_, BlockGetter p_54562_, BlockPos p_54563_, CollisionContext p_54564_) {
      return this.getInteractionShape(p_54561_, p_54562_, p_54563_);
   }
}

package net.ltxprogrammer.changed.block;

import com.mojang.serialization.MapCodec;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public abstract class AbstractCustomShapeEntityBlock extends BaseEntityBlock {
   protected static final Map<Block, Map<Direction, VoxelShape>> SHAPES = new HashMap<>();
   public static final DirectionProperty FACING = HorizontalDirectionalBlock.FACING;

   private static final MapCodec<AbstractCustomShapeEntityBlock> CODEC = MapCodec.unit(() -> {
      throw new UnsupportedOperationException("Codec not implemented");
   });

   @Override
   protected MapCodec<? extends BaseEntityBlock> codec() {
      return CODEC;
   }

   public AbstractCustomShapeEntityBlock(Properties properties) {
      super(properties.dynamicShape());
      this.registerDefaultState((BlockState)((BlockState)this.stateDefinition.any()).setValue(FACING, Direction.NORTH));
   }

   public List<ItemStack> getDrops(BlockState p_60537_, net.minecraft.world.level.storage.loot.LootParams.Builder p_60538_) {
      return new ArrayList<>(Collections.singleton(this.asItem().getDefaultInstance()));
   }

   public BlockState getStateForPlacement(BlockPlaceContext context) {
      return (BlockState)this.defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
   }

   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      super.createBlockStateDefinition(builder);
      builder.add(new Property[]{FACING});
   }

   protected static VoxelShape calculateShapes(Direction to, VoxelShape shape) {
      VoxelShape[] buffer = new VoxelShape[]{shape, Shapes.empty()};
      int times = (to.get2DDataValue() - Direction.NORTH.get2DDataValue() + 4) % 4;

      for (int i = 0; i < times; i++) {
         buffer[0]
            .forAllBoxes(
               (minX, minY, minZ, maxX, maxY, maxZ) -> buffer[1] = Shapes.or(buffer[1], Shapes.box(1.0 - maxZ, minY, minX, 1.0 - minZ, maxY, maxX))
            );
         buffer[0] = buffer[1];
         buffer[1] = Shapes.empty();
      }

      return buffer[0];
   }

   protected void runCalculation(VoxelShape shape) {
      SHAPES.put(this, new HashMap<>());
      Map<Direction, VoxelShape> facingMap = SHAPES.get(this);

      for (Direction direction : Direction.values()) {
         facingMap.put(direction, calculateShapes(direction, shape));
      }
   }

   protected VoxelShape transformShape(VoxelShape shape, double x, double y, double z) {
      AtomicReference<VoxelShape> newShape = new AtomicReference<>();
      shape.forAllBoxes(
         (minX, minY, minZ, maxX, maxY, maxZ) -> newShape.set(
               Shapes.or(
                  Block.box(minX + x, minY + y, minZ + z, maxX + x, maxY + y, maxZ + z), newShape.get() == null ? Shapes.empty() : newShape.get()
               )
            )
      );
      return newShape.get();
   }

   public BlockState rotate(BlockState state, Rotation rotation) {
      return (BlockState)state.setValue(FACING, rotation.rotate((Direction)state.getValue(FACING)));
   }

   public BlockState mirror(BlockState state, Mirror mirror) {
      return state.rotate(mirror.getRotation((Direction)state.getValue(FACING)));
   }
}

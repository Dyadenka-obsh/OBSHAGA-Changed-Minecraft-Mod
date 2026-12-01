package net.ltxprogrammer.changed.block;

import com.mojang.serialization.MapCodec;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public abstract class AbstractCustomShapeBlock extends HorizontalDirectionalBlock {
   protected static final Map<Direction, Map<VoxelShape, VoxelShape>> SHAPE_CACHE = new HashMap<>();
   private static final AtomicBoolean FLAG_CALCULATING_SHAPES = new AtomicBoolean(false);

   private static final MapCodec<AbstractCustomShapeBlock> CODEC = MapCodec.unit(() -> {
      throw new UnsupportedOperationException("Codec not implemented");
   });

   @Override
   protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
      return CODEC;
   }

   public AbstractCustomShapeBlock(Properties properties) {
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

   public static VoxelShape calculateShapesRaw(Rotation rotation, VoxelShape shape) {
      VoxelShape[] buffer = new VoxelShape[]{shape, Shapes.empty()};
      Direction to = rotation.rotate(Direction.NORTH);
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

   protected static VoxelShape calculateShapes(Direction to, VoxelShape shape) {
      while (FLAG_CALCULATING_SHAPES.compareAndExchange(false, true)) {
      }

      VoxelShape rShape = SHAPE_CACHE.computeIfAbsent(to, direction -> new HashMap<>())
         .computeIfAbsent(
            shape,
            voxelShape -> {
               VoxelShape[] buffer = new VoxelShape[]{voxelShape, Shapes.empty()};
               int times = (to.get2DDataValue() - Direction.NORTH.get2DDataValue() + 4) % 4;

               for (int i = 0; i < times; i++) {
                  buffer[0]
                     .forAllBoxes(
                        (minX, minY, minZ, maxX, maxY, maxZ) -> buffer[1] = Shapes.or(
                              buffer[1], Shapes.box(1.0 - maxZ, minY, minX, 1.0 - minZ, maxY, maxX)
                           )
                     );
                  buffer[0] = buffer[1];
                  buffer[1] = Shapes.empty();
               }

               return buffer[0];
            }
         );
      FLAG_CALCULATING_SHAPES.set(false);
      return rShape;
   }

   public VoxelShape getOcclusionShape(BlockState p_60578_, BlockGetter p_60579_, BlockPos p_60580_) {
      return Shapes.empty();
   }

   public VoxelShape getCollisionShape(BlockState p_54577_, BlockGetter p_54578_, BlockPos p_54579_, CollisionContext p_54580_) {
      return this.getInteractionShape(p_54577_, p_54578_, p_54579_);
   }
}

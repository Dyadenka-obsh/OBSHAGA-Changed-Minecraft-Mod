package net.ltxprogrammer.changed.block;

import java.util.List;
import java.util.Map;
import net.ltxprogrammer.changed.Changed;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Plane;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class PipeBlock extends Block implements SimpleWaterloggedBlock {
   public static final EnumProperty<PipeBlock.ConnectState> NORTH = EnumProperty.create("north", PipeBlock.ConnectState.class);
   public static final EnumProperty<PipeBlock.ConnectState> EAST = EnumProperty.create("east", PipeBlock.ConnectState.class);
   public static final EnumProperty<PipeBlock.ConnectState> SOUTH = EnumProperty.create("south", PipeBlock.ConnectState.class);
   public static final EnumProperty<PipeBlock.ConnectState> WEST = EnumProperty.create("west", PipeBlock.ConnectState.class);
   public static final Map<Direction, EnumProperty<PipeBlock.ConnectState>> BY_DIRECTION = Map.of(
      Direction.NORTH, NORTH, Direction.SOUTH, SOUTH, Direction.EAST, EAST, Direction.WEST, WEST
   );
   private final VoxelShape PIPE_0 = Shapes.or(box2d(1.0, 0.0, 4.0, 3.0), new VoxelShape[]{box2d(12.0, 0.0, 15.0, 3.0), box2d(1.0, 3.0, 15.0, 6.0)});
   private final VoxelShape PIPE_CENTER = box2d(0.0, 3.0, 16.0, 6.0);
   private final VoxelShape PIPE_CORNER = Shapes.or(box2d(0.0, 3.0, 13.0, 6.0), box2d(10.0, 6.0, 13.0, 16.0));
   private final VoxelShape PIPE_CORNER_END_1 = Shapes.or(
      box2d(1.0, 0.0, 4.0, 3.0), new VoxelShape[]{box2d(1.0, 3.0, 13.0, 6.0), box2d(10.0, 6.0, 13.0, 16.0)}
   );
   private final VoxelShape PIPE_CORNER_END_2 = Shapes.or(
      box2d(12.0, 0.0, 15.0, 3.0), new VoxelShape[]{box2d(3.0, 3.0, 15.0, 6.0), box2d(3.0, 6.0, 6.0, 16.0)}
   );
   private final VoxelShape PIPE_ENDING_1 = Shapes.or(box2d(12.0, 0.0, 15.0, 3.0), box2d(0.0, 3.0, 15.0, 6.0));
   private final VoxelShape PIPE_ENDING_2 = Shapes.or(box2d(1.0, 0.0, 4.0, 3.0), box2d(1.0, 3.0, 16.0, 6.0));
   private final VoxelShape PIPE_OUTER_CORNER = Shapes.or(box2d(10.0, 0.0, 13.0, 6.0), box2d(13.0, 3.0, 16.0, 6.0));
   private final Map<BlockState, VoxelShape> shapesCache;
   public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;

   public static VoxelShape box2d(double xMin, double zMin, double xMax, double zMax) {
      return Block.box(xMin, 9.0, zMin, xMax, 12.0, zMax);
   }

   public PipeBlock() {
      super(Properties.of().sound(SoundType.COPPER).strength(3.0F, 3.0F));
      this.registerDefaultState(
         (BlockState)((BlockState)((BlockState)((BlockState)((BlockState)((BlockState)this.getStateDefinition().any()).setValue(WATERLOGGED, false))
                     .setValue(NORTH, PipeBlock.ConnectState.AIR))
                  .setValue(EAST, PipeBlock.ConnectState.AIR))
               .setValue(SOUTH, PipeBlock.ConnectState.AIR))
            .setValue(WEST, PipeBlock.ConnectState.AIR)
      );
      this.shapesCache = this.getShapeForEachState(this::calculateShape);
   }

   private VoxelShape rotateShape(Rotation rotation, VoxelShape shape) {
      return AbstractCustomShapeBlock.calculateShapesRaw(rotation, shape);
   }

   private VoxelShape calculateShape(BlockState state) {
      PipeBlock.ConnectState north = (PipeBlock.ConnectState)state.getValue(NORTH);
      PipeBlock.ConnectState south = (PipeBlock.ConnectState)state.getValue(SOUTH);
      PipeBlock.ConnectState east = (PipeBlock.ConnectState)state.getValue(EAST);
      PipeBlock.ConnectState west = (PipeBlock.ConnectState)state.getValue(WEST);
      if (north.isWall() && south.isAir() && east.isAir() && west.isAir()) {
         return this.PIPE_0;
      } else if (north.isAir() && south.isAir() && east.isWall() && west.isAir()) {
         return this.rotateShape(Rotation.CLOCKWISE_90, this.PIPE_0);
      } else if (north.isAir() && south.isWall() && east.isAir() && west.isAir()) {
         return this.rotateShape(Rotation.CLOCKWISE_180, this.PIPE_0);
      } else if (north.isAir() && south.isAir() && east.isAir() && west.isWall()) {
         return this.rotateShape(Rotation.COUNTERCLOCKWISE_90, this.PIPE_0);
      } else if (north.isWall() && south.isAir() && east.isPipe() && west.isPipe()) {
         return this.PIPE_CENTER;
      } else if (north.isPipe() && south.isPipe() && east.isWall() && west.isAir()) {
         return this.rotateShape(Rotation.CLOCKWISE_90, this.PIPE_CENTER);
      } else if (north.isAir() && south.isWall() && east.isPipe() && west.isPipe()) {
         return this.rotateShape(Rotation.CLOCKWISE_180, this.PIPE_CENTER);
      } else if (north.isPipe() && south.isPipe() && east.isAir() && west.isWall()) {
         return this.rotateShape(Rotation.COUNTERCLOCKWISE_90, this.PIPE_CENTER);
      } else if (north.isWall() && south.isPipe() && east.isWall() && west.isPipe()) {
         return this.PIPE_CORNER;
      } else if (north.isPipe() && south.isWall() && east.isWall() && west.isPipe()) {
         return this.rotateShape(Rotation.CLOCKWISE_90, this.PIPE_CORNER);
      } else if (north.isPipe() && south.isWall() && east.isPipe() && west.isWall()) {
         return this.rotateShape(Rotation.CLOCKWISE_180, this.PIPE_CORNER);
      } else if (north.isWall() && south.isPipe() && east.isPipe() && west.isWall()) {
         return this.rotateShape(Rotation.COUNTERCLOCKWISE_90, this.PIPE_CORNER);
      } else if (north.isWall() && south.isPipe() && east.isWall() && west.isAir()) {
         return this.PIPE_CORNER_END_1;
      } else if (north.isAir() && south.isWall() && east.isWall() && west.isPipe()) {
         return this.rotateShape(Rotation.CLOCKWISE_90, this.PIPE_CORNER_END_1);
      } else if (north.isPipe() && south.isWall() && east.isAir() && west.isWall()) {
         return this.rotateShape(Rotation.CLOCKWISE_180, this.PIPE_CORNER_END_1);
      } else if (north.isWall() && south.isAir() && east.isPipe() && west.isWall()) {
         return this.rotateShape(Rotation.COUNTERCLOCKWISE_90, this.PIPE_CORNER_END_1);
      } else if (north.isWall() && south.isPipe() && east.isAir() && west.isWall()) {
         return this.PIPE_CORNER_END_2;
      } else if (north.isWall() && south.isAir() && east.isWall() && west.isPipe()) {
         return this.rotateShape(Rotation.CLOCKWISE_90, this.PIPE_CORNER_END_2);
      } else if (north.isPipe() && south.isWall() && east.isWall() && west.isAir()) {
         return this.rotateShape(Rotation.CLOCKWISE_180, this.PIPE_CORNER_END_2);
      } else if (north.isAir() && south.isWall() && east.isPipe() && west.isWall()) {
         return this.rotateShape(Rotation.COUNTERCLOCKWISE_90, this.PIPE_CORNER_END_2);
      } else if (north.isWall() && south.isAir() && east.isAir() && west.isPipe()) {
         return this.PIPE_ENDING_1;
      } else if (north.isPipe() && south.isAir() && east.isWall() && west.isAir()) {
         return this.rotateShape(Rotation.CLOCKWISE_90, this.PIPE_ENDING_1);
      } else if (north.isAir() && south.isWall() && east.isPipe() && west.isAir()) {
         return this.rotateShape(Rotation.CLOCKWISE_180, this.PIPE_ENDING_1);
      } else if (north.isAir() && south.isPipe() && east.isAir() && west.isWall()) {
         return this.rotateShape(Rotation.COUNTERCLOCKWISE_90, this.PIPE_ENDING_1);
      } else if (north.isWall() && south.isAir() && east.isPipe() && west.isAir()) {
         return this.PIPE_ENDING_2;
      } else if (north.isAir() && south.isPipe() && east.isWall() && west.isAir()) {
         return this.rotateShape(Rotation.CLOCKWISE_90, this.PIPE_ENDING_2);
      } else if (north.isAir() && south.isWall() && east.isAir() && west.isPipe()) {
         return this.rotateShape(Rotation.CLOCKWISE_180, this.PIPE_ENDING_2);
      } else if (north.isPipe() && south.isAir() && east.isAir() && west.isWall()) {
         return this.rotateShape(Rotation.COUNTERCLOCKWISE_90, this.PIPE_ENDING_2);
      } else if (!north.isAir() && south.isAir() && !east.isAir() && west.isAir()) {
         return this.PIPE_OUTER_CORNER;
      } else if (north.isAir() && !south.isAir() && !east.isAir() && west.isAir()) {
         return this.rotateShape(Rotation.CLOCKWISE_90, this.PIPE_OUTER_CORNER);
      } else if (north.isAir() && !south.isAir() && east.isAir() && !west.isAir()) {
         return this.rotateShape(Rotation.CLOCKWISE_180, this.PIPE_OUTER_CORNER);
      } else {
         return !north.isAir() && south.isAir() && east.isAir() && !west.isAir()
            ? this.rotateShape(Rotation.COUNTERCLOCKWISE_90, this.PIPE_OUTER_CORNER)
            : Shapes.empty();
      }
   }

   public VoxelShape getShape(BlockState state, BlockGetter p_60556_, BlockPos p_60557_, CollisionContext p_60558_) {
      return this.shapesCache.get(state);
   }

   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      super.createBlockStateDefinition(builder);
      builder.add(new Property[]{NORTH, EAST, SOUTH, WEST, WATERLOGGED});
   }

   public final PipeBlock.ConnectState connectsTo(BlockGetter level, BlockState state, BlockPos blockPos) {
      return state.is(this) ? PipeBlock.ConnectState.PIPE : (state.isCollisionShapeFullBlock(level, blockPos) ? PipeBlock.ConnectState.WALL : PipeBlock.ConnectState.AIR);
   }

   private BlockState stateFor(
      BlockState start, PipeBlock.ConnectState north, PipeBlock.ConnectState east, PipeBlock.ConnectState south, PipeBlock.ConnectState west
   ) {
      return (BlockState)((BlockState)((BlockState)((BlockState)start.setValue(NORTH, north)).setValue(EAST, east)).setValue(SOUTH, south))
         .setValue(WEST, west);
   }

   private BlockState calculateState(LevelReader level, BlockPos blockPos, BlockState state) {
      return this.stateFor(
         state,
         this.connectsTo(level, level.getBlockState(blockPos.north()), blockPos.north()),
         this.connectsTo(level, level.getBlockState(blockPos.east()), blockPos.east()),
         this.connectsTo(level, level.getBlockState(blockPos.south()), blockPos.south()),
         this.connectsTo(level, level.getBlockState(blockPos.west()), blockPos.west())
      );
   }

   public BlockState getStateForPlacement(BlockPlaceContext context) {
      BlockState nState = this.calculateState(context.getLevel(), context.getClickedPos(), super.getStateForPlacement(context));
      return this.isStateValid(nState) && this.isPosValidForNeighbors(context.getLevel(), context.getClickedPos()) ? nState : null;
   }

   public BlockState adjustNeighborForNewState(BlockState neighbor, Direction direction) {
      return neighbor.is(this) ? (BlockState)neighbor.setValue((Property)BY_DIRECTION.get(direction.getOpposite()), PipeBlock.ConnectState.PIPE) : neighbor;
   }

   public BlockState adjustNeighborForNewState(LevelReader level, BlockPos blockPos, Direction direction) {
      return this.adjustNeighborForNewState(level.getBlockState(blockPos.relative(direction)), direction);
   }

   public boolean isPosValidForNeighbors(LevelReader level, BlockPos blockPos) {
      return Plane.HORIZONTAL.stream().allMatch(direction -> this.isStateValid(this.adjustNeighborForNewState(level, blockPos, Direction.NORTH)));
   }

   public BlockState updateShape(BlockState state, Direction direction, BlockState otherState, LevelAccessor level, BlockPos pos, BlockPos otherPos) {
      BlockState sState = super.updateShape(state, direction, otherState, level, pos, otherPos);
      if (direction.getAxis().isVertical()) {
         return sState;
      } else {
         BlockState nState = (BlockState)sState.setValue((Property)BY_DIRECTION.get(direction), this.connectsTo(level, otherState, otherPos));
         if (!this.isStateValid(nState)) {
            Changed.LOGGER
               .debug(
                  "Bad state {}, neighbor blocks [n: {}, e: {}, s: {}, w: {}]",
                  nState,
                  level.getBlockState(pos.north()),
                  level.getBlockState(pos.east()),
                  level.getBlockState(pos.south()),
                  level.getBlockState(pos.west())
               );
            level.destroyBlock(pos, true);
            return Blocks.AIR.defaultBlockState();
         } else {
            if ((Boolean)state.getValue(WATERLOGGED)) {
               level.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
            }

            return nState;
         }
      }
   }

   public boolean isStateValid(BlockState state) {
      return this.shapesCache.containsKey(state) && !this.shapesCache.get(state).isEmpty() ? true : !state.is(this);
   }

   public BlockState throwIfInvalid(BlockState state) {
      if (!this.isStateValid(state)) {
         throw new IllegalArgumentException("BlockState is invalid, " + state.toString());
      } else {
         return state;
      }
   }

   public List<ItemStack> getDrops(BlockState state, net.minecraft.world.level.storage.loot.LootParams.Builder builder) {
      return List.of(new ItemStack(this));
   }

   public FluidState getFluidState(BlockState state) {
      return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
   }

   public BlockState mirror(BlockState state, Mirror mirror) {
      return this.throwIfInvalid(
         switch (mirror) {
            case NONE -> state;
            case FRONT_BACK -> (BlockState)((BlockState)state.setValue(NORTH, (PipeBlock.ConnectState)state.getValue(SOUTH)))
            .setValue(SOUTH, (PipeBlock.ConnectState)state.getValue(NORTH));
            case LEFT_RIGHT -> (BlockState)((BlockState)state.setValue(EAST, (PipeBlock.ConnectState)state.getValue(WEST)))
            .setValue(WEST, (PipeBlock.ConnectState)state.getValue(EAST));
            default -> throw new IncompatibleClassChangeError();
         }
      );
   }

   public BlockState rotate(BlockState state, Rotation rotation) {
      return this.throwIfInvalid(
         switch (rotation) {
            case NONE -> state;
            case CLOCKWISE_90 -> (BlockState)((BlockState)((BlockState)((BlockState)state.setValue(NORTH, (PipeBlock.ConnectState)state.getValue(WEST)))
                  .setValue(EAST, (PipeBlock.ConnectState)state.getValue(NORTH)))
               .setValue(SOUTH, (PipeBlock.ConnectState)state.getValue(EAST)))
            .setValue(WEST, (PipeBlock.ConnectState)state.getValue(SOUTH));
            case CLOCKWISE_180 -> (BlockState)((BlockState)((BlockState)((BlockState)state.setValue(NORTH, (PipeBlock.ConnectState)state.getValue(SOUTH)))
                  .setValue(EAST, (PipeBlock.ConnectState)state.getValue(WEST)))
               .setValue(SOUTH, (PipeBlock.ConnectState)state.getValue(NORTH)))
            .setValue(WEST, (PipeBlock.ConnectState)state.getValue(EAST));
            case COUNTERCLOCKWISE_90 -> (BlockState)((BlockState)((BlockState)((BlockState)state.setValue(NORTH, (PipeBlock.ConnectState)state.getValue(EAST)))
                  .setValue(EAST, (PipeBlock.ConnectState)state.getValue(SOUTH)))
               .setValue(SOUTH, (PipeBlock.ConnectState)state.getValue(WEST)))
            .setValue(WEST, (PipeBlock.ConnectState)state.getValue(NORTH));
            default -> throw new IncompatibleClassChangeError();
         }
      );
   }

   public static enum ConnectState implements StringRepresentable {
      AIR("air"),
      PIPE("pipe"),
      WALL("wall");

      private final String name;

      private ConnectState(String name) {
         this.name = name;
      }

      public String getSerializedName() {
         return this.name;
      }

      public boolean isWall() {
         return this == WALL;
      }

      public boolean isPipe() {
         return this == PIPE;
      }

      public boolean isAir() {
         return this == AIR;
      }
   }
}

package net.ltxprogrammer.changed.block;

import com.mojang.datafixers.util.Pair;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.SupportType;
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
import org.jetbrains.annotations.NotNull;

public class RailingBlock extends AbstractCustomShapeBlock implements SimpleWaterloggedBlock {
   private static final VoxelShape POST_SHAPE = Block.box(6.0, 0.0, 12.0, 10.0, 16.0, 16.0);
   private static final VoxelShape POST_SHAPE_TALL = Block.box(6.0, 0.0, 12.0, 10.0, 24.0, 16.0);
   private static final VoxelShape SIDING_SHAPE = Shapes.or(
      Block.box(0.0, 12.0, 12.0, 6.0, 16.0, 15.0), new VoxelShape[]{Block.box(10.0, 12.0, 12.0, 16.0, 16.0, 15.0), POST_SHAPE}
   );
   private static final VoxelShape SIDING_SHAPE_TALL = Shapes.or(
      Block.box(0.0, 12.0, 12.0, 6.0, 24.0, 15.0), new VoxelShape[]{Block.box(10.0, 12.0, 12.0, 16.0, 24.0, 15.0), POST_SHAPE_TALL}
   );
   private static final VoxelShape CORNER_SHAPE = Shapes.or(
      Block.box(0.0, 12.0, 12.0, 12.0, 16.0, 15.0),
      new VoxelShape[]{Block.box(12.0, 12.0, 0.0, 15.0, 16.0, 12.0), POST_SHAPE.move(0.375, 0.0, 0.0)}
   );
   private static final VoxelShape CORNER_SHAPE_TALL = Shapes.or(
      Block.box(0.0, 12.0, 12.0, 12.0, 24.0, 15.0),
      new VoxelShape[]{Block.box(12.0, 12.0, 0.0, 15.0, 24.0, 12.0), POST_SHAPE_TALL.move(0.375, 0.0, 0.0)}
   );
   public static final EnumProperty<RailingBlock.Shape> SHAPE = EnumProperty.create("shape", RailingBlock.Shape.class);
   public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;

   public RailingBlock(Properties properties) {
      super(properties);
      this.registerDefaultState((BlockState)((BlockState)((BlockState)this.stateDefinition.any()).setValue(SHAPE, RailingBlock.Shape.POST)).setValue(WATERLOGGED, false));
   }

   @Override
   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      super.createBlockStateDefinition(builder);
      builder.add(new Property[]{SHAPE, WATERLOGGED});
   }

   RailingBlock.ConnectResult canConnect(BlockGetter level, BlockState state, Direction direction, BlockState otherState, BlockPos otherPos) {
      if (otherState.isFaceSturdy(level, otherPos, direction.getOpposite(), SupportType.FULL)) {
         return RailingBlock.ConnectResult.direction(direction.getClockWise(), RailingBlock.ConnectionStrength.WEAK);
      } else {
         if (otherState.is(this)) {
            Direction otherFacing = (Direction)otherState.getValue(FACING);
            RailingBlock.Shape otherShape = (RailingBlock.Shape)otherState.getValue(SHAPE);
            AtomicBoolean matchesDirection = new AtomicBoolean(false);
            if (otherShape.getConnectionDirections(otherFacing).peek(checkDirection -> {
                  if (checkDirection == direction.getOpposite()) {
                     matchesDirection.set(true);
                  }
               }).map(otherPos::relative).<BlockState>map(level::getBlockState).allMatch(neighborState -> neighborState.is(this))
               && !matchesDirection.getAcquire()) {
               return RailingBlock.ConnectResult.none();
            }

            if (otherState.getValue(FACING) == ((Direction)state.getValue(FACING)).getOpposite()) {
               return RailingBlock.ConnectResult.none();
            }

            if (otherShape == RailingBlock.Shape.POST || otherShape == RailingBlock.Shape.SIDE) {
               return RailingBlock.ConnectResult.direction(otherFacing, RailingBlock.ConnectionStrength.STRONG);
            }

            Direction otherFixedDirection = otherShape.getFixedDirection(otherFacing).orElse(null);
            if (otherFixedDirection == direction.getOpposite()) {
               return RailingBlock.ConnectResult.direction(otherFacing, RailingBlock.ConnectionStrength.STRONG);
            }

            Optional<Direction> otherConnected = otherShape.getConnectionDirections(otherFacing)
               .filter(checkDirection -> checkDirection != direction.getOpposite())
               .map(dir -> Pair.of(dir, level.getBlockState(otherPos.relative(dir))))
               .filter(pair -> ((BlockState)pair.getSecond()).is(this))
               .<Direction>map(Pair::getFirst)
               .findAny();
            if (otherConnected.isPresent()) {
               if (otherConnected.get() == otherFixedDirection) {
                  return RailingBlock.ConnectResult.direction(direction.getClockWise(), RailingBlock.ConnectionStrength.STRONG);
               }

               return RailingBlock.ConnectResult.direction(direction.getCounterClockWise(), RailingBlock.ConnectionStrength.STRONG);
            }

            if (otherFacing == direction) {
               return RailingBlock.ConnectResult.direction(direction.getClockWise(), RailingBlock.ConnectionStrength.STRONG);
            }

            if (otherFacing == direction.getCounterClockWise()) {
               return RailingBlock.ConnectResult.direction(direction.getCounterClockWise(), RailingBlock.ConnectionStrength.STRONG);
            }

            if (otherFacing == direction.getClockWise()) {
               return RailingBlock.ConnectResult.direction(direction.getClockWise(), RailingBlock.ConnectionStrength.STRONG);
            }
         }

         return RailingBlock.ConnectResult.none();
      }
   }

   private Optional<Direction> getPreferredStraight(RailingBlock.ConnectResult left, RailingBlock.ConnectResult right) {
      if (left.preferredOrientation == null || right.preferredOrientation == null) {
         return Optional.empty();
      } else if (left.strength == RailingBlock.ConnectionStrength.STRONG && right.strength == RailingBlock.ConnectionStrength.STRONG) {
         return left.preferredOrientation == right.preferredOrientation ? Optional.of(left.preferredOrientation) : Optional.empty();
      } else {
         return left.strength == RailingBlock.ConnectionStrength.WEAK ? Optional.of(right.preferredOrientation) : Optional.of(left.preferredOrientation);
      }
   }

   private Optional<Direction> getPreferredInnerTurn(RailingBlock.ConnectResult left, RailingBlock.ConnectResult right, @NotNull Direction limit) {
      if (left.preferredOrientation == null || right.preferredOrientation == null) {
         return Optional.empty();
      } else if (left.preferredOrientation != limit && right.preferredOrientation != limit) {
         return Optional.empty();
      } else {
         return left.preferredOrientation == right.preferredOrientation.getClockWise() ? Optional.of(left.preferredOrientation) : Optional.empty();
      }
   }

   private Optional<Direction> getPreferredOuterTurn(RailingBlock.ConnectResult left, RailingBlock.ConnectResult right, @NotNull Direction limit) {
      if (left.preferredOrientation == null || right.preferredOrientation == null) {
         return Optional.empty();
      } else if (left.preferredOrientation != limit && right.preferredOrientation != limit) {
         return Optional.empty();
      } else {
         return left.preferredOrientation == right.preferredOrientation.getCounterClockWise() ? Optional.of(left.preferredOrientation) : Optional.empty();
      }
   }

   @Nullable
   private BlockState checkConnections(
      BlockState state,
      RailingBlock.ConnectResult connectNorth,
      RailingBlock.ConnectResult connectEast,
      RailingBlock.ConnectResult connectSouth,
      RailingBlock.ConnectResult connectWest
   ) {
      Optional<Direction> straight = this.getPreferredStraight(connectNorth, connectSouth).or(() -> this.getPreferredStraight(connectEast, connectWest));
      if (straight.isPresent()) {
         return (BlockState)((BlockState)state.setValue(FACING, straight.get())).setValue(SHAPE, RailingBlock.Shape.SIDE);
      } else {
         Optional<Direction> innerTurn = this.getPreferredInnerTurn(connectNorth, connectEast, Direction.NORTH)
            .or(() -> this.getPreferredInnerTurn(connectEast, connectSouth, Direction.EAST))
            .or(() -> this.getPreferredInnerTurn(connectSouth, connectWest, Direction.SOUTH))
            .or(() -> this.getPreferredInnerTurn(connectWest, connectNorth, Direction.WEST));
         if (innerTurn.isPresent()) {
            return (BlockState)((BlockState)state.setValue(FACING, innerTurn.get())).setValue(SHAPE, RailingBlock.Shape.INNER_CORNER);
         } else {
            Optional<Direction> outerTurn = this.getPreferredOuterTurn(connectNorth, connectWest, Direction.NORTH)
               .or(() -> this.getPreferredOuterTurn(connectWest, connectSouth, Direction.WEST))
               .or(() -> this.getPreferredOuterTurn(connectSouth, connectEast, Direction.SOUTH))
               .or(() -> this.getPreferredOuterTurn(connectEast, connectNorth, Direction.EAST));
            return outerTurn.<BlockState>map(
                  direction -> (BlockState)((BlockState)state.setValue(FACING, direction)).setValue(SHAPE, RailingBlock.Shape.OUTER_CORNER)
               )
               .orElse(null);
         }
      }
   }

   public Optional<BlockState> checkSingle(BlockState state, RailingBlock.ConnectResult connect, Direction direction) {
      if (!connect.canConnect) {
         return Optional.empty();
      } else if (connect.strength == RailingBlock.ConnectionStrength.WEAK
         && ((Direction)state.getValue(FACING)).getAxis() == connect.preferredOrientation.getAxis()) {
         return Optional.of(
            (BlockState)((BlockState)state.setValue(SHAPE, RailingBlock.Shape.OUTER_CORNER)).setValue(FACING, connect.preferredOrientation.getCounterClockWise())
         );
      } else {
         return connect.preferredOrientation == direction.getCounterClockWise()
            ? Optional.of(
               (BlockState)((BlockState)state.setValue(SHAPE, RailingBlock.Shape.OUTER_CORNER)).setValue(FACING, connect.preferredOrientation.getCounterClockWise())
            )
            : Optional.of((BlockState)((BlockState)state.setValue(SHAPE, RailingBlock.Shape.OUTER_CORNER)).setValue(FACING, connect.preferredOrientation));
      }
   }

   @Nullable
   public BlockState checkSingles(
      BlockState state,
      RailingBlock.ConnectResult connectNorth,
      RailingBlock.ConnectResult connectEast,
      RailingBlock.ConnectResult connectSouth,
      RailingBlock.ConnectResult connectWest
   ) {
      return this.checkSingle(state, connectNorth, Direction.NORTH)
         .or(() -> this.checkSingle(state, connectEast, Direction.EAST))
         .or(() -> this.checkSingle(state, connectSouth, Direction.SOUTH))
         .or(() -> this.checkSingle(state, connectWest, Direction.WEST))
         .orElse(null);
   }

   public BlockState computeState(LevelReader level, BlockPos pos, BlockState state) {
      if (state == null) {
         return null;
      } else {
         BlockState stateNorth = level.getBlockState(pos.north());
         BlockState stateEast = level.getBlockState(pos.east());
         BlockState stateSouth = level.getBlockState(pos.south());
         BlockState stateWest = level.getBlockState(pos.west());
         RailingBlock.ConnectResult connectNorth = this.canConnect(level, state, Direction.NORTH, stateNorth, pos.north());
         RailingBlock.ConnectResult connectEast = this.canConnect(level, state, Direction.EAST, stateEast, pos.east());
         RailingBlock.ConnectResult connectSouth = this.canConnect(level, state, Direction.SOUTH, stateSouth, pos.south());
         RailingBlock.ConnectResult connectWest = this.canConnect(level, state, Direction.WEST, stateWest, pos.west());
         if (!connectNorth.canConnect && !connectEast.canConnect && !connectSouth.canConnect && !connectWest.canConnect) {
            return (BlockState)state.setValue(SHAPE, RailingBlock.Shape.POST);
         } else {
            BlockState strongConnection = this.checkConnections(
               state,
               connectNorth.filter(RailingBlock.ConnectionStrength.STRONG),
               connectEast.filter(RailingBlock.ConnectionStrength.STRONG),
               connectSouth.filter(RailingBlock.ConnectionStrength.STRONG),
               connectWest.filter(RailingBlock.ConnectionStrength.STRONG)
            );
            if (strongConnection != null) {
               return strongConnection;
            } else {
               BlockState weakConnection = this.checkConnections(state, connectNorth, connectEast, connectSouth, connectWest);
               if (weakConnection != null) {
                  return weakConnection;
               } else {
                  BlockState singleConnection = this.checkSingles(state, connectNorth, connectEast, connectSouth, connectWest);
                  return singleConnection != null ? singleConnection : (BlockState)state.setValue(SHAPE, RailingBlock.Shape.POST);
               }
            }
         }
      }
   }

   @Override
   public BlockState getStateForPlacement(BlockPlaceContext context) {
      FluidState fluidstate = context.getLevel().getFluidState(context.getClickedPos());
      boolean flag = fluidstate.getType() == Fluids.WATER;
      return (BlockState)this.computeState(context.getLevel(), context.getClickedPos(), super.getStateForPlacement(context)).setValue(WATERLOGGED, flag);
   }

   public FluidState getFluidState(BlockState state) {
      return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
   }

   public BlockState updateShape(BlockState state, Direction direction, BlockState otherState, LevelAccessor level, BlockPos pos, BlockPos otherPos) {
      if ((Boolean)state.getValue(WATERLOGGED)) {
         level.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
      }

      BlockState newState = super.updateShape(state, direction, otherState, level, pos, otherPos);
      if (direction != Direction.UP && direction != Direction.DOWN) {
         boolean fullyConnected = ((RailingBlock.Shape)newState.getValue(SHAPE))
               .getConnectionDirections((Direction)newState.getValue(FACING))
               .filter(connectionDirection -> connectionDirection != direction)
               .map(
                  connectionDirection -> this.canConnect(
                           level, newState, connectionDirection, level.getBlockState(pos.relative(connectionDirection)), pos.relative(connectionDirection)
                        )
                        .strength
               )
               .filter(strength -> strength == RailingBlock.ConnectionStrength.STRONG)
               .count()
            == 2L;
         return fullyConnected ? newState : this.computeState(level, pos, newState);
      } else {
         return newState;
      }
   }

   @Override
   public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
      return calculateShapes((Direction)state.getValue(FACING), ((RailingBlock.Shape)state.getValue(SHAPE)).getCollisionShape());
   }

   public VoxelShape getInteractionShape(BlockState state, BlockGetter level, BlockPos pos) {
      return calculateShapes((Direction)state.getValue(FACING), ((RailingBlock.Shape)state.getValue(SHAPE)).getInteractionShape());
   }

   @Override
   public VoxelShape getOcclusionShape(BlockState state, BlockGetter level, BlockPos pos) {
      return calculateShapes((Direction)state.getValue(FACING), ((RailingBlock.Shape)state.getValue(SHAPE)).getInteractionShape());
   }

   public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
      return calculateShapes((Direction)state.getValue(FACING), ((RailingBlock.Shape)state.getValue(SHAPE)).getInteractionShape());
   }

   public static record ConnectResult(boolean canConnect, Direction preferredOrientation, RailingBlock.ConnectionStrength strength) {
      private static final RailingBlock.ConnectResult NONE = new RailingBlock.ConnectResult(false, null, RailingBlock.ConnectionStrength.NONE);

      public static RailingBlock.ConnectResult direction(Direction preferredOrientation, RailingBlock.ConnectionStrength strength) {
         return strength == RailingBlock.ConnectionStrength.NONE ? NONE : new RailingBlock.ConnectResult(true, preferredOrientation, strength);
      }

      public static RailingBlock.ConnectResult none() {
         return NONE;
      }

      public RailingBlock.ConnectResult filter(RailingBlock.ConnectionStrength strength) {
         return this.strength.isWeakerThan(strength) ? NONE : this;
      }
   }

   public static enum ConnectionStrength {
      NONE,
      WEAK,
      STRONG;

      public boolean isWeakerThan(RailingBlock.ConnectionStrength strength) {
         return this.ordinal() < strength.ordinal();
      }
   }

   public static enum Shape implements StringRepresentable {
      POST("post", List.of(Direction.EAST, Direction.WEST), Direction.WEST, RailingBlock.POST_SHAPE, RailingBlock.POST_SHAPE_TALL),
      SIDE("side", List.of(Direction.EAST, Direction.WEST), Direction.WEST, RailingBlock.SIDING_SHAPE, RailingBlock.SIDING_SHAPE_TALL),
      INNER_CORNER("inner_corner", List.of(Direction.NORTH, Direction.WEST), Direction.WEST, RailingBlock.CORNER_SHAPE, RailingBlock.CORNER_SHAPE_TALL),
      OUTER_CORNER(
         "outer_corner",
         List.of(Direction.SOUTH, Direction.WEST),
         Direction.WEST,
         RailingBlock.POST_SHAPE.move(-0.375, 0.0, 0.0),
         RailingBlock.POST_SHAPE_TALL.move(-0.375, 0.0, 0.0)
      );

      private final String serializedName;
      private final List<Direction> connections;
      @Nullable
      private final Direction fixedDirection;
      private final VoxelShape interactionShape;
      private final VoxelShape collisionShape;

      private Shape(
         String serializedName, List<Direction> connections, @Nullable Direction fixedDirection, VoxelShape interactionShape, VoxelShape collisionShape
      ) {
         this.serializedName = serializedName;
         this.connections = connections;
         this.fixedDirection = fixedDirection;
         this.interactionShape = interactionShape;
         this.collisionShape = collisionShape;
      }

      @NotNull
      public String getSerializedName() {
         return this.serializedName;
      }

      public VoxelShape getInteractionShape() {
         return this.interactionShape;
      }

      public VoxelShape getCollisionShape() {
         return this.collisionShape;
      }

      private static Direction rotateByNorth(Direction direction, Direction facing) {
         return switch (facing) {
            case NORTH, UP, DOWN -> direction;
            case EAST -> direction.getClockWise();
            case SOUTH -> direction.getOpposite();
            case WEST -> direction.getCounterClockWise();
            default -> throw new IncompatibleClassChangeError();
         };
      }

      public Stream<Direction> getConnectionDirections(Direction facing) {
         return this.connections.stream().map(connection -> rotateByNorth(connection, facing));
      }

      public Optional<Direction> getFixedDirection(Direction facing) {
         return this.fixedDirection == null ? Optional.empty() : Optional.of(rotateByNorth(this.fixedDirection, facing));
      }
   }
}

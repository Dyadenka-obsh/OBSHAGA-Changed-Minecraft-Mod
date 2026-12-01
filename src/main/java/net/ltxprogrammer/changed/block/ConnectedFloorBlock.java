package net.ltxprogrammer.changed.block;

import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Stream;
import net.ltxprogrammer.changed.init.ChangedBlocks;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.Direction.Plane;
import net.minecraft.util.Mth;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.neoforged.neoforge.common.ItemAbilities;
import net.neoforged.neoforge.common.ItemAbility;
import org.jetbrains.annotations.Nullable;

public class ConnectedFloorBlock extends ChangedBlock {
   public static final IntegerProperty STATE = IntegerProperty.create("state", 0, 46);
   public static final List<ConnectedFloorBlock.CornerSet> STATE_CORNERS = ((com.google.common.collect.ImmutableList.Builder)Util.make(
         new com.google.common.collect.ImmutableList.Builder(),
         builder -> {
            builder.add(
               ConnectedFloorBlock.CornerSet.of(
                  ConnectedFloorBlock.CornerState.INNER,
                  ConnectedFloorBlock.CornerState.INNER,
                  ConnectedFloorBlock.CornerState.INNER,
                  ConnectedFloorBlock.CornerState.INNER
               )
            );
            builder.add(
               ConnectedFloorBlock.CornerSet.of(
                  ConnectedFloorBlock.CornerState.INNER,
                  ConnectedFloorBlock.CornerState.HORIZONTAL,
                  ConnectedFloorBlock.CornerState.INNER,
                  ConnectedFloorBlock.CornerState.HORIZONTAL
               )
            );
            builder.add(
               ConnectedFloorBlock.CornerSet.of(
                  ConnectedFloorBlock.CornerState.HORIZONTAL,
                  ConnectedFloorBlock.CornerState.HORIZONTAL,
                  ConnectedFloorBlock.CornerState.HORIZONTAL,
                  ConnectedFloorBlock.CornerState.HORIZONTAL
               )
            );
            builder.add(
               ConnectedFloorBlock.CornerSet.of(
                  ConnectedFloorBlock.CornerState.HORIZONTAL,
                  ConnectedFloorBlock.CornerState.INNER,
                  ConnectedFloorBlock.CornerState.HORIZONTAL,
                  ConnectedFloorBlock.CornerState.INNER
               )
            );
            builder.add(
               ConnectedFloorBlock.CornerSet.of(
                  ConnectedFloorBlock.CornerState.INNER,
                  ConnectedFloorBlock.CornerState.HORIZONTAL,
                  ConnectedFloorBlock.CornerState.VERTICAL,
                  ConnectedFloorBlock.CornerState.OUTER
               )
            );
            builder.add(
               ConnectedFloorBlock.CornerSet.of(
                  ConnectedFloorBlock.CornerState.HORIZONTAL,
                  ConnectedFloorBlock.CornerState.INNER,
                  ConnectedFloorBlock.CornerState.OUTER,
                  ConnectedFloorBlock.CornerState.VERTICAL
               )
            );
            builder.add(
               ConnectedFloorBlock.CornerSet.of(
                  ConnectedFloorBlock.CornerState.VERTICAL,
                  ConnectedFloorBlock.CornerState.OUTER,
                  ConnectedFloorBlock.CornerState.VERTICAL,
                  ConnectedFloorBlock.CornerState.OUTER
               )
            );
            builder.add(
               ConnectedFloorBlock.CornerSet.of(
                  ConnectedFloorBlock.CornerState.HORIZONTAL,
                  ConnectedFloorBlock.CornerState.HORIZONTAL,
                  ConnectedFloorBlock.CornerState.OUTER,
                  ConnectedFloorBlock.CornerState.OUTER
               )
            );
            builder.add(
               ConnectedFloorBlock.CornerSet.of(
                  ConnectedFloorBlock.CornerState.OUTER,
                  ConnectedFloorBlock.CornerState.NONE,
                  ConnectedFloorBlock.CornerState.OUTER,
                  ConnectedFloorBlock.CornerState.OUTER
               )
            );
            builder.add(
               ConnectedFloorBlock.CornerSet.of(
                  ConnectedFloorBlock.CornerState.OUTER,
                  ConnectedFloorBlock.CornerState.OUTER,
                  ConnectedFloorBlock.CornerState.OUTER,
                  ConnectedFloorBlock.CornerState.NONE
               )
            );
            builder.add(
               ConnectedFloorBlock.CornerSet.of(
                  ConnectedFloorBlock.CornerState.NONE,
                  ConnectedFloorBlock.CornerState.OUTER,
                  ConnectedFloorBlock.CornerState.NONE,
                  ConnectedFloorBlock.CornerState.OUTER
               )
            );
            builder.add(
               ConnectedFloorBlock.CornerSet.of(
                  ConnectedFloorBlock.CornerState.NONE,
                  ConnectedFloorBlock.CornerState.NONE,
                  ConnectedFloorBlock.CornerState.OUTER,
                  ConnectedFloorBlock.CornerState.OUTER
               )
            );
            builder.add(
               ConnectedFloorBlock.CornerSet.of(
                  ConnectedFloorBlock.CornerState.INNER,
                  ConnectedFloorBlock.CornerState.INNER,
                  ConnectedFloorBlock.CornerState.VERTICAL,
                  ConnectedFloorBlock.CornerState.VERTICAL
               )
            );
            builder.add(
               ConnectedFloorBlock.CornerSet.of(
                  ConnectedFloorBlock.CornerState.INNER,
                  ConnectedFloorBlock.CornerState.HORIZONTAL,
                  ConnectedFloorBlock.CornerState.VERTICAL,
                  ConnectedFloorBlock.CornerState.NONE
               )
            );
            builder.add(
               ConnectedFloorBlock.CornerSet.of(
                  ConnectedFloorBlock.CornerState.HORIZONTAL,
                  ConnectedFloorBlock.CornerState.HORIZONTAL,
                  ConnectedFloorBlock.CornerState.NONE,
                  ConnectedFloorBlock.CornerState.NONE
               )
            );
            builder.add(
               ConnectedFloorBlock.CornerSet.of(
                  ConnectedFloorBlock.CornerState.HORIZONTAL,
                  ConnectedFloorBlock.CornerState.INNER,
                  ConnectedFloorBlock.CornerState.NONE,
                  ConnectedFloorBlock.CornerState.VERTICAL
               )
            );
            builder.add(
               ConnectedFloorBlock.CornerSet.of(
                  ConnectedFloorBlock.CornerState.VERTICAL,
                  ConnectedFloorBlock.CornerState.OUTER,
                  ConnectedFloorBlock.CornerState.INNER,
                  ConnectedFloorBlock.CornerState.HORIZONTAL
               )
            );
            builder.add(
               ConnectedFloorBlock.CornerSet.of(
                  ConnectedFloorBlock.CornerState.OUTER,
                  ConnectedFloorBlock.CornerState.VERTICAL,
                  ConnectedFloorBlock.CornerState.HORIZONTAL,
                  ConnectedFloorBlock.CornerState.INNER
               )
            );
            builder.add(
               ConnectedFloorBlock.CornerSet.of(
                  ConnectedFloorBlock.CornerState.OUTER,
                  ConnectedFloorBlock.CornerState.OUTER,
                  ConnectedFloorBlock.CornerState.HORIZONTAL,
                  ConnectedFloorBlock.CornerState.HORIZONTAL
               )
            );
            builder.add(
               ConnectedFloorBlock.CornerSet.of(
                  ConnectedFloorBlock.CornerState.OUTER,
                  ConnectedFloorBlock.CornerState.VERTICAL,
                  ConnectedFloorBlock.CornerState.OUTER,
                  ConnectedFloorBlock.CornerState.VERTICAL
               )
            );
            builder.add(
               ConnectedFloorBlock.CornerSet.of(
                  ConnectedFloorBlock.CornerState.NONE,
                  ConnectedFloorBlock.CornerState.OUTER,
                  ConnectedFloorBlock.CornerState.OUTER,
                  ConnectedFloorBlock.CornerState.OUTER
               )
            );
            builder.add(
               ConnectedFloorBlock.CornerSet.of(
                  ConnectedFloorBlock.CornerState.OUTER,
                  ConnectedFloorBlock.CornerState.OUTER,
                  ConnectedFloorBlock.CornerState.NONE,
                  ConnectedFloorBlock.CornerState.OUTER
               )
            );
            builder.add(
               ConnectedFloorBlock.CornerSet.of(
                  ConnectedFloorBlock.CornerState.OUTER,
                  ConnectedFloorBlock.CornerState.OUTER,
                  ConnectedFloorBlock.CornerState.NONE,
                  ConnectedFloorBlock.CornerState.NONE
               )
            );
            builder.add(
               ConnectedFloorBlock.CornerSet.of(
                  ConnectedFloorBlock.CornerState.OUTER,
                  ConnectedFloorBlock.CornerState.NONE,
                  ConnectedFloorBlock.CornerState.OUTER,
                  ConnectedFloorBlock.CornerState.NONE
               )
            );
            builder.add(
               ConnectedFloorBlock.CornerSet.of(
                  ConnectedFloorBlock.CornerState.VERTICAL,
                  ConnectedFloorBlock.CornerState.VERTICAL,
                  ConnectedFloorBlock.CornerState.VERTICAL,
                  ConnectedFloorBlock.CornerState.VERTICAL
               )
            );
            builder.add(
               ConnectedFloorBlock.CornerSet.of(
                  ConnectedFloorBlock.CornerState.VERTICAL,
                  ConnectedFloorBlock.CornerState.NONE,
                  ConnectedFloorBlock.CornerState.VERTICAL,
                  ConnectedFloorBlock.CornerState.NONE
               )
            );
            builder.add(
               ConnectedFloorBlock.CornerSet.of(
                  ConnectedFloorBlock.CornerState.NONE,
                  ConnectedFloorBlock.CornerState.NONE,
                  ConnectedFloorBlock.CornerState.NONE,
                  ConnectedFloorBlock.CornerState.NONE
               )
            );
            builder.add(
               ConnectedFloorBlock.CornerSet.of(
                  ConnectedFloorBlock.CornerState.NONE,
                  ConnectedFloorBlock.CornerState.VERTICAL,
                  ConnectedFloorBlock.CornerState.NONE,
                  ConnectedFloorBlock.CornerState.VERTICAL
               )
            );
            builder.add(
               ConnectedFloorBlock.CornerSet.of(
                  ConnectedFloorBlock.CornerState.VERTICAL,
                  ConnectedFloorBlock.CornerState.OUTER,
                  ConnectedFloorBlock.CornerState.VERTICAL,
                  ConnectedFloorBlock.CornerState.NONE
               )
            );
            builder.add(
               ConnectedFloorBlock.CornerSet.of(
                  ConnectedFloorBlock.CornerState.HORIZONTAL,
                  ConnectedFloorBlock.CornerState.HORIZONTAL,
                  ConnectedFloorBlock.CornerState.NONE,
                  ConnectedFloorBlock.CornerState.OUTER
               )
            );
            builder.add(
               ConnectedFloorBlock.CornerSet.of(
                  ConnectedFloorBlock.CornerState.VERTICAL,
                  ConnectedFloorBlock.CornerState.NONE,
                  ConnectedFloorBlock.CornerState.VERTICAL,
                  ConnectedFloorBlock.CornerState.OUTER
               )
            );
            builder.add(
               ConnectedFloorBlock.CornerSet.of(
                  ConnectedFloorBlock.CornerState.HORIZONTAL,
                  ConnectedFloorBlock.CornerState.HORIZONTAL,
                  ConnectedFloorBlock.CornerState.OUTER,
                  ConnectedFloorBlock.CornerState.NONE
               )
            );
            builder.add(
               ConnectedFloorBlock.CornerSet.of(
                  ConnectedFloorBlock.CornerState.NONE,
                  ConnectedFloorBlock.CornerState.NONE,
                  ConnectedFloorBlock.CornerState.NONE,
                  ConnectedFloorBlock.CornerState.OUTER
               )
            );
            builder.add(
               ConnectedFloorBlock.CornerSet.of(
                  ConnectedFloorBlock.CornerState.NONE,
                  ConnectedFloorBlock.CornerState.NONE,
                  ConnectedFloorBlock.CornerState.OUTER,
                  ConnectedFloorBlock.CornerState.NONE
               )
            );
            builder.add(
               ConnectedFloorBlock.CornerSet.of(
                  ConnectedFloorBlock.CornerState.OUTER,
                  ConnectedFloorBlock.CornerState.NONE,
                  ConnectedFloorBlock.CornerState.NONE,
                  ConnectedFloorBlock.CornerState.OUTER
               )
            );
            builder.add(
               ConnectedFloorBlock.CornerSet.of(
                  ConnectedFloorBlock.CornerState.NONE,
                  ConnectedFloorBlock.CornerState.OUTER,
                  ConnectedFloorBlock.CornerState.OUTER,
                  ConnectedFloorBlock.CornerState.NONE
               )
            );
            builder.add(
               ConnectedFloorBlock.CornerSet.of(
                  ConnectedFloorBlock.CornerState.VERTICAL,
                  ConnectedFloorBlock.CornerState.VERTICAL,
                  ConnectedFloorBlock.CornerState.INNER,
                  ConnectedFloorBlock.CornerState.INNER
               )
            );
            builder.add(
               ConnectedFloorBlock.CornerSet.of(
                  ConnectedFloorBlock.CornerState.VERTICAL,
                  ConnectedFloorBlock.CornerState.NONE,
                  ConnectedFloorBlock.CornerState.INNER,
                  ConnectedFloorBlock.CornerState.HORIZONTAL
               )
            );
            builder.add(
               ConnectedFloorBlock.CornerSet.of(
                  ConnectedFloorBlock.CornerState.NONE,
                  ConnectedFloorBlock.CornerState.NONE,
                  ConnectedFloorBlock.CornerState.HORIZONTAL,
                  ConnectedFloorBlock.CornerState.HORIZONTAL
               )
            );
            builder.add(
               ConnectedFloorBlock.CornerSet.of(
                  ConnectedFloorBlock.CornerState.NONE,
                  ConnectedFloorBlock.CornerState.VERTICAL,
                  ConnectedFloorBlock.CornerState.HORIZONTAL,
                  ConnectedFloorBlock.CornerState.INNER
               )
            );
            builder.add(
               ConnectedFloorBlock.CornerSet.of(
                  ConnectedFloorBlock.CornerState.OUTER,
                  ConnectedFloorBlock.CornerState.NONE,
                  ConnectedFloorBlock.CornerState.HORIZONTAL,
                  ConnectedFloorBlock.CornerState.HORIZONTAL
               )
            );
            builder.add(
               ConnectedFloorBlock.CornerSet.of(
                  ConnectedFloorBlock.CornerState.NONE,
                  ConnectedFloorBlock.CornerState.VERTICAL,
                  ConnectedFloorBlock.CornerState.OUTER,
                  ConnectedFloorBlock.CornerState.VERTICAL
               )
            );
            builder.add(
               ConnectedFloorBlock.CornerSet.of(
                  ConnectedFloorBlock.CornerState.NONE,
                  ConnectedFloorBlock.CornerState.OUTER,
                  ConnectedFloorBlock.CornerState.HORIZONTAL,
                  ConnectedFloorBlock.CornerState.HORIZONTAL
               )
            );
            builder.add(
               ConnectedFloorBlock.CornerSet.of(
                  ConnectedFloorBlock.CornerState.OUTER,
                  ConnectedFloorBlock.CornerState.VERTICAL,
                  ConnectedFloorBlock.CornerState.NONE,
                  ConnectedFloorBlock.CornerState.VERTICAL
               )
            );
            builder.add(
               ConnectedFloorBlock.CornerSet.of(
                  ConnectedFloorBlock.CornerState.NONE,
                  ConnectedFloorBlock.CornerState.OUTER,
                  ConnectedFloorBlock.CornerState.NONE,
                  ConnectedFloorBlock.CornerState.NONE
               )
            );
            builder.add(
               ConnectedFloorBlock.CornerSet.of(
                  ConnectedFloorBlock.CornerState.OUTER,
                  ConnectedFloorBlock.CornerState.NONE,
                  ConnectedFloorBlock.CornerState.NONE,
                  ConnectedFloorBlock.CornerState.NONE
               )
            );
            builder.add(
               ConnectedFloorBlock.CornerSet.of(
                  ConnectedFloorBlock.CornerState.OUTER,
                  ConnectedFloorBlock.CornerState.OUTER,
                  ConnectedFloorBlock.CornerState.OUTER,
                  ConnectedFloorBlock.CornerState.OUTER
               )
            );
         }
      ))
      .build();

   private int getRotateC90(int state) {
      return switch (state) {
         case 1 -> 12;
         case 2 -> 24;
         case 3 -> 36;
         case 4 -> 5;
         case 5 -> 17;
         case 6 -> 7;
         case 7 -> 19;
         case 8 -> 9;
         case 9 -> 21;
         case 10 -> 11;
         case 11 -> 23;
         case 12 -> 3;
         case 13 -> 15;
         case 14 -> 27;
         case 15 -> 39;
         case 16 -> 4;
         case 17 -> 16;
         case 18 -> 6;
         case 19 -> 18;
         case 20 -> 8;
         case 21 -> 20;
         case 22 -> 10;
         case 23 -> 22;
         case 24 -> 2;
         case 25 -> 14;
         default -> state;
         case 27 -> 38;
         case 28 -> 29;
         case 29 -> 41;
         case 30 -> 31;
         case 31 -> 43;
         case 32 -> 33;
         case 33 -> 45;
         case 34 -> 35;
         case 35 -> 34;
         case 36 -> 1;
         case 37 -> 13;
         case 38 -> 25;
         case 39 -> 37;
         case 40 -> 28;
         case 41 -> 40;
         case 42 -> 30;
         case 43 -> 41;
         case 44 -> 32;
         case 45 -> 44;
      };
   }

   private int getRotate180(int state) {
      return this.getRotateC90(this.getRotateC90(state));
   }

   private int getRotateCC90(int state) {
      return this.getRotate180(this.getRotateC90(state));
   }

   private int calculateRotate(Rotation rotation, int state) {
      if (rotation == Rotation.NONE) {
         return state;
      } else {
         return switch (rotation) {
            case CLOCKWISE_90 -> this.getRotateC90(state);
            case CLOCKWISE_180 -> this.getRotate180(state);
            case COUNTERCLOCKWISE_90 -> this.getRotateCC90(state);
            default -> state;
         };
      }
   }

   private int getMirrorAcrossX(int state) {
      return switch (state) {
         case 4 -> 16;
         case 5 -> 17;
         default -> state;
         case 7 -> 18;
         case 8 -> 9;
         case 9 -> 8;
         case 11 -> 22;
         case 12 -> 36;
         case 13 -> 37;
         case 14 -> 38;
         case 15 -> 39;
         case 16 -> 4;
         case 17 -> 5;
         case 18 -> 7;
         case 20 -> 21;
         case 21 -> 20;
         case 22 -> 11;
         case 28 -> 30;
         case 29 -> 42;
         case 30 -> 28;
         case 31 -> 40;
         case 32 -> 44;
         case 33 -> 45;
         case 34 -> 35;
         case 35 -> 34;
         case 36 -> 12;
         case 37 -> 13;
         case 38 -> 14;
         case 39 -> 15;
         case 40 -> 31;
         case 41 -> 43;
         case 42 -> 29;
         case 43 -> 41;
         case 44 -> 32;
         case 45 -> 33;
      };
   }

   private int getMirrorAcrossY(int state) {
      return this.getRotateCC90(this.getMirrorAcrossX(this.getRotateC90(state)));
   }

   private int calculateMirror(Mirror mirror, int state) {
      return switch (mirror) {
         case FRONT_BACK -> this.getMirrorAcrossX(state);
         case LEFT_RIGHT -> this.getMirrorAcrossY(state);
         default -> state;
      };
   }

   private int computeFromCornerStates(
      ConnectedFloorBlock.CornerState topLeft,
      ConnectedFloorBlock.CornerState topRight,
      ConnectedFloorBlock.CornerState bottomLeft,
      ConnectedFloorBlock.CornerState bottomRight
   ) {
      for (int index = 0; index < STATE_CORNERS.size(); index++) {
         ConnectedFloorBlock.CornerSet set = STATE_CORNERS.get(index);
         if (set.topLeft == topLeft && set.topRight == topRight && set.bottomLeft == bottomLeft && set.bottomRight == bottomRight) {
            return index;
         }
      }

      throw new IllegalStateException();
   }

   private ConnectedFloorBlock.CornerSet getCornerSet(int state) {
      return STATE_CORNERS.get(state);
   }

   private boolean isConnected(int state, BlockPos thisPos, BlockPos otherPos) {
      ConnectedFloorBlock.CornerSet set = this.getCornerSet(state);
      ConnectedFloorBlock.CornerState topLeft = set.topLeft;
      ConnectedFloorBlock.CornerState topRight = set.topRight;
      ConnectedFloorBlock.CornerState bottomLeft = set.bottomLeft;
      ConnectedFloorBlock.CornerState bottomRight = set.bottomRight;
      int zOffset = otherPos.getZ() - thisPos.getZ();
      int xOffset = otherPos.getX() - thisPos.getX();
      if (zOffset == Direction.NORTH.getStepZ() && xOffset == 0) {
         return topLeft.isVertical() || topRight.isVertical();
      } else if (zOffset == 0 && xOffset == Direction.EAST.getStepX()) {
         return topRight.isHorizontal() || bottomRight.isHorizontal();
      } else if (zOffset == Direction.SOUTH.getStepZ() && xOffset == 0) {
         return bottomLeft.isVertical() || bottomRight.isVertical();
      } else if (zOffset == 0 && xOffset == Direction.WEST.getStepX()) {
         return topLeft.isHorizontal() || bottomLeft.isHorizontal();
      } else if (zOffset == Direction.NORTH.getStepZ() && xOffset == Direction.WEST.getStepX()) {
         return topLeft.isCorner();
      } else if (zOffset == Direction.NORTH.getStepZ() && xOffset == Direction.EAST.getStepX()) {
         return topRight.isCorner();
      } else if (zOffset == Direction.SOUTH.getStepZ() && xOffset == Direction.EAST.getStepX()) {
         return bottomRight.isCorner();
      } else {
         return zOffset == Direction.SOUTH.getStepZ() && xOffset == Direction.WEST.getStepX() ? bottomLeft.isCorner() : false;
      }
   }

   private Stream<BlockPos> getConnected(BlockState state, BlockPos thisPos) {
      BlockPos north = thisPos.north();
      BlockPos east = thisPos.east();
      BlockPos south = thisPos.south();
      BlockPos west = thisPos.west();
      return Stream.of(north, north.east(), east, south.east(), south, south.west(), west, north.west())
         .filter(otherPos -> this.isConnected((Integer)state.getValue(STATE), thisPos, otherPos));
   }

   private Stream<BlockPos> getNotConnected(BlockState state, BlockPos thisPos) {
      BlockPos north = thisPos.north();
      BlockPos east = thisPos.east();
      BlockPos south = thisPos.south();
      BlockPos west = thisPos.west();
      return Stream.of(north, north.east(), east, south.east(), south, south.west(), west, north.west())
         .filter(otherPos -> !this.isConnected((Integer)state.getValue(STATE), thisPos, otherPos));
   }

   private boolean shouldConsiderBlock(BlockPos thisPos, BlockPos otherPos) {
      int zOffset = otherPos.getZ() - thisPos.getZ();
      int xOffset = otherPos.getX() - thisPos.getX();
      return zOffset == 0 && xOffset == 0 ? false : Mth.abs(zOffset) <= 1 && Mth.abs(xOffset) <= 1;
   }

   private int setBlockToState(int state, BlockPos thisPos, BlockPos otherPos, boolean value) {
      ConnectedFloorBlock.CornerSet set = this.getCornerSet(state);
      ConnectedFloorBlock.CornerState topLeft = set.topLeft;
      ConnectedFloorBlock.CornerState topRight = set.topRight;
      ConnectedFloorBlock.CornerState bottomLeft = set.bottomLeft;
      ConnectedFloorBlock.CornerState bottomRight = set.bottomRight;
      int zOffset = otherPos.getZ() - thisPos.getZ();
      int xOffset = otherPos.getX() - thisPos.getX();
      if (zOffset == Direction.NORTH.getStepZ() && xOffset == 0) {
         topLeft = topLeft.setVertical(value);
         topRight = topRight.setVertical(value);
      } else if (zOffset == 0 && xOffset == Direction.EAST.getStepX()) {
         topRight = topRight.setHorizontal(value);
         bottomRight = bottomRight.setHorizontal(value);
      } else if (zOffset == Direction.SOUTH.getStepZ() && xOffset == 0) {
         bottomLeft = bottomLeft.setVertical(value);
         bottomRight = bottomRight.setVertical(value);
      } else if (zOffset == 0 && xOffset == Direction.WEST.getStepX()) {
         topLeft = topLeft.setHorizontal(value);
         bottomLeft = bottomLeft.setHorizontal(value);
      } else if (zOffset == Direction.NORTH.getStepZ() && xOffset == Direction.WEST.getStepX()) {
         topLeft = topLeft.setCorner(value);
      } else if (zOffset == Direction.NORTH.getStepZ() && xOffset == Direction.EAST.getStepX()) {
         topRight = topRight.setCorner(value);
      } else if (zOffset == Direction.SOUTH.getStepZ() && xOffset == Direction.EAST.getStepX()) {
         bottomRight = bottomRight.setCorner(value);
      } else if (zOffset == Direction.SOUTH.getStepZ() && xOffset == Direction.WEST.getStepX()) {
         bottomLeft = bottomLeft.setCorner(value);
      }

      return this.computeFromCornerStates(topLeft, topRight, bottomLeft, bottomRight);
   }

   public ConnectedFloorBlock(Properties properties) {
      super(properties.hasPostProcess(ChangedBlocks::always));
      this.registerDefaultState((BlockState)((BlockState)this.stateDefinition.any()).setValue(STATE, 0));
   }

   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      super.createBlockStateDefinition(builder);
      builder.add(new Property[]{STATE});
   }

   private boolean connectsTo(BlockState blockState) {
      return blockState.is(this);
   }

   private BlockState attachToOtherState(BlockState current, BlockPos thisPos, BlockState otherState, BlockPos blockPosOther) {
      AtomicInteger atomic = new AtomicInteger((Integer)current.getValue(STATE));
      if (this.connectsTo(otherState)) {
         atomic.getAndUpdate(state -> this.setBlockToState(state, thisPos, blockPosOther, true));
         this.getNotConnected(otherState, blockPosOther)
            .filter(other -> this.shouldConsiderBlock(thisPos, other))
            .filter(other -> Mth.abs((other.getX() - thisPos.getX()) * (other.getZ() - thisPos.getZ())) == 1)
            .forEach(otherPos -> atomic.getAndUpdate(state -> this.setBlockToState(state, thisPos, otherPos, false)));
         this.getConnected(otherState, blockPosOther)
            .filter(other -> this.shouldConsiderBlock(thisPos, other))
            .forEach(otherPos -> atomic.getAndUpdate(state -> this.setBlockToState(state, thisPos, otherPos, true)));
         return (BlockState)current.setValue(STATE, atomic.getAcquire());
      } else {
         return current;
      }
   }

   public BlockState getStateForPlacement(BlockPlaceContext context) {
      if (Plane.HORIZONTAL.test(context.getClickedFace()) && (context.getPlayer() == null || !context.getPlayer().isShiftKeyDown())) {
         BlockPos clickPos = context.getClickedPos();
         BlockPos blockPosOther = context.getClickedPos().relative(context.getClickedFace().getOpposite());
         BlockState otherState = context.getLevel().getBlockState(blockPosOther);
         return this.attachToOtherState(this.defaultBlockState(), clickPos, otherState, blockPosOther);
      } else {
         return super.getStateForPlacement(context);
      }
   }

   public BlockState rotate(BlockState state, Rotation direction) {
      switch (direction) {
         case NONE:
            return state;
         default:
            return (BlockState)state.setValue(STATE, this.calculateRotate(direction, (Integer)state.getValue(STATE)));
      }
   }

   public BlockState mirror(BlockState blockState, Mirror mirror) {
      switch (mirror) {
         case NONE:
            return blockState;
         default:
            return (BlockState)blockState.setValue(STATE, this.calculateMirror(mirror, (Integer)blockState.getValue(STATE)));
      }
   }

   public BlockState updateShape(
      BlockState blockState, Direction direction, BlockState blockStateOther, LevelAccessor level, BlockPos blockPos, BlockPos blockPosOther
   ) {
      if (direction.getAxis() == Axis.Y) {
         return super.updateShape(blockState, direction, blockStateOther, level, blockPos, blockPosOther);
      } else {
         int currentState = (Integer)blockState.getValue(STATE);
         if (this.isConnected(currentState, blockPos, blockPosOther)) {
            if (!this.connectsTo(blockStateOther)) {
               currentState = this.setBlockToState(currentState, blockPos, blockPosOther, false);
            } else {
               currentState = (Integer)this.attachToOtherState(blockState, blockPos, blockStateOther, blockPosOther).getValue(STATE);
            }
         } else if (this.connectsTo(blockStateOther) && this.getConnected(blockStateOther, blockPosOther).anyMatch(blockPos::equals)) {
            currentState = (Integer)this.attachToOtherState(blockState, blockPos, blockStateOther, blockPosOther).getValue(STATE);
         }

         return super.updateShape((BlockState)blockState.setValue(STATE, currentState), direction, blockStateOther, level, blockPos, blockPosOther);
      }
   }

   @Nullable
   @Override
   public BlockState getToolModifiedState(BlockState state, UseOnContext context, ItemAbility itemAbility, boolean simulate) {
      if (itemAbility != ItemAbilities.AXE_SCRAPE) {
         return super.getToolModifiedState(state, context, itemAbility, simulate);
      } else {
         BlockState nextState = state;

         for (Direction direction : Plane.HORIZONTAL) {
            BlockPos otherPos = context.getClickedPos().relative(direction);
            nextState = this.attachToOtherState(nextState, context.getClickedPos(), context.getLevel().getBlockState(otherPos), otherPos);
         }

         return state != nextState ? nextState : super.getToolModifiedState(state, context, itemAbility, simulate);
      }
   }

   public static record CornerSet(
      ConnectedFloorBlock.CornerState topLeft,
      ConnectedFloorBlock.CornerState topRight,
      ConnectedFloorBlock.CornerState bottomLeft,
      ConnectedFloorBlock.CornerState bottomRight
   ) {
      public static ConnectedFloorBlock.CornerSet of(
         ConnectedFloorBlock.CornerState topLeft,
         ConnectedFloorBlock.CornerState topRight,
         ConnectedFloorBlock.CornerState bottomLeft,
         ConnectedFloorBlock.CornerState bottomRight
      ) {
         return new ConnectedFloorBlock.CornerSet(topLeft, topRight, bottomLeft, bottomRight);
      }
   }

   public static enum CornerState {
      INNER(0),
      NONE(1),
      VERTICAL(2),
      HORIZONTAL(3),
      OUTER(4);

      public final int stateIndex;

      private CornerState(int stateIndex) {
         this.stateIndex = stateIndex;
      }

      public static ConnectedFloorBlock.CornerState fromBoolean(boolean vertical, boolean horizontal, boolean corner) {
         if (vertical && horizontal) {
            return corner ? NONE : OUTER;
         } else if (vertical) {
            return VERTICAL;
         } else {
            return horizontal ? HORIZONTAL : INNER;
         }
      }

      public ConnectedFloorBlock.CornerState setVertical(boolean vertical) {
         return switch (this) {
            case INNER, VERTICAL -> vertical ? VERTICAL : INNER;
            case OUTER, HORIZONTAL -> vertical ? OUTER : HORIZONTAL;
            case NONE -> vertical ? NONE : HORIZONTAL;
         };
      }

      public ConnectedFloorBlock.CornerState setHorizontal(boolean horizontal) {
         return switch (this) {
            case INNER, HORIZONTAL -> horizontal ? HORIZONTAL : INNER;
            case VERTICAL, OUTER -> horizontal ? OUTER : VERTICAL;
            case NONE -> horizontal ? NONE : VERTICAL;
         };
      }

      public ConnectedFloorBlock.CornerState setCorner(boolean corner) {
         return switch (this) {
            case OUTER, NONE -> corner ? NONE : OUTER;
            default -> this;
         };
      }

      public boolean isHorizontal() {
         return switch (this) {
            case OUTER, HORIZONTAL, NONE -> true;
            default -> false;
         };
      }

      public boolean isVertical() {
         return switch (this) {
            case VERTICAL, OUTER, NONE -> true;
            default -> false;
         };
      }

      public boolean isCorner() {
         return this == NONE;
      }

      public boolean wantsCorner() {
         return switch (this) {
            case OUTER, NONE -> true;
            default -> false;
         };
      }
   }
}

package net.ltxprogrammer.changed.block;

import java.util.Collection;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.util.StringRepresentable;
import org.jetbrains.annotations.NotNull;

public enum QuarterSection implements StringRepresentable {
   BOTTOM_LEFT("bottom_left"),
   TOP_LEFT("top_left"),
   TOP_RIGHT("top_right"),
   BOTTOM_RIGHT("bottom_right");

   private final String serialName;

   private QuarterSection(String serialName) {
      this.serialName = serialName;
   }

   @NotNull
   public String getSerializedName() {
      return this.serialName;
   }

   public boolean isLeft() {
      return this == BOTTOM_LEFT || this == TOP_LEFT;
   }

   public boolean isRight() {
      return this == BOTTOM_RIGHT || this == TOP_RIGHT;
   }

   public boolean isBottom() {
      return this == BOTTOM_LEFT || this == BOTTOM_RIGHT;
   }

   public boolean isTop() {
      return this == TOP_LEFT || this == TOP_RIGHT;
   }

   @NotNull
   public Collection<QuarterSection> getOtherValues() {
      return switch (this) {
         case BOTTOM_LEFT -> Set.of(TOP_LEFT, TOP_RIGHT, BOTTOM_RIGHT);
         case TOP_LEFT -> Set.of(BOTTOM_LEFT, TOP_RIGHT, BOTTOM_RIGHT);
         case TOP_RIGHT -> Set.of(BOTTOM_LEFT, TOP_LEFT, BOTTOM_RIGHT);
         case BOTTOM_RIGHT -> Set.of(BOTTOM_LEFT, TOP_LEFT, TOP_RIGHT);
      };
   }

   @NotNull
   public BlockPos getRelative(BlockPos current, Direction facing, QuarterSection other) {
      if (other != this && facing.getAxis() != Axis.Y) {
         int x = this.isLeft() == other.isLeft() ? 0 : (this.isLeft() ? 1 : -1);
         int y = this.isBottom() == other.isBottom() ? 0 : (this.isBottom() ? 1 : -1);

         return switch (facing) {
            case NORTH -> current.offset(-x, y, 0);
            case EAST -> current.offset(0, y, -x);
            case SOUTH -> current.offset(x, y, 0);
            case WEST -> current.offset(0, y, x);
            default -> current;
         };
      } else {
         return current;
      }
   }

   public boolean isOnAxis(QuarterSection other, Direction facing, Axis axis) {
      if (this == other) {
         return true;
      } else {
         return switch (axis) {
            case X -> {
               switch (facing) {
                  case NORTH:
                  case SOUTH:
                     yield this.isBottom() == other.isBottom();
                  default:
                     yield false;
               }
            }
            case Y -> this.isBottom() == other.isTop() && this.isLeft() == other.isLeft();
            case Z -> {
               switch (facing) {
                  case EAST:
                  case WEST:
                     yield this.isBottom() == other.isBottom();
                  default:
                     yield false;
               }
            }
            default -> throw new IncompatibleClassChangeError();
         };
      }
   }

   public QuarterSection getHorizontalNeighbor() {
      return switch (this) {
         case BOTTOM_LEFT -> BOTTOM_RIGHT;
         case TOP_LEFT -> TOP_RIGHT;
         case TOP_RIGHT -> TOP_LEFT;
         case BOTTOM_RIGHT -> BOTTOM_LEFT;
      };
   }
}

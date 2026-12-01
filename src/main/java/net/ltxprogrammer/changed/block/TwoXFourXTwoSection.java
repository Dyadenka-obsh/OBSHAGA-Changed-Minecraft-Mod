package net.ltxprogrammer.changed.block;

import java.util.Arrays;
import java.util.Collection;
import java.util.stream.Collectors;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.core.Direction.Axis;
import net.minecraft.util.StringRepresentable;
import org.jetbrains.annotations.NotNull;

public enum TwoXFourXTwoSection implements StringRepresentable {
   BACK_BOTTOM_LEFT("back_bottom_left", TwoXFourXTwoSection.ZAxis.BACK, TwoXFourXTwoSection.YAxis.BOTTOM, TwoXFourXTwoSection.XAxis.LEFT),
   BACK_TOP_LEFT("back_top_left", TwoXFourXTwoSection.ZAxis.BACK, TwoXFourXTwoSection.YAxis.TOP, TwoXFourXTwoSection.XAxis.LEFT),
   BACK_TOP_MIDDLE_LEFT("back_top_middle_left", TwoXFourXTwoSection.ZAxis.BACK, TwoXFourXTwoSection.YAxis.TOP, TwoXFourXTwoSection.XAxis.MIDDLE_LEFT),
   BACK_TOP_MIDDLE_RIGHT("back_top_middle_right", TwoXFourXTwoSection.ZAxis.BACK, TwoXFourXTwoSection.YAxis.TOP, TwoXFourXTwoSection.XAxis.MIDDLE_RIGHT),
   BACK_TOP_RIGHT("back_top_right", TwoXFourXTwoSection.ZAxis.BACK, TwoXFourXTwoSection.YAxis.TOP, TwoXFourXTwoSection.XAxis.RIGHT),
   BACK_BOTTOM_RIGHT("back_bottom_right", TwoXFourXTwoSection.ZAxis.BACK, TwoXFourXTwoSection.YAxis.BOTTOM, TwoXFourXTwoSection.XAxis.RIGHT),
   BACK_BOTTOM_MIDDLE_LEFT("back_bottom_middle_left", TwoXFourXTwoSection.ZAxis.BACK, TwoXFourXTwoSection.YAxis.BOTTOM, TwoXFourXTwoSection.XAxis.MIDDLE_LEFT),
   BACK_BOTTOM_MIDDLE_RIGHT(
      "back_bottom_middle_right", TwoXFourXTwoSection.ZAxis.BACK, TwoXFourXTwoSection.YAxis.BOTTOM, TwoXFourXTwoSection.XAxis.MIDDLE_RIGHT
   ),
   FRONT_BOTTOM_LEFT("front_bottom_left", TwoXFourXTwoSection.ZAxis.FRONT, TwoXFourXTwoSection.YAxis.BOTTOM, TwoXFourXTwoSection.XAxis.LEFT),
   FRONT_TOP_LEFT("front_top_left", TwoXFourXTwoSection.ZAxis.FRONT, TwoXFourXTwoSection.YAxis.TOP, TwoXFourXTwoSection.XAxis.LEFT),
   FRONT_TOP_MIDDLE_LEFT("front_top_middle_left", TwoXFourXTwoSection.ZAxis.FRONT, TwoXFourXTwoSection.YAxis.TOP, TwoXFourXTwoSection.XAxis.MIDDLE_LEFT),
   FRONT_TOP_MIDDLE_RIGHT("front_top_middle_right", TwoXFourXTwoSection.ZAxis.FRONT, TwoXFourXTwoSection.YAxis.TOP, TwoXFourXTwoSection.XAxis.MIDDLE_RIGHT),
   FRONT_TOP_RIGHT("front_top_right", TwoXFourXTwoSection.ZAxis.FRONT, TwoXFourXTwoSection.YAxis.TOP, TwoXFourXTwoSection.XAxis.RIGHT),
   FRONT_BOTTOM_RIGHT("front_bottom_right", TwoXFourXTwoSection.ZAxis.FRONT, TwoXFourXTwoSection.YAxis.BOTTOM, TwoXFourXTwoSection.XAxis.RIGHT),
   FRONT_BOTTOM_MIDDLE_LEFT(
      "front_bottom_middle_left", TwoXFourXTwoSection.ZAxis.FRONT, TwoXFourXTwoSection.YAxis.BOTTOM, TwoXFourXTwoSection.XAxis.MIDDLE_LEFT
   ),
   FRONT_BOTTOM_MIDDLE_RIGHT(
      "front_bottom_middle_right", TwoXFourXTwoSection.ZAxis.FRONT, TwoXFourXTwoSection.YAxis.BOTTOM, TwoXFourXTwoSection.XAxis.MIDDLE_RIGHT
   );

   private final String serialName;
   public final TwoXFourXTwoSection.YAxis yAxis;
   public final TwoXFourXTwoSection.XAxis xAxis;
   public final TwoXFourXTwoSection.ZAxis zAxis;

   private TwoXFourXTwoSection(String serialName, TwoXFourXTwoSection.ZAxis zAxis, TwoXFourXTwoSection.YAxis yAxis, TwoXFourXTwoSection.XAxis xAxis) {
      this.serialName = serialName;
      this.yAxis = yAxis;
      this.xAxis = xAxis;
      this.zAxis = zAxis;
   }

   @NotNull
   public String getSerializedName() {
      return this.serialName;
   }

   @NotNull
   public Collection<TwoXFourXTwoSection> getOtherValues() {
      return Arrays.stream(values()).filter(section -> section != this).collect(Collectors.toSet());
   }

   @NotNull
   public BlockPos getRelative(BlockPos current, Direction facing, TwoXFourXTwoSection other) {
      if (other != this && facing.getAxis() != Axis.Y) {
         int x = this.xAxis.relativeTo(other.xAxis);
         int y = this.yAxis.relativeTo(other.yAxis);
         int z = this.zAxis.relativeTo(other.zAxis);

         return switch (facing) {
            case NORTH -> current.offset(-x, y, -z);
            case EAST -> current.offset(z, y, -x);
            case SOUTH -> current.offset(x, y, z);
            case WEST -> current.offset(-z, y, x);
            default -> current;
         };
      } else {
         return current;
      }
   }

   @NotNull
   public Vec3i getOffset(Direction facing, TwoXFourXTwoSection other) {
      if (other != this && facing.getAxis() != Axis.Y) {
         int x = this.xAxis.relativeTo(other.xAxis);
         int y = this.yAxis.relativeTo(other.yAxis);
         int z = this.zAxis.relativeTo(other.zAxis);

         return switch (facing) {
            case NORTH -> new Vec3i(-x, y, -z);
            case EAST -> new Vec3i(z, y, -x);
            case SOUTH -> new Vec3i(x, y, z);
            case WEST -> new Vec3i(-z, y, x);
            default -> Vec3i.ZERO;
         };
      } else {
         return Vec3i.ZERO;
      }
   }

   public boolean isOnAxis(TwoXFourXTwoSection other, Direction facing, Axis axis) {
      if (this == other) {
         return true;
      } else {
         boolean xMatch = this.xAxis == other.xAxis;
         boolean yMatch = this.yAxis == other.yAxis;
         boolean zMatch = this.zAxis == other.zAxis;
         if (axis != Axis.Y) {
            label44:
            switch (axis) {
               case X:
                  switch (facing) {
                     case EAST:
                     case WEST:
                        axis = Axis.Z;
                     default:
                        break label44;
                  }
               case Z:
                  switch (facing) {
                     case EAST:
                     case WEST:
                        axis = Axis.X;
                  }
            }
         }
         return switch (axis) {
            case X -> !xMatch && yMatch && zMatch;
            case Z -> xMatch && yMatch && !zMatch;
            case Y -> xMatch && !yMatch && zMatch;
            default -> throw new IncompatibleClassChangeError();
         };
      }
   }

   public boolean isRelative(TwoXFourXTwoSection other, Direction facing, Direction where) {
      if (!this.isOnAxis(other, facing, where.getAxis())) {
         return false;
      } else if (this == other) {
         return false;
      } else {
         return switch (where.getAxis()) {
            case X -> {
               switch (facing) {
                  case NORTH:
                     yield this.yAxis == other.yAxis && this.xAxis.relativeTo(other.xAxis) == -where.getStepX();
                  case EAST:
                     yield this.yAxis == other.yAxis && this.zAxis.relativeTo(other.zAxis) == where.getStepX();
                  case SOUTH:
                     yield this.yAxis == other.yAxis && this.xAxis.relativeTo(other.xAxis) == where.getStepX();
                  case WEST:
                     yield this.yAxis == other.yAxis && this.zAxis.relativeTo(other.zAxis) == -where.getStepX();
                  default:
                     yield false;
               }
            }
            case Z -> {
               switch (facing) {
                  case NORTH:
                     yield this.yAxis == other.yAxis && this.zAxis.relativeTo(other.zAxis) == -where.getStepZ();
                  case EAST:
                     yield this.yAxis == other.yAxis && this.xAxis.relativeTo(other.xAxis) == -where.getStepZ();
                  case SOUTH:
                     yield this.yAxis == other.yAxis && this.zAxis.relativeTo(other.zAxis) == where.getStepZ();
                  case WEST:
                     yield this.yAxis == other.yAxis && this.xAxis.relativeTo(other.xAxis) == where.getStepZ();
                  default:
                     yield false;
               }
            }
            case Y -> this.yAxis.relativeTo(other.yAxis) == where.getStepY() && this.xAxis == other.xAxis;
            default -> throw new IncompatibleClassChangeError();
         };
      }
   }

   public static enum XAxis {
      LEFT,
      MIDDLE_LEFT,
      MIDDLE_RIGHT,
      RIGHT;

      public int relativeTo(TwoXFourXTwoSection.XAxis other) {
         return switch (this) {
            case LEFT -> {
               switch (other) {
                  case LEFT:
                     yield 0;
                  case MIDDLE_LEFT:
                     yield 1;
                  case MIDDLE_RIGHT:
                     yield 2;
                  case RIGHT:
                     yield 3;
                  default:
                     throw new IncompatibleClassChangeError();
               }
            }
            case MIDDLE_LEFT -> {
               switch (other) {
                  case LEFT:
                     yield -1;
                  case MIDDLE_LEFT:
                     yield 0;
                  case MIDDLE_RIGHT:
                     yield 1;
                  case RIGHT:
                     yield 2;
                  default:
                     throw new IncompatibleClassChangeError();
               }
            }
            case MIDDLE_RIGHT -> {
               switch (other) {
                  case LEFT:
                     yield -2;
                  case MIDDLE_LEFT:
                     yield -1;
                  case MIDDLE_RIGHT:
                     yield 0;
                  case RIGHT:
                     yield 1;
                  default:
                     throw new IncompatibleClassChangeError();
               }
            }
            case RIGHT -> {
               switch (other) {
                  case LEFT:
                     yield -3;
                  case MIDDLE_LEFT:
                     yield -2;
                  case MIDDLE_RIGHT:
                     yield -1;
                  case RIGHT:
                     yield 0;
                  default:
                     throw new IncompatibleClassChangeError();
               }
            }
         };
      }
   }

   public static enum YAxis {
      BOTTOM,
      TOP;

      public int relativeTo(TwoXFourXTwoSection.YAxis other) {
         return switch (this) {
            case BOTTOM -> {
               switch (other) {
                  case BOTTOM:
                     yield 0;
                  case TOP:
                     yield 1;
                  default:
                     throw new IncompatibleClassChangeError();
               }
            }
            case TOP -> {
               switch (other) {
                  case BOTTOM:
                     yield -1;
                  case TOP:
                     yield 0;
                  default:
                     throw new IncompatibleClassChangeError();
               }
            }
         };
      }
   }

   public static enum ZAxis {
      BACK,
      FRONT;

      public int relativeTo(TwoXFourXTwoSection.ZAxis other) {
         return switch (this) {
            case BACK -> {
               switch (other) {
                  case BACK:
                     yield 0;
                  case FRONT:
                     yield 1;
                  default:
                     throw new IncompatibleClassChangeError();
               }
            }
            case FRONT -> {
               switch (other) {
                  case BACK:
                     yield -1;
                  case FRONT:
                     yield 0;
                  default:
                     throw new IncompatibleClassChangeError();
               }
            }
         };
      }
   }
}

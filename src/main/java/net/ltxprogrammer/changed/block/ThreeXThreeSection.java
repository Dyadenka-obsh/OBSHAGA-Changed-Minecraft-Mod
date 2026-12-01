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

public enum ThreeXThreeSection implements StringRepresentable {
   BACK_BOTTOM_LEFT("back_bottom_left", ThreeXThreeSection.ZAxis.BACK, ThreeXThreeSection.YAxis.BOTTOM, ThreeXThreeSection.XAxis.LEFT),
   BACK_MIDDLE_LEFT("back_middle_left", ThreeXThreeSection.ZAxis.BACK, ThreeXThreeSection.YAxis.MIDDLE, ThreeXThreeSection.XAxis.LEFT),
   BACK_TOP_LEFT("back_top_left", ThreeXThreeSection.ZAxis.BACK, ThreeXThreeSection.YAxis.TOP, ThreeXThreeSection.XAxis.LEFT),
   BACK_TOP_MIDDLE("back_top_middle", ThreeXThreeSection.ZAxis.BACK, ThreeXThreeSection.YAxis.TOP, ThreeXThreeSection.XAxis.MIDDLE),
   BACK_TOP_RIGHT("back_top_right", ThreeXThreeSection.ZAxis.BACK, ThreeXThreeSection.YAxis.TOP, ThreeXThreeSection.XAxis.RIGHT),
   BACK_MIDDLE_RIGHT("back_middle_right", ThreeXThreeSection.ZAxis.BACK, ThreeXThreeSection.YAxis.MIDDLE, ThreeXThreeSection.XAxis.RIGHT),
   BACK_BOTTOM_RIGHT("back_bottom_right", ThreeXThreeSection.ZAxis.BACK, ThreeXThreeSection.YAxis.BOTTOM, ThreeXThreeSection.XAxis.RIGHT),
   BACK_BOTTOM_MIDDLE("back_bottom_middle", ThreeXThreeSection.ZAxis.BACK, ThreeXThreeSection.YAxis.BOTTOM, ThreeXThreeSection.XAxis.MIDDLE),
   BACK_MIDDLE_MIDDLE("back_middle_middle", ThreeXThreeSection.ZAxis.BACK, ThreeXThreeSection.YAxis.MIDDLE, ThreeXThreeSection.XAxis.MIDDLE),
   MIDDLE_BOTTOM_LEFT("middle_bottom_left", ThreeXThreeSection.ZAxis.MIDDLE, ThreeXThreeSection.YAxis.BOTTOM, ThreeXThreeSection.XAxis.LEFT),
   MIDDLE_MIDDLE_LEFT("middle_middle_left", ThreeXThreeSection.ZAxis.MIDDLE, ThreeXThreeSection.YAxis.MIDDLE, ThreeXThreeSection.XAxis.LEFT),
   MIDDLE_TOP_LEFT("middle_top_left", ThreeXThreeSection.ZAxis.MIDDLE, ThreeXThreeSection.YAxis.TOP, ThreeXThreeSection.XAxis.LEFT),
   MIDDLE_TOP_MIDDLE("middle_top_middle", ThreeXThreeSection.ZAxis.MIDDLE, ThreeXThreeSection.YAxis.TOP, ThreeXThreeSection.XAxis.MIDDLE),
   MIDDLE_TOP_RIGHT("middle_top_right", ThreeXThreeSection.ZAxis.MIDDLE, ThreeXThreeSection.YAxis.TOP, ThreeXThreeSection.XAxis.RIGHT),
   MIDDLE_MIDDLE_RIGHT("middle_middle_right", ThreeXThreeSection.ZAxis.MIDDLE, ThreeXThreeSection.YAxis.MIDDLE, ThreeXThreeSection.XAxis.RIGHT),
   MIDDLE_BOTTOM_RIGHT("middle_bottom_right", ThreeXThreeSection.ZAxis.MIDDLE, ThreeXThreeSection.YAxis.BOTTOM, ThreeXThreeSection.XAxis.RIGHT),
   MIDDLE_BOTTOM_MIDDLE("middle_bottom_middle", ThreeXThreeSection.ZAxis.MIDDLE, ThreeXThreeSection.YAxis.BOTTOM, ThreeXThreeSection.XAxis.MIDDLE),
   CENTER("center", ThreeXThreeSection.ZAxis.MIDDLE, ThreeXThreeSection.YAxis.MIDDLE, ThreeXThreeSection.XAxis.MIDDLE),
   FRONT_BOTTOM_LEFT("front_bottom_left", ThreeXThreeSection.ZAxis.FRONT, ThreeXThreeSection.YAxis.BOTTOM, ThreeXThreeSection.XAxis.LEFT),
   FRONT_MIDDLE_LEFT("front_middle_left", ThreeXThreeSection.ZAxis.FRONT, ThreeXThreeSection.YAxis.MIDDLE, ThreeXThreeSection.XAxis.LEFT),
   FRONT_TOP_LEFT("front_top_left", ThreeXThreeSection.ZAxis.FRONT, ThreeXThreeSection.YAxis.TOP, ThreeXThreeSection.XAxis.LEFT),
   FRONT_TOP_MIDDLE("front_top_middle", ThreeXThreeSection.ZAxis.FRONT, ThreeXThreeSection.YAxis.TOP, ThreeXThreeSection.XAxis.MIDDLE),
   FRONT_TOP_RIGHT("front_top_right", ThreeXThreeSection.ZAxis.FRONT, ThreeXThreeSection.YAxis.TOP, ThreeXThreeSection.XAxis.RIGHT),
   FRONT_MIDDLE_RIGHT("front_middle_right", ThreeXThreeSection.ZAxis.FRONT, ThreeXThreeSection.YAxis.MIDDLE, ThreeXThreeSection.XAxis.RIGHT),
   FRONT_BOTTOM_RIGHT("front_bottom_right", ThreeXThreeSection.ZAxis.FRONT, ThreeXThreeSection.YAxis.BOTTOM, ThreeXThreeSection.XAxis.RIGHT),
   FRONT_BOTTOM_MIDDLE("front_bottom_middle", ThreeXThreeSection.ZAxis.FRONT, ThreeXThreeSection.YAxis.BOTTOM, ThreeXThreeSection.XAxis.MIDDLE),
   FRONT_MIDDLE_MIDDLE("front_middle_middle", ThreeXThreeSection.ZAxis.FRONT, ThreeXThreeSection.YAxis.MIDDLE, ThreeXThreeSection.XAxis.MIDDLE);

   private final String serialName;
   public final ThreeXThreeSection.YAxis yAxis;
   public final ThreeXThreeSection.XAxis xAxis;
   public final ThreeXThreeSection.ZAxis zAxis;

   private ThreeXThreeSection(String serialName, ThreeXThreeSection.ZAxis zAxis, ThreeXThreeSection.YAxis yAxis, ThreeXThreeSection.XAxis xAxis) {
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
   public Collection<ThreeXThreeSection> getOtherValues() {
      return Arrays.stream(values()).filter(section -> section != this).collect(Collectors.toSet());
   }

   @NotNull
   public BlockPos getRelative(BlockPos current, Direction facing, ThreeXThreeSection other) {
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
   public Vec3i getOffset(Direction facing, ThreeXThreeSection other) {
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

   public boolean isOnAxis(ThreeXThreeSection other, Direction facing, Axis axis) {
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

   public boolean isRelative(ThreeXThreeSection other, Direction facing, Direction where) {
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
      MIDDLE,
      RIGHT;

      public int relativeTo(ThreeXThreeSection.XAxis other) {
         return switch (this) {
            case LEFT -> {
               switch (other) {
                  case LEFT:
                     yield 0;
                  case MIDDLE:
                     yield 1;
                  case RIGHT:
                     yield 2;
                  default:
                     throw new IncompatibleClassChangeError();
               }
            }
            case MIDDLE -> {
               switch (other) {
                  case LEFT:
                     yield -1;
                  case MIDDLE:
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
                     yield -2;
                  case MIDDLE:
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
      MIDDLE,
      TOP;

      public int relativeTo(ThreeXThreeSection.YAxis other) {
         return switch (this) {
            case BOTTOM -> {
               switch (other) {
                  case BOTTOM:
                     yield 0;
                  case MIDDLE:
                     yield 1;
                  case TOP:
                     yield 2;
                  default:
                     throw new IncompatibleClassChangeError();
               }
            }
            case MIDDLE -> {
               switch (other) {
                  case BOTTOM:
                     yield -1;
                  case MIDDLE:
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
                     yield -2;
                  case MIDDLE:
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
      MIDDLE,
      FRONT;

      public int relativeTo(ThreeXThreeSection.ZAxis other) {
         return switch (this) {
            case BACK -> {
               switch (other) {
                  case BACK:
                     yield 0;
                  case MIDDLE:
                     yield 1;
                  case FRONT:
                     yield 2;
                  default:
                     throw new IncompatibleClassChangeError();
               }
            }
            case MIDDLE -> {
               switch (other) {
                  case BACK:
                     yield -1;
                  case MIDDLE:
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
                     yield -2;
                  case MIDDLE:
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

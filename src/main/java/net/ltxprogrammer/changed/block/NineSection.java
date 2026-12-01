package net.ltxprogrammer.changed.block;

import java.util.Arrays;
import java.util.Collection;
import java.util.stream.Collectors;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.util.StringRepresentable;
import org.jetbrains.annotations.NotNull;

public enum NineSection implements StringRepresentable {
   BOTTOM_LEFT("bottom_left", NineSection.YAxis.BOTTOM, NineSection.XAxis.LEFT),
   MIDDLE_LEFT("middle_left", NineSection.YAxis.MIDDLE, NineSection.XAxis.LEFT),
   TOP_LEFT("top_left", NineSection.YAxis.TOP, NineSection.XAxis.LEFT),
   TOP_MIDDLE("top_middle", NineSection.YAxis.TOP, NineSection.XAxis.MIDDLE),
   TOP_RIGHT("top_right", NineSection.YAxis.TOP, NineSection.XAxis.RIGHT),
   MIDDLE_RIGHT("middle_right", NineSection.YAxis.MIDDLE, NineSection.XAxis.RIGHT),
   BOTTOM_RIGHT("bottom_right", NineSection.YAxis.BOTTOM, NineSection.XAxis.RIGHT),
   BOTTOM_MIDDLE("bottom_middle", NineSection.YAxis.BOTTOM, NineSection.XAxis.MIDDLE),
   CENTER("center", NineSection.YAxis.MIDDLE, NineSection.XAxis.MIDDLE);

   private final String serialName;
   public final NineSection.YAxis yAxis;
   public final NineSection.XAxis xAxis;

   private NineSection(String serialName, NineSection.YAxis yAxis, NineSection.XAxis xAxis) {
      this.serialName = serialName;
      this.yAxis = yAxis;
      this.xAxis = xAxis;
   }

   @NotNull
   public String getSerializedName() {
      return this.serialName;
   }

   @NotNull
   public Collection<NineSection> getOtherValues() {
      return Arrays.stream(values()).filter(section -> section != this).collect(Collectors.toSet());
   }

   @NotNull
   public BlockPos getRelative(BlockPos current, Direction facing, NineSection other) {
      if (other != this && facing.getAxis() != Axis.Y) {
         int x = this.xAxis.relativeTo(other.xAxis);
         int y = this.yAxis.relativeTo(other.yAxis);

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

   public boolean isOnAxis(NineSection other, Direction facing, Axis axis) {
      if (this == other) {
         return true;
      } else {
         return switch (axis) {
            case X -> {
               switch (facing) {
                  case NORTH:
                  case SOUTH:
                     yield this.yAxis == other.yAxis;
                  default:
                     yield false;
               }
            }
            case Y -> this.yAxis != other.yAxis && this.xAxis == other.xAxis;
            case Z -> {
               switch (facing) {
                  case EAST:
                  case WEST:
                     yield this.yAxis == other.yAxis;
                  default:
                     yield false;
               }
            }
            default -> throw new IncompatibleClassChangeError();
         };
      }
   }

   public boolean isRelative(NineSection other, Direction facing, Direction where) {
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
                  case SOUTH:
                     yield this.yAxis == other.yAxis && this.xAxis.relativeTo(other.xAxis) == where.getStepX();
                  default:
                     yield false;
               }
            }
            case Y -> this.yAxis.relativeTo(other.yAxis) == where.getStepY() && this.xAxis == other.xAxis;
            case Z -> {
               switch (facing) {
                  case EAST:
                     yield this.yAxis == other.yAxis && this.xAxis.relativeTo(other.xAxis) == -where.getStepZ();
                  case WEST:
                     yield this.yAxis == other.yAxis && this.xAxis.relativeTo(other.xAxis) == where.getStepZ();
                  default:
                     yield false;
               }
            }
            default -> throw new IncompatibleClassChangeError();
         };
      }
   }

   public NineSection getHorizontalNeighbor() {
      return switch (this) {
         case TOP_LEFT -> TOP_RIGHT;
         case TOP_RIGHT -> TOP_LEFT;
         case BOTTOM_LEFT -> BOTTOM_RIGHT;
         case BOTTOM_RIGHT -> BOTTOM_LEFT;
         case MIDDLE_LEFT -> MIDDLE_RIGHT;
         case MIDDLE_RIGHT -> MIDDLE_LEFT;
         default -> this;
      };
   }

   public static enum XAxis {
      LEFT,
      MIDDLE,
      RIGHT;

      public int relativeTo(NineSection.XAxis other) {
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

      public int relativeTo(NineSection.YAxis other) {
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
}

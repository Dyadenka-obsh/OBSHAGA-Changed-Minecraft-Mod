package net.ltxprogrammer.changed.block;

import net.ltxprogrammer.changed.init.ChangedBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.Property;

public class ConnectedRectangleBlock extends LabBlock {
   public static final IntegerProperty STATE = IntegerProperty.create("state", 0, 15);

   private int getRotateC90(int state) {
      return switch (state) {
         case 1 -> 4;
         case 2 -> 8;
         case 3 -> 12;
         case 4 -> 3;
         case 5 -> 7;
         case 6 -> 11;
         case 7 -> 15;
         case 8 -> 2;
         case 9 -> 6;
         default -> state;
         case 11 -> 14;
         case 12 -> 1;
         case 13 -> 5;
         case 14 -> 9;
         case 15 -> 13;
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
         case 4 -> 12;
         case 5 -> 13;
         case 6 -> 14;
         case 7 -> 15;
         default -> state;
         case 12 -> 4;
         case 13 -> 5;
         case 14 -> 6;
         case 15 -> 7;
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

   private int calculateState(LevelReader level, BlockPos blockPos, BlockState blockState) {
      boolean northValid = level.getBlockState(blockPos.north()).is(blockState.getBlock());
      boolean eastValid = level.getBlockState(blockPos.east()).is(blockState.getBlock());
      boolean southValid = level.getBlockState(blockPos.south()).is(blockState.getBlock());
      boolean westValid = level.getBlockState(blockPos.west()).is(blockState.getBlock());
      if (!northValid && !eastValid && !southValid && !westValid) {
         return 0;
      } else if (!northValid && eastValid && !southValid && !westValid) {
         return 1;
      } else if (!northValid && eastValid && !southValid && westValid) {
         return 2;
      } else if (!northValid && !eastValid && !southValid && westValid) {
         return 3;
      } else if (!northValid && !eastValid && southValid && !westValid) {
         return 4;
      } else if (northValid && !eastValid && southValid && !westValid) {
         return 8;
      } else if (northValid && !eastValid && !southValid && !westValid) {
         return 12;
      } else if (northValid && eastValid && southValid && westValid) {
         return 10;
      } else if (!northValid && eastValid && southValid && !westValid) {
         return 5;
      } else if (!northValid && !eastValid && southValid && westValid) {
         return 7;
      } else if (northValid && eastValid && !southValid && !westValid) {
         return 13;
      } else if (northValid && !eastValid && !southValid && westValid) {
         return 15;
      } else if (northValid && eastValid && southValid && !westValid) {
         return 9;
      } else if (!northValid && eastValid && southValid && westValid) {
         return 6;
      } else if (northValid && eastValid && !southValid && westValid) {
         return 14;
      } else if (northValid && !eastValid && southValid && westValid) {
         return 11;
      } else {
         throw new RuntimeException();
      }
   }

   public boolean hasNorthEastCorner(int state) {
      return switch (state) {
         case 0, 3, 4, 7 -> true;
         default -> false;
      };
   }

   public boolean hasNorthWestCorner(int state) {
      return switch (state) {
         case 0, 1, 4, 5 -> true;
         default -> false;
      };
   }

   public boolean hasSouthEastCorner(int state) {
      return switch (state) {
         case 0, 3, 12, 15 -> true;
         default -> false;
      };
   }

   public boolean hasSouthWestCorner(int state) {
      return switch (state) {
         case 0, 1, 12, 13 -> true;
         default -> false;
      };
   }

   public ConnectedRectangleBlock(Properties properties) {
      super(properties.hasPostProcess(ChangedBlocks::always));
   }

   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      super.createBlockStateDefinition(builder);
      builder.add(new Property[]{STATE});
   }

   private boolean connectsTo(BlockState blockState) {
      return blockState.is(this);
   }

   public BlockState getStateForPlacement(BlockPlaceContext context) {
      LevelReader level = context.getLevel();
      BlockPos blockPos = context.getClickedPos();
      return (BlockState)super.getStateForPlacement(context).setValue(STATE, this.calculateState(level, blockPos, this.defaultBlockState()));
   }

   public BlockState rotate(BlockState blockState, Rotation rotation) {
      switch (rotation) {
         case NONE:
            return blockState;
         default:
            return (BlockState)blockState.setValue(STATE, this.calculateRotate(rotation, (Integer)blockState.getValue(STATE)));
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
      return direction.getAxis() == Axis.Y
         ? super.updateShape(blockState, direction, blockStateOther, level, blockPos, blockPosOther)
         : (BlockState)blockState.setValue(STATE, this.calculateState(level, blockPos, blockState));
   }
}

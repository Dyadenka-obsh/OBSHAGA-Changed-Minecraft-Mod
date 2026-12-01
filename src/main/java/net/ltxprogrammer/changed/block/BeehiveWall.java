package net.ltxprogrammer.changed.block;

import java.util.List;
import java.util.Map;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.neoforged.neoforge.common.ItemAbilities;
import net.neoforged.neoforge.common.ItemAbility;
import org.jetbrains.annotations.Nullable;

public class BeehiveWall extends Block {
   public static final BooleanProperty NORTH = BlockStateProperties.NORTH;
   public static final BooleanProperty EAST = BlockStateProperties.EAST;
   public static final BooleanProperty SOUTH = BlockStateProperties.SOUTH;
   public static final BooleanProperty WEST = BlockStateProperties.WEST;
   public static final BooleanProperty UP = BlockStateProperties.UP;
   public static final BooleanProperty DOWN = BlockStateProperties.DOWN;
   public static final BooleanProperty[] FACES = new BooleanProperty[]{NORTH, EAST, SOUTH, WEST, UP, DOWN};
   public static final Map<Direction, BooleanProperty> BY_DIRECTION = Map.of(
      Direction.UP, UP, Direction.DOWN, DOWN, Direction.NORTH, NORTH, Direction.SOUTH, SOUTH, Direction.EAST, EAST, Direction.WEST, WEST
   );

   public BeehiveWall() {
      super(Properties.ofFullCopy(Blocks.BEE_NEST));
      this.registerDefaultState(
         (BlockState)((BlockState)((BlockState)((BlockState)((BlockState)((BlockState)((BlockState)this.getStateDefinition().any()).setValue(NORTH, false))
                        .setValue(SOUTH, false))
                     .setValue(EAST, false))
                  .setValue(WEST, false))
               .setValue(UP, false))
            .setValue(DOWN, false)
      );
   }

   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      super.createBlockStateDefinition(builder);
      builder.add(new Property[]{NORTH, EAST, SOUTH, WEST, UP, DOWN});
   }

   public BlockState rotate(BlockState state, Rotation rotation) {
      return switch (rotation) {
         case NONE -> state;
         case CLOCKWISE_90 -> (BlockState)((BlockState)((BlockState)((BlockState)state.setValue(NORTH, (Boolean)state.getValue(WEST)))
               .setValue(EAST, (Boolean)state.getValue(NORTH)))
            .setValue(SOUTH, (Boolean)state.getValue(EAST)))
         .setValue(WEST, (Boolean)state.getValue(SOUTH));
         case CLOCKWISE_180 -> (BlockState)((BlockState)((BlockState)((BlockState)state.setValue(NORTH, (Boolean)state.getValue(SOUTH)))
               .setValue(EAST, (Boolean)state.getValue(WEST)))
            .setValue(SOUTH, (Boolean)state.getValue(NORTH)))
         .setValue(WEST, (Boolean)state.getValue(EAST));
         case COUNTERCLOCKWISE_90 -> (BlockState)((BlockState)((BlockState)((BlockState)state.setValue(NORTH, (Boolean)state.getValue(EAST)))
               .setValue(EAST, (Boolean)state.getValue(SOUTH)))
            .setValue(SOUTH, (Boolean)state.getValue(WEST)))
         .setValue(WEST, (Boolean)state.getValue(NORTH));
         default -> throw new IncompatibleClassChangeError();
      };
   }

   public BlockState mirror(BlockState state, Mirror mirror) {
      return switch (mirror) {
         case NONE -> state;
         case LEFT_RIGHT -> (BlockState)((BlockState)state.setValue(NORTH, (Boolean)state.getValue(SOUTH))).setValue(SOUTH, (Boolean)state.getValue(NORTH));
         case FRONT_BACK -> (BlockState)((BlockState)state.setValue(EAST, (Boolean)state.getValue(WEST))).setValue(WEST, (Boolean)state.getValue(EAST));
         default -> throw new IncompatibleClassChangeError();
      };
   }

   @Nullable
   @Override
   public BlockState getToolModifiedState(BlockState state, UseOnContext context, ItemAbility itemAbility, boolean simulate) {
      if (itemAbility != ItemAbilities.AXE_STRIP) {
         return super.getToolModifiedState(state, context, itemAbility, simulate);
      } else {
         BooleanProperty property = BY_DIRECTION.get(context.getClickedFace());
         return state.getValue(property) ? super.getToolModifiedState(state, context, itemAbility, simulate) : (BlockState)state.setValue(property, true);
      }
   }

   public List<ItemStack> getDrops(BlockState state, net.minecraft.world.level.storage.loot.LootParams.Builder builder) {
      return List.of(new ItemStack(this.asItem()));
   }
}

package net.ltxprogrammer.changed.block;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.storage.loot.LootParams.Builder;

public class LabStairBlock extends StairBlock {
   public LabStairBlock(Supplier<BlockState> state, Properties properties) {
      super(state.get(), properties.requiresCorrectToolForDrops());
   }

   public List<ItemStack> getDrops(BlockState p_60537_, Builder p_60538_) {
      return new ArrayList<>(Collections.singleton(this.asItem().getDefaultInstance()));
   }
}

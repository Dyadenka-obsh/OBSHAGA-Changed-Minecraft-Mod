package net.ltxprogrammer.changed.block;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.storage.loot.LootParams.Builder;

public class ChangedBlock extends Block {
   public ChangedBlock(Properties properties) {
      super(properties);
   }

   public List<ItemStack> getDrops(BlockState p_60537_, Builder p_60538_) {
      return new ArrayList<>(Collections.singleton(this.asItem().getDefaultInstance()));
   }
}

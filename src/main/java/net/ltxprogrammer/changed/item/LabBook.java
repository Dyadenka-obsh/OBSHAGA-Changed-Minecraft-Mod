package net.ltxprogrammer.changed.item;

import net.ltxprogrammer.changed.init.ChangedBlocks;
import net.minecraft.world.item.ItemNameBlockItem;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.level.block.Block;

public class LabBook extends ItemNameBlockItem {
   public LabBook() {
      super((Block)ChangedBlocks.BOOK_STACK.get(), new Properties());
   }
}

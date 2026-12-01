package net.ltxprogrammer.changed.item;

import java.util.function.Predicate;
import net.ltxprogrammer.changed.entity.variant.TransfurVariant;
import net.minecraft.world.item.CreativeModeTab.ItemDisplayParameters;
import net.minecraft.world.item.CreativeModeTab.Output;
import net.minecraft.world.item.Item;

public interface VariantHoldingBase {
   Item getOriginalItem();

   void fillItemList(Predicate<TransfurVariant<?>> var1, ItemDisplayParameters var2, Output var3);
}

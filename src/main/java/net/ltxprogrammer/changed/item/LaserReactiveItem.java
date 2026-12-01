package net.ltxprogrammer.changed.item;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

public interface LaserReactiveItem {
   boolean tickLaserExposure(LivingEntity var1, ItemStack var2, float var3);
}

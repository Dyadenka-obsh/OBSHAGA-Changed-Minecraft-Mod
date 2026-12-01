package net.ltxprogrammer.changed.item;

import net.ltxprogrammer.changed.init.ChangedSounds;
import net.minecraft.core.Holder;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.item.ItemStack;

public class CollarItem extends ClothingItem {
    @Override
    public Holder<SoundEvent> getEquipSound(ItemStack itemStack) {
        return ChangedSounds.COLLAR_EQUIP;
    }

    @Override
    public SoundEvent getBreakSound(ItemStack itemStack) {
        return ChangedSounds.COLLAR_BREAK.get();
    }
}

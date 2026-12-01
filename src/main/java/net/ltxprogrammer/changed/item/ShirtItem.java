package net.ltxprogrammer.changed.item;

import net.ltxprogrammer.changed.init.ChangedSounds;
import net.minecraft.core.Holder;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.item.ItemStack;

public class ShirtItem extends ClothingItem {
    @Override
    public Holder<SoundEvent> getEquipSound(ItemStack itemStack) {
        return ChangedSounds.SHIRT_EQUIP;
    }

    @Override
    public SoundEvent getBreakSound(ItemStack itemStack) {
        return ChangedSounds.SHIRT_BREAK.get();
    }
}

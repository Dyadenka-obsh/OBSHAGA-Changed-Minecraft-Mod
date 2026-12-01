package net.ltxprogrammer.changed.item;

import net.ltxprogrammer.changed.Changed;
import net.ltxprogrammer.changed.data.AccessorySlotContext;
import net.ltxprogrammer.changed.data.AccessorySlotType;
import net.ltxprogrammer.changed.data.AccessorySlots;
import net.ltxprogrammer.changed.init.ChangedAccessorySlots;
import net.ltxprogrammer.changed.init.ChangedSounds;
import net.minecraft.core.Holder;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.neoforged.neoforge.common.NeoForgeMod;

public class WetsuitItem extends ClothingItem {
    public WetsuitItem() {
        super(new Properties().durability(5).attributes(createDefaultModifiers()));
    }

    public static ItemAttributeModifiers createDefaultModifiers() {
        return ItemAttributeModifiers.builder()
                .add(
                        NeoForgeMod.SWIM_SPEED,
                        new AttributeModifier(Changed.modResource("wetsuit_swim_speed"), 0.15, Operation.ADD_MULTIPLIED_TOTAL),
                        EquipmentSlotGroup.CHEST
                )
                .add(
                        Attributes.MOVEMENT_SPEED,
                        new AttributeModifier(Changed.modResource("wetsuit_movement_speed"), -0.025, Operation.ADD_MULTIPLIED_TOTAL),
                        EquipmentSlotGroup.CHEST
                )
                .build();
    }

    @Override
    public boolean allowedInSlot(ItemStack itemStack, LivingEntity wearer, AccessorySlotType slot) {
        return super.allowedInSlot(itemStack, wearer, slot) &&
                AccessorySlots.isSlotAvailable(wearer, ChangedAccessorySlots.LEGS.get());
    }

    @Override
    public boolean shouldDisableSlot(AccessorySlotContext<?> slotContext, AccessorySlotType otherSlot) {
        return super.shouldDisableSlot(slotContext, otherSlot) || otherSlot == ChangedAccessorySlots.LEGS.get();
    }

    @Override
    public Holder<SoundEvent> getEquipSound(ItemStack itemStack) {
        return ChangedSounds.WETSUIT_EQUIP;
    }

    @Override
    public SoundEvent getBreakSound(ItemStack itemStack) {
        return ChangedSounds.WETSUIT_BREAK.get();
    }
}

package net.ltxprogrammer.changed.item;

import java.util.Arrays;
import javax.annotation.Nullable;
import net.ltxprogrammer.changed.data.AccessorySlots;
import net.ltxprogrammer.changed.entity.variant.ClothingShape;
import net.ltxprogrammer.changed.entity.variant.EntityShape;
import net.ltxprogrammer.changed.init.ChangedEnchantments;
import net.minecraft.core.Holder;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlot.Type;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.event.tick.EntityTickEvent;

public interface ExtendedItemProperties {
    @Nullable
    default Holder<SoundEvent> getEquipSound(ItemStack itemStack) {
        return SoundEvents.ARMOR_EQUIP_GENERIC;
    }

    default SoundEvent getBreakSound(ItemStack itemStack) {
        return SoundEvents.ITEM_BREAK;
    }

    default boolean customWearRenderer(ItemStack itemStack) {
        return false;
    }

    default boolean allowedInSlot(ItemStack itemStack, LivingEntity wearer, EquipmentSlot slot) {
        return switch (slot.getType()) {
            case HUMANOID_ARMOR -> this.allowedToWear(itemStack, wearer, slot);
            case HAND -> true;
            case ANIMAL_ARMOR -> false;
        };
    }

    default boolean allowedToWear(ItemStack itemStack, LivingEntity wearer, EquipmentSlot slot) {
        if (wearer.getEquipmentSlotForItem(itemStack) == slot || (itemStack.getItem() instanceof ArmorItem armorItem && armorItem.getEquipmentSlot() == slot)) {
            EntityShape entityShape = EntityShape.getShapeOf(wearer).orElse(EntityShape.ANTHRO);
            return switch (slot) {
                case HEAD -> entityShape.getHeadShape() == this.getExpectedHeadShape(itemStack);
                case CHEST -> entityShape.getTorsoShape() == this.getExpectedTorsoShape(itemStack);
                case LEGS -> entityShape.getLegsShape() == this.getExpectedLegShape(itemStack);
                case FEET -> entityShape.getFeetShape() == this.getExpectedFeetShape(itemStack);
                default -> false;
            };
        }
        return false;
    }

    default ClothingShape.Head getExpectedHeadShape(ItemStack itemStack) {
        return ClothingShape.Head.ANTHRO;
    }

    default ClothingShape.Torso getExpectedTorsoShape(ItemStack itemStack) {
        return ClothingShape.Torso.ANTHRO;
    }

    default ClothingShape.Legs getExpectedLegShape(ItemStack itemStack) {
        return ClothingShape.Legs.BIPEDAL;
    }

    default ClothingShape.Feet getExpectedFeetShape(ItemStack itemStack) {
        return ClothingShape.Feet.BIPEDAL;
    }

    default void wearTick(ItemStack itemStack, LivingEntity wearer) {
    }

    static void onEntityTick(EntityTickEvent.Post event) {
        if (!(event.getEntity() instanceof LivingEntity livingEntity)) {
            return;
        }
        Arrays.stream(EquipmentSlot.values())
            .filter(slot -> slot.getType() == Type.HUMANOID_ARMOR)
            .forEach(slot -> {
                ItemStack itemStack = livingEntity.getItemBySlot(slot);
                if (itemStack.getItem() instanceof ExtendedItemProperties extended) {
                    if (!extended.allowedInSlot(itemStack, livingEntity, slot)
                        && ChangedEnchantments.getItemEnchantmentLevel(livingEntity.level().registryAccess(), ChangedEnchantments.FORM_FITTING, itemStack) <= 0) {
                        livingEntity.setItemSlot(slot, ItemStack.EMPTY);
                        AccessorySlots.defaultInvalidHandler(livingEntity).accept(itemStack);
                        return;
                    }
                    extended.wearTick(itemStack, livingEntity);
                }
            });
    }
}

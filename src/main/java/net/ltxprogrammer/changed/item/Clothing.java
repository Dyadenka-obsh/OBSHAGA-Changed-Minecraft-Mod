package net.ltxprogrammer.changed.item;

import javax.annotation.Nullable;
import net.ltxprogrammer.changed.Changed;
import net.ltxprogrammer.changed.data.AccessorySlotContext;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ArmorItem.Type;
import net.minecraft.world.item.crafting.Ingredient;

public interface Clothing extends AccessoryItem {
   net.minecraft.core.Holder<ArmorMaterial> MATERIAL = net.minecraft.core.Holder.direct(new ArmorMaterial(
      net.minecraft.Util.make(new java.util.EnumMap<>(Type.class), map -> {
         for (Type t : Type.values()) {
            map.put(t, 0);
         }
      }),
      0,
      net.minecraft.sounds.SoundEvents.ARMOR_EQUIP_LEATHER,
      () -> Ingredient.EMPTY,
      java.util.List.of(new ArmorMaterial.Layer(Changed.modResource("clothing"))),
      0.0F,
      0.0F
   ));

   @Nullable
   default ResourceLocation getTexture(ItemStack stack, Entity entity) {
      if (stack.getItem() instanceof net.minecraft.world.item.ArmorItem armorItem && !armorItem.getMaterial().value().layers().isEmpty()) {
         return stack.getItem().getArmorTexture(stack, entity, EquipmentSlot.MAINHAND, armorItem.getMaterial().value().layers().get(0), false);
      }
      return stack.getItem().getArmorTexture(stack, entity, EquipmentSlot.MAINHAND, MATERIAL.value().layers().get(0), false);
   }

   @Override
   default void accessoryBreak(AccessorySlotContext<?> slotContext) {
      slotContext.wearer().breakItem(slotContext.stack());
   }
}

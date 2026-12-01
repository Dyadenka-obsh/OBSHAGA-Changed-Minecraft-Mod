package net.ltxprogrammer.changed.world.enchantments;

import java.util.Objects;
import java.util.stream.Stream;
import net.ltxprogrammer.changed.entity.variant.ClothingShape;
import net.ltxprogrammer.changed.entity.variant.EntityShape;
import net.ltxprogrammer.changed.init.ChangedEnchantments;
import net.ltxprogrammer.changed.item.ExtendedItemProperties;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class FormFittingEnchantment {
   private static Stream<ArmorItem> getArmors(Holder<ArmorMaterial> material, EquipmentSlot slot) {
      return BuiltInRegistries.ITEM
         .stream()
         .map(item -> item instanceof ArmorItem ? (ArmorItem)item : null)
         .filter(Objects::nonNull)
         .filter(armorItem -> armorItem.getEquipmentSlot() == slot)
         .filter(armorItem -> armorItem.getMaterial().equals(material));
   }

   @Nullable
   private static ItemStack findEquivalentItemForHeadShape(ClothingShape.Head shape, ItemStack itemStack) {
      if (itemStack.getItem() instanceof ExtendedItemProperties ext && ext.getExpectedHeadShape(itemStack) == shape) {
         return itemStack;
      }

      if (!(itemStack.getItem() instanceof ExtendedItemProperties) && shape == ClothingShape.Head.DEFAULT) {
         return itemStack;
      } else {
         return itemStack.getItem() instanceof ArmorItem armorItem ? getArmors(armorItem.getMaterial(), EquipmentSlot.HEAD).map(candidate -> {
            ItemStack pseudo = itemStack.transmuteCopy(candidate, itemStack.getCount());
            if (candidate instanceof ExtendedItemProperties ext && ext.getExpectedHeadShape(pseudo) == shape) {
               return pseudo;
            }

            if (!(candidate instanceof ExtendedItemProperties) && shape == ClothingShape.Head.DEFAULT) {
               return pseudo;
            } else {
               return null;
            }
         }).filter(Objects::nonNull).findFirst().orElse(null) : null;
      }
   }

   @Nullable
   private static ItemStack findEquivalentItemForTorsoShape(ClothingShape.Torso shape, ItemStack itemStack) {
      if (itemStack.getItem() instanceof ExtendedItemProperties ext && ext.getExpectedTorsoShape(itemStack) == shape) {
         return itemStack;
      }

      if (!(itemStack.getItem() instanceof ExtendedItemProperties) && shape == ClothingShape.Torso.DEFAULT) {
         return itemStack;
      } else {
         return itemStack.getItem() instanceof ArmorItem armorItem ? getArmors(armorItem.getMaterial(), EquipmentSlot.CHEST).map(candidate -> {
            ItemStack pseudo = itemStack.transmuteCopy(candidate, itemStack.getCount());
            if (candidate instanceof ExtendedItemProperties ext && ext.getExpectedTorsoShape(pseudo) == shape) {
               return pseudo;
            }

            if (!(candidate instanceof ExtendedItemProperties) && shape == ClothingShape.Torso.DEFAULT) {
               return pseudo;
            } else {
               return null;
            }
         }).filter(Objects::nonNull).findFirst().orElse(null) : null;
      }
   }

   @Nullable
   private static ItemStack findEquivalentItemForLegsShape(ClothingShape.Legs shape, ItemStack itemStack) {
      if (itemStack.getItem() instanceof ExtendedItemProperties ext && ext.getExpectedLegShape(itemStack) == shape) {
         return itemStack;
      }

      if (!(itemStack.getItem() instanceof ExtendedItemProperties) && shape == ClothingShape.Legs.DEFAULT) {
         return itemStack;
      } else {
         return itemStack.getItem() instanceof ArmorItem armorItem ? getArmors(armorItem.getMaterial(), EquipmentSlot.LEGS).map(candidate -> {
            ItemStack pseudo = itemStack.transmuteCopy(candidate, itemStack.getCount());
            if (candidate instanceof ExtendedItemProperties ext && ext.getExpectedLegShape(pseudo) == shape) {
               return pseudo;
            }

            if (!(candidate instanceof ExtendedItemProperties) && shape == ClothingShape.Legs.DEFAULT) {
               return pseudo;
            } else {
               return null;
            }
         }).filter(Objects::nonNull).findFirst().orElse(null) : null;
      }
   }

   @Nullable
   private static ItemStack findEquivalentItemForFeetShape(ClothingShape.Feet shape, ItemStack itemStack) {
      if (itemStack.getItem() instanceof ExtendedItemProperties ext && ext.getExpectedFeetShape(itemStack) == shape) {
         return itemStack;
      }

      if (!(itemStack.getItem() instanceof ExtendedItemProperties) && shape == ClothingShape.Feet.DEFAULT) {
         return itemStack;
      } else {
         return itemStack.getItem() instanceof ArmorItem armorItem ? getArmors(armorItem.getMaterial(), EquipmentSlot.FEET).map(candidate -> {
            ItemStack pseudo = itemStack.transmuteCopy(candidate, itemStack.getCount());
            if (candidate instanceof ExtendedItemProperties ext && ext.getExpectedFeetShape(pseudo) == shape) {
               return pseudo;
            }

            if (!(candidate instanceof ExtendedItemProperties) && shape == ClothingShape.Feet.DEFAULT) {
               return pseudo;
            } else {
               return null;
            }
         }).filter(Objects::nonNull).findFirst().orElse(null) : null;
      }
   }

   @NotNull
   public static ItemStack getFormFitted(LivingEntity wearer, ItemStack itemStack, EquipmentSlot slot) {
      if (!slot.isArmor()) {
         return itemStack;
      } else if (ChangedEnchantments.getItemEnchantmentLevel(wearer.level().registryAccess(), ChangedEnchantments.FORM_FITTING, itemStack) <= 0) {
         return itemStack;
      } else {
         ItemStack equivalent = EntityShape.getShapeOf(wearer).map(shape -> {
            return switch (slot) {
               case HEAD -> findEquivalentItemForHeadShape(shape.headShape, itemStack);
               case CHEST -> findEquivalentItemForTorsoShape(shape.torsoShape, itemStack);
               case LEGS -> findEquivalentItemForLegsShape(shape.legsShape, itemStack);
               case FEET -> findEquivalentItemForFeetShape(shape.feetShape, itemStack);
               default -> null;
            };
         }).orElseGet(() -> {
            return switch (slot) {
               case HEAD -> findEquivalentItemForHeadShape(ClothingShape.Head.DEFAULT, itemStack);
               case CHEST -> findEquivalentItemForTorsoShape(ClothingShape.Torso.DEFAULT, itemStack);
               case LEGS -> findEquivalentItemForLegsShape(ClothingShape.Legs.DEFAULT, itemStack);
               case FEET -> findEquivalentItemForFeetShape(ClothingShape.Feet.DEFAULT, itemStack);
               default -> null;
            };
         });
         return equivalent == null ? itemStack : equivalent;
      }
   }
}

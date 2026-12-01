package net.ltxprogrammer.changed.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Map;
import java.util.Objects;
import java.util.Map.Entry;
import java.util.function.Predicate;
import net.ltxprogrammer.changed.data.AccessorySlotContext;
import net.ltxprogrammer.changed.data.AccessorySlots;
import net.ltxprogrammer.changed.entity.ChangedEntity;
import net.ltxprogrammer.changed.item.AccessoryItem;
import net.ltxprogrammer.changed.process.ProcessTransfur;
import net.ltxprogrammer.changed.util.EntityUtil;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.EnchantmentHelper.EnchantmentVisitor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({EnchantmentHelper.class})
public abstract class EnchantmentHelperMixin {
   // TODO(stage-8): 1.21.1 replaced getDepthStrider & hasAquaAffinity with Attributes.WATER_MOVEMENT_EFFICIENCY / SUBMERGED_MINING_SPEED
   /*
   @Inject(
      method = {"getDepthStrider"},
      at = {@At("RETURN")},
      cancellable = true
   )
   private static void getDepthStrider(LivingEntity le, CallbackInfoReturnable<Integer> callback) {
      if (le instanceof ChangedEntity entity) {
         callback.setReturnValue((Integer)callback.getReturnValue() + entity.getDepthStriderLevel());
      } else {
         ProcessTransfur.ifPlayerTransfurred(
            EntityUtil.playerOrNull(le),
            (java.util.function.Consumer<net.ltxprogrammer.changed.entity.variant.TransfurVariantInstance<?>>) variant -> callback.setReturnValue((Integer)callback.getReturnValue() + variant.getChangedEntity().getDepthStriderLevel())
         );
      }
   }

   @Inject(
      method = {"hasAquaAffinity"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void hasAquaAffinity(LivingEntity le, CallbackInfoReturnable<Boolean> callback) {
      ProcessTransfur.ifPlayerTransfurred(EntityUtil.playerOrNull(le), variant -> {
         if (variant.breatheMode.hasAquaAffinity()) {
            callback.setReturnValue(true);
         }
      });
   }
   */

   @WrapOperation(
      method = {"getRandomItemWith"},
      at = {@At(
         value = "INVOKE",
         target = "Lcom/google/common/collect/Lists;newArrayList()Ljava/util/ArrayList;",
         remap = false
      )},
      require = 0
   )
   private static ArrayList<Entry<EquipmentSlot, ItemStack>> orRandomAccessoryWith(
      Operation<ArrayList<Entry<EquipmentSlot, ItemStack>>> original,
      @Local(argsOnly = true) Holder<Enchantment> enchantment,
      @Local(argsOnly = true) LivingEntity livingEntity,
      @Local(argsOnly = true) Predicate<ItemStack> predicate
   ) {
      ArrayList<Entry<EquipmentSlot, ItemStack>> list = (ArrayList<Entry<EquipmentSlot, ItemStack>>)original.call(new Object[0]);
      AccessorySlots.getForEntity(livingEntity)
         .ifPresent(
            slots -> slots.forEachSlot(
                  (slot, itemStack) -> {
                     if (!itemStack.isEmpty()
                        && itemStack.getItem() instanceof AccessoryItem accessoryItem
                        && EnchantmentHelper.getItemEnchantmentLevel(enchantment, itemStack) > 0
                        && accessoryItem.isConsideredByEnchantment(new AccessorySlotContext<>(livingEntity, slot, itemStack), enchantment)
                        && predicate.test(itemStack)) {
                        list.add(new Entry<EquipmentSlot, ItemStack>() {
                           public EquipmentSlot getKey() {
                              return slot.getEquivalentSlot();
                           }

                           public ItemStack getValue() {
                              return slots.getItem(slot).orElse(ItemStack.EMPTY);
                           }

                           public ItemStack setValue(ItemStack value) {
                              if (value == null) {
                                 throw new IllegalArgumentException("ItemStack cannot be null");
                              } else {
                                 ItemStack old = this.getValue();
                                 slots.setItem(slot, value);
                                 return old;
                              }
                           }
                        });
                     }
                  }
               )
         );
      return list;
   }

   @WrapOperation(
      method = {"getEnchantmentLevel"},
      at = {@At(
         value = "INVOKE",
         target = "Ljava/util/Map;values()Ljava/util/Collection;"
      )},
      require = 0
   )
   private static Collection<ItemStack> includingAccessorySlots(
      Map<EquipmentSlot, ItemStack> instance,
      Operation<Collection<ItemStack>> original,
      @Local(argsOnly = true) Holder<Enchantment> enchantment,
      @Local(argsOnly = true) LivingEntity livingEntity
   ) {
      ArrayList<ItemStack> list = new ArrayList<>(
         Objects.requireNonNullElse((Collection<? extends ItemStack>)original.call(new Object[]{instance}), Collections.EMPTY_LIST)
      );
      AccessorySlots.getForEntity(livingEntity)
         .ifPresent(
            slots -> slots.forEachSlot(
                  (slot, itemStack) -> {
                     if (!itemStack.isEmpty()
                        && itemStack.getItem() instanceof AccessoryItem accessoryItem
                        && accessoryItem.isConsideredByEnchantment(new AccessorySlotContext<>(livingEntity, slot, itemStack), enchantment)) {
                        list.add(itemStack);
                     }
                  }
               )
         );
      return list;
   }

   @Inject(
      method = {"doPostHurtEffects", "doPostDamageEffects"},
      at = {@At("TAIL")},
      require = 0
   )
   private static void andPostEffectsOnAccessories(LivingEntity livingEntity, Entity target, CallbackInfo ci, @Local EnchantmentVisitor visitor) {
      AccessorySlots.getForEntity(livingEntity).ifPresent(slots -> slots.forEachSlot((slot, itemStack) -> {
            if (!itemStack.isEmpty() && itemStack.getItem() instanceof AccessoryItem accessoryItem) {
               for (it.unimi.dsi.fastutil.objects.Object2IntMap.Entry<Holder<Enchantment>> entry : itemStack.getAllEnchantments(livingEntity.registryAccess().lookupOrThrow(Registries.ENCHANTMENT)).entrySet()) {
                  if (accessoryItem.isConsideredByEnchantment(new AccessorySlotContext<>(livingEntity, slot, itemStack), entry.getKey())) {
                     visitor.accept(entry.getKey(), entry.getIntValue());
                  }
               }
            }
         }));
   }
}

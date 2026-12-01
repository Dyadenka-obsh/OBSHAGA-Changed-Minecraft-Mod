package net.ltxprogrammer.changed.entity.decoration;

import net.ltxprogrammer.changed.entity.variant.ClothingShape;
import net.ltxprogrammer.changed.entity.variant.EntityShape;
import net.ltxprogrammer.changed.item.ExtendedItemProperties;
import net.ltxprogrammer.changed.world.enchantments.FormFittingEnchantment;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import org.jetbrains.annotations.NotNull;

public abstract class AbstractArmorStand extends ArmorStand implements EntityShape.Provider {
   public AbstractArmorStand(EntityType<? extends AbstractArmorStand> entityType, Level level) {
      super(entityType, level);
   }

   @NotNull
   @Override
   public abstract EntityShape getEntityShape();

   protected boolean swapItem(Player player, EquipmentSlot slot, ItemStack itemStack, InteractionHand hand) {
      if (itemStack.isEmpty()) {
         return super.swapItem(player, slot, itemStack, hand);
      } else {
         ItemStack testingStack = FormFittingEnchantment.getFormFitted(this, itemStack, slot);
         if (testingStack.getItem() instanceof ExtendedItemProperties ext) {
            if (!ext.allowedInSlot(testingStack, this, slot)) {
               return false;
            }
         } else {
            boolean shapeFits = switch (slot) {
               case HEAD -> this.getEntityShape().getHeadShape() == ClothingShape.Head.ANTHRO;
               case CHEST -> this.getEntityShape().getTorsoShape() == ClothingShape.Torso.ANTHRO;
               case LEGS -> this.getEntityShape().getLegsShape() == ClothingShape.Legs.BIPEDAL;
               case FEET -> this.getEntityShape().getFeetShape() == ClothingShape.Feet.BIPEDAL;
               default -> true;
            };
            if (!shapeFits) {
               return false;
            }
         }

         return super.swapItem(player, slot, itemStack, hand);
      }
   }

   protected void brokenByPlayer(@NotNull DamageSource damageSource) {
      ItemStack itemstack = this.getPickResult();
      if (this.hasCustomName()) {
         itemstack.set(DataComponents.CUSTOM_NAME, this.getCustomName());
      }

      Block.popResource(this.level(), this.blockPosition(), itemstack);
      if (this.level() instanceof ServerLevel serverLevel) {
         this.brokenByAnything(serverLevel, damageSource);
      }
   }
}

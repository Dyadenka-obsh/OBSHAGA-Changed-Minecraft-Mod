package net.ltxprogrammer.changed.entity.beast;

import net.ltxprogrammer.changed.entity.TransfurMode;
import net.ltxprogrammer.changed.entity.variant.EntityShape;
import net.ltxprogrammer.changed.entity.variant.TransfurVariant;
import net.ltxprogrammer.changed.init.ChangedAttributes;
import net.ltxprogrammer.changed.init.ChangedTransfurVariants;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.AttributeMap;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.common.NeoForgeMod;
import org.jetbrains.annotations.NotNull;

public class PureWhiteLatexWolfPup extends PureWhiteLatexWolf {
   public PureWhiteLatexWolfPup(EntityType<? extends PureWhiteLatexWolfPup> type, Level level) {
      super(type, level);
   }

   @Override
   protected void setAttributes(AttributeMap attributes) {
      super.setAttributes(attributes);
      attributes.getInstance(Attributes.MOVEMENT_SPEED).setBaseValue(1.25);
      attributes.getInstance(NeoForgeMod.SWIM_SPEED).setBaseValue(0.975);
      attributes.getInstance(Attributes.ATTACK_DAMAGE).setBaseValue(2.0);
      attributes.getInstance(Attributes.FOLLOW_RANGE).setBaseValue(16.0);
      attributes.getInstance(Attributes.MAX_HEALTH).setBaseValue(12.0);
      attributes.getInstance(ChangedAttributes.FALL_RESISTANCE).setBaseValue(2.5);
   }

   @Override
   protected float getEyeHeightMul() {
      return this.isCrouching() ? 0.65F : 0.8F;
   }

   public boolean canBeLeashed(Player player) {
      return !this.isLeashed();
   }

   @Override
   public TransfurMode getTransfurMode() {
      return TransfurMode.ABSORPTION;
   }

   @Override
   protected TransfurVariant<?> getTransfurVariant() {
      return (TransfurVariant<?>)ChangedTransfurVariants.PURE_WHITE_LATEX_WOLF.get();
   }

   @NotNull
   @Override
   public EntityShape getEntityShape() {
      return EntityShape.FERAL;
   }

   @Override
   public boolean isItemAllowedInSlot(ItemStack stack, EquipmentSlot slot) {
      return slot.isArmor() ? false : super.isItemAllowedInSlot(stack, slot);
   }
}

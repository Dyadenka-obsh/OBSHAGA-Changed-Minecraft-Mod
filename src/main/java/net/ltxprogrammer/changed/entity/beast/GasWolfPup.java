package net.ltxprogrammer.changed.entity.beast;

import net.ltxprogrammer.changed.ability.IAbstractChangedEntity;
import net.ltxprogrammer.changed.entity.TransfurMode;
import net.ltxprogrammer.changed.entity.variant.EntityShape;
import net.ltxprogrammer.changed.entity.variant.TransfurVariant;
import net.ltxprogrammer.changed.init.ChangedAttributes;
import net.ltxprogrammer.changed.init.ChangedSounds;
import net.ltxprogrammer.changed.init.ChangedTransfurVariants;
import net.ltxprogrammer.changed.process.ProcessTransfur;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.AttributeMap;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.common.NeoForgeMod;
import org.jetbrains.annotations.NotNull;

public class GasWolfPup extends GasWolfMale {
   protected static final int MAX_AGE = 72000;
   protected int age = 0;

   public GasWolfPup(EntityType<? extends GasWolfPup> type, Level level) {
      super(type, level);
   }

   @Override
   protected void setAttributes(AttributeMap attributes) {
      super.setAttributes(attributes);
      attributes.getInstance(Attributes.MOVEMENT_SPEED).setBaseValue(1.25);
      attributes.getInstance(NeoForgeMod.SWIM_SPEED).setBaseValue(0.975);
      attributes.getInstance(Attributes.ATTACK_DAMAGE).setBaseValue(2.0);
      attributes.getInstance(Attributes.MAX_HEALTH).setBaseValue(12.0);
      attributes.getInstance(ChangedAttributes.FALL_RESISTANCE).setBaseValue(2.5);
   }

   @Override
   public void readAdditionalSaveData(CompoundTag tag) {
      super.readAdditionalSaveData(tag);
      this.age = tag.getInt("age");
   }

   @Override
   public void addAdditionalSaveData(CompoundTag tag) {
      super.addAdditionalSaveData(tag);
      tag.putInt("age", this.age);
   }

   @Override
   protected float getEyeHeightMul() {
      return this.isCrouching() ? 0.65F : 0.8F;
   }

   @Override
   public TransfurMode getTransfurMode() {
      return TransfurMode.NONE;
   }

   @NotNull
   @Override
   public EntityShape getEntityShape() {
      return EntityShape.FERAL;
   }

   @Override
   public void variantTick(Level level) {
      super.variantTick(level);
      this.age++;
      int checkAge = ProcessTransfur.ifPlayerTransfurred(this.getUnderlyingPlayer(), variant -> variant.ageAsVariant, () -> this.age);
      if (!level.isClientSide && checkAge > 72000) {
         IAbstractChangedEntity conversionEntity = IAbstractChangedEntity.forEntity(this);
         TransfurVariant<?> newVariant = ChangedTransfurVariants.Gendered.GAS_WOLVES.getRandomVariant(this.level().random);
         conversionEntity.replaceVariant(newVariant);
         ChangedSounds.broadcastSound(conversionEntity.getEntity(), newVariant.sound, 1.0F, 1.0F);
         conversionEntity.getEntity().heal(12.0F);
      }
   }

   public boolean canBeLeashed(Player player) {
      return !this.isLeashed();
   }

   @Override
   public boolean isItemAllowedInSlot(ItemStack stack, EquipmentSlot slot) {
      return slot.isArmor() ? false : super.isItemAllowedInSlot(stack, slot);
   }
}

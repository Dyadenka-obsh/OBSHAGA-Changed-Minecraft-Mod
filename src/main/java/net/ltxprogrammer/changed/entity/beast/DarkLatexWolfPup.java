package net.ltxprogrammer.changed.entity.beast;

import net.ltxprogrammer.changed.ability.IAbstractChangedEntity;
import net.ltxprogrammer.changed.entity.TransfurCause;
import net.ltxprogrammer.changed.entity.TransfurMode;
import net.ltxprogrammer.changed.entity.ai.DarkLatexFavor;
import net.ltxprogrammer.changed.entity.latex.SpreadingLatexType;
import net.ltxprogrammer.changed.entity.variant.EntityShape;
import net.ltxprogrammer.changed.entity.variant.TransfurVariant;
import net.ltxprogrammer.changed.init.ChangedAttributes;
import net.ltxprogrammer.changed.init.ChangedLatexTypes;
import net.ltxprogrammer.changed.init.ChangedSounds;
import net.ltxprogrammer.changed.init.ChangedTransfurVariants;
import net.ltxprogrammer.changed.process.ProcessTransfur;
import net.ltxprogrammer.changed.util.Color3;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.network.syncher.SynchedEntityData.Builder;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.attributes.AttributeMap;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal.Flag;
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.common.NeoForgeMod;
import org.jetbrains.annotations.NotNull;

public class DarkLatexWolfPup extends AbstractDarkLatexEntity {
   protected static final int MAX_AGE = 72000;
   protected int age = 0;
   protected int ticksLeftAsPuddle = 0;
   private static final EntityDataAccessor<Boolean> DATA_PUDDLE_ID = SynchedEntityData.defineId(DarkLatexWolfPup.class, EntityDataSerializers.BOOLEAN);

   public DarkLatexWolfPup(EntityType<? extends DarkLatexWolfPup> type, Level level) {
      super(type, level);
   }

   protected PathNavigation createNavigation(Level level) {
      final DarkLatexWolfPup self = this;
      return new GroundPathNavigation(this, level) {
         protected boolean canUpdatePath() {
            return super.canUpdatePath() && !self.isPuddle();
         }
      };
   }

   @Override
   public boolean tryTransfurTarget(Entity entity) {
      return false;
   }

   @Override
   public boolean doHurtTarget(Entity entity) {
      if (entity instanceof LivingEntity livingEntity) {
         if (!this.isPuddle()) {
            this.playSound((SoundEvent)ChangedSounds.DARK_LATEX_PUP_FORM_PUDDLE.get(), 1.0F, 1.0F);
         }

         this.setPuddle(true);
         this.ticksLeftAsPuddle = 120;
         livingEntity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 100, 2, false, false, false));
      }

      return true;
   }

   @Override
   protected void defineSynchedData(Builder builder) {
      super.defineSynchedData(builder);
      builder.define(DATA_PUDDLE_ID, false);
   }

   public void setPuddle(boolean isPuddle) {
      this.goalSelector.setControlFlag(Flag.MOVE, !isPuddle);
      this.entityData.set(DATA_PUDDLE_ID, isPuddle);
   }

   public boolean isPuddle() {
      return (Boolean)this.entityData.get(DATA_PUDDLE_ID);
   }

   @Override
   public void tick() {
      super.tick();
      if (this.ticksLeftAsPuddle > 0) {
         this.navigation.stop();
         this.setDeltaMovement(0.0, Math.min(this.getDeltaMovement().y, 0.0), 0.0);
         this.ticksLeftAsPuddle--;
         if (this.ticksLeftAsPuddle <= 0) {
            this.setPuddle(false);
         }
      }

      this.refreshDimensions();
   }

   @Override
   public TransfurMode getTransfurMode() {
      return TransfurMode.NONE;
   }

   @Override
   public Color3 getTransfurColor(TransfurCause cause) {
      return Color3.DARK;
   }

   public void setSharedFlag(int p_20116_, boolean p_20117_) {
      super.setSharedFlag(p_20116_, p_20117_);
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
      if (this.isCrouching()) {
         return 0.65F;
      } else {
         return this.isPuddle() ? 0.9F : 0.8F;
      }
   }

   @Override
   protected EntityDimensions getDefaultDimensions(Pose pose) {
      EntityDimensions core = super.getDefaultDimensions(pose);
      return this.isPuddle() ? EntityDimensions.scalable(core.width() + 0.4F, core.height() - 0.5F) : core;
   }

   @Override
   public void variantTick(Level level) {
      super.variantTick(level);
      this.age++;
      int checkAge = ProcessTransfur.ifPlayerTransfurred(this.getUnderlyingPlayer(), variant -> variant.ageAsVariant, () -> this.age);
      if (!level.isClientSide && checkAge > 72000) {
         IAbstractChangedEntity conversionEntity = IAbstractChangedEntity.forEntity(this);
         TransfurVariant<?> newVariant = ChangedTransfurVariants.Gendered.DARK_LATEX_WOLVES.getRandomVariant(this.level().random);
         conversionEntity.replaceVariant(newVariant);
         ChangedSounds.broadcastSound(conversionEntity.getEntity(), newVariant.sound, 1.0F, 1.0F);
         conversionEntity.getEntity().heal(12.0F);
      }
   }

   public boolean canBeLeashed(Player player) {
      return !this.isLeashed();
   }

   @Override
   protected InteractionResult mobInteract(Player player, InteractionHand hand) {
      ItemStack itemstack = player.getItemInHand(hand);
      if (!this.level().isClientSide) {
         if (!this.isTame() && this.isTameItem(itemstack)) {
            if (!player.getAbilities().instabuild) {
               itemstack.shrink(1);
            }

            ProcessTransfur.ifPlayerTransfurred(
               player,
               variant -> {
                  if (((SpreadingLatexType.DarkLatex)ChangedLatexTypes.DARK_LATEX.get()).isFriendlyTo(variant.getLatexType()) && this.random.nextInt(3) == 0) {
                     this.tame(player);
                     this.navigation.stop();
                     this.setTarget(null);
                     this.level().broadcastEntityEvent(this, (byte)7);
                  } else if (!((SpreadingLatexType.DarkLatex)ChangedLatexTypes.DARK_LATEX.get()).isHostileTo(variant.getLatexType())
                     && this.random.nextInt(10) == 0) {
                     this.tame(player);
                     this.navigation.stop();
                     this.setTarget(null);
                     this.level().broadcastEntityEvent(this, (byte)7);
                  } else {
                     this.level().broadcastEntityEvent(this, (byte)6);
                  }
               },
               () -> {
                  if (this.random.nextInt(10) == 0) {
                     this.tame(player);
                     this.navigation.stop();
                     this.setTarget(null);
                     this.level().broadcastEntityEvent(this, (byte)7);
                  } else {
                     this.level().broadcastEntityEvent(this, (byte)6);
                  }
               }
            );
            return InteractionResult.SUCCESS;
         } else {
            return super.mobInteract(player, hand);
         }
      } else {
         boolean flag = this.isOwnedBy(player) || this.isTame() || this.isTameItem(itemstack) && !this.isTame();
         return flag ? InteractionResult.CONSUME : InteractionResult.PASS;
      }
   }

   @Override
   public boolean canDoFavor(DarkLatexFavor favor) {
      return favor == DarkLatexFavor.NONE;
   }

   @Override
   protected void setAttributes(AttributeMap attributes) {
      super.setAttributes(attributes);
      attributes.getInstance(Attributes.MOVEMENT_SPEED).setBaseValue(1.25);
      attributes.getInstance(NeoForgeMod.SWIM_SPEED).setBaseValue(0.975);
      attributes.getInstance(Attributes.MAX_HEALTH).setBaseValue(12.0);
      attributes.getInstance(ChangedAttributes.FALL_RESISTANCE).setBaseValue(2.5);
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

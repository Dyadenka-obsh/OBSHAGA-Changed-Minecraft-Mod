package net.ltxprogrammer.changed.entity.beast;

import net.ltxprogrammer.changed.entity.AttributePresets;
import net.ltxprogrammer.changed.entity.ChangedEntity;
import net.ltxprogrammer.changed.entity.PowderSnowWalkable;
import net.ltxprogrammer.changed.entity.TransfurMode;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.attributes.AttributeMap;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.fluids.FluidType;

public abstract class AbstractPooltoy extends ChangedEntity implements PowderSnowWalkable {
   protected float crouchImpulse = 0.0F;
   protected Pose lastPose = Pose.STANDING;

   public AbstractPooltoy(EntityType<? extends ChangedEntity> type, Level level) {
      super(type, level);
   }

   public int getTicksRequiredToFreeze() {
      return 240;
   }

   @Override
   public TransfurMode getTransfurMode() {
      return TransfurMode.NONE;
   }

   public SoundEvent getHurtSound(DamageSource ds) {
      return (SoundEvent)BuiltInRegistries.SOUND_EVENT.get(ResourceLocation.parse("entity.generic.hurt"));
   }

   public SoundEvent getDeathSound() {
      return (SoundEvent)BuiltInRegistries.SOUND_EVENT.get(ResourceLocation.parse("entity.generic.death"));
   }

   @Override
   public void addAdditionalSaveData(CompoundTag p_20139_) {
      super.addAdditionalSaveData(p_20139_);
   }

   @Override
   protected void setAttributes(AttributeMap attributes) {
      super.setAttributes(attributes);
      AttributePresets.wolfLike(attributes);
   }

   public boolean canDrownInFluidType(FluidType type) {
      return false;
   }

   public void applyTerminalVelocity(LivingEntity entity) {
      Vec3 delta = entity.getDeltaMovement();
      entity.setDeltaMovement(delta.x, Mth.clamp(delta.y, -0.5, 0.5), delta.z);
      entity.resetFallDistance();
   }

   @Override
   public float getVerticalSpringOffset() {
      return this.crouchImpulse;
   }

   @Override
   public void variantTick(Level level) {
      Pose currentPose = this.getPose();
      if (this.lastPose == Pose.STANDING && currentPose == Pose.CROUCHING) {
         this.crouchImpulse = -0.7F;
      } else if (this.lastPose == Pose.CROUCHING && currentPose == Pose.STANDING) {
         this.crouchImpulse = 0.7F;
      } else {
         this.crouchImpulse = 0.0F;
      }

      this.lastPose = currentPose;
      super.variantTick(level);
      LivingEntity entity = this.maybeGetUnderlying();
      if (entity.isInWaterOrBubble()) {
         double floatAmount = (double)entity.getAirSupply() / (double)entity.getMaxAirSupply();
         entity.setDeltaMovement(entity.getDeltaMovement().add(0.0, floatAmount * 0.06, 0.0));
      }

      this.applyTerminalVelocity(entity);
   }
}

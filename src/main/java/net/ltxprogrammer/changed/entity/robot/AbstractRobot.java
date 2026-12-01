package net.ltxprogrammer.changed.entity.robot;

import javax.annotation.Nullable;
import net.ltxprogrammer.changed.block.IRobotCharger;
import net.ltxprogrammer.changed.util.UniversalDist;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.Entity.RemovalReason;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.pathfinder.PathType;

public abstract class AbstractRobot extends PathfinderMob {
   protected static final EntityDataAccessor<Integer> DATA_ID_HURT = SynchedEntityData.defineId(AbstractRobot.class, EntityDataSerializers.INT);
   protected static final EntityDataAccessor<Float> DATA_ID_HURTDIR = SynchedEntityData.defineId(AbstractRobot.class, EntityDataSerializers.FLOAT);
   protected static final EntityDataAccessor<Float> DATA_ID_DAMAGE = SynchedEntityData.defineId(AbstractRobot.class, EntityDataSerializers.FLOAT);
   protected static final EntityDataAccessor<Float> DATA_ID_CHARGE = SynchedEntityData.defineId(AbstractRobot.class, EntityDataSerializers.FLOAT);
   protected static final EntityDataAccessor<Boolean> DATA_ID_CHARGING = SynchedEntityData.defineId(AbstractRobot.class, EntityDataSerializers.BOOLEAN);
   @Nullable
   protected BlockPos closestCharger;
   private int runningCooldown = 0;

   protected AbstractRobot(EntityType<? extends PathfinderMob> type, Level level) {
      super(type, level);
      this.setPathfindingMalus(PathType.WATER, -1.0F);
   }

   public abstract boolean isAffectedByWater();

   public abstract float getMaxDamage();

   public abstract ChargerType getChargerType();

   @Nullable
   public SoundEvent getRunningSound() {
      return null;
   }

   public int getRunningSoundDuration() {
      return 20;
   }

   public void playRunningSound() {
      if (this.runningCooldown > 0) {
         this.runningCooldown--;
      } else {
         this.runningCooldown = this.getRunningSoundDuration();
         SoundEvent sound = this.getRunningSound();
         if (sound != null && this.level().isClientSide) {
            this.level().playSound(UniversalDist.getLocalPlayer(), this, sound, SoundSource.NEUTRAL, 0.5F, 1.0F);
         }
      }
   }

   public void broadcastNearbyCharger(BlockPos where, ChargerType type) {
      this.broadcastNearbyCharger(where, type, true);
   }

   public void broadcastNearbyCharger(BlockPos where, ChargerType type, boolean useable) {
      if (!useable && this.closestCharger != null && this.closestCharger.equals(where)) {
         this.closestCharger = null;
      } else if (type == this.getChargerType()) {
         if (this.closestCharger == null || this.blockPosition().distManhattan(where) <= this.blockPosition().distManhattan(this.closestCharger)) {
            this.closestCharger = where;
         }
      }
   }

   protected void defineSynchedData(SynchedEntityData.Builder builder) {
      super.defineSynchedData(builder);
      builder.define(DATA_ID_HURT, 0);
      builder.define(DATA_ID_HURTDIR, 0.0F);
      builder.define(DATA_ID_DAMAGE, 0.0F);
      builder.define(DATA_ID_CHARGE, 1.0F);
      builder.define(DATA_ID_CHARGING, false);
   }

   public void setDamage(float value) {
      this.entityData.set(DATA_ID_DAMAGE, value);
   }

   public float getDamage() {
      return (Float)this.entityData.get(DATA_ID_DAMAGE);
   }

   public void setHurtTime(int value) {
      this.entityData.set(DATA_ID_HURT, value);
   }

   public int getHurtTime() {
      return (Integer)this.entityData.get(DATA_ID_HURT);
   }

   public void setHurtDir(float value) {
      this.entityData.set(DATA_ID_HURTDIR, value);
   }

   public float getHurtDir() {
      return (Float)this.entityData.get(DATA_ID_HURTDIR);
   }

   public void setCharge(float value) {
      this.entityData.set(DATA_ID_CHARGE, value);
   }

   public float getCharge() {
      return (Float)this.entityData.get(DATA_ID_CHARGE);
   }

   public boolean isLowBattery() {
      return this.getCharge() < 0.15F;
   }

   public boolean isSufficientlyCharged() {
      return this.getCharge() > 0.8F;
   }

   public boolean isCharging() {
      return (Boolean)this.entityData.get(DATA_ID_CHARGING);
   }

   public void setCharging(boolean value) {
      this.entityData.set(DATA_ID_CHARGING, value);
   }

   public void addAdditionalSaveData(CompoundTag tag) {
      super.addAdditionalSaveData(tag);
      tag.putFloat("DamageLevel", this.getDamage());
      tag.putFloat("ChargeLevel", this.getCharge());
      tag.putBoolean("IsCharging", this.isCharging());
   }

   public void readAdditionalSaveData(CompoundTag tag) {
      super.readAdditionalSaveData(tag);
      if (tag.contains("DamageLevel")) {
         this.setDamage(tag.getFloat("DamageLevel"));
      }

      if (tag.contains("ChargeLevel")) {
         this.setCharge(tag.getFloat("ChargeLevel"));
      }

      if (tag.contains("IsCharging")) {
         this.setCharging(tag.getBoolean("IsCharging"));
      }
   }

   protected float getChargeDecay() {
      return 1.6666666E-4F;
   }

   protected float getChargeRate() {
      return 4.1666668E-4F;
   }

   public void tick() {
      super.tick();
      boolean damageByWater = this.isAffectedByWater() && this.isInWater();
      if (this.getHurtTime() > 0) {
         this.setHurtTime(this.getHurtTime() - 1);
      }

      if (this.getDamage() > 0.0F && !damageByWater) {
         this.setDamage(this.getDamage() - 1.0F);
      } else if (damageByWater) {
         this.setDamage(this.getDamage() + 2.0F);
         if (this.getDamage() > this.getMaxDamage()) {
            if (this.level().getGameRules().getBoolean(GameRules.RULE_DOENTITYDROPS)) {
               this.spawnAtLocation(this.getDropItem());
            }

            this.discard();
         }
      }

      if (this.getCharge() > 0.0F && !this.isCharging()) {
         this.playRunningSound();
         this.setCharge(Mth.clamp(this.getCharge() - this.getChargeDecay(), 0.0F, 1.0F));
      } else if (this.getCharge() < 1.0F && this.isCharging()) {
         this.setCharge(Mth.clamp(this.getCharge() + this.getChargeRate(), 0.0F, 1.0F));
         if (this.getCharge() >= 1.0F && !this.hasCustomName()) {
            this.detachFromCharger();
         }
      }
   }

   public ItemStack getDropItem() {
      return ItemStack.EMPTY;
   }

   public void loadFromItemStack(ItemStack stack) {
   }

   public boolean hurt(DamageSource source, float damage) {
      if (this.isInvulnerableTo(source)) {
         return false;
      } else if (!this.level().isClientSide && !this.isRemoved()) {
         this.setHurtDir(-this.getHurtDir());
         this.setHurtTime(10);
         this.setDamage(this.getDamage() + damage * 10.0F);
         if (source.getEntity() instanceof LivingEntity livingEntity) {
            this.setLastHurtByMob(livingEntity);
         }

         this.markHurt();
         this.gameEvent(GameEvent.ENTITY_DAMAGE, source.getEntity());
         boolean flag = source.getEntity() instanceof Player && ((Player)source.getEntity()).getAbilities().instabuild;
         if (flag || this.getDamage() > this.getMaxDamage()) {
            if (!flag && this.level().getGameRules().getBoolean(GameRules.RULE_DOENTITYDROPS)) {
               this.spawnAtLocation(this.getDropItem());
            }

            this.discard();
         }

         return true;
      } else {
         return true;
      }
   }

   public boolean isPersistenceRequired() {
      return true;
   }

   public float roundYRotToAxis(float yRot) {
      yRot /= 90.0F;
      yRot = (float)Math.round(yRot);
      return yRot * 90.0F;
   }

   public void stopSleeping() {
      this.detachFromCharger();
      super.stopSleeping();
   }

   protected void detachFromCharger() {
      if (this.isCharging() && this.getSleepingPos().isPresent()) {
         BlockPos chargerPos = (BlockPos)this.getSleepingPos().get();
         BlockState chargerState = this.level().getBlockState(chargerPos);
         if (chargerState.getBlock() instanceof IRobotCharger charger) {
            charger.acceptRobotRemoved(chargerState, this.level(), chargerPos, this);
         }
      }
   }

   public void remove(RemovalReason reason) {
      switch (reason) {
         case KILLED:
         case DISCARDED:
            this.detachFromCharger();
         default:
            super.remove(reason);
      }
   }

   public static class SeekCharger extends Goal {
      public final AbstractRobot robot;
      private final double speedModifier;

      public SeekCharger(AbstractRobot robot, double speedModifier) {
         this.robot = robot;
         this.speedModifier = speedModifier;
      }

      public boolean canUse() {
         return this.robot.isLowBattery() && this.robot.closestCharger != null;
      }

      public void start() {
         super.start();
         if (this.robot.closestCharger != null) {
            this.robot.getNavigation().moveTo(this.robot.getNavigation().createPath(this.robot.closestCharger, 0), this.speedModifier);
         }
      }

      public void tick() {
         super.tick();
         if (this.robot.getNavigation().isDone() && this.robot.closestCharger != null) {
            BlockState state = this.robot.level().getBlockState(this.robot.closestCharger);
            if (state.getBlock() instanceof IRobotCharger charger) {
               charger.acceptRobot(state, this.robot.level(), this.robot.closestCharger, this.robot);
            }

            this.robot.closestCharger = null;
         }
      }

      public void stop() {
         super.stop();
         this.robot.getNavigation().stop();
      }
   }
}

package net.ltxprogrammer.changed.entity.robot;

import com.mojang.datafixers.util.Pair;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.ltxprogrammer.changed.block.AbstractLargePanel;
import net.ltxprogrammer.changed.block.NineSection;
import net.ltxprogrammer.changed.data.AccessorySlotType;
import net.ltxprogrammer.changed.data.AccessorySlots;
import net.ltxprogrammer.changed.entity.variant.TransfurVariantInstance;
import net.ltxprogrammer.changed.init.ChangedAccessorySlots;
import net.ltxprogrammer.changed.init.ChangedItems;
import net.ltxprogrammer.changed.init.ChangedSounds;
import net.ltxprogrammer.changed.init.ChangedTags;
import net.ltxprogrammer.changed.item.ExoskeletonItem;
import net.ltxprogrammer.changed.item.LaserReactiveItem;
import net.ltxprogrammer.changed.process.ProcessTransfur;
import net.ltxprogrammer.changed.util.EntityUtil;
import net.ltxprogrammer.changed.util.ItemUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier.Builder;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.Path;

public class Exoskeleton extends AbstractRobot {
   private static final EntityDataAccessor<Integer> DATA_ID_ATTACK_TARGET = SynchedEntityData.defineId(Exoskeleton.class, EntityDataSerializers.INT);
   @Nullable
   private LivingEntity clientSideCachedAttackTarget;
   private int clientSideAttackTime;
   private ListTag savedEnchantments = new ListTag();

   public static Optional<Pair<ItemStack, ExoskeletonItem<?>>> getEntityExoskeleton(LivingEntity entity) {
      return AccessorySlots.getForEntity(entity)
         .flatMap(slots -> slots.getItem((AccessorySlotType)ChangedAccessorySlots.FULL_BODY.get()))
         .map(stack -> stack.getItem() instanceof ExoskeletonItem<?> exo ? Pair.of(stack, exo) : null);
   }

   public Exoskeleton(EntityType<? extends Exoskeleton> p_21368_, Level p_21369_) {
      super(p_21368_, p_21369_);
   }

   @Override
   public ItemStack getDropItem() {
      ItemStack stack = new ItemStack((ItemLike)ChangedItems.EXOSKELETON.get());
      stack.setDamageValue((int)((1.0F - this.getCharge()) * (float)stack.getMaxDamage()));
      if (this.hasCustomName()) {
         stack.set(net.minecraft.core.component.DataComponents.CUSTOM_NAME, this.getCustomName());
      }

      if (this.savedEnchantments != null && !this.savedEnchantments.isEmpty() && this.savedEnchantments.get(0) instanceof CompoundTag encTag) {
         net.minecraft.world.item.enchantment.ItemEnchantments.CODEC
            .parse(this.registryAccess().createSerializationContext(net.minecraft.nbt.NbtOps.INSTANCE), encTag)
            .result()
            .ifPresent(enchantments -> net.minecraft.world.item.enchantment.EnchantmentHelper.setEnchantments(stack, enchantments));
      }
      return stack;
   }

   @Override
   public void loadFromItemStack(ItemStack stack) {
      this.setCharge(1.0F - (float)stack.getDamageValue() / (float)stack.getMaxDamage());
      if (stack.has(net.minecraft.core.component.DataComponents.CUSTOM_NAME)) {
         this.setCustomName(stack.getHoverName());
      }

      this.savedEnchantments = new ListTag();
      net.minecraft.world.item.enchantment.ItemEnchantments enchantments = net.minecraft.world.item.enchantment.EnchantmentHelper.getEnchantmentsForCrafting(stack);
      if (!enchantments.isEmpty()) {
         net.minecraft.world.item.enchantment.ItemEnchantments.CODEC
            .encodeStart(this.registryAccess().createSerializationContext(net.minecraft.nbt.NbtOps.INSTANCE), enchantments)
            .result()
            .ifPresent(tag -> {
               if (tag instanceof CompoundTag compound) {
                  this.savedEnchantments.add(compound);
               }
            });
      }
   }

   @Override
   public void addAdditionalSaveData(CompoundTag tag) {
      super.addAdditionalSaveData(tag);
      tag.put("Enchantments", this.savedEnchantments);
   }

   @Override
   public void readAdditionalSaveData(CompoundTag tag) {
      super.readAdditionalSaveData(tag);
      this.savedEnchantments = tag.getList("Enchantments", 10);
   }

   @Override
   protected EntityDimensions getDefaultDimensions(Pose pose) {
      EntityDimensions dims = this.isCharging() && pose == Pose.SLEEPING ? super.getDefaultDimensions(Pose.STANDING) : super.getDefaultDimensions(pose);
      return this.isCharging() ? dims.withEyeHeight(this.getSleepOffset()) : dims;
   }

   protected float getSleepOffset() {
      return 0.125F;
   }

   protected boolean targetAlreadyHasExo(LivingEntity entity) {
      return AccessorySlots.isWearing(entity, stack -> stack.is((Item)ChangedItems.EXOSKELETON.get()));
   }

   protected boolean targetIsBenignLatex(LivingEntity entity) {
      if (this.targetAlreadyHasExo(entity)) {
         return false;
      } else {
         return ProcessTransfur.getPlayerTransfurVariantSafe(EntityUtil.playerOrNull(entity)).map(TransfurVariantInstance::isTransfurring).orElse(false)
            ? false
            : EntityUtil.maybeGetOverlaying(entity).getType().is(ChangedTags.EntityTypes.BENIGN_LATEXES);
      }
   }

   protected boolean targetHasBenignPants(LivingEntity entity) {
      if (this.targetAlreadyHasExo(entity)) {
         return false;
      }
      return EntityUtil.maybeGetOverlaying(entity).getType().is(ChangedTags.EntityTypes.HUMANOIDS)
         && AccessorySlots.isWearing(entity, stack -> stack.is(ChangedItems.BENIGN_SHORTS.get()));
   }

   protected void registerGoals() {
      super.registerGoals();
      this.goalSelector.addGoal(1, new AbstractRobot.SeekCharger(this, 0.45));
      this.goalSelector.addGoal(2, new Exoskeleton.ExoskeletonRestrainGoal(this, 0.4, false));
      this.goalSelector.addGoal(3, new Exoskeleton.ExoskeletonTransfurGoal(this, 0.4, false));
      this.goalSelector.addGoal(4, new Exoskeleton.ExoskeletonWanderGoal(this, 0.3, 120, false));
      this.targetSelector.addGoal(1, new NearestAttackableTargetGoal<>(this, LivingEntity.class, 10, true, false, this::targetIsBenignLatex));
      this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, LivingEntity.class, 10, true, false, this::targetHasBenignPants));
   }

   @Override
   protected void defineSynchedData(SynchedEntityData.Builder builder) {
      super.defineSynchedData(builder);
      builder.define(DATA_ID_ATTACK_TARGET, 0);
   }

   public int getAttackDuration() {
      return 50;
   }

   void setActiveAttackTarget(LivingEntity entity) {
      this.entityData.set(DATA_ID_ATTACK_TARGET, entity.getId());
   }

   void setActiveAttackTarget(int entityId) {
      this.entityData.set(DATA_ID_ATTACK_TARGET, entityId);
   }

   public boolean hasActiveAttackTarget() {
      return (Integer)this.entityData.get(DATA_ID_ATTACK_TARGET) != 0;
   }

   @Nullable
   public LivingEntity getActiveAttackTarget() {
      if (!this.hasActiveAttackTarget()) {
         return null;
      } else if (this.level().isClientSide) {
         if (this.clientSideCachedAttackTarget != null) {
            return this.clientSideCachedAttackTarget;
         } else {
            Entity entity = this.level().getEntity((Integer)this.entityData.get(DATA_ID_ATTACK_TARGET));
            if (entity instanceof LivingEntity) {
               this.clientSideCachedAttackTarget = (LivingEntity)entity;
               return this.clientSideCachedAttackTarget;
            } else {
               return null;
            }
         }
      } else {
         return this.getTarget();
      }
   }

   public static Builder createAttributes() {
      return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 30.0).add(Attributes.ARMOR, 20.0).add(Attributes.MOVEMENT_SPEED, 0.65);
   }

   protected void playStepSound(BlockPos blockPos, BlockState state) {
      this.playSound((SoundEvent)ChangedSounds.EXOSKELETON_STEP.get(), 0.3F, 0.75F + this.random.nextFloat() * 0.2F);
   }

   @Override
   public boolean isAffectedByWater() {
      return true;
   }

   @Override
   public SoundEvent getRunningSound() {
      return null;
   }

   @Override
   public int getRunningSoundDuration() {
      return 100;
   }

   @Override
   public float getMaxDamage() {
      return 40.0F;
   }

   @Override
   public ChargerType getChargerType() {
      return ChargerType.EXOSKELETON;
   }

   protected InteractionResult mobInteract(Player player, InteractionHand hand) {
      if (this.getTarget() != player && !this.isLowBattery()) {
         boolean moved = AccessorySlots.getForEntity(player)
            .map(slots -> slots.moveToSlot((AccessorySlotType)ChangedAccessorySlots.FULL_BODY.get(), this.getDropItem()))
            .orElse(false);
         if (moved) {
            if (!this.level().isClientSide) {
               this.discard();
            }

            return InteractionResult.sidedSuccess(this.level().isClientSide);
         } else {
            return super.mobInteract(player, hand);
         }
      } else {
         return super.mobInteract(player, hand);
      }
   }

   @Override
   protected float getChargeDecay() {
      return super.getChargeDecay();
   }

   @Override
   public void tick() {
      super.tick();
      if (this.isCharging() && this.getSleepingPos().isPresent()) {
         BlockState panel = this.level().getBlockState((BlockPos)this.getSleepingPos().get());
         if (panel.getBlock() instanceof AbstractLargePanel) {
            NineSection section = (NineSection)panel.getValue(AbstractLargePanel.SECTION);
            Direction facing = (Direction)panel.getValue(AbstractLargePanel.FACING);
            BlockPos entityPos = section.getRelative((BlockPos)this.getSleepingPos().get(), facing, NineSection.BOTTOM_MIDDLE);
            this.setPos((double)entityPos.getX() + 0.5, (double)entityPos.getY(), (double)entityPos.getZ() + 0.5);
            this.setOldPosAndRot();
         } else {
            if (this.level().getGameRules().getBoolean(GameRules.RULE_DOENTITYDROPS)) {
               this.spawnAtLocation(this.getDropItem());
            }

            this.discard();
         }
      } else if (this.isCharging()) {
         if (this.level().getGameRules().getBoolean(GameRules.RULE_DOENTITYDROPS)) {
            this.spawnAtLocation(this.getDropItem());
         }

         this.discard();
      }
   }

   public void aiStep() {
      super.aiStep();
      if (this.hasActiveAttackTarget() && this.clientSideAttackTime < this.getAttackDuration()) {
         this.clientSideAttackTime++;
      }
   }

   public boolean isPushable() {
      return super.isPushable() && !this.isCharging();
   }

   public boolean isNoGravity() {
      return super.isNoGravity() || this.isCharging();
   }

   @Override
   public void setCharging(boolean value) {
      super.setCharging(value);
      this.setPose(value ? Pose.SLEEPING : Pose.STANDING);
      this.refreshDimensions();
   }

   public float getAttackAnimationScale(float partialTicks) {
      return ((float)this.clientSideAttackTime + partialTicks) / (float)this.getAttackDuration();
   }

   public void onSyncedDataUpdated(EntityDataAccessor<?> accessor) {
      super.onSyncedDataUpdated(accessor);
      if (DATA_ID_CHARGING.equals(accessor)) {
         this.refreshDimensions();
      }

      if (DATA_ID_ATTACK_TARGET.equals(accessor)) {
         this.clientSideAttackTime = 0;
         this.clientSideCachedAttackTarget = null;
      }
   }

   public static class ExoskeletonRestrainGoal extends MeleeAttackGoal {
      protected final Exoskeleton exoskeleton;

      public ExoskeletonRestrainGoal(Exoskeleton exoskeleton, double speedModifier, boolean visualPersistence) {
         super(exoskeleton, speedModifier, visualPersistence);
         this.exoskeleton = exoskeleton;
      }

      protected double getAttackReachSqr(LivingEntity target) {
         double base = this.mob.getBbWidth() * 2.0F * this.mob.getBbWidth() * 2.0F + target.getBbWidth();
         return this.exoskeleton.targetHasBenignPants(target) ? base * 1.5 : base * 0.75;
      }

      protected void checkAndPerformAttack(LivingEntity target, double distanceSquared) {
         if (this.exoskeleton.targetIsBenignLatex(target)) {
            if (ProcessTransfur.getPlayerTransfurVariantSafe(EntityUtil.playerOrNull(target)).map(TransfurVariantInstance::isTransfurring).orElse(false)) {
               return;
            }

            double reachSqr = this.getAttackReachSqr(target) * 0.9;
            if (distanceSquared <= reachSqr && this.getTicksUntilNextAttack() <= 0) {
               this.resetAttackCooldown();
               if (AccessorySlots.tryReplaceSlot(target, (AccessorySlotType)ChangedAccessorySlots.FULL_BODY.get(), this.exoskeleton.getDropItem())) {
                  this.exoskeleton.discard();
               } else {
                  this.exoskeleton.setTarget(null);
               }
            }
         } else {
            this.exoskeleton.setTarget(null);
         }
      }

      public void start() {
         this.exoskeleton.detachFromCharger();
         super.start();
         this.exoskeleton.playSound((SoundEvent)ChangedSounds.EXOSKELETON_CHIME.get(), 0.3F, 1.0F);
      }

      public void stop() {
         super.stop();
         this.exoskeleton.setActiveAttackTarget(0);
      }

      public boolean canUse() {
         LivingEntity target = this.exoskeleton.getTarget();
         return super.canUse()
            && (!this.exoskeleton.isCharging() || this.exoskeleton.isSufficientlyCharged())
            && !this.exoskeleton.isLowBattery()
            && target != null
            && this.exoskeleton.targetIsBenignLatex(target);
      }

      public boolean canContinueToUse() {
         LivingEntity target = this.exoskeleton.getTarget();
         return super.canContinueToUse()
            && !this.exoskeleton.isCharging()
            && !this.exoskeleton.isLowBattery()
            && target != null
            && this.exoskeleton.targetIsBenignLatex(target);
      }
   }

   public static class ExoskeletonTransfurGoal extends Goal {
      protected final Exoskeleton exoskeleton;
      protected final double speedModifier;
      protected final boolean requireVisualPersistence;
      private int attackTime;
      private int ticksUntilNextPathRecalculation;
      private Path path;
      private double pathedTargetX;
      private double pathedTargetY;
      private double pathedTargetZ;

      public ExoskeletonTransfurGoal(Exoskeleton exoskeleton, double speedModifier, boolean visualPersistence) {
         this.exoskeleton = exoskeleton;
         this.speedModifier = speedModifier;
         this.requireVisualPersistence = visualPersistence;
      }

      public boolean canUse() {
         LivingEntity livingentity = this.exoskeleton.getTarget();
         return livingentity != null
            && livingentity.isAlive()
            && this.exoskeleton.targetHasBenignPants(livingentity)
            && (!this.exoskeleton.isCharging() || this.exoskeleton.isSufficientlyCharged())
            && !this.exoskeleton.isLowBattery();
      }

      public boolean canContinueToUse() {
         return super.canContinueToUse()
            && this.exoskeleton.getTarget() != null
            && this.exoskeleton.targetHasBenignPants(this.exoskeleton.getTarget())
            && !this.exoskeleton.isCharging()
            && !this.exoskeleton.isLowBattery();
      }

      public void start() {
         this.attackTime = -10;
         this.ticksUntilNextPathRecalculation = 0;
         this.exoskeleton.getNavigation().stop();
         this.exoskeleton.hasImpulse = true;
      }

      public void stop() {
         this.exoskeleton.setActiveAttackTarget(0);
         this.exoskeleton.setTarget((LivingEntity)null);
         this.exoskeleton.getNavigation().stop();
      }

      public boolean requiresUpdateEveryTick() {
         return true;
      }

      public void tick() {
         LivingEntity target = this.exoskeleton.getTarget();
         if (target != null) {
            this.exoskeleton.getLookControl().setLookAt(target, 30.0F, 30.0F);
            double d0 = this.exoskeleton.distanceToSqr(target.getX(), target.getY(), target.getZ());
            this.ticksUntilNextPathRecalculation = Math.max(this.ticksUntilNextPathRecalculation - 1, 0);
            if ((this.requireVisualPersistence || this.exoskeleton.getSensing().hasLineOfSight(target))
               && this.ticksUntilNextPathRecalculation <= 0
               && (
                  this.pathedTargetX == 0.0 && this.pathedTargetY == 0.0 && this.pathedTargetZ == 0.0
                     || target.distanceToSqr(this.pathedTargetX, this.pathedTargetY, this.pathedTargetZ) >= 1.0
                     || this.exoskeleton.getRandom().nextFloat() < 0.05F
               )) {
               this.pathedTargetX = target.getX();
               this.pathedTargetY = target.getY();
               this.pathedTargetZ = target.getZ();
               this.ticksUntilNextPathRecalculation = 4 + this.exoskeleton.getRandom().nextInt(7);
               if (d0 > 1024.0) {
                  this.ticksUntilNextPathRecalculation += 10;
               } else if (d0 > 256.0) {
                  this.ticksUntilNextPathRecalculation += 5;
               }

               if (!this.exoskeleton.getNavigation().moveTo(target, this.speedModifier * (this.attackTime > 0 ? 0.8 : 1.0))) {
                  this.ticksUntilNextPathRecalculation += 15;
               }

               this.ticksUntilNextPathRecalculation = this.adjustedTickDelay(this.ticksUntilNextPathRecalculation);
            }

            if (this.exoskeleton.getSensing().hasLineOfSight(target) && this.exoskeleton.distanceToSqr(target) < 25.0) {
               if (this.exoskeleton.distanceToSqr(target) < 4.0) {
                  this.exoskeleton.getNavigation().stop();
                  this.ticksUntilNextPathRecalculation = 2;
               }

               this.attackTime++;
               if (this.attackTime == 0) {
                  this.exoskeleton.setActiveAttackTarget(target.getId());
                  if (!this.exoskeleton.isSilent()) {
                     ChangedSounds.broadcastSound(this.exoskeleton, ChangedSounds.LASER_FIRE, 1.0F, 1.0F);
                  }
               } else if (this.attackTime >= this.exoskeleton.getAttackDuration()) {
                  float amount = ProcessTransfur.difficultyAdjustTransfurAmount(this.exoskeleton.level().getDifficulty(), 11.0F);
                  AtomicBoolean playedSound = new AtomicBoolean(false);
                  ItemUtil.getWearingItems(target, (Predicate<ItemStack>)(itemStack -> itemStack.getItem() instanceof LaserReactiveItem))
                     .forEach(
                        slottedItem -> {
                           if (!((LaserReactiveItem)slottedItem.itemStack().getItem()).tickLaserExposure(target, slottedItem.itemStack(), amount)
                              && !playedSound.getAndSet(true)) {
                              ChangedSounds.broadcastSound(target, ChangedSounds.TRANSFUR_HURT, 1.0F, 1.0F);
                           }
                        }
                     );
                  this.exoskeleton.setTarget(null);
               }
            } else {
               this.attackTime = -10;
               this.exoskeleton.setActiveAttackTarget(0);
            }
         }
      }
   }

   public static class ExoskeletonWanderGoal extends RandomStrollGoal {
      protected final Exoskeleton exoskeleton;

      public ExoskeletonWanderGoal(Exoskeleton exoskeleton, double speedModifier, int interval, boolean checkNoAction) {
         super(exoskeleton, speedModifier, interval, checkNoAction);
         this.exoskeleton = exoskeleton;
      }

      public boolean canUse() {
         return super.canUse() && !this.exoskeleton.isCharging() && !this.exoskeleton.isLowBattery();
      }

      public boolean canContinueToUse() {
         return super.canContinueToUse() && !this.exoskeleton.isCharging() && !this.exoskeleton.isLowBattery();
      }
   }
}

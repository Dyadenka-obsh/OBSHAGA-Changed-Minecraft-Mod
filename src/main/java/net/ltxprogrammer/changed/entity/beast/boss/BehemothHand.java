package net.ltxprogrammer.changed.entity.beast.boss;

import java.util.UUID;
import net.ltxprogrammer.changed.init.ChangedSounds;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Entity.RemovalReason;
import net.minecraft.world.entity.ai.attributes.AttributeMap;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.common.NeoForgeMod;

public abstract class BehemothHand extends Behemoth {
   public UUID handUUID = UUID.randomUUID();
   public BehemothHead head;

   public BehemothHand(EntityType<? extends BehemothHand> p_19870_, Level p_19871_) {
      super(p_19870_, p_19871_);
   }

   public BehemothHand setHead(BehemothHead head) {
      this.head = head;
      return this;
   }

   public void remove(RemovalReason reason) {
      super.remove(reason);
      this.head = null;
   }

   @Override
   public void tick() {
      super.tick();
      if (this.tickCount > 10 && (this.head == null || this.head.isDeadOrDying())) {
         if (this.head != null) {
            this.discard();
            return;
         }

         this.level().getEntitiesOfClass(BehemothHead.class, new AABB(this.blockPosition()).inflate(2.0)).forEach(foundHead -> {
            if (this.head == null) {
               this.head = foundHead;
            }
         });
         if (this.head == null) {
            this.discard();
            return;
         }
      }
   }

   @Override
   protected void setAttributes(AttributeMap attributes) {
      attributes.getInstance(Attributes.MAX_HEALTH).setBaseValue(100.0);
      attributes.getInstance(Attributes.FOLLOW_RANGE).setBaseValue(24.0);
      attributes.getInstance(Attributes.MOVEMENT_SPEED).setBaseValue(1.0);
      attributes.getInstance(NeoForgeMod.SWIM_SPEED).setBaseValue(1.0);
      attributes.getInstance(Attributes.ATTACK_DAMAGE).setBaseValue(3.0);
      attributes.getInstance(Attributes.ARMOR).setBaseValue(2.0);
   }

   @Override
   protected void registerGoals() {
      super.registerGoals();
      this.goalSelector.addGoal(0, new BehemothHand.StayByHeadGoal(this));
   }

   @Override
   public void addAdditionalSaveData(CompoundTag tag) {
      super.addAdditionalSaveData(tag);
      tag.putUUID("handUUID", this.handUUID);
   }

   @Override
   public void readAdditionalSaveData(CompoundTag tag) {
      super.readAdditionalSaveData(tag);
      if (tag.contains("handUUID")) {
         this.handUUID = tag.getUUID("handUUID");
      }
   }

   public static class StayByHeadGoal extends Goal {
      final BehemothHand hand;
      static final float MAX_DISTANCE_ALLOWED_SQR = 144.0F;
      static final int RETURN_LENGTH = 100;
      int ticksLeft = 0;

      public StayByHeadGoal(BehemothHand hand) {
         this.hand = hand;
      }

      public boolean canUse() {
         return this.hand.head == null ? false : this.hand.distanceToSqr(this.hand.head) > 144.0;
      }

      public boolean canContinueToUse() {
         return this.ticksLeft > 0;
      }

      public void start() {
         ChangedSounds.broadcastSound(this.hand, ChangedSounds.BEHEMOTH_HAND_ENTER_LATEX, 1.0F, 1.0F);
         this.hand.setInvisible(true);
         this.hand.setInvulnerable(true);
         this.hand.noPhysics = true;
         this.ticksLeft = 100;
         if (this.hand.head != null) {
            this.hand.moveTo(this.hand.head.position());
         }
      }

      public void tick() {
         this.ticksLeft--;
         this.hand.setDeltaMovement(0.0, 0.0, 0.0);
         if (this.hand.head != null) {
            this.hand.moveTo(this.hand.head.position());
         }
      }

      public void stop() {
         ChangedSounds.broadcastSound(this.hand, ChangedSounds.BEHEMOTH_HAND_EXIT_LATEX, 1.0F, 1.0F);
         this.hand.setInvisible(false);
         this.hand.setInvulnerable(false);
         this.hand.noPhysics = false;
         this.hand.fallDistance = 0.0F;
         if (this.hand.head != null) {
            this.hand.moveTo(this.hand.head.position().add(0.0, 1.2, 0.0));
         }
      }
   }
}

package net.ltxprogrammer.changed.entity.beast.boss;

import java.util.List;
import java.util.UUID;
import net.ltxprogrammer.changed.Changed;
import net.ltxprogrammer.changed.init.ChangedEntities;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.BossEvent.BossBarColor;
import net.minecraft.world.BossEvent.BossBarOverlay;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Entity.RemovalReason;
import net.minecraft.world.entity.ai.attributes.AttributeMap;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.common.NeoForgeMod;

public class BehemothHead extends Behemoth {
   private final ServerBossEvent bossEvent = new ServerBossEvent(this.getDisplayName(), BossBarColor.WHITE, BossBarOverlay.PROGRESS);
   public BehemothHandLeft leftHand;
   public BehemothHandRight rightHand;
   private UUID loadedLeftHand = null;
   private UUID loadedRightHand = null;
   private static final String LEFT_HAND_ID = Changed.modResourceStr("leftHandUUID");
   private static final String RIGHT_HAND_ID = Changed.modResourceStr("rightHandUUID");

   public BehemothHead(EntityType<? extends BehemothHead> p_19870_, Level p_19871_) {
      super(p_19870_, p_19871_);
      this.xpReward = 50;
   }

   @Override
   protected void setAttributes(AttributeMap attributes) {
      attributes.getInstance(Attributes.MAX_HEALTH).setBaseValue(200.0);
      attributes.getInstance(Attributes.FOLLOW_RANGE).setBaseValue(24.0);
      attributes.getInstance(Attributes.MOVEMENT_SPEED).setBaseValue(0.0);
      attributes.getInstance(NeoForgeMod.SWIM_SPEED).setBaseValue(0.0);
      attributes.getInstance(Attributes.ATTACK_DAMAGE).setBaseValue(3.0);
      attributes.getInstance(Attributes.ARMOR).setBaseValue(2.0);
   }

   public void knockback(double p_147241_, double p_147242_, double p_147243_) {
   }

   public boolean isPushable() {
      return false;
   }

   @Override
   public void tick() {
      super.tick();
      this.setDeltaMovement(this.getDeltaMovement().multiply(0.0, 1.0, 0.0));
      if (this.tickCount <= 8) {
         AABB checkBB = new AABB(this.blockPosition()).inflate(16.0);
         if (this.leftHand == null) {
            if (this.loadedLeftHand == null) {
               this.leftHand = (BehemothHandLeft)((EntityType)ChangedEntities.BEHEMOTH_HAND_LEFT.get()).create(this.level());
               this.leftHand.moveTo(this.position());
               this.leftHand.setHead(this);
               this.level().addFreshEntity(this.leftHand);
               this.loadedLeftHand = this.getUUID();
            } else if (!this.loadedLeftHand.equals(this.getUUID())) {
               List<BehemothHandLeft> list = this.level()
                  .getEntitiesOfClass(BehemothHandLeft.class, checkBB, foundEntity -> foundEntity.handUUID.equals(this.loadedLeftHand));
               if (!list.isEmpty()) {
                  this.leftHand = list.get(0);
                  this.leftHand.setHead(this);
               }
            }
         }

         if (this.rightHand == null) {
            if (this.loadedRightHand == null) {
               this.rightHand = (BehemothHandRight)((EntityType)ChangedEntities.BEHEMOTH_HAND_RIGHT.get()).create(this.level());
               this.rightHand.moveTo(this.position());
               this.rightHand.setHead(this);
               this.level().addFreshEntity(this.rightHand);
               this.loadedRightHand = this.getUUID();
            } else if (!this.loadedRightHand.equals(this.getUUID())) {
               List<BehemothHandRight> list = this.level()
                  .getEntitiesOfClass(BehemothHandRight.class, checkBB, foundEntity -> foundEntity.handUUID.equals(this.loadedRightHand));
               if (!list.isEmpty()) {
                  this.rightHand = list.get(0);
                  this.rightHand.setHead(this);
               }
            }
         }
      }
   }

   public void remove(RemovalReason reason) {
      super.remove(reason);
      this.bossEvent.removeAllPlayers();
      if (this.leftHand != null) {
         this.leftHand.remove(reason);
      }

      this.leftHand = null;
      if (this.rightHand != null) {
         this.rightHand.remove(reason);
      }

      this.rightHand = null;
   }

   @Override
   public void addAdditionalSaveData(CompoundTag tag) {
      super.addAdditionalSaveData(tag);
      if (this.leftHand != null) {
         tag.putUUID(LEFT_HAND_ID, this.leftHand.handUUID);
      } else {
         tag.putUUID(LEFT_HAND_ID, this.getUUID());
      }

      if (this.rightHand != null) {
         tag.putUUID(RIGHT_HAND_ID, this.rightHand.handUUID);
      } else {
         tag.putUUID(RIGHT_HAND_ID, this.getUUID());
      }
   }

   @Override
   public void readAdditionalSaveData(CompoundTag tag) {
      super.readAdditionalSaveData(tag);
      if (tag.contains(LEFT_HAND_ID)) {
         this.loadedLeftHand = tag.getUUID(LEFT_HAND_ID);
      }

      if (tag.contains(RIGHT_HAND_ID)) {
         this.loadedRightHand = tag.getUUID(RIGHT_HAND_ID);
      }

      if (this.hasCustomName()) {
         this.bossEvent.setName(this.getDisplayName());
      }
   }

   protected void customServerAiStep() {
      this.bossEvent.setProgress(this.getHealth() / this.getMaxHealth());
   }

   public void startSeenByPlayer(ServerPlayer player) {
      super.startSeenByPlayer(player);
      this.bossEvent.addPlayer(player);
   }

   public void stopSeenByPlayer(ServerPlayer player) {
      super.stopSeenByPlayer(player);
      this.bossEvent.removePlayer(player);
   }
}

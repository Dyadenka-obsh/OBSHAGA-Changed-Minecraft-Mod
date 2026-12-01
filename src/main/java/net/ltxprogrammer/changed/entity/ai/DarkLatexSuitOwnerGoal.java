package net.ltxprogrammer.changed.entity.ai;

import net.ltxprogrammer.changed.ability.GrabEntityAbilityInstance;
import net.ltxprogrammer.changed.entity.beast.AbstractDarkLatexEntity;
import net.ltxprogrammer.changed.init.ChangedSounds;
import net.ltxprogrammer.changed.network.ChangedPackets;
import net.ltxprogrammer.changed.network.packet.GrabEntityPacket;
import net.ltxprogrammer.changed.process.ProcessTransfur;
import net.ltxprogrammer.changed.util.EntityUtil;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;

public class DarkLatexSuitOwnerGoal extends MeleeAttackGoal {
   protected final AbstractDarkLatexEntity entity;

   public DarkLatexSuitOwnerGoal(AbstractDarkLatexEntity entity, double speedModifier, boolean visualPersistence) {
      super(entity, speedModifier, visualPersistence);
      this.entity = entity;
   }

   protected void checkAndPerformAttack(LivingEntity target, double distanceSquared) {
      GrabEntityAbilityInstance ability = this.entity.getGrabAbility();
      if (ability == null) {
         this.entity.setTarget(null);
         this.entity.setFavor(DarkLatexFavor.NONE);
      } else if (target == this.entity.getOwner()) {
         double attackReach = (double)(this.mob.getBbWidth() * 2.0F * this.mob.getBbWidth() * 2.0F + target.getBbWidth()) * 0.9;
         if (distanceSquared <= attackReach && this.getTicksUntilNextAttack() <= 0) {
            this.resetAttackCooldown();
            if (ability.suitEntity(target)) {
               ability.grabbedHasControl = true;
               ChangedPackets.sendToPlayersTrackingEntity(this.entity, new GrabEntityPacket(this.entity, target, GrabEntityPacket.GrabType.SUIT));
               ChangedSounds.broadcastSound(this.entity, ChangedSounds.LATEX_SUIT_ENTITY, 1.0F, 1.0F);
            }
         }
      } else {
         this.entity.setTarget(null);
      }
   }

   public boolean canUse() {
      if (this.entity.getCurrentFavor() != DarkLatexFavor.SUIT_OWNER) {
         return false;
      } else {
         LivingEntity owner = this.entity.getOwner();
         if (owner == null) {
            return false;
         } else {
            GrabEntityAbilityInstance ability = this.entity.getGrabAbility();
            if (ability == null || ability.grabbedEntity == owner) {
               return false;
            } else if (ProcessTransfur.isPlayerTransfurred(EntityUtil.playerOrNull(owner))) {
               return false;
            } else {
               this.entity.setTarget(owner);
               return super.canUse();
            }
         }
      }
   }

   public boolean canContinueToUse() {
      if (this.entity.getCurrentFavor() != DarkLatexFavor.SUIT_OWNER) {
         return false;
      } else {
         LivingEntity owner = this.entity.getOwner();
         if (owner == null) {
            return false;
         } else {
            GrabEntityAbilityInstance ability = this.entity.getGrabAbility();
            if (ability == null || ability.grabbedEntity == owner) {
               return false;
            } else if (ProcessTransfur.isPlayerTransfurred(EntityUtil.playerOrNull(owner))) {
               return false;
            } else {
               this.entity.setTarget(owner);
               return super.canContinueToUse();
            }
         }
      }
   }
}

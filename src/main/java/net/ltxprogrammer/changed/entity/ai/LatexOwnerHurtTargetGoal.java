package net.ltxprogrammer.changed.entity.ai;

import java.util.EnumSet;
import net.ltxprogrammer.changed.entity.ChangedEntity;
import net.ltxprogrammer.changed.entity.TamableLatexEntity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal.Flag;
import net.minecraft.world.entity.ai.goal.target.TargetGoal;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;

public class LatexOwnerHurtTargetGoal<T extends ChangedEntity & TamableLatexEntity> extends TargetGoal {
   private final T tameAnimal;
   private LivingEntity ownerLastHurt;
   private int timestamp;

   public LatexOwnerHurtTargetGoal(T p_26114_) {
      super(p_26114_, false);
      this.tameAnimal = p_26114_;
      this.setFlags(EnumSet.of(Flag.TARGET));
   }

   public boolean canUse() {
      if (this.tameAnimal.isTame()) {
         LivingEntity owner = this.tameAnimal.getOwner();
         if (owner != null) {
            this.ownerLastHurt = owner.getLastHurtMob();
            int i = owner.getLastHurtMobTimestamp();
            return i != this.timestamp
               && this.canAttack(this.ownerLastHurt, TargetingConditions.DEFAULT)
               && this.tameAnimal.wantsToAttack(this.ownerLastHurt, owner);
         }
      }

      return false;
   }

   public void start() {
      this.mob.setTarget(this.ownerLastHurt);
      LivingEntity owner = this.tameAnimal.getOwner();
      if (owner != null) {
         this.timestamp = owner.getLastHurtMobTimestamp();
      }

      super.start();
   }
}

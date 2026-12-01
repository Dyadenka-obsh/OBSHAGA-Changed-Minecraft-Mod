package net.ltxprogrammer.changed.mixin.entity;

import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.ltxprogrammer.changed.ability.IAbstractChangedEntity;
import net.ltxprogrammer.changed.entity.ChangedEntity;
import net.ltxprogrammer.changed.entity.variant.TransfurVariant;
import net.ltxprogrammer.changed.init.ChangedTags;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({NearestAttackableTargetGoal.class})
public abstract class NearestAttackableTargetGoalMixin<T extends LivingEntity> {
   @Shadow
   protected TargetingConditions targetConditions;

   @Inject(
      method = {"<init>(Lnet/minecraft/world/entity/Mob;Ljava/lang/Class;IZZLjava/util/function/Predicate;)V"},
      at = {@At("RETURN")}
   )
   public void noTargetScary(
      Mob self, Class<T> target, int interval, boolean mustSee, boolean mustReach, @Nullable Predicate<LivingEntity> predicate, CallbackInfo ci
   ) {
      if (self instanceof PathfinderMob pathfinderMob) {
         Predicate<LivingEntity> scaryPredicate = livingEntity -> IAbstractChangedEntity.forEitherSafe(livingEntity).map(changedEntity -> {
               TransfurVariant variant = changedEntity.getSelfVariant();
               return variant != null && variant.scares != null ? !variant.scares.test((T)changedEntity.getChangedEntity(), pathfinderMob) : true;
            }).orElse(true);
         Predicate<LivingEntity> neutralPredicate = livingEntity -> livingEntity instanceof ChangedEntity
               ? livingEntity.getType().is(ChangedTags.EntityTypes.LATEX)
               : true;
         Predicate<LivingEntity> custom = scaryPredicate.and(neutralPredicate);
         this.targetConditions = this.targetConditions.selector(predicate != null ? predicate.and(custom) : custom);
      }
   }
}

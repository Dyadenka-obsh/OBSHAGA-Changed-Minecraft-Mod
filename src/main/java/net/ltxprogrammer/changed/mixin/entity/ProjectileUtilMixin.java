package net.ltxprogrammer.changed.mixin.entity;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import java.util.function.Predicate;
import net.ltxprogrammer.changed.ability.AbstractAbility;
import net.ltxprogrammer.changed.ability.GrabEntityAbilityInstance;
import net.ltxprogrammer.changed.entity.LivingEntityDataExtension;
import net.ltxprogrammer.changed.init.ChangedAbilities;
import net.ltxprogrammer.changed.util.StackUtil;
import net.ltxprogrammer.changed.world.LatexCoverGetter;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({ProjectileUtil.class})
public abstract class ProjectileUtilMixin {
   @Unique
   private static Predicate<Entity> targetIsNotVehicleOf(Entity source) {
      return target -> target.getRootVehicle() != source.getRootVehicle() || target.canRiderInteract();
   }

   @Unique
   private static Predicate<Entity> targetIsNotGrabbedBy(Entity source) {
      return target -> {
         if (target instanceof LivingEntityDataExtension ext && ext.getGrabbedBy() == source) {
            return false;
         }

         return true;
      };
   }

   @Unique
   private static boolean targetIsNotInSuit(Entity target) {
      if (target instanceof LivingEntityDataExtension ext) {
         if (ext.getGrabbedBy() == null) {
            return true;
         } else {
            GrabEntityAbilityInstance ability = AbstractAbility.getAbilityInstance(
               ext.getGrabbedBy(), (AbstractAbility<GrabEntityAbilityInstance>)ChangedAbilities.GRAB_ENTITY_ABILITY.get()
            );
            if (ability == null) {
               return true;
            } else {
               return !ability.suited ? true : ability.grabbedHasControl;
            }
         }
      } else {
         return true;
      }
   }

   @Unique
   private static boolean targetIsNotSuit(Entity target) {
      if (target instanceof LivingEntity livingEntity) {
         GrabEntityAbilityInstance ability = AbstractAbility.getAbilityInstance(
            livingEntity, (AbstractAbility<GrabEntityAbilityInstance>)ChangedAbilities.GRAB_ENTITY_ABILITY.get()
         );
         if (ability == null) {
            return true;
         } else {
            return !ability.suited ? true : !ability.grabbedHasControl;
         }
      } else {
         return true;
      }
   }

   @Inject(
      method = {"getEntityHitResult(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/phys/Vec3;Lnet/minecraft/world/phys/Vec3;Lnet/minecraft/world/phys/AABB;Ljava/util/function/Predicate;D)Lnet/minecraft/world/phys/EntityHitResult;"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void getEntityHitResultNotRidingOrGrabbed(
      Entity source, Vec3 p_37289_, Vec3 p_37290_, AABB aabb, Predicate<Entity> pred, double p_37293_, CallbackInfoReturnable<EntityHitResult> cir
   ) {
      if (!StackUtil.isRecursive()) {
         EntityHitResult result = ProjectileUtil.getEntityHitResult(
            source,
            p_37289_,
            p_37290_,
            aabb,
            pred.and(targetIsNotVehicleOf(source))
               .and(targetIsNotGrabbedBy(source))
               .and(ProjectileUtilMixin::targetIsNotSuit)
               .and(ProjectileUtilMixin::targetIsNotInSuit),
            p_37293_
         );
         cir.setReturnValue(result);
      }
   }

   @WrapOperation(
      method = {"getHitResult"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/world/level/Level;clip(Lnet/minecraft/world/level/ClipContext;)Lnet/minecraft/world/phys/BlockHitResult;"
      )}
   )
   private static BlockHitResult extendedPOVHitResult(Level instance, ClipContext clipContext, Operation<BlockHitResult> original) {
      return LatexCoverGetter.wrap(instance).clip(clipContext, (BlockHitResult)original.call(new Object[]{instance, clipContext}));
   }
}

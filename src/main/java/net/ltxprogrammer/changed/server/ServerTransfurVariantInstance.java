package net.ltxprogrammer.changed.server;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.ltxprogrammer.changed.Changed;
import net.ltxprogrammer.changed.ability.AbstractAbility;
import net.ltxprogrammer.changed.ability.GrabEntityAbility;
import net.ltxprogrammer.changed.ability.GrabEntityAbilityInstance;
import net.ltxprogrammer.changed.ability.IAbstractChangedEntity;
import net.ltxprogrammer.changed.ability.tree.AbilityCounter;
import net.ltxprogrammer.changed.ability.tree.AbilityTreeInstance;
import net.ltxprogrammer.changed.advancements.critereon.AquaticBreatheTrigger;
import net.ltxprogrammer.changed.advancements.critereon.FlyingTrigger;
import net.ltxprogrammer.changed.advancements.critereon.TransfurTrigger;
import net.ltxprogrammer.changed.entity.ChangedEntity;
import net.ltxprogrammer.changed.entity.PlayerDataExtension;
import net.ltxprogrammer.changed.entity.variant.TransfurVariant;
import net.ltxprogrammer.changed.entity.variant.TransfurVariantInstance;
import net.ltxprogrammer.changed.init.ChangedAbilities;
import net.ltxprogrammer.changed.init.ChangedCriteriaTriggers;
import net.ltxprogrammer.changed.init.ChangedEffects;
import net.ltxprogrammer.changed.init.ChangedTags;
import net.ltxprogrammer.changed.process.ProcessTransfur;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeMap;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForgeMod;
import net.neoforged.neoforge.event.entity.living.LivingBreatheEvent;
import net.neoforged.neoforge.fluids.FluidType;

public class ServerTransfurVariantInstance<T extends ChangedEntity> extends TransfurVariantInstance<T> {
   private final ServerPlayer host;
   public final Map<Holder<Attribute>, ResourceLocation> attributesById = new HashMap<>();

   public ServerTransfurVariantInstance(TransfurVariant<T> parent, ServerPlayer host) {
      super(parent, host);
      this.host = host;
   }

   @Override
   public boolean checkForTemporary() {
      IAbstractChangedEntity grabber = GrabEntityAbility.getGrabber(this.host);
      if (super.checkForTemporary()) {
         return true;
      } else {
         if (this.isTemporaryFromSuit) {
            if (grabber == null || grabber.getEntity().isDeadOrDying() || grabber.getEntity().isRemoved()) {
               ProcessTransfur.removePlayerTransfurVariant(this.host);
               return true;
            }

            GrabEntityAbilityInstance ability = grabber.getAbilityInstance(
               (AbstractAbility<GrabEntityAbilityInstance>)ChangedAbilities.GRAB_ENTITY_ABILITY.get()
            );
            if (ability == null || ability.grabbedEntity != this.host) {
               ProcessTransfur.removePlayerTransfurVariant(this.host);
               return true;
            }
         }

         return false;
      }
   }

   @Override
   protected void tickTransfurProgress() {
      super.tickTransfurProgress();
      if (this.transfurProgressionO < 1.0F && this.transfurProgression >= 1.0F && !this.willSurviveTransfur) {
         this.getParent().replaceEntity(this.host, this.transfurContext.source());
      }

      if (this.transfurProgression >= 1.0F && !this.isTemporaryFromSuit()) {
         this.transfurContext = this.transfurContext.withoutSource();
         if (this.willSurviveTransfur) {
            ((TransfurTrigger)ChangedCriteriaTriggers.TRANSFUR.get()).trigger(this.host, this);
         }
      }
   }

   @Override
   protected void tickFlying() {
      super.tickFlying();
      if (this.canCreativeFly() && this.shouldApplyAbilities() && !this.host.isSpectator() && this.host.getAbilities().flying) {
         ((FlyingTrigger)ChangedCriteriaTriggers.FLYING.get()).trigger(this.host, this.ticksFlying);
      }

      this.entity.setChangedEntityFlag(0, this.host.getAbilities().flying && this.host.getVehicle() == null);
   }

   @Override
   protected void tickBreathing(LivingBreatheEvent event) {
      super.tickBreathing(event);
      if (this.host.isAlive()
         && this.breatheMode.canBreatheWater()
         && this.shouldApplyAbilities()
         && this.host.isEyeInFluidType((FluidType)NeoForgeMod.WATER_TYPE.value())) {
         ((AquaticBreatheTrigger)ChangedCriteriaTriggers.AQUATIC_BREATHE.get()).trigger(this.host, this.ticksBreathingUnderwater);
      }
   }

   @Override
   public void tick() {
      AbilityCounter counter = new AbilityCounter(this);
      AbilityTreeInstance abilityTree = ((PlayerDataExtension)this.host).getAbilityTree();
      abilityTree.updateTrees();
      abilityTree.applyEffects(counter);
      AttributeMap attributes = this.host.getAttributes();
      counter.getAttributeAdders()
         .forEach(
            (attribute, value) -> {
               ResourceLocation modifierId = this.attributesById
                  .computeIfAbsent((Holder<Attribute>)attribute, ignored -> Changed.modResource("ability_tree_modifier_" + UUID.randomUUID()));
               AttributeInstance instance = attributes.getInstance(attribute);
               if (instance != null) {
                  AttributeModifier existing = instance.getModifier(modifierId);
                  if ((existing == null || existing.amount() != value) && (existing != null || value != 0.0)) {
                     instance.removeModifier(modifierId);
                     if (value != 0.0) {
                        instance.addTransientModifier(new AttributeModifier(modifierId, value, Operation.ADD_VALUE));
                     }
                  }
               }
            }
         );
      super.tick();
      if (this.parent.getEntityType().is(ChangedTags.EntityTypes.LATEX)) {
         this.host.removeEffect(ChangedEffects.HYPERCOAGULATION);
      }

      this.tickScare();
   }

   public void tickScare() {
      if (this.parent.scares != null && !this.host.isCreative() && !this.host.isSpectator()) {
         for (PathfinderMob v : this.host
            .level()
            .getEntitiesOfClass(
               PathfinderMob.class,
               this.host.getBoundingBox().inflate(8.0, 6.0, 8.0),
               target -> this.parent.scares.test(this.entity, target) && target.hasLineOfSight(this.host)
            )) {
            double speedScale = v instanceof AbstractVillager ? 0.5 : 1.0;
            if (v.getNavigation().getPath() != null
               && !(
                  this.host
                        .distanceToSqr(
                           (double)v.getNavigation().getTargetPos().getX(),
                           (double)v.getNavigation().getTargetPos().getY(),
                           (double)v.getNavigation().getTargetPos().getZ()
                        )
                     < 64.0
               )) {
               double speed = v.distanceToSqr(this.host) < 49.0 ? 1.2 : 1.0;
               v.getNavigation().setSpeedModifier(speed * speedScale);
            } else {
               Vec3 vector3d = DefaultRandomPos.getPosAway(v, 16, 7, new Vec3(this.host.getX(), this.host.getY(), this.host.getZ()));
               if (vector3d != null && this.host.distanceToSqr(vector3d) > this.host.distanceToSqr(v)) {
                  Path path = v.getNavigation().createPath(vector3d.x, vector3d.y, vector3d.z, 0);
                  if (path != null) {
                     double speed = v.distanceToSqr(this.host) < 49.0 ? 1.2 : 1.0;
                     v.getNavigation().moveTo(path, speed * speedScale);
                  }
               }
            }

            if (v.getTarget() == this.host) {
               v.setTarget(null);
            }
         }
      }
   }

   @Override
   public void unhookAll(Player player) {
      super.unhookAll(player);
      this.attributesById.forEach((attribute, modifierId) -> {
         AttributeInstance instance = player.getAttributes().getInstance(attribute);
         if (instance != null) {
            instance.removeModifier(modifierId);
         }
      });
   }
}

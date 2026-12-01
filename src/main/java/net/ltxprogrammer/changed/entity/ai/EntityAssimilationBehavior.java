package net.ltxprogrammer.changed.entity.ai;

import java.util.Objects;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;
import net.ltxprogrammer.changed.Changed;
import net.ltxprogrammer.changed.ability.IAbstractChangedEntity;
import net.ltxprogrammer.changed.ability.ILatexAssimilatedEntity;
import net.ltxprogrammer.changed.entity.ChangedEntity;
import net.ltxprogrammer.changed.entity.PathFinderMobDataExtension;
import net.ltxprogrammer.changed.entity.TransfurContext;
import net.ltxprogrammer.changed.entity.variant.TransfurVariant;
import net.ltxprogrammer.changed.entity.variant.TransfurVariantInstance;
import net.ltxprogrammer.changed.init.ChangedAnimationEvents;
import net.ltxprogrammer.changed.init.ChangedGameRules;
import net.ltxprogrammer.changed.init.ChangedSounds;
import net.ltxprogrammer.changed.init.ChangedTags;
import net.ltxprogrammer.changed.network.ChangedPackets;
import net.ltxprogrammer.changed.network.packet.AssimilatedEntitySyncPacket;
import net.ltxprogrammer.changed.process.ProcessTransfur;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.registries.DeferredHolder;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.ApiStatus.Internal;

public interface EntityAssimilationBehavior<T extends LivingEntity> {
   @Internal
   @Nullable
   AssimilationBehavior latexAssimilateVictimBehavior(T var1, @NotNull LatexAssimilationDecision<?> var2);

   @Internal
   @Nullable
   AssimilationBehavior nonLatexAssimilateVictimBehavior(T var1, @NotNull NonLatexAssimilationDecision<?> var2);

   @Internal
   @Nullable
   AssimilationBehavior immediateTransfurTargetBehavior(T var1, @NotNull ImmediateTransfurDecision<?> var2);

   static <T extends PathfinderMob> EntityAssimilationBehavior<T> latexAssimilation(
      double speedModifier, boolean followingTargetEvenIfNotSeen, TransfurDecider<T> decider
   ) {
      return latexAssimilation(true, false, speedModifier, followingTargetEvenIfNotSeen, decider);
   }

   static <T extends PathfinderMob> EntityAssimilationBehavior<T> latexAssimilation(
      boolean mustSeeTarget, boolean mustReachTarget, double speedModifier, boolean followingTargetEvenIfNotSeen, TransfurDecider<T> decider
   ) {
      Objects.requireNonNull(decider);
      return new EntityAssimilationBehavior.InjectEntityWithTransfurGoals<>(
         mustSeeTarget, mustReachTarget, speedModifier, followingTargetEvenIfNotSeen, decider
      );
   }

   static <T extends LivingEntity, V extends ChangedEntity> EntityAssimilationBehavior<T> uniqueVariant(TransfurVariant<V> variant) {
      return uniqueVariant(variant, (oldEntity, newEntity) -> {
      });
   }

   static <T extends LivingEntity, V extends ChangedEntity> EntityAssimilationBehavior<T> uniqueVariant(
      TransfurVariant<V> variant, BiConsumer<T, IAbstractChangedEntity> traitMapper
   ) {
      return new EntityAssimilationBehavior.ReplaceSelfWithVariant<>(() -> variant, traitMapper);
   }

   static <T extends LivingEntity, V extends ChangedEntity> EntityAssimilationBehavior<T> uniqueVariant(
      DeferredHolder<TransfurVariant<?>, TransfurVariant<V>> variant
   ) {
      return uniqueVariant(variant, (oldEntity, newEntity) -> {
      });
   }

   static <T extends LivingEntity, V extends ChangedEntity> EntityAssimilationBehavior<T> uniqueVariant(
      DeferredHolder<TransfurVariant<?>, TransfurVariant<V>> variant, BiConsumer<T, IAbstractChangedEntity> traitMapper
   ) {
      return new EntityAssimilationBehavior.ReplaceSelfWithVariant<>(variant, traitMapper);
   }

   static <T extends LivingEntity> EntityAssimilationBehavior<T> conditionalAssimilation(final Predicate<T> predicate) {
      return new EntityAssimilationBehavior<T>() {
         @Nullable
         @Override
         public AssimilationBehavior latexAssimilateVictimBehavior(T assimilationVictim, @NotNull LatexAssimilationDecision<?> decision) {
            EntityAssimilationBehavior<T> behavior = ProcessTransfur.getDefaultEntityAssimilationBehavior(assimilationVictim);
            return behavior != null && predicate.test(assimilationVictim) ? behavior.latexAssimilateVictimBehavior(assimilationVictim, decision) : null;
         }

         @Nullable
         @Override
         public AssimilationBehavior nonLatexAssimilateVictimBehavior(T assimilationVictim, @NotNull NonLatexAssimilationDecision<?> decision) {
            EntityAssimilationBehavior<T> behavior = ProcessTransfur.getDefaultEntityAssimilationBehavior(assimilationVictim);
            return behavior != null && predicate.test(assimilationVictim) ? behavior.nonLatexAssimilateVictimBehavior(assimilationVictim, decision) : null;
         }

         @Nullable
         @Override
         public AssimilationBehavior immediateTransfurTargetBehavior(T assimilateTarget, @NotNull ImmediateTransfurDecision<?> decision) {
            EntityAssimilationBehavior<T> behavior = ProcessTransfur.getDefaultEntityAssimilationBehavior(assimilateTarget);
            return behavior != null && predicate.test(assimilateTarget) ? behavior.immediateTransfurTargetBehavior(assimilateTarget, decision) : null;
         }
      };
   }

   static EntityAssimilationBehavior<LivingEntity> defaultHumanoid() {
      return EntityAssimilationBehavior.HumanoidAssimilationBehavior.INSTANCE;
   }

   static EntityAssimilationBehavior<Player> defaultPlayer() {
      return EntityAssimilationBehavior.PlayerAssimilationBehavior.INSTANCE;
   }

   public static class HumanoidAssimilationBehavior<T extends LivingEntity> implements EntityAssimilationBehavior<T> {
      static final EntityAssimilationBehavior.HumanoidAssimilationBehavior<LivingEntity> INSTANCE = new EntityAssimilationBehavior.HumanoidAssimilationBehavior<>();

      @Nullable
      @Override
      public AssimilationBehavior latexAssimilateVictimBehavior(T assimilationVictim, @NotNull LatexAssimilationDecision<?> decision) {
         return assimilationVictim instanceof ChangedEntity ? null : decision.latexAssimilateVictimBehavior(assimilationVictim);
      }

      @Nullable
      @Override
      public AssimilationBehavior nonLatexAssimilateVictimBehavior(T assimilationVictim, @NotNull NonLatexAssimilationDecision<?> decision) {
         return assimilationVictim instanceof ChangedEntity ? null : decision.assimilateVictimBehavior(assimilationVictim);
      }

      @Nullable
      @Override
      public AssimilationBehavior immediateTransfurTargetBehavior(T assimilateTarget, @NotNull ImmediateTransfurDecision<?> decision) {
         return assimilateTarget instanceof ChangedEntity ? null : decision.transfurTargetBehavior(assimilateTarget);
      }
   }

   public static class InjectEntityWithTransfurGoals<T extends PathfinderMob> implements EntityAssimilationBehavior<T> {
      public final boolean mustSeeTarget;
      public final boolean mustReachTarget;
      public final double speedModifier;
      public final boolean followingTargetEvenIfNotSeen;
      public final TransfurDecider<T> decider;

      public InjectEntityWithTransfurGoals(
         boolean mustSeeTarget, boolean mustReachTarget, double speedModifier, boolean followingTargetEvenIfNotSeen, TransfurDecider<T> decider
      ) {
         this.mustSeeTarget = mustSeeTarget;
         this.mustReachTarget = mustReachTarget;
         this.speedModifier = speedModifier;
         this.followingTargetEvenIfNotSeen = followingTargetEvenIfNotSeen;
         this.decider = decider;
      }

      public void assimilate(T entity) {
         ((PathFinderMobDataExtension)entity).markAsLatexAssimilated(true);
         ChangedPackets.sendToPlayersTrackingEntityAndSelf(entity, new AssimilatedEntitySyncPacket(entity.getId(), true));
         ILatexAssimilatedEntity abstracted = ILatexAssimilatedEntity.forEntity(entity, this.decider);
         final Function<LivingEntity, LatexAssimilationDecision<?>> qualifiedDecider = this.decider.withAssimilatedMob(entity);
         final Predicate<LivingEntity> canTransfurTarget = target -> {
            if (target == null) {
               return false;
            } else {
               LatexAssimilationDecision<?> decision = qualifiedDecider.apply(target);
               return decision == null ? false : ProcessTransfur.computeAssimilationBehavior(target, decision) != null;
            }
         };
         var targetGoal = new NearestAttackableTargetGoal<LivingEntity>(
            entity, LivingEntity.class, 10, this.mustSeeTarget, this.mustReachTarget, canTransfurTarget
         ) {
            public boolean canUse() {
               return super.canUse();
            }
         };
         var assimilateGoal = new MeleeAttackGoal(entity, this.speedModifier, this.followingTargetEvenIfNotSeen) {
            public boolean canUse() {
               return super.canUse() && (Boolean)Changed.config.server.doMobAssimilation.get() && canTransfurTarget.test(this.mob.getTarget());
            }

            public boolean canContinueToUse() {
               return super.canContinueToUse() && (Boolean)Changed.config.server.doMobAssimilation.get() && canTransfurTarget.test(this.mob.getTarget());
            }

            protected void checkAndPerformAttack(@NotNull LivingEntity target, double distanceSquared) {
               double d0 = (double)(this.mob.getBbWidth() * 2.0F * this.mob.getBbWidth() * 2.0F + target.getBbWidth());
               LatexAssimilationDecision<?> decision = qualifiedDecider.apply(target);
               AssimilationBehavior behavior = ProcessTransfur.computeAssimilationBehavior(target, decision);
               if (behavior != null && distanceSquared <= d0 && this.getTicksUntilNextAttack() <= 0) {
                  this.resetAttackCooldown();
                  this.mob.swing(InteractionHand.MAIN_HAND);
                  behavior.stepAssimilate();
               }
            }
         };
         entity.targetSelector.addGoal(-1, targetGoal);
         entity.goalSelector.addGoal(-1, assimilateGoal);
         ProcessTransfur.onNewlyAssimilated(abstracted);
      }

      @Nullable
      public AssimilationBehavior latexAssimilateVictimBehavior(T assimilationVictim, @NotNull LatexAssimilationDecision<?> decision) {
         if ((Boolean)Changed.config.server.doMobAssimilation.get() && !ProcessTransfur.isMobAssimilated(assimilationVictim)) {
            return AssimilationBehavior.instant(assimilationVictim.level(), () -> {
               this.assimilate(assimilationVictim);
               ChangedSounds.broadcastSound(assimilationVictim, ChangedSounds.TRANSFUR_BY_LATEX, 1.0F, 1.0F);
               return null;
            });
         } else {
            EntityAssimilationBehavior<T> nextBehavior = ProcessTransfur.getDefaultEntityAssimilationBehavior(assimilationVictim);
            return nextBehavior == null ? null : nextBehavior.latexAssimilateVictimBehavior(assimilationVictim, decision);
         }
      }

      @Nullable
      public AssimilationBehavior nonLatexAssimilateVictimBehavior(T assimilationVictim, @NotNull NonLatexAssimilationDecision<?> decision) {
         EntityAssimilationBehavior<T> nextBehavior = ProcessTransfur.getDefaultEntityAssimilationBehavior(assimilationVictim);
         return nextBehavior == null ? null : nextBehavior.nonLatexAssimilateVictimBehavior(assimilationVictim, decision);
      }

      @Nullable
      public AssimilationBehavior immediateTransfurTargetBehavior(T assimilateTarget, @NotNull ImmediateTransfurDecision<?> decision) {
         return !Changed.config.server.doMobAssimilation.get() ? null : AssimilationBehavior.instant(assimilateTarget.level(), () -> {
            this.assimilate(assimilateTarget);
            return null;
         });
      }
   }

   public static class PlayerAssimilationBehavior extends EntityAssimilationBehavior.HumanoidAssimilationBehavior<Player> {
      static final EntityAssimilationBehavior.PlayerAssimilationBehavior INSTANCE = new EntityAssimilationBehavior.PlayerAssimilationBehavior();

      protected IAbstractChangedEntity transfurPlayer(Player victim, TransfurVariant<?> variant, TransfurContext context, boolean initialKeepConscious) {
         Level level = victim.level();
         boolean doAnimation = level.getGameRules().getBoolean(ChangedGameRules.RULE_DO_TRANSFUR_ANIMATION);
         boolean keepConscious;
         if (initialKeepConscious || level.getGameRules().getBoolean(ChangedGameRules.RULE_KEEP_BRAIN)) {
            keepConscious = true;
         } else if (victim.isCreative()) {
            keepConscious = true;
         } else {
            ProcessTransfur.KeepConsciousEvent event = new ProcessTransfur.KeepConsciousEvent(victim, variant, context, false);
            Changed.postModEvent(event);
            keepConscious = event.shouldKeepConscious;
         }

         ChangedSounds.broadcastSound(victim, variant.sound, 1.0F, 1.0F);
         IAbstractChangedEntity newAbstractedEntity;
         if (!keepConscious && !doAnimation) {
            newAbstractedEntity = variant.replaceEntity(victim, context.source());
         } else {
            TransfurVariantInstance<?> instance = ProcessTransfur.setPlayerTransfurVariant(victim, variant, context, doAnimation ? 0.0F : 1.0F);
            if (instance == null) {
               return null;
            }

            instance.willSurviveTransfur = keepConscious;
            instance.transfurContext = context;
            newAbstractedEntity = IAbstractChangedEntity.forPlayerWithVariant(victim, instance);
            if (doAnimation) {
               ChangedAnimationEvents.broadcastTransfurAnimation(victim, instance.getParent(), context);
            }
         }

         ProcessTransfur.onNewlyTransfurred(newAbstractedEntity);
         return newAbstractedEntity;
      }

      protected boolean isPlayerTransfurred(Player player) {
         return ProcessTransfur.getPlayerTransfurVariant(player) != null;
      }

      protected boolean isPlayerLatexTransfurred(Player player) {
         return ProcessTransfur.isPlayerLatex(player);
      }

      protected boolean isPlayerNonLatexTransfurred(Player player) {
         TransfurVariantInstance<?> variant = ProcessTransfur.getPlayerTransfurVariant(player);
         return variant != null && !variant.getParent().getEntityType().is(ChangedTags.EntityTypes.LATEX);
      }

      protected boolean isPlayerNotTransfurred(Player player) {
         return !this.isPlayerTransfurred(player);
      }

      @Nullable
      public AssimilationBehavior latexAssimilateVictimBehavior(Player assimilationVictim, @NotNull LatexAssimilationDecision<?> decision) {
         if (this.isPlayerTransfurred(assimilationVictim)) {
            TransfurVariantInstance<?> variant = ProcessTransfur.getPlayerTransfurVariant(assimilationVictim);
            if (variant != null && !variant.isTemporaryFromSuit()) {
               return null;
            }
         }

         if (decision.context().isFromPlayer() && decision.method() == LatexAssimilationDecision.Method.ABSORPTION) {
            return super.latexAssimilateVictimBehavior(assimilationVictim, decision);
         } else {
            return switch (decision.method()) {
               case REPLICATION -> AssimilationBehavior.progressPlayerThenTransfur(
               assimilationVictim, decision.getDamageSource(assimilationVictim.level().registryAccess()), decision.transfurProgress(), () -> {
                  IAbstractChangedEntity newEntity = this.transfurPlayer(assimilationVictim, decision.transfurVariant(), decision.context(), false);
                  if (decision.context().source() != null) {
                     decision.context().source().ifLeft(ProcessTransfur::onAssimilateEntity);
                  }

                  decision.postTransfurListener().accept(newEntity);
                  return newEntity;
               }
            );
               case ABSORPTION -> AssimilationBehavior.progressPlayerThenTransfur(
               assimilationVictim, decision.getDamageSource(assimilationVictim.level().registryAccess()), decision.transfurProgress(), () -> {
                  IAbstractChangedEntity newEntity = this.transfurPlayer(assimilationVictim, decision.transfurVariant(), decision.context(), false);
                  decision.postTransfurListener().accept(newEntity);
                  if (decision.context().source() != null) {
                     ((LivingEntity)decision.context().source().map(IAbstractChangedEntity::getEntity, ILatexAssimilatedEntity::getEntity)).discard();
                  }

                  return newEntity;
               }
            );
            };
         }
      }

      @Nullable
      public AssimilationBehavior nonLatexAssimilateVictimBehavior(Player assimilationVictim, @NotNull NonLatexAssimilationDecision<?> decision) {
         return this.isPlayerTransfurred(assimilationVictim)
            ? null
            : AssimilationBehavior.progressPlayerThenTransfur(
               assimilationVictim,
               decision.getDamageSource(assimilationVictim.level().registryAccess()),
               decision.transfurProgress(),
               () -> {
                  IAbstractChangedEntity newEntity = this.transfurPlayer(
                     assimilationVictim, decision.transfurVariant(), TransfurContext.latexHazard(decision.source(), decision.cause()), false
                  );
                  decision.postTransfurListener().accept(newEntity);
                  return newEntity;
               }
            );
      }

      @Nullable
      public AssimilationBehavior immediateTransfurTargetBehavior(Player assimilateTarget, @NotNull ImmediateTransfurDecision<?> decision) {
         return this.isPlayerTransfurred(assimilateTarget)
            ? null
            : AssimilationBehavior.instant(
               assimilateTarget.level(),
               () -> {
                  IAbstractChangedEntity newEntity = this.transfurPlayer(
                     assimilateTarget,
                     decision.transfurVariant(),
                     TransfurContext.latexHazard(decision.source(), decision.cause()),
                     decision.initialKeepConscious()
                  );
                  decision.postTransfurListener().accept(newEntity);
                  return newEntity;
               }
            );
      }
   }

   public static class ReplaceSelfWithVariant<T extends LivingEntity, V extends ChangedEntity> implements EntityAssimilationBehavior<T> {
      public final Supplier<TransfurVariant<V>> variant;
      public final BiConsumer<T, IAbstractChangedEntity> traitMapper;

      public ReplaceSelfWithVariant(Supplier<TransfurVariant<V>> variant, BiConsumer<T, IAbstractChangedEntity> traitMapper) {
         this.variant = variant;
         this.traitMapper = traitMapper;
      }

      @Nullable
      @Override
      public AssimilationBehavior latexAssimilateVictimBehavior(T assimilationVictim, @NotNull LatexAssimilationDecision<?> decision) {
         if (decision.decisionStrength() == LatexAssimilationDecision.DecisionStrength.LOW) {
            LatexAssimilationDecision<V> newDecision = LatexAssimilationDecision.strong(
               decision.method(),
               this.variant.get(),
               decision.context(),
               decision.transfurProgress(),
               replaced -> this.traitMapper.accept(assimilationVictim, replaced)
            );
            return newDecision.latexAssimilateVictimBehavior(assimilationVictim);
         } else {
            EntityAssimilationBehavior<T> nextBehavior = ProcessTransfur.getDefaultEntityAssimilationBehavior(assimilationVictim);
            return nextBehavior == null ? null : nextBehavior.latexAssimilateVictimBehavior(assimilationVictim, decision);
         }
      }

      @Nullable
      @Override
      public AssimilationBehavior nonLatexAssimilateVictimBehavior(T assimilationVictim, @NotNull NonLatexAssimilationDecision<?> decision) {
         EntityAssimilationBehavior<T> nextBehavior = ProcessTransfur.getDefaultEntityAssimilationBehavior(assimilationVictim);
         return nextBehavior == null ? null : nextBehavior.nonLatexAssimilateVictimBehavior(assimilationVictim, decision);
      }

      @Nullable
      @Override
      public AssimilationBehavior immediateTransfurTargetBehavior(T assimilateTarget, @NotNull ImmediateTransfurDecision<?> decision) {
         EntityAssimilationBehavior<T> nextBehavior = ProcessTransfur.getDefaultEntityAssimilationBehavior(assimilateTarget);
         return nextBehavior == null ? null : nextBehavior.immediateTransfurTargetBehavior(assimilateTarget, decision);
      }
   }
}

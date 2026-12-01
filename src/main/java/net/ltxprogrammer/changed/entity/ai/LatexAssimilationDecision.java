package net.ltxprogrammer.changed.entity.ai;

import com.mojang.datafixers.util.Either;
import java.util.function.Consumer;
import net.ltxprogrammer.changed.ability.IAbstractChangedEntity;
import net.ltxprogrammer.changed.ability.ILatexAssimilatedEntity;
import net.ltxprogrammer.changed.entity.ChangedEntity;
import net.ltxprogrammer.changed.entity.TransfurContext;
import net.ltxprogrammer.changed.entity.variant.TransfurVariant;
import net.ltxprogrammer.changed.init.ChangedDamageSources;
import net.ltxprogrammer.changed.init.ChangedSounds;
import net.ltxprogrammer.changed.process.ProcessTransfur;
import net.minecraft.core.RegistryAccess;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

public record LatexAssimilationDecision<T extends ChangedEntity>(
   LatexAssimilationDecision.DecisionStrength decisionStrength,
   LatexAssimilationDecision.Method method,
   TransfurVariant<T> transfurVariant,
   TransfurContext context,
   float transfurProgress,
   Consumer<IAbstractChangedEntity> postTransfurListener
) {
   public static <T extends ChangedEntity> LatexAssimilationDecision<T> weak(
      LatexAssimilationDecision.Method method, TransfurVariant<T> transfurVariant, TransfurContext context, float damage
   ) {
      return weak(method, transfurVariant, context, damage, entity -> {
      });
   }

   public static <T extends ChangedEntity> LatexAssimilationDecision<T> weak(
      LatexAssimilationDecision.Method method,
      TransfurVariant<T> transfurVariant,
      TransfurContext context,
      float damage,
      Consumer<IAbstractChangedEntity> postTransfurListener
   ) {
      return new LatexAssimilationDecision<>(LatexAssimilationDecision.DecisionStrength.LOW, method, transfurVariant, context, damage, postTransfurListener);
   }

   public static <T extends ChangedEntity> LatexAssimilationDecision<T> weakReplication(
      TransfurVariant<T> transfurVariant, TransfurContext context, float damage
   ) {
      return weakReplication(transfurVariant, context, damage, entity -> {
      });
   }

   public static <T extends ChangedEntity> LatexAssimilationDecision<T> weakReplication(
      TransfurVariant<T> transfurVariant, TransfurContext context, float damage, Consumer<IAbstractChangedEntity> postTransfurListener
   ) {
      return new LatexAssimilationDecision<>(
         LatexAssimilationDecision.DecisionStrength.LOW, LatexAssimilationDecision.Method.REPLICATION, transfurVariant, context, damage, postTransfurListener
      );
   }

   public static <T extends ChangedEntity> LatexAssimilationDecision<T> weakAbsorption(
      TransfurVariant<T> transfurVariant, TransfurContext context, float damage
   ) {
      return weakAbsorption(transfurVariant, context, damage, entity -> {
      });
   }

   public static <T extends ChangedEntity> LatexAssimilationDecision<T> weakAbsorption(
      TransfurVariant<T> transfurVariant, TransfurContext context, float damage, Consumer<IAbstractChangedEntity> postTransfurListener
   ) {
      return new LatexAssimilationDecision<>(
         LatexAssimilationDecision.DecisionStrength.LOW, LatexAssimilationDecision.Method.ABSORPTION, transfurVariant, context, damage, postTransfurListener
      );
   }

   public static <T extends ChangedEntity> LatexAssimilationDecision<T> fromBlockOrItem(
      TransfurVariant<T> transfurVariant, TransfurContext context, float damage
   ) {
      return weakAbsorption(transfurVariant, context, damage, entity -> {
      });
   }

   public static <T extends ChangedEntity> LatexAssimilationDecision<T> fromBlockOrItem(
      TransfurVariant<T> transfurVariant, TransfurContext context, float damage, Consumer<IAbstractChangedEntity> postTransfurListener
   ) {
      return weakAbsorption(transfurVariant, context, damage, postTransfurListener);
   }

   public static <T extends ChangedEntity> LatexAssimilationDecision<T> strong(
      LatexAssimilationDecision.Method method, TransfurVariant<T> transfurVariant, TransfurContext context, float damage
   ) {
      return strong(method, transfurVariant, context, damage, entity -> {
      });
   }

   public static <T extends ChangedEntity> LatexAssimilationDecision<T> strong(
      LatexAssimilationDecision.Method method,
      TransfurVariant<T> transfurVariant,
      TransfurContext context,
      float damage,
      Consumer<IAbstractChangedEntity> postTransfurListener
   ) {
      return new LatexAssimilationDecision<>(LatexAssimilationDecision.DecisionStrength.HIGH, method, transfurVariant, context, damage, postTransfurListener);
   }

   public static <T extends ChangedEntity> LatexAssimilationDecision<T> strongReplication(
      TransfurVariant<T> transfurVariant, TransfurContext context, float damage
   ) {
      return strongReplication(transfurVariant, context, damage, entity -> {
      });
   }

   public static <T extends ChangedEntity> LatexAssimilationDecision<T> strongReplication(
      TransfurVariant<T> transfurVariant, TransfurContext context, float damage, Consumer<IAbstractChangedEntity> postTransfurListener
   ) {
      return new LatexAssimilationDecision<>(
         LatexAssimilationDecision.DecisionStrength.HIGH, LatexAssimilationDecision.Method.REPLICATION, transfurVariant, context, damage, postTransfurListener
      );
   }

   public static <T extends ChangedEntity> LatexAssimilationDecision<T> strongAbsorption(
      TransfurVariant<T> transfurVariant, TransfurContext context, float damage
   ) {
      return strongAbsorption(transfurVariant, context, damage, entity -> {
      });
   }

   public static <T extends ChangedEntity> LatexAssimilationDecision<T> strongAbsorption(
      TransfurVariant<T> transfurVariant, TransfurContext context, float damage, Consumer<IAbstractChangedEntity> postTransfurListener
   ) {
      return new LatexAssimilationDecision<>(
         LatexAssimilationDecision.DecisionStrength.HIGH, LatexAssimilationDecision.Method.ABSORPTION, transfurVariant, context, damage, postTransfurListener
      );
   }

   public DamageSource getDamageSource(RegistryAccess registryAccess) {
      if (this.context.source() == null) {
         return ChangedDamageSources.entityTransfur(registryAccess, (LivingEntity)null);
      } else {
         LivingEntity sourceEntity = (LivingEntity)this.context.source().map(IAbstractChangedEntity::getEntity, ILatexAssimilatedEntity::getEntity);
         if (this.context.source().right().isPresent()) {
            return ChangedDamageSources.entityAbsorb(registryAccess, sourceEntity);
         } else {
            return switch (this.method) {
               case REPLICATION -> ChangedDamageSources.entityTransfur(registryAccess, sourceEntity);
               case ABSORPTION -> ChangedDamageSources.entityAbsorb(registryAccess, sourceEntity);
            };
         }
      }
   }

   protected AssimilationBehavior transfurByReplication(LivingEntity target, IAbstractChangedEntity transfurSource) {
      return AssimilationBehavior.progressThenTransfur(target, this.getDamageSource(target.level().registryAccess()), this.transfurProgress, () -> {
         IAbstractChangedEntity newEntity = this.transfurVariant.replaceEntity(target, transfurSource);
         ProcessTransfur.onAssimilateEntity(transfurSource);
         ChangedSounds.broadcastSound(newEntity.getEntity(), this.transfurVariant.sound, 1.0F, 1.0F);
         this.postTransfurListener.accept(newEntity);
         return newEntity;
      });
   }

   protected AssimilationBehavior transfurByAbsorption(LivingEntity target, IAbstractChangedEntity transfurSource) {
      return AssimilationBehavior.progressThenTransfur(target, this.getDamageSource(target.level().registryAccess()), this.transfurProgress, () -> {
         if (target instanceof Player player) {
            ProcessTransfur.killPlayerByAbsorption(player, transfurSource.getEntity());
         } else {
            target.discard();
         }

         transfurSource.replaceVariant(this.transfurVariant);
         ProcessTransfur.onAbsorbEntity(transfurSource);
         ChangedSounds.broadcastSound(transfurSource.getEntity(), this.transfurVariant.sound, 1.0F, 1.0F);
         this.postTransfurListener.accept(transfurSource);
         return transfurSource;
      });
   }

   protected AssimilationBehavior transfurByAbsorption(LivingEntity target, ILatexAssimilatedEntity transfurSource) {
      return AssimilationBehavior.progressThenTransfur(target, this.getDamageSource(target.level().registryAccess()), this.transfurProgress, () -> {
         IAbstractChangedEntity newEntity = this.transfurVariant.replaceEntity(target, transfurSource);
         if (transfurSource.getEntity() instanceof Player player) {
            ProcessTransfur.killPlayerByAbsorption(player, transfurSource.getEntity());
         } else {
            transfurSource.getEntity().discard();
         }

         ProcessTransfur.onAbsorbEntity(newEntity);
         ChangedSounds.broadcastSound(newEntity.getEntity(), this.transfurVariant.sound, 1.0F, 1.0F);
         this.postTransfurListener.accept(newEntity);
         return newEntity;
      });
   }

   protected AssimilationBehavior entityLatexAssimilateVictimBehavior(
      LivingEntity target, Either<IAbstractChangedEntity, ILatexAssimilatedEntity> transfurSource
   ) {
      if (transfurSource.right().isPresent()) {
         return this.transfurByAbsorption(target, (ILatexAssimilatedEntity)transfurSource.right().get());
      } else {
         return switch (this.method) {
            case REPLICATION -> this.transfurByReplication(target, (IAbstractChangedEntity)transfurSource.left().get());
            case ABSORPTION -> this.transfurByAbsorption(target, (IAbstractChangedEntity)transfurSource.left().get());
         };
      }
   }

   public AssimilationBehavior latexAssimilateVictimBehavior(LivingEntity target) {
      return this.context.source() != null
         ? this.entityLatexAssimilateVictimBehavior(target, this.context.source())
         : AssimilationBehavior.progressThenTransfur(target, this.getDamageSource(target.level().registryAccess()), this.transfurProgress, () -> {
            IAbstractChangedEntity newEntity = this.transfurVariant.replaceEntity(target, (LivingEntity)null);
            this.postTransfurListener.accept(newEntity);
            return newEntity;
         });
   }

   public LatexAssimilationDecision<?> withTransfurVariant(TransfurVariant<?> newTransfurVariant) {
      return new LatexAssimilationDecision(
         this.decisionStrength, this.method, (TransfurVariant<T>)newTransfurVariant, this.context, this.transfurProgress, this.postTransfurListener
      );
   }

   public LatexAssimilationDecision<T> withTransfurProgress(float newProgress) {
      return new LatexAssimilationDecision<>(this.decisionStrength, this.method, this.transfurVariant, this.context, newProgress, this.postTransfurListener);
   }

   public LatexAssimilationDecision<T> appendTransfurListener(Consumer<IAbstractChangedEntity> listener) {
      return new LatexAssimilationDecision<>(
         this.decisionStrength, this.method, this.transfurVariant, this.context, this.transfurProgress, this.postTransfurListener.andThen(listener)
      );
   }

   public static enum DecisionStrength {
      LOW,
      HIGH;
   }

   public static enum Method {
      REPLICATION,
      ABSORPTION;
   }
}

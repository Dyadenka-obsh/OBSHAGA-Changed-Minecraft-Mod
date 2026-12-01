package net.ltxprogrammer.changed.entity.ai;

import java.util.Objects;
import java.util.function.BiConsumer;
import java.util.function.Function;
import net.ltxprogrammer.changed.ability.IAbstractChangedEntity;
import net.ltxprogrammer.changed.ability.ILatexAssimilatedEntity;
import net.ltxprogrammer.changed.entity.ChangedEntity;
import net.ltxprogrammer.changed.entity.variant.GenderedPair;
import net.ltxprogrammer.changed.entity.variant.TransfurVariant;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.registries.DeferredHolder;

public interface TransfurDecider<T extends LivingEntity> {
   LatexAssimilationDecision<?> apply(T var1, LivingEntity var2);

   default Function<LivingEntity, LatexAssimilationDecision<?>> withAssimilatedMob(T assimilatedMob) {
      return target -> this.apply(assimilatedMob, target);
   }

   static <T extends LivingEntity, V extends ChangedEntity> TransfurDecider<T> simpleMobDecider(TransfurVariant<V> variant, float damage) {
      return simpleMobDecider(variant, damage, (entity, transfurredEntity) -> {
      });
   }

   static <T extends LivingEntity, V extends ChangedEntity> TransfurDecider<T> simpleMobDecider(
      DeferredHolder<TransfurVariant<?>, TransfurVariant<V>> variant, float damage
   ) {
      return simpleMobDecider(variant, damage, (entity, transfurredEntity) -> {
      });
   }

   static <T extends LivingEntity, VM extends ChangedEntity, VF extends ChangedEntity> TransfurDecider<T> simpleMobDecider(
      GenderedPair<VM, VF> variant, float damage
   ) {
      return simpleMobDecider(variant, damage, (entity, transfurredEntity) -> {
      });
   }

   static <T extends LivingEntity, V extends ChangedEntity> TransfurDecider<T> simpleMobDecider(
      TransfurVariant<V> variant, float damage, BiConsumer<T, IAbstractChangedEntity> postTransfurListener
   ) {
      Objects.requireNonNull(variant);
      Objects.requireNonNull(postTransfurListener);
      return (assimilatedMob, target) -> {
         ILatexAssimilatedEntity self = ILatexAssimilatedEntity.forEntity(assimilatedMob);
         return LatexAssimilationDecision.weakAbsorption(
            variant, self.absorb(), damage, transfurredEntity -> postTransfurListener.accept((T)assimilatedMob, transfurredEntity)
         );
      };
   }

   static <T extends LivingEntity, V extends ChangedEntity> TransfurDecider<T> simpleMobDecider(
      DeferredHolder<TransfurVariant<?>, TransfurVariant<V>> variant, float damage, BiConsumer<T, IAbstractChangedEntity> postTransfurListener
   ) {
      Objects.requireNonNull(variant);
      Objects.requireNonNull(postTransfurListener);
      return (assimilatedMob, target) -> {
         ILatexAssimilatedEntity self = ILatexAssimilatedEntity.forEntity(assimilatedMob);
         return LatexAssimilationDecision.weakAbsorption(
            variant.get(), self.absorb(), damage, transfurredEntity -> postTransfurListener.accept((T)assimilatedMob, transfurredEntity)
         );
      };
   }

   static <T extends LivingEntity, VM extends ChangedEntity, VF extends ChangedEntity> TransfurDecider<T> simpleMobDecider(
      GenderedPair<VM, VF> variant, float damage, BiConsumer<T, IAbstractChangedEntity> postTransfurListener
   ) {
      Objects.requireNonNull(variant);
      Objects.requireNonNull(postTransfurListener);
      return (assimilatedMob, target) -> {
         ILatexAssimilatedEntity self = ILatexAssimilatedEntity.forEntity(assimilatedMob);
         return LatexAssimilationDecision.weakAbsorption(
            variant.getRandomVariant(assimilatedMob.getRandom()),
            self.absorb(),
            damage,
            transfurredEntity -> postTransfurListener.accept((T)assimilatedMob, transfurredEntity)
         );
      };
   }
}

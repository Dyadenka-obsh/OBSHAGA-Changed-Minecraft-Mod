package net.ltxprogrammer.changed.entity.ai;

import java.util.function.Consumer;
import net.ltxprogrammer.changed.ability.IAbstractChangedEntity;
import net.ltxprogrammer.changed.entity.ChangedEntity;
import net.ltxprogrammer.changed.entity.TransfurCause;
import net.ltxprogrammer.changed.entity.variant.TransfurVariant;
import net.ltxprogrammer.changed.init.ChangedSounds;
import net.minecraft.world.entity.LivingEntity;
import org.jetbrains.annotations.Nullable;

public record ImmediateTransfurDecision<T extends ChangedEntity>(
   TransfurVariant<T> transfurVariant,
   TransfurCause cause,
   @Nullable IAbstractChangedEntity source,
   boolean initialKeepConscious,
   Consumer<IAbstractChangedEntity> postTransfurListener
) {
   public static <T extends ChangedEntity> ImmediateTransfurDecision<T> unsafe(TransfurVariant<T> transfurVariant, TransfurCause cause) {
      return unsafe(transfurVariant, cause, null, entity -> {
      });
   }

   public static <T extends ChangedEntity> ImmediateTransfurDecision<T> unsafe(
      TransfurVariant<T> transfurVariant, TransfurCause cause, Consumer<IAbstractChangedEntity> postTransfurListener
   ) {
      return unsafe(transfurVariant, cause, null, postTransfurListener);
   }

   public static <T extends ChangedEntity> ImmediateTransfurDecision<T> unsafe(
      TransfurVariant<T> transfurVariant, TransfurCause cause, @Nullable IAbstractChangedEntity source
   ) {
      return unsafe(transfurVariant, cause, source, entity -> {
      });
   }

   public static <T extends ChangedEntity> ImmediateTransfurDecision<T> unsafe(
      TransfurVariant<T> transfurVariant, TransfurCause cause, @Nullable IAbstractChangedEntity source, Consumer<IAbstractChangedEntity> postTransfurListener
   ) {
      return new ImmediateTransfurDecision<>(transfurVariant, cause, source, false, postTransfurListener);
   }

   public static <T extends ChangedEntity> ImmediateTransfurDecision<T> safe(TransfurVariant<T> transfurVariant, TransfurCause cause) {
      return safe(transfurVariant, cause, null, entity -> {
      });
   }

   public static <T extends ChangedEntity> ImmediateTransfurDecision<T> safe(
      TransfurVariant<T> transfurVariant, TransfurCause cause, Consumer<IAbstractChangedEntity> postTransfurListener
   ) {
      return safe(transfurVariant, cause, null, postTransfurListener);
   }

   public static <T extends ChangedEntity> ImmediateTransfurDecision<T> safe(
      TransfurVariant<T> transfurVariant, TransfurCause cause, @Nullable IAbstractChangedEntity source
   ) {
      return safe(transfurVariant, cause, source, entity -> {
      });
   }

   public static <T extends ChangedEntity> ImmediateTransfurDecision<T> safe(
      TransfurVariant<T> transfurVariant, TransfurCause cause, @Nullable IAbstractChangedEntity source, Consumer<IAbstractChangedEntity> postTransfurListener
   ) {
      return new ImmediateTransfurDecision<>(transfurVariant, cause, source, true, postTransfurListener);
   }

   public AssimilationBehavior transfurTargetBehavior(LivingEntity target) {
      LivingEntity sourceEntity = this.source != null ? this.source.getEntity() : null;
      return AssimilationBehavior.instant(target.level(), () -> {
         IAbstractChangedEntity newEntity = this.transfurVariant.replaceEntity(target, sourceEntity);
         ChangedSounds.broadcastSound(newEntity.getEntity(), this.transfurVariant.sound, 1.0F, 1.0F);
         this.postTransfurListener.accept(newEntity);
         return newEntity;
      });
   }

   public ImmediateTransfurDecision<?> withTransfurVariant(TransfurVariant<?> newTransfurVariant) {
      return new ImmediateTransfurDecision(
         (TransfurVariant<T>)newTransfurVariant, this.cause, this.source, this.initialKeepConscious, this.postTransfurListener
      );
   }

   public ImmediateTransfurDecision<T> appendTransfurListener(Consumer<IAbstractChangedEntity> listener) {
      return new ImmediateTransfurDecision<>(
         this.transfurVariant, this.cause, this.source, this.initialKeepConscious, this.postTransfurListener.andThen(listener)
      );
   }
}

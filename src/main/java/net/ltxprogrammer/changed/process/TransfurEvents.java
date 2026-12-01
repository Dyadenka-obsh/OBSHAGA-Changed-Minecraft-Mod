package net.ltxprogrammer.changed.process;

import java.util.Objects;
import java.util.function.Consumer;
import net.ltxprogrammer.changed.ability.IAbstractChangedEntity;
import net.ltxprogrammer.changed.ability.ILatexAssimilatedEntity;
import net.ltxprogrammer.changed.entity.ChangedEntity;
import net.ltxprogrammer.changed.entity.TransfurCause;
import net.ltxprogrammer.changed.entity.TransfurContext;
import net.ltxprogrammer.changed.entity.ai.ImmediateTransfurDecision;
import net.ltxprogrammer.changed.entity.ai.LatexAssimilationDecision;
import net.ltxprogrammer.changed.entity.ai.NonLatexAssimilationDecision;
import net.ltxprogrammer.changed.entity.variant.TransfurVariant;
import net.ltxprogrammer.changed.entity.variant.TransfurVariantInstance;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.Event;
import net.neoforged.bus.api.ICancellableEvent;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public abstract class TransfurEvents {
   public static void finalizeUntransfurPlayerEvent(@NotNull TransfurEvents.UntransfurPlayerEvent event) {
      event.finalizeEvent();
   }

   public static class AbsorbedEntityEvent extends Event implements ICancellableEvent {
      @NotNull
      public final IAbstractChangedEntity entity;

      public AbsorbedEntityEvent(@NotNull IAbstractChangedEntity entity) {
         this.entity = entity;
      }
   }

   public static class AssimilatedEntityEvent extends Event implements ICancellableEvent {
      @NotNull
      public final IAbstractChangedEntity entity;

      public AssimilatedEntityEvent(@NotNull IAbstractChangedEntity entity) {
         this.entity = entity;
      }
   }

   public static class AssimilatedEntityFusionWithChangedEntityDecisionEvent extends TransfurEvents.LatexFusionWithChangedEntityDecisionEvent {
      @NotNull
      public final ILatexAssimilatedEntity sourceEntity;

      public AssimilatedEntityFusionWithChangedEntityDecisionEvent(
         @NotNull ILatexAssimilatedEntity sourceEntity, @NotNull IAbstractChangedEntity targetEntity, @NotNull TransfurVariant<?> fusionVariant
      ) {
         super(targetEntity, fusionVariant);
         this.sourceEntity = sourceEntity;
      }

      @NotNull
      @Override
      public LivingEntity getSourceEntity() {
         return this.sourceEntity.getEntity();
      }

      @NotNull
      public ILatexAssimilatedEntity getAbstractedSourceEntity() {
         return this.sourceEntity;
      }
   }

   public static class AssimilatedEntityFusionWithChangedEntityEvent extends TransfurEvents.LatexFusionWithChangedEntityEvent {
      @NotNull
      public final ILatexAssimilatedEntity sourceEntity;

      public AssimilatedEntityFusionWithChangedEntityEvent(
         @NotNull ILatexAssimilatedEntity sourceEntity,
         @NotNull IAbstractChangedEntity targetEntity,
         @NotNull IAbstractChangedEntity fusionEntity,
         @NotNull TransfurVariant<?> fusionVariant
      ) {
         super(targetEntity, fusionEntity, fusionVariant);
         this.sourceEntity = sourceEntity;
      }

      @NotNull
      @Override
      public LivingEntity getSourceEntity() {
         return this.sourceEntity.getEntity();
      }

      @NotNull
      public ILatexAssimilatedEntity getAbstractedSourceEntity() {
         return this.sourceEntity;
      }
   }

   public static class AssimilatedEntityFusionWithMobDecisionEvent extends TransfurEvents.LatexFusionWithMobDecisionEvent {
      @NotNull
      public final ILatexAssimilatedEntity sourceEntity;

      public AssimilatedEntityFusionWithMobDecisionEvent(
         @NotNull ILatexAssimilatedEntity sourceEntity, @NotNull LivingEntity targetEntity, @NotNull TransfurVariant<?> fusionVariant
      ) {
         super(targetEntity, fusionVariant);
         this.sourceEntity = sourceEntity;
      }

      @NotNull
      @Override
      public LivingEntity getSourceEntity() {
         return this.sourceEntity.getEntity();
      }

      @NotNull
      public ILatexAssimilatedEntity getAbstractedSourceEntity() {
         return this.sourceEntity;
      }
   }

   public static class AssimilatedEntityFusionWithMobEvent extends TransfurEvents.LatexFusionWithMobEvent {
      @NotNull
      public final ILatexAssimilatedEntity sourceEntity;

      public AssimilatedEntityFusionWithMobEvent(
         @NotNull ILatexAssimilatedEntity sourceEntity,
         @NotNull LivingEntity targetEntity,
         @NotNull IAbstractChangedEntity fusionEntity,
         @NotNull TransfurVariant<?> fusionVariant
      ) {
         super(targetEntity, fusionEntity, fusionVariant);
         this.sourceEntity = sourceEntity;
      }

      @NotNull
      @Override
      public LivingEntity getSourceEntity() {
         return this.sourceEntity.getEntity();
      }

      @NotNull
      public ILatexAssimilatedEntity getAbstractedSourceEntity() {
         return this.sourceEntity;
      }
   }

   public abstract static class AssimilationDecisionEvent extends Event implements ICancellableEvent {
      @NotNull
      public final LivingEntity entity;

      public AssimilationDecisionEvent(@NotNull LivingEntity entity) {
         this.entity = entity;
      }

      @NotNull
      public LivingEntity getEntity() {
         return this.entity;
      }

      @NotNull
      public abstract TransfurVariant<?> getTransfurVariant();

      public abstract void setTransfurVariant(@NotNull TransfurVariant<?> var1);

      public abstract void appendTransfurListener(Consumer<IAbstractChangedEntity> var1);

      @NotNull
      public abstract TransfurCause getTransfurCause();

      @Nullable
      public abstract LivingEntity getSourceEntity();
   }

   public static class ChangedEntityFusionWithChangedEntityDecisionEvent extends TransfurEvents.LatexFusionWithChangedEntityDecisionEvent {
      @NotNull
      public final IAbstractChangedEntity sourceEntity;

      public ChangedEntityFusionWithChangedEntityDecisionEvent(
         @NotNull IAbstractChangedEntity sourceEntity, @NotNull IAbstractChangedEntity targetEntity, @NotNull TransfurVariant<?> fusionVariant
      ) {
         super(targetEntity, fusionVariant);
         this.sourceEntity = sourceEntity;
      }

      @NotNull
      @Override
      public LivingEntity getSourceEntity() {
         return this.sourceEntity.getEntity();
      }

      @NotNull
      public IAbstractChangedEntity getAbstractedSourceEntity() {
         return this.sourceEntity;
      }
   }

   public static class ChangedEntityFusionWithChangedEntityEvent extends TransfurEvents.LatexFusionWithChangedEntityEvent {
      @NotNull
      public final IAbstractChangedEntity sourceEntity;

      public ChangedEntityFusionWithChangedEntityEvent(
         @NotNull IAbstractChangedEntity sourceEntity,
         @NotNull IAbstractChangedEntity targetEntity,
         @NotNull IAbstractChangedEntity fusionEntity,
         @NotNull TransfurVariant<?> fusionVariant
      ) {
         super(targetEntity, fusionEntity, fusionVariant);
         this.sourceEntity = sourceEntity;
      }

      @NotNull
      @Override
      public LivingEntity getSourceEntity() {
         return this.sourceEntity.getEntity();
      }

      @NotNull
      public IAbstractChangedEntity getAbstractedSourceEntity() {
         return this.sourceEntity;
      }
   }

   public static class ChangedEntityFusionWithMobDecisionEvent extends TransfurEvents.LatexFusionWithMobDecisionEvent {
      @NotNull
      public final IAbstractChangedEntity sourceEntity;

      public ChangedEntityFusionWithMobDecisionEvent(
         @NotNull IAbstractChangedEntity sourceEntity, @NotNull LivingEntity targetEntity, @NotNull TransfurVariant<?> fusionVariant
      ) {
         super(targetEntity, fusionVariant);
         this.sourceEntity = sourceEntity;
      }

      @NotNull
      @Override
      public LivingEntity getSourceEntity() {
         return this.sourceEntity.getEntity();
      }

      @NotNull
      public IAbstractChangedEntity getAbstractedSourceEntity() {
         return this.sourceEntity;
      }
   }

   public static class ChangedEntityFusionWithMobEvent extends TransfurEvents.LatexFusionWithMobEvent {
      @NotNull
      public final IAbstractChangedEntity sourceEntity;

      public ChangedEntityFusionWithMobEvent(
         @NotNull IAbstractChangedEntity sourceEntity,
         @NotNull LivingEntity targetEntity,
         @NotNull IAbstractChangedEntity fusionEntity,
         @NotNull TransfurVariant<?> fusionVariant
      ) {
         super(targetEntity, fusionEntity, fusionVariant);
         this.sourceEntity = sourceEntity;
      }

      @NotNull
      @Override
      public LivingEntity getSourceEntity() {
         return this.sourceEntity.getEntity();
      }

      @NotNull
      public IAbstractChangedEntity getAbstractedSourceEntity() {
         return this.sourceEntity;
      }
   }

   public static class ImmediateTransfurDecisionEvent extends TransfurEvents.AssimilationDecisionEvent {
      @NotNull
      public final ImmediateTransfurDecision<?> originalDecision;
      @NotNull
      protected ImmediateTransfurDecision<?> decision;

      public ImmediateTransfurDecisionEvent(@NotNull LivingEntity entity, @NotNull ImmediateTransfurDecision<?> originalDecision) {
         super(entity);
         this.originalDecision = originalDecision;
         this.decision = originalDecision;
      }

      @NotNull
      @Override
      public TransfurVariant<?> getTransfurVariant() {
         return this.decision.transfurVariant();
      }

      @Override
      public void setTransfurVariant(@NotNull TransfurVariant<?> transfurVariant) {
         this.decision = this.decision.withTransfurVariant(transfurVariant);
      }

      @Override
      public void appendTransfurListener(Consumer<IAbstractChangedEntity> listener) {
         this.decision = this.decision.appendTransfurListener(listener);
      }

      @NotNull
      @Override
      public TransfurCause getTransfurCause() {
         return this.decision.cause();
      }

      @Nullable
      @Override
      public LivingEntity getSourceEntity() {
         return this.decision.source() == null ? null : this.decision.source().getEntity();
      }

      @NotNull
      public ImmediateTransfurDecision<?> getOriginalDecision() {
         return this.originalDecision;
      }

      @NotNull
      public ImmediateTransfurDecision<?> getDecision() {
         return this.decision;
      }

      public void setDecision(@NotNull ImmediateTransfurDecision<?> decision) {
         Objects.requireNonNull(decision);
         this.decision = decision;
      }
   }

   public static class LatexAssimilationDecisionEvent extends TransfurEvents.AssimilationDecisionEvent {
      @NotNull
      public final LatexAssimilationDecision<?> originalDecision;
      @NotNull
      protected LatexAssimilationDecision<?> decision;

      public LatexAssimilationDecisionEvent(@NotNull LivingEntity entity, @NotNull LatexAssimilationDecision<?> originalDecision) {
         super(entity);
         this.originalDecision = originalDecision;
         this.decision = originalDecision;
      }

      @NotNull
      @Override
      public TransfurVariant<?> getTransfurVariant() {
         return this.decision.transfurVariant();
      }

      @Override
      public void setTransfurVariant(@NotNull TransfurVariant<?> transfurVariant) {
         this.decision = this.decision.withTransfurVariant(transfurVariant);
      }

      @Override
      public void appendTransfurListener(Consumer<IAbstractChangedEntity> listener) {
         this.decision = this.decision.appendTransfurListener(listener);
      }

      @NotNull
      @Override
      public TransfurCause getTransfurCause() {
         return this.decision.context().cause();
      }

      @Nullable
      @Override
      public LivingEntity getSourceEntity() {
         return this.decision.context().source() == null
            ? null
            : (LivingEntity)this.decision.context().source().map(IAbstractChangedEntity::getEntity, ILatexAssimilatedEntity::getEntity);
      }

      @NotNull
      public LatexAssimilationDecision<?> getOriginalDecision() {
         return this.originalDecision;
      }

      @NotNull
      public LatexAssimilationDecision<?> getDecision() {
         return this.decision;
      }

      public void setDecision(@NotNull LatexAssimilationDecision<?> decision) {
         Objects.requireNonNull(decision);
         this.decision = decision;
      }
   }

   public abstract static class LatexFusionDecisionEvent extends Event implements ICancellableEvent {
      @NotNull
      public final TransfurVariant<?> originalFusionVariant;
      @NotNull
      protected TransfurVariant<?> fusionVariant;

      protected LatexFusionDecisionEvent(@NotNull TransfurVariant<?> originalFusionVariant) {
         this.originalFusionVariant = originalFusionVariant;
         this.fusionVariant = originalFusionVariant;
      }

      @NotNull
      public abstract LivingEntity getSourceEntity();

      @NotNull
      public abstract LivingEntity getTargetEntity();

      @NotNull
      public TransfurVariant<?> getOriginalFusionVariant() {
         return this.originalFusionVariant;
      }

      @NotNull
      public TransfurVariant<?> getFusionVariant() {
         return this.fusionVariant;
      }

      public void setFusionVariant(@NotNull TransfurVariant<?> fusionVariant) {
         this.fusionVariant = fusionVariant;
      }
   }

   public abstract static class LatexFusionEvent extends Event implements ICancellableEvent {
      @NotNull
      public final IAbstractChangedEntity fusionEntity;
      @NotNull
      public final TransfurVariant<?> fusionVariant;

      protected LatexFusionEvent(@NotNull IAbstractChangedEntity fusionEntity, @NotNull TransfurVariant<?> fusionVariant) {
         this.fusionEntity = fusionEntity;
         this.fusionVariant = fusionVariant;
      }

      @NotNull
      public abstract LivingEntity getSourceEntity();

      @NotNull
      public abstract LivingEntity getTargetEntity();

      @NotNull
      public IAbstractChangedEntity getFusionEntity() {
         return this.fusionEntity;
      }

      @NotNull
      public TransfurVariant<?> getFusionVariant() {
         return this.fusionVariant;
      }
   }

   public abstract static class LatexFusionWithChangedEntityDecisionEvent extends TransfurEvents.LatexFusionDecisionEvent {
      @NotNull
      public final IAbstractChangedEntity targetEntity;

      protected LatexFusionWithChangedEntityDecisionEvent(@NotNull IAbstractChangedEntity targetEntity, @NotNull TransfurVariant<?> fusionVariant) {
         super(fusionVariant);
         this.targetEntity = targetEntity;
      }

      @NotNull
      @Override
      public LivingEntity getTargetEntity() {
         return this.targetEntity.getEntity();
      }

      @NotNull
      public IAbstractChangedEntity getAbstractedTargetEntity() {
         return this.targetEntity;
      }
   }

   public abstract static class LatexFusionWithChangedEntityEvent extends TransfurEvents.LatexFusionEvent {
      @NotNull
      public final IAbstractChangedEntity targetEntity;

      protected LatexFusionWithChangedEntityEvent(
         @NotNull IAbstractChangedEntity targetEntity, @NotNull IAbstractChangedEntity fusionEntity, @NotNull TransfurVariant<?> fusionVariant
      ) {
         super(fusionEntity, fusionVariant);
         this.targetEntity = targetEntity;
      }

      @NotNull
      @Override
      public LivingEntity getTargetEntity() {
         return this.targetEntity.getEntity();
      }

      @NotNull
      public IAbstractChangedEntity getAbstractedTargetEntity() {
         return this.targetEntity;
      }
   }

   public abstract static class LatexFusionWithMobDecisionEvent extends TransfurEvents.LatexFusionDecisionEvent {
      @NotNull
      public final LivingEntity targetEntity;

      protected LatexFusionWithMobDecisionEvent(@NotNull LivingEntity targetEntity, @NotNull TransfurVariant<?> fusionVariant) {
         super(fusionVariant);
         this.targetEntity = targetEntity;
      }

      @NotNull
      @Override
      public LivingEntity getTargetEntity() {
         return this.targetEntity;
      }
   }

   public abstract static class LatexFusionWithMobEvent extends TransfurEvents.LatexFusionEvent {
      @NotNull
      public final LivingEntity targetEntity;

      protected LatexFusionWithMobEvent(
         @NotNull LivingEntity targetEntity, @NotNull IAbstractChangedEntity fusionEntity, @NotNull TransfurVariant<?> fusionVariant
      ) {
         super(fusionEntity, fusionVariant);
         this.targetEntity = targetEntity;
      }

      @NotNull
      @Override
      public LivingEntity getTargetEntity() {
         return this.targetEntity;
      }
   }

   public static class NewlyAssimilatedEntityEvent extends Event implements ICancellableEvent {
      @NotNull
      public final ILatexAssimilatedEntity entity;

      public NewlyAssimilatedEntityEvent(@NotNull ILatexAssimilatedEntity entity) {
         this.entity = entity;
      }
   }

   public static class NewlyFusedEntityEvent extends Event implements ICancellableEvent {
      @NotNull
      public final IAbstractChangedEntity entity;

      public NewlyFusedEntityEvent(@NotNull IAbstractChangedEntity entity) {
         this.entity = entity;
      }
   }

   public static class NewlyTransfurredEntityEvent extends Event implements ICancellableEvent {
      @NotNull
      public final IAbstractChangedEntity entity;

      public NewlyTransfurredEntityEvent(@NotNull IAbstractChangedEntity entity) {
         this.entity = entity;
      }
   }

   public static class NonLatexAssimilationDecisionEvent extends TransfurEvents.AssimilationDecisionEvent {
      @NotNull
      public final NonLatexAssimilationDecision<?> originalDecision;
      @NotNull
      protected NonLatexAssimilationDecision<?> decision;

      public NonLatexAssimilationDecisionEvent(@NotNull LivingEntity entity, @NotNull NonLatexAssimilationDecision<?> originalDecision) {
         super(entity);
         this.originalDecision = originalDecision;
         this.decision = originalDecision;
      }

      @NotNull
      @Override
      public TransfurVariant<?> getTransfurVariant() {
         return this.decision.transfurVariant();
      }

      @Override
      public void setTransfurVariant(@NotNull TransfurVariant<?> transfurVariant) {
         this.decision = this.decision.withTransfurVariant(transfurVariant);
      }

      @Override
      public void appendTransfurListener(Consumer<IAbstractChangedEntity> listener) {
         this.decision = this.decision.appendTransfurListener(listener);
      }

      @NotNull
      @Override
      public TransfurCause getTransfurCause() {
         return this.decision.cause();
      }

      @Nullable
      @Override
      public LivingEntity getSourceEntity() {
         return this.decision.source() == null ? null : this.decision.source().getEntity();
      }

      @NotNull
      public NonLatexAssimilationDecision<?> getOriginalDecision() {
         return this.originalDecision;
      }

      @NotNull
      public NonLatexAssimilationDecision<?> getDecision() {
         return this.decision;
      }

      public void setDecision(@NotNull NonLatexAssimilationDecision<?> decision) {
         Objects.requireNonNull(decision);
         this.decision = decision;
      }
   }

   public static class PreProcessTransfurVariantInstanceEvent extends Event {
      @NotNull
      public final Player player;
      @NotNull
      public final TransfurVariant<?> transfurVariant;
      @Nullable
      public final TransfurContext transfurContext;
      @NotNull
      public final TransfurVariantInstance<?> transfurVariantInstance;
      public final float transfurProgress;
      public final boolean temporaryFromSuit;

      public PreProcessTransfurVariantInstanceEvent(
         @NotNull Player player,
         @NotNull TransfurVariant<?> variant,
         @Nullable TransfurContext context,
         @NotNull TransfurVariantInstance<?> instance,
         float progress,
         boolean temporaryFromSuit
      ) {
         this.player = player;
         this.transfurVariant = variant;
         this.transfurContext = context;
         this.transfurVariantInstance = instance;
         this.transfurProgress = progress;
         this.temporaryFromSuit = temporaryFromSuit;
      }

      @NotNull
      public Player getPlayer() {
         return this.player;
      }

      @NotNull
      public TransfurVariant<?> getTransfurVariant() {
         return this.transfurVariant;
      }

      @Nullable
      public TransfurContext getTransfurContext() {
         return this.transfurContext;
      }

      @NotNull
      public TransfurVariantInstance<?> getTransfurVariantInstance() {
         return this.transfurVariantInstance;
      }

      public float getTransfurProgress() {
         return this.transfurProgress;
      }

      public boolean isTemporaryFromSuit() {
         return this.temporaryFromSuit;
      }
   }

   public static class ReplaceEntityEvent extends Event {
      @NotNull
      public final LivingEntity entityToReplace;
      @NotNull
      public final TransfurVariant<?> transfurVariant;
      @Nullable
      public final LivingEntity originalCauseOfReplacement;
      @Nullable
      protected LivingEntity causeOfReplacement;
      @NotNull
      public final ChangedEntity replacementEntity;

      public ReplaceEntityEvent(
         @NotNull LivingEntity entityToReplace,
         @NotNull TransfurVariant<?> transfurVariant,
         @Nullable LivingEntity originalCauseOfReplacement,
         @NotNull ChangedEntity replacementEntity
      ) {
         this.entityToReplace = entityToReplace;
         this.transfurVariant = transfurVariant;
         this.originalCauseOfReplacement = originalCauseOfReplacement;
         this.causeOfReplacement = originalCauseOfReplacement;
         this.replacementEntity = replacementEntity;
      }

      @NotNull
      public LivingEntity getEntityToReplace() {
         return this.entityToReplace;
      }

      @NotNull
      public TransfurVariant<?> getTransfurVariant() {
         return this.transfurVariant;
      }

      @Nullable
      public LivingEntity getOriginalCauseOfReplacement() {
         return this.originalCauseOfReplacement;
      }

      @Nullable
      public LivingEntity getCauseOfReplacement() {
         return this.causeOfReplacement;
      }

      public void setCauseOfReplacement(@Nullable LivingEntity causeOfReplacement) {
         this.causeOfReplacement = causeOfReplacement;
      }

      @NotNull
      public ChangedEntity getReplacementEntity() {
         return this.replacementEntity;
      }
   }

   public static class TickPlayerTransfurProgressEvent extends Event implements ICancellableEvent {
      @NotNull
      public final Player player;
      public final float currentProgress;
      public final float originalDeltaProgress;
      protected float deltaProgress;

      public TickPlayerTransfurProgressEvent(@NotNull Player player, float currentProgress, float originalDeltaProgress) {
         this.player = player;
         this.currentProgress = currentProgress;
         this.originalDeltaProgress = originalDeltaProgress;
         this.deltaProgress = originalDeltaProgress;
      }

      @NotNull
      public Player getPlayer() {
         return this.player;
      }

      public float getCurrentProgress() {
         return this.currentProgress;
      }

      public float getOriginalDeltaProgress() {
         return this.originalDeltaProgress;
      }

      public void setDeltaProgress(float deltaProgress) {
         this.deltaProgress = deltaProgress;
      }

      public float getDeltaProgress() {
         return this.deltaProgress;
      }
   }

   public static class UntransfurPlayerByBlockEvent extends TransfurEvents.UntransfurPlayerEvent {
      @NotNull
      public final BlockState blockState;
      @NotNull
      public final BlockPos blockPosition;

      public UntransfurPlayerByBlockEvent(
         @NotNull BlockState blockState,
         @NotNull BlockPos blockPosition,
         @NotNull Player player,
         @NotNull TransfurVariantInstance<?> variantInstance,
         @Nullable TransfurVariant<?> originalNextVariant
      ) {
         super(player, variantInstance, originalNextVariant);
         this.blockState = blockState;
         this.blockPosition = blockPosition;
      }

      @NotNull
      public BlockState getBlockState() {
         return this.blockState;
      }

      @NotNull
      public BlockPos getBlockPosition() {
         return this.blockPosition;
      }
   }

   public static class UntransfurPlayerByCommandEvent extends TransfurEvents.UntransfurPlayerEvent {
      @NotNull
      public final CommandSourceStack source;

      public UntransfurPlayerByCommandEvent(
         @NotNull CommandSourceStack source,
         @NotNull Player player,
         @NotNull TransfurVariantInstance<?> variantInstance,
         @Nullable TransfurVariant<?> originalNextVariant
      ) {
         super(player, variantInstance, originalNextVariant);
         this.source = source;
      }

      @NotNull
      public CommandSourceStack getSource() {
         return this.source;
      }
   }

   public static class UntransfurPlayerByEntityEvent extends TransfurEvents.UntransfurPlayerEvent {
      @NotNull
      public final Entity sourceEntity;

      public UntransfurPlayerByEntityEvent(
         @NotNull Entity sourceEntity,
         @NotNull Player player,
         @NotNull TransfurVariantInstance<?> variantInstance,
         @Nullable TransfurVariant<?> originalNextVariant
      ) {
         super(player, variantInstance, originalNextVariant);
         this.sourceEntity = sourceEntity;
      }

      @NotNull
      public Entity getSourceEntity() {
         return this.sourceEntity;
      }
   }

   public static class UntransfurPlayerByItemEvent extends TransfurEvents.UntransfurPlayerByEntityEvent {
      @NotNull
      public final ItemStack usedItem;

      public UntransfurPlayerByItemEvent(
         @NotNull Entity sourceEntity,
         @NotNull ItemStack usedItem,
         @NotNull Player player,
         @NotNull TransfurVariantInstance<?> variantInstance,
         @Nullable TransfurVariant<?> originalNextVariant
      ) {
         super(sourceEntity, player, variantInstance, originalNextVariant);
         this.usedItem = usedItem;
      }

      @NotNull
      public ItemStack getUsedItem() {
         return this.usedItem;
      }
   }

   public abstract static class UntransfurPlayerEvent extends Event implements ICancellableEvent {
      @NotNull
      public final Player player;
      @NotNull
      public final TransfurVariantInstance<?> variantInstance;
      @Nullable
      public final TransfurVariant<?> originalNextVariant;
      @Nullable
      protected TransfurVariant<?> nextVariant;

      public UntransfurPlayerEvent(
         @NotNull Player player, @NotNull TransfurVariantInstance<?> variantInstance, @Nullable TransfurVariant<?> originalNextVariant
      ) {
         this.player = player;
         this.variantInstance = variantInstance;
         this.originalNextVariant = originalNextVariant;
         this.nextVariant = originalNextVariant;
      }

      @NotNull
      public Player getPlayer() {
         return this.player;
      }

      @NotNull
      public TransfurVariantInstance<?> getVariantInstance() {
         return this.variantInstance;
      }

      @Nullable
      public TransfurVariant<?> getOriginalNextVariant() {
         return this.originalNextVariant;
      }

      @Nullable
      public TransfurVariant<?> getNextVariant() {
         return this.nextVariant;
      }

      public void setNextVariant(@Nullable TransfurVariant<?> nextVariant) {
         this.nextVariant = nextVariant;
      }

      protected void finalizeEvent() {
         if (this.nextVariant == null) {
            ProcessTransfur.removePlayerTransfurVariant(this.player);
            ProcessTransfur.setPlayerTransfurProgress(this.player, 0.0F);
         } else {
            IAbstractChangedEntity.forPlayerWithVariant(this.player, this.variantInstance).replaceVariant(this.nextVariant);
         }
      }
   }
}

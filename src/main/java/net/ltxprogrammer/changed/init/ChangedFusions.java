package net.ltxprogrammer.changed.init;

import com.google.gson.JsonObject;
import com.mojang.datafixers.util.Either;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Stream;
import net.ltxprogrammer.changed.Changed;
import net.ltxprogrammer.changed.ability.IAbstractChangedEntity;
import net.ltxprogrammer.changed.ability.ILatexAssimilatedEntity;
import net.ltxprogrammer.changed.entity.TransfurContext;
import net.ltxprogrammer.changed.entity.ai.AssimilationBehavior;
import net.ltxprogrammer.changed.entity.variant.TransfurVariant;
import net.ltxprogrammer.changed.entity.variant.TransfurVariantInstance;
import net.ltxprogrammer.changed.process.ProcessTransfur;
import net.ltxprogrammer.changed.process.TransfurEvents;
import net.ltxprogrammer.changed.util.ResourceUtil;
import net.minecraft.Util;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimplePreparableReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;

public class ChangedFusions extends SimplePreparableReloadListener<List<ChangedFusions.FusionDefinition>> {
   public static final ChangedFusions INSTANCE = new ChangedFusions();
   private final List<ChangedFusions.FusionDefinition> fusionDefinitions = new ArrayList<>();

   public Stream<ChangedFusions.FusionDefinition> getFusionDefinitions() {
      return this.fusionDefinitions.stream();
   }

   public Stream<TransfurVariant<?>> getFusionsFor(TransfurVariant<?> variantA, TransfurVariant<?> variantB) {
      return this.getFusionDefinitions().filter(fusionDefinition -> fusionDefinition.matches(variantA, variantB)).map(ChangedFusions.FusionDefinition::fusion);
   }

   public Stream<TransfurVariant<?>> getFusionsFor(TransfurVariant<?> variant, Class<? extends LivingEntity> mob) {
      return this.getFusionDefinitions().filter(fusionDefinition -> fusionDefinition.matches(variant, mob)).map(ChangedFusions.FusionDefinition::fusion);
   }

   private void killOrDiscard(LivingEntity pvpLoser, IAbstractChangedEntity damageSource) {
      if (pvpLoser instanceof Player player) {
         ProcessTransfur.killPlayerByAbsorption(player, damageSource.getEntity());
      } else {
         pvpLoser.discard();
      }
   }

   private AssimilationBehavior getLatexFusionBehaviorForChangedEntity(
      TransfurVariant<?> fusionVariant, IAbstractChangedEntity assimVictim, IAbstractChangedEntity transfurSource
   ) {
      TransfurEvents.ChangedEntityFusionWithChangedEntityDecisionEvent event = new TransfurEvents.ChangedEntityFusionWithChangedEntityDecisionEvent(
         transfurSource, assimVictim, fusionVariant
      );
      if (Changed.postModEvent(event)) {
         return null;
      } else {
         TransfurVariant<?> newFusionVariant = event.getFusionVariant();
         return !transfurSource.isPlayer() && assimVictim.isPlayer()
            ? AssimilationBehavior.instant(
               assimVictim.getLevel(),
               () -> {
                  IAbstractChangedEntity oldAssimEntity = assimVictim.copyAbstraction();
                  assimVictim.replaceVariant(newFusionVariant);
                  if (!Changed.postModEvent(
                     new TransfurEvents.ChangedEntityFusionWithChangedEntityEvent(transfurSource, oldAssimEntity, assimVictim, newFusionVariant)
                  )) {
                     ProcessTransfur.onNewlyFused(assimVictim);
                  }

                  ChangedSounds.broadcastSound(assimVictim.getEntity(), ChangedSounds.LATEX_FUSE_ENTITY, 1.0F, 1.0F);
                  this.killOrDiscard(transfurSource.getEntity(), assimVictim);
                  ChangedAnimationEvents.broadcastTransfurAnimation(assimVictim.getEntity(), newFusionVariant, assimVictim.absorb());
                  return assimVictim;
               }
            )
            : AssimilationBehavior.instant(
               assimVictim.getLevel(),
               () -> {
                  IAbstractChangedEntity oldSourceEntity = transfurSource.copyAbstraction();
                  transfurSource.replaceVariant(newFusionVariant);
                  if (!Changed.postModEvent(
                     new TransfurEvents.ChangedEntityFusionWithChangedEntityEvent(oldSourceEntity, assimVictim, transfurSource, newFusionVariant)
                  )) {
                     ProcessTransfur.onNewlyFused(transfurSource);
                  }

                  ChangedSounds.broadcastSound(transfurSource.getEntity(), ChangedSounds.LATEX_FUSE_ENTITY, 1.0F, 1.0F);
                  this.killOrDiscard(assimVictim.getEntity(), transfurSource);
                  ChangedAnimationEvents.broadcastTransfurAnimation(transfurSource.getEntity(), newFusionVariant, transfurSource.absorb());
                  return transfurSource;
               }
            );
      }
   }

   private AssimilationBehavior getLatexFusionBehaviorForLatexEntity(
      TransfurVariant<?> fusionVariant, IAbstractChangedEntity assimVictim, ILatexAssimilatedEntity transfurSource
   ) {
      TransfurEvents.AssimilatedEntityFusionWithChangedEntityDecisionEvent event = new TransfurEvents.AssimilatedEntityFusionWithChangedEntityDecisionEvent(
         transfurSource, assimVictim, fusionVariant
      );
      if (Changed.postModEvent(event)) {
         return null;
      } else {
         TransfurVariant<?> newFusionVariant = event.getFusionVariant();
         return AssimilationBehavior.instant(
            assimVictim.getLevel(),
            () -> {
               IAbstractChangedEntity oldAssimEntity = assimVictim.copyAbstraction();
               assimVictim.replaceVariant(newFusionVariant);
               if (!Changed.postModEvent(
                  new TransfurEvents.AssimilatedEntityFusionWithChangedEntityEvent(transfurSource, oldAssimEntity, assimVictim, newFusionVariant)
               )) {
                  ProcessTransfur.onNewlyFused(assimVictim);
               }

               ChangedSounds.broadcastSound(assimVictim.getEntity(), ChangedSounds.LATEX_FUSE_ENTITY, 1.0F, 1.0F);
               this.killOrDiscard(transfurSource.getEntity(), assimVictim);
               ChangedAnimationEvents.broadcastTransfurAnimation(assimVictim.getEntity(), newFusionVariant, assimVictim.absorb());
               return assimVictim;
            }
         );
      }
   }

   private AssimilationBehavior getLatexFusionBehavior(
      TransfurVariant<?> fusionVariant, IAbstractChangedEntity assimVictim, Either<IAbstractChangedEntity, ILatexAssimilatedEntity> transfurSource
   ) {
      Level level = assimVictim.getEntity().level();
      if (transfurSource.left().isPresent()) {
         IAbstractChangedEntity sourceLatex = (IAbstractChangedEntity)transfurSource.left().get();
         TransfurVariantInstance<?> instance = sourceLatex.getTransfurVariantInstance();
         if (instance != null && instance.ageAsVariant > level.getGameRules().getInt(ChangedGameRules.RULE_FUSABILITY_DURATION_PLAYER)) {
            return null;
         }
      }

      TransfurVariantInstance<?> instance = assimVictim.getTransfurVariantInstance();
      if (instance != null && instance.ageAsVariant > level.getGameRules().getInt(ChangedGameRules.RULE_FUSABILITY_DURATION_PLAYER)) {
         return null;
      } else {
         return assimVictim.isPlayer()
               && !transfurSource.map(IAbstractChangedEntity::isPlayer, assimilatedEntity -> false)
               && !level.getGameRules().getBoolean(ChangedGameRules.RULE_NPC_WANT_FUSE_PLAYER)
            ? null
            : (AssimilationBehavior)transfurSource.map(
               changedEntity -> this.getLatexFusionBehaviorForChangedEntity(fusionVariant, assimVictim, changedEntity),
               assimilatedEntity -> this.getLatexFusionBehaviorForLatexEntity(fusionVariant, assimVictim, assimilatedEntity)
            );
      }
   }

   private AssimilationBehavior getMobFusionBehavior(
      TransfurVariant<?> fusionVariant, LivingEntity assimVictim, Either<IAbstractChangedEntity, ILatexAssimilatedEntity> transfurSource
   ) {
      Level level = assimVictim.level();
      if (transfurSource.left().isPresent()) {
         IAbstractChangedEntity sourceLatex = (IAbstractChangedEntity)transfurSource.left().get();
         TransfurVariantInstance<?> instance = sourceLatex.getTransfurVariantInstance();
         if (instance != null && instance.ageAsVariant > level.getGameRules().getInt(ChangedGameRules.RULE_FUSABILITY_DURATION_PLAYER)) {
            return null;
         } else {
            TransfurEvents.ChangedEntityFusionWithMobDecisionEvent event = new TransfurEvents.ChangedEntityFusionWithMobDecisionEvent(
               sourceLatex, assimVictim, fusionVariant
            );
            if (Changed.postModEvent(event)) {
               return null;
            } else {
               TransfurVariant<?> newFusionVariant = event.getFusionVariant();
               return AssimilationBehavior.instant(assimVictim.level(), () -> {
                  IAbstractChangedEntity oldSourceEntity = sourceLatex.copyAbstraction();
                  sourceLatex.replaceVariant(newFusionVariant);
                  if (!Changed.postModEvent(new TransfurEvents.ChangedEntityFusionWithMobEvent(oldSourceEntity, assimVictim, sourceLatex, newFusionVariant))) {
                     ProcessTransfur.onNewlyFused(sourceLatex);
                  }

                  ChangedSounds.broadcastSound(sourceLatex.getEntity(), ChangedSounds.LATEX_FUSE_ENTITY, 1.0F, 1.0F);
                  this.killOrDiscard(assimVictim, sourceLatex);
                  ChangedAnimationEvents.broadcastTransfurAnimation(sourceLatex.getEntity(), newFusionVariant, sourceLatex.absorb());
                  return sourceLatex;
               });
            }
         }
      } else {
         ILatexAssimilatedEntity sourceLatex = (ILatexAssimilatedEntity)transfurSource.right().get();
         TransfurEvents.AssimilatedEntityFusionWithMobDecisionEvent event = new TransfurEvents.AssimilatedEntityFusionWithMobDecisionEvent(
            sourceLatex, assimVictim, fusionVariant
         );
         if (Changed.postModEvent(event)) {
            return null;
         } else {
            TransfurVariant<?> newFusionVariant = event.getFusionVariant();
            return AssimilationBehavior.instant(assimVictim.level(), () -> {
               IAbstractChangedEntity newEntity = newFusionVariant.replaceEntity(assimVictim, sourceLatex.getEntity());
               if (!Changed.postModEvent(new TransfurEvents.AssimilatedEntityFusionWithMobEvent(sourceLatex, assimVictim, newEntity, newFusionVariant))) {
                  ProcessTransfur.onNewlyFused(newEntity);
               }

               ChangedSounds.broadcastSound(sourceLatex.getEntity(), ChangedSounds.LATEX_FUSE_ENTITY, 1.0F, 1.0F);
               this.killOrDiscard(sourceLatex.getEntity(), newEntity);
               ChangedAnimationEvents.broadcastTransfurAnimation(newEntity.getEntity(), newFusionVariant, sourceLatex.absorb());
               return newEntity;
            });
         }
      }
   }

   public AssimilationBehavior getFusionBehavior(LivingEntity assimVictim, TransfurContext transfurContext) {
      if (transfurContext.source() == null) {
         return null;
      } else {
         LivingEntity sourceEntity = (LivingEntity)transfurContext.source().map(IAbstractChangedEntity::getEntity, ILatexAssimilatedEntity::getEntity);
         IAbstractChangedEntity assimVictimVariant = IAbstractChangedEntity.forEither(assimVictim);
         if (transfurContext.source().left().isPresent() && assimVictimVariant != null) {
            Optional<TransfurVariant<?>> latexFusion = Util.getRandomSafe(
               this.getFusionsFor(((IAbstractChangedEntity)transfurContext.source().left().get()).getSelfVariant(), assimVictimVariant.getSelfVariant())
                  .toList(),
               sourceEntity.getRandom()
            );
            if (latexFusion.isPresent()) {
               return this.getLatexFusionBehavior(latexFusion.get(), assimVictimVariant, transfurContext.source());
            }
         }

         if (transfurContext.source().left().isPresent()) {
            Optional<TransfurVariant<?>> latexFusion = Util.getRandomSafe(
               this.getFusionsFor(
                     ((IAbstractChangedEntity)transfurContext.source().left().get()).getSelfVariant(), (Class<? extends LivingEntity>)assimVictim.getClass()
                  )
                  .toList(),
               sourceEntity.getRandom()
            );
            if (latexFusion.isPresent()) {
               return this.getMobFusionBehavior(latexFusion.get(), assimVictim, transfurContext.source());
            }
         }

         if (transfurContext.source().right().isPresent() && assimVictimVariant != null) {
            Optional<TransfurVariant<?>> latexFusion = Util.getRandomSafe(
               this.getFusionsFor(assimVictimVariant.getSelfVariant(), (Class<? extends LivingEntity>)sourceEntity.getClass()).toList(),
               sourceEntity.getRandom()
            );
            if (latexFusion.isPresent()) {
               return this.getMobFusionBehavior(latexFusion.get(), assimVictim, transfurContext.source());
            }
         }

         return null;
      }
   }

   private ChangedFusions.FusionDefinition processJSONFile(ResourceLocation name, JsonObject root) throws ClassNotFoundException {
      ChangedFusions.FusionDefinition.Builder builder = new ChangedFusions.FusionDefinition.Builder();
      if (root.has("fusion")) {
         builder.withFusion(ResourceLocation.parse(root.get("fusion").getAsString()));
      }

      if (root.has("variant")) {
         builder.withVariant(ResourceLocation.parse(root.get("variant").getAsString()));
      }

      if (root.has("otherVariant")) {
         builder.withVariant(ResourceLocation.parse(root.get("otherVariant").getAsString()));
      }

      if (root.has("mob")) {
         builder.withMob(root.get("mob").getAsString());
      }

      return builder.build(name);
   }

   @NotNull
   protected List<ChangedFusions.FusionDefinition> prepare(@NotNull ResourceManager resourceManager, @NotNull ProfilerFiller profiler) {
      return ResourceUtil.processJSONResources(
         new ArrayList<>(),
         resourceManager,
         "latex_fusions",
         (list, filename, id, json) -> list.add(this.processJSONFile(id, json)),
         (exception, filename) -> Changed.LOGGER.error("Failed to load latex fusions from \"{}\" : {}", filename, exception)
      );
   }

   protected void apply(@NotNull List<ChangedFusions.FusionDefinition> output, @NotNull ResourceManager resources, @NotNull ProfilerFiller profiler) {
      this.fusionDefinitions.clear();
      this.fusionDefinitions.addAll(output);
   }

   public static record FusionDefinition(
      ResourceLocation name, TransfurVariant<?> fusion, TransfurVariant<?> variant, Either<TransfurVariant<?>, Class<? extends LivingEntity>> other
   ) {
      public boolean matches(TransfurVariant<?> variantA, TransfurVariant<?> variantB) {
         return this.other
            .left()
            .filter(transfurVariant -> variantA == this.variant && variantB == transfurVariant || variantA == transfurVariant && variantB == this.variant)
            .isPresent();
      }

      public boolean matches(TransfurVariant<?> variant, Class<? extends LivingEntity> mob) {
         return this.other.right().filter(mobClass -> variant == this.variant && mob == mobClass).isPresent();
      }

      public static class Builder {
         private TransfurVariant<?> fusion = null;
         private TransfurVariant<?> variant = null;
         private TransfurVariant<?> otherVariant = null;
         private Class<? extends LivingEntity> mob = null;

         public ChangedFusions.FusionDefinition.Builder withFusion(ResourceLocation id) {
            this.fusion = ChangedRegistry.TRANSFUR_VARIANT.getValue(id);
            return this;
         }

         public ChangedFusions.FusionDefinition.Builder withVariant(ResourceLocation id) {
            if (this.variant == null) {
               this.variant = ChangedRegistry.TRANSFUR_VARIANT.getValue(id);
            } else {
               this.otherVariant = ChangedRegistry.TRANSFUR_VARIANT.getValue(id);
            }

            return this;
         }

         public ChangedFusions.FusionDefinition.Builder withMob(String className) throws ClassNotFoundException {
            this.mob = (Class<? extends LivingEntity>)Class.forName(className);
            return this;
         }

         public ChangedFusions.FusionDefinition build(ResourceLocation name) {
            Objects.requireNonNull(this.fusion);
            Objects.requireNonNull(this.variant);
            if (this.otherVariant == null && this.mob == null) {
               throw new NullPointerException();
            } else {
               return new ChangedFusions.FusionDefinition(
                  name, this.fusion, this.variant, this.otherVariant != null ? Either.left(this.otherVariant) : Either.right(this.mob)
               );
            }
         }
      }
   }
}

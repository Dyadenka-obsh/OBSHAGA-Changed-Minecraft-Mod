package net.ltxprogrammer.changed.client.animations;

import com.mojang.datafixers.util.Pair;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Optional;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import net.ltxprogrammer.changed.client.ClientLivingEntityExtender;
import net.ltxprogrammer.changed.client.renderer.model.AdvancedHumanoidModel;
import net.ltxprogrammer.changed.entity.ChangedEntity;
import net.ltxprogrammer.changed.entity.animation.AnimationCategory;
import net.ltxprogrammer.changed.util.EntityUtil;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.world.entity.LivingEntity;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class AnimationContainer {
   private final LivingEntity entity;
   private final Map<AnimationCategory, AnimationInstance> animations = new HashMap<>();
   private final Map<EntityModel<?>, Map<ModelPartIdentifier, PartPose>> baselines = new HashMap<>();
   private static final Map<EntityModel<?>, Pair<LivingEntity, Map<ModelPartIdentifier, PartPose>>> LAST_USED_BASELINE = new HashMap<>();

   protected AnimationContainer(LivingEntity entity) {
      this.entity = entity;
   }

   public static Optional<AnimationContainer> getForEntity(LivingEntity livingEntity) {
      return ((ClientLivingEntityExtender)EntityUtil.maybeGetUnderlying(livingEntity)).getAnimations();
   }

   @NotNull
   public static AnimationContainer getForEntityOrCreate(LivingEntity livingEntity) {
      return ((ClientLivingEntityExtender)EntityUtil.maybeGetUnderlying(livingEntity)).getAnimationsOrCreate(() -> new AnimationContainer(livingEntity));
   }

   public Stream<AnimationInstance> getOrderedAnimations() {
      return this.animations.values().stream();
   }

   public void addAnimation(AnimationCategory category, AnimationInstance animationInstance) {
      this.clearAnimation(category);
      this.animations.put(category, animationInstance);
   }

   @Nullable
   public AnimationInstance getAnimation(AnimationCategory category) {
      return this.animations.get(category);
   }

   public Optional<AnimationInstance> getAnimationSafe(AnimationCategory category) {
      return Optional.ofNullable(this.getAnimation(category));
   }

   @Nullable
   public AnimationInstance getAnimation(AnimationCategory category, Supplier<AnimationDefinition> definition) {
      AnimationInstance instance = this.animations.get(category);
      if (instance == null) {
         return null;
      } else {
         return instance.getDefinition() != definition.get() ? null : instance;
      }
   }

   public Optional<AnimationInstance> getAnimationSafe(AnimationCategory category, Supplier<AnimationDefinition> definition) {
      return Optional.ofNullable(this.getAnimation(category, definition));
   }

   public void clearAnimation(AnimationCategory category) {
      if (this.animations.containsKey(category)) {
         this.animations.get(category).clear();
         this.animations.remove(category);
      }
   }

   public void clearAnimation(AnimationCategory category, Supplier<AnimationDefinition> definition) {
      if (this.animations.containsKey(category)) {
         if (this.animations.get(category).getDefinition() == definition.get()) {
            this.animations.get(category).clear();
            this.animations.remove(category);
         }
      }
   }

   public void tick() {
      this.animations
         .entrySet()
         .stream()
         .filter(entry -> entry.getValue().isDone())
         .collect(Collectors.toSet())
         .forEach(completed -> this.clearAnimation(completed.getKey()));
      this.animations.values().forEach(AnimationInstance::tickTime);
      new HashSet<>(this.baselines.entrySet()).forEach(entry -> {
         if (entry.getValue().isEmpty()) {
            this.baselines.remove(entry.getKey());
         }
      });
   }

   public boolean isEmpty() {
      return this.animations.isEmpty() && (this.baselines.isEmpty() || this.baselines.values().stream().allMatch(Map::isEmpty));
   }

   private Map<ModelPartIdentifier, PartPose> getBaselineFor(EntityModel<?> entityModel) {
      return this.baselines.computeIfAbsent(entityModel, model -> new HashMap<>());
   }

   private Map<ModelPartIdentifier, PartPose> captureBaseline(EntityModel<?> entityModel, LivingEntity renderEntity) {
      Map<ModelPartIdentifier, PartPose> baseline = this.getBaselineFor(entityModel);
      if (entityModel instanceof AdvancedHumanoidModel<?> advancedModel && renderEntity instanceof ChangedEntity entity) {
         this.animations
            .values()
            .stream()
            .flatMap(animationInstance -> animationInstance.animation.channels.keySet().stream())
            .forEach(
               modelPartIdentifier -> modelPartIdentifier.getModelPartSafe(advancedModel, entity)
                     .map(ModelPart::storePose)
                     .ifPresent(pose -> baseline.put(modelPartIdentifier, pose))
            );
         return baseline;
      }

      if (entityModel instanceof HumanoidModel<?> humanoidModel) {
         this.animations
            .values()
            .stream()
            .flatMap(animationInstance -> animationInstance.animation.channels.keySet().stream())
            .forEach(
               modelPartIdentifier -> modelPartIdentifier.getModelPartSafe(humanoidModel)
                     .map(ModelPart::storePose)
                     .ifPresent(pose -> baseline.put(modelPartIdentifier, pose))
            );
      }

      return baseline;
   }

   public <T extends LivingEntity> void animateModel(EntityModel<T> entityModel, T renderEntity, float partialTicks) {
      Map<ModelPartIdentifier, PartPose> baseline = this.captureBaseline(entityModel, renderEntity);
      this.getOrderedAnimations().forEach(animationInstance -> animationInstance.animate(entityModel, renderEntity, baseline, partialTicks));
      LAST_USED_BASELINE.put(entityModel, Pair.of(renderEntity, baseline));
   }

   public static <T extends LivingEntity> void resetModel(EntityModel<T> entityModel) {
      if (LAST_USED_BASELINE.containsKey(entityModel)) {
         Map<ModelPartIdentifier, PartPose> baseline;
         label17: {
            Pair<LivingEntity, Map<ModelPartIdentifier, PartPose>> pair = LAST_USED_BASELINE.get(entityModel);
            baseline = (Map<ModelPartIdentifier, PartPose>)pair.getSecond();
            if (entityModel instanceof AdvancedHumanoidModel<?> advancedModel && pair.getFirst() instanceof ChangedEntity entity) {
               baseline.forEach(
                  (modelPartIdentifier, pose) -> modelPartIdentifier.getModelPartSafe(advancedModel, entity).ifPresent(modelPart -> modelPart.loadPose(pose))
               );
               break label17;
            }

            if (entityModel instanceof HumanoidModel<?> humanoidModel) {
               baseline.forEach(
                  (modelPartIdentifier, pose) -> modelPartIdentifier.getModelPartSafe(humanoidModel).ifPresent(modelPart -> modelPart.loadPose(pose))
               );
            }
         }

         baseline.clear();
         LAST_USED_BASELINE.remove(entityModel);
      }
   }
}

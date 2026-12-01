package net.ltxprogrammer.changed.client.animations;

import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicReference;
import javax.annotation.Nullable;
import net.ltxprogrammer.changed.client.renderer.model.AdvancedHumanoidModel;
import net.ltxprogrammer.changed.client.tfanimations.TransfurAnimator;
import net.ltxprogrammer.changed.entity.ChangedEntity;
import net.ltxprogrammer.changed.entity.animation.AnimationCategory;
import net.ltxprogrammer.changed.entity.animation.AnimationParameters;
import net.ltxprogrammer.changed.entity.animation.NoParameters;
import net.ltxprogrammer.changed.util.Transition;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

public class AnimationInstance {
   protected final AnimationDefinition animation;
   private final Map<LivingEntity, AnimationInstance> entities = new HashMap<>(0);
   private float time = 0.0F;
   private float timeO = 0.0F;
   @NotNull
   private final LivingEntity hostEntity;
   @NotNull
   private final AnimationParameters parameters;
   @Nullable
   private final LivingEntity parentEntity;

   public AnimationInstance(AnimationDefinition animation, @NotNull LivingEntity hostEntity, @Nullable AnimationParameters parameters) {
      this.animation = animation;
      this.hostEntity = hostEntity;
      this.parameters = (AnimationParameters)(parameters == null ? NoParameters.INSTANCE : parameters);
      this.parentEntity = null;
   }

   private AnimationInstance(
      AnimationDefinition animation, @NotNull LivingEntity hostEntity, @Nullable AnimationParameters parameters, @Nullable LivingEntity parentEntity
   ) {
      this.animation = animation;
      this.hostEntity = hostEntity;
      this.parameters = (AnimationParameters)(parameters == null ? NoParameters.INSTANCE : parameters);
      this.parentEntity = parentEntity;
   }

   public void addEntity(@Nullable LivingEntity livingEntity) {
      if (livingEntity != null) {
         if (!this.entities.containsKey(livingEntity)) {
            if (this.animation.entityProps.size() > this.entities.size()) {
               ResourceLocation id = (ResourceLocation)this.animation.entityProps.get(this.entities.size());
               AnimationInstance instance = new AnimationInstance(AnimationDefinitions.getAnimation(id), livingEntity, null, this.hostEntity);
               this.entities.put(livingEntity, instance);
               AnimationContainer.getForEntityOrCreate(livingEntity).addAnimation(AnimationCategory.PROP, instance);
            }
         }
      }
   }

   public void addItem(ItemStack item) {
   }

   private void animateLimb(List<AnimationChannel> channelList, ModelPart part, PartPose base, float time, float transition) {
      if (part != null) {
         channelList.forEach(channel -> {
            if (!channel.isDone(time)) {
               channel.animate(this.animation, part, time);
               if (channel.getTarget() == AnimationChannel.Target.POSITION) {
                  part.x = part.x + base.x;
                  part.y = part.y + base.y;
                  part.z = part.z + base.z;
               }
            }
         });
         part.loadPose(TransfurAnimator.lerpPartPose(part.storePose(), base, transition));
      }
   }

   private PartPose animateLimb(List<AnimationChannel> channelList, PartPose part, PartPose base, float time, float transition) {
      AtomicReference<PartPose> partPoseRef = new AtomicReference<>(part);
      channelList.forEach(
         channel -> {
            if (!channel.isDone(time)) {
               PartPose preStore = channel.animate(this.animation, partPoseRef.get(), time);
               if (channel.getTarget() == AnimationChannel.Target.POSITION) {
                  partPoseRef.set(
                     PartPose.offsetAndRotation(
                        preStore.x + base.x,
                        preStore.y + base.y,
                        preStore.z + base.z,
                        preStore.xRot,
                        preStore.yRot,
                        preStore.zRot
                     )
                  );
               } else {
                  partPoseRef.set(preStore);
               }
            }
         }
      );
      return TransfurAnimator.lerpPartPose(partPoseRef.getAcquire(), base, transition);
   }

   public float computeTransition(float partialTicks) {
      float time = Mth.lerp(partialTicks, this.timeO, this.time);
      float in = Mth.clamp(Mth.map(time, 0.0F, this.animation.transitionDuration, 1.0F, 0.0F), 0.0F, 1.0F);
      float out = Mth.clamp(Mth.map(time, this.animation.length - this.animation.transitionDuration, this.animation.length, 0.0F, 1.0F), 0.0F, 1.0F);
      return this.parameters.shouldLoop(this.hostEntity, this.time)
         ? Transition.easeInOutSine(Mth.clamp(in, 0.0F, 1.0F))
         : Transition.easeInOutSine(Mth.clamp(in + out, 0.0F, 1.0F));
   }

   public float computeTime(float partialTicks) {
      return this.parameters.shouldLoop(this.hostEntity, this.time)
         ? Mth.positiveModulo(Mth.lerp(partialTicks, this.timeO, this.time), this.animation.length)
         : Mth.lerp(partialTicks, this.timeO, this.time);
   }

   @Nullable
   public LivingEntity getParentEntity() {
      return this.parentEntity;
   }

   protected void animate(HumanoidModel<?> model, Map<ModelPartIdentifier, PartPose> baseline, float partialTicks) {
      float time = this.computeTime(partialTicks);
      float transition = this.computeTransition(partialTicks);
      this.animation
         .channels
         .keySet()
         .stream()
         .filter(ModelPartIdentifier::isVanillaPart)
         .forEach(
            limb -> this.animateLimb((List<AnimationChannel>)this.animation.channels.get(limb), limb.getModelPart(model), baseline.get(limb), time, transition)
         );
   }

   protected void animate(AdvancedHumanoidModel<?> model, ChangedEntity entity, Map<ModelPartIdentifier, PartPose> baseline, float partialTicks) {
      float time = this.computeTime(partialTicks);
      float transition = this.computeTransition(partialTicks);
      this.animation
         .channels
         .forEach(
            (limb, either) -> this.animateLimb(
                  (List<AnimationChannel>)this.animation.channels.get(limb), limb.getModelPart(model, entity), baseline.get(limb), time, transition
               )
         );
   }

   protected void animate(EntityModel<?> model, LivingEntity renderEntity, Map<ModelPartIdentifier, PartPose> baseline, float partialTicks) {
      if (model instanceof AdvancedHumanoidModel<?> advancedHumanoid && renderEntity instanceof ChangedEntity changedEntity) {
         this.animate(advancedHumanoid, changedEntity, baseline, partialTicks);
         return;
      }

      if (model instanceof HumanoidModel<?> humanoid) {
         this.animate(humanoid, baseline, partialTicks);
      }
   }

   public PartPose animatePartAs(Limb limb, PartPose modelPart, float partialTicks) {
      float time = this.computeTime(partialTicks);
      float transition = this.computeTransition(partialTicks);
      List<AnimationChannel> channels = (List<AnimationChannel>)this.animation.channels.get(ModelPartIdentifier.forLimb(limb));
      return channels == null ? modelPart : this.animateLimb(channels, modelPart, modelPart, time, transition);
   }

   public PartPose animatePartAs(ModelPartIdentifier limb, PartPose modelPart, float partialTicks) {
      float time = this.computeTime(partialTicks);
      float transition = this.computeTransition(partialTicks);
      List<AnimationChannel> channels = (List<AnimationChannel>)this.animation.channels.get(limb);
      return channels == null ? modelPart : this.animateLimb(channels, modelPart, modelPart, time, transition);
   }

   private void playSounds(float timeO, float time) {
      this.animation.soundEffects.forEach(soundEffect -> soundEffect.playIfInRange(this.hostEntity, timeO, time));
   }

   public void setTime(float time) {
      this.playSounds(this.timeO, time);
      this.time = time;
      this.timeO = time;
   }

   public void tickTime() {
      this.timeO = this.time;
      this.time = this.time + 0.05F * this.parameters.getPlaybackSpeed(this.hostEntity, this.time);
      this.playSounds(this.timeO, this.time);
   }

   public boolean isDone() {
      if (this.parameters.shouldEndAnimation(this.hostEntity, this.time)) {
         return true;
      } else {
         return this.parameters.shouldLoop(this.hostEntity, this.time)
            ? false
            : this.animation.channels.values().stream().flatMap(Collection::stream).allMatch(channel -> channel.isDone(this.time))
               && this.entities
                  .keySet()
                  .stream()
                  .map(AnimationContainer::getForEntity)
                  .filter(Optional::isPresent)
                  .map(Optional::get)
                  .map(container -> container.getAnimationSafe(AnimationCategory.PROP))
                  .filter(Optional::isPresent)
                  .map(Optional::get)
                  .allMatch(AnimationInstance::isDone);
      }
   }

   public void clear() {
      this.entities
         .forEach((entity, instance) -> AnimationContainer.getForEntity(entity).ifPresent(container -> container.clearAnimation(AnimationCategory.PROP)));
   }

   public AnimationDefinition getDefinition() {
      return this.animation;
   }
}

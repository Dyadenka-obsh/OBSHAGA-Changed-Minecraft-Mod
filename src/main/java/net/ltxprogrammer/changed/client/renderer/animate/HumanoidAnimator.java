package net.ltxprogrammer.changed.client.renderer.animate;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiPredicate;
import java.util.function.Consumer;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import net.ltxprogrammer.changed.Changed;
import net.ltxprogrammer.changed.ability.AbstractAbility;
import net.ltxprogrammer.changed.ability.GrabEntityAbilityInstance;
import net.ltxprogrammer.changed.client.CameraExtender;
import net.ltxprogrammer.changed.client.renderer.AdvancedHumanoidRenderer;
import net.ltxprogrammer.changed.client.renderer.model.AdvancedHumanoidModel;
import net.ltxprogrammer.changed.entity.ChangedEntity;
import net.ltxprogrammer.changed.init.ChangedAbilities;
import net.ltxprogrammer.changed.item.SpecializedAnimations;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.HumanoidModel.ArmPose;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.Event;
import org.jetbrains.annotations.NotNull;

public class HumanoidAnimator<T extends ChangedEntity, M extends AdvancedHumanoidModel<T>> {
   public final M entityModel;
   public float hipOffset = -2.0F;
   public float torsoWidth = 5.0F;
   public float forwardOffset = 0.0F;
   public float torsoLength = 12.0F;
   public float armLength = 12.0F;
   public float legLength = 12.0F;
   public float legSpacing = 0.0F;
   private final Map<Integer, Runnable> setupHandsRunnable = new HashMap<>();
   private final EnumMap<HumanoidAnimator.AnimateStage, List<HumanoidAnimator.Animator<T, M>>> animators;
   private final EnumMap<HumanoidAnimator.AnimateStage, List<HumanoidAnimator.CameraAnimator<T, M>>> cameraAnimators;
   public ArmPose leftArmPose = ArmPose.EMPTY;
   public ArmPose rightArmPose = ArmPose.EMPTY;
   public boolean crouching;
   public float swimAmount = 0.0F;
   public float flyAmount = 0.0F;
   public float fallFlyingAmount = 0.0F;
   public AdvancedHumanoidModel.GrabState grabState = AdvancedHumanoidModel.GrabState.EMPTY;
   public float partialTicks = 0.0F;
   public float ageLerp = 0.0F;
   public float reachOut = 0.0F;

   public float calculateTorsoPositionY() {
      return this.hipOffset + (12.0F - this.legLength) + (12.0F - this.torsoLength);
   }

   public float calculateLegPositionY() {
      return this.hipOffset + (12.0F - this.legLength) + 12.0F;
   }

   public void resetVariables() {
      this.entityModel.attackTime = 0.0F;
      this.entityModel.riding = false;
      this.entityModel.young = false;
      this.crouching = false;
      this.flyAmount = 0.0F;
      this.fallFlyingAmount = 0.0F;
      this.swimAmount = 0.0F;
      this.partialTicks = 0.0F;
      this.ageLerp = 0.0F;
      this.reachOut = 0.0F;
      this.grabState = AdvancedHumanoidModel.GrabState.EMPTY;
   }

   protected float distanceTo(@NotNull T entity, @NotNull Entity other, float partialTicks) {
      Vec3 entityPos = entity.getPosition(partialTicks);
      Vec3 otherPos = other.getPosition(partialTicks);
      float f = (float)(entityPos.x - otherPos.x);
      float f1 = (float)(entityPos.y - otherPos.y);
      float f2 = (float)(entityPos.z - otherPos.z);
      return Mth.sqrt(f * f + f1 * f1 + f2 * f2);
   }

   public void setupVariables(T entity, float partialTicks) {
      this.entityModel.attackTime = entity.getAttackAnim(partialTicks);
      this.entityModel.riding = this.entityModel.shouldModelSit(entity);
      this.entityModel.young = entity.isBaby();
      this.partialTicks = partialTicks;
      LivingEntity target = entity.getTarget();
      this.reachOut = target != null ? Mth.clamp(Mth.inverseLerp(this.distanceTo(entity, target, partialTicks), 5.0F, 2.0F), 0.0F, 1.0F) : 0.0F;
      if (!entity.getItemBySlot(EquipmentSlot.MAINHAND).isEmpty() || !entity.getItemBySlot(EquipmentSlot.OFFHAND).isEmpty()) {
         this.reachOut = 0.0F;
      }

      float ageAdjusted = ((float)entity.tickCount + partialTicks) * 0.33333334F * 0.25F * 0.15F;
      float ageSin = Mth.sin(ageAdjusted * (float) Math.PI * 0.5F);
      float ageCos = Mth.cos(ageAdjusted * (float) Math.PI * 0.5F);
      this.ageLerp = Mth.lerp(
         1.0F - Mth.abs(Mth.positiveModulo(ageAdjusted, 2.0F) - 1.0F), ageSin * ageSin * ageSin * ageSin, 1.0F - ageCos * ageCos * ageCos * ageCos
      );
      float fallFlyingTicks = (float)entity.getFallFlyingTicks();
      this.fallFlyingAmount = Mth.clamp(fallFlyingTicks * fallFlyingTicks / 100.0F, 0.0F, 1.0F);
      this.swimAmount = entity.getSwimAmount(partialTicks);
      this.flyAmount = entity.getFlyAmount(partialTicks);
      this.crouching = entity.isCrouching();
      ArmPose humanoidmodel$armpose = AdvancedHumanoidRenderer.getArmPose(entity, InteractionHand.MAIN_HAND);
      ArmPose humanoidmodel$armpose1 = AdvancedHumanoidRenderer.getArmPose(entity, InteractionHand.OFF_HAND);
      if (humanoidmodel$armpose.isTwoHanded()) {
         humanoidmodel$armpose1 = entity.getOffhandItem().isEmpty() ? ArmPose.EMPTY : ArmPose.ITEM;
      }

      if (entity.getMainArm() == HumanoidArm.RIGHT) {
         this.rightArmPose = humanoidmodel$armpose;
         this.leftArmPose = humanoidmodel$armpose1;
      } else {
         this.rightArmPose = humanoidmodel$armpose1;
         this.leftArmPose = humanoidmodel$armpose;
      }

      this.grabState = AdvancedHumanoidModel.GrabState.EMPTY;
      entity.ifAbilityInstance((AbstractAbility<GrabEntityAbilityInstance>)ChangedAbilities.GRAB_ENTITY_ABILITY.get(), instance -> {
         if (instance.shouldAnimateArms()) {
            this.grabState = AdvancedHumanoidModel.GrabState.HOLD;
         } else if (instance.getController().getHoldTicks() > 0 && instance.grabbedEntity == null) {
            this.grabState = AdvancedHumanoidModel.GrabState.REACH;
         }
      });
   }

   public HumanoidAnimator(M entityModel) {
      this.entityModel = entityModel;
      this.animators = new EnumMap<>(HumanoidAnimator.AnimateStage.class);
      this.cameraAnimators = new EnumMap<>(HumanoidAnimator.AnimateStage.class);
      Arrays.stream(HumanoidAnimator.AnimateStage.values()).forEach(stage -> this.animators.put(stage, new ArrayList<>()));
      Arrays.stream(HumanoidAnimator.AnimateStage.values()).forEach(stage -> this.cameraAnimators.put(stage, new ArrayList<>()));
      Changed.postModEvent(new HumanoidAnimator.GatherAnimatorsEvent<>(this));
   }

   public void applyPropertyModelLimbs(HumanoidModel<?> propertyModel) {
      for (HumanoidAnimator.Animator<T, M> anim : this.animators.get(HumanoidAnimator.AnimateStage.INIT)) {
         anim.copyFrom(propertyModel);
      }
   }

   public void applyPropertyModel(HumanoidModel<?> propertyModel) {
      this.leftArmPose = propertyModel.leftArmPose;
      this.rightArmPose = propertyModel.rightArmPose;
      this.crouching = propertyModel.crouching;
      this.swimAmount = propertyModel.swimAmount;
      this.entityModel.attackTime = propertyModel.attackTime;
      this.entityModel.riding = propertyModel.riding;
      this.entityModel.young = propertyModel.young;
      this.applyPropertyModelLimbs(propertyModel);
   }

   public void writePropertyModelHumanoid(HumanoidModel<?> propertyModel) {
      propertyModel.leftArmPose = this.leftArmPose;
      propertyModel.rightArmPose = this.rightArmPose;
      propertyModel.crouching = this.crouching;
      propertyModel.swimAmount = this.swimAmount;
      propertyModel.attackTime = this.entityModel.attackTime;
      propertyModel.riding = this.entityModel.riding;
      propertyModel.young = this.entityModel.young;

      for (HumanoidAnimator.Animator<T, M> anim : this.animators.get(HumanoidAnimator.AnimateStage.INIT)) {
         anim.copyTo(propertyModel);
      }

      propertyModel.leftLeg.setInitialPose(propertyModel.leftLeg.storePose());
      propertyModel.rightLeg.setInitialPose(propertyModel.rightLeg.storePose());
      propertyModel.leftArm.setInitialPose(propertyModel.leftArm.storePose());
      propertyModel.rightArm.setInitialPose(propertyModel.rightArm.storePose());
      propertyModel.body.setInitialPose(propertyModel.body.storePose());
      propertyModel.head.setInitialPose(propertyModel.head.storePose());
      propertyModel.hat.setInitialPose(propertyModel.hat.storePose());
   }

   public void writePropertyModel(PlayerModel<?> propertyModel) {
      this.writePropertyModelHumanoid(propertyModel);
      propertyModel.leftSleeve.copyFrom(propertyModel.leftArm);
      propertyModel.rightPants.copyFrom(propertyModel.rightLeg);
      propertyModel.leftPants.copyFrom(propertyModel.leftLeg);
      propertyModel.jacket.copyFrom(propertyModel.body);
      propertyModel.jacket.visible = propertyModel.body.visible;
      propertyModel.rightSleeve.visible = propertyModel.rightArm.visible;
      propertyModel.leftSleeve.visible = propertyModel.leftArm.visible;
      propertyModel.rightPants.visible = propertyModel.rightLeg.visible;
      propertyModel.leftPants.visible = propertyModel.leftLeg.visible;
      propertyModel.leftPants.setInitialPose(propertyModel.leftPants.storePose());
      propertyModel.rightPants.setInitialPose(propertyModel.rightPants.storePose());
      propertyModel.leftSleeve.setInitialPose(propertyModel.leftSleeve.storePose());
      propertyModel.rightSleeve.setInitialPose(propertyModel.rightSleeve.storePose());
      propertyModel.jacket.setInitialPose(propertyModel.jacket.storePose());
   }

   @Deprecated
   public HumanoidModel<?> getPropertyModel(@Nullable EquipmentSlot slot) {
      M propertyModel = this.entityModel;
      propertyModel.leftArmPose = this.leftArmPose;
      propertyModel.rightArmPose = this.rightArmPose;
      propertyModel.crouching = this.crouching;
      propertyModel.swimAmount = this.swimAmount;
      propertyModel.attackTime = this.entityModel.attackTime;
      propertyModel.riding = this.entityModel.riding;
      propertyModel.young = this.entityModel.young;
      if (slot == null) {
         propertyModel.setAllVisible(true);
      } else {
         propertyModel.setAllVisible(false);
         switch (slot) {
            case HEAD:
               propertyModel.head.visible = true;
               propertyModel.hat.visible = true;
               break;
            case CHEST:
               propertyModel.body.visible = true;
               propertyModel.leftArm.visible = true;
               propertyModel.rightArm.visible = true;
               break;
            case LEGS:
               propertyModel.body.visible = true;
            case FEET:
               propertyModel.leftLeg.visible = true;
               propertyModel.rightLeg.visible = true;
         }
      }

      for (HumanoidAnimator.Animator<T, M> anim : this.animators.get(HumanoidAnimator.AnimateStage.INIT)) {
         anim.copyTo(propertyModel);
      }

      return propertyModel;
   }

   public static <T extends ChangedEntity, M extends AdvancedHumanoidModel<T>> HumanoidAnimator<T, M> of(M entityModel) {
      return new HumanoidAnimator<>(entityModel);
   }

   public Stream<HumanoidAnimator.Animator<T, M>> getAnimators(HumanoidAnimator.AnimateStage stage) {
      return this.animators.get(stage).stream();
   }

   private void setupAnimStage(
      HumanoidAnimator.AnimateStage stage, @NotNull T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch
   ) {
      List<HumanoidAnimator.Animator<T, M>> animatorList = this.animators.get(stage);
      if (animatorList != null) {
         animatorList.forEach(animator -> animator.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch));
      }
   }

   private void setupCameraAnimStage(
      HumanoidAnimator.AnimateStage stage,
      @NotNull CameraExtender camera,
      @NotNull T entity,
      float limbSwing,
      float limbSwingAmount,
      float ageInTicks,
      float netHeadYaw,
      float headPitch
   ) {
      List<HumanoidAnimator.CameraAnimator<T, M>> animatorList = this.cameraAnimators.get(stage);
      if (animatorList != null) {
         boolean bobView = (Boolean)Minecraft.getInstance().options.bobView().get();
         animatorList.forEach(animator -> {
            if (!animator.requiresViewBob() || bobView) {
               animator.setupAnim(camera, entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
            }
         });
      }
   }

   public void setupAnim(@NotNull T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
      HumanoidAnimator.AnimateStage.ORDER.forEach(animateStage -> {
         if (animateStage.test(this, entity)) {
            this.setupAnimStage(animateStage, entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
         }
      });
   }

   public void setupCameraAnim(
      @NotNull CameraExtender camera, @NotNull T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch
   ) {
      HumanoidAnimator.AnimateStage.ORDER.forEach(animateStage -> {
         if (animateStage.test(this, entity)) {
            this.setupCameraAnimStage(animateStage, camera, entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
         }
      });
   }

   public HumanoidAnimator<T, M> forwardOffset(float v) {
      this.forwardOffset = v;
      return this;
   }

   public HumanoidAnimator<T, M> legLength(float v) {
      this.legLength = v;
      return this;
   }

   public HumanoidAnimator<T, M> legSpacing(float v) {
      this.legSpacing = v;
      return this;
   }

   public HumanoidAnimator<T, M> hipOffset(float v) {
      this.hipOffset = v;
      return this;
   }

   public HumanoidAnimator<T, M> armLength(float v) {
      this.armLength = v;
      return this;
   }

   public HumanoidAnimator<T, M> torsoLength(float v) {
      this.torsoLength = v;
      return this;
   }

   public HumanoidAnimator<T, M> torsoWidth(float v) {
      this.torsoWidth = v;
      return this;
   }

   public void copyProperties(HumanoidAnimator<?, ?> other) {
      this.hipOffset = other.hipOffset;
      this.torsoWidth = other.torsoWidth;
      this.forwardOffset = other.forwardOffset;
      this.torsoLength = other.torsoLength;
      this.armLength = other.armLength;
      this.legLength = other.legLength;
      this.legSpacing = other.legSpacing;
   }

   public HumanoidAnimator<T, M> addAnimator(HumanoidAnimator.Animator<T, M> animator) {
      return this.addAnimator(animator, animator.preferredStage());
   }

   public HumanoidAnimator<T, M> addAnimator(HumanoidAnimator.Animator<T, M> animator, HumanoidAnimator.AnimateStage stage) {
      animator.core = this;
      this.animators.computeIfAbsent(stage, s -> new ArrayList<>()).add(animator);
      return this;
   }

   public HumanoidAnimator<T, M> addCameraAnimator(HumanoidAnimator.CameraAnimator<T, M> animator) {
      return this.addCameraAnimator(animator, animator.preferredStage());
   }

   public HumanoidAnimator<T, M> addCameraAnimator(HumanoidAnimator.CameraAnimator<T, M> animator, HumanoidAnimator.AnimateStage stage) {
      animator.core = this;
      this.cameraAnimators.computeIfAbsent(stage, s -> new ArrayList<>()).add(animator);
      return this;
   }

   public HumanoidAnimator<T, M> addPreset(Consumer<HumanoidAnimator<T, M>> fn) {
      fn.accept(this);
      return this;
   }

   public void setupHand() {
      this.setupHandsRunnable.forEach((level, task) -> task.run());
   }

   public HumanoidAnimator<T, M> setupHandsOld(int level, ModelPart leftArm, ModelPart rightArm) {
      this.setupHandsRunnable.put(level, () -> {
         rightArm.x += 3.0F;
         leftArm.x += -3.0F;
         rightArm.z += -1.0F;
         leftArm.z += -1.0F;
      });
      return this;
   }

   public HumanoidAnimator<T, M> setupHands(int level, ModelPart leftArm, ModelPart rightArm) {
      this.setupHandsRunnable.put(level, () -> {
         rightArm.x = -2.5F;
         leftArm.x = 2.5F;
         rightArm.y = 1.0F;
         leftArm.y = 1.0F;
         rightArm.z = 0.0F;
         leftArm.z = 0.0F;
         rightArm.xRot = 0.0F;
         rightArm.yRot = 0.0F;
         rightArm.zRot = 0.05F;
         leftArm.xRot = 0.0F;
         leftArm.yRot = 0.0F;
         leftArm.zRot = -0.05F;
      });
      return this;
   }

   public SpecializedAnimations.AnimationHandler.EntityStateContext entityContextOf(final T entity, float partialTicks) {
      final HumanoidAnimator<T, M> tmp = this;
      return new SpecializedAnimations.AnimationHandler.EntityStateContext(entity, this.entityModel.attackTime, partialTicks) {
         final HumanoidAnimator<T, M> controller = tmp;

         @Override
         public HumanoidArm getAttackArm() {
            return this.controller.getAttackArm(entity);
         }
      };
   }

   public HumanoidArm getAttackArm(T entity) {
      HumanoidArm humanoidarm = entity.getMainArm();
      return entity.swingingArm == InteractionHand.MAIN_HAND ? humanoidarm : humanoidarm.getOpposite();
   }

   public static float rotlerpRad(float lerp, float rotO, float rot) {
      float f = (rot - rotO) % (float) (Math.PI * 2);
      if (f < (float) -Math.PI) {
         f += (float) (Math.PI * 2);
      }

      if (f >= (float) Math.PI) {
         f -= (float) (Math.PI * 2);
      }

      return rotO + lerp * f;
   }

   public static enum AnimateStage implements BiPredicate<HumanoidAnimator<?, ?>, ChangedEntity> {
      INIT,
      RIDE(HumanoidAnimator.AnimateStage::isRiding),
      SLEEP(HumanoidAnimator.AnimateStage::isSleeping),
      ATTACK,
      CROUCH(HumanoidAnimator.AnimateStage::isCrouching),
      STAND(HumanoidAnimator.AnimateStage::isStanding),
      BOB,
      CREATIVE_FLY(HumanoidAnimator.AnimateStage::isCreativeFlying),
      FALL_FLY(HumanoidAnimator.AnimateStage::isFallFlying),
      SWIM(HumanoidAnimator.AnimateStage::isSwimming),
      FINAL;

      public static final List<HumanoidAnimator.AnimateStage> ORDER = List.of(
         INIT, RIDE, SLEEP, ATTACK, CROUCH, STAND, BOB, CREATIVE_FLY, FALL_FLY, SWIM, FINAL
      );
      private final BiPredicate<HumanoidAnimator<?, ?>, ChangedEntity> predicate;

      private AnimateStage() {
         this.predicate = HumanoidAnimator.AnimateStage::always;
      }

      private AnimateStage(BiPredicate<HumanoidAnimator<?, ?>, ChangedEntity> predicate) {
         this.predicate = predicate;
      }

      public boolean test(HumanoidAnimator<?, ?> animator, ChangedEntity latex) {
         return this.predicate.test(animator, latex);
      }

      private static boolean always(HumanoidAnimator<?, ?> animator, ChangedEntity entity) {
         return true;
      }

      private static boolean isRiding(HumanoidAnimator<?, ?> animator, ChangedEntity entity) {
         return animator.entityModel.riding;
      }

      private static boolean isSleeping(HumanoidAnimator<?, ?> animator, ChangedEntity entity) {
         return entity.getPose() == Pose.SLEEPING;
      }

      private static boolean isCrouching(HumanoidAnimator<?, ?> animator, ChangedEntity entity) {
         return animator.crouching;
      }

      private static boolean isStanding(HumanoidAnimator<?, ?> animator, ChangedEntity entity) {
         return !animator.crouching;
      }

      private static boolean isCreativeFlying(HumanoidAnimator<?, ?> animator, ChangedEntity entity) {
         return animator.flyAmount > 0.0F;
      }

      private static boolean isFallFlying(HumanoidAnimator<?, ?> animator, ChangedEntity entity) {
         return entity.isFallFlying();
      }

      private static boolean isSwimming(HumanoidAnimator<?, ?> animator, ChangedEntity entity) {
         return animator.swimAmount > 0.0F;
      }
   }

   public abstract static class Animator<T extends ChangedEntity, M extends AdvancedHumanoidModel<T>> {
      protected HumanoidAnimator<T, M> core;

      public abstract HumanoidAnimator.AnimateStage preferredStage();

      public abstract void setupAnim(@NotNull T var1, float var2, float var3, float var4, float var5, float var6);

      public void copyTo(HumanoidModel<?> humanoidModel) {
      }

      public void copyFrom(HumanoidModel<?> humanoidModel) {
      }

      protected float sinLerp(float sin, float a, float b) {
         return Mth.lerp(sin * 0.5F + 0.5F, a, b);
      }
   }

   public abstract static class CameraAnimator<T extends ChangedEntity, M extends AdvancedHumanoidModel<T>> {
      protected HumanoidAnimator<T, M> core;

      public abstract boolean requiresViewBob();

      public abstract HumanoidAnimator.AnimateStage preferredStage();

      public abstract void setupAnim(@NotNull CameraExtender var1, @NotNull T var2, float var3, float var4, float var5, float var6, float var7);

      protected float sinLerp(float sin, float a, float b) {
         return Mth.lerp(sin * 0.5F + 0.5F, a, b);
      }
   }

   public static class GatherAnimatorsEvent<T extends ChangedEntity, M extends AdvancedHumanoidModel<T>> extends Event {
      public final HumanoidAnimator<T, M> humanoidAnimator;

      public GatherAnimatorsEvent(HumanoidAnimator<T, M> humanoidAnimator) {
         this.humanoidAnimator = humanoidAnimator;
      }
   }
}

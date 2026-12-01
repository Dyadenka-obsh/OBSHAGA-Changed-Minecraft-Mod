package net.ltxprogrammer.changed.client.renderer.animate;

import java.util.List;
import java.util.function.Consumer;
import net.ltxprogrammer.changed.client.renderer.animate.arm.AquaticArmSwimAnimator;
import net.ltxprogrammer.changed.client.renderer.animate.arm.ArmBobAnimator;
import net.ltxprogrammer.changed.client.renderer.animate.arm.ArmRideAnimator;
import net.ltxprogrammer.changed.client.renderer.animate.arm.ArmSwimAnimator;
import net.ltxprogrammer.changed.client.renderer.animate.arm.BirdArmGlideAnimator;
import net.ltxprogrammer.changed.client.renderer.animate.arm.DoubleArmBobAnimator;
import net.ltxprogrammer.changed.client.renderer.animate.armsets.ArmSetThreeBobAnimator;
import net.ltxprogrammer.changed.client.renderer.animate.armsets.ArmSetThreeFinalAnimator;
import net.ltxprogrammer.changed.client.renderer.animate.armsets.ArmSetTwoBobAnimator;
import net.ltxprogrammer.changed.client.renderer.animate.armsets.ArmSetTwoCrouchAnimator;
import net.ltxprogrammer.changed.client.renderer.animate.armsets.ArmSetTwoFinalAnimator;
import net.ltxprogrammer.changed.client.renderer.animate.armsets.ArmSetTwoStandAnimator;
import net.ltxprogrammer.changed.client.renderer.animate.bipedal.BipedalCrouchAnimator;
import net.ltxprogrammer.changed.client.renderer.animate.bipedal.BipedalInitAnimator;
import net.ltxprogrammer.changed.client.renderer.animate.bipedal.BipedalRideAnimator;
import net.ltxprogrammer.changed.client.renderer.animate.bipedal.BipedalStandAnimator;
import net.ltxprogrammer.changed.client.renderer.animate.bipedal.BipedalSwimAnimator;
import net.ltxprogrammer.changed.client.renderer.animate.bipedal.CatBipedalInitAnimator;
import net.ltxprogrammer.changed.client.renderer.animate.bipedal.CatBipedalSwimAnimator;
import net.ltxprogrammer.changed.client.renderer.animate.bipedal.DragonBipedalCreativeFlyAnimator;
import net.ltxprogrammer.changed.client.renderer.animate.bipedal.DragonBipedalFallFlyAnimator;
import net.ltxprogrammer.changed.client.renderer.animate.bipedal.DragonBipedalInitAnimator;
import net.ltxprogrammer.changed.client.renderer.animate.bipedal.DragonBipedalSwimAnimator;
import net.ltxprogrammer.changed.client.renderer.animate.bipedal.ExoskeletonBipedalAnimator;
import net.ltxprogrammer.changed.client.renderer.animate.bipedal.HumanBipedalInitAnimator;
import net.ltxprogrammer.changed.client.renderer.animate.bipedal.HumanBipedalSwimAnimator;
import net.ltxprogrammer.changed.client.renderer.animate.bipedal.OrcaBipedalSwimAnimator;
import net.ltxprogrammer.changed.client.renderer.animate.bipedal.SharkBipedalInitAnimator;
import net.ltxprogrammer.changed.client.renderer.animate.bipedal.SharkBipedalSwimAnimator;
import net.ltxprogrammer.changed.client.renderer.animate.bipedal.WolfBipedalInitAnimator;
import net.ltxprogrammer.changed.client.renderer.animate.bipedal.WolfBipedalSwimAnimator;
import net.ltxprogrammer.changed.client.renderer.animate.camera.DragonCameraCreativeFlyAnimator;
import net.ltxprogrammer.changed.client.renderer.animate.camera.OrcaCameraSwimAnimator;
import net.ltxprogrammer.changed.client.renderer.animate.camera.SharkCameraSwimAnimator;
import net.ltxprogrammer.changed.client.renderer.animate.camera.TaurCameraJumpAnimator;
import net.ltxprogrammer.changed.client.renderer.animate.ears.BeeAntennaeInitAnimator;
import net.ltxprogrammer.changed.client.renderer.animate.ears.CatEarsInitAnimator;
import net.ltxprogrammer.changed.client.renderer.animate.ears.WolfEarsInitAnimator;
import net.ltxprogrammer.changed.client.renderer.animate.legless.LeglessCrouchAnimator;
import net.ltxprogrammer.changed.client.renderer.animate.legless.LeglessFallFlyAnimator;
import net.ltxprogrammer.changed.client.renderer.animate.legless.LeglessInitAnimator;
import net.ltxprogrammer.changed.client.renderer.animate.legless.LeglessInitAnimatorV2;
import net.ltxprogrammer.changed.client.renderer.animate.legless.LeglessRideAnimator;
import net.ltxprogrammer.changed.client.renderer.animate.legless.LeglessSleepAnimator;
import net.ltxprogrammer.changed.client.renderer.animate.legless.LeglessSlitherAnimator;
import net.ltxprogrammer.changed.client.renderer.animate.legless.LeglessStandAnimator;
import net.ltxprogrammer.changed.client.renderer.animate.legless.LeglessSwimAnimator;
import net.ltxprogrammer.changed.client.renderer.animate.legless.LeglessSwimAnimatorV2;
import net.ltxprogrammer.changed.client.renderer.animate.legless.LeglessSwimAnimatorV2Vertical;
import net.ltxprogrammer.changed.client.renderer.animate.misc.SquidDogTentaclesBobAnimator;
import net.ltxprogrammer.changed.client.renderer.animate.misc.SquidDogTentaclesInitAnimator;
import net.ltxprogrammer.changed.client.renderer.animate.misc.SquidDogTentaclesSwimAnimator;
import net.ltxprogrammer.changed.client.renderer.animate.quadrupedal.QuadrupedalCrouchAnimator;
import net.ltxprogrammer.changed.client.renderer.animate.quadrupedal.QuadrupedalFallFlyAnimator;
import net.ltxprogrammer.changed.client.renderer.animate.quadrupedal.QuadrupedalInitAnimator;
import net.ltxprogrammer.changed.client.renderer.animate.quadrupedal.QuadrupedalJumpAnimator;
import net.ltxprogrammer.changed.client.renderer.animate.quadrupedal.QuadrupedalRideAnimator;
import net.ltxprogrammer.changed.client.renderer.animate.quadrupedal.QuadrupedalSleepAnimator;
import net.ltxprogrammer.changed.client.renderer.animate.quadrupedal.QuadrupedalStandAnimator;
import net.ltxprogrammer.changed.client.renderer.animate.quadrupedal.QuadrupedalSwimAnimator;
import net.ltxprogrammer.changed.client.renderer.animate.quadrupedal.TaurQuadrupedalCrouchAnimator;
import net.ltxprogrammer.changed.client.renderer.animate.quadrupedal.TaurQuadrupedalInitAnimator;
import net.ltxprogrammer.changed.client.renderer.animate.quadrupedal.TaurQuadrupedalStandAnimator;
import net.ltxprogrammer.changed.client.renderer.animate.quadrupedal.TaurQuadrupedalSwimAnimator;
import net.ltxprogrammer.changed.client.renderer.animate.tail.AquaticTailInitAnimator;
import net.ltxprogrammer.changed.client.renderer.animate.tail.AquaticTailSwimAnimator;
import net.ltxprogrammer.changed.client.renderer.animate.tail.CatTailInitAnimator;
import net.ltxprogrammer.changed.client.renderer.animate.tail.DragonTailCreativeFlyAnimator;
import net.ltxprogrammer.changed.client.renderer.animate.tail.DragonTailInitAnimator;
import net.ltxprogrammer.changed.client.renderer.animate.tail.OrcaTailSwimAnimator;
import net.ltxprogrammer.changed.client.renderer.animate.tail.SharkTailInitAnimator;
import net.ltxprogrammer.changed.client.renderer.animate.tail.SharkTailSwimAnimator;
import net.ltxprogrammer.changed.client.renderer.animate.tail.TailCrouchAnimator;
import net.ltxprogrammer.changed.client.renderer.animate.tail.TailFallFlyAnimator;
import net.ltxprogrammer.changed.client.renderer.animate.tail.TailInitAnimator;
import net.ltxprogrammer.changed.client.renderer.animate.tail.TailRideAnimator;
import net.ltxprogrammer.changed.client.renderer.animate.tail.TailSleepAnimator;
import net.ltxprogrammer.changed.client.renderer.animate.tail.TailSwimAnimator;
import net.ltxprogrammer.changed.client.renderer.animate.tail.WolfTailInitAnimator;
import net.ltxprogrammer.changed.client.renderer.animate.upperbody.AquaticHeadInitAnimator;
import net.ltxprogrammer.changed.client.renderer.animate.upperbody.BirdUpperBodyCreativeFlyAnimator;
import net.ltxprogrammer.changed.client.renderer.animate.upperbody.CatHeadInitAnimator;
import net.ltxprogrammer.changed.client.renderer.animate.upperbody.CatUpperBodyAttackAnimator;
import net.ltxprogrammer.changed.client.renderer.animate.upperbody.CatUpperBodyCrouchAnimator;
import net.ltxprogrammer.changed.client.renderer.animate.upperbody.CatUpperBodyInitAnimator;
import net.ltxprogrammer.changed.client.renderer.animate.upperbody.CatUpperBodyStandAnimator;
import net.ltxprogrammer.changed.client.renderer.animate.upperbody.DoubleArmUpperBodyAttackAnimator;
import net.ltxprogrammer.changed.client.renderer.animate.upperbody.DoubleArmUpperBodyCrouchAnimator;
import net.ltxprogrammer.changed.client.renderer.animate.upperbody.DoubleArmUpperBodyInitAnimator;
import net.ltxprogrammer.changed.client.renderer.animate.upperbody.DoubleArmUpperBodyStandAnimator;
import net.ltxprogrammer.changed.client.renderer.animate.upperbody.DragonHeadCreativeFlyAnimator;
import net.ltxprogrammer.changed.client.renderer.animate.upperbody.DragonHeadInitAnimator;
import net.ltxprogrammer.changed.client.renderer.animate.upperbody.DragonUpperBodyAttackAnimator;
import net.ltxprogrammer.changed.client.renderer.animate.upperbody.DragonUpperBodyCreativeFlyAnimator;
import net.ltxprogrammer.changed.client.renderer.animate.upperbody.DragonUpperBodyCrouchAnimator;
import net.ltxprogrammer.changed.client.renderer.animate.upperbody.DragonUpperBodyInitAnimator;
import net.ltxprogrammer.changed.client.renderer.animate.upperbody.DragonUpperBodyStandAnimator;
import net.ltxprogrammer.changed.client.renderer.animate.upperbody.HeadInitAnimator;
import net.ltxprogrammer.changed.client.renderer.animate.upperbody.HoldEntityAnimator;
import net.ltxprogrammer.changed.client.renderer.animate.upperbody.OrcaHeadSwimAnimator;
import net.ltxprogrammer.changed.client.renderer.animate.upperbody.OrcaUpperBodySwimAnimator;
import net.ltxprogrammer.changed.client.renderer.animate.upperbody.SharkHeadInitAnimator;
import net.ltxprogrammer.changed.client.renderer.animate.upperbody.SharkHeadSwimAnimator;
import net.ltxprogrammer.changed.client.renderer.animate.upperbody.SharkUpperBodyAttackAnimator;
import net.ltxprogrammer.changed.client.renderer.animate.upperbody.SharkUpperBodyCrouchAnimator;
import net.ltxprogrammer.changed.client.renderer.animate.upperbody.SharkUpperBodyInitAnimator;
import net.ltxprogrammer.changed.client.renderer.animate.upperbody.SharkUpperBodyStandAnimator;
import net.ltxprogrammer.changed.client.renderer.animate.upperbody.SharkUpperBodySwimAnimator;
import net.ltxprogrammer.changed.client.renderer.animate.upperbody.TaurUpperBodyAttackAnimator;
import net.ltxprogrammer.changed.client.renderer.animate.upperbody.TaurUpperBodyCrouchAnimator;
import net.ltxprogrammer.changed.client.renderer.animate.upperbody.TaurUpperBodyInitAnimator;
import net.ltxprogrammer.changed.client.renderer.animate.upperbody.TaurUpperBodyJumpAnimator;
import net.ltxprogrammer.changed.client.renderer.animate.upperbody.TaurUpperBodyStandAnimator;
import net.ltxprogrammer.changed.client.renderer.animate.upperbody.TripleArmUpperBodyAttackAnimator;
import net.ltxprogrammer.changed.client.renderer.animate.upperbody.TripleArmUpperBodyCrouchAnimator;
import net.ltxprogrammer.changed.client.renderer.animate.upperbody.TripleArmUpperBodyInitAnimator;
import net.ltxprogrammer.changed.client.renderer.animate.upperbody.TripleArmUpperBodyStandAnimator;
import net.ltxprogrammer.changed.client.renderer.animate.upperbody.UpperBodyAttackAnimator;
import net.ltxprogrammer.changed.client.renderer.animate.upperbody.UpperBodyCrouchAnimator;
import net.ltxprogrammer.changed.client.renderer.animate.upperbody.UpperBodyInitAnimator;
import net.ltxprogrammer.changed.client.renderer.animate.upperbody.UpperBodyStandAnimator;
import net.ltxprogrammer.changed.client.renderer.animate.upperbody.WingedDragonUpperBodyInitAnimator;
import net.ltxprogrammer.changed.client.renderer.animate.upperbody.WolfHeadInitAnimator;
import net.ltxprogrammer.changed.client.renderer.animate.upperbody.WolfUpperBodyAttackAnimator;
import net.ltxprogrammer.changed.client.renderer.animate.upperbody.WolfUpperBodyCrouchAnimator;
import net.ltxprogrammer.changed.client.renderer.animate.upperbody.WolfUpperBodyInitAnimator;
import net.ltxprogrammer.changed.client.renderer.animate.upperbody.WolfUpperBodyStandAnimator;
import net.ltxprogrammer.changed.client.renderer.animate.wing.BeeWingInitAnimator;
import net.ltxprogrammer.changed.client.renderer.animate.wing.BirdWingCreativeFlyAnimator;
import net.ltxprogrammer.changed.client.renderer.animate.wing.BirdWingFallFlyAnimator;
import net.ltxprogrammer.changed.client.renderer.animate.wing.BirdWingInitAnimator;
import net.ltxprogrammer.changed.client.renderer.animate.wing.DragonWingCreativeFlyAnimator;
import net.ltxprogrammer.changed.client.renderer.animate.wing.DragonWingFallFlyAnimator;
import net.ltxprogrammer.changed.client.renderer.animate.wing.DragonWingInitAnimator;
import net.ltxprogrammer.changed.client.renderer.animate.wing.LegacyWingFallFlyAnimator;
import net.ltxprogrammer.changed.client.renderer.animate.wing.LegacyWingInitAnimator;
import net.ltxprogrammer.changed.client.renderer.animate.wing.WingFallFlyAnimator;
import net.ltxprogrammer.changed.client.renderer.animate.wing.WingFallFlyAnimatorV2;
import net.ltxprogrammer.changed.client.renderer.animate.wing.WingInitAnimator;
import net.ltxprogrammer.changed.client.renderer.animate.wing.WingInitAnimatorV2;
import net.ltxprogrammer.changed.client.renderer.model.AdvancedHumanoidModel;
import net.ltxprogrammer.changed.entity.ChangedEntity;
import net.minecraft.client.model.geom.ModelPart;

public class AnimatorPresets {
   public static <T extends ChangedEntity, M extends AdvancedHumanoidModel<T>> Consumer<HumanoidAnimator<T, M>> bipedal(ModelPart leftLeg, ModelPart rightLeg) {
      return animator -> animator.addAnimator(new BipedalCrouchAnimator<>(leftLeg, rightLeg))
            .addAnimator(new BipedalInitAnimator<>(leftLeg, rightLeg))
            .addAnimator(new BipedalRideAnimator<>(leftLeg, rightLeg))
            .addAnimator(new BipedalStandAnimator<>(leftLeg, rightLeg))
            .addAnimator(new BipedalSwimAnimator<>(leftLeg, rightLeg));
   }

   public static <T extends ChangedEntity, M extends AdvancedHumanoidModel<T>> Consumer<HumanoidAnimator<T, M>> humanBipedal(
      ModelPart leftLeg, ModelPart rightLeg
   ) {
      return animator -> animator.addAnimator(new BipedalCrouchAnimator<>(leftLeg, rightLeg))
            .addAnimator(new HumanBipedalInitAnimator<>(leftLeg, rightLeg))
            .addAnimator(new BipedalRideAnimator<>(leftLeg, rightLeg))
            .addAnimator(new BipedalStandAnimator<>(leftLeg, rightLeg))
            .addAnimator(new HumanBipedalSwimAnimator<>(leftLeg, rightLeg));
   }

   public static <T extends ChangedEntity, M extends AdvancedHumanoidModel<T>> Consumer<HumanoidAnimator<T, M>> wolfBipedal(
      ModelPart leftLeg,
      ModelPart leftLegLower,
      ModelPart leftFoot,
      ModelPart leftPad,
      ModelPart rightLeg,
      ModelPart rightLegLower,
      ModelPart rightFoot,
      ModelPart rightPad
   ) {
      return animator -> animator.addAnimator(new BipedalCrouchAnimator<>(leftLeg, rightLeg))
            .addAnimator(new WolfBipedalInitAnimator<>(leftLeg, leftLegLower, leftFoot, leftPad, rightLeg, rightLegLower, rightFoot, rightPad))
            .addAnimator(new BipedalRideAnimator<>(leftLeg, rightLeg))
            .addAnimator(new BipedalStandAnimator<>(leftLeg, rightLeg))
            .addAnimator(new WolfBipedalSwimAnimator<>(leftLeg, leftLegLower, leftFoot, leftPad, rightLeg, rightLegLower, rightFoot, rightPad))
            .addAnimator(new ExoskeletonBipedalAnimator<>(leftLeg, leftLegLower, leftFoot, leftPad, rightLeg, rightLegLower, rightFoot, rightPad));
   }

   public static <T extends ChangedEntity, M extends AdvancedHumanoidModel<T>> Consumer<HumanoidAnimator<T, M>> catBipedal(
      ModelPart leftLeg,
      ModelPart leftLegLower,
      ModelPart leftFoot,
      ModelPart leftPad,
      ModelPart rightLeg,
      ModelPart rightLegLower,
      ModelPart rightFoot,
      ModelPart rightPad
   ) {
      return animator -> animator.addAnimator(new BipedalCrouchAnimator<>(leftLeg, rightLeg))
            .addAnimator(new CatBipedalInitAnimator<>(leftLeg, leftLegLower, leftFoot, leftPad, rightLeg, rightLegLower, rightFoot, rightPad))
            .addAnimator(new BipedalRideAnimator<>(leftLeg, rightLeg))
            .addAnimator(new BipedalStandAnimator<>(leftLeg, rightLeg))
            .addAnimator(new CatBipedalSwimAnimator<>(leftLeg, leftLegLower, leftFoot, leftPad, rightLeg, rightLegLower, rightFoot, rightPad))
            .addAnimator(new ExoskeletonBipedalAnimator<>(leftLeg, leftLegLower, leftFoot, leftPad, rightLeg, rightLegLower, rightFoot, rightPad));
   }

   public static <T extends ChangedEntity, M extends AdvancedHumanoidModel<T>> Consumer<HumanoidAnimator<T, M>> dragonBipedal(
      ModelPart leftLeg,
      ModelPart leftLegLower,
      ModelPart leftFoot,
      ModelPart leftPad,
      ModelPart rightLeg,
      ModelPart rightLegLower,
      ModelPart rightFoot,
      ModelPart rightPad
   ) {
      return animator -> animator.addAnimator(new BipedalCrouchAnimator<>(leftLeg, rightLeg))
            .addAnimator(new DragonBipedalInitAnimator<>(leftLeg, leftLegLower, leftFoot, leftPad, rightLeg, rightLegLower, rightFoot, rightPad))
            .addAnimator(new DragonBipedalFallFlyAnimator<>(leftLeg, leftLegLower, leftFoot, leftPad, rightLeg, rightLegLower, rightFoot, rightPad))
            .addAnimator(new BipedalRideAnimator<>(leftLeg, rightLeg))
            .addAnimator(new BipedalStandAnimator<>(leftLeg, rightLeg))
            .addAnimator(new DragonBipedalSwimAnimator<>(leftLeg, leftLegLower, leftFoot, leftPad, rightLeg, rightLegLower, rightFoot, rightPad))
            .addAnimator(new ExoskeletonBipedalAnimator<>(leftLeg, leftLegLower, leftFoot, leftPad, rightLeg, rightLegLower, rightFoot, rightPad));
   }

   public static <T extends ChangedEntity, M extends AdvancedHumanoidModel<T>> Consumer<HumanoidAnimator<T, M>> sharkBipedal(
      ModelPart leftLeg,
      ModelPart leftLegLower,
      ModelPart leftFoot,
      ModelPart leftPad,
      ModelPart rightLeg,
      ModelPart rightLegLower,
      ModelPart rightFoot,
      ModelPart rightPad
   ) {
      return animator -> animator.addAnimator(new BipedalCrouchAnimator<>(leftLeg, rightLeg))
            .addAnimator(new SharkBipedalInitAnimator<>(leftLeg, leftLegLower, leftFoot, leftPad, rightLeg, rightLegLower, rightFoot, rightPad))
            .addAnimator(new BipedalRideAnimator<>(leftLeg, rightLeg))
            .addAnimator(new BipedalStandAnimator<>(leftLeg, rightLeg))
            .addAnimator(new SharkBipedalSwimAnimator<>(leftLeg, leftLegLower, leftFoot, leftPad, rightLeg, rightLegLower, rightFoot, rightPad))
            .addAnimator(new ExoskeletonBipedalAnimator<>(leftLeg, leftLegLower, leftFoot, leftPad, rightLeg, rightLegLower, rightFoot, rightPad));
   }

   public static <T extends ChangedEntity, M extends AdvancedHumanoidModel<T>> Consumer<HumanoidAnimator<T, M>> orcaBipedal(
      ModelPart leftLeg,
      ModelPart leftLegLower,
      ModelPart leftFoot,
      ModelPart leftPad,
      ModelPart rightLeg,
      ModelPart rightLegLower,
      ModelPart rightFoot,
      ModelPart rightPad
   ) {
      return animator -> animator.addAnimator(new BipedalCrouchAnimator<>(leftLeg, rightLeg))
            .addAnimator(new SharkBipedalInitAnimator<>(leftLeg, leftLegLower, leftFoot, leftPad, rightLeg, rightLegLower, rightFoot, rightPad))
            .addAnimator(new BipedalRideAnimator<>(leftLeg, rightLeg))
            .addAnimator(new BipedalStandAnimator<>(leftLeg, rightLeg))
            .addAnimator(new OrcaBipedalSwimAnimator<>(leftLeg, leftLegLower, leftFoot, leftPad, rightLeg, rightLegLower, rightFoot, rightPad))
            .addAnimator(new ExoskeletonBipedalAnimator<>(leftLeg, leftLegLower, leftFoot, leftPad, rightLeg, rightLegLower, rightFoot, rightPad));
   }

   public static <T extends ChangedEntity, M extends AdvancedHumanoidModel<T>> Consumer<HumanoidAnimator<T, M>> quadrupedal(
      ModelPart torso, ModelPart frontLeftLeg, ModelPart frontRightLeg, ModelPart backLeftLeg, ModelPart backRightLeg
   ) {
      return animator -> animator.addAnimator(new QuadrupedalCrouchAnimator<>(torso, frontLeftLeg, frontRightLeg, backLeftLeg, backRightLeg))
            .addAnimator(new QuadrupedalInitAnimator<>(torso, frontLeftLeg, frontRightLeg, backLeftLeg, backRightLeg))
            .addAnimator(new QuadrupedalRideAnimator<>(torso, frontLeftLeg, frontRightLeg, backLeftLeg, backRightLeg))
            .addAnimator(new QuadrupedalSwimAnimator<>(torso, frontLeftLeg, frontRightLeg, backLeftLeg, backRightLeg))
            .addAnimator(new QuadrupedalStandAnimator<>(torso, frontLeftLeg, frontRightLeg, backLeftLeg, backRightLeg))
            .addAnimator(new QuadrupedalFallFlyAnimator<>(torso, frontLeftLeg, frontRightLeg, backLeftLeg, backRightLeg))
            .addAnimator(new QuadrupedalSleepAnimator<>(torso, frontLeftLeg, frontRightLeg, backLeftLeg, backRightLeg));
   }

   public static <T extends ChangedEntity, M extends AdvancedHumanoidModel<T>> Consumer<HumanoidAnimator<T, M>> legless(
      ModelPart abdomen, ModelPart lowerAbdomen, ModelPart tail, List<ModelPart> tailJoints
   ) {
      return animator -> animator.addAnimator(new LeglessInitAnimator<>(abdomen, lowerAbdomen, tail, tailJoints))
            .addAnimator(new LeglessRideAnimator<>(abdomen, lowerAbdomen, tail, tailJoints))
            .addAnimator(new LeglessCrouchAnimator<>(abdomen, lowerAbdomen, tail, tailJoints))
            .addAnimator(new LeglessFallFlyAnimator<>(abdomen, lowerAbdomen, tail, tailJoints))
            .addAnimator(new LeglessStandAnimator<>(abdomen, lowerAbdomen, tail, tailJoints))
            .addAnimator(new LeglessSwimAnimator<>(abdomen, lowerAbdomen, tail, tailJoints))
            .addAnimator(new LeglessSleepAnimator<>(abdomen, lowerAbdomen, tail, tailJoints));
   }

   public static <T extends ChangedEntity, M extends AdvancedHumanoidModel<T>> Consumer<HumanoidAnimator<T, M>> leglessV2(
      ModelPart abdomen, ModelPart lowerAbdomen, ModelPart tail, List<ModelPart> tailJoints
   ) {
      return animator -> animator.addAnimator(new LeglessInitAnimatorV2<>(abdomen, lowerAbdomen, tail, tailJoints))
            .addAnimator(new LeglessRideAnimator<>(abdomen, lowerAbdomen, tail, tailJoints))
            .addAnimator(new LeglessCrouchAnimator<>(abdomen, lowerAbdomen, tail, tailJoints))
            .addAnimator(new LeglessFallFlyAnimator<>(abdomen, lowerAbdomen, tail, tailJoints))
            .addAnimator(new LeglessStandAnimator<>(abdomen, lowerAbdomen, tail, tailJoints))
            .addAnimator(new LeglessSwimAnimatorV2<>(abdomen, lowerAbdomen, tail, tailJoints))
            .addAnimator(new LeglessSleepAnimator<>(abdomen, lowerAbdomen, tail, tailJoints));
   }

   public static <T extends ChangedEntity, M extends AdvancedHumanoidModel<T>> Consumer<HumanoidAnimator<T, M>> leglessV2Snake(
      ModelPart abdomen, ModelPart lowerAbdomen, ModelPart tail, List<ModelPart> tailJoints
   ) {
      return animator -> animator.addAnimator(new LeglessInitAnimatorV2<>(abdomen, lowerAbdomen, tail, tailJoints))
            .addAnimator(new LeglessRideAnimator<>(abdomen, lowerAbdomen, tail, tailJoints))
            .addAnimator(new LeglessCrouchAnimator<>(abdomen, lowerAbdomen, tail, tailJoints))
            .addAnimator(new LeglessFallFlyAnimator<>(abdomen, lowerAbdomen, tail, tailJoints))
            .addAnimator(new LeglessStandAnimator<>(abdomen, lowerAbdomen, tail, tailJoints))
            .addAnimator(new LeglessSlitherAnimator<>(abdomen, lowerAbdomen, tail, tailJoints))
            .addAnimator(new LeglessSleepAnimator<>(abdomen, lowerAbdomen, tail, tailJoints));
   }

   public static <T extends ChangedEntity, M extends AdvancedHumanoidModel<T>> Consumer<HumanoidAnimator<T, M>> leglessV2VerticalSwim(
      ModelPart abdomen, ModelPart lowerAbdomen, ModelPart tail, List<ModelPart> tailJoints
   ) {
      return animator -> animator.addAnimator(new LeglessInitAnimatorV2<>(abdomen, lowerAbdomen, tail, tailJoints))
            .addAnimator(new LeglessRideAnimator<>(abdomen, lowerAbdomen, tail, tailJoints))
            .addAnimator(new LeglessCrouchAnimator<>(abdomen, lowerAbdomen, tail, tailJoints))
            .addAnimator(new LeglessFallFlyAnimator<>(abdomen, lowerAbdomen, tail, tailJoints))
            .addAnimator(new LeglessStandAnimator<>(abdomen, lowerAbdomen, tail, tailJoints))
            .addAnimator(new LeglessSwimAnimatorV2Vertical<>(abdomen, lowerAbdomen, tail, tailJoints))
            .addAnimator(new LeglessSleepAnimator<>(abdomen, lowerAbdomen, tail, tailJoints));
   }

   public static <T extends ChangedEntity, M extends AdvancedHumanoidModel<T>> Consumer<HumanoidAnimator<T, M>> taurUpperBodyOld(
      ModelPart head, ModelPart torso, ModelPart leftArm, ModelPart rightArm
   ) {
      return animator -> animator.setupHandsOld(1, leftArm, rightArm)
            .addAnimator(new UpperBodyInitAnimator<>(head, torso, leftArm, rightArm))
            .addAnimator(new UpperBodyAttackAnimator<>(head, torso, leftArm, rightArm))
            .addAnimator(new UpperBodyStandAnimator<>(head, torso, leftArm, rightArm));
   }

   public static <T extends ChangedEntity, M extends AdvancedHumanoidModel<T>> Consumer<HumanoidAnimator<T, M>> upperBody(
      ModelPart head, ModelPart torso, ModelPart leftArm, ModelPart rightArm
   ) {
      return animator -> animator.setupHandsOld(1, leftArm, rightArm)
            .addAnimator(new UpperBodyInitAnimator<>(head, torso, leftArm, rightArm))
            .addAnimator(new UpperBodyCrouchAnimator<>(head, torso, leftArm, rightArm))
            .addAnimator(new UpperBodyAttackAnimator<>(head, torso, leftArm, rightArm))
            .addAnimator(new UpperBodyStandAnimator<>(head, torso, leftArm, rightArm));
   }

   public static <T extends ChangedEntity, M extends AdvancedHumanoidModel<T>> Consumer<HumanoidAnimator<T, M>> humanUpperBody(
      ModelPart head, ModelPart torso, ModelPart leftArm, ModelPart rightArm
   ) {
      return animator -> animator.setupHands(1, leftArm, rightArm)
            .addAnimator(new HoldEntityAnimator<>(head, torso, leftArm, rightArm))
            .addAnimator(new UpperBodyInitAnimator<>(head, torso, leftArm, rightArm))
            .addAnimator(new UpperBodyCrouchAnimator<>(head, torso, leftArm, rightArm))
            .addAnimator(new UpperBodyAttackAnimator<>(head, torso, leftArm, rightArm))
            .addAnimator(new UpperBodyStandAnimator<>(head, torso, leftArm, rightArm));
   }

   public static <T extends ChangedEntity, M extends AdvancedHumanoidModel<T>> Consumer<HumanoidAnimator<T, M>> wolfUpperBody(
      ModelPart head, ModelPart torso, ModelPart leftArm, ModelPart rightArm
   ) {
      return animator -> animator.setupHands(1, leftArm, rightArm)
            .addAnimator(new HoldEntityAnimator<>(head, torso, leftArm, rightArm))
            .addAnimator(new WolfUpperBodyInitAnimator<>(head, torso, leftArm, rightArm))
            .addAnimator(new WolfUpperBodyCrouchAnimator<>(head, torso, leftArm, rightArm))
            .addAnimator(new WolfUpperBodyAttackAnimator<>(head, torso, leftArm, rightArm))
            .addAnimator(new WolfUpperBodyStandAnimator<>(head, torso, leftArm, rightArm));
   }

   public static <T extends ChangedEntity, M extends AdvancedHumanoidModel<T>> Consumer<HumanoidAnimator<T, M>> catUpperBody(
      ModelPart head, ModelPart torso, ModelPart leftArm, ModelPart rightArm
   ) {
      return animator -> animator.setupHands(1, leftArm, rightArm)
            .addAnimator(new HoldEntityAnimator<>(head, torso, leftArm, rightArm))
            .addAnimator(new CatUpperBodyInitAnimator<>(head, torso, leftArm, rightArm))
            .addAnimator(new CatUpperBodyCrouchAnimator<>(head, torso, leftArm, rightArm))
            .addAnimator(new CatUpperBodyAttackAnimator<>(head, torso, leftArm, rightArm))
            .addAnimator(new CatUpperBodyStandAnimator<>(head, torso, leftArm, rightArm));
   }

   public static <T extends ChangedEntity, M extends AdvancedHumanoidModel<T>> Consumer<HumanoidAnimator<T, M>> dragonUpperBody(
      ModelPart head, ModelPart torso, ModelPart leftArm, ModelPart rightArm
   ) {
      return animator -> animator.setupHands(1, leftArm, rightArm)
            .addAnimator(new HoldEntityAnimator<>(head, torso, leftArm, rightArm))
            .addAnimator(new DragonUpperBodyInitAnimator<>(head, torso, leftArm, rightArm))
            .addAnimator(new DragonUpperBodyCrouchAnimator<>(head, torso, leftArm, rightArm))
            .addAnimator(new DragonUpperBodyAttackAnimator<>(head, torso, leftArm, rightArm))
            .addAnimator(new DragonUpperBodyStandAnimator<>(head, torso, leftArm, rightArm));
   }

   public static <T extends ChangedEntity, M extends AdvancedHumanoidModel<T>> Consumer<HumanoidAnimator<T, M>> dragonWingedUpperBody(
      ModelPart head, ModelPart torso, ModelPart leftArm, ModelPart rightArm
   ) {
      return animator -> animator.setupHands(1, leftArm, rightArm)
            .addAnimator(new HoldEntityAnimator<>(head, torso, leftArm, rightArm))
            .addAnimator(new WingedDragonUpperBodyInitAnimator<>(head, torso, leftArm, rightArm))
            .addAnimator(new DragonUpperBodyCreativeFlyAnimator<>(head, torso, leftArm, rightArm))
            .addAnimator(new DragonUpperBodyCrouchAnimator<>(head, torso, leftArm, rightArm))
            .addAnimator(new DragonUpperBodyAttackAnimator<>(head, torso, leftArm, rightArm))
            .addAnimator(new DragonUpperBodyStandAnimator<>(head, torso, leftArm, rightArm));
   }

   public static <T extends ChangedEntity, M extends AdvancedHumanoidModel<T>> Consumer<HumanoidAnimator<T, M>> sharkUpperBody(
      ModelPart head, ModelPart torso, ModelPart leftArm, ModelPart rightArm
   ) {
      return animator -> animator.setupHands(1, leftArm, rightArm)
            .addAnimator(new HoldEntityAnimator<>(head, torso, leftArm, rightArm))
            .addAnimator(new SharkUpperBodyInitAnimator<>(head, torso, leftArm, rightArm))
            .addAnimator(new SharkUpperBodyCrouchAnimator<>(head, torso, leftArm, rightArm))
            .addAnimator(new SharkUpperBodyAttackAnimator<>(head, torso, leftArm, rightArm))
            .addAnimator(new SharkUpperBodySwimAnimator<>(head, torso, leftArm, rightArm))
            .addAnimator(new SharkUpperBodyStandAnimator<>(head, torso, leftArm, rightArm));
   }

   public static <T extends ChangedEntity, M extends AdvancedHumanoidModel<T>> Consumer<HumanoidAnimator<T, M>> orcaUpperBody(
      ModelPart head, ModelPart torso, ModelPart leftArm, ModelPart rightArm
   ) {
      return animator -> animator.setupHands(1, leftArm, rightArm)
            .addAnimator(new HoldEntityAnimator<>(head, torso, leftArm, rightArm))
            .addAnimator(new SharkUpperBodyInitAnimator<>(head, torso, leftArm, rightArm))
            .addAnimator(new SharkUpperBodyCrouchAnimator<>(head, torso, leftArm, rightArm))
            .addAnimator(new SharkUpperBodyAttackAnimator<>(head, torso, leftArm, rightArm))
            .addAnimator(new OrcaUpperBodySwimAnimator<>(head, torso, leftArm, rightArm))
            .addAnimator(new SharkUpperBodyStandAnimator<>(head, torso, leftArm, rightArm));
   }

   public static <T extends ChangedEntity, M extends AdvancedHumanoidModel<T>> Consumer<HumanoidAnimator<T, M>> snakeUpperBody(
      ModelPart head, ModelPart torso, ModelPart leftArm, ModelPart rightArm
   ) {
      return animator -> animator.setupHands(1, leftArm, rightArm)
            .addAnimator(new HoldEntityAnimator<>(head, torso, leftArm, rightArm))
            .addAnimator(new SharkUpperBodyInitAnimator<>(head, torso, leftArm, rightArm))
            .addAnimator(new SharkUpperBodyCrouchAnimator<>(head, torso, leftArm, rightArm))
            .addAnimator(new SharkUpperBodyAttackAnimator<>(head, torso, leftArm, rightArm))
            .addAnimator(new SharkUpperBodyStandAnimator<>(head, torso, leftArm, rightArm));
   }

   public static <T extends ChangedEntity, M extends AdvancedHumanoidModel<T>> Consumer<HumanoidAnimator<T, M>> doubleArmUpperBody(
      ModelPart head, ModelPart torso, ModelPart upperLeftArm, ModelPart upperRightArm, ModelPart lowerLeftArm, ModelPart lowerRightArm
   ) {
      return animator -> animator.setupHands(1, upperLeftArm, upperRightArm)
            .addAnimator(new HoldEntityAnimator<>(head, torso, upperLeftArm, upperRightArm))
            .addAnimator(new HoldEntityAnimator<>(head, torso, lowerLeftArm, lowerRightArm))
            .addAnimator(new DoubleArmUpperBodyInitAnimator<>(head, torso, upperLeftArm, upperRightArm, lowerLeftArm, lowerRightArm))
            .addAnimator(new DoubleArmUpperBodyCrouchAnimator<>(head, torso, upperLeftArm, upperRightArm, lowerLeftArm, lowerRightArm))
            .addAnimator(new DoubleArmUpperBodyAttackAnimator<>(head, torso, upperLeftArm, upperRightArm, lowerLeftArm, lowerRightArm))
            .addAnimator(new DoubleArmUpperBodyStandAnimator<>(head, torso, upperLeftArm, upperRightArm, lowerLeftArm, lowerRightArm));
   }

   public static <T extends ChangedEntity, M extends AdvancedHumanoidModel<T>> Consumer<HumanoidAnimator<T, M>> tripleArmUpperBody(
      ModelPart head,
      ModelPart torso,
      ModelPart upperLeftArm,
      ModelPart upperRightArm,
      ModelPart middleLeftArm,
      ModelPart middleRightArm,
      ModelPart lowerLeftArm,
      ModelPart lowerRightArm
   ) {
      return animator -> animator.setupHands(1, upperLeftArm, upperRightArm)
            .addAnimator(new HoldEntityAnimator<>(head, torso, upperLeftArm, upperRightArm))
            .addAnimator(new HoldEntityAnimator<>(head, torso, middleLeftArm, middleRightArm))
            .addAnimator(new HoldEntityAnimator<>(head, torso, lowerLeftArm, lowerRightArm))
            .addAnimator(
               new TripleArmUpperBodyInitAnimator<>(head, torso, upperLeftArm, upperRightArm, middleLeftArm, middleRightArm, lowerLeftArm, lowerRightArm)
            )
            .addAnimator(
               new TripleArmUpperBodyCrouchAnimator<>(head, torso, upperLeftArm, upperRightArm, middleLeftArm, middleRightArm, lowerLeftArm, lowerRightArm)
            )
            .addAnimator(
               new TripleArmUpperBodyAttackAnimator<>(head, torso, upperLeftArm, upperRightArm, middleLeftArm, middleRightArm, lowerLeftArm, lowerRightArm)
            )
            .addAnimator(
               new TripleArmUpperBodyStandAnimator<>(head, torso, upperLeftArm, upperRightArm, middleLeftArm, middleRightArm, lowerLeftArm, lowerRightArm)
            );
   }

   public static <T extends ChangedEntity, M extends AdvancedHumanoidModel<T>> Consumer<HumanoidAnimator<T, M>> aquaticUpperBody(
      ModelPart head, ModelPart leftArm, ModelPart rightArm
   ) {
      return animator -> animator.addAnimator(new AquaticArmSwimAnimator<>(leftArm, rightArm)).addAnimator(new AquaticHeadInitAnimator<>(head));
   }

   public static <T extends ChangedEntity, M extends AdvancedHumanoidModel<T>> Consumer<HumanoidAnimator<T, M>> taurUpperBody(
      ModelPart head, ModelPart torso, ModelPart leftArm, ModelPart rightArm
   ) {
      return animator -> animator.setupHands(1, leftArm, rightArm)
            .addAnimator(new HoldEntityAnimator<>(head, torso, leftArm, rightArm))
            .addAnimator(new TaurUpperBodyInitAnimator<>(head, torso, leftArm, rightArm))
            .addAnimator(new TaurUpperBodyCrouchAnimator<>(head, torso, leftArm, rightArm))
            .addAnimator(new TaurUpperBodyAttackAnimator<>(head, torso, leftArm, rightArm))
            .addAnimator(new TaurUpperBodyStandAnimator<>(head, torso, leftArm, rightArm))
            .addAnimator(new TaurUpperBodyJumpAnimator<>(head, torso, leftArm, rightArm))
            .addCameraAnimator(new TaurCameraJumpAnimator<>());
   }

   public static <T extends ChangedEntity, M extends AdvancedHumanoidModel<T>> Consumer<HumanoidAnimator<T, M>> birdUpperBody(
      ModelPart head, ModelPart torso, ModelPart leftArm, ModelPart rightArm
   ) {
      return animator -> animator.setupHands(1, leftArm, rightArm)
            .addAnimator(new HoldEntityAnimator<>(head, torso, leftArm, rightArm))
            .addAnimator(new WingedDragonUpperBodyInitAnimator<>(head, torso, leftArm, rightArm))
            .addAnimator(new BirdUpperBodyCreativeFlyAnimator<>(head, torso, leftArm, rightArm))
            .addAnimator(new DragonUpperBodyCrouchAnimator<>(head, torso, leftArm, rightArm))
            .addAnimator(new DragonUpperBodyAttackAnimator<>(head, torso, leftArm, rightArm))
            .addAnimator(new DragonUpperBodyStandAnimator<>(head, torso, leftArm, rightArm));
   }

   public static <T extends ChangedEntity, M extends AdvancedHumanoidModel<T>> Consumer<HumanoidAnimator<T, M>> aquaticTail(
      ModelPart tail, List<ModelPart> tailJoints
   ) {
      return animator -> animator.addAnimator(new AquaticTailInitAnimator<>(tail, tailJoints))
            .addAnimator(new AquaticTailSwimAnimator<>(tail, tailJoints))
            .addAnimator(new TailCrouchAnimator<>(tail, tailJoints))
            .addAnimator(new TailRideAnimator<>(tail, tailJoints))
            .addAnimator(new TailSleepAnimator<>(tail, tailJoints))
            .addAnimator(new TailFallFlyAnimator<>(tail, tailJoints));
   }

   public static <T extends ChangedEntity, M extends AdvancedHumanoidModel<T>> Consumer<HumanoidAnimator<T, M>> noSwimOrSleepTail(
      ModelPart tail, List<ModelPart> tailJoints
   ) {
      return animator -> animator.addAnimator(new TailInitAnimator<>(tail, tailJoints))
            .addAnimator(new TailCrouchAnimator<>(tail, tailJoints))
            .addAnimator(new TailRideAnimator<>(tail, tailJoints));
   }

   public static <T extends ChangedEntity, M extends AdvancedHumanoidModel<T>> Consumer<HumanoidAnimator<T, M>> standardTail(
      ModelPart tail, List<ModelPart> tailJoints
   ) {
      return animator -> animator.addAnimator(new TailInitAnimator<>(tail, tailJoints))
            .addAnimator(new TailSwimAnimator<>(tail, tailJoints))
            .addAnimator(new TailCrouchAnimator<>(tail, tailJoints))
            .addAnimator(new TailRideAnimator<>(tail, tailJoints))
            .addAnimator(new TailSleepAnimator<>(tail, tailJoints))
            .addAnimator(new TailFallFlyAnimator<>(tail, tailJoints));
   }

   public static <T extends ChangedEntity, M extends AdvancedHumanoidModel<T>> Consumer<HumanoidAnimator<T, M>> wolfTail(
      ModelPart tail, List<ModelPart> tailJoints
   ) {
      return animator -> animator.addAnimator(new WolfTailInitAnimator<>(tail, tailJoints))
            .addAnimator(new TailSwimAnimator<>(tail, tailJoints))
            .addAnimator(new TailCrouchAnimator<>(tail, tailJoints))
            .addAnimator(new TailRideAnimator<>(tail, tailJoints))
            .addAnimator(new TailSleepAnimator<>(tail, tailJoints))
            .addAnimator(new TailFallFlyAnimator<>(tail, tailJoints));
   }

   public static <T extends ChangedEntity, M extends AdvancedHumanoidModel<T>> Consumer<HumanoidAnimator<T, M>> catTail(
      ModelPart tail, List<ModelPart> tailJoints
   ) {
      return animator -> animator.addAnimator(new CatTailInitAnimator<>(tail, tailJoints))
            .addAnimator(new TailSwimAnimator<>(tail, tailJoints))
            .addAnimator(new TailCrouchAnimator<>(tail, tailJoints))
            .addAnimator(new TailRideAnimator<>(tail, tailJoints))
            .addAnimator(new TailSleepAnimator<>(tail, tailJoints))
            .addAnimator(new TailFallFlyAnimator<>(tail, tailJoints));
   }

   public static <T extends ChangedEntity, M extends AdvancedHumanoidModel<T>> Consumer<HumanoidAnimator<T, M>> dragonTail(
      ModelPart tail, List<ModelPart> tailJoints
   ) {
      return animator -> animator.addAnimator(new DragonTailInitAnimator<>(tail, tailJoints))
            .addAnimator(new TailSwimAnimator<>(tail, tailJoints))
            .addAnimator(new TailCrouchAnimator<>(tail, tailJoints))
            .addAnimator(new TailRideAnimator<>(tail, tailJoints))
            .addAnimator(new TailSleepAnimator<>(tail, tailJoints))
            .addAnimator(new TailFallFlyAnimator<>(tail, tailJoints));
   }

   public static <T extends ChangedEntity, M extends AdvancedHumanoidModel<T>> Consumer<HumanoidAnimator<T, M>> sharkTail(
      ModelPart tail, List<ModelPart> tailJoints
   ) {
      return animator -> animator.addAnimator(new SharkTailInitAnimator<>(tail, tailJoints))
            .addAnimator(new SharkTailSwimAnimator<>(tail, tailJoints))
            .addAnimator(new TailCrouchAnimator<>(tail, tailJoints))
            .addAnimator(new TailRideAnimator<>(tail, tailJoints))
            .addAnimator(new TailSleepAnimator<>(tail, tailJoints))
            .addAnimator(new TailFallFlyAnimator<>(tail, tailJoints));
   }

   public static <T extends ChangedEntity, M extends AdvancedHumanoidModel<T>> Consumer<HumanoidAnimator<T, M>> orcaTail(
      ModelPart tail, List<ModelPart> tailJoints
   ) {
      return animator -> animator.addAnimator(new SharkTailInitAnimator<>(tail, tailJoints))
            .addAnimator(new OrcaTailSwimAnimator<>(tail, tailJoints))
            .addAnimator(new TailCrouchAnimator<>(tail, tailJoints))
            .addAnimator(new TailRideAnimator<>(tail, tailJoints))
            .addAnimator(new TailSleepAnimator<>(tail, tailJoints))
            .addAnimator(new TailFallFlyAnimator<>(tail, tailJoints));
   }

   public static <T extends ChangedEntity, M extends AdvancedHumanoidModel<T>> Consumer<HumanoidAnimator<T, M>> squidDogTentacles(
      List<ModelPart> upperLeftTentacle, List<ModelPart> upperRightTentacle, List<ModelPart> lowerLeftTentacle, List<ModelPart> lowerRightTentacle
   ) {
      return animator -> animator.addAnimator(new SquidDogTentaclesInitAnimator<>(upperLeftTentacle, upperRightTentacle, lowerLeftTentacle, lowerRightTentacle))
            .addAnimator(new SquidDogTentaclesSwimAnimator<>(upperLeftTentacle, upperRightTentacle, lowerLeftTentacle, lowerRightTentacle))
            .addAnimator(new SquidDogTentaclesBobAnimator<>(upperLeftTentacle, upperRightTentacle, lowerLeftTentacle, lowerRightTentacle));
   }

   public static <T extends ChangedEntity, M extends AdvancedHumanoidModel<T>> Consumer<HumanoidAnimator<T, M>> wolfEars(ModelPart leftEar, ModelPart rightEar) {
      return animator -> animator.addAnimator(new WolfEarsInitAnimator<>(leftEar, rightEar));
   }

   public static <T extends ChangedEntity, M extends AdvancedHumanoidModel<T>> Consumer<HumanoidAnimator<T, M>> catEars(ModelPart leftEar, ModelPart rightEar) {
      return animator -> animator.addAnimator(new CatEarsInitAnimator<>(leftEar, rightEar));
   }

   public static <T extends ChangedEntity, M extends AdvancedHumanoidModel<T>> Consumer<HumanoidAnimator<T, M>> beeAntennae(
      ModelPart leftAntennae, ModelPart rightAntennae
   ) {
      return animator -> animator.addAnimator(new BeeAntennaeInitAnimator<>(leftAntennae, rightAntennae));
   }

   public static <T extends ChangedEntity, M extends AdvancedHumanoidModel<T>> Consumer<HumanoidAnimator<T, M>> wingedOld(
      ModelPart leftWing, ModelPart rightWing
   ) {
      return animator -> animator.addAnimator(new WingInitAnimator<>(leftWing, rightWing)).addAnimator(new WingFallFlyAnimator<>(leftWing, rightWing));
   }

   public static <T extends ChangedEntity, M extends AdvancedHumanoidModel<T>> Consumer<HumanoidAnimator<T, M>> wingedV2(
      ModelPart leftWingRoot, ModelPart leftWingBone1, ModelPart leftWingBone2, ModelPart rightWingRoot, ModelPart rightWingBone1, ModelPart rightWingBone2
   ) {
      return animator -> animator.addAnimator(
               new WingInitAnimatorV2<>(leftWingRoot, leftWingBone1, leftWingBone2, rightWingRoot, rightWingBone1, rightWingBone2)
            )
            .addAnimator(new WingFallFlyAnimatorV2<>(leftWingRoot, leftWingBone1, leftWingBone2, rightWingRoot, rightWingBone1, rightWingBone2));
   }

   public static <T extends ChangedEntity, M extends AdvancedHumanoidModel<T>> Consumer<HumanoidAnimator<T, M>> legacyWinged(
      ModelPart leftWingRoot, ModelPart leftWingBone1, ModelPart leftWingBone2, ModelPart rightWingRoot, ModelPart rightWingBone1, ModelPart rightWingBone2
   ) {
      return animator -> animator.addAnimator(
               new LegacyWingInitAnimator<>(leftWingRoot, leftWingBone1, leftWingBone2, rightWingRoot, rightWingBone1, rightWingBone2)
            )
            .addAnimator(new LegacyWingFallFlyAnimator<>(leftWingRoot, leftWingBone1, leftWingBone2, rightWingRoot, rightWingBone1, rightWingBone2));
   }

   public static <T extends ChangedEntity, M extends AdvancedHumanoidModel<T>> Consumer<HumanoidAnimator<T, M>> dragonWinged(
      ModelPart leftWingRoot, ModelPart leftWingBone1, ModelPart leftWingBone2, ModelPart rightWingRoot, ModelPart rightWingBone1, ModelPart rightWingBone2
   ) {
      return animator -> animator.addAnimator(
               new DragonWingInitAnimator<>(leftWingRoot, leftWingBone1, leftWingBone2, rightWingRoot, rightWingBone1, rightWingBone2)
            )
            .addAnimator(new DragonWingCreativeFlyAnimator<>(leftWingRoot, leftWingBone1, leftWingBone2, rightWingRoot, rightWingBone1, rightWingBone2))
            .addAnimator(new DragonWingFallFlyAnimator<>(leftWingRoot, leftWingBone1, leftWingBone2, rightWingRoot, rightWingBone1, rightWingBone2));
   }

   public static <T extends ChangedEntity, M extends AdvancedHumanoidModel<T>> Consumer<HumanoidAnimator<T, M>> armSetTwo(
      ModelPart leftArm, ModelPart rightArm, ModelPart leftArm2, ModelPart rightArm2
   ) {
      return animator -> animator.setupHandsOld(2, leftArm2, rightArm2)
            .addAnimator(new ArmSetTwoBobAnimator<>(leftArm, rightArm, leftArm2, rightArm2))
            .addAnimator(new ArmSetTwoCrouchAnimator<>(leftArm, rightArm, leftArm2, rightArm2))
            .addAnimator(new ArmSetTwoFinalAnimator<>(leftArm, rightArm, leftArm2, rightArm2))
            .addAnimator(new ArmSetTwoStandAnimator<>(leftArm, rightArm, leftArm2, rightArm2));
   }

   public static <T extends ChangedEntity, M extends AdvancedHumanoidModel<T>> Consumer<HumanoidAnimator<T, M>> armSetThree(
      ModelPart leftArm, ModelPart rightArm, ModelPart leftArm3, ModelPart rightArm3
   ) {
      return animator -> animator.setupHandsOld(3, leftArm3, rightArm3)
            .addAnimator(new ArmSetThreeBobAnimator<>(leftArm, rightArm, leftArm3, rightArm3))
            .addAnimator(new ArmSetThreeFinalAnimator<>(leftArm, rightArm, leftArm3, rightArm3));
   }

   public static <T extends ChangedEntity, M extends AdvancedHumanoidModel<T>> Consumer<HumanoidAnimator<T, M>> wolfLikeOld(
      ModelPart head, ModelPart torso, ModelPart leftArm, ModelPart rightArm, ModelPart tail, List<ModelPart> tailJoints, ModelPart leftLeg, ModelPart rightLeg
   ) {
      return animator -> animator.addPreset(bipedal(leftLeg, rightLeg))
            .addPreset(upperBody(head, torso, leftArm, rightArm))
            .addPreset(standardTail(tail, tailJoints))
            .addAnimator(new HeadInitAnimator<>(head))
            .addAnimator(new ArmSwimAnimator<>(leftArm, rightArm))
            .addAnimator(new ArmBobAnimator<>(leftArm, rightArm))
            .addAnimator(new ArmRideAnimator<>(leftArm, rightArm));
   }

   public static <T extends ChangedEntity, M extends AdvancedHumanoidModel<T>> Consumer<HumanoidAnimator<T, M>> wolfLikeArmor(
      ModelPart head,
      ModelPart torso,
      ModelPart leftArm,
      ModelPart rightArm,
      ModelPart leftLeg,
      ModelPart leftLegLower,
      ModelPart leftFoot,
      ModelPart leftPad,
      ModelPart rightLeg,
      ModelPart rightLegLower,
      ModelPart rightFoot,
      ModelPart rightPad
   ) {
      return animator -> animator.addPreset(wolfBipedal(leftLeg, leftLegLower, leftFoot, leftPad, rightLeg, rightLegLower, rightFoot, rightPad))
            .addPreset(wolfUpperBody(head, torso, leftArm, rightArm))
            .addAnimator(new WolfHeadInitAnimator<>(head))
            .addAnimator(new ArmSwimAnimator<>(leftArm, rightArm))
            .addAnimator(new ArmBobAnimator<>(leftArm, rightArm))
            .addAnimator(new ArmRideAnimator<>(leftArm, rightArm));
   }

   public static <T extends ChangedEntity, M extends AdvancedHumanoidModel<T>> Consumer<HumanoidAnimator<T, M>> humanLike(
      ModelPart head, ModelPart torso, ModelPart leftArm, ModelPart rightArm, ModelPart leftLeg, ModelPart rightLeg
   ) {
      return animator -> animator.addPreset(humanBipedal(leftLeg, rightLeg))
            .addPreset(humanUpperBody(head, torso, leftArm, rightArm))
            .addAnimator(new HeadInitAnimator<>(head))
            .addAnimator(new ArmSwimAnimator<>(leftArm, rightArm))
            .addAnimator(new ArmBobAnimator<>(leftArm, rightArm))
            .addAnimator(new ArmRideAnimator<>(leftArm, rightArm));
   }

   public static <T extends ChangedEntity, M extends AdvancedHumanoidModel<T>> Consumer<HumanoidAnimator<T, M>> wolfLike(
      ModelPart head,
      ModelPart leftEar,
      ModelPart rightEar,
      ModelPart torso,
      ModelPart leftArm,
      ModelPart rightArm,
      ModelPart tail,
      List<ModelPart> tailJoints,
      ModelPart leftLeg,
      ModelPart leftLegLower,
      ModelPart leftFoot,
      ModelPart leftPad,
      ModelPart rightLeg,
      ModelPart rightLegLower,
      ModelPart rightFoot,
      ModelPart rightPad
   ) {
      return animator -> animator.addPreset(wolfBipedal(leftLeg, leftLegLower, leftFoot, leftPad, rightLeg, rightLegLower, rightFoot, rightPad))
            .addPreset(wolfUpperBody(head, torso, leftArm, rightArm))
            .addPreset(wolfTail(tail, tailJoints))
            .addPreset(wolfEars(leftEar, rightEar))
            .addAnimator(new WolfHeadInitAnimator<>(head))
            .addAnimator(new ArmSwimAnimator<>(leftArm, rightArm))
            .addAnimator(new ArmBobAnimator<>(leftArm, rightArm))
            .addAnimator(new ArmRideAnimator<>(leftArm, rightArm));
   }

   public static <T extends ChangedEntity, M extends AdvancedHumanoidModel<T>> Consumer<HumanoidAnimator<T, M>> catLikeArmor(
      ModelPart head,
      ModelPart torso,
      ModelPart leftArm,
      ModelPart rightArm,
      ModelPart leftLeg,
      ModelPart leftLegLower,
      ModelPart leftFoot,
      ModelPart leftPad,
      ModelPart rightLeg,
      ModelPart rightLegLower,
      ModelPart rightFoot,
      ModelPart rightPad
   ) {
      return animator -> animator.addPreset(catBipedal(leftLeg, leftLegLower, leftFoot, leftPad, rightLeg, rightLegLower, rightFoot, rightPad))
            .addPreset(catUpperBody(head, torso, leftArm, rightArm))
            .addAnimator(new CatHeadInitAnimator<>(head))
            .addAnimator(new ArmSwimAnimator<>(leftArm, rightArm))
            .addAnimator(new ArmBobAnimator<>(leftArm, rightArm))
            .addAnimator(new ArmRideAnimator<>(leftArm, rightArm));
   }

   public static <T extends ChangedEntity, M extends AdvancedHumanoidModel<T>> Consumer<HumanoidAnimator<T, M>> catLike(
      ModelPart head,
      ModelPart leftEar,
      ModelPart rightEar,
      ModelPart torso,
      ModelPart leftArm,
      ModelPart rightArm,
      ModelPart tail,
      List<ModelPart> tailJoints,
      ModelPart leftLeg,
      ModelPart leftLegLower,
      ModelPart leftFoot,
      ModelPart leftPad,
      ModelPart rightLeg,
      ModelPart rightLegLower,
      ModelPart rightFoot,
      ModelPart rightPad
   ) {
      return animator -> animator.addPreset(catBipedal(leftLeg, leftLegLower, leftFoot, leftPad, rightLeg, rightLegLower, rightFoot, rightPad))
            .addPreset(catUpperBody(head, torso, leftArm, rightArm))
            .addPreset(catTail(tail, tailJoints))
            .addPreset(catEars(leftEar, rightEar))
            .addAnimator(new CatHeadInitAnimator<>(head))
            .addAnimator(new ArmSwimAnimator<>(leftArm, rightArm))
            .addAnimator(new ArmBobAnimator<>(leftArm, rightArm))
            .addAnimator(new ArmRideAnimator<>(leftArm, rightArm));
   }

   public static <T extends ChangedEntity, M extends AdvancedHumanoidModel<T>> Consumer<HumanoidAnimator<T, M>> deerLikeArmor(
      ModelPart head,
      ModelPart torso,
      ModelPart leftArm,
      ModelPart rightArm,
      ModelPart tail,
      List<ModelPart> tailJoints,
      ModelPart leftLeg,
      ModelPart leftLegLower,
      ModelPart leftFoot,
      ModelPart leftPad,
      ModelPart rightLeg,
      ModelPart rightLegLower,
      ModelPart rightFoot,
      ModelPart rightPad
   ) {
      return animator -> animator.addPreset(wolfBipedal(leftLeg, leftLegLower, leftFoot, leftPad, rightLeg, rightLegLower, rightFoot, rightPad))
            .addPreset(wolfUpperBody(head, torso, leftArm, rightArm))
            .addPreset(wolfTail(tail, tailJoints))
            .addAnimator(new WolfHeadInitAnimator<>(head))
            .addAnimator(new ArmSwimAnimator<>(leftArm, rightArm))
            .addAnimator(new ArmBobAnimator<>(leftArm, rightArm))
            .addAnimator(new ArmRideAnimator<>(leftArm, rightArm));
   }

   public static <T extends ChangedEntity, M extends AdvancedHumanoidModel<T>> Consumer<HumanoidAnimator<T, M>> deerLike(
      ModelPart head,
      ModelPart leftEar,
      ModelPart rightEar,
      ModelPart torso,
      ModelPart leftArm,
      ModelPart rightArm,
      ModelPart tail,
      List<ModelPart> tailJoints,
      ModelPart leftLeg,
      ModelPart leftLegLower,
      ModelPart leftFoot,
      ModelPart leftPad,
      ModelPart rightLeg,
      ModelPart rightLegLower,
      ModelPart rightFoot,
      ModelPart rightPad
   ) {
      return animator -> animator.addPreset(wolfBipedal(leftLeg, leftLegLower, leftFoot, leftPad, rightLeg, rightLegLower, rightFoot, rightPad))
            .addPreset(wolfUpperBody(head, torso, leftArm, rightArm))
            .addPreset(wolfTail(tail, tailJoints))
            .addAnimator(new WolfHeadInitAnimator<>(head))
            .addAnimator(new ArmSwimAnimator<>(leftArm, rightArm))
            .addAnimator(new ArmBobAnimator<>(leftArm, rightArm))
            .addAnimator(new ArmRideAnimator<>(leftArm, rightArm));
   }

   public static <T extends ChangedEntity, M extends AdvancedHumanoidModel<T>> Consumer<HumanoidAnimator<T, M>> dragonLike(
      ModelPart head,
      ModelPart torso,
      ModelPart leftArm,
      ModelPart rightArm,
      ModelPart tail,
      List<ModelPart> tailJoints,
      ModelPart leftLeg,
      ModelPart leftLegLower,
      ModelPart leftFoot,
      ModelPart leftPad,
      ModelPart rightLeg,
      ModelPart rightLegLower,
      ModelPart rightFoot,
      ModelPart rightPad
   ) {
      return animator -> animator.addPreset(dragonBipedal(leftLeg, leftLegLower, leftFoot, leftPad, rightLeg, rightLegLower, rightFoot, rightPad))
            .addPreset(dragonUpperBody(head, torso, leftArm, rightArm))
            .addPreset(dragonTail(tail, tailJoints))
            .addAnimator(new DragonHeadInitAnimator<>(head))
            .addAnimator(new ArmSwimAnimator<>(leftArm, rightArm))
            .addAnimator(new ArmBobAnimator<>(leftArm, rightArm))
            .addAnimator(new ArmRideAnimator<>(leftArm, rightArm));
   }

   public static <T extends ChangedEntity, M extends AdvancedHumanoidModel<T>> Consumer<HumanoidAnimator<T, M>> bigTailDragonLike(
      ModelPart head,
      ModelPart torso,
      ModelPart leftArm,
      ModelPart rightArm,
      ModelPart tail,
      List<ModelPart> tailJoints,
      ModelPart leftLeg,
      ModelPart leftLegLower,
      ModelPart leftFoot,
      ModelPart leftPad,
      ModelPart rightLeg,
      ModelPart rightLegLower,
      ModelPart rightFoot,
      ModelPart rightPad
   ) {
      return animator -> animator.addPreset(dragonBipedal(leftLeg, leftLegLower, leftFoot, leftPad, rightLeg, rightLegLower, rightFoot, rightPad))
            .addPreset(dragonUpperBody(head, torso, leftArm, rightArm))
            .addPreset(dragonTail(tail, tailJoints))
            .addAnimator(new DragonHeadInitAnimator<>(head))
            .addAnimator(new ArmSwimAnimator<>(leftArm, rightArm))
            .addAnimator(new ArmBobAnimator<>(leftArm, rightArm))
            .addAnimator(new ArmRideAnimator<>(leftArm, rightArm));
   }

   public static <T extends ChangedEntity, M extends AdvancedHumanoidModel<T>> Consumer<HumanoidAnimator<T, M>> wingedDragonLike(
      ModelPart head,
      ModelPart torso,
      ModelPart leftArm,
      ModelPart rightArm,
      ModelPart tail,
      List<ModelPart> tailJoints,
      ModelPart leftLeg,
      ModelPart leftLegLower,
      ModelPart leftFoot,
      ModelPart leftPad,
      ModelPart rightLeg,
      ModelPart rightLegLower,
      ModelPart rightFoot,
      ModelPart rightPad,
      ModelPart leftWingRoot,
      ModelPart leftWingBone1,
      ModelPart leftWingBone2,
      ModelPart rightWingRoot,
      ModelPart rightWingBone1,
      ModelPart rightWingBone2
   ) {
      return animator -> animator.addPreset(dragonBipedal(leftLeg, leftLegLower, leftFoot, leftPad, rightLeg, rightLegLower, rightFoot, rightPad))
            .addPreset(dragonWingedUpperBody(head, torso, leftArm, rightArm))
            .addPreset(dragonTail(tail, tailJoints))
            .addPreset(dragonWinged(leftWingRoot, leftWingBone1, leftWingBone2, rightWingRoot, rightWingBone1, rightWingBone2))
            .addAnimator(new DragonBipedalCreativeFlyAnimator<>(leftLeg, leftLegLower, leftFoot, leftPad, rightLeg, rightLegLower, rightFoot, rightPad))
            .addAnimator(new DragonTailCreativeFlyAnimator<>(tail, tailJoints))
            .addAnimator(new DragonHeadCreativeFlyAnimator<>(head))
            .addAnimator(new DragonHeadInitAnimator<>(head))
            .addAnimator(new ArmSwimAnimator<>(leftArm, rightArm))
            .addAnimator(new ArmBobAnimator<>(leftArm, rightArm))
            .addAnimator(new ArmRideAnimator<>(leftArm, rightArm))
            .addCameraAnimator(new DragonCameraCreativeFlyAnimator<>());
   }

   public static <T extends ChangedEntity, M extends AdvancedHumanoidModel<T>> Consumer<HumanoidAnimator<T, M>> squidDogLikeArmor(
      ModelPart head,
      ModelPart torso,
      ModelPart upperLeftArm,
      ModelPart upperRightArm,
      ModelPart lowerLeftArm,
      ModelPart lowerRightArm,
      List<ModelPart> upperLeftTentacle,
      List<ModelPart> upperRightTentacle,
      List<ModelPart> lowerLeftTentacle,
      List<ModelPart> lowerRightTentacle,
      ModelPart leftLeg,
      ModelPart leftLegLower,
      ModelPart leftFoot,
      ModelPart leftPad,
      ModelPart rightLeg,
      ModelPart rightLegLower,
      ModelPart rightFoot,
      ModelPart rightPad
   ) {
      return animator -> animator.addPreset(wolfBipedal(leftLeg, leftLegLower, leftFoot, leftPad, rightLeg, rightLegLower, rightFoot, rightPad))
            .addPreset(doubleArmUpperBody(head, torso, upperLeftArm, upperRightArm, lowerLeftArm, lowerRightArm))
            .addPreset(squidDogTentacles(upperLeftTentacle, upperRightTentacle, lowerLeftTentacle, lowerRightTentacle))
            .addAnimator(new WolfHeadInitAnimator<>(head))
            .addAnimator(new ArmSwimAnimator<>(upperLeftArm, upperRightArm))
            .addAnimator(new DoubleArmBobAnimator<>(upperLeftArm, upperRightArm, lowerLeftArm, lowerRightArm))
            .addAnimator(new ArmRideAnimator<>(upperLeftArm, upperRightArm));
   }

   public static <T extends ChangedEntity, M extends AdvancedHumanoidModel<T>> Consumer<HumanoidAnimator<T, M>> squidDogLike(
      ModelPart head,
      ModelPart leftEar,
      ModelPart rightEar,
      ModelPart torso,
      ModelPart upperLeftArm,
      ModelPart upperRightArm,
      ModelPart lowerLeftArm,
      ModelPart lowerRightArm,
      ModelPart tail,
      List<ModelPart> tailJoints,
      List<ModelPart> upperLeftTentacle,
      List<ModelPart> upperRightTentacle,
      List<ModelPart> lowerLeftTentacle,
      List<ModelPart> lowerRightTentacle,
      ModelPart leftLeg,
      ModelPart leftLegLower,
      ModelPart leftFoot,
      ModelPart leftPad,
      ModelPart rightLeg,
      ModelPart rightLegLower,
      ModelPart rightFoot,
      ModelPart rightPad
   ) {
      return animator -> animator.addPreset(wolfBipedal(leftLeg, leftLegLower, leftFoot, leftPad, rightLeg, rightLegLower, rightFoot, rightPad))
            .addPreset(doubleArmUpperBody(head, torso, upperLeftArm, upperRightArm, lowerLeftArm, lowerRightArm))
            .addPreset(wolfTail(tail, tailJoints))
            .addPreset(wolfEars(leftEar, rightEar))
            .addPreset(squidDogTentacles(upperLeftTentacle, upperRightTentacle, lowerLeftTentacle, lowerRightTentacle))
            .addAnimator(new WolfHeadInitAnimator<>(head))
            .addAnimator(new ArmSwimAnimator<>(upperLeftArm, upperRightArm))
            .addAnimator(new DoubleArmBobAnimator<>(upperLeftArm, upperRightArm, lowerLeftArm, lowerRightArm))
            .addAnimator(new ArmRideAnimator<>(upperLeftArm, upperRightArm));
   }

   public static <T extends ChangedEntity, M extends AdvancedHumanoidModel<T>> Consumer<HumanoidAnimator<T, M>> mothLike(
      ModelPart head,
      ModelPart torso,
      ModelPart leftArm,
      ModelPart rightArm,
      ModelPart tail,
      List<ModelPart> tailJoints,
      ModelPart leftWing,
      ModelPart rightWing,
      ModelPart leftLeg,
      ModelPart leftLegLower,
      ModelPart leftFoot,
      ModelPart leftPad,
      ModelPart rightLeg,
      ModelPart rightLegLower,
      ModelPart rightFoot,
      ModelPart rightPad
   ) {
      return animator -> animator.addPreset(dragonBipedal(leftLeg, leftLegLower, leftFoot, leftPad, rightLeg, rightLegLower, rightFoot, rightPad))
            .addPreset(dragonUpperBody(head, torso, leftArm, rightArm))
            .addPreset(dragonTail(tail, tailJoints))
            .addAnimator(new WolfHeadInitAnimator<>(head))
            .addAnimator(new BeeWingInitAnimator<>(leftWing, rightWing))
            .addAnimator(new ArmSwimAnimator<>(leftArm, rightArm))
            .addAnimator(new ArmBobAnimator<>(leftArm, rightArm))
            .addAnimator(new ArmRideAnimator<>(leftArm, rightArm));
   }

   public static <T extends ChangedEntity, M extends AdvancedHumanoidModel<T>> Consumer<HumanoidAnimator<T, M>> mothLikeArmor(
      ModelPart head,
      ModelPart torso,
      ModelPart leftArm,
      ModelPart rightArm,
      ModelPart tail,
      List<ModelPart> tailJoints,
      ModelPart leftLeg,
      ModelPart leftLegLower,
      ModelPart leftFoot,
      ModelPart leftPad,
      ModelPart rightLeg,
      ModelPart rightLegLower,
      ModelPart rightFoot,
      ModelPart rightPad
   ) {
      return animator -> animator.addPreset(dragonBipedal(leftLeg, leftLegLower, leftFoot, leftPad, rightLeg, rightLegLower, rightFoot, rightPad))
            .addPreset(dragonUpperBody(head, torso, leftArm, rightArm))
            .addPreset(dragonTail(tail, tailJoints))
            .addAnimator(new WolfHeadInitAnimator<>(head))
            .addAnimator(new ArmSwimAnimator<>(leftArm, rightArm))
            .addAnimator(new ArmBobAnimator<>(leftArm, rightArm))
            .addAnimator(new ArmRideAnimator<>(leftArm, rightArm));
   }

   public static <T extends ChangedEntity, M extends AdvancedHumanoidModel<T>> Consumer<HumanoidAnimator<T, M>> beeLike(
      ModelPart head,
      ModelPart leftAntennae,
      ModelPart rightAntennae,
      ModelPart torso,
      ModelPart upperLeftArm,
      ModelPart upperRightArm,
      ModelPart lowerLeftArm,
      ModelPart lowerRightArm,
      ModelPart tail,
      List<ModelPart> tailJoints,
      ModelPart leftWing,
      ModelPart rightWing,
      ModelPart leftLeg,
      ModelPart leftLegLower,
      ModelPart leftFoot,
      ModelPart leftPad,
      ModelPart rightLeg,
      ModelPart rightLegLower,
      ModelPart rightFoot,
      ModelPart rightPad
   ) {
      return animator -> animator.addPreset(dragonBipedal(leftLeg, leftLegLower, leftFoot, leftPad, rightLeg, rightLegLower, rightFoot, rightPad))
            .addPreset(doubleArmUpperBody(head, torso, upperLeftArm, upperRightArm, lowerLeftArm, lowerRightArm))
            .addPreset(dragonTail(tail, tailJoints))
            .addPreset(beeAntennae(leftAntennae, rightAntennae))
            .addAnimator(new WolfHeadInitAnimator<>(head))
            .addAnimator(new BeeWingInitAnimator<>(leftWing, rightWing))
            .addAnimator(new ArmSwimAnimator<>(upperLeftArm, upperRightArm))
            .addAnimator(new DoubleArmBobAnimator<>(upperLeftArm, upperRightArm, lowerLeftArm, lowerRightArm))
            .addAnimator(new ArmRideAnimator<>(upperLeftArm, upperRightArm));
   }

   public static <T extends ChangedEntity, M extends AdvancedHumanoidModel<T>> Consumer<HumanoidAnimator<T, M>> beeLikeArmor(
      ModelPart head,
      ModelPart torso,
      ModelPart upperLeftArm,
      ModelPart upperRightArm,
      ModelPart lowerLeftArm,
      ModelPart lowerRightArm,
      ModelPart tail,
      List<ModelPart> tailJoints,
      ModelPart leftLeg,
      ModelPart leftLegLower,
      ModelPart leftFoot,
      ModelPart leftPad,
      ModelPart rightLeg,
      ModelPart rightLegLower,
      ModelPart rightFoot,
      ModelPart rightPad
   ) {
      return animator -> animator.addPreset(dragonBipedal(leftLeg, leftLegLower, leftFoot, leftPad, rightLeg, rightLegLower, rightFoot, rightPad))
            .addPreset(doubleArmUpperBody(head, torso, upperLeftArm, upperRightArm, lowerLeftArm, lowerRightArm))
            .addPreset(dragonTail(tail, tailJoints))
            .addAnimator(new WolfHeadInitAnimator<>(head))
            .addAnimator(new ArmSwimAnimator<>(upperLeftArm, upperRightArm))
            .addAnimator(new DoubleArmBobAnimator<>(upperLeftArm, upperRightArm, lowerLeftArm, lowerRightArm))
            .addAnimator(new ArmRideAnimator<>(upperLeftArm, upperRightArm));
   }

   public static <T extends ChangedEntity, M extends AdvancedHumanoidModel<T>> Consumer<HumanoidAnimator<T, M>> stigerLike(
      ModelPart head,
      ModelPart leftEar,
      ModelPart rightEar,
      ModelPart torso,
      ModelPart upperLeftArm,
      ModelPart upperRightArm,
      ModelPart middleLeftArm,
      ModelPart middleRightArm,
      ModelPart lowerLeftArm,
      ModelPart lowerRightArm,
      ModelPart tail,
      List<ModelPart> tailJoints,
      ModelPart leftLeg,
      ModelPart leftLegLower,
      ModelPart leftFoot,
      ModelPart leftPad,
      ModelPart rightLeg,
      ModelPart rightLegLower,
      ModelPart rightFoot,
      ModelPart rightPad
   ) {
      return animator -> animator.addPreset(dragonBipedal(leftLeg, leftLegLower, leftFoot, leftPad, rightLeg, rightLegLower, rightFoot, rightPad))
            .addPreset(tripleArmUpperBody(head, torso, upperLeftArm, upperRightArm, middleLeftArm, middleRightArm, lowerLeftArm, lowerRightArm))
            .addPreset(dragonTail(tail, tailJoints))
            .addPreset(catEars(leftEar, rightEar))
            .addAnimator(new WolfHeadInitAnimator<>(head))
            .addAnimator(new ArmSwimAnimator<>(upperLeftArm, upperRightArm))
            .addAnimator(new DoubleArmBobAnimator<>(upperLeftArm, upperRightArm, lowerLeftArm, lowerRightArm))
            .addAnimator(new ArmRideAnimator<>(upperLeftArm, upperRightArm));
   }

   public static <T extends ChangedEntity, M extends AdvancedHumanoidModel<T>> Consumer<HumanoidAnimator<T, M>> stigerLikeArmor(
      ModelPart head,
      ModelPart torso,
      ModelPart upperLeftArm,
      ModelPart upperRightArm,
      ModelPart middleLeftArm,
      ModelPart middleRightArm,
      ModelPart lowerLeftArm,
      ModelPart lowerRightArm,
      ModelPart tail,
      List<ModelPart> tailJoints,
      ModelPart leftLeg,
      ModelPart leftLegLower,
      ModelPart leftFoot,
      ModelPart leftPad,
      ModelPart rightLeg,
      ModelPart rightLegLower,
      ModelPart rightFoot,
      ModelPart rightPad
   ) {
      return animator -> animator.addPreset(dragonBipedal(leftLeg, leftLegLower, leftFoot, leftPad, rightLeg, rightLegLower, rightFoot, rightPad))
            .addPreset(tripleArmUpperBody(head, torso, upperLeftArm, upperRightArm, middleLeftArm, middleRightArm, lowerLeftArm, lowerRightArm))
            .addPreset(dragonTail(tail, tailJoints))
            .addAnimator(new WolfHeadInitAnimator<>(head))
            .addAnimator(new ArmSwimAnimator<>(upperLeftArm, upperRightArm))
            .addAnimator(new DoubleArmBobAnimator<>(upperLeftArm, upperRightArm, lowerLeftArm, lowerRightArm))
            .addAnimator(new ArmRideAnimator<>(upperLeftArm, upperRightArm));
   }

   public static <T extends ChangedEntity, M extends AdvancedHumanoidModel<T>> Consumer<HumanoidAnimator<T, M>> birdLike(
      ModelPart head,
      ModelPart torso,
      ModelPart leftArm,
      ModelPart rightArm,
      ModelPart tail,
      List<ModelPart> tailJoints,
      ModelPart leftLeg,
      ModelPart leftLegLower,
      ModelPart leftFoot,
      ModelPart leftPad,
      ModelPart rightLeg,
      ModelPart rightLegLower,
      ModelPart rightFoot,
      ModelPart rightPad,
      ModelPart leftWing,
      ModelPart leftSubWing,
      ModelPart rightWing,
      ModelPart rightSubWing
   ) {
      return animator -> animator.addPreset(dragonBipedal(leftLeg, leftLegLower, leftFoot, leftPad, rightLeg, rightLegLower, rightFoot, rightPad))
            .addPreset(birdUpperBody(head, torso, leftArm, rightArm))
            .addPreset(dragonTail(tail, tailJoints))
            .addAnimator(new DragonBipedalCreativeFlyAnimator<>(leftLeg, leftLegLower, leftFoot, leftPad, rightLeg, rightLegLower, rightFoot, rightPad))
            .addAnimator(new DragonTailCreativeFlyAnimator<>(tail, tailJoints))
            .addAnimator(new DragonHeadCreativeFlyAnimator<>(head))
            .addAnimator(new DragonHeadInitAnimator<>(head))
            .addAnimator(new BirdArmGlideAnimator<>(leftArm, rightArm))
            .addAnimator(new ArmSwimAnimator<>(leftArm, rightArm))
            .addAnimator(new ArmBobAnimator<>(leftArm, rightArm))
            .addAnimator(new ArmRideAnimator<>(leftArm, rightArm))
            .addAnimator(new BirdWingInitAnimator<>(leftWing, leftSubWing, rightWing, rightSubWing))
            .addAnimator(new BirdWingCreativeFlyAnimator<>(leftWing, leftSubWing, rightWing, rightSubWing))
            .addAnimator(new BirdWingFallFlyAnimator<>(leftWing, leftSubWing, rightWing, rightSubWing))
            .addCameraAnimator(new DragonCameraCreativeFlyAnimator<>());
   }

   public static <T extends ChangedEntity, M extends AdvancedHumanoidModel<T>> Consumer<HumanoidAnimator<T, M>> dragonLikeOld(
      ModelPart head,
      ModelPart torso,
      ModelPart leftArm,
      ModelPart rightArm,
      ModelPart tail,
      List<ModelPart> tailJoints,
      ModelPart leftLeg,
      ModelPart rightLeg,
      ModelPart leftWing,
      ModelPart rightWing
   ) {
      return animator -> animator.addPreset(bipedal(leftLeg, rightLeg))
            .addPreset(upperBody(head, torso, leftArm, rightArm))
            .addPreset(standardTail(tail, tailJoints))
            .addPreset(wingedOld(leftWing, rightWing))
            .addAnimator(new HeadInitAnimator<>(head))
            .addAnimator(new ArmSwimAnimator<>(leftArm, rightArm))
            .addAnimator(new ArmBobAnimator<>(leftArm, rightArm))
            .addAnimator(new ArmRideAnimator<>(leftArm, rightArm));
   }

   public static <T extends ChangedEntity, M extends AdvancedHumanoidModel<T>> Consumer<HumanoidAnimator<T, M>> dragonLikeRemodel(
      ModelPart head,
      ModelPart torso,
      ModelPart leftArm,
      ModelPart rightArm,
      ModelPart tail,
      List<ModelPart> tailJoints,
      ModelPart leftLeg,
      ModelPart rightLeg,
      ModelPart leftWingRoot,
      ModelPart leftWingBone1,
      ModelPart leftWingBone2,
      ModelPart rightWingRoot,
      ModelPart rightWingBone1,
      ModelPart rightWingBone2
   ) {
      return animator -> animator.addPreset(bipedal(leftLeg, rightLeg))
            .addPreset(upperBody(head, torso, leftArm, rightArm))
            .addPreset(standardTail(tail, tailJoints))
            .addPreset(wingedV2(leftWingRoot, leftWingBone1, leftWingBone2, rightWingRoot, rightWingBone1, rightWingBone2))
            .addAnimator(new HeadInitAnimator<>(head))
            .addAnimator(new ArmSwimAnimator<>(leftArm, rightArm))
            .addAnimator(new ArmBobAnimator<>(leftArm, rightArm))
            .addAnimator(new ArmRideAnimator<>(leftArm, rightArm));
   }

   public static <T extends ChangedEntity, M extends AdvancedHumanoidModel<T>> Consumer<HumanoidAnimator<T, M>> legacyDragonLike(
      ModelPart head,
      ModelPart torso,
      ModelPart leftArm,
      ModelPart rightArm,
      ModelPart tail,
      List<ModelPart> tailJoints,
      ModelPart leftLeg,
      ModelPart rightLeg,
      ModelPart leftWingRoot,
      ModelPart leftWingBone1,
      ModelPart leftWingBone2,
      ModelPart rightWingRoot,
      ModelPart rightWingBone1,
      ModelPart rightWingBone2
   ) {
      return animator -> animator.addPreset(bipedal(leftLeg, rightLeg))
            .addPreset(upperBody(head, torso, leftArm, rightArm))
            .addPreset(standardTail(tail, tailJoints))
            .addPreset(legacyWinged(leftWingRoot, leftWingBone1, leftWingBone2, rightWingRoot, rightWingBone1, rightWingBone2))
            .addAnimator(new HeadInitAnimator<>(head))
            .addAnimator(new ArmSwimAnimator<>(leftArm, rightArm))
            .addAnimator(new ArmBobAnimator<>(leftArm, rightArm))
            .addAnimator(new ArmRideAnimator<>(leftArm, rightArm));
   }

   public static <T extends ChangedEntity, M extends AdvancedHumanoidModel<T>> Consumer<HumanoidAnimator<T, M>> sharkLikeOld(
      ModelPart head, ModelPart torso, ModelPart leftArm, ModelPart rightArm, ModelPart tail, List<ModelPart> tailJoints, ModelPart leftLeg, ModelPart rightLeg
   ) {
      return animator -> animator.addPreset(bipedal(leftLeg, rightLeg))
            .addPreset(upperBody(head, torso, leftArm, rightArm))
            .addPreset(aquaticUpperBody(head, leftArm, rightArm))
            .addPreset(aquaticTail(tail, tailJoints))
            .addAnimator(new ArmBobAnimator<>(leftArm, rightArm))
            .addAnimator(new ArmRideAnimator<>(leftArm, rightArm));
   }

   public static <T extends ChangedEntity, M extends AdvancedHumanoidModel<T>> Consumer<HumanoidAnimator<T, M>> sharkLike(
      ModelPart head,
      ModelPart torso,
      ModelPart leftArm,
      ModelPart rightArm,
      ModelPart tail,
      List<ModelPart> tailJoints,
      ModelPart leftLeg,
      ModelPart leftLegLower,
      ModelPart leftFoot,
      ModelPart leftPad,
      ModelPart rightLeg,
      ModelPart rightLegLower,
      ModelPart rightFoot,
      ModelPart rightPad
   ) {
      return animator -> animator.addPreset(sharkBipedal(leftLeg, leftLegLower, leftFoot, leftPad, rightLeg, rightLegLower, rightFoot, rightPad))
            .addPreset(sharkUpperBody(head, torso, leftArm, rightArm))
            .addPreset(sharkTail(tail, tailJoints))
            .addAnimator(new SharkHeadInitAnimator<>(head))
            .addAnimator(new SharkHeadSwimAnimator<>(head))
            .addAnimator(new ArmBobAnimator<>(leftArm, rightArm))
            .addAnimator(new ArmRideAnimator<>(leftArm, rightArm))
            .addCameraAnimator(new SharkCameraSwimAnimator<>());
   }

   public static <T extends ChangedEntity, M extends AdvancedHumanoidModel<T>> Consumer<HumanoidAnimator<T, M>> orcaLike(
      ModelPart head,
      ModelPart torso,
      ModelPart leftArm,
      ModelPart rightArm,
      ModelPart tail,
      List<ModelPart> tailJoints,
      ModelPart leftLeg,
      ModelPart leftLegLower,
      ModelPart leftFoot,
      ModelPart leftPad,
      ModelPart rightLeg,
      ModelPart rightLegLower,
      ModelPart rightFoot,
      ModelPart rightPad
   ) {
      return animator -> animator.addPreset(orcaBipedal(leftLeg, leftLegLower, leftFoot, leftPad, rightLeg, rightLegLower, rightFoot, rightPad))
            .addPreset(orcaUpperBody(head, torso, leftArm, rightArm))
            .addPreset(orcaTail(tail, tailJoints))
            .addAnimator(new SharkHeadInitAnimator<>(head))
            .addAnimator(new OrcaHeadSwimAnimator<>(head))
            .addAnimator(new ArmBobAnimator<>(leftArm, rightArm))
            .addAnimator(new ArmRideAnimator<>(leftArm, rightArm))
            .addCameraAnimator(new OrcaCameraSwimAnimator<>());
   }

   public static <T extends ChangedEntity, M extends AdvancedHumanoidModel<T>> Consumer<HumanoidAnimator<T, M>> snakeLike(
      ModelPart head,
      ModelPart torso,
      ModelPart leftArm,
      ModelPart rightArm,
      ModelPart abdomen,
      ModelPart lowerAbdomen,
      ModelPart tail,
      List<ModelPart> tailJoints
   ) {
      return animator -> animator.addPreset(leglessV2Snake(abdomen, lowerAbdomen, tail, tailJoints))
            .addPreset(snakeUpperBody(head, torso, leftArm, rightArm))
            .addAnimator(new SharkHeadInitAnimator<>(head))
            .addAnimator(new ArmBobAnimator<>(leftArm, rightArm))
            .addAnimator(new ArmRideAnimator<>(leftArm, rightArm));
   }

   public static <T extends ChangedEntity, M extends AdvancedHumanoidModel<T>> Consumer<HumanoidAnimator<T, M>> snakeAbdomenArmor(
      ModelPart abdomen, ModelPart lowerAbdomen, ModelPart tail, List<ModelPart> tailJoints
   ) {
      return animator -> animator.addPreset(leglessV2Snake(abdomen, lowerAbdomen, tail, tailJoints));
   }

   public static <T extends ChangedEntity, M extends AdvancedHumanoidModel<T>> Consumer<HumanoidAnimator<T, M>> snakeUpperBodyArmor(
      ModelPart head, ModelPart torso, ModelPart leftArm, ModelPart rightArm
   ) {
      return animator -> animator.addPreset(snakeUpperBody(head, torso, leftArm, rightArm))
            .addAnimator(new SharkHeadInitAnimator<>(head))
            .addAnimator(new ArmBobAnimator<>(leftArm, rightArm))
            .addAnimator(new ArmRideAnimator<>(leftArm, rightArm));
   }

   public static <T extends ChangedEntity, M extends AdvancedHumanoidModel<T>> Consumer<HumanoidAnimator<T, M>> leglessShark(
      ModelPart head,
      ModelPart torso,
      ModelPart leftArm,
      ModelPart rightArm,
      ModelPart abdomen,
      ModelPart lowerAbdomen,
      ModelPart tail,
      List<ModelPart> tailJoints
   ) {
      return animator -> animator.addPreset(leglessV2(abdomen, lowerAbdomen, tail, tailJoints))
            .addPreset(sharkUpperBody(head, torso, leftArm, rightArm))
            .addAnimator(new SharkHeadInitAnimator<>(head))
            .addAnimator(new SharkHeadSwimAnimator<>(head))
            .addAnimator(new ArmBobAnimator<>(leftArm, rightArm))
            .addAnimator(new ArmRideAnimator<>(leftArm, rightArm))
            .addCameraAnimator(new SharkCameraSwimAnimator<>());
   }

   public static <T extends ChangedEntity, M extends AdvancedHumanoidModel<T>> Consumer<HumanoidAnimator<T, M>> leglessSharkUpperBodyArmor(
      ModelPart head, ModelPart torso, ModelPart leftArm, ModelPart rightArm
   ) {
      return animator -> animator.addPreset(sharkUpperBody(head, torso, leftArm, rightArm))
            .addAnimator(new SharkHeadInitAnimator<>(head))
            .addAnimator(new SharkHeadSwimAnimator<>(head))
            .addAnimator(new ArmBobAnimator<>(leftArm, rightArm))
            .addAnimator(new ArmRideAnimator<>(leftArm, rightArm));
   }

   public static <T extends ChangedEntity, M extends AdvancedHumanoidModel<T>> Consumer<HumanoidAnimator<T, M>> leglessSharkAbdomenArmor(
      ModelPart abdomen, ModelPart lowerAbdomen, ModelPart tail, List<ModelPart> tailJoints
   ) {
      return animator -> animator.addPreset(leglessV2(abdomen, lowerAbdomen, tail, tailJoints));
   }

   public static <T extends ChangedEntity, M extends AdvancedHumanoidModel<T>> Consumer<HumanoidAnimator<T, M>> leglessMantaRay(
      ModelPart head,
      ModelPart torso,
      ModelPart leftArm,
      ModelPart rightArm,
      ModelPart abdomen,
      ModelPart lowerAbdomen,
      ModelPart tail,
      List<ModelPart> tailJoints
   ) {
      return animator -> animator.addPreset(leglessV2VerticalSwim(abdomen, lowerAbdomen, tail, tailJoints))
            .addPreset(orcaUpperBody(head, torso, leftArm, rightArm))
            .addAnimator(new SharkHeadInitAnimator<>(head))
            .addAnimator(new OrcaHeadSwimAnimator<>(head))
            .addAnimator(new ArmBobAnimator<>(leftArm, rightArm))
            .addAnimator(new ArmRideAnimator<>(leftArm, rightArm))
            .addCameraAnimator(new OrcaCameraSwimAnimator<>());
   }

   public static <T extends ChangedEntity, M extends AdvancedHumanoidModel<T>> Consumer<HumanoidAnimator<T, M>> leglessMantaRayUpperBodyArmor(
      ModelPart head, ModelPart torso, ModelPart leftArm, ModelPart rightArm
   ) {
      return animator -> animator.addPreset(orcaUpperBody(head, torso, leftArm, rightArm))
            .addAnimator(new SharkHeadInitAnimator<>(head))
            .addAnimator(new OrcaHeadSwimAnimator<>(head))
            .addAnimator(new ArmBobAnimator<>(leftArm, rightArm))
            .addAnimator(new ArmRideAnimator<>(leftArm, rightArm));
   }

   public static <T extends ChangedEntity, M extends AdvancedHumanoidModel<T>> Consumer<HumanoidAnimator<T, M>> leglessMantaRayAbdomenArmor(
      ModelPart abdomen, ModelPart lowerAbdomen, ModelPart tail, List<ModelPart> tailJoints
   ) {
      return animator -> animator.addPreset(leglessV2VerticalSwim(abdomen, lowerAbdomen, tail, tailJoints));
   }

   public static <T extends ChangedEntity, M extends AdvancedHumanoidModel<T>> Consumer<HumanoidAnimator<T, M>> taurLegsOld(
      ModelPart tail,
      List<ModelPart> tailJoints,
      ModelPart frontLeftLeg,
      ModelPart frontRightLeg,
      ModelPart lowerTorso,
      ModelPart backLeftLeg,
      ModelPart backRightLeg
   ) {
      return animator -> animator.addPreset(quadrupedal(lowerTorso, frontLeftLeg, frontRightLeg, backLeftLeg, backRightLeg))
            .addPreset(noSwimOrSleepTail(tail, tailJoints));
   }

   public static <T extends ChangedEntity, M extends AdvancedHumanoidModel<T>> Consumer<HumanoidAnimator<T, M>> taurLegs(
      ModelPart lowerTorso,
      ModelPart frontLeftLeg,
      ModelPart frontLeftLegLower,
      ModelPart frontLeftFoot,
      ModelPart frontRightLeg,
      ModelPart frontRightLegLower,
      ModelPart frontRightFoot,
      ModelPart backLeftLeg,
      ModelPart backLeftLegLower,
      ModelPart backLeftFoot,
      ModelPart backLeftPad,
      ModelPart backRightLeg,
      ModelPart backRightLegLower,
      ModelPart backRightFoot,
      ModelPart backRightPad
   ) {
      return animator -> animator.addAnimator(
               new TaurQuadrupedalInitAnimator<>(
                  lowerTorso,
                  frontLeftLeg,
                  frontLeftLegLower,
                  frontLeftFoot,
                  frontRightLeg,
                  frontRightLegLower,
                  frontRightFoot,
                  backLeftLeg,
                  backLeftLegLower,
                  backLeftFoot,
                  backLeftPad,
                  backRightLeg,
                  backRightLegLower,
                  backRightFoot,
                  backRightPad
               )
            )
            .addAnimator(
               new TaurQuadrupedalSwimAnimator<>(
                  lowerTorso,
                  frontLeftLeg,
                  frontLeftLegLower,
                  frontLeftFoot,
                  frontRightLeg,
                  frontRightLegLower,
                  frontRightFoot,
                  backLeftLeg,
                  backLeftLegLower,
                  backLeftFoot,
                  backLeftPad,
                  backRightLeg,
                  backRightLegLower,
                  backRightFoot,
                  backRightPad
               )
            )
            .addAnimator(new QuadrupedalRideAnimator<>(lowerTorso, frontLeftLeg, frontRightLeg, backLeftLeg, backRightLeg))
            .addAnimator(new QuadrupedalSleepAnimator<>(lowerTorso, frontLeftLeg, frontRightLeg, backLeftLeg, backRightLeg))
            .addAnimator(
               new TaurQuadrupedalStandAnimator<>(
                  lowerTorso,
                  frontLeftLeg,
                  frontLeftLegLower,
                  frontLeftFoot,
                  frontRightLeg,
                  frontRightLegLower,
                  frontRightFoot,
                  backLeftLeg,
                  backLeftLegLower,
                  backLeftFoot,
                  backLeftPad,
                  backRightLeg,
                  backRightLegLower,
                  backRightFoot,
                  backRightPad
               )
            )
            .addAnimator(
               new TaurQuadrupedalCrouchAnimator<>(
                  lowerTorso,
                  frontLeftLeg,
                  frontLeftLegLower,
                  frontLeftFoot,
                  frontRightLeg,
                  frontRightLegLower,
                  frontRightFoot,
                  backLeftLeg,
                  backLeftLegLower,
                  backLeftFoot,
                  backLeftPad,
                  backRightLeg,
                  backRightLegLower,
                  backRightFoot,
                  backRightPad
               )
            )
            .addAnimator(new QuadrupedalFallFlyAnimator<>(lowerTorso, frontLeftLeg, frontRightLeg, backLeftLeg, backRightLeg))
            .addAnimator(new QuadrupedalJumpAnimator<>(lowerTorso, frontLeftLeg, frontRightLeg, backLeftLeg, backRightLeg));
   }

   public static <T extends ChangedEntity, M extends AdvancedHumanoidModel<T>> Consumer<HumanoidAnimator<T, M>> taurLikeOld(
      ModelPart head,
      ModelPart torso,
      ModelPart leftArm,
      ModelPart rightArm,
      ModelPart tail,
      List<ModelPart> tailJoints,
      ModelPart frontLeftLeg,
      ModelPart frontRightLeg,
      ModelPart lowerTorso,
      ModelPart backLeftLeg,
      ModelPart backRightLeg
   ) {
      return animator -> animator.addPreset(taurLegsOld(tail, tailJoints, frontLeftLeg, frontRightLeg, lowerTorso, backLeftLeg, backRightLeg))
            .addPreset(taurUpperBodyOld(head, torso, leftArm, rightArm))
            .addAnimator(new HeadInitAnimator<>(head))
            .addAnimator(new ArmSwimAnimator<>(leftArm, rightArm))
            .addAnimator(new ArmBobAnimator<>(leftArm, rightArm))
            .addAnimator(new ArmRideAnimator<>(leftArm, rightArm));
   }

   public static <T extends ChangedEntity, M extends AdvancedHumanoidModel<T>> Consumer<HumanoidAnimator<T, M>> taurLike(
      ModelPart head,
      ModelPart leftEar,
      ModelPart rightEar,
      ModelPart torso,
      ModelPart leftArm,
      ModelPart rightArm,
      ModelPart lowerTorso,
      ModelPart frontLeftLeg,
      ModelPart frontLeftLegLower,
      ModelPart frontLeftFoot,
      ModelPart frontRightLeg,
      ModelPart frontRightLegLower,
      ModelPart frontRightFoot,
      ModelPart backLeftLeg,
      ModelPart backLeftLegLower,
      ModelPart backLeftFoot,
      ModelPart backLeftPad,
      ModelPart backRightLeg,
      ModelPart backRightLegLower,
      ModelPart backRightFoot,
      ModelPart backRightPad
   ) {
      return animator -> animator.addPreset(
               taurLegs(
                  lowerTorso,
                  frontLeftLeg,
                  frontLeftLegLower,
                  frontLeftFoot,
                  frontRightLeg,
                  frontRightLegLower,
                  frontRightFoot,
                  backLeftLeg,
                  backLeftLegLower,
                  backLeftFoot,
                  backLeftPad,
                  backRightLeg,
                  backRightLegLower,
                  backRightFoot,
                  backRightPad
               )
            )
            .addPreset(taurUpperBody(head, torso, leftArm, rightArm))
            .addAnimator(new WolfHeadInitAnimator<>(head))
            .addAnimator(new ArmSwimAnimator<>(leftArm, rightArm))
            .addAnimator(new ArmBobAnimator<>(leftArm, rightArm))
            .addAnimator(new ArmRideAnimator<>(leftArm, rightArm));
   }
}

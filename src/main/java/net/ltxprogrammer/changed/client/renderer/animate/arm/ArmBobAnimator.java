package net.ltxprogrammer.changed.client.renderer.animate.arm;

import net.ltxprogrammer.changed.client.renderer.animate.HumanoidAnimator;
import net.ltxprogrammer.changed.client.renderer.model.AdvancedHumanoidModel;
import net.ltxprogrammer.changed.entity.ChangedEntity;
import net.ltxprogrammer.changed.entity.robot.Exoskeleton;
import net.minecraft.client.model.AnimationUtils;
import net.minecraft.client.model.HumanoidModel.ArmPose;
import net.minecraft.client.model.geom.ModelPart;
import org.jetbrains.annotations.NotNull;

public class ArmBobAnimator<T extends ChangedEntity, M extends AdvancedHumanoidModel<T>> extends HumanoidAnimator.Animator<T, M> {
   private final ModelPart leftArm;
   private final ModelPart rightArm;

   public ArmBobAnimator(ModelPart leftArm, ModelPart rightArm) {
      this.leftArm = leftArm;
      this.rightArm = rightArm;
   }

   @Override
   public HumanoidAnimator.AnimateStage preferredStage() {
      return HumanoidAnimator.AnimateStage.BOB;
   }

   @Override
   public void setupAnim(@NotNull T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
      if (this.core.rightArmPose != ArmPose.SPYGLASS) {
         AnimationUtils.bobModelPart(this.rightArm, ageInTicks, 1.0F);
      }

      if (this.core.leftArmPose != ArmPose.SPYGLASS) {
         AnimationUtils.bobModelPart(this.leftArm, ageInTicks, -1.0F);
      }

      if (Exoskeleton.getEntityExoskeleton(entity.maybeGetUnderlying()).isPresent()) {
         this.rightArm.zRot += (float) (Math.PI / 15);
         this.leftArm.zRot += (float) (-Math.PI / 15);
      }
   }
}

package net.ltxprogrammer.changed.client.renderer.animate.arm;

import net.ltxprogrammer.changed.client.renderer.animate.HumanoidAnimator;
import net.ltxprogrammer.changed.client.renderer.model.AdvancedHumanoidModel;
import net.ltxprogrammer.changed.entity.ChangedEntity;
import net.minecraft.client.model.AnimationUtils;
import net.minecraft.client.model.HumanoidModel.ArmPose;
import net.minecraft.client.model.geom.ModelPart;
import org.jetbrains.annotations.NotNull;

public class DoubleArmBobAnimator<T extends ChangedEntity, M extends AdvancedHumanoidModel<T>> extends HumanoidAnimator.Animator<T, M> {
   public final ModelPart upperLeftArm;
   public final ModelPart upperRightArm;
   public final ModelPart lowerLeftArm;
   public final ModelPart lowerRightArm;

   public DoubleArmBobAnimator(ModelPart upperLeftArm, ModelPart upperRightArm, ModelPart lowerLeftArm, ModelPart lowerRightArm) {
      this.upperLeftArm = upperLeftArm;
      this.upperRightArm = upperRightArm;
      this.lowerLeftArm = lowerLeftArm;
      this.lowerRightArm = lowerRightArm;
   }

   @Override
   public HumanoidAnimator.AnimateStage preferredStage() {
      return HumanoidAnimator.AnimateStage.BOB;
   }

   @Override
   public void setupAnim(@NotNull T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
      if (this.core.rightArmPose != ArmPose.SPYGLASS) {
         AnimationUtils.bobModelPart(this.upperRightArm, ageInTicks, 1.0F);
      }

      if (this.core.leftArmPose != ArmPose.SPYGLASS) {
         AnimationUtils.bobModelPart(this.upperLeftArm, ageInTicks, -1.0F);
      }

      AnimationUtils.bobModelPart(this.lowerRightArm, ageInTicks * 0.8F, -0.5F);
      AnimationUtils.bobModelPart(this.lowerLeftArm, ageInTicks * 0.8F, 0.5F);
   }
}

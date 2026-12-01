package net.ltxprogrammer.changed.client.renderer.animate.armsets;

import net.ltxprogrammer.changed.client.renderer.animate.HumanoidAnimator;
import net.ltxprogrammer.changed.client.renderer.model.AdvancedHumanoidModel;
import net.ltxprogrammer.changed.entity.ChangedEntity;
import net.minecraft.client.model.geom.ModelPart;
import org.jetbrains.annotations.NotNull;

public class ArmSetTwoFinalAnimator<T extends ChangedEntity, M extends AdvancedHumanoidModel<T>> extends HumanoidAnimator.Animator<T, M> {
   public final ModelPart leftArm;
   public final ModelPart rightArm;
   public final ModelPart leftArm2;
   public final ModelPart rightArm2;

   public ArmSetTwoFinalAnimator(ModelPart leftArm, ModelPart rightArm, ModelPart leftArm2, ModelPart rightArm2) {
      this.leftArm = leftArm;
      this.rightArm = rightArm;
      this.leftArm2 = leftArm2;
      this.rightArm2 = rightArm2;
   }

   @Override
   public HumanoidAnimator.AnimateStage preferredStage() {
      return HumanoidAnimator.AnimateStage.FINAL;
   }

   @Override
   public void setupAnim(@NotNull T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
      this.rightArm2.xRot = this.rightArm.xRot * 0.88F;
      this.rightArm2.yRot = this.rightArm.yRot * 0.88F;
      this.rightArm2.zRot = this.rightArm.zRot * 0.88F + 0.23F;
      this.leftArm2.xRot = this.leftArm.xRot * 0.88F;
      this.leftArm2.yRot = this.leftArm.yRot * 0.88F;
      this.leftArm2.zRot = this.leftArm.zRot * 0.88F - 0.23F;
   }
}

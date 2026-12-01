package net.ltxprogrammer.changed.client.renderer.animate.armsets;

import net.ltxprogrammer.changed.client.renderer.animate.HumanoidAnimator;
import net.ltxprogrammer.changed.client.renderer.model.AdvancedHumanoidModel;
import net.ltxprogrammer.changed.entity.ChangedEntity;
import net.minecraft.client.model.geom.ModelPart;
import org.jetbrains.annotations.NotNull;

public class ArmSetThreeFinalAnimator<T extends ChangedEntity, M extends AdvancedHumanoidModel<T>> extends HumanoidAnimator.Animator<T, M> {
   public final ModelPart leftArm;
   public final ModelPart rightArm;
   public final ModelPart leftArm3;
   public final ModelPart rightArm3;

   public ArmSetThreeFinalAnimator(ModelPart leftArm, ModelPart rightArm, ModelPart leftArm3, ModelPart rightArm3) {
      this.leftArm = leftArm;
      this.rightArm = rightArm;
      this.leftArm3 = leftArm3;
      this.rightArm3 = rightArm3;
   }

   @Override
   public HumanoidAnimator.AnimateStage preferredStage() {
      return HumanoidAnimator.AnimateStage.FINAL;
   }

   @Override
   public void setupAnim(@NotNull T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
      this.rightArm3.xRot = this.rightArm.xRot * 0.88F;
      this.rightArm3.yRot = this.rightArm.yRot * 0.88F;
      this.rightArm3.zRot = this.rightArm.zRot * 0.88F;
      this.leftArm3.xRot = this.leftArm.xRot * 0.88F;
      this.leftArm3.yRot = this.leftArm.yRot * 0.88F;
      this.leftArm3.zRot = this.leftArm.zRot * 0.88F;
   }
}

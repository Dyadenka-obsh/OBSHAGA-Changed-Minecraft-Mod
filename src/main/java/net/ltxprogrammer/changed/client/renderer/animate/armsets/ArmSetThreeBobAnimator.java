package net.ltxprogrammer.changed.client.renderer.animate.armsets;

import net.ltxprogrammer.changed.client.renderer.animate.HumanoidAnimator;
import net.ltxprogrammer.changed.client.renderer.model.AdvancedHumanoidModel;
import net.ltxprogrammer.changed.entity.ChangedEntity;
import net.minecraft.client.model.geom.ModelPart;
import org.jetbrains.annotations.NotNull;

public class ArmSetThreeBobAnimator<T extends ChangedEntity, M extends AdvancedHumanoidModel<T>> extends HumanoidAnimator.Animator<T, M> {
   public final ModelPart leftArm;
   public final ModelPart rightArm;
   public final ModelPart leftArm3;
   public final ModelPart rightArm3;

   public ArmSetThreeBobAnimator(ModelPart leftArm, ModelPart rightArm, ModelPart leftArm3, ModelPart rightArm3) {
      this.leftArm = leftArm;
      this.rightArm = rightArm;
      this.leftArm3 = leftArm3;
      this.rightArm3 = rightArm3;
   }

   @Override
   public HumanoidAnimator.AnimateStage preferredStage() {
      return HumanoidAnimator.AnimateStage.BOB;
   }

   @Override
   public void setupAnim(@NotNull T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
      this.rightArm3.z = 0.0F;
      this.rightArm3.y = this.rightArm.y + 2.0F;
      this.rightArm3.x = -this.core.torsoWidth;
      this.leftArm3.z = 0.0F;
      this.leftArm3.y = this.leftArm.y + 2.0F;
      this.leftArm3.x = this.core.torsoWidth;
   }
}

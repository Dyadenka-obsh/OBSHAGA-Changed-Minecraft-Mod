package net.ltxprogrammer.changed.client.renderer.animate.arm;

import net.ltxprogrammer.changed.client.renderer.animate.HumanoidAnimator;
import net.ltxprogrammer.changed.client.renderer.model.AdvancedHumanoidModel;
import net.ltxprogrammer.changed.entity.ChangedEntity;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.NotNull;

public class AquaticArmSwimAnimator<T extends ChangedEntity, M extends AdvancedHumanoidModel<T>> extends HumanoidAnimator.Animator<T, M> {
   public final ModelPart leftArm;
   public final ModelPart rightArm;

   public AquaticArmSwimAnimator(ModelPart leftArm, ModelPart rightArm) {
      this.leftArm = leftArm;
      this.rightArm = rightArm;
   }

   @Override
   public HumanoidAnimator.AnimateStage preferredStage() {
      return HumanoidAnimator.AnimateStage.SWIM;
   }

   @Override
   public void setupAnim(@NotNull T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
      this.leftArm.xRot = Mth.lerp(this.core.swimAmount, this.leftArm.xRot, 0.3F * Mth.cos(limbSwing * 0.33333334F));
      this.rightArm.xRot = Mth.lerp(this.core.swimAmount, this.rightArm.xRot, 0.3F * Mth.cos(limbSwing * 0.33333334F + (float) Math.PI));
   }
}

package net.ltxprogrammer.changed.client.renderer.animate.quadrupedal;

import net.ltxprogrammer.changed.client.renderer.animate.HumanoidAnimator;
import net.ltxprogrammer.changed.client.renderer.model.AdvancedHumanoidModel;
import net.ltxprogrammer.changed.entity.ChangedEntity;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.NotNull;

public class QuadrupedalFallFlyAnimator<T extends ChangedEntity, M extends AdvancedHumanoidModel<T>> extends AbstractQuadrupedalAnimator<T, M> {
   public QuadrupedalFallFlyAnimator(ModelPart torso, ModelPart frontLeftLeg, ModelPart frontRightLeg, ModelPart backLeftLeg, ModelPart backRightLeg) {
      super(torso, frontLeftLeg, frontRightLeg, backLeftLeg, backRightLeg);
   }

   @Override
   public HumanoidAnimator.AnimateStage preferredStage() {
      return HumanoidAnimator.AnimateStage.FALL_FLY;
   }

   @Override
   public void setupAnim(@NotNull T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
      float fallFlyingTicks = (float)entity.getFallFlyingTicks();
      float fallFlyingAmount = Mth.clamp(fallFlyingTicks * fallFlyingTicks / 100.0F, 0.0F, 1.0F);
      float adjust = fallFlyingAmount * (float) Math.PI * 0.5F;
      this.torso.xRot = Mth.lerp(fallFlyingAmount, this.torso.xRot, (float) (-Math.PI / 2));
      this.frontLeftLeg.xRot = Mth.lerp(fallFlyingAmount, this.frontLeftLeg.xRot, 0.3F * Mth.cos(limbSwing * 0.33333334F + (float) Math.PI));
      this.frontRightLeg.xRot = Mth.lerp(fallFlyingAmount, this.frontRightLeg.xRot, 0.3F * Mth.cos(limbSwing * 0.33333334F));
      this.backLeftLeg.xRot = Mth.lerp(fallFlyingAmount, this.backLeftLeg.xRot, 0.3F * Mth.cos(limbSwing * 0.33333334F));
      this.backRightLeg.xRot = Mth.lerp(fallFlyingAmount, this.backRightLeg.xRot, 0.3F * Mth.cos(limbSwing * 0.33333334F + (float) Math.PI));
      this.frontRightLeg.xRot += adjust * 0.7F;
      this.frontLeftLeg.xRot += adjust * 0.7F;
      this.backRightLeg.xRot += adjust;
      this.backLeftLeg.xRot += adjust;
   }
}

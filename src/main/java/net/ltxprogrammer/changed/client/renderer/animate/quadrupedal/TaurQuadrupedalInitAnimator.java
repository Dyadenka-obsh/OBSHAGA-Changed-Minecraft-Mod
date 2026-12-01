package net.ltxprogrammer.changed.client.renderer.animate.quadrupedal;

import net.ltxprogrammer.changed.client.renderer.animate.HumanoidAnimator;
import net.ltxprogrammer.changed.client.renderer.model.AdvancedHumanoidModel;
import net.ltxprogrammer.changed.entity.ChangedEntity;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.NotNull;

public class TaurQuadrupedalInitAnimator<T extends ChangedEntity, M extends AdvancedHumanoidModel<T>> extends AbstractQuadrupedalAnimator<T, M> {
   public final ModelPart frontLeftLegLower;
   public final ModelPart frontLeftFoot;
   public final ModelPart frontRightLegLower;
   public final ModelPart frontRightFoot;
   public final ModelPart backLeftLegLower;
   public final ModelPart backLeftFoot;
   public final ModelPart backLeftPad;
   public final ModelPart backRightLegLower;
   public final ModelPart backRightFoot;
   public final ModelPart backRightPad;

   public TaurQuadrupedalInitAnimator(
      ModelPart torso,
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
      super(torso, frontLeftLeg, frontRightLeg, backLeftLeg, backRightLeg);
      this.frontLeftLegLower = frontLeftLegLower;
      this.frontLeftFoot = frontLeftFoot;
      this.frontRightLegLower = frontRightLegLower;
      this.frontRightFoot = frontRightFoot;
      this.backLeftLegLower = backLeftLegLower;
      this.backLeftFoot = backLeftFoot;
      this.backLeftPad = backLeftPad;
      this.backRightLegLower = backRightLegLower;
      this.backRightFoot = backRightFoot;
      this.backRightPad = backRightPad;
   }

   @Override
   public HumanoidAnimator.AnimateStage preferredStage() {
      return HumanoidAnimator.AnimateStage.INIT;
   }

   @Override
   public void setupAnim(@NotNull T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
      boolean fallFlying = entity.getFallFlyingTicks() > 4;
      float swingSpeed = 1.0F;
      if (fallFlying) {
         swingSpeed = (float)entity.getDeltaMovement().lengthSqr();
         swingSpeed /= 0.2F;
         swingSpeed *= swingSpeed * swingSpeed;
      }

      if (swingSpeed < 1.0F) {
         swingSpeed = 1.0F;
      }

      this.torso.xRot = 0.0F;
      this.torso.zRot = 0.0F;
      this.torso.x = 0.0F;
      this.torso.z = 0.0F;
      this.torso.y = Mth.lerp(this.core.ageLerp, 0.0F, Mth.lerp(limbSwingAmount, 1.0F, 0.25F))
         + this.core.hipOffset
         + (12.0F - this.core.legLength)
         + 12.5F;
      this.frontRightLeg.xRot = Mth.cos(limbSwing * 0.6662F) * 1.4F * limbSwingAmount / swingSpeed;
      this.frontLeftLeg.xRot = Mth.cos(limbSwing * 0.6662F + (float) Math.PI) * 1.4F * limbSwingAmount / swingSpeed;
      this.frontRightLeg.yRot = 0.0F;
      this.frontLeftLeg.yRot = 0.0F;
      this.frontRightLeg.x = -3.2F;
      this.frontLeftLeg.x = 3.2F;
      this.frontRightLeg.zRot = 0.04712389F;
      this.frontLeftLeg.zRot = -0.04712389F;
      this.frontRightLeg.xRot = this.frontRightLeg.xRot + Mth.lerp(limbSwingAmount, 0.09424778F, 0.0F);
      this.frontLeftLeg.xRot = this.frontLeftLeg.xRot + Mth.lerp(limbSwingAmount, -0.09424778F, 0.0F);
      this.frontRightLegLower.xRot = Mth.map(this.frontRightLeg.xRot, -1.1F, 1.1F, -0.08726646F, 0.08726646F);
      this.frontLeftLegLower.xRot = Mth.map(this.frontLeftLeg.xRot, -1.1F, 1.1F, -0.08726646F, 0.08726646F);
      this.frontRightFoot.xRot = Mth.clamp(-this.frontRightLeg.xRot, (float) (-Math.PI / 12), (float) (Math.PI / 12));
      this.frontRightFoot.zRot = Mth.clamp(-this.frontRightLeg.zRot, (float) (-Math.PI / 12), (float) (Math.PI / 12));
      this.frontLeftFoot.xRot = Mth.clamp(-this.frontLeftLeg.xRot, (float) (-Math.PI / 12), (float) (Math.PI / 12));
      this.frontLeftFoot.zRot = Mth.clamp(-this.frontLeftLeg.zRot, (float) (-Math.PI / 12), (float) (Math.PI / 12));
      this.backRightLeg.xRot = Mth.cos(limbSwing * 0.6662F + (float) Math.PI) * 1.4F * limbSwingAmount / swingSpeed;
      this.backLeftLeg.xRot = Mth.cos(limbSwing * 0.6662F) * 1.4F * limbSwingAmount / swingSpeed;
      this.backRightLeg.yRot = 0.0F;
      this.backLeftLeg.yRot = 0.0F;
      this.backRightLeg.x = -3.2F;
      this.backLeftLeg.x = 3.2F;
      this.backRightLeg.zRot = 0.04712389F;
      this.backLeftLeg.zRot = -0.04712389F;
      this.backRightLeg.xRot = this.backRightLeg.xRot + Mth.lerp(limbSwingAmount, 0.09424778F, 0.0F);
      this.backLeftLeg.xRot = this.backLeftLeg.xRot + Mth.lerp(limbSwingAmount, -0.09424778F, 0.0F);
      this.backRightLegLower.xRot = Mth.map(this.backRightLeg.xRot, -1.1F, 1.1F, -0.08726646F, 0.08726646F);
      this.backLeftLegLower.xRot = Mth.map(this.backLeftLeg.xRot, -1.1F, 1.1F, -0.08726646F, 0.08726646F);
      this.backRightFoot.xRot = Mth.map(-this.backRightLeg.xRot, -1.1F, 1.1F, -0.1745329F, 0.1745329F);
      this.backLeftFoot.xRot = Mth.map(-this.backLeftLeg.xRot, -1.1F, 1.1F, -0.1745329F, 0.1745329F);
      this.backRightPad.xRot = Mth.clamp(-this.backRightLeg.xRot, (float) (-Math.PI / 12), (float) (Math.PI / 12));
      this.backRightPad.zRot = Mth.clamp(-this.backRightLeg.zRot, (float) (-Math.PI / 12), (float) (Math.PI / 12));
      this.backLeftPad.xRot = Mth.clamp(-this.backLeftLeg.xRot, (float) (-Math.PI / 12), (float) (Math.PI / 12));
      this.backLeftPad.zRot = Mth.clamp(-this.backLeftLeg.zRot, (float) (-Math.PI / 12), (float) (Math.PI / 12));
   }
}

package net.ltxprogrammer.changed.client.renderer.animate.bipedal;

import net.ltxprogrammer.changed.client.renderer.animate.HumanoidAnimator;
import net.ltxprogrammer.changed.client.renderer.model.AdvancedHumanoidModel;
import net.ltxprogrammer.changed.entity.ChangedEntity;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.NotNull;

public class DragonBipedalInitAnimator<T extends ChangedEntity, M extends AdvancedHumanoidModel<T>> extends AbstractBipedalAnimator<T, M> {
   public final ModelPart leftLegLower;
   public final ModelPart leftFoot;
   public final ModelPart leftPad;
   public final ModelPart rightLegLower;
   public final ModelPart rightFoot;
   public final ModelPart rightPad;

   public DragonBipedalInitAnimator(
      ModelPart leftLeg,
      ModelPart leftLegLower,
      ModelPart leftFoot,
      ModelPart leftPad,
      ModelPart rightLeg,
      ModelPart rightLegLower,
      ModelPart rightFoot,
      ModelPart rightPad
   ) {
      super(leftLeg, rightLeg);
      this.leftLegLower = leftLegLower;
      this.leftFoot = leftFoot;
      this.leftPad = leftPad;
      this.rightLegLower = rightLegLower;
      this.rightFoot = rightFoot;
      this.rightPad = rightPad;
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

      this.rightLeg.xRot = Mth.cos(limbSwing * 0.6662F) * 1.4F * limbSwingAmount / swingSpeed;
      this.leftLeg.xRot = Mth.cos(limbSwing * 0.6662F + (float) Math.PI) * 1.4F * limbSwingAmount / swingSpeed;
      this.rightLeg.yRot = 0.0F;
      this.leftLeg.yRot = 0.0F;
      this.rightLeg.x = -(2.2F + this.core.legSpacing);
      this.leftLeg.x = 2.2F + this.core.legSpacing;
      this.rightLeg.zRot = 0.04712389F;
      this.leftLeg.zRot = -0.04712389F;
      this.rightLeg.xRot = this.rightLeg.xRot + Mth.lerp(limbSwingAmount, 0.09424778F, 0.0F);
      this.leftLeg.xRot = this.leftLeg.xRot + Mth.lerp(limbSwingAmount, -0.09424778F, 0.0F);
      this.rightLegLower.xRot = Mth.map(this.rightLeg.xRot, -1.1F, 1.1F, -0.08726646F, 0.08726646F);
      this.leftLegLower.xRot = Mth.map(this.leftLeg.xRot, -1.1F, 1.1F, -0.08726646F, 0.08726646F);
      this.rightFoot.xRot = Mth.map(-this.rightLeg.xRot, -1.1F, 1.1F, -0.1745329F, 0.1745329F);
      this.leftFoot.xRot = Mth.map(-this.leftLeg.xRot, -1.1F, 1.1F, -0.1745329F, 0.1745329F);
      this.rightPad.xRot = Mth.clamp(-this.rightLeg.xRot, (float) (-Math.PI / 12), (float) (Math.PI / 12));
      this.rightPad.zRot = Mth.clamp(-this.rightLeg.zRot, (float) (-Math.PI / 12), (float) (Math.PI / 12));
      this.leftPad.xRot = Mth.clamp(-this.leftLeg.xRot, (float) (-Math.PI / 12), (float) (Math.PI / 12));
      this.leftPad.zRot = Mth.clamp(-this.leftLeg.zRot, (float) (-Math.PI / 12), (float) (Math.PI / 12));
   }
}

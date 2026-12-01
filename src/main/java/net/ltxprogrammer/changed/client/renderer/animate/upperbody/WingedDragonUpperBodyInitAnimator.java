package net.ltxprogrammer.changed.client.renderer.animate.upperbody;

import net.ltxprogrammer.changed.client.renderer.animate.HumanoidAnimator;
import net.ltxprogrammer.changed.client.renderer.model.AdvancedHumanoidModel;
import net.ltxprogrammer.changed.entity.ChangedEntity;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.NotNull;

public class WingedDragonUpperBodyInitAnimator<T extends ChangedEntity, M extends AdvancedHumanoidModel<T>> extends AbstractUpperBodyAnimator<T, M> {
   public WingedDragonUpperBodyInitAnimator(ModelPart head, ModelPart torso, ModelPart leftArm, ModelPart rightArm) {
      super(head, torso, leftArm, rightArm);
   }

   @Override
   public HumanoidAnimator.AnimateStage preferredStage() {
      return HumanoidAnimator.AnimateStage.INIT;
   }

   @Override
   public void setupAnim(@NotNull T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
      boolean fallFlying = entity.getFallFlyingTicks() > 4;
      this.torso.yRot = 0.0F;
      this.torso.zRot = 0.0F;
      this.torso.x = 0.0F;
      this.rightArm.z = 0.0F;
      this.rightArm.x = -this.core.torsoWidth;
      this.leftArm.z = 0.0F;
      this.leftArm.x = this.core.torsoWidth;
      float f = 1.0F;
      if (fallFlying) {
         f = (float)entity.getDeltaMovement().lengthSqr();
         f /= 0.2F;
         f *= f * f;
      }

      if (f < 1.0F) {
         f = 1.0F;
      }

      this.rightArm.zRot = 0.0F;
      this.leftArm.zRot = 0.0F;
      this.rightArm.xRot = Mth.lerp(this.core.flyAmount, Mth.cos(limbSwing * 0.6662F + (float) Math.PI) * 2.0F * limbSwingAmount * 0.5F / f, 0.0F);
      this.leftArm.xRot = Mth.lerp(this.core.flyAmount, Mth.cos(limbSwing * 0.6662F) * 2.0F * limbSwingAmount * 0.5F / f, 0.0F);
      this.rightArm.zRot = this.rightArm.zRot + Mth.lerp(this.core.reachOut, 0.0F, 0.1745329F);
      this.leftArm.zRot = this.leftArm.zRot + Mth.lerp(this.core.reachOut, 0.0F, -0.1745329F);
      this.rightArm.xRot = Mth.lerp(this.core.reachOut, this.rightArm.xRot, (float) (-Math.PI / 6));
      this.leftArm.xRot = Mth.lerp(this.core.reachOut, this.leftArm.xRot, (float) (-Math.PI / 6));
   }
}

package net.ltxprogrammer.changed.client.renderer.animate.upperbody;

import net.ltxprogrammer.changed.client.renderer.animate.HumanoidAnimator;
import net.ltxprogrammer.changed.client.renderer.model.AdvancedHumanoidModel;
import net.ltxprogrammer.changed.entity.ChangedEntity;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.NotNull;

public class SharkUpperBodyInitAnimator<T extends ChangedEntity, M extends AdvancedHumanoidModel<T>> extends AbstractUpperBodyAnimator<T, M> {
   public SharkUpperBodyInitAnimator(ModelPart head, ModelPart torso, ModelPart leftArm, ModelPart rightArm) {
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
      float rightSwayStand = Mth.cos(limbSwing * 0.6662F + (float) Math.PI);
      float rightSwaySwim = Mth.cos(limbSwing * 0.6662F * 0.25F + (float) Math.PI);
      float leftSwayStand = Mth.cos(limbSwing * 0.6662F);
      float leftSwaySwim = Mth.cos(limbSwing * 0.6662F * 0.25F);
      float swayScale = Mth.lerp(this.core.swimAmount, 1.0F, 0.1F);
      this.rightArm.xRot = swayScale * Mth.lerp(this.core.swimAmount, rightSwayStand, rightSwaySwim) * 2.0F * limbSwingAmount * 0.5F / f;
      this.leftArm.xRot = swayScale * Mth.lerp(this.core.swimAmount, leftSwayStand, leftSwaySwim) * 2.0F * limbSwingAmount * 0.5F / f;
   }
}

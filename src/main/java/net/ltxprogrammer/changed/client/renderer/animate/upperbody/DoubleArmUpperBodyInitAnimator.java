package net.ltxprogrammer.changed.client.renderer.animate.upperbody;

import net.ltxprogrammer.changed.client.renderer.animate.HumanoidAnimator;
import net.ltxprogrammer.changed.client.renderer.model.AdvancedHumanoidModel;
import net.ltxprogrammer.changed.entity.ChangedEntity;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.NotNull;

public class DoubleArmUpperBodyInitAnimator<T extends ChangedEntity, M extends AdvancedHumanoidModel<T>> extends AbstractUpperBodyAnimator<T, M> {
   public final ModelPart upperLeftArm;
   public final ModelPart upperRightArm;
   public final ModelPart lowerLeftArm;
   public final ModelPart lowerRightArm;

   public DoubleArmUpperBodyInitAnimator(
      ModelPart head, ModelPart torso, ModelPart upperLeftArm, ModelPart upperRightArm, ModelPart lowerLeftArm, ModelPart lowerRightArm
   ) {
      super(head, torso, upperLeftArm, upperRightArm);
      this.upperLeftArm = upperLeftArm;
      this.upperRightArm = upperRightArm;
      this.lowerLeftArm = lowerLeftArm;
      this.lowerRightArm = lowerRightArm;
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
      this.torso.y = this.core.calculateTorsoPositionY();
      float f = 1.0F;
      if (fallFlying) {
         f = (float)entity.getDeltaMovement().lengthSqr();
         f /= 0.2F;
         f *= f * f;
      }

      if (f < 1.0F) {
         f = 1.0F;
      }

      this.lowerLeftArm.x = this.torso.x + this.core.torsoWidth;
      this.lowerLeftArm.y = this.torso.y + 6.0F;
      this.lowerLeftArm.z = this.torso.z;
      this.lowerRightArm.x = this.torso.x - this.core.torsoWidth;
      this.lowerRightArm.y = this.torso.y + 6.0F;
      this.lowerRightArm.z = this.torso.z;
      this.upperLeftArm.x = this.torso.x + this.core.torsoWidth;
      this.upperLeftArm.y = this.torso.y + 2.0F;
      this.upperLeftArm.z = this.torso.z;
      this.upperRightArm.x = this.torso.x - this.core.torsoWidth;
      this.upperRightArm.y = this.torso.y + 2.0F;
      this.upperRightArm.z = this.torso.z;
      this.lowerRightArm.zRot = 0.0F;
      this.lowerLeftArm.zRot = 0.0F;
      this.upperRightArm.zRot = 0.0F;
      this.upperLeftArm.zRot = 0.0F;
      this.lowerLeftArm.y = this.lowerLeftArm.y + Mth.lerp(limbSwingAmount, 1.0F, 0.0F);
      this.lowerLeftArm.z = this.lowerLeftArm.z + Mth.lerp(limbSwingAmount, 1.0F, 0.0F);
      this.lowerLeftArm.x = this.lowerLeftArm.x - Mth.lerp(limbSwingAmount, 0.5F, 0.0F);
      this.lowerLeftArm.xRot = -Mth.lerp(limbSwingAmount, 50.0F, 20.0F) * (float) (Math.PI / 180.0);
      this.lowerLeftArm.yRot = Mth.lerp(limbSwingAmount, 22.5F, 15.0F) * (float) (Math.PI / 180.0);
      this.lowerRightArm.y = this.lowerRightArm.y + Mth.lerp(limbSwingAmount, 1.0F, 0.0F);
      this.lowerRightArm.z = this.lowerRightArm.z + Mth.lerp(limbSwingAmount, 1.0F, 0.0F);
      this.lowerRightArm.x = this.lowerRightArm.x + Mth.lerp(limbSwingAmount, 0.5F, 0.0F);
      this.lowerRightArm.xRot = -Mth.lerp(limbSwingAmount, 50.0F, 20.0F) * (float) (Math.PI / 180.0);
      this.lowerRightArm.yRot = -Mth.lerp(limbSwingAmount, 22.5F, 15.0F) * (float) (Math.PI / 180.0);
      this.upperLeftArm.xRot = (float) (-Math.PI / 9);
      this.upperLeftArm.zRot = (float) (-Math.PI / 9);
      this.upperRightArm.xRot = (float) (-Math.PI / 9);
      this.upperRightArm.zRot = (float) (Math.PI / 9);
   }
}

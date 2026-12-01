package net.ltxprogrammer.changed.client.renderer.animate.quadrupedal;

import net.ltxprogrammer.changed.client.renderer.animate.HumanoidAnimator;
import net.ltxprogrammer.changed.client.renderer.model.AdvancedHumanoidModel;
import net.ltxprogrammer.changed.entity.ChangedEntity;
import net.minecraft.client.model.geom.ModelPart;
import org.jetbrains.annotations.NotNull;

public class QuadrupedalRideAnimator<T extends ChangedEntity, M extends AdvancedHumanoidModel<T>> extends AbstractQuadrupedalAnimator<T, M> {
   public QuadrupedalRideAnimator(ModelPart torso, ModelPart frontLeftLeg, ModelPart frontRightLeg, ModelPart backLeftLeg, ModelPart backRightLeg) {
      super(torso, frontLeftLeg, frontRightLeg, backLeftLeg, backRightLeg);
   }

   @Override
   public HumanoidAnimator.AnimateStage preferredStage() {
      return HumanoidAnimator.AnimateStage.RIDE;
   }

   @Override
   public void setupAnim(@NotNull T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
      this.frontRightLeg.xRot = -1.4137167F;
      this.frontRightLeg.yRot = (float) (Math.PI / 10);
      this.frontRightLeg.zRot = 0.07853982F;
      this.frontLeftLeg.xRot = -1.4137167F;
      this.frontLeftLeg.yRot = (float) (-Math.PI / 10);
      this.frontLeftLeg.zRot = -0.07853982F;
      this.backRightLeg.xRot = -1.264394F;
      this.backRightLeg.yRot = (float) (Math.PI / 10);
      this.backRightLeg.zRot = 0.26179937F;
      this.backLeftLeg.xRot = -1.264394F;
      this.backLeftLeg.yRot = (float) (-Math.PI / 10);
      this.backLeftLeg.zRot = -0.26179937F;
   }
}

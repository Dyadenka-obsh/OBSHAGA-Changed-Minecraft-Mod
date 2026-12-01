package net.ltxprogrammer.changed.client.renderer.animate.quadrupedal;

import net.ltxprogrammer.changed.client.renderer.animate.HumanoidAnimator;
import net.ltxprogrammer.changed.client.renderer.model.AdvancedHumanoidModel;
import net.ltxprogrammer.changed.entity.ChangedEntity;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.NotNull;

public class TaurQuadrupedalCrouchAnimator<T extends ChangedEntity, M extends AdvancedHumanoidModel<T>> extends AbstractQuadrupedalAnimator<T, M> {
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

   public TaurQuadrupedalCrouchAnimator(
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
      return HumanoidAnimator.AnimateStage.CROUCH;
   }

   @Override
   public void setupAnim(@NotNull T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
      float offset = -Mth.lerp(this.core.ageLerp, 0.0F, Mth.lerp(limbSwingAmount, 1.0F, 0.25F));
      this.torso.y += 2.0F;
      this.frontRightLeg.y = offset - 1.0F;
      this.frontLeftLeg.y = offset - 1.0F;
      this.backRightLeg.y = offset - 1.0F;
      this.backLeftLeg.y = offset - 1.0F;
   }
}

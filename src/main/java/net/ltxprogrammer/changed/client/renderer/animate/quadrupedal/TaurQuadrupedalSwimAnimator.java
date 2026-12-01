package net.ltxprogrammer.changed.client.renderer.animate.quadrupedal;

import net.ltxprogrammer.changed.client.renderer.animate.HumanoidAnimator;
import net.ltxprogrammer.changed.client.renderer.model.AdvancedHumanoidModel;
import net.ltxprogrammer.changed.entity.ChangedEntity;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.NotNull;

public class TaurQuadrupedalSwimAnimator<T extends ChangedEntity, M extends AdvancedHumanoidModel<T>> extends AbstractQuadrupedalAnimator<T, M> {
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

   public TaurQuadrupedalSwimAnimator(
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
      return HumanoidAnimator.AnimateStage.SWIM;
   }

   @Override
   public void setupAnim(@NotNull T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
      this.torso.xRot = Mth.lerp(this.core.swimAmount, this.torso.xRot, (float) (-Math.PI / 2));
      this.frontLeftLeg.xRot = Mth.lerp(
         this.core.swimAmount, this.frontLeftLeg.xRot, 0.3F * Mth.cos(limbSwing * 0.33333334F + (float) Math.PI) + 0.2181662F
      );
      this.frontRightLeg.xRot = Mth.lerp(this.core.swimAmount, this.frontRightLeg.xRot, 0.3F * Mth.cos(limbSwing * 0.33333334F) + 0.2181662F);
      this.backLeftLeg.xRot = Mth.lerp(this.core.swimAmount, this.backLeftLeg.xRot, 0.3F * Mth.cos(limbSwing * 0.33333334F) + 0.2181662F);
      this.backRightLeg.xRot = Mth.lerp(
         this.core.swimAmount, this.backRightLeg.xRot, 0.3F * Mth.cos(limbSwing * 0.33333334F + (float) Math.PI) + 0.2181662F
      );
      this.frontRightLegLower.xRot = Mth.lerp(this.core.swimAmount, this.frontRightLegLower.xRot, -0.6544985F);
      this.frontLeftLegLower.xRot = Mth.lerp(this.core.swimAmount, this.frontLeftLegLower.xRot, -0.6544985F);
      this.frontRightFoot.xRot = Mth.lerp(this.core.swimAmount, this.frontRightFoot.xRot, (float) (Math.PI / 8));
      this.frontLeftFoot.xRot = Mth.lerp(this.core.swimAmount, this.frontLeftFoot.xRot, (float) (Math.PI / 8));
      this.frontLeftLeg.xRot = this.frontLeftLeg.xRot + Mth.lerp(this.core.swimAmount, 0.0F, 0.87266463F);
      this.frontRightLeg.xRot = this.frontRightLeg.xRot + Mth.lerp(this.core.swimAmount, 0.0F, 0.87266463F);
      this.backRightLeg.xRot = this.backRightLeg.xRot + Mth.lerp(this.core.swimAmount, 0.0F, (float) (Math.PI * 4.0 / 9.0));
      this.backLeftLeg.xRot = this.backLeftLeg.xRot + Mth.lerp(this.core.swimAmount, 0.0F, (float) (Math.PI * 4.0 / 9.0));
   }
}

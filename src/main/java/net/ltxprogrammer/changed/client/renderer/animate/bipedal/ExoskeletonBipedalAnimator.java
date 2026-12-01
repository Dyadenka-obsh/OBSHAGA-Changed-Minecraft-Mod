package net.ltxprogrammer.changed.client.renderer.animate.bipedal;

import net.ltxprogrammer.changed.client.renderer.animate.HumanoidAnimator;
import net.ltxprogrammer.changed.client.renderer.model.AdvancedHumanoidModel;
import net.ltxprogrammer.changed.entity.ChangedEntity;
import net.ltxprogrammer.changed.entity.robot.Exoskeleton;
import net.minecraft.client.model.geom.ModelPart;
import org.jetbrains.annotations.NotNull;

public class ExoskeletonBipedalAnimator<T extends ChangedEntity, M extends AdvancedHumanoidModel<T>> extends AbstractBipedalAnimator<T, M> {
   public final ModelPart leftLegLower;
   public final ModelPart leftFoot;
   public final ModelPart leftPad;
   public final ModelPart rightLegLower;
   public final ModelPart rightFoot;
   public final ModelPart rightPad;

   public ExoskeletonBipedalAnimator(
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
      return HumanoidAnimator.AnimateStage.FINAL;
   }

   @Override
   public void setupAnim(@NotNull T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
      if (!Exoskeleton.getEntityExoskeleton(entity.maybeGetUnderlying()).isEmpty()) {
         this.rightLegLower.xRot = 0.43633232F;
         this.leftLegLower.xRot = 0.43633232F;
         this.rightFoot.xRot = 0.0F;
         this.leftFoot.xRot = 0.0F;
         this.rightPad.xRot = (float) (Math.PI / 9);
         this.rightPad.zRot = 0.0F;
         this.leftPad.xRot = (float) (Math.PI / 9);
         this.leftPad.zRot = 0.0F;
      }
   }
}

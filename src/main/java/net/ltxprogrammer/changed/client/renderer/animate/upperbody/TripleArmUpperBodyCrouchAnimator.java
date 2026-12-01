package net.ltxprogrammer.changed.client.renderer.animate.upperbody;

import net.ltxprogrammer.changed.client.renderer.animate.HumanoidAnimator;
import net.ltxprogrammer.changed.client.renderer.model.AdvancedHumanoidModel;
import net.ltxprogrammer.changed.entity.ChangedEntity;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.NotNull;

public class TripleArmUpperBodyCrouchAnimator<T extends ChangedEntity, M extends AdvancedHumanoidModel<T>> extends AbstractUpperBodyAnimator<T, M> {
   public final ModelPart upperLeftArm;
   public final ModelPart upperRightArm;
   public final ModelPart middleLeftArm;
   public final ModelPart middleRightArm;
   public final ModelPart lowerLeftArm;
   public final ModelPart lowerRightArm;

   public TripleArmUpperBodyCrouchAnimator(
      ModelPart head,
      ModelPart torso,
      ModelPart upperLeftArm,
      ModelPart upperRightArm,
      ModelPart middleLeftArm,
      ModelPart middleRightArm,
      ModelPart lowerLeftArm,
      ModelPart lowerRightArm
   ) {
      super(head, torso, upperLeftArm, upperRightArm);
      this.upperLeftArm = upperLeftArm;
      this.upperRightArm = upperRightArm;
      this.middleLeftArm = middleLeftArm;
      this.middleRightArm = middleRightArm;
      this.lowerLeftArm = lowerLeftArm;
      this.lowerRightArm = lowerRightArm;
   }

   @Override
   public HumanoidAnimator.AnimateStage preferredStage() {
      return HumanoidAnimator.AnimateStage.CROUCH;
   }

   @Override
   public void setupAnim(@NotNull T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
      this.torso.z = Mth.lerp(this.core.ageLerp, -1.0F, -1.5F);
      this.head.z = this.torso.z;
      this.torso.xRot = Mth.lerp(this.core.ageLerp, 0.5F, 0.6F);
      this.upperRightArm.xRot += 0.3F;
      this.upperLeftArm.xRot += 0.3F;
      this.middleRightArm.xRot += 0.55F;
      this.middleLeftArm.xRot += 0.55F;
      this.lowerRightArm.xRot += 0.55F;
      this.lowerLeftArm.xRot += 0.55F;
      this.torso.y = Mth.lerp(this.core.ageLerp, 3.2F, 4.0F) + this.core.calculateTorsoPositionY();
      this.head.y = this.torso.y + 0.5F;
      this.upperLeftArm.y = this.torso.y + 2.25F;
      this.upperRightArm.y = this.torso.y + 2.25F;
      this.middleLeftArm.y = this.torso.y + 6.25F;
      this.middleRightArm.y = this.torso.y + 6.25F;
      this.lowerLeftArm.y = this.torso.y + 10.25F;
      this.lowerRightArm.y = this.torso.y + 10.25F;
      this.lowerLeftArm.z = this.middleLeftArm.z + 4.25F;
      this.lowerRightArm.z = this.middleRightArm.z + 4.25F;
   }
}

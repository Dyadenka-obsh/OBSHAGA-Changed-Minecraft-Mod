package net.ltxprogrammer.changed.client.renderer.animate.upperbody;

import net.ltxprogrammer.changed.client.renderer.animate.HumanoidAnimator;
import net.ltxprogrammer.changed.client.renderer.model.AdvancedHumanoidModel;
import net.ltxprogrammer.changed.entity.ChangedEntity;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.NotNull;

public class TripleArmUpperBodyStandAnimator<T extends ChangedEntity, M extends AdvancedHumanoidModel<T>> extends AbstractUpperBodyAnimator<T, M> {
   public final ModelPart upperLeftArm;
   public final ModelPart upperRightArm;
   public final ModelPart middleLeftArm;
   public final ModelPart middleRightArm;
   public final ModelPart lowerLeftArm;
   public final ModelPart lowerRightArm;

   public TripleArmUpperBodyStandAnimator(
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
      return HumanoidAnimator.AnimateStage.STAND;
   }

   @Override
   public void setupAnim(@NotNull T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
      this.torso.z = Mth.lerp(this.core.ageLerp, -0.2F, -0.8F);
      this.torso.z = Mth.lerp(limbSwingAmount, this.torso.z, 0.0F);
      this.head.z = this.torso.z;
      this.upperLeftArm.z = this.torso.z;
      this.upperRightArm.z = this.torso.z;
      this.middleLeftArm.z = this.torso.z;
      this.middleRightArm.z = this.torso.z;
      this.lowerLeftArm.z = this.torso.z;
      this.lowerRightArm.z = this.torso.z;
      this.torso.xRot = Mth.lerp(this.core.ageLerp, 0.06283186F, 0.07479983F);
      this.torso.xRot = Mth.lerp(limbSwingAmount, this.torso.xRot, 0.0F);
      this.torso.y = Mth.lerp(this.core.ageLerp, 0.0F, Mth.lerp(limbSwingAmount, 1.0F, 0.25F)) + this.core.calculateTorsoPositionY();
      this.head.y = this.torso.y + Mth.lerp(limbSwingAmount, 0.15F, 0.025F);
      this.upperLeftArm.y = this.torso.y + 2.0F;
      this.upperRightArm.y = this.torso.y + 2.0F;
      this.middleLeftArm.y = this.torso.y + 6.0F;
      this.middleRightArm.y = this.torso.y + 6.0F;
      this.lowerLeftArm.y = this.torso.y + 10.0F;
      this.lowerRightArm.y = this.torso.y + 10.0F;
   }
}

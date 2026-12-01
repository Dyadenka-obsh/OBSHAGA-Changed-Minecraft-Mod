package net.ltxprogrammer.changed.client.renderer.animate.upperbody;

import net.ltxprogrammer.changed.client.renderer.animate.HumanoidAnimator;
import net.ltxprogrammer.changed.client.renderer.model.AdvancedHumanoidModel;
import net.ltxprogrammer.changed.entity.ChangedEntity;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.NotNull;

public class SharkUpperBodyStandAnimator<T extends ChangedEntity, M extends AdvancedHumanoidModel<T>> extends AbstractUpperBodyAnimator<T, M> {
   public SharkUpperBodyStandAnimator(ModelPart head, ModelPart torso, ModelPart leftArm, ModelPart rightArm) {
      super(head, torso, leftArm, rightArm);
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
      this.leftArm.z = this.torso.z;
      this.rightArm.z = this.torso.z;
      this.torso.xRot = Mth.lerp(this.core.ageLerp, 0.06283186F, 0.07479983F);
      this.torso.xRot = Mth.lerp(limbSwingAmount, this.torso.xRot, 0.0F);
      this.torso.y = Mth.lerp(this.core.ageLerp, 0.0F, Mth.lerp(limbSwingAmount, 1.0F, 0.25F)) + this.core.calculateTorsoPositionY();
      this.head.y = this.torso.y + Mth.lerp(limbSwingAmount, 0.15F, 0.025F);
      this.leftArm.y = this.torso.y + 2.0F;
      this.rightArm.y = this.torso.y + 2.0F;
   }
}

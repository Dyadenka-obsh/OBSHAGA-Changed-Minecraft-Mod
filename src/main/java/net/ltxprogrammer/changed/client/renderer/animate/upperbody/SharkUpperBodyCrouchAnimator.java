package net.ltxprogrammer.changed.client.renderer.animate.upperbody;

import net.ltxprogrammer.changed.client.renderer.animate.HumanoidAnimator;
import net.ltxprogrammer.changed.client.renderer.model.AdvancedHumanoidModel;
import net.ltxprogrammer.changed.entity.ChangedEntity;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.NotNull;

public class SharkUpperBodyCrouchAnimator<T extends ChangedEntity, M extends AdvancedHumanoidModel<T>> extends AbstractUpperBodyAnimator<T, M> {
   public SharkUpperBodyCrouchAnimator(ModelPart head, ModelPart torso, ModelPart leftArm, ModelPart rightArm) {
      super(head, torso, leftArm, rightArm);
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
      this.rightArm.xRot += 0.3F;
      this.leftArm.xRot += 0.3F;
      this.torso.y = Mth.lerp(this.core.ageLerp, 3.2F, 4.0F) + this.core.calculateTorsoPositionY();
      this.head.y = this.torso.y + 0.5F;
      this.leftArm.y = this.torso.y + 2.25F;
      this.rightArm.y = this.torso.y + 2.25F;
   }
}

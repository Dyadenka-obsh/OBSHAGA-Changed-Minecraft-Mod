package net.ltxprogrammer.changed.client.renderer.animate.upperbody;

import net.ltxprogrammer.changed.client.renderer.animate.HumanoidAnimator;
import net.ltxprogrammer.changed.client.renderer.model.AdvancedHumanoidModel;
import net.ltxprogrammer.changed.entity.ChangedEntity;
import net.minecraft.client.model.geom.ModelPart;
import org.jetbrains.annotations.NotNull;

public class DragonUpperBodyCrouchAnimator<T extends ChangedEntity, M extends AdvancedHumanoidModel<T>> extends AbstractUpperBodyAnimator<T, M> {
   public DragonUpperBodyCrouchAnimator(ModelPart head, ModelPart torso, ModelPart leftArm, ModelPart rightArm) {
      super(head, torso, leftArm, rightArm);
   }

   @Override
   public HumanoidAnimator.AnimateStage preferredStage() {
      return HumanoidAnimator.AnimateStage.CROUCH;
   }

   @Override
   public void setupAnim(@NotNull T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
      this.torso.z = -1.0F;
      this.head.z = this.torso.z;
      this.torso.xRot = 0.5F;
      this.rightArm.xRot += 0.3F;
      this.leftArm.xRot += 0.3F;
      this.torso.y = 3.2F + this.core.calculateTorsoPositionY();
      this.head.y = this.torso.y + 0.5F;
      this.leftArm.y = this.torso.y + 2.25F;
      this.rightArm.y = this.torso.y + 2.25F;
   }
}

package net.ltxprogrammer.changed.client.renderer.animate.upperbody;

import net.ltxprogrammer.changed.client.renderer.animate.HumanoidAnimator;
import net.ltxprogrammer.changed.client.renderer.model.AdvancedHumanoidModel;
import net.ltxprogrammer.changed.entity.ChangedEntity;
import net.minecraft.client.model.geom.ModelPart;
import org.jetbrains.annotations.NotNull;

public class HoldEntityAnimator<T extends ChangedEntity, M extends AdvancedHumanoidModel<T>> extends AbstractUpperBodyAnimator<T, M> {
   public HoldEntityAnimator(ModelPart head, ModelPart torso, ModelPart leftArm, ModelPart rightArm) {
      super(head, torso, leftArm, rightArm);
   }

   @Override
   public HumanoidAnimator.AnimateStage preferredStage() {
      return HumanoidAnimator.AnimateStage.FINAL;
   }

   @Override
   public void setupAnim(@NotNull T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
      if (this.core.grabState == AdvancedHumanoidModel.GrabState.HOLD) {
         this.rightArm.xRot = this.torso.xRot + (float) (-Math.PI * 2.0 / 5.0);
         this.rightArm.yRot = this.torso.yRot + -0.9424779F;
         this.leftArm.xRot = this.torso.xRot + -1.6493361F;
         this.leftArm.yRot = this.torso.yRot + 0.9424779F;
         this.rightArm.z -= 2.5F;
         this.rightArm.y += 2.0F;
         this.leftArm.z -= 2.5F;
         this.leftArm.y += 2.0F;
      } else if (this.core.grabState == AdvancedHumanoidModel.GrabState.REACH) {
         this.rightArm.xRot = this.torso.xRot + -1.4137167F;
         this.rightArm.yRot = this.torso.yRot + (float) (Math.PI / 20);
         this.leftArm.xRot = this.torso.xRot + -1.4137167F;
         this.leftArm.yRot = this.torso.yRot + (float) (-Math.PI / 20);
      }
   }
}

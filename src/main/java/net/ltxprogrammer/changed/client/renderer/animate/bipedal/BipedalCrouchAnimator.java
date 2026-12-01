package net.ltxprogrammer.changed.client.renderer.animate.bipedal;

import net.ltxprogrammer.changed.client.renderer.animate.HumanoidAnimator;
import net.ltxprogrammer.changed.client.renderer.model.AdvancedHumanoidModel;
import net.ltxprogrammer.changed.entity.ChangedEntity;
import net.minecraft.client.model.geom.ModelPart;
import org.jetbrains.annotations.NotNull;

public class BipedalCrouchAnimator<T extends ChangedEntity, M extends AdvancedHumanoidModel<T>> extends AbstractBipedalAnimator<T, M> {
   public BipedalCrouchAnimator(ModelPart leftLeg, ModelPart rightLeg) {
      super(leftLeg, rightLeg);
   }

   @Override
   public HumanoidAnimator.AnimateStage preferredStage() {
      return HumanoidAnimator.AnimateStage.CROUCH;
   }

   @Override
   public void setupAnim(@NotNull T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
      this.rightLeg.z = 4.0F + (this.core.torsoLength - 12.0F) / 1.8304877F;
      this.leftLeg.z = 4.0F + (this.core.torsoLength - 12.0F) / 1.8304877F;
      this.rightLeg.y = this.core.calculateLegPositionY() + 0.2F;
      this.leftLeg.y = this.core.calculateLegPositionY() + 0.2F;
   }
}

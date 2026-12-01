package net.ltxprogrammer.changed.client.renderer.animate.wing;

import net.ltxprogrammer.changed.client.renderer.animate.HumanoidAnimator;
import net.ltxprogrammer.changed.client.renderer.model.AdvancedHumanoidModel;
import net.ltxprogrammer.changed.entity.ChangedEntity;
import net.minecraft.client.model.geom.ModelPart;
import org.jetbrains.annotations.NotNull;

public class BirdWingInitAnimator<T extends ChangedEntity, M extends AdvancedHumanoidModel<T>> extends AbstractArmWingAnimator<T, M> {
   public BirdWingInitAnimator(ModelPart leftWing, ModelPart leftSubWing, ModelPart rightWing, ModelPart rightSubWing) {
      super(leftWing, leftSubWing, rightWing, rightSubWing);
   }

   @Override
   public HumanoidAnimator.AnimateStage preferredStage() {
      return HumanoidAnimator.AnimateStage.INIT;
   }

   @Override
   public void setupAnim(@NotNull T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
      this.leftWing.xRot = 0.0F;
      this.leftWing.yRot = (float) (-Math.PI / 3);
      this.leftWing.zRot = 0.0F;
      this.leftSubWing.x = 0.0F;
      this.leftSubWing.y = 0.0F;
      this.leftSubWing.z = 0.0F;
      this.rightWing.xRot = 0.0F;
      this.rightWing.yRot = (float) (Math.PI / 3);
      this.rightWing.zRot = 0.0F;
      this.rightSubWing.x = 0.0F;
      this.rightSubWing.y = 0.0F;
      this.rightSubWing.z = 0.0F;
   }
}

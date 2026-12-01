package net.ltxprogrammer.changed.client.renderer.animate.wing;

import net.ltxprogrammer.changed.client.renderer.animate.HumanoidAnimator;
import net.ltxprogrammer.changed.client.renderer.model.AdvancedHumanoidModel;
import net.ltxprogrammer.changed.entity.ChangedEntity;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.NotNull;

public class BirdWingFallFlyAnimator<T extends ChangedEntity, M extends AdvancedHumanoidModel<T>> extends AbstractArmWingAnimator<T, M> {
   public BirdWingFallFlyAnimator(ModelPart leftWing, ModelPart leftSubWing, ModelPart rightWing, ModelPart rightSubWing) {
      super(leftWing, leftSubWing, rightWing, rightSubWing);
   }

   @Override
   public HumanoidAnimator.AnimateStage preferredStage() {
      return HumanoidAnimator.AnimateStage.FALL_FLY;
   }

   @Override
   public void setupAnim(@NotNull T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
      this.leftWing.yRot = Mth.lerp(this.core.fallFlyingAmount, this.leftWing.yRot, (float) (-Math.PI * 5.0 / 12.0));
      this.leftSubWing.x = Mth.lerp(this.core.fallFlyingAmount, this.leftSubWing.x, 4.0F);
      this.leftSubWing.y = Mth.lerp(this.core.fallFlyingAmount, this.leftSubWing.y, -2.0F);
      this.rightWing.yRot = Mth.lerp(this.core.fallFlyingAmount, this.rightWing.yRot, (float) (Math.PI * 5.0 / 12.0));
      this.rightSubWing.x = Mth.lerp(this.core.fallFlyingAmount, this.leftSubWing.x, -4.0F);
      this.rightSubWing.y = Mth.lerp(this.core.fallFlyingAmount, this.leftSubWing.y, -2.0F);
   }
}

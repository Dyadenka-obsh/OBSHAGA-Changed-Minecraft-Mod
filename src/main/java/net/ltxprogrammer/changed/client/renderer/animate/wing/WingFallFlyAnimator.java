package net.ltxprogrammer.changed.client.renderer.animate.wing;

import net.ltxprogrammer.changed.client.renderer.animate.HumanoidAnimator;
import net.ltxprogrammer.changed.client.renderer.model.AdvancedHumanoidModel;
import net.ltxprogrammer.changed.entity.ChangedEntity;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.NotNull;

public class WingFallFlyAnimator<T extends ChangedEntity, M extends AdvancedHumanoidModel<T>> extends AbstractWingAnimator<T, M> {
   public WingFallFlyAnimator(ModelPart leftWing, ModelPart rightWing) {
      super(leftWing, rightWing);
   }

   @Override
   public HumanoidAnimator.AnimateStage preferredStage() {
      return HumanoidAnimator.AnimateStage.FALL_FLY;
   }

   @Override
   public void setupAnim(@NotNull T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
      float fallFlyingTicks = (float)entity.getFallFlyingTicks();
      float fallFlyingAmount = Mth.clamp(fallFlyingTicks * fallFlyingTicks / 100.0F, 0.0F, 1.0F);
      this.rightWing.zRot = Mth.lerp(fallFlyingAmount, this.rightWing.zRot, 0.8F);
      this.leftWing.zRot = Mth.lerp(fallFlyingAmount, this.leftWing.zRot, -0.8F);
   }
}

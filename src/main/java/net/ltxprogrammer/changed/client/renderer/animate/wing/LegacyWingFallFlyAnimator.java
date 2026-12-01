package net.ltxprogrammer.changed.client.renderer.animate.wing;

import net.ltxprogrammer.changed.client.renderer.animate.HumanoidAnimator;
import net.ltxprogrammer.changed.client.renderer.model.AdvancedHumanoidModel;
import net.ltxprogrammer.changed.entity.ChangedEntity;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.NotNull;

public class LegacyWingFallFlyAnimator<T extends ChangedEntity, M extends AdvancedHumanoidModel<T>> extends AbstractLegacyWingAnimator<T, M> {
   public LegacyWingFallFlyAnimator(
      ModelPart leftWingRoot, ModelPart leftWingBone1, ModelPart leftWingBone2, ModelPart rightWingRoot, ModelPart rightWingBone1, ModelPart rightWingBone2
   ) {
      super(leftWingRoot, leftWingBone1, leftWingBone2, rightWingRoot, rightWingBone1, rightWingBone2);
   }

   @Override
   public HumanoidAnimator.AnimateStage preferredStage() {
      return HumanoidAnimator.AnimateStage.FALL_FLY;
   }

   @Override
   public void setupAnim(@NotNull T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
      float fallFlyingTicks = (float)entity.getFallFlyingTicks();
      float fallFlyingAmount = Mth.clamp(fallFlyingTicks * fallFlyingTicks / 100.0F, 0.0F, 1.0F);
      this.leftWingRoot.xRot = Mth.lerp(fallFlyingAmount, this.leftWingRoot.xRot, 0.0F);
      this.leftWingRoot.yRot = Mth.lerp(fallFlyingAmount, this.leftWingRoot.yRot, 0.087266F);
      this.leftWingRoot.zRot = Mth.lerp(fallFlyingAmount, this.leftWingRoot.zRot, 0.0F);
      this.rightWingRoot.xRot = Mth.lerp(fallFlyingAmount, this.rightWingRoot.xRot, 0.0F);
      this.rightWingRoot.yRot = Mth.lerp(fallFlyingAmount, this.rightWingRoot.yRot, -0.087266F);
      this.rightWingRoot.zRot = Mth.lerp(fallFlyingAmount, this.rightWingRoot.zRot, 0.0F);
      this.leftWingBone1.zRot = Mth.lerp(fallFlyingAmount, this.leftWingBone1.zRot, -0.523598F);
      this.leftWingBone2.zRot = Mth.lerp(fallFlyingAmount, this.leftWingBone2.zRot, -0.959931F);
      this.rightWingBone1.zRot = Mth.lerp(fallFlyingAmount, this.rightWingBone1.zRot, 0.523598F);
      this.rightWingBone2.zRot = Mth.lerp(fallFlyingAmount, this.rightWingBone2.zRot, 0.959931F);
   }
}

package net.ltxprogrammer.changed.client.renderer.animate.wing;

import net.ltxprogrammer.changed.client.renderer.animate.HumanoidAnimator;
import net.ltxprogrammer.changed.client.renderer.model.AdvancedHumanoidModel;
import net.ltxprogrammer.changed.entity.ChangedEntity;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.NotNull;

public class BirdWingCreativeFlyAnimator<T extends ChangedEntity, M extends AdvancedHumanoidModel<T>> extends AbstractArmWingAnimator<T, M> {
   public BirdWingCreativeFlyAnimator(ModelPart leftWing, ModelPart leftSubWing, ModelPart rightWing, ModelPart rightSubWing) {
      super(leftWing, leftSubWing, rightWing, rightSubWing);
   }

   @Override
   public HumanoidAnimator.AnimateStage preferredStage() {
      return HumanoidAnimator.AnimateStage.CREATIVE_FLY;
   }

   @Override
   public void setupAnim(@NotNull T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
      this.leftWing.yRot = Mth.lerp(this.core.flyAmount, this.leftWing.yRot, (float) (-Math.PI * 5.0 / 12.0));
      this.leftSubWing.x = Mth.lerp(this.core.flyAmount, this.leftSubWing.x, 4.0F);
      this.leftSubWing.y = Mth.lerp(this.core.flyAmount, this.leftSubWing.y, -2.0F);
      this.rightWing.yRot = Mth.lerp(this.core.flyAmount, this.rightWing.yRot, (float) (Math.PI * 5.0 / 12.0));
      this.rightSubWing.x = Mth.lerp(this.core.flyAmount, this.leftSubWing.x, -4.0F);
      this.rightSubWing.y = Mth.lerp(this.core.flyAmount, this.leftSubWing.y, -2.0F);
   }
}

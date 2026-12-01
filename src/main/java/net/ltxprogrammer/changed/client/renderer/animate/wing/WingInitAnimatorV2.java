package net.ltxprogrammer.changed.client.renderer.animate.wing;

import net.ltxprogrammer.changed.client.renderer.animate.HumanoidAnimator;
import net.ltxprogrammer.changed.client.renderer.model.AdvancedHumanoidModel;
import net.ltxprogrammer.changed.entity.ChangedEntity;
import net.minecraft.client.model.geom.ModelPart;
import org.jetbrains.annotations.NotNull;

public class WingInitAnimatorV2<T extends ChangedEntity, M extends AdvancedHumanoidModel<T>> extends AbstractWingAnimatorV2<T, M> {
   public WingInitAnimatorV2(
      ModelPart leftWingRoot, ModelPart leftWingBone1, ModelPart leftWingBone2, ModelPart rightWingRoot, ModelPart rightWingBone1, ModelPart rightWingBone2
   ) {
      super(leftWingRoot, leftWingBone1, leftWingBone2, rightWingRoot, rightWingBone1, rightWingBone2);
   }

   @Override
   public HumanoidAnimator.AnimateStage preferredStage() {
      return HumanoidAnimator.AnimateStage.INIT;
   }

   @Override
   public void setupAnim(@NotNull T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
      this.leftWingRoot.xRot = 0.12431631F;
      this.leftWingRoot.yRot = -0.509966F;
      this.leftWingRoot.zRot = 0.29424158F;
      this.rightWingRoot.xRot = -0.12431631F;
      this.rightWingRoot.yRot = 0.509966F;
      this.rightWingRoot.zRot = 0.29424158F;
      this.leftWingBone1.xRot = 0.0F;
      this.leftWingBone1.yRot = 0.0F;
      this.leftWingBone1.zRot = 0.0F;
      this.leftWingBone2.xRot = 0.0F;
      this.leftWingBone2.yRot = 0.0F;
      this.leftWingBone2.zRot = 0.43633232F;
      this.rightWingBone1.xRot = 0.0F;
      this.rightWingBone1.yRot = 0.0F;
      this.rightWingBone1.zRot = 0.0F;
      this.rightWingBone2.xRot = 0.0F;
      this.rightWingBone2.yRot = 0.0F;
      this.rightWingBone2.zRot = 0.43633232F;
   }
}

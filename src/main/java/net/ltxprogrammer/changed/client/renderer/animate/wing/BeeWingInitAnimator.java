package net.ltxprogrammer.changed.client.renderer.animate.wing;

import net.ltxprogrammer.changed.client.renderer.animate.HumanoidAnimator;
import net.ltxprogrammer.changed.client.renderer.model.AdvancedHumanoidModel;
import net.ltxprogrammer.changed.entity.ChangedEntity;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.NotNull;

public class BeeWingInitAnimator<T extends ChangedEntity, M extends AdvancedHumanoidModel<T>> extends HumanoidAnimator.Animator<T, M> {
   public final ModelPart leftWingRoot;
   public final ModelPart rightWingRoot;

   public BeeWingInitAnimator(ModelPart leftWingRoot, ModelPart rightWingRoot) {
      this.leftWingRoot = leftWingRoot;
      this.rightWingRoot = rightWingRoot;
   }

   @Override
   public HumanoidAnimator.AnimateStage preferredStage() {
      return HumanoidAnimator.AnimateStage.INIT;
   }

   @Override
   public void setupAnim(@NotNull T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
      float wingRootYAgeLerp = Mth.lerp(this.core.ageLerp, 0.174532F, 0.3490659F);
      float wingRootZAgeLerp = Mth.lerp(this.core.ageLerp, 0.174532F, (float) (Math.PI / 12));
      this.leftWingRoot.xRot = 0.0F;
      this.leftWingRoot.yRot = -wingRootYAgeLerp;
      this.leftWingRoot.zRot = -wingRootZAgeLerp;
      this.rightWingRoot.xRot = 0.0F;
      this.rightWingRoot.yRot = wingRootYAgeLerp;
      this.rightWingRoot.zRot = wingRootZAgeLerp;
   }
}

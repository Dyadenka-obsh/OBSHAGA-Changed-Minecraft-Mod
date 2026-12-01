package net.ltxprogrammer.changed.client.renderer.animate.ears;

import net.ltxprogrammer.changed.client.renderer.animate.HumanoidAnimator;
import net.ltxprogrammer.changed.client.renderer.model.AdvancedHumanoidModel;
import net.ltxprogrammer.changed.entity.ChangedEntity;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.NotNull;

public class BeeAntennaeInitAnimator<T extends ChangedEntity, M extends AdvancedHumanoidModel<T>> extends AbstractEarsAnimator<T, M> {
   public BeeAntennaeInitAnimator(ModelPart leftEar, ModelPart rightEar) {
      super(leftEar, rightEar);
   }

   @Override
   public HumanoidAnimator.AnimateStage preferredStage() {
      return HumanoidAnimator.AnimateStage.INIT;
   }

   @Override
   public void setupAnim(@NotNull T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
      float tailDrag = entity.getTailDragAmount(this.core.partialTicks);
      this.rightEar.zRot = Mth.lerp(this.core.ageLerp * 0.85F, -0.08726646F, 0.04363323F);
      this.rightEar.xRot = Mth.lerp(this.core.ageLerp * 0.65F, -0.08726646F, 0.04363323F);
      this.rightEar.yRot = Mth.clamp(tailDrag * 0.5F, (float) (-Math.PI / 8), (float) (Math.PI / 4));
      this.leftEar.zRot = -Mth.lerp(this.core.ageLerp * 0.85F, -0.08726646F, 0.04363323F);
      this.leftEar.xRot = -Mth.lerp(this.core.ageLerp * 0.65F, -0.08726646F, 0.04363323F);
      this.leftEar.yRot = Mth.clamp(tailDrag * 0.5F, (float) (-Math.PI / 4), (float) (Math.PI / 8));
   }
}

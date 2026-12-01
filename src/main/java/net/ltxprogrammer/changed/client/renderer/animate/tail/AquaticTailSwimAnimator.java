package net.ltxprogrammer.changed.client.renderer.animate.tail;

import java.util.List;
import net.ltxprogrammer.changed.client.renderer.animate.HumanoidAnimator;
import net.ltxprogrammer.changed.client.renderer.model.AdvancedHumanoidModel;
import net.ltxprogrammer.changed.entity.ChangedEntity;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.NotNull;

public class AquaticTailSwimAnimator<T extends ChangedEntity, M extends AdvancedHumanoidModel<T>> extends AbstractTailAnimator<T, M> {
   public AquaticTailSwimAnimator(ModelPart tail, List<ModelPart> tailJoints) {
      super(tail, tailJoints);
   }

   @Override
   public HumanoidAnimator.AnimateStage preferredStage() {
      return HumanoidAnimator.AnimateStage.SWIM;
   }

   @Override
   public void setupAnim(@NotNull T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
      this.tail.xRot = Mth.lerp(this.core.swimAmount, this.tail.xRot, -1.1F);
      float oldZ = this.tail.zRot;
      this.tail.zRot = Mth.lerp(this.core.swimAmount, 0.0F, this.tail.yRot);
      this.tail.yRot = Mth.lerp(this.core.swimAmount, oldZ, 0.0F);
      this.tail.zRot = Mth.lerp(this.core.swimAmount, this.tail.zRot, 0.25F * Mth.cos(limbSwing * 0.33333334F + (float) Math.PI));
   }
}

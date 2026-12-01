package net.ltxprogrammer.changed.client.renderer.animate.tail;

import java.util.List;
import net.ltxprogrammer.changed.client.renderer.animate.HumanoidAnimator;
import net.ltxprogrammer.changed.client.renderer.model.AdvancedHumanoidModel;
import net.ltxprogrammer.changed.entity.ChangedEntity;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.NotNull;

public class SharkTailSwimAnimator<T extends ChangedEntity, M extends AdvancedHumanoidModel<T>> extends AbstractTailAnimator<T, M> {
   public SharkTailSwimAnimator(ModelPart tail, List<ModelPart> tailJoints) {
      super(tail, tailJoints);
   }

   @Override
   public HumanoidAnimator.AnimateStage preferredStage() {
      return HumanoidAnimator.AnimateStage.SWIM;
   }

   @Override
   public void setupAnim(@NotNull T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
      this.tail.xRot = Mth.lerp(this.core.swimAmount, this.tail.xRot, (float) (-Math.PI * 3.0 / 8.0));
      this.tail.zRot = Mth.lerp(this.core.swimAmount, this.tail.zRot, 0.0F);
      this.tail.yRot = Mth.lerp(this.core.swimAmount, this.tail.yRot, 0.0F);
      float offset = 0.0F;

      for (ModelPart joint : this.tailJoints) {
         joint.yRot = Mth.lerp(this.core.swimAmount, joint.yRot, -0.35F * Mth.cos(limbSwing * 0.25F - (float) (Math.PI / 3) * offset));
         joint.xRot = Mth.lerp(this.core.swimAmount, joint.xRot, 0.0F);
         joint.zRot = Mth.lerp(this.core.swimAmount, joint.zRot, 0.0F);
         offset -= 0.75F;
      }
   }
}

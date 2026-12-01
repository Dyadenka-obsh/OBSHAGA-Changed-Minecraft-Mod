package net.ltxprogrammer.changed.client.renderer.animate.upperbody;

import net.ltxprogrammer.changed.client.renderer.animate.HumanoidAnimator;
import net.ltxprogrammer.changed.client.renderer.model.AdvancedHumanoidModel;
import net.ltxprogrammer.changed.entity.ChangedEntity;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.NotNull;

public class OrcaHeadSwimAnimator<T extends ChangedEntity, M extends AdvancedHumanoidModel<T>> extends AbstractHeadAnimator<T, M> {
   public OrcaHeadSwimAnimator(ModelPart head) {
      super(head);
   }

   @Override
   public HumanoidAnimator.AnimateStage preferredStage() {
      return HumanoidAnimator.AnimateStage.SWIM;
   }

   @Override
   public void setupAnim(@NotNull T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
      float midSegmentSway = -0.2F * Mth.cos(limbSwing * 0.25F - (float) (-Math.PI / 4));
      float headSway = -0.15F * Mth.cos(limbSwing * 0.25F - (float) (-Math.PI / 2));
      float headOffset = Mth.map(midSegmentSway, -0.35F, 0.35F, 2.0F, -2.0F);
      this.head.z = this.head.z + Mth.lerp(this.core.swimAmount, 0.0F, headOffset * 1.5F);
      this.head.xRot = this.head.xRot + Mth.lerp(this.core.swimAmount, 0.0F, headSway);
   }
}

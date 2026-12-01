package net.ltxprogrammer.changed.client.renderer.animate.legless;

import java.util.List;
import net.ltxprogrammer.changed.client.renderer.animate.HumanoidAnimator;
import net.ltxprogrammer.changed.client.renderer.model.AdvancedHumanoidModel;
import net.ltxprogrammer.changed.entity.ChangedEntity;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.NotNull;

public class LeglessInitAnimator<T extends ChangedEntity, M extends AdvancedHumanoidModel<T>> extends AbstractLeglessAnimator<T, M> {
   public LeglessInitAnimator(ModelPart abdomen, ModelPart lowerAbdomen, ModelPart tail, List<ModelPart> tailJoints) {
      super(abdomen, lowerAbdomen, tail, tailJoints);
   }

   @Override
   public HumanoidAnimator.AnimateStage preferredStage() {
      return HumanoidAnimator.AnimateStage.INIT;
   }

   @Override
   public void setupAnim(@NotNull T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
      float slitherAmount = Math.min(0.5F, limbSwingAmount);
      this.abdomen.xRot = (float)Math.toRadians(-12.5);
      this.abdomen.yRot = Mth.cos(limbSwing * 0.33333334F + (float) (Math.PI / 2)) * 0.6F * slitherAmount;
      this.abdomen.zRot = Mth.cos(limbSwing * 0.33333334F) * 0.6F * slitherAmount;
      this.abdomen.x = 0.0F;
      this.lowerAbdomen.xRot = (float)Math.toRadians(50.0);
      this.lowerAbdomen.yRot = this.abdomen.yRot;
      this.lowerAbdomen.zRot = this.abdomen.zRot;
      this.tail.xRot = (float)Math.toRadians(40.0);
      this.tail.yRot = 0.0F;
      this.tail.zRot = 0.0F;
      float offset = 0.0F;

      for (ModelPart joint : this.tailJoints) {
         joint.zRot = -0.35F * Mth.cos(limbSwing * 0.33333334F - (float) (Math.PI / 3) * offset) * slitherAmount;
         joint.xRot = 0.0F;
         joint.yRot = 0.0F;
         offset += 0.75F;
      }
   }
}

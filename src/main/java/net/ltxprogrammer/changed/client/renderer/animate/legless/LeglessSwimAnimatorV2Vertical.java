package net.ltxprogrammer.changed.client.renderer.animate.legless;

import java.util.List;
import net.ltxprogrammer.changed.client.renderer.animate.HumanoidAnimator;
import net.ltxprogrammer.changed.client.renderer.model.AdvancedHumanoidModel;
import net.ltxprogrammer.changed.entity.ChangedEntity;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.NotNull;

public class LeglessSwimAnimatorV2Vertical<T extends ChangedEntity, M extends AdvancedHumanoidModel<T>> extends AbstractLeglessAnimator<T, M> {
   public static final float SWIM_AMOUNT = 0.2F;

   public LeglessSwimAnimatorV2Vertical(ModelPart abdomen, ModelPart lowerAbdomen, ModelPart tail, List<ModelPart> tailJoints) {
      super(abdomen, lowerAbdomen, tail, tailJoints);
   }

   @Override
   public HumanoidAnimator.AnimateStage preferredStage() {
      return HumanoidAnimator.AnimateStage.SWIM;
   }

   @Override
   public void setupAnim(@NotNull T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
      float midSegmentSway = -0.2F * Mth.cos(limbSwing * 0.25F - (float) (Math.PI / 4));
      float legSway = -0.2F * Mth.cos(limbSwing * 0.25F - -0.0F);
      float legSway2 = -0.2F * Mth.cos(limbSwing * 0.25F - (float) (Math.PI / 6));
      float legSway3 = -0.2F * Mth.cos(limbSwing * 0.25F - (float) (Math.PI / 3));
      this.abdomen.yRot = Mth.lerp(this.core.swimAmount, this.abdomen.yRot, 0.0F);
      this.abdomen.zRot = Mth.lerp(this.core.swimAmount, this.abdomen.zRot, 0.0F);
      this.abdomen.xRot = Mth.lerp(this.core.swimAmount, this.abdomen.xRot, legSway);
      this.lowerAbdomen.yRot = Mth.lerp(this.core.swimAmount, this.lowerAbdomen.yRot, 0.0F);
      this.lowerAbdomen.zRot = Mth.lerp(this.core.swimAmount, this.lowerAbdomen.zRot, 0.0F);
      this.lowerAbdomen.xRot = Mth.lerp(this.core.swimAmount, this.lowerAbdomen.xRot, legSway2);
      this.tail.yRot = Mth.lerp(this.core.swimAmount, this.tail.yRot, 0.0F);
      this.tail.zRot = Mth.lerp(this.core.swimAmount, this.tail.zRot, 0.0F);
      this.tail.xRot = Mth.lerp(this.core.swimAmount, this.tail.xRot, legSway3);
      float offset = 1.0F;

      for (ModelPart joint : this.tailJoints) {
         joint.xRot = Mth.lerp(this.core.swimAmount, joint.xRot, -0.35F * Mth.cos(limbSwing * 0.25F - (float) (Math.PI / 3) * offset));
         joint.yRot = Mth.lerp(this.core.swimAmount, joint.yRot, 0.0F);
         joint.zRot = Mth.lerp(this.core.swimAmount, joint.zRot, 0.0F);
         offset += 0.75F;
      }
   }
}

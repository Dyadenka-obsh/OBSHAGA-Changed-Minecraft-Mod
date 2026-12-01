package net.ltxprogrammer.changed.client.renderer.animate.legless;

import java.util.List;
import net.ltxprogrammer.changed.client.renderer.animate.HumanoidAnimator;
import net.ltxprogrammer.changed.client.renderer.model.AdvancedHumanoidModel;
import net.ltxprogrammer.changed.entity.ChangedEntity;
import net.ltxprogrammer.changed.entity.SpringType;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.NotNull;

public class LeglessSlitherAnimator<T extends ChangedEntity, M extends AdvancedHumanoidModel<T>> extends AbstractLeglessAnimator<T, M> {
   public static float SLITHER_AMOUNT = 0.9F;
   public static float SLITHER_CURVE = 0.6F;
   public static float SEGMENT_SIZE = 1.7F;
   public static float SLITHER_RATE = 0.5F;

   public LeglessSlitherAnimator(ModelPart abdomen, ModelPart lowerAbdomen, ModelPart tail, List<ModelPart> tailJoints) {
      super(abdomen, lowerAbdomen, tail, tailJoints);
   }

   @Override
   public HumanoidAnimator.AnimateStage preferredStage() {
      return HumanoidAnimator.AnimateStage.SWIM;
   }

   public float slitherAnim(float segmentPosition, float time) {
      return SLITHER_AMOUNT * Mth.sin(SLITHER_CURVE * segmentPosition - time) * (Math.min(segmentPosition, 2.0F * SEGMENT_SIZE) / (2.0F * SEGMENT_SIZE));
   }

   public float slitherAngle(float segmentPosition, float time, float lastPosition) {
      return (this.slitherAnim(segmentPosition, time) - lastPosition) / SEGMENT_SIZE;
   }

   public float slitherAngle(float segmentPosition, float time) {
      return this.slitherAngle(segmentPosition, time, this.slitherAnim(segmentPosition - SEGMENT_SIZE, time));
   }

   public float slitherDeltaAngle(float segmentPosition, float time) {
      float x0 = this.slitherAnim(segmentPosition, time);
      float x1 = this.slitherAnim(segmentPosition - SEGMENT_SIZE, time);
      float x2 = this.slitherAnim(segmentPosition - 2.0F * SEGMENT_SIZE, time);
      return (x0 - x1 - (x1 - x2)) / SEGMENT_SIZE;
   }

   @Override
   public void setupAnim(@NotNull T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
      float tailDrag = entity.getTailDragAmount(this.core.partialTicks) * 0.5F;
      float verticalDrag = entity.getSimulatedSpring(SpringType.HEAVY_STRONG, SpringType.Direction.VERTICAL, this.core.partialTicks) * 0.4F;
      if (entity.onGround()) {
         verticalDrag = Math.min(0.0F, verticalDrag);
      }

      float overallAngle = 0.0F;
      float segmentPosition = SEGMENT_SIZE;
      this.abdomen.xRot = Mth.lerp(this.core.swimAmount, this.abdomen.xRot, 0.0F);
      this.abdomen.yRot = Mth.lerp(this.core.swimAmount, this.abdomen.yRot, 0.0F);
      this.abdomen.zRot = Mth.lerp(this.core.swimAmount, this.abdomen.zRot, this.slitherAnim(segmentPosition, limbSwing * SLITHER_RATE) * 0.5F);
      overallAngle += this.abdomen.zRot;
      segmentPosition += SEGMENT_SIZE;
      this.lowerAbdomen.xRot = Mth.lerp(this.core.swimAmount, this.lowerAbdomen.xRot, -verticalDrag);
      this.lowerAbdomen.yRot = Mth.lerp(this.core.swimAmount, this.lowerAbdomen.yRot, 0.0F);
      this.lowerAbdomen.zRot = Mth.lerp(
         this.core.swimAmount, this.lowerAbdomen.zRot, this.slitherAngle(segmentPosition, limbSwing * SLITHER_RATE) - overallAngle
      );
      overallAngle += this.lowerAbdomen.zRot;
      segmentPosition += SEGMENT_SIZE;
      this.tail.xRot = Mth.lerp(this.core.swimAmount, this.tail.xRot, -verticalDrag);
      this.tail.yRot = Mth.lerp(this.core.swimAmount, this.tail.yRot, 0.0F);
      this.tail.zRot = Mth.lerp(this.core.swimAmount, this.tail.zRot, this.slitherAngle(segmentPosition, limbSwing * SLITHER_RATE) - overallAngle);
      overallAngle += this.tail.zRot;
      this.tail.zRot -= tailDrag * 1.5F;
      segmentPosition += SEGMENT_SIZE;

      for (ModelPart joint : this.tailJoints) {
         joint.zRot = Mth.lerp(this.core.swimAmount, joint.zRot, this.slitherAngle(segmentPosition, limbSwing * SLITHER_RATE) - overallAngle);
         joint.xRot = Mth.lerp(this.core.swimAmount, joint.xRot, -verticalDrag);
         joint.yRot = Mth.lerp(this.core.swimAmount, joint.yRot, 0.0F);
         overallAngle += joint.zRot;
         joint.zRot = joint.zRot - Mth.lerp(this.core.swimAmount, 0.0F, tailDrag * 1.5F);
         segmentPosition += SEGMENT_SIZE;
      }
   }
}

package net.ltxprogrammer.changed.client.renderer.animate.legless;

import java.util.List;
import net.ltxprogrammer.changed.client.renderer.animate.HumanoidAnimator;
import net.ltxprogrammer.changed.client.renderer.model.AdvancedHumanoidModel;
import net.ltxprogrammer.changed.entity.ChangedEntity;
import net.ltxprogrammer.changed.entity.SpringType;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.NotNull;

public class LeglessInitAnimatorV2<T extends ChangedEntity, M extends AdvancedHumanoidModel<T>> extends AbstractLeglessAnimator<T, M> {
   public static float SLITHER_AMOUNT = 0.9F;
   public static float SLITHER_CURVE = 0.6F;
   public static float SEGMENT_SIZE = 1.7F;
   public static float SLITHER_RATE = 0.5F;

   public LeglessInitAnimatorV2(ModelPart abdomen, ModelPart lowerAbdomen, ModelPart tail, List<ModelPart> tailJoints) {
      super(abdomen, lowerAbdomen, tail, tailJoints);
   }

   @Override
   public HumanoidAnimator.AnimateStage preferredStage() {
      return HumanoidAnimator.AnimateStage.INIT;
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
      float overallAngle = 0.0F;
      float segmentPosition = SEGMENT_SIZE;
      this.abdomen.xRot = (float)Math.toRadians(-12.5);
      this.abdomen.yRot = this.slitherAnim(segmentPosition, limbSwing * SLITHER_RATE) * 0.5F;
      this.abdomen.zRot = 0.0F;
      this.abdomen.x = 0.0F;
      overallAngle += -this.abdomen.yRot;
      segmentPosition += SEGMENT_SIZE * 2.0F;
      this.lowerAbdomen.xRot = (float)Math.toRadians(42.5);
      this.lowerAbdomen.yRot = 0.0F;
      this.lowerAbdomen.zRot = 0.0F;
      this.tail.xRot = (float)Math.toRadians(60.0);
      this.tail.zRot = 0.0F;
      this.tail.yRot = 0.0F;
      float tailDrag = entity.getTailDragAmount(this.core.partialTicks) * 0.5F;
      float verticalDrag = entity.getSimulatedSpring(SpringType.HEAVY_STRONG, SpringType.Direction.VERTICAL, this.core.partialTicks) * 0.4F;
      if (entity.onGround()) {
         verticalDrag = Math.min(0.0F, verticalDrag);
      }

      for (ModelPart joint : this.tailJoints) {
         joint.zRot = this.slitherAngle(segmentPosition, limbSwing * SLITHER_RATE) - overallAngle;
         joint.yRot = 0.0F;
         joint.xRot = -verticalDrag;
         overallAngle += joint.zRot;
         joint.zRot -= tailDrag * 1.5F;
         segmentPosition += SEGMENT_SIZE;
      }
   }
}

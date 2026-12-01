package net.ltxprogrammer.changed.client.renderer.animate.legless;

import java.util.List;
import net.ltxprogrammer.changed.client.renderer.animate.HumanoidAnimator;
import net.ltxprogrammer.changed.client.renderer.model.AdvancedHumanoidModel;
import net.ltxprogrammer.changed.entity.ChangedEntity;
import net.ltxprogrammer.changed.entity.beast.NagaEntity;
import net.ltxprogrammer.changed.util.CameraUtil;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.NotNull;
import org.joml.Matrix3f;
import org.joml.Vector3f;

public class NagaInitAnimator<T extends ChangedEntity & NagaEntity, M extends AdvancedHumanoidModel<T>> extends AbstractNagaAnimator<T, M> {
   protected final Matrix3f cumulativeRotation = new Matrix3f();
   protected final Matrix3f inverseCumulativeRotation = new Matrix3f();
   protected final Matrix3f localRotation = new Matrix3f();

   public NagaInitAnimator(ModelPart waist, ModelPart upperAbdomen, ModelPart lowerAbdomen, ModelPart tailStart, List<ModelPart> tailJoints) {
      super(waist, upperAbdomen, lowerAbdomen, tailStart, tailJoints);
   }

   @Override
   public HumanoidAnimator.AnimateStage preferredStage() {
      return HumanoidAnimator.AnimateStage.INIT;
   }

   @Override
   public void setupAnim(@NotNull T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
      float yBodyRot = (float) (Math.PI / 180.0) * Mth.rotLerp(this.core.partialTicks, entity.yBodyRotO, entity.yBodyRot);
      NagaEntity.SlitherJoint slitherJoint = entity.getSlitherJoint(0);
      NagaEntity.SlitherJoint nextJoint = entity.getSlitherJoint(1);
      Vector3f facing = new Vector3f(
            nextJoint.getJointX(this.core.partialTicks), nextJoint.getJointY(this.core.partialTicks), nextJoint.getJointZ(this.core.partialTicks)
         )
         .sub(slitherJoint.getJointX(this.core.partialTicks), slitherJoint.getJointY(this.core.partialTicks), slitherJoint.getJointZ(this.core.partialTicks))
         .normalize()
         .mul(1.0F, -1.0F, -1.0F);
      float yTailRot = (float)Math.atan2((double)facing.x, (double)facing.z);
      float dyBodyRot = yBodyRot - yTailRot;
      float var19 = (float)Mth.sign((double)dyBodyRot) * ((Mth.abs(dyBodyRot) + (float) Math.PI) % (float) (Math.PI * 2) - (float) Math.PI);
      NagaEntity.SlitherJoint slitherJointx = entity.getSlitherJoint(0);
      Vector3f abdomenAngle = new Vector3f(0.0F, this.core.legLength / 16.0F, 0.0F)
         .sub(slitherJointx.getJointX(this.core.partialTicks), slitherJointx.getJointY(this.core.partialTicks), slitherJointx.getJointZ(this.core.partialTicks))
         .normalize();
      float f1 = -(yBodyRot + (float) (Math.PI / 2));
      float slitherAngle = (float)(-Math.acos((double)abdomenAngle.dot(0.0F, 1.0F, 0.0F)))
         * (float)Mth.sign((double)abdomenAngle.dot(Mth.sin(f1), 0.0F, Mth.cos(f1)));
      this.waist.x = 0.0F;
      this.waist.y = this.core.calculateLegPositionY();
      this.waist.z = 0.0F;
      this.tailStart.xRot = 0.0F;
      this.tailStart.zRot = 0.0F;
      this.tailStart.yRot = 0.0F;
      this.tailJoints.forEach(joint -> {
         joint.xRot = 0.0F;
         joint.yRot = 0.0F;
         joint.zRot = 0.0F;
      });
      this.cumulativeRotation.identity();
      this.cumulativeRotation.rotateY(yBodyRot);
      this.localRotation.rotationZYX(0.0F, yBodyRot - var19 * 0.25F, 0.0F);
      this.cumulativeRotation.invert(this.inverseCumulativeRotation);
      this.inverseCumulativeRotation.mul(this.localRotation, this.localRotation);
      CameraUtil.decomposeZYX(this.localRotation, this.waist);
      this.cumulativeRotation.mul(this.localRotation);
      this.localRotation.rotationY(yBodyRot - var19 * 0.5F).rotateZ(slitherAngle).rotateX((float) (-Math.PI / 9));
      this.cumulativeRotation.invert(this.inverseCumulativeRotation);
      this.inverseCumulativeRotation.mul(this.localRotation, this.localRotation);
      CameraUtil.decomposeZYX(this.localRotation, this.upperAbdomen);
      this.cumulativeRotation.mul(this.localRotation);
      this.localRotation.rotationY(yBodyRot - var19 * 0.75F).rotateZ(slitherAngle).rotateX(0.87266463F);
      this.cumulativeRotation.invert(this.inverseCumulativeRotation);
      this.inverseCumulativeRotation.mul(this.localRotation, this.localRotation);
      CameraUtil.decomposeZYX(this.localRotation, this.lowerAbdomen);
      this.cumulativeRotation.mul(this.localRotation);

      for (int i = 0; i < entity.getSlitherJointCount() - 1 && i < this.tailJoints.size() + 1; i++) {
         ModelPart modelPart = i == 0 ? this.tailStart : this.tailJoints.get(i - 1);
         NagaEntity.SlitherJoint slitherJointxx = entity.getSlitherJoint(i);
         NagaEntity.SlitherJoint nextJointx = entity.getSlitherJoint(i + 1);
         Vector3f facingx = new Vector3f(
               nextJointx.getJointX(this.core.partialTicks), nextJointx.getJointY(this.core.partialTicks), nextJointx.getJointZ(this.core.partialTicks)
            )
            .sub(
               slitherJointxx.getJointX(this.core.partialTicks),
               slitherJointxx.getJointY(this.core.partialTicks),
               slitherJointxx.getJointZ(this.core.partialTicks)
            )
            .normalize()
            .mul(1.0F, -1.0F, -1.0F);
         Vector3f up = new Vector3f(
               nextJointx.getNormalX(this.core.partialTicks), nextJointx.getNormalY(this.core.partialTicks), nextJointx.getNormalZ(this.core.partialTicks)
            )
            .add(
               slitherJointxx.getNormalX(this.core.partialTicks),
               slitherJointxx.getNormalY(this.core.partialTicks),
               slitherJointxx.getNormalZ(this.core.partialTicks)
            )
            .normalize()
            .mul(1.0F, -1.0F, 1.0F);
         Vector3f right = new Vector3f();
         facingx.cross(up, right).normalize();
         right.cross(facingx, up);
         this.localRotation.setColumn(0, right);
         this.localRotation.setColumn(1, facingx);
         this.localRotation.setColumn(2, up);
         this.cumulativeRotation.invert(this.inverseCumulativeRotation);
         this.inverseCumulativeRotation.mul(this.localRotation, this.localRotation);
         CameraUtil.decomposeZYX(this.localRotation, modelPart);
         this.cumulativeRotation.mul(this.localRotation);
      }
   }
}

package net.ltxprogrammer.changed.client.renderer.animate.arm;

import net.ltxprogrammer.changed.client.renderer.animate.HumanoidAnimator;
import net.ltxprogrammer.changed.client.renderer.model.AdvancedHumanoidModel;
import net.ltxprogrammer.changed.entity.ChangedEntity;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;
import org.jetbrains.annotations.NotNull;

public class ArmSwimAnimator<T extends ChangedEntity, M extends AdvancedHumanoidModel<T>> extends HumanoidAnimator.Animator<T, M> {
   public final ModelPart leftArm;
   public final ModelPart rightArm;

   public ArmSwimAnimator(ModelPart leftArm, ModelPart rightArm) {
      this.leftArm = leftArm;
      this.rightArm = rightArm;
   }

   @Override
   public HumanoidAnimator.AnimateStage preferredStage() {
      return HumanoidAnimator.AnimateStage.SWIM;
   }

   @Override
   public void setupAnim(@NotNull T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
      if (!entity.isUsingItem()) {
         float f5 = limbSwing % 26.0F;
         HumanoidArm humanoidarm = this.core.getAttackArm(entity);
         float f1 = humanoidarm == HumanoidArm.RIGHT && this.core.entityModel.attackTime > 0.0F ? 0.0F : this.core.swimAmount;
         float f2 = humanoidarm == HumanoidArm.LEFT && this.core.entityModel.attackTime > 0.0F ? 0.0F : this.core.swimAmount;
         if (f5 < 14.0F) {
            this.leftArm.xRot = HumanoidAnimator.rotlerpRad(f2, this.leftArm.xRot, 0.0F);
            this.rightArm.xRot = Mth.lerp(f1, this.rightArm.xRot, 0.0F);
            this.leftArm.yRot = HumanoidAnimator.rotlerpRad(f2, this.leftArm.yRot, (float) Math.PI);
            this.rightArm.yRot = Mth.lerp(f1, this.rightArm.yRot, (float) Math.PI);
            this.leftArm.zRot = HumanoidAnimator.rotlerpRad(
               f2, this.leftArm.zRot, (float) Math.PI + 1.8707964F * this.quadraticArmUpdate(f5) / this.quadraticArmUpdate(14.0F)
            );
            this.rightArm.zRot = Mth.lerp(
               f1, this.rightArm.zRot, (float) Math.PI - 1.8707964F * this.quadraticArmUpdate(f5) / this.quadraticArmUpdate(14.0F)
            );
         } else if (f5 >= 14.0F && f5 < 22.0F) {
            float f6 = (f5 - 14.0F) / 8.0F;
            this.leftArm.xRot = HumanoidAnimator.rotlerpRad(f2, this.leftArm.xRot, (float) (Math.PI / 2) * f6);
            this.rightArm.xRot = Mth.lerp(f1, this.rightArm.xRot, (float) (Math.PI / 2) * f6);
            this.leftArm.yRot = HumanoidAnimator.rotlerpRad(f2, this.leftArm.yRot, (float) Math.PI);
            this.rightArm.yRot = Mth.lerp(f1, this.rightArm.yRot, (float) Math.PI);
            this.leftArm.zRot = HumanoidAnimator.rotlerpRad(f2, this.leftArm.zRot, 5.012389F - 1.8707964F * f6);
            this.rightArm.zRot = Mth.lerp(f1, this.rightArm.zRot, 1.2707963F + 1.8707964F * f6);
         } else if (f5 >= 22.0F && f5 < 26.0F) {
            float f3 = (f5 - 22.0F) / 4.0F;
            this.leftArm.xRot = HumanoidAnimator.rotlerpRad(f2, this.leftArm.xRot, (float) (Math.PI / 2) - (float) (Math.PI / 2) * f3);
            this.rightArm.xRot = Mth.lerp(f1, this.rightArm.xRot, (float) (Math.PI / 2) - (float) (Math.PI / 2) * f3);
            this.leftArm.yRot = HumanoidAnimator.rotlerpRad(f2, this.leftArm.yRot, (float) Math.PI);
            this.rightArm.yRot = Mth.lerp(f1, this.rightArm.yRot, (float) Math.PI);
            this.leftArm.zRot = HumanoidAnimator.rotlerpRad(f2, this.leftArm.zRot, (float) Math.PI);
            this.rightArm.zRot = Mth.lerp(f1, this.rightArm.zRot, (float) Math.PI);
         }
      }
   }

   private float quadraticArmUpdate(float factor) {
      return -65.0F * factor + factor * factor;
   }
}

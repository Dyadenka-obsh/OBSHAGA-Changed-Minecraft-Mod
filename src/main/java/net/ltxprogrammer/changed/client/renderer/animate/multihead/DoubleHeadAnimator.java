package net.ltxprogrammer.changed.client.renderer.animate.multihead;

import net.ltxprogrammer.changed.client.renderer.animate.HumanoidAnimator;
import net.ltxprogrammer.changed.client.renderer.model.AdvancedHumanoidModel;
import net.ltxprogrammer.changed.entity.ChangedEntity;
import net.ltxprogrammer.changed.entity.beast.DoubleHeadedEntity;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.NotNull;

public class DoubleHeadAnimator<T extends ChangedEntity & DoubleHeadedEntity, M extends AdvancedHumanoidModel<T>> extends HumanoidAnimator.Animator<T, M> {
   private final ModelPart head;
   private final ModelPart head2;
   private float gap = 4.0F;
   private float tilt = 0.08726646F;

   public DoubleHeadAnimator(ModelPart head, ModelPart head2) {
      this.head = head;
      this.head2 = head2;
   }

   @Override
   public HumanoidAnimator.AnimateStage preferredStage() {
      return HumanoidAnimator.AnimateStage.FINAL;
   }

   @Override
   public void setupAnim(@NotNull T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
      boolean fallFlying = entity.getFallFlyingTicks() > 4;
      this.head2.copyFrom(this.head);
      float partialTicks = Mth.positiveModulo(ageInTicks, 1.0F);
      float head2Yaw = Mth.clamp((entity.getHead2YRot(partialTicks) - Mth.rotLerp(partialTicks, entity.yBodyRotO, entity.yBodyRot)) % 360.0F, -90.0F, 90.0F);
      float head2Pitch = entity.getHead2XRot(partialTicks);
      this.head2.yRot = head2Yaw * (float) (Math.PI / 180.0);
      this.head2.zRot = 0.0F;
      if (fallFlying) {
         this.head2.xRot = (float) (-Math.PI / 4);
      } else if (this.core.swimAmount > 0.0F) {
         if (entity.isVisuallySwimming()) {
            this.head2.xRot = HumanoidAnimator.rotlerpRad(this.core.swimAmount, this.head2.xRot, (float) (-Math.PI / 4));
         } else {
            this.head2.xRot = HumanoidAnimator.rotlerpRad(this.core.swimAmount, this.head2.xRot, head2Pitch * (float) (Math.PI / 180.0));
         }
      } else {
         this.head2.xRot = head2Pitch * (float) (Math.PI / 180.0);
      }

      this.head.x = -this.gap;
      this.head2.x = this.gap;
      this.head.zRot = this.head.zRot - this.tilt;
      this.head2.zRot = this.head2.zRot + this.tilt;
   }
}

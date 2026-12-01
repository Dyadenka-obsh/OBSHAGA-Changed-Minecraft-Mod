package net.ltxprogrammer.changed.client.renderer.animate.multihead;

import net.ltxprogrammer.changed.client.renderer.animate.HumanoidAnimator;
import net.ltxprogrammer.changed.client.renderer.model.AdvancedHumanoidModel;
import net.ltxprogrammer.changed.entity.ChangedEntity;
import net.ltxprogrammer.changed.entity.beast.TripleHeadedEntity;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.NotNull;

public class TripleHeadAnimator<T extends ChangedEntity & TripleHeadedEntity, M extends AdvancedHumanoidModel<T>> extends HumanoidAnimator.Animator<T, M> {
   private final ModelPart leftHead;
   private final ModelPart middleHead;
   private final ModelPart rightHead;

   public TripleHeadAnimator(ModelPart leftHead, ModelPart middleHead, ModelPart rightHead) {
      this.leftHead = leftHead;
      this.middleHead = middleHead;
      this.rightHead = rightHead;
   }

   @Override
   public HumanoidAnimator.AnimateStage preferredStage() {
      return HumanoidAnimator.AnimateStage.FINAL;
   }

   @Override
   public void setupAnim(@NotNull T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
      boolean fallFlying = entity.getFallFlyingTicks() > 4;
      this.leftHead.copyFrom(this.middleHead);
      this.rightHead.copyFrom(this.middleHead);
      this.middleHead.z--;
      this.leftHead.z++;
      this.rightHead.z++;
      float partialTicks = Mth.positiveModulo(ageInTicks, 1.0F);
      float yBodyRot = Mth.rotLerp(partialTicks, entity.yBodyRotO, entity.yBodyRot);
      float leftHeadYaw = Mth.clamp((entity.getLeftHeadYRot(partialTicks) - yBodyRot) % 360.0F, -90.0F, 10.0F);
      float leftHeadPitch = entity.getLeftHeadXRot(partialTicks);
      this.leftHead.yRot = leftHeadYaw * (float) (Math.PI / 180.0);
      this.leftHead.zRot = 0.0F;
      if (fallFlying) {
         this.leftHead.xRot = (float) (-Math.PI / 4);
      } else if (this.core.swimAmount > 0.0F) {
         if (entity.isVisuallySwimming()) {
            this.leftHead.xRot = HumanoidAnimator.rotlerpRad(this.core.swimAmount, this.leftHead.xRot, (float) (-Math.PI / 4));
         } else {
            this.leftHead.xRot = HumanoidAnimator.rotlerpRad(this.core.swimAmount, this.leftHead.xRot, leftHeadPitch * (float) (Math.PI / 180.0));
         }
      } else {
         this.leftHead.xRot = leftHeadPitch * (float) (Math.PI / 180.0);
      }

      leftHeadYaw = Mth.clamp((entity.getRightHeadYRot(partialTicks) - yBodyRot) % 360.0F, -10.0F, 90.0F);
      leftHeadPitch = entity.getRightHeadXRot(partialTicks);
      this.rightHead.yRot = leftHeadYaw * (float) (Math.PI / 180.0);
      this.rightHead.zRot = 0.0F;
      if (fallFlying) {
         this.rightHead.xRot = (float) (-Math.PI / 4);
      } else if (this.core.swimAmount > 0.0F) {
         if (entity.isVisuallySwimming()) {
            this.rightHead.xRot = HumanoidAnimator.rotlerpRad(this.core.swimAmount, this.rightHead.xRot, (float) (-Math.PI / 4));
         } else {
            this.rightHead.xRot = HumanoidAnimator.rotlerpRad(this.core.swimAmount, this.rightHead.xRot, leftHeadPitch * (float) (Math.PI / 180.0));
         }
      } else {
         this.rightHead.xRot = leftHeadPitch * (float) (Math.PI / 180.0);
      }
   }
}

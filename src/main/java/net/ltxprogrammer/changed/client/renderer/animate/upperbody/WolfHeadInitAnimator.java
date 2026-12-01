package net.ltxprogrammer.changed.client.renderer.animate.upperbody;

import net.ltxprogrammer.changed.client.renderer.animate.HumanoidAnimator;
import net.ltxprogrammer.changed.client.renderer.model.AdvancedHumanoidModel;
import net.ltxprogrammer.changed.entity.ChangedEntity;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.NotNull;

public class WolfHeadInitAnimator<T extends ChangedEntity, M extends AdvancedHumanoidModel<T>> extends AbstractHeadAnimator<T, M> {
   public WolfHeadInitAnimator(ModelPart head) {
      super(head);
   }

   @Override
   public HumanoidAnimator.AnimateStage preferredStage() {
      return HumanoidAnimator.AnimateStage.INIT;
   }

   @Override
   public void setupAnim(@NotNull T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
      boolean fallFlying = entity.getFallFlyingTicks() > 4;
      this.head.yRot = netHeadYaw * (float) (Math.PI / 180.0);
      this.head.zRot = 0.0F;
      this.head.x = 0.0F;
      if (fallFlying) {
         this.head.xRot = (float) (-Math.PI / 4);
      } else if (this.core.swimAmount > 0.0F) {
         if (entity.isVisuallySwimming()) {
            this.head.xRot = HumanoidAnimator.rotlerpRad(this.core.swimAmount, this.head.xRot, (float) (-Math.PI / 4));
         } else {
            this.head.xRot = HumanoidAnimator.rotlerpRad(this.core.swimAmount, this.head.xRot, headPitch * (float) (Math.PI / 180.0));
         }
      } else {
         this.head.xRot = headPitch * (float) (Math.PI / 180.0);
         if (entity.getUnderlyingPlayer() == null) {
            this.head.zRot = Mth.lerp(limbSwingAmount, -Mth.lerp(this.core.ageLerp, 0.022689281F, 0.056723196F), 0.0F);
         }
      }
   }
}

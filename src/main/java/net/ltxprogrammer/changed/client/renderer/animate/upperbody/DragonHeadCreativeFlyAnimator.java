package net.ltxprogrammer.changed.client.renderer.animate.upperbody;

import net.ltxprogrammer.changed.client.renderer.animate.HumanoidAnimator;
import net.ltxprogrammer.changed.client.renderer.model.AdvancedHumanoidModel;
import net.ltxprogrammer.changed.entity.ChangedEntity;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.NotNull;

public class DragonHeadCreativeFlyAnimator<T extends ChangedEntity, M extends AdvancedHumanoidModel<T>> extends AbstractHeadAnimator<T, M> {
   public DragonHeadCreativeFlyAnimator(ModelPart head) {
      super(head);
   }

   @Override
   public HumanoidAnimator.AnimateStage preferredStage() {
      return HumanoidAnimator.AnimateStage.CREATIVE_FLY;
   }

   @Override
   public void setupAnim(@NotNull T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
      float flapAmount = Mth.cos(ageInTicks * 0.2F);
      flapAmount = Mth.map(flapAmount * flapAmount, 0.0F, 1.0F, -0.5F, 0.5F);
      this.head.y = this.head.y + Mth.lerp(this.core.flyAmount, 0.0F, flapAmount + 0.5F);
   }
}

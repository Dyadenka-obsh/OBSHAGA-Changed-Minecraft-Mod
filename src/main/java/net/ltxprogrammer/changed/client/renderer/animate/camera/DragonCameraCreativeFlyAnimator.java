package net.ltxprogrammer.changed.client.renderer.animate.camera;

import net.ltxprogrammer.changed.client.CameraExtender;
import net.ltxprogrammer.changed.client.renderer.animate.HumanoidAnimator;
import net.ltxprogrammer.changed.client.renderer.model.AdvancedHumanoidModel;
import net.ltxprogrammer.changed.entity.ChangedEntity;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.NotNull;

public class DragonCameraCreativeFlyAnimator<T extends ChangedEntity, M extends AdvancedHumanoidModel<T>> extends HumanoidAnimator.CameraAnimator<T, M> {
   @Override
   public HumanoidAnimator.AnimateStage preferredStage() {
      return HumanoidAnimator.AnimateStage.CREATIVE_FLY;
   }

   @Override
   public boolean requiresViewBob() {
      return true;
   }

   @Override
   public void setupAnim(
      @NotNull CameraExtender camera, @NotNull T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch
   ) {
      float flapAmount = Mth.cos(ageInTicks * 0.2F);
      flapAmount = Mth.map(flapAmount * flapAmount, 0.0F, 1.0F, -0.5F, 0.5F);
      camera.setCameraPosition(camera.getCameraPosition().add(0.0, (double)(Mth.lerp(this.core.flyAmount, 0.0F, -flapAmount) * 0.0625F), 0.0));
   }
}

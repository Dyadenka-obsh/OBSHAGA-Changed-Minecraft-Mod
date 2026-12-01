package net.ltxprogrammer.changed.client.renderer.animate.camera;

import net.ltxprogrammer.changed.client.CameraExtender;
import net.ltxprogrammer.changed.client.renderer.animate.HumanoidAnimator;
import net.ltxprogrammer.changed.client.renderer.model.AdvancedHumanoidModel;
import net.ltxprogrammer.changed.entity.ChangedEntity;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;

public class SharkCameraSwimAnimator<T extends ChangedEntity, M extends AdvancedHumanoidModel<T>> extends HumanoidAnimator.CameraAnimator<T, M> {
   @Override
   public HumanoidAnimator.AnimateStage preferredStage() {
      return HumanoidAnimator.AnimateStage.SWIM;
   }

   @Override
   public boolean requiresViewBob() {
      return true;
   }

   @Override
   public void setupAnim(
      @NotNull CameraExtender camera, @NotNull T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch
   ) {
      float midSegmentSway = -0.2F * Mth.cos(limbSwing * 0.25F - (float) (Math.PI / 4));
      float headOffset = Mth.map(midSegmentSway, -0.35F, 0.35F, 2.0F, -2.0F);
      float computedOffset = Mth.lerp(this.core.swimAmount, 0.0F, headOffset * 1.5F) * 0.0625F;
      Vec3 leftOffset = camera.getLeftDirection().multiply((double)computedOffset, (double)computedOffset, (double)computedOffset);
      camera.setCameraPosition(camera.getCameraPosition().add(leftOffset));
   }
}

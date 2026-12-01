package net.ltxprogrammer.changed.client.renderer.animate.tail;

import java.util.List;
import net.ltxprogrammer.changed.client.renderer.animate.HumanoidAnimator;
import net.ltxprogrammer.changed.client.renderer.model.AdvancedHumanoidModel;
import net.ltxprogrammer.changed.entity.ChangedEntity;
import net.ltxprogrammer.changed.entity.SpringType;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.NotNull;

public class CatTailInitAnimator<T extends ChangedEntity, M extends AdvancedHumanoidModel<T>> extends AbstractTailAnimator<T, M> {
   public static final float SWAY_RATE = 0.083333336F;
   public static final float SWAY_SCALE = 0.05F;

   public CatTailInitAnimator(ModelPart tail, List<ModelPart> tailJoints) {
      super(tail, tailJoints);
   }

   @Override
   public HumanoidAnimator.AnimateStage preferredStage() {
      return HumanoidAnimator.AnimateStage.INIT;
   }

   @Override
   public void setupAnim(@NotNull T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
      float f = 1.0F;
      if (entity.getFallFlyingTicks() > 4) {
         f = (float)entity.getDeltaMovement().lengthSqr();
         f /= 0.2F;
         f *= f * f;
      }

      if (f < 1.0F) {
         f = 1.0F;
      }

      this.tail.xRot = 0.0F;
      this.tail.zRot = 0.0F;
      float tailSway = 0.05F * Mth.cos(ageInTicks * 0.083333336F + (float) (Math.PI / 4));
      float tailBalance = Mth.cos(limbSwing * 0.6662F) * 0.125F * limbSwingAmount / f;
      float tailDrag = entity.getTailDragAmount(this.core.partialTicks);
      float verticalDrag = entity.getSimulatedSpring(SpringType.HEAVY_WEAK, SpringType.Direction.VERTICAL, this.core.partialTicks) * 0.4F;
      this.tail.yRot = Mth.lerp(limbSwingAmount, tailSway, tailBalance) + tailDrag * 0.75F;
      float offset = 0.0F;
      float rotation = 0.61086524F;

      for (ModelPart joint : this.tailJoints) {
         joint.yRot = Mth.lerp(limbSwingAmount, 0.05F * Mth.cos(ageInTicks * 0.083333336F - (float) (Math.PI / 3) * offset), 0.0F)
            + tailDrag * 0.75F;
         joint.xRot = Mth.lerp(limbSwingAmount, rotation - verticalDrag * 0.2F, -verticalDrag);
         offset += 0.75F;
         rotation *= 0.5F;
      }
   }
}

package net.ltxprogrammer.changed.client.renderer.animate.tail;

import java.util.List;
import net.ltxprogrammer.changed.client.renderer.animate.HumanoidAnimator;
import net.ltxprogrammer.changed.client.renderer.model.AdvancedHumanoidModel;
import net.ltxprogrammer.changed.entity.ChangedEntity;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.NotNull;

public class DragonTailCreativeFlyAnimator<T extends ChangedEntity, M extends AdvancedHumanoidModel<T>> extends AbstractTailAnimator<T, M> {
   public static final float SWAY_RATE = 0.083333336F;
   public static final float SWAY_SCALE = 0.1F;

   public DragonTailCreativeFlyAnimator(ModelPart tail, List<ModelPart> tailJoints) {
      super(tail, tailJoints);
   }

   @Override
   public HumanoidAnimator.AnimateStage preferredStage() {
      return HumanoidAnimator.AnimateStage.CREATIVE_FLY;
   }

   @Override
   public void setupAnim(@NotNull T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
      this.tail.yRot = Mth.lerp(this.core.flyAmount, this.tail.yRot, 0.0F);
      this.tail.xRot = Mth.lerp(this.core.flyAmount, this.tail.xRot, (float) (-Math.PI * 2.0 / 9.0));
   }
}

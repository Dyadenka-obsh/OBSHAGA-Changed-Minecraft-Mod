package net.ltxprogrammer.changed.client.renderer.animate.misc;

import java.util.List;
import net.ltxprogrammer.changed.client.renderer.animate.HumanoidAnimator;
import net.ltxprogrammer.changed.client.renderer.model.AdvancedHumanoidModel;
import net.ltxprogrammer.changed.entity.ChangedEntity;
import net.minecraft.client.model.geom.ModelPart;
import org.jetbrains.annotations.NotNull;

public class SquidDogTentaclesSwimAnimator<T extends ChangedEntity, M extends AdvancedHumanoidModel<T>> extends AbstractTentaclesAnimator<T, M> {
   public static final float SWAY_RATE = 0.083333336F;
   public static final float SWAY_SCALE = 0.025F;
   public static final float DRAG_SCALE = 0.75F;

   public SquidDogTentaclesSwimAnimator(
      List<ModelPart> upperLeftTentacle, List<ModelPart> upperRightTentacle, List<ModelPart> lowerLeftTentacle, List<ModelPart> lowerRightTentacle
   ) {
      super(upperLeftTentacle, upperRightTentacle, lowerLeftTentacle, lowerRightTentacle);
   }

   @Override
   public HumanoidAnimator.AnimateStage preferredStage() {
      return HumanoidAnimator.AnimateStage.SWIM;
   }

   @Override
   public void setupAnim(@NotNull T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
      this.swimTentacle(this.upperLeftTentacle, ageInTicks, (float) (-Math.PI / 9), (float) (Math.PI / 3));
      this.swimTentacle(this.upperRightTentacle, ageInTicks, (float) (-Math.PI / 9), (float) (-Math.PI / 3));
      this.swimTentacle(this.lowerLeftTentacle, ageInTicks, (float) (-Math.PI / 8), (float) (Math.PI / 3));
      this.swimTentacle(this.lowerRightTentacle, ageInTicks, (float) (-Math.PI / 8), (float) (-Math.PI / 3));
   }
}

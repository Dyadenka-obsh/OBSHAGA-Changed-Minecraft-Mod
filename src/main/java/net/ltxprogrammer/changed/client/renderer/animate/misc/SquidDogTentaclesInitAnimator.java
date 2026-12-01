package net.ltxprogrammer.changed.client.renderer.animate.misc;

import java.util.List;
import net.ltxprogrammer.changed.client.renderer.animate.HumanoidAnimator;
import net.ltxprogrammer.changed.client.renderer.model.AdvancedHumanoidModel;
import net.ltxprogrammer.changed.entity.ChangedEntity;
import net.ltxprogrammer.changed.entity.SpringType;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.NotNull;

public class SquidDogTentaclesInitAnimator<T extends ChangedEntity, M extends AdvancedHumanoidModel<T>> extends AbstractTentaclesAnimator<T, M> {
   public static final float SWAY_RATE = 0.083333336F;
   public static final float SWAY_SCALE = 0.025F;
   public static final float DRAG_SCALE = 0.75F;

   public SquidDogTentaclesInitAnimator(
      List<ModelPart> upperLeftTentacle, List<ModelPart> upperRightTentacle, List<ModelPart> lowerLeftTentacle, List<ModelPart> lowerRightTentacle
   ) {
      super(upperLeftTentacle, upperRightTentacle, lowerLeftTentacle, lowerRightTentacle);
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

      float tentacleSway = 0.025F * Mth.cos(ageInTicks * 0.083333336F + (float) (Math.PI / 4));
      float tentacleBalance = Mth.cos(limbSwing * 0.6662F) * 0.125F * limbSwingAmount / f;
      float tentacleDrag = entity.getTailDragAmount(this.core.partialTicks);
      float verticalDrag = entity.getSimulatedSpring(SpringType.HEAVY_NORMAL, SpringType.Direction.VERTICAL, this.core.partialTicks) * 0.3F;
      float horizontalDrag = entity.getSimulatedSpring(SpringType.HEAVY_NORMAL, SpringType.Direction.FORWARDS, this.core.partialTicks) * 0.35F;
      this.resetTentacle(this.upperLeftTentacle);
      this.resetTentacle(this.upperRightTentacle);
      this.resetTentacle(this.lowerLeftTentacle);
      this.resetTentacle(this.lowerRightTentacle);
      this.idleTentacle(this.upperLeftTentacle, limbSwingAmount, ageInTicks, tentacleSway, tentacleBalance, tentacleDrag);
      this.idleTentacle(this.upperRightTentacle, limbSwingAmount, ageInTicks, tentacleSway, tentacleBalance, tentacleDrag);
      this.idleTentacle(this.lowerLeftTentacle, limbSwingAmount, ageInTicks, tentacleSway, tentacleBalance, tentacleDrag);
      this.idleTentacle(this.lowerRightTentacle, limbSwingAmount, ageInTicks, tentacleSway, tentacleBalance, tentacleDrag);
      this.bendVerticalTentacle(this.upperLeftTentacle, -0.21816616F);
      this.bendVerticalTentacle(this.upperRightTentacle, 0.21816616F);
      this.bendVerticalTentacle(this.upperLeftTentacle, verticalDrag);
      this.bendVerticalTentacle(this.upperRightTentacle, -verticalDrag);
      this.bendVerticalTentacle(this.lowerLeftTentacle, verticalDrag);
      this.bendVerticalTentacle(this.lowerRightTentacle, -verticalDrag);
      this.bendInTentacle(this.upperLeftTentacle, -horizontalDrag);
      this.bendInTentacle(this.upperRightTentacle, horizontalDrag);
      this.bendInTentacle(this.lowerLeftTentacle, -horizontalDrag);
      this.bendInTentacle(this.lowerRightTentacle, horizontalDrag);
   }
}

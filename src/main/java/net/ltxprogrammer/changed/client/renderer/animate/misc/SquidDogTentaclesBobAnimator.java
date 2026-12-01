package net.ltxprogrammer.changed.client.renderer.animate.misc;

import java.util.List;
import net.ltxprogrammer.changed.client.renderer.animate.HumanoidAnimator;
import net.ltxprogrammer.changed.client.renderer.model.AdvancedHumanoidModel;
import net.ltxprogrammer.changed.entity.ChangedEntity;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.NotNull;

public class SquidDogTentaclesBobAnimator<T extends ChangedEntity, M extends AdvancedHumanoidModel<T>> extends AbstractTentaclesAnimator<T, M> {
   public SquidDogTentaclesBobAnimator(
      List<ModelPart> upperLeftTentacle, List<ModelPart> upperRightTentacle, List<ModelPart> lowerLeftTentacle, List<ModelPart> lowerRightTentacle
   ) {
      super(upperLeftTentacle, upperRightTentacle, lowerLeftTentacle, lowerRightTentacle);
   }

   @Override
   public HumanoidAnimator.AnimateStage preferredStage() {
      return HumanoidAnimator.AnimateStage.BOB;
   }

   @Override
   public void setupAnim(@NotNull T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
      float scale = Mth.lerp(limbSwingAmount, 0.9F, 0.125F);
      this.bobTentacle(this.upperLeftTentacle, ageInTicks * 0.8F, scale);
      this.bobTentacle(this.upperRightTentacle, ageInTicks * 1.1F, -scale);
      this.bobTentacle(this.lowerLeftTentacle, ageInTicks * 1.2F, -scale);
      this.bobTentacle(this.lowerRightTentacle, ageInTicks * 0.9F, scale);
   }
}

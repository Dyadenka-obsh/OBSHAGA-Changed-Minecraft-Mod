package net.ltxprogrammer.changed.client.renderer.animate.misc;

import java.util.List;
import net.ltxprogrammer.changed.client.renderer.animate.HumanoidAnimator;
import net.ltxprogrammer.changed.client.renderer.model.AdvancedHumanoidModel;
import net.ltxprogrammer.changed.entity.ChangedEntity;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;

public abstract class AbstractTentaclesAnimator<T extends ChangedEntity, M extends AdvancedHumanoidModel<T>> extends HumanoidAnimator.Animator<T, M> {
   protected final List<ModelPart> upperLeftTentacle;
   protected final List<ModelPart> upperRightTentacle;
   protected final List<ModelPart> lowerLeftTentacle;
   protected final List<ModelPart> lowerRightTentacle;
   public static final float SWAY_RATE = 0.083333336F;
   public static final float SWAY_SCALE = 0.025F;
   public static final float DRAG_SCALE = 0.75F;

   public AbstractTentaclesAnimator(
      List<ModelPart> upperLeftTentacle, List<ModelPart> upperRightTentacle, List<ModelPart> lowerLeftTentacle, List<ModelPart> lowerRightTentacle
   ) {
      this.upperLeftTentacle = upperLeftTentacle;
      this.upperRightTentacle = upperRightTentacle;
      this.lowerLeftTentacle = lowerLeftTentacle;
      this.lowerRightTentacle = lowerRightTentacle;
   }

   protected void resetTentacle(List<ModelPart> tentacle) {
      for (ModelPart joint : tentacle) {
         joint.xRot = 0.0F;
         joint.yRot = 0.0F;
         joint.zRot = 0.0F;
      }
   }

   protected void idleTentacle(List<ModelPart> tentacle, float limbSwingAmount, float ageInTicks, float tentacleBalance, float balance, float tentacleDrag) {
      float offset = 0.0F;

      for (ModelPart joint : tentacle) {
         joint.yRot = Mth.lerp(limbSwingAmount, 0.025F * Mth.cos(ageInTicks * 0.083333336F - (float) (Math.PI / 3) * offset), 0.0F)
            + tentacleDrag * 0.75F;
         offset += 0.75F;
      }
   }

   protected void swimTentacle(List<ModelPart> tentacle, float ageInTicks, float yAngle, float zAngle) {
      ModelPart first = tentacle.get(0);
      first.yRot = Mth.lerp(this.core.swimAmount, first.yRot, yAngle);
      first.zRot = Mth.lerp(this.core.swimAmount, first.zRot, zAngle);
      float offset = 0.0F;

      for (ModelPart joint : tentacle) {
         joint.yRot = Mth.lerp(
            this.core.swimAmount, joint.yRot, 0.025F * Mth.cos(ageInTicks * 0.083333336F - (float) (Math.PI / 3) * offset)
         );
         offset += 0.75F;
      }
   }

   protected void bendVerticalTentacle(List<ModelPart> tentacle, float scale) {
      for (ModelPart joint : tentacle) {
         joint.zRot += scale;
      }
   }

   protected void bendInTentacle(List<ModelPart> tentacle, float scale) {
      for (ModelPart joint : tentacle) {
         joint.yRot += scale;
      }
   }

   protected void bobTentacle(List<ModelPart> tentacle, float ageInTicks, float scale) {
      for (ModelPart joint : tentacle) {
         joint.yRot = joint.yRot + scale * (Mth.cos(ageInTicks * 0.09F) * 0.05F + 0.05F);
         joint.xRot = joint.xRot + scale * Mth.sin(ageInTicks * 0.067F) * 0.05F;
      }
   }
}

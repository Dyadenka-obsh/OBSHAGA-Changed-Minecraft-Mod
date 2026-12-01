package net.ltxprogrammer.changed.client.renderer.animate.legless;

import java.util.List;
import net.ltxprogrammer.changed.client.renderer.animate.HumanoidAnimator;
import net.ltxprogrammer.changed.client.renderer.model.AdvancedHumanoidModel;
import net.ltxprogrammer.changed.entity.ChangedEntity;
import net.minecraft.client.model.geom.ModelPart;
import org.jetbrains.annotations.NotNull;

public class LeglessRideAnimator<T extends ChangedEntity, M extends AdvancedHumanoidModel<T>> extends AbstractLeglessAnimator<T, M> {
   public LeglessRideAnimator(ModelPart abdomen, ModelPart lowerAbdomen, ModelPart tail, List<ModelPart> tailJoints) {
      super(abdomen, lowerAbdomen, tail, tailJoints);
   }

   @Override
   public HumanoidAnimator.AnimateStage preferredStage() {
      return HumanoidAnimator.AnimateStage.RIDE;
   }

   @Override
   public void setupAnim(@NotNull T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
      this.abdomen.xRot = -0.30543262F;
      this.abdomen.yRot = -0.1308997F;
      this.abdomen.zRot = 0.0F;
      this.lowerAbdomen.xRot = (float) (-Math.PI * 3.0 / 8.0);
      this.lowerAbdomen.yRot = -0.21816616F;
      this.lowerAbdomen.zRot = -0.21816616F;
      this.tail.xRot = (float) (Math.PI / 12);
      this.tail.yRot = 0.0F;
      this.tail.zRot = (float) (-Math.PI / 12);
      int index = 0;

      for (ModelPart joint : this.tailJoints) {
         joint.xRot = index < 3 ? (float) (Math.PI / 12) : 0.21816616F;
         joint.yRot = 0.0F;
         joint.zRot = index == 0 ? (float) (-Math.PI / 12) : 0.0F;
         index++;
      }
   }
}

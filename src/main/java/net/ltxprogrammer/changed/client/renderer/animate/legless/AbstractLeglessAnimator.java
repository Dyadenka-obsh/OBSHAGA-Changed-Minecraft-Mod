package net.ltxprogrammer.changed.client.renderer.animate.legless;

import java.util.List;
import net.ltxprogrammer.changed.client.renderer.animate.HumanoidAnimator;
import net.ltxprogrammer.changed.client.renderer.model.AdvancedHumanoidModel;
import net.ltxprogrammer.changed.entity.ChangedEntity;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;

public abstract class AbstractLeglessAnimator<T extends ChangedEntity, M extends AdvancedHumanoidModel<T>> extends HumanoidAnimator.Animator<T, M> {
   public final ModelPart abdomen;
   public final ModelPart lowerAbdomen;
   public final ModelPart tail;
   public final List<ModelPart> tailJoints;

   public AbstractLeglessAnimator(ModelPart abdomen, ModelPart lowerAbdomen, ModelPart tail, List<ModelPart> tailJoints) {
      this.abdomen = abdomen;
      this.lowerAbdomen = lowerAbdomen;
      this.tail = tail;
      this.tailJoints = tailJoints;
   }

   @Override
   public void copyTo(HumanoidModel<?> humanoidModel) {
      super.copyTo(humanoidModel);
      humanoidModel.leftLeg.copyFrom(this.abdomen);
      humanoidModel.leftLeg.x++;
      humanoidModel.leftLeg.y = humanoidModel.leftLeg.y - (this.core.calculateLegPositionY() - 12.0F);
      humanoidModel.rightLeg.copyFrom(this.abdomen);
      humanoidModel.rightLeg.x += -1.9F;
      humanoidModel.rightLeg.y = humanoidModel.rightLeg.y - (this.core.calculateLegPositionY() - 12.0F);
      humanoidModel.leftLeg.visible = this.abdomen.visible;
      humanoidModel.rightLeg.visible = this.abdomen.visible;
   }

   @Override
   public void copyFrom(HumanoidModel<?> humanoidModel) {
      super.copyFrom(humanoidModel);
      this.abdomen.xRot = Mth.rotLerp(0.5F, humanoidModel.leftLeg.xRot, humanoidModel.rightLeg.xRot);
      this.abdomen.yRot = Mth.rotLerp(0.5F, humanoidModel.leftLeg.yRot, humanoidModel.rightLeg.yRot);
      this.abdomen.zRot = Mth.rotLerp(0.5F, humanoidModel.leftLeg.zRot, humanoidModel.rightLeg.zRot);
      this.abdomen.x = Mth.lerp(0.5F, humanoidModel.leftLeg.x, humanoidModel.rightLeg.x);
      this.abdomen.y = Mth.lerp(0.5F, humanoidModel.leftLeg.y, humanoidModel.rightLeg.y);
      this.abdomen.z = Mth.lerp(0.5F, humanoidModel.leftLeg.z, humanoidModel.rightLeg.z);
      this.abdomen.y = this.abdomen.y + (this.core.calculateLegPositionY() - 12.0F);
   }
}

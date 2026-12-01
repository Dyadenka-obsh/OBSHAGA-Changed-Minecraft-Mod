package net.ltxprogrammer.changed.client.renderer.animate.upperbody;

import net.ltxprogrammer.changed.client.renderer.animate.HumanoidAnimator;
import net.ltxprogrammer.changed.client.renderer.model.AdvancedHumanoidModel;
import net.ltxprogrammer.changed.entity.ChangedEntity;
import net.ltxprogrammer.changed.item.SpecializedAnimations;
import net.minecraft.client.model.AnimationUtils;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;

public abstract class AbstractUpperBodyAnimator<T extends ChangedEntity, M extends AdvancedHumanoidModel<T>> extends HumanoidAnimator.Animator<T, M> {
   public final ModelPart head;
   public final ModelPart torso;
   public final ModelPart leftArm;
   public final ModelPart rightArm;

   protected SpecializedAnimations.AnimationHandler.UpperModelContext upperModelContext() {
      final AbstractUpperBodyAnimator<T, M> tmp = this;
      return new SpecializedAnimations.AnimationHandler.UpperModelContext(this.leftArm, this.rightArm, this.torso, this.head) {
         final AbstractUpperBodyAnimator<T, M> controller = tmp;

         @Override
         public ModelPart getArm(HumanoidArm humanoidArm) {
            return this.controller.getArm(humanoidArm);
         }
      };
   }

   protected void poseRightArmForItem(T entity) {
      switch (this.core.rightArmPose) {
         case EMPTY:
            this.rightArm.yRot = 0.0F;
            break;
         case BLOCK:
            this.rightArm.xRot = this.rightArm.xRot * 0.5F - 0.9424779F;
            this.rightArm.yRot = (float) (-Math.PI / 6);
            break;
         case ITEM:
            this.rightArm.xRot = this.rightArm.xRot * 0.5F - (float) (Math.PI / 10);
            this.rightArm.yRot = 0.0F;
            break;
         case THROW_SPEAR:
            this.rightArm.xRot = this.rightArm.xRot * 0.5F - (float) Math.PI;
            this.rightArm.yRot = 0.0F;
            break;
         case BOW_AND_ARROW:
            this.rightArm.yRot = -0.1F + this.head.yRot;
            this.leftArm.yRot = 0.1F + this.head.yRot + 0.4F;
            this.rightArm.xRot = (float) (-Math.PI / 2) + this.head.xRot;
            this.leftArm.xRot = (float) (-Math.PI / 2) + this.head.xRot;
            break;
         case CROSSBOW_CHARGE:
            AnimationUtils.animateCrossbowCharge(this.rightArm, this.leftArm, entity, true);
            break;
         case CROSSBOW_HOLD:
            AnimationUtils.animateCrossbowHold(this.rightArm, this.leftArm, this.head, true);
            break;
         case BRUSH:
            this.rightArm.xRot = this.rightArm.xRot * 0.5F - (float) (Math.PI / 5);
            this.rightArm.yRot = 0.0F;
            break;
         case SPYGLASS:
            this.rightArm.xRot = Mth.clamp(this.head.xRot - 1.9198622F - (entity.isCrouching() ? (float) (Math.PI / 12) : 0.0F), -2.4F, 3.3F);
            this.rightArm.yRot = this.head.yRot - (float) (Math.PI / 12);
            break;
         case TOOT_HORN:
            this.rightArm.xRot = Mth.clamp(this.head.xRot, -1.2F, 1.2F) - 1.4835298F;
            this.rightArm.yRot = this.head.yRot - (float) (Math.PI / 6);
      }
   }

   protected void poseLeftArmForItem(T entity) {
      switch (this.core.leftArmPose) {
         case EMPTY:
            this.leftArm.yRot = 0.0F;
            break;
         case BLOCK:
            this.leftArm.xRot = this.leftArm.xRot * 0.5F - 0.9424779F;
            this.leftArm.yRot = (float) (Math.PI / 6);
            break;
         case ITEM:
            this.leftArm.xRot = this.leftArm.xRot * 0.5F - (float) (Math.PI / 10);
            this.leftArm.yRot = 0.0F;
            break;
         case THROW_SPEAR:
            this.leftArm.xRot = this.leftArm.xRot * 0.5F - (float) Math.PI;
            this.leftArm.yRot = 0.0F;
            break;
         case BOW_AND_ARROW:
            this.rightArm.yRot = -0.1F + this.head.yRot - 0.4F;
            this.leftArm.yRot = 0.1F + this.head.yRot;
            this.rightArm.xRot = (float) (-Math.PI / 2) + this.head.xRot;
            this.leftArm.xRot = (float) (-Math.PI / 2) + this.head.xRot;
            break;
         case CROSSBOW_CHARGE:
            AnimationUtils.animateCrossbowCharge(this.rightArm, this.leftArm, entity, true);
            break;
         case CROSSBOW_HOLD:
            AnimationUtils.animateCrossbowHold(this.rightArm, this.leftArm, this.head, true);
         case BRUSH:
         default:
            break;
         case SPYGLASS:
            this.leftArm.xRot = Mth.clamp(this.head.xRot - 1.9198622F - (entity.isCrouching() ? (float) (Math.PI / 12) : 0.0F), -2.4F, 3.3F);
            this.leftArm.yRot = this.head.yRot + (float) (Math.PI / 12);
      }
   }

   protected ModelPart getArm(HumanoidArm humanoidArm) {
      return humanoidArm == HumanoidArm.LEFT ? this.leftArm : this.rightArm;
   }

   public AbstractUpperBodyAnimator(ModelPart head, ModelPart torso, ModelPart leftArm, ModelPart rightArm) {
      this.head = head;
      this.torso = torso;
      this.leftArm = leftArm;
      this.rightArm = rightArm;
   }

   @Override
   public void copyTo(HumanoidModel<?> humanoidModel) {
      super.copyTo(humanoidModel);
      humanoidModel.body.copyFrom(this.torso);
      humanoidModel.leftArm.copyFrom(this.leftArm);
      humanoidModel.rightArm.copyFrom(this.rightArm);
      humanoidModel.body.visible = this.torso.visible;
      humanoidModel.leftArm.visible = this.leftArm.visible;
      humanoidModel.rightArm.visible = this.rightArm.visible;
   }

   @Override
   public void copyFrom(HumanoidModel<?> humanoidModel) {
      super.copyFrom(humanoidModel);
      this.torso.copyFrom(humanoidModel.body);
      this.leftArm.copyFrom(humanoidModel.leftArm);
      this.rightArm.copyFrom(humanoidModel.rightArm);
   }
}

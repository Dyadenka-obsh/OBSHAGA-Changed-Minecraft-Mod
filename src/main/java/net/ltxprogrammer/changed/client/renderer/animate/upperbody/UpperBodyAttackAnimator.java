package net.ltxprogrammer.changed.client.renderer.animate.upperbody;

import net.ltxprogrammer.changed.client.renderer.animate.HumanoidAnimator;
import net.ltxprogrammer.changed.client.renderer.model.AdvancedHumanoidModel;
import net.ltxprogrammer.changed.entity.ChangedEntity;
import net.ltxprogrammer.changed.entity.UseItemMode;
import net.ltxprogrammer.changed.item.SpecializedAnimations;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

public class UpperBodyAttackAnimator<T extends ChangedEntity, M extends AdvancedHumanoidModel<T>> extends AbstractUpperBodyAnimator<T, M> {
   public UpperBodyAttackAnimator(ModelPart head, ModelPart torso, ModelPart leftArm, ModelPart rightArm) {
      super(head, torso, leftArm, rightArm);
   }

   @Override
   public HumanoidAnimator.AnimateStage preferredStage() {
      return HumanoidAnimator.AnimateStage.ATTACK;
   }

   @Override
   public void setupAnim(@NotNull T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
      this.rightArm.yRot = 0.0F;
      this.leftArm.yRot = 0.0F;
      if (entity.getItemUseMode() == UseItemMode.NORMAL) {
         boolean mainHandRight = entity.getMainArm() == HumanoidArm.RIGHT;
         if (entity.isUsingItem()) {
            boolean usingMainHand = entity.getUsedItemHand() == InteractionHand.MAIN_HAND;
            if (usingMainHand == mainHandRight) {
               this.poseRightArmForItem(entity);
            } else {
               this.poseLeftArmForItem(entity);
            }
         } else {
            boolean twoHanded = mainHandRight ? this.core.leftArmPose.isTwoHanded() : this.core.rightArmPose.isTwoHanded();
            if (mainHandRight != twoHanded) {
               this.poseLeftArmForItem(entity);
               this.poseRightArmForItem(entity);
            } else {
               this.poseRightArmForItem(entity);
               this.poseLeftArmForItem(entity);
            }
         }

         this.setupAttackAnimation(entity, ageInTicks);
      }
   }

   protected void setupAttackAnimation(T entity, float ageInTicks) {
      if (entity.getItemUseMode() == UseItemMode.NORMAL) {
         SpecializedAnimations.AnimationHandler.EntityStateContext entityContext = this.core.entityContextOf(entity, ageInTicks - (float)entity.tickCount);
         SpecializedAnimations.AnimationHandler.UpperModelContext upperModelContext = this.upperModelContext();
         ItemStack mainHandItem = entity.getItemBySlot(EquipmentSlot.MAINHAND);
         ItemStack offHandItem = entity.getItemBySlot(EquipmentSlot.OFFHAND);
         if ((!entity.isUsingItem() || entity.getUsedItemHand() == InteractionHand.MAIN_HAND)
            && !mainHandItem.isEmpty()
            && mainHandItem.getItem() instanceof SpecializedAnimations specialized) {
            SpecializedAnimations.AnimationHandler handler = specialized.getAnimationHandler();
            if (handler != null && handler.setupAnimation(mainHandItem, entityContext, upperModelContext, InteractionHand.MAIN_HAND)) {
               return;
            }
         } else if ((!entity.isUsingItem() || entity.getUsedItemHand() == InteractionHand.OFF_HAND)
            && !offHandItem.isEmpty()
            && offHandItem.getItem() instanceof SpecializedAnimations specializedx) {
            SpecializedAnimations.AnimationHandler handler = specializedx.getAnimationHandler();
            if (handler != null && handler.setupAnimation(offHandItem, entityContext, upperModelContext, InteractionHand.OFF_HAND)) {
               return;
            }
         }

         if (!(this.core.entityModel.attackTime <= 0.0F)) {
            HumanoidArm humanoidarm = this.core.getAttackArm(entity);
            ModelPart modelpart = this.getArm(humanoidarm);
            float f = this.core.entityModel.attackTime;
            this.torso.yRot = Mth.sin(Mth.sqrt(f) * (float) (Math.PI * 2)) * 0.2F;
            if (humanoidarm == HumanoidArm.LEFT) {
               this.torso.yRot *= -1.0F;
            }

            this.rightArm.z = Mth.sin(this.torso.yRot) * this.core.torsoWidth;
            this.rightArm.x = -Mth.cos(this.torso.yRot) * this.core.torsoWidth;
            this.leftArm.z = -Mth.sin(this.torso.yRot) * this.core.torsoWidth;
            this.leftArm.x = Mth.cos(this.torso.yRot) * this.core.torsoWidth;
            this.rightArm.yRot = this.rightArm.yRot + this.torso.yRot;
            this.leftArm.yRot = this.leftArm.yRot + this.torso.yRot;
            this.leftArm.xRot = this.leftArm.xRot + this.torso.yRot;
            f = 1.0F - this.core.entityModel.attackTime;
            f *= f;
            f *= f;
            f = 1.0F - f;
            float f1 = Mth.sin(f * (float) Math.PI);
            float f2 = Mth.sin(this.core.entityModel.attackTime * (float) Math.PI) * -(this.head.xRot - 0.7F) * 0.75F;
            modelpart.xRot = (float)((double)modelpart.xRot - ((double)f1 * 1.2 + (double)f2));
            modelpart.yRot = modelpart.yRot + this.torso.yRot * 2.0F;
            modelpart.zRot = modelpart.zRot + Mth.sin(this.core.entityModel.attackTime * (float) Math.PI) * -0.4F;
         }
      }
   }
}

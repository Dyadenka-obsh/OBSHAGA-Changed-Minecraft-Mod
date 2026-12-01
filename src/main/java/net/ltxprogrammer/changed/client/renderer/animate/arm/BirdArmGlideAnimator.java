package net.ltxprogrammer.changed.client.renderer.animate.arm;

import net.ltxprogrammer.changed.client.renderer.animate.HumanoidAnimator;
import net.ltxprogrammer.changed.client.renderer.model.AdvancedHumanoidModel;
import net.ltxprogrammer.changed.entity.ChangedEntity;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.Items;
import org.jetbrains.annotations.NotNull;

public class BirdArmGlideAnimator<T extends ChangedEntity, M extends AdvancedHumanoidModel<T>> extends HumanoidAnimator.Animator<T, M> {
   public final ModelPart leftArm;
   public final ModelPart rightArm;

   public BirdArmGlideAnimator(ModelPart leftArm, ModelPart rightArm) {
      this.leftArm = leftArm;
      this.rightArm = rightArm;
   }

   @Override
   public HumanoidAnimator.AnimateStage preferredStage() {
      return HumanoidAnimator.AnimateStage.FALL_FLY;
   }

   @Override
   public void setupAnim(@NotNull T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
      if (!entity.getItemBySlot(EquipmentSlot.CHEST).is(Items.ELYTRA)) {
         InteractionHand leftInteractionArm = entity.getMainArm() == HumanoidArm.LEFT ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND;
         InteractionHand rightInteractionArm = entity.getMainArm() == HumanoidArm.RIGHT ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND;
         boolean usingItem = entity.isUsingItem();
         boolean animateLeft = !usingItem || entity.getUsedItemHand() != leftInteractionArm;
         boolean animateRight = !usingItem || entity.getUsedItemHand() != rightInteractionArm;
         if (animateLeft) {
            this.leftArm.xRot = HumanoidAnimator.rotlerpRad(this.core.fallFlyingAmount, this.leftArm.xRot, (float) (-Math.PI / 2));
            this.leftArm.yRot = HumanoidAnimator.rotlerpRad(this.core.fallFlyingAmount, this.leftArm.yRot, (float) (-Math.PI / 2));
            this.leftArm.zRot = HumanoidAnimator.rotlerpRad(this.core.fallFlyingAmount, this.leftArm.zRot, 0.0F);
         }

         if (animateRight) {
            this.rightArm.xRot = HumanoidAnimator.rotlerpRad(this.core.fallFlyingAmount, this.rightArm.xRot, (float) (-Math.PI / 2));
            this.rightArm.yRot = HumanoidAnimator.rotlerpRad(this.core.fallFlyingAmount, this.rightArm.yRot, (float) (Math.PI / 2));
            this.rightArm.zRot = HumanoidAnimator.rotlerpRad(this.core.fallFlyingAmount, this.rightArm.zRot, 0.0F);
         }
      }
   }
}

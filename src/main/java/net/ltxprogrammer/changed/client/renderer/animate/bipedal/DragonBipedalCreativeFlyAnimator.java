package net.ltxprogrammer.changed.client.renderer.animate.bipedal;

import net.ltxprogrammer.changed.client.renderer.animate.HumanoidAnimator;
import net.ltxprogrammer.changed.client.renderer.model.AdvancedHumanoidModel;
import net.ltxprogrammer.changed.entity.ChangedEntity;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.NotNull;

public class DragonBipedalCreativeFlyAnimator<T extends ChangedEntity, M extends AdvancedHumanoidModel<T>> extends AbstractBipedalAnimator<T, M> {
   public static final float LEG_SWAY_RATE = 0.3331F;
   public static final float LEG_SWAY_AMOUNT = 0.35F;
   public final ModelPart leftLegLower;
   public final ModelPart leftFoot;
   public final ModelPart leftPad;
   public final ModelPart rightLegLower;
   public final ModelPart rightFoot;
   public final ModelPart rightPad;

   public DragonBipedalCreativeFlyAnimator(
      ModelPart leftLeg,
      ModelPart leftLegLower,
      ModelPart leftFoot,
      ModelPart leftPad,
      ModelPart rightLeg,
      ModelPart rightLegLower,
      ModelPart rightFoot,
      ModelPart rightPad
   ) {
      super(leftLeg, rightLeg);
      this.leftLegLower = leftLegLower;
      this.leftFoot = leftFoot;
      this.leftPad = leftPad;
      this.rightLegLower = rightLegLower;
      this.rightFoot = rightFoot;
      this.rightPad = rightPad;
   }

   @Override
   public HumanoidAnimator.AnimateStage preferredStage() {
      return HumanoidAnimator.AnimateStage.CREATIVE_FLY;
   }

   @Override
   public void setupAnim(@NotNull T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
      float flapAmount = Mth.cos(ageInTicks * 0.2F);
      flapAmount = Mth.map(flapAmount * flapAmount, 0.0F, 1.0F, -0.5F, 0.5F);
      this.leftLeg.y = this.leftLeg.y + Mth.lerp(this.core.flyAmount, 0.0F, flapAmount - 4.0F);
      this.rightLeg.y = this.rightLeg.y + Mth.lerp(this.core.flyAmount, 0.0F, flapAmount - 4.0F);
      this.leftLeg.z = this.leftLeg.z + Mth.lerp(this.core.flyAmount, 0.0F, 7.0F);
      this.rightLeg.z = this.rightLeg.z + Mth.lerp(this.core.flyAmount, 0.0F, 7.0F);
      this.leftLeg.xRot = Mth.lerp(
         this.core.flyAmount, 0.0F, (float) (Math.PI / 12) + Mth.cos(limbSwing * 0.3331F + (float) Math.PI) * 0.35F * limbSwingAmount
      );
      this.rightLeg.xRot = Mth.lerp(this.core.flyAmount, 0.0F, (float) (Math.PI / 12) + Mth.cos(limbSwing * 0.3331F) * 0.35F * limbSwingAmount);
      this.rightLegLower.xRot = Mth.lerp(this.core.flyAmount, this.rightLegLower.xRot, -0.16362463F);
      this.leftLegLower.xRot = Mth.lerp(this.core.flyAmount, this.leftLegLower.xRot, -0.16362463F);
      this.rightFoot.xRot = Mth.lerp(this.core.flyAmount, this.rightFoot.xRot, (float) (Math.PI / 8));
      this.leftFoot.xRot = Mth.lerp(this.core.flyAmount, this.leftFoot.xRot, (float) (Math.PI / 8));
      this.rightPad.xRot = Mth.lerp(this.core.flyAmount, this.rightPad.xRot, 0.3490659F);
      this.leftPad.xRot = Mth.lerp(this.core.flyAmount, this.leftPad.xRot, 0.3490659F);
   }
}

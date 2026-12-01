package net.ltxprogrammer.changed.client.renderer.animate.upperbody;

import net.ltxprogrammer.changed.client.renderer.animate.HumanoidAnimator;
import net.ltxprogrammer.changed.client.renderer.model.AdvancedHumanoidModel;
import net.ltxprogrammer.changed.entity.ChangedEntity;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.NotNull;

public class SharkUpperBodySwimAnimator<T extends ChangedEntity, M extends AdvancedHumanoidModel<T>> extends AbstractUpperBodyAnimator<T, M> {
   public static final float SWIM_RATE = 0.25F;
   public static final float SWIM_SCALE = 1.5F;
   public static final float TORSO_SWAY_SCALE = 0.2F;

   public SharkUpperBodySwimAnimator(ModelPart head, ModelPart torso, ModelPart leftArm, ModelPart rightArm) {
      super(head, torso, leftArm, rightArm);
   }

   @Override
   public HumanoidAnimator.AnimateStage preferredStage() {
      return HumanoidAnimator.AnimateStage.SWIM;
   }

   @Override
   public void setupAnim(@NotNull T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
      float midSegmentSway = -0.2F * Mth.cos(limbSwing * 0.25F - (float) (Math.PI / 4));
      float armOffset = Mth.map(midSegmentSway, -0.35F, 0.35F, 2.0F, -2.0F);
      this.torso.x = this.torso.x + Mth.lerp(this.core.swimAmount, 0.0F, armOffset * 1.5F);
      this.torso.zRot = Mth.lerp(this.core.swimAmount, this.torso.zRot, midSegmentSway);
      this.leftArm.zRot = Mth.lerp(this.core.swimAmount, this.leftArm.zRot, midSegmentSway - 0.075F);
      this.rightArm.zRot = Mth.lerp(this.core.swimAmount, this.rightArm.zRot, midSegmentSway + 0.075F);
      this.leftArm.y = this.leftArm.y + Mth.lerp(this.core.swimAmount, 0.0F, -armOffset);
      this.rightArm.y = this.rightArm.y + Mth.lerp(this.core.swimAmount, 0.0F, armOffset);
      this.leftArm.x = this.leftArm.x + Mth.lerp(this.core.swimAmount, 0.0F, armOffset * 1.5F);
      this.rightArm.x = this.rightArm.x + Mth.lerp(this.core.swimAmount, 0.0F, armOffset * 1.5F);
   }
}

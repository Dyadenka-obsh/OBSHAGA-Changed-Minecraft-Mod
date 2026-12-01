package net.ltxprogrammer.changed.client.renderer.animate.bipedal;

import net.ltxprogrammer.changed.client.renderer.animate.HumanoidAnimator;
import net.ltxprogrammer.changed.client.renderer.model.AdvancedHumanoidModel;
import net.ltxprogrammer.changed.entity.ChangedEntity;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.NotNull;

public class OrcaBipedalSwimAnimator<T extends ChangedEntity, M extends AdvancedHumanoidModel<T>> extends AbstractBipedalAnimator<T, M> {
   public final ModelPart leftLegLower;
   public final ModelPart leftFoot;
   public final ModelPart leftPad;
   public final ModelPart rightLegLower;
   public final ModelPart rightFoot;
   public final ModelPart rightPad;

   public OrcaBipedalSwimAnimator(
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
      return HumanoidAnimator.AnimateStage.SWIM;
   }

   @Override
   public void setupAnim(@NotNull T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
      float midSegmentSway = -0.2F * Mth.cos(limbSwing * 0.25F - (float) (-Math.PI / 4));
      float legSway = -0.3F * Mth.cos(limbSwing * 0.25F - -0.0F);
      float midSegmentLegOffset = Mth.map(midSegmentSway, -0.35F, 0.35F, -1.0F, 1.0F);
      this.leftLeg.z = this.leftLeg.z + Mth.lerp(this.core.swimAmount, 0.0F, midSegmentLegOffset * 1.5F);
      this.rightLeg.z = this.rightLeg.z + Mth.lerp(this.core.swimAmount, 0.0F, midSegmentLegOffset * 1.5F);
      float rightSwaySwim = Mth.cos(limbSwing * 0.6662F * 0.1F + (float) Math.PI) * 0.05F;
      float leftSwaySwim = Mth.cos(limbSwing * 0.6662F * 0.1F) * 0.05F;
      this.leftLeg.xRot = Mth.lerp(this.core.swimAmount, this.leftLeg.xRot, legSway - 0.15F);
      this.leftLeg.zRot = Mth.lerp(this.core.swimAmount, this.leftLeg.zRot, -0.1308997F);
      this.rightLeg.xRot = Mth.lerp(this.core.swimAmount, this.rightLeg.xRot, legSway - 0.15F);
      this.rightLeg.zRot = Mth.lerp(this.core.swimAmount, this.rightLeg.zRot, 0.1308997F);
      this.rightLegLower.xRot = Mth.lerp(this.core.swimAmount, this.rightLegLower.xRot, -0.6544985F);
      this.leftLegLower.xRot = Mth.lerp(this.core.swimAmount, this.leftLegLower.xRot, -0.6544985F);
      this.rightFoot.xRot = Mth.lerp(this.core.swimAmount, this.rightFoot.xRot, (float) (Math.PI / 8));
      this.leftFoot.xRot = Mth.lerp(this.core.swimAmount, this.leftFoot.xRot, (float) (Math.PI / 8));
      this.rightPad.xRot = Mth.lerp(this.core.swimAmount, this.rightPad.xRot, 0.3490659F);
      this.leftPad.xRot = Mth.lerp(this.core.swimAmount, this.leftPad.xRot, 0.3490659F);
   }
}

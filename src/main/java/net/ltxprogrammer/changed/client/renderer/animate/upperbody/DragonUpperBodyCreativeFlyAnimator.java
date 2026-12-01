package net.ltxprogrammer.changed.client.renderer.animate.upperbody;

import net.ltxprogrammer.changed.client.renderer.animate.HumanoidAnimator;
import net.ltxprogrammer.changed.client.renderer.model.AdvancedHumanoidModel;
import net.ltxprogrammer.changed.entity.ChangedEntity;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.NotNull;

public class DragonUpperBodyCreativeFlyAnimator<T extends ChangedEntity, M extends AdvancedHumanoidModel<T>> extends AbstractUpperBodyAnimator<T, M> {
   public DragonUpperBodyCreativeFlyAnimator(ModelPart head, ModelPart torso, ModelPart leftArm, ModelPart rightArm) {
      super(head, torso, leftArm, rightArm);
   }

   @Override
   public HumanoidAnimator.AnimateStage preferredStage() {
      return HumanoidAnimator.AnimateStage.CREATIVE_FLY;
   }

   @Override
   public void setupAnim(@NotNull T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
      float flapAmount = Mth.cos(ageInTicks * 0.2F);
      flapAmount = Mth.map(flapAmount * flapAmount, 0.0F, 1.0F, -0.5F, 0.5F);
      this.torso.y = Mth.lerp(this.core.flyAmount, this.torso.y, flapAmount - 1.0F);
      this.torso.z = this.torso.z + Mth.lerp(this.core.flyAmount, 0.0F, -1.0F);
      this.leftArm.y = Mth.lerp(this.core.flyAmount, this.leftArm.y, flapAmount + 1.0F);
      this.leftArm.z = this.leftArm.z + Mth.lerp(this.core.flyAmount, 0.0F, 1.0F);
      this.rightArm.y = Mth.lerp(this.core.flyAmount, this.rightArm.y, flapAmount + 1.0F);
      this.rightArm.z = this.rightArm.z + Mth.lerp(this.core.flyAmount, 0.0F, 1.0F);
      this.torso.xRot = Mth.lerp(this.core.flyAmount, this.torso.xRot, (float) (Math.PI / 4));
      this.leftArm.xRot = this.leftArm.xRot + Mth.lerp(this.core.flyAmount, 0.0F, (float) (Math.PI / 6));
      this.rightArm.xRot = this.rightArm.xRot + Mth.lerp(this.core.flyAmount, 0.0F, (float) (Math.PI / 6));
   }
}

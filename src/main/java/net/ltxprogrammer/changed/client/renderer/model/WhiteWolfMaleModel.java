package net.ltxprogrammer.changed.client.renderer.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.List;
import net.ltxprogrammer.changed.client.renderer.animate.AnimatorPresets;
import net.ltxprogrammer.changed.client.renderer.animate.HumanoidAnimator;
import net.ltxprogrammer.changed.entity.beast.WhiteWolfMale;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.world.entity.HumanoidArm;

public class WhiteWolfMaleModel extends AdvancedHumanoidModel<WhiteWolfMale> {
   private final ModelPart RightLeg;
   private final ModelPart LeftLeg;
   private final ModelPart RightArm;
   private final ModelPart LeftArm;
   private final ModelPart Head;
   private final ModelPart Torso;
   private final ModelPart Tail;
   private final HumanoidAnimator<WhiteWolfMale, WhiteWolfMaleModel> animator;

   public WhiteWolfMaleModel(ModelPart root) {
      super(root);
      this.RightLeg = root.getChild("RightLeg");
      this.LeftLeg = root.getChild("LeftLeg");
      this.Head = root.getChild("Head");
      this.Torso = root.getChild("Torso");
      this.Tail = this.Torso.getChild("Tail");
      this.RightArm = root.getChild("RightArm");
      this.LeftArm = root.getChild("LeftArm");
      ModelPart tailPrimary = this.Tail.getChild("TailPrimary");
      ModelPart tailSecondary = tailPrimary.getChild("TailSecondary");
      ModelPart tailTertiary = tailSecondary.getChild("TailTertiary");
      ModelPart leftLowerLeg = this.LeftLeg.getChild("LeftLowerLeg");
      ModelPart leftFoot = leftLowerLeg.getChild("LeftFoot");
      ModelPart rightLowerLeg = this.RightLeg.getChild("RightLowerLeg");
      ModelPart rightFoot = rightLowerLeg.getChild("RightFoot");
      this.animator = HumanoidAnimator.<WhiteWolfMale, WhiteWolfMaleModel>of(this)
         .hipOffset(-1.5F)
         .addPreset(
            AnimatorPresets.wolfLike(
               this.Head,
               this.Head.getChild("LeftEar"),
               this.Head.getChild("RightEar"),
               this.Torso,
               this.LeftArm,
               this.RightArm,
               this.Tail,
               List.of(tailPrimary, tailSecondary, tailTertiary),
               this.LeftLeg,
               leftLowerLeg,
               leftFoot,
               leftFoot.getChild("LeftPad"),
               this.RightLeg,
               rightLowerLeg,
               rightFoot,
               rightFoot.getChild("RightPad")
            )
         );
   }

   @Override
   public ModelPart getArm(HumanoidArm p_102852_) {
      return p_102852_ == HumanoidArm.LEFT ? this.LeftArm : this.RightArm;
   }

   @Override
   public ModelPart getLeg(HumanoidArm p_102852_) {
      return p_102852_ == HumanoidArm.LEFT ? this.LeftLeg : this.RightLeg;
   }

   public ModelPart getHead() {
      return this.Head;
   }

   @Override
   public ModelPart getTorso() {
      return this.Torso;
   }

   public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer, int packedLight, int packedOverlay, int color) {
      this.RightLeg.render(poseStack, buffer, packedLight, packedOverlay, color);
      this.LeftLeg.render(poseStack, buffer, packedLight, packedOverlay, color);
      this.Head.render(poseStack, buffer, packedLight, packedOverlay, color);
      this.Torso.render(poseStack, buffer, packedLight, packedOverlay, color);
      this.RightArm.render(poseStack, buffer, packedLight, packedOverlay, color);
      this.LeftArm.render(poseStack, buffer, packedLight, packedOverlay, color);
   }

   public HumanoidAnimator<WhiteWolfMale, WhiteWolfMaleModel> getAnimator(WhiteWolfMale entity) {
      return this.animator;
   }
}

package net.ltxprogrammer.changed.client.renderer.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.List;
import net.ltxprogrammer.changed.Changed;
import net.ltxprogrammer.changed.client.renderer.animate.AnimatorPresets;
import net.ltxprogrammer.changed.client.renderer.animate.HumanoidAnimator;
import net.ltxprogrammer.changed.client.renderer.animate.tail.WolfTailInitAnimator;
import net.ltxprogrammer.changed.entity.beast.HeadlessKnight;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.world.entity.HumanoidArm;

public class HeadlessKnightModel extends AdvancedHumanoidModel<HeadlessKnight> implements LowerTorsoedModel {
   public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(Changed.modResource("headless_knight"), "main");
   private final ModelPart FrontRightLeg;
   private final ModelPart FrontLeftLeg;
   private final ModelPart BackRightLeg;
   private final ModelPart BackLeftLeg;
   private final ModelPart LowerTorso;
   private final ModelPart Tail;
   private final HumanoidAnimator<HeadlessKnight, HeadlessKnightModel> animator;

   public HeadlessKnightModel(ModelPart root) {
      super(root);
      this.LowerTorso = root.getChild("LowerTorso");
      this.FrontRightLeg = this.LowerTorso.getChild("RightLeg");
      this.FrontLeftLeg = this.LowerTorso.getChild("LeftLeg");
      this.BackRightLeg = this.LowerTorso.getChild("RightLeg2");
      this.BackLeftLeg = this.LowerTorso.getChild("LeftLeg2");
      this.Tail = this.LowerTorso.getChild("Tail");
      ModelPart tailPrimary = this.Tail.getChild("TailPrimary");
      ModelPart tailSecondary = tailPrimary.getChild("TailSecondary");
      ModelPart tailTertiary = tailSecondary.getChild("TailTertiary");
      ModelPart leftLowerLeg = this.FrontLeftLeg.getChild("LeftLowerLeg");
      ModelPart rightLowerLeg = this.FrontRightLeg.getChild("RightLowerLeg");
      ModelPart leftLowerLeg2 = this.BackLeftLeg.getChild("LeftLowerLeg2");
      ModelPart leftFoot2 = leftLowerLeg2.getChild("LeftFoot2");
      ModelPart rightLowerLeg2 = this.BackRightLeg.getChild("RightLowerLeg2");
      ModelPart rightFoot2 = rightLowerLeg2.getChild("RightFoot2");
      this.animator = HumanoidAnimator.<HeadlessKnight, HeadlessKnightModel>of(this)
         .addPreset(
            AnimatorPresets.taurLegs(
               this.LowerTorso,
               this.FrontLeftLeg,
               leftLowerLeg,
               leftLowerLeg.getChild("LeftFoot"),
               this.FrontRightLeg,
               rightLowerLeg,
               rightLowerLeg.getChild("RightFoot"),
               this.BackLeftLeg,
               leftLowerLeg2,
               leftFoot2,
               leftFoot2.getChild("LeftPad2"),
               this.BackRightLeg,
               rightLowerLeg2,
               rightFoot2,
               rightFoot2.getChild("RightPad2")
            )
         )
         .addAnimator(new WolfTailInitAnimator<>(this.Tail, List.of(tailPrimary, tailSecondary, tailTertiary)))
         .forwardOffset(-7.0F)
         .hipOffset(-1.5F)
         .legLength(13.5F)
         .torsoLength(13.05F);
   }

   public static LayerDefinition createBodyLayer() {
      MeshDefinition meshdefinition = new MeshDefinition();
      PartDefinition partdefinition = meshdefinition.getRoot();
      PartDefinition LowerTorso = partdefinition.addOrReplaceChild(
         "LowerTorso",
         CubeListBuilder.create()
            .texOffs(0, 0)
            .addBox(-4.0F, 0.0F, -2.0F, 8.0F, 6.0F, 19.0F, new CubeDeformation(0.0F))
            .texOffs(0, 25)
            .addBox(-4.0F, 0.0F, 3.0F, 8.0F, 9.0F, 10.0F, new CubeDeformation(0.15F)),
         PartPose.offset(0.0F, 6.5F, -7.0F)
      );
      PartDefinition LeftLeg2 = LowerTorso.addOrReplaceChild("LeftLeg2", CubeListBuilder.create(), PartPose.offset(3.5F, 4.0F, 15.875F));
      PartDefinition LeftThigh_r1 = LeftLeg2.addOrReplaceChild(
         "LeftThigh_r1",
         CubeListBuilder.create().texOffs(16, 44).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 7.0F, 4.0F, new CubeDeformation(0.1F)),
         PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.2182F, 0.0F, 0.0F)
      );
      PartDefinition LeftLowerLeg2 = LeftLeg2.addOrReplaceChild("LeftLowerLeg2", CubeListBuilder.create(), PartPose.offset(0.0F, 6.375F, -3.45F));
      PartDefinition LeftCalf_r1 = LeftLowerLeg2.addOrReplaceChild(
         "LeftCalf_r1",
         CubeListBuilder.create().texOffs(51, 8).addBox(-2.01F, -0.125F, -2.9F, 4.0F, 6.0F, 4.0F, new CubeDeformation(0.0F)),
         PartPose.offsetAndRotation(0.0F, -2.125F, 1.95F, 0.8727F, 0.0F, 0.0F)
      );
      PartDefinition LeftFoot2 = LeftLowerLeg2.addOrReplaceChild("LeftFoot2", CubeListBuilder.create(), PartPose.offset(0.0F, 0.8F, 7.175F));
      PartDefinition LeftArch_r1 = LeftFoot2.addOrReplaceChild(
         "LeftArch_r1",
         CubeListBuilder.create().texOffs(30, 58).addBox(-2.0F, -8.45F, -0.725F, 4.0F, 6.0F, 3.0F, new CubeDeformation(0.005F)),
         PartPose.offsetAndRotation(0.0F, 7.075F, -4.975F, -0.3491F, 0.0F, 0.0F)
      );
      PartDefinition LeftPad2 = LeftFoot2.addOrReplaceChild(
         "LeftPad2",
         CubeListBuilder.create().texOffs(48, 31).addBox(-2.0F, 0.0F, -2.5F, 4.0F, 2.0F, 5.0F, new CubeDeformation(0.0F)),
         PartPose.offset(0.0F, 4.325F, -4.425F)
      );
      PartDefinition RightLeg2 = LowerTorso.addOrReplaceChild("RightLeg2", CubeListBuilder.create(), PartPose.offset(-3.5F, 4.0F, 15.875F));
      PartDefinition RightThigh_r1 = RightLeg2.addOrReplaceChild(
         "RightThigh_r1",
         CubeListBuilder.create().texOffs(0, 44).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 7.0F, 4.0F, new CubeDeformation(0.1F)),
         PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.2182F, 0.0F, 0.0F)
      );
      PartDefinition RightLowerLeg2 = RightLeg2.addOrReplaceChild("RightLowerLeg2", CubeListBuilder.create(), PartPose.offset(0.0F, 6.375F, -3.45F));
      PartDefinition RightCalf_r1 = RightLowerLeg2.addOrReplaceChild(
         "RightCalf_r1",
         CubeListBuilder.create().texOffs(48, 43).addBox(-1.99F, -0.125F, -2.9F, 4.0F, 6.0F, 4.0F, new CubeDeformation(0.0F)),
         PartPose.offsetAndRotation(0.0F, -2.125F, 1.95F, 0.8727F, 0.0F, 0.0F)
      );
      PartDefinition RightFoot2 = RightLowerLeg2.addOrReplaceChild("RightFoot2", CubeListBuilder.create(), PartPose.offset(0.0F, 0.8F, 7.175F));
      PartDefinition RightArch_r1 = RightFoot2.addOrReplaceChild(
         "RightArch_r1",
         CubeListBuilder.create().texOffs(16, 55).addBox(-2.0F, -8.45F, -0.725F, 4.0F, 6.0F, 3.0F, new CubeDeformation(0.005F)),
         PartPose.offsetAndRotation(0.0F, 7.075F, -4.975F, -0.3491F, 0.0F, 0.0F)
      );
      PartDefinition RightPad2 = RightFoot2.addOrReplaceChild(
         "RightPad2",
         CubeListBuilder.create().texOffs(0, 11).addBox(-2.0F, 0.0F, -2.5F, 4.0F, 2.0F, 5.0F, new CubeDeformation(0.0F)),
         PartPose.offset(0.0F, 4.325F, -4.425F)
      );
      PartDefinition LeftLeg = LowerTorso.addOrReplaceChild("LeftLeg", CubeListBuilder.create(), PartPose.offset(3.5F, 4.0F, -0.7F));
      PartDefinition LeftUpperLeg_r1 = LeftLeg.addOrReplaceChild(
         "LeftUpperLeg_r1",
         CubeListBuilder.create().texOffs(0, 0).addBox(-2.0F, -0.3172F, -0.0274F, 4.0F, 7.0F, 4.0F, new CubeDeformation(0.1F)),
         PartPose.offsetAndRotation(0.25F, 0.5348F, -2.0472F, 0.3054F, 0.0F, 0.0F)
      );
      PartDefinition LeftLowerLeg = LeftLeg.addOrReplaceChild("LeftLowerLeg", CubeListBuilder.create(), PartPose.offset(0.25F, 5.7848F, 3.7028F));
      PartDefinition LeftLowerLeg_r1 = LeftLowerLeg.addOrReplaceChild(
         "LeftLowerLeg_r1",
         CubeListBuilder.create().texOffs(32, 47).addBox(-2.0F, 3.8638F, 2.7342F, 4.0F, 7.0F, 4.0F, new CubeDeformation(0.0F)),
         PartPose.offsetAndRotation(0.0F, -5.275F, -5.575F, -0.2182F, 0.0F, 0.0F)
      );
      PartDefinition LeftFoot = LeftLowerLeg.addOrReplaceChild(
         "LeftFoot",
         CubeListBuilder.create().texOffs(49, 20).addBox(-1.95F, 0.0F, -2.0F, 4.0F, 2.0F, 5.0F, new CubeDeformation(0.0F)),
         PartPose.offset(0.0F, 5.7152F, -4.3278F)
      );
      PartDefinition RightLeg = LowerTorso.addOrReplaceChild("RightLeg", CubeListBuilder.create(), PartPose.offset(-4.0F, 4.0F, -0.7F));
      PartDefinition RightUpperLeg_r1 = RightLeg.addOrReplaceChild(
         "RightUpperLeg_r1",
         CubeListBuilder.create().texOffs(36, 36).addBox(-2.0F, -0.3172F, -0.0274F, 4.0F, 7.0F, 4.0F, new CubeDeformation(0.1F)),
         PartPose.offsetAndRotation(0.25F, 0.5348F, -2.0472F, 0.3054F, 0.0F, 0.0F)
      );
      PartDefinition RightLowerLeg = RightLeg.addOrReplaceChild("RightLowerLeg", CubeListBuilder.create(), PartPose.offset(0.0F, 5.7848F, 3.7028F));
      PartDefinition RightLowerLeg_r1 = RightLowerLeg.addOrReplaceChild(
         "RightLowerLeg_r1",
         CubeListBuilder.create().texOffs(36, 25).addBox(-2.0F, 3.8638F, 2.7342F, 4.0F, 7.0F, 4.0F, new CubeDeformation(0.0F)),
         PartPose.offsetAndRotation(0.25F, -5.275F, -5.575F, -0.2182F, 0.0F, 0.0F)
      );
      PartDefinition RightFoot = RightLowerLeg.addOrReplaceChild(
         "RightFoot",
         CubeListBuilder.create().texOffs(43, 53).addBox(-2.025F, 0.0F, -2.0F, 4.0F, 2.0F, 5.0F, new CubeDeformation(0.0F)),
         PartPose.offset(0.25F, 5.7152F, -4.3278F)
      );
      PartDefinition Tail = LowerTorso.addOrReplaceChild("Tail", CubeListBuilder.create(), PartPose.offset(0.0F, 1.75F, 14.5F));
      PartDefinition TailPrimary = Tail.addOrReplaceChild("TailPrimary", CubeListBuilder.create(), PartPose.offsetAndRotation(0.0F, 0.0F, 0.25F, -0.1745F, 0.0F, 0.0F));
      PartDefinition Base_r1 = TailPrimary.addOrReplaceChild(
         "Base_r1",
         CubeListBuilder.create().texOffs(0, 55).addBox(-2.0F, 0.75F, -1.5F, 4.0F, 5.0F, 4.0F, new CubeDeformation(-0.2F)),
         PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.1781F, 0.0F, 0.0F)
      );
      PartDefinition TailSecondary = TailPrimary.addOrReplaceChild("TailSecondary", CubeListBuilder.create(), PartPose.offset(0.0F, 1.25F, 4.5F));
      PartDefinition Base_r2 = TailSecondary.addOrReplaceChild(
         "Base_r2",
         CubeListBuilder.create().texOffs(35, 0).addBox(-2.5F, -0.45F, -2.1F, 5.0F, 7.0F, 5.0F, new CubeDeformation(-0.1F)),
         PartPose.offsetAndRotation(0.0F, 0.5F, 0.0F, 1.4835F, 0.0F, 0.0F)
      );
      PartDefinition TailTertiary = TailSecondary.addOrReplaceChild("TailTertiary", CubeListBuilder.create(), PartPose.offset(0.0F, 0.75F, 2.5F));
      PartDefinition Base_r3 = TailTertiary.addOrReplaceChild(
         "Base_r3",
         CubeListBuilder.create().texOffs(55, 0).addBox(-2.0F, -1.2F, -1.95F, 4.0F, 4.0F, 4.0F, new CubeDeformation(-0.15F)),
         PartPose.offsetAndRotation(0.0F, 0.0F, 4.0F, 1.8326F, 0.0F, 0.0F)
      );
      return LayerDefinition.create(meshdefinition, 96, 96);
   }

   @Override
   public ModelPart getArm(HumanoidArm p_102852_) {
      return p_102852_ == HumanoidArm.LEFT ? this.FrontLeftLeg : this.FrontRightLeg;
   }

   @Override
   public ModelPart getLeg(HumanoidArm p_102852_) {
      return p_102852_ == HumanoidArm.LEFT ? this.BackLeftLeg : this.BackRightLeg;
   }

   public ModelPart getHead() {
      return this.LowerTorso;
   }

   @Override
   public ModelPart getTorso() {
      return this.LowerTorso;
   }

   public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer, int packedLight, int packedOverlay, int color) {
      this.LowerTorso.render(poseStack, buffer, packedLight, packedOverlay);
   }

   public HumanoidAnimator<HeadlessKnight, HeadlessKnightModel> getAnimator(HeadlessKnight entity) {
      return this.animator;
   }

   @Override
   public ModelPart getLowerTorso() {
      return this.LowerTorso;
   }
}

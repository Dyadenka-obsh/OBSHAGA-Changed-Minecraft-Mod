package net.ltxprogrammer.changed.client.renderer.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.List;
import net.ltxprogrammer.changed.Changed;
import net.ltxprogrammer.changed.client.renderer.animate.AnimatorPresets;
import net.ltxprogrammer.changed.client.renderer.animate.HumanoidAnimator;
import net.ltxprogrammer.changed.entity.beast.CrystalWolf;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.world.entity.HumanoidArm;

public class LatexCrystalWolfModel extends AdvancedHumanoidModel<CrystalWolf> {
   public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(Changed.modResource("crystal_wolf"), "main");
   private final ModelPart RightLeg;
   private final ModelPart LeftLeg;
   private final ModelPart RightArm;
   private final ModelPart LeftArm;
   private final ModelPart Head;
   private final ModelPart Torso;
   private final ModelPart Tail;
   private final HumanoidAnimator<CrystalWolf, LatexCrystalWolfModel> animator;

   public LatexCrystalWolfModel(ModelPart root) {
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
      this.animator = HumanoidAnimator.<CrystalWolf, LatexCrystalWolfModel>of(this)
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

   public static LayerDefinition createBodyLayer() {
      MeshDefinition meshdefinition = new MeshDefinition();
      PartDefinition partdefinition = meshdefinition.getRoot();
      PartDefinition RightLeg = partdefinition.addOrReplaceChild("RightLeg", CubeListBuilder.create(), PartPose.offset(-2.5F, 10.5F, 0.0F));
      PartDefinition RightThigh_r1 = RightLeg.addOrReplaceChild(
         "RightThigh_r1",
         CubeListBuilder.create().texOffs(48, 0).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 7.0F, 4.0F, CubeDeformation.NONE),
         PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.2182F, 0.0F, 0.0F)
      );
      PartDefinition RightLowerLeg = RightLeg.addOrReplaceChild("RightLowerLeg", CubeListBuilder.create(), PartPose.offset(0.0F, 6.375F, -3.45F));
      PartDefinition RightCalf_r1 = RightLowerLeg.addOrReplaceChild(
         "RightCalf_r1",
         CubeListBuilder.create().texOffs(48, 40).addBox(-1.99F, -0.125F, -2.9F, 4.0F, 6.0F, 4.0F, CubeDeformation.NONE),
         PartPose.offsetAndRotation(0.0F, -2.125F, 1.95F, 0.8727F, 0.0F, 0.0F)
      );
      PartDefinition RightFoot = RightLowerLeg.addOrReplaceChild("RightFoot", CubeListBuilder.create(), PartPose.offset(0.0F, 0.8F, 7.175F));
      PartDefinition RightArch_r1 = RightFoot.addOrReplaceChild(
         "RightArch_r1",
         CubeListBuilder.create().texOffs(56, 11).addBox(-2.0F, -8.45F, -0.725F, 4.0F, 6.0F, 3.0F, new CubeDeformation(0.005F)),
         PartPose.offsetAndRotation(0.0F, 7.075F, -4.975F, -0.3491F, 0.0F, 0.0F)
      );
      PartDefinition RightPad = RightFoot.addOrReplaceChild(
         "RightPad",
         CubeListBuilder.create().texOffs(52, 32).addBox(-2.0F, 0.0F, -2.5F, 4.0F, 2.0F, 5.0F, CubeDeformation.NONE),
         PartPose.offset(0.0F, 4.325F, -4.425F)
      );
      PartDefinition LeftLeg = partdefinition.addOrReplaceChild("LeftLeg", CubeListBuilder.create(), PartPose.offset(2.5F, 10.5F, 0.0F));
      PartDefinition LeftThigh_r1 = LeftLeg.addOrReplaceChild(
         "LeftThigh_r1",
         CubeListBuilder.create().texOffs(32, 44).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 7.0F, 4.0F, CubeDeformation.NONE),
         PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.2182F, 0.0F, 0.0F)
      );
      PartDefinition LeftLowerLeg = LeftLeg.addOrReplaceChild("LeftLowerLeg", CubeListBuilder.create(), PartPose.offset(0.0F, 6.375F, -3.45F));
      PartDefinition LeftCalf_r1 = LeftLowerLeg.addOrReplaceChild(
         "LeftCalf_r1",
         CubeListBuilder.create().texOffs(48, 22).addBox(-2.01F, -0.125F, -2.9F, 4.0F, 6.0F, 4.0F, CubeDeformation.NONE),
         PartPose.offsetAndRotation(0.0F, -2.125F, 1.95F, 0.8727F, 0.0F, 0.0F)
      );
      PartDefinition LeftFoot = LeftLowerLeg.addOrReplaceChild("LeftFoot", CubeListBuilder.create(), PartPose.offset(0.0F, 0.8F, 7.175F));
      PartDefinition LeftArch_r1 = LeftFoot.addOrReplaceChild(
         "LeftArch_r1",
         CubeListBuilder.create().texOffs(13, 57).addBox(-2.0F, -8.45F, -0.725F, 4.0F, 6.0F, 3.0F, new CubeDeformation(0.005F)),
         PartPose.offsetAndRotation(0.0F, 7.075F, -4.975F, -0.3491F, 0.0F, 0.0F)
      );
      PartDefinition LeftPad = LeftFoot.addOrReplaceChild(
         "LeftPad",
         CubeListBuilder.create().texOffs(24, 0).addBox(-2.0F, 0.0F, -2.5F, 4.0F, 2.0F, 5.0F, CubeDeformation.NONE),
         PartPose.offset(0.0F, 4.325F, -4.425F)
      );
      PartDefinition Head = partdefinition.addOrReplaceChild(
         "Head",
         CubeListBuilder.create()
            .texOffs(0, 16)
            .addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F, CubeDeformation.NONE)
            .texOffs(15, 32)
            .addBox(-2.0F, -3.0F, -6.0F, 4.0F, 2.0F, 2.0F, CubeDeformation.NONE)
            .texOffs(24, 22)
            .addBox(-1.5F, -1.0F, -5.0F, 3.0F, 1.0F, 1.0F, CubeDeformation.NONE),
         PartPose.offset(0.0F, -0.5F, 0.0F)
      );
      PartDefinition Snout_r1 = Head.addOrReplaceChild(
         "Snout_r1",
         CubeListBuilder.create().texOffs(24, 2).addBox(-1.0F, -29.625F, -0.95F, 1.0F, 1.0F, 1.0F, CubeDeformation.NONE),
         PartPose.offsetAndRotation(0.5F, 26.0F, 0.0F, 0.1745F, 0.0F, 0.0F)
      );
      PartDefinition RightCrystals = Head.addOrReplaceChild("RightCrystals", CubeListBuilder.create(), PartPose.offset(-3.0F, -1.5F, 0.0F));
      PartDefinition Crystal_r1 = RightCrystals.addOrReplaceChild(
         "Crystal_r1",
         CubeListBuilder.create()
            .texOffs(40, 55)
            .mirror()
            .addBox(-1.0F, -1.0F, 0.0F, 1.0F, 1.0F, 2.0F, new CubeDeformation(0.025F))
            .mirror(false),
         PartPose.offsetAndRotation(-0.1F, 0.3F, -2.4F, 0.0873F, -0.6981F, 0.0F)
      );
      PartDefinition Crystal_r2 = RightCrystals.addOrReplaceChild(
         "Crystal_r2",
         CubeListBuilder.create().texOffs(0, 63).mirror().addBox(-1.0F, -1.0F, 0.0F, 1.0F, 1.0F, 2.0F, new CubeDeformation(-0.01F)).mirror(false),
         PartPose.offsetAndRotation(0.1F, 0.9F, -2.6F, -0.2618F, -0.5236F, 0.0F)
      );
      PartDefinition Crystal_r3 = RightCrystals.addOrReplaceChild(
         "Crystal_r3",
         CubeListBuilder.create().texOffs(7, 60).mirror().addBox(-1.0F, -1.0F, 0.0F, 1.0F, 1.0F, 2.0F, new CubeDeformation(-0.04F)).mirror(false),
         PartPose.offsetAndRotation(-0.1F, -0.5F, -2.6F, 0.3491F, -0.6109F, 0.0F)
      );
      PartDefinition LeftCrystals = Head.addOrReplaceChild("LeftCrystals", CubeListBuilder.create(), PartPose.offset(3.0F, -1.5F, 0.0F));
      PartDefinition Crystal_r4 = LeftCrystals.addOrReplaceChild(
         "Crystal_r4",
         CubeListBuilder.create().texOffs(44, 57).addBox(0.0F, -1.0F, 0.0F, 1.0F, 1.0F, 2.0F, new CubeDeformation(0.025F)),
         PartPose.offsetAndRotation(0.1F, 0.3F, -2.4F, 0.0873F, 0.6981F, 0.0F)
      );
      PartDefinition Crystal_r5 = LeftCrystals.addOrReplaceChild(
         "Crystal_r5",
         CubeListBuilder.create().texOffs(0, 60).addBox(0.0F, -1.0F, 0.0F, 1.0F, 1.0F, 2.0F, new CubeDeformation(-0.01F)),
         PartPose.offsetAndRotation(-0.1F, 0.9F, -2.6F, -0.2618F, 0.5236F, 0.0F)
      );
      PartDefinition Crystal_r6 = LeftCrystals.addOrReplaceChild(
         "Crystal_r6",
         CubeListBuilder.create().texOffs(7, 63).addBox(0.0F, -1.0F, 0.0F, 1.0F, 1.0F, 2.0F, new CubeDeformation(-0.04F)),
         PartPose.offsetAndRotation(0.1F, -0.5F, -2.6F, 0.3491F, 0.6109F, 0.0F)
      );
      PartDefinition RightEar = Head.addOrReplaceChild("RightEar", CubeListBuilder.create(), PartPose.offset(-3.0F, -7.5F, 0.0F));
      PartDefinition RightEarPivot = RightEar.addOrReplaceChild(
         "RightEarPivot",
         CubeListBuilder.create()
            .texOffs(0, 4)
            .addBox(-1.9F, -1.2F, -1.0F, 3.0F, 3.0F, 1.0F, new CubeDeformation(0.05F))
            .texOffs(0, 16)
            .addBox(-0.9F, -1.6F, -0.4F, 2.0F, 3.0F, 1.0F, new CubeDeformation(0.04F))
            .texOffs(32, 22)
            .addBox(-0.9F, -2.3F, -1.0F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.05F))
            .texOffs(24, 0)
            .addBox(0.1F, -3.1F, -1.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.05F)),
         PartPose.offsetAndRotation(0.5F, -1.25F, 0.0F, -0.1309F, 0.5236F, -0.3491F)
      );
      PartDefinition LeftEar = Head.addOrReplaceChild("LeftEar", CubeListBuilder.create(), PartPose.offset(3.0F, -7.5F, 0.0F));
      PartDefinition LeftEarPivot = LeftEar.addOrReplaceChild(
         "LeftEarPivot",
         CubeListBuilder.create()
            .texOffs(0, 0)
            .addBox(-1.1F, -1.2F, -1.0F, 3.0F, 3.0F, 1.0F, new CubeDeformation(0.05F))
            .texOffs(0, 20)
            .addBox(-1.1F, -1.6F, -0.4F, 2.0F, 3.0F, 1.0F, new CubeDeformation(0.04F))
            .texOffs(32, 24)
            .addBox(-1.1F, -2.3F, -1.0F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.05F))
            .texOffs(0, 32)
            .addBox(-1.1F, -3.1F, -1.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.05F)),
         PartPose.offsetAndRotation(-0.5F, -1.25F, 0.0F, -0.1309F, -0.5236F, 0.3491F)
      );
      PartDefinition Hair = Head.addOrReplaceChild(
         "Hair",
         CubeListBuilder.create()
            .texOffs(0, 0)
            .addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F, new CubeDeformation(0.2F))
            .texOffs(24, 8)
            .addBox(-4.0F, -8.0F, -4.0F, 8.0F, 6.0F, 8.0F, new CubeDeformation(0.3F)),
         PartPose.offset(0.0F, 0.0F, 0.0F)
      );
      PartDefinition Torso = partdefinition.addOrReplaceChild(
         "Torso",
         CubeListBuilder.create().texOffs(28, 28).addBox(-4.0F, 0.0F, -2.0F, 8.0F, 12.0F, 4.0F, CubeDeformation.NONE),
         PartPose.offset(0.0F, -0.5F, 0.0F)
      );
      PartDefinition Tail = Torso.addOrReplaceChild("Tail", CubeListBuilder.create(), PartPose.offset(0.0F, 10.5F, 0.0F));
      PartDefinition TailPrimary = Tail.addOrReplaceChild("TailPrimary", CubeListBuilder.create(), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.1309F, 0.0F, 0.0F));
      PartDefinition Base_r1 = TailPrimary.addOrReplaceChild(
         "Base_r1",
         CubeListBuilder.create().texOffs(48, 50).addBox(-2.0F, 0.75F, -1.5F, 4.0F, 5.0F, 4.0F, new CubeDeformation(-0.2F)),
         PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.1781F, 0.0F, 0.0F)
      );
      PartDefinition TailSecondary = TailPrimary.addOrReplaceChild("TailSecondary", CubeListBuilder.create(), PartPose.offset(0.0F, 1.25F, 4.5F));
      PartDefinition Base_r2 = TailSecondary.addOrReplaceChild(
         "Base_r2",
         CubeListBuilder.create().texOffs(0, 32).addBox(-2.5F, -0.45F, -2.1F, 5.0F, 7.0F, 5.0F, new CubeDeformation(-0.1F)),
         PartPose.offsetAndRotation(0.0F, 0.5F, 0.0F, 1.4835F, 0.0F, 0.0F)
      );
      PartDefinition TailTertiary = TailSecondary.addOrReplaceChild("TailTertiary", CubeListBuilder.create(), PartPose.offset(0.0F, 1.25F, 5.0F));
      PartDefinition Base_r3 = TailTertiary.addOrReplaceChild(
         "Base_r3",
         CubeListBuilder.create().texOffs(28, 55).addBox(-2.0F, -1.2F, -1.95F, 4.0F, 4.0F, 4.0F, new CubeDeformation(-0.15F)),
         PartPose.offsetAndRotation(0.0F, -0.5F, 1.5F, 1.8326F, 0.0F, 0.0F)
      );
      PartDefinition RightArm = partdefinition.addOrReplaceChild(
         "RightArm",
         CubeListBuilder.create().texOffs(16, 40).addBox(-3.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F, CubeDeformation.NONE),
         PartPose.offset(-5.0F, 1.5F, 0.0F)
      );
      PartDefinition LeftArm = partdefinition.addOrReplaceChild(
         "LeftArm",
         CubeListBuilder.create().texOffs(0, 44).addBox(-1.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F, CubeDeformation.NONE),
         PartPose.offset(5.0F, 1.5F, 0.0F)
      );
      return LayerDefinition.create(meshdefinition, 96, 96);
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

   public HumanoidAnimator<CrystalWolf, LatexCrystalWolfModel> getAnimator(CrystalWolf entity) {
      return this.animator;
   }
}

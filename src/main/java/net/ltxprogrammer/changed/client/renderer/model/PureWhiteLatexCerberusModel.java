package net.ltxprogrammer.changed.client.renderer.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.List;
import net.ltxprogrammer.changed.Changed;
import net.ltxprogrammer.changed.client.renderer.animate.AnimatorPresets;
import net.ltxprogrammer.changed.client.renderer.animate.HumanoidAnimator;
import net.ltxprogrammer.changed.client.renderer.animate.arm.ArmRideAnimator;
import net.ltxprogrammer.changed.client.renderer.animate.arm.ArmSwimAnimator;
import net.ltxprogrammer.changed.client.renderer.animate.arm.DoubleArmBobAnimator;
import net.ltxprogrammer.changed.client.renderer.animate.multihead.TripleHeadAnimator;
import net.ltxprogrammer.changed.client.renderer.animate.upperbody.WolfHeadInitAnimator;
import net.ltxprogrammer.changed.entity.beast.PureWhiteLatexCerberus;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.world.entity.HumanoidArm;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class PureWhiteLatexCerberusModel
   extends AdvancedHumanoidModel<PureWhiteLatexCerberus>
   implements TripleHeadedModel<PureWhiteLatexCerberus>,
   DoubleArmedModel<PureWhiteLatexCerberus> {
   public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(Changed.modResource("pure_white_latex_cerberus"), "main");
   private final ModelPart RightLeg;
   private final ModelPart LeftLeg;
   private final ModelPart RightArm;
   private final ModelPart LeftArm;
   private final ModelPart UpperRightArm;
   private final ModelPart UpperLeftArm;
   private final ModelPart HeadRow;
   private final ModelPart HeadMiddle;
   private final ModelPart HeadLeft;
   private final ModelPart HeadRight;
   private final ModelPart Torso;
   private final ModelPart Tail;
   private final HumanoidAnimator<PureWhiteLatexCerberus, PureWhiteLatexCerberusModel> animator;
   private final double yOffset = -0.28125;
   private final float bodyScale = 1.2F;

   public PureWhiteLatexCerberusModel(ModelPart root) {
      super(root);
      this.RightLeg = root.getChild("RightLeg");
      this.LeftLeg = root.getChild("LeftLeg");
      this.HeadRow = root.getChild("HeadRow");
      this.HeadMiddle = this.HeadRow.getChild("Middle");
      this.HeadLeft = this.HeadRow.getChild("LeftOffset").getChild("Left");
      this.HeadRight = this.HeadRow.getChild("RightOffset").getChild("Right");
      this.Torso = root.getChild("Torso");
      this.Tail = this.Torso.getChild("Tail");
      this.RightArm = root.getChild("RightArm");
      this.UpperRightArm = root.getChild("RightArm2");
      this.LeftArm = root.getChild("LeftArm");
      this.UpperLeftArm = root.getChild("LeftArm2");
      ModelPart tailPrimary = this.Tail.getChild("TailPrimary");
      ModelPart tailSecondary = tailPrimary.getChild("TailSecondary");
      ModelPart tailTertiary = tailSecondary.getChild("TailTertiary");
      ModelPart leftLowerLeg = this.LeftLeg.getChild("LeftLowerLeg");
      ModelPart leftFoot = leftLowerLeg.getChild("LeftFoot");
      ModelPart rightLowerLeg = this.RightLeg.getChild("RightLowerLeg");
      ModelPart rightFoot = rightLowerLeg.getChild("RightFoot");
      this.animator = HumanoidAnimator.<PureWhiteLatexCerberus, PureWhiteLatexCerberusModel>of(this)
         .hipOffset(-1.5F)
         .addPreset(
            AnimatorPresets.wolfBipedal(
               this.LeftLeg, leftLowerLeg, leftFoot, leftFoot.getChild("LeftPad"), this.RightLeg, rightLowerLeg, rightFoot, rightFoot.getChild("RightPad")
            )
         )
         .addPreset(AnimatorPresets.doubleArmUpperBody(this.HeadMiddle, this.Torso, this.UpperLeftArm, this.UpperRightArm, this.LeftArm, this.RightArm))
         .addPreset(AnimatorPresets.wolfTail(this.Tail, List.of(tailPrimary, tailSecondary, tailTertiary)))
         .addAnimator(new WolfHeadInitAnimator<>(this.HeadMiddle))
         .addAnimator(new ArmSwimAnimator<>(this.UpperLeftArm, this.UpperRightArm))
         .addAnimator(new DoubleArmBobAnimator<>(this.UpperLeftArm, this.UpperRightArm, this.LeftArm, this.RightArm))
         .addAnimator(new ArmRideAnimator<>(this.UpperLeftArm, this.UpperRightArm))
         .addPreset(AnimatorPresets.wolfEars(this.HeadLeft.getChild("LeftEar2"), this.HeadLeft.getChild("RightEar2")))
         .addPreset(AnimatorPresets.wolfEars(this.HeadRight.getChild("LeftEar3"), this.HeadRight.getChild("RightEar3")))
         .addAnimator(new TripleHeadAnimator<>(this.HeadLeft, this.HeadMiddle, this.HeadRight));
   }

   public static LayerDefinition createBodyLayer() {
      MeshDefinition meshdefinition = new MeshDefinition();
      PartDefinition partdefinition = meshdefinition.getRoot();
      PartDefinition RightLeg = partdefinition.addOrReplaceChild("RightLeg", CubeListBuilder.create(), PartPose.offset(-2.5F, 10.5F, 0.0F));
      PartDefinition RightThigh_r1 = RightLeg.addOrReplaceChild(
         "RightThigh_r1",
         CubeListBuilder.create().texOffs(48, 0).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 7.0F, 4.0F, new CubeDeformation(0.0F)),
         PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.2182F, 0.0F, 0.0F)
      );
      PartDefinition RightLowerLeg = RightLeg.addOrReplaceChild("RightLowerLeg", CubeListBuilder.create(), PartPose.offset(0.0F, 6.375F, -3.45F));
      PartDefinition RightCalf_r1 = RightLowerLeg.addOrReplaceChild(
         "RightCalf_r1",
         CubeListBuilder.create().texOffs(48, 40).addBox(-1.99F, -0.125F, -2.9F, 4.0F, 6.0F, 4.0F, new CubeDeformation(0.0F)),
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
         CubeListBuilder.create().texOffs(52, 32).addBox(-2.0F, 0.0F, -2.5F, 4.0F, 2.0F, 5.0F, new CubeDeformation(0.0F)),
         PartPose.offset(0.0F, 4.325F, -4.425F)
      );
      PartDefinition LeftLeg = partdefinition.addOrReplaceChild("LeftLeg", CubeListBuilder.create(), PartPose.offset(2.5F, 10.5F, 0.0F));
      PartDefinition LeftThigh_r1 = LeftLeg.addOrReplaceChild(
         "LeftThigh_r1",
         CubeListBuilder.create().texOffs(32, 44).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 7.0F, 4.0F, new CubeDeformation(0.0F)),
         PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.2182F, 0.0F, 0.0F)
      );
      PartDefinition LeftLowerLeg = LeftLeg.addOrReplaceChild("LeftLowerLeg", CubeListBuilder.create(), PartPose.offset(0.0F, 6.375F, -3.45F));
      PartDefinition LeftCalf_r1 = LeftLowerLeg.addOrReplaceChild(
         "LeftCalf_r1",
         CubeListBuilder.create().texOffs(48, 22).addBox(-2.01F, -0.125F, -2.9F, 4.0F, 6.0F, 4.0F, new CubeDeformation(0.0F)),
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
         CubeListBuilder.create().texOffs(24, 0).addBox(-2.0F, 0.0F, -2.5F, 4.0F, 2.0F, 5.0F, new CubeDeformation(0.0F)),
         PartPose.offset(0.0F, 4.325F, -4.425F)
      );
      PartDefinition HeadRow = partdefinition.addOrReplaceChild("HeadRow", CubeListBuilder.create(), PartPose.offset(0.0F, -0.5F, 0.0F));
      PartDefinition Middle = HeadRow.addOrReplaceChild(
         "Middle",
         CubeListBuilder.create()
            .texOffs(0, 16)
            .addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F, new CubeDeformation(0.0F))
            .texOffs(15, 32)
            .addBox(-2.0F, -3.0F, -6.0F, 4.0F, 2.0F, 2.0F, new CubeDeformation(0.0F))
            .texOffs(24, 22)
            .addBox(-1.5F, -1.0F, -5.0F, 3.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)),
         PartPose.offset(0.0F, 0.0F, -1.0F)
      );
      PartDefinition RightEar = Middle.addOrReplaceChild("RightEar", CubeListBuilder.create(), PartPose.offset(-3.0F, -7.5F, 0.0F));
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
      PartDefinition LeftEar = Middle.addOrReplaceChild("LeftEar", CubeListBuilder.create(), PartPose.offset(3.0F, -7.5F, 0.0F));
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
      PartDefinition Hair = Middle.addOrReplaceChild(
         "Hair",
         CubeListBuilder.create()
            .texOffs(0, 0)
            .addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F, new CubeDeformation(0.2F))
            .texOffs(24, 8)
            .addBox(-4.0F, -8.0F, -4.0F, 8.0F, 6.0F, 8.0F, new CubeDeformation(0.3F)),
         PartPose.offset(0.0F, 0.0F, 0.0F)
      );
      PartDefinition LeftOffset = HeadRow.addOrReplaceChild("LeftOffset", CubeListBuilder.create(), PartPose.offsetAndRotation(6.0F, 0.0F, 1.0F, 0.0F, 0.0F, 0.2618F));
      PartDefinition Left = LeftOffset.addOrReplaceChild(
         "Left",
         CubeListBuilder.create()
            .texOffs(0, 16)
            .addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F, new CubeDeformation(0.0F))
            .texOffs(15, 32)
            .addBox(-2.0F, -3.0F, -6.0F, 4.0F, 2.0F, 2.0F, new CubeDeformation(0.0F))
            .texOffs(24, 22)
            .addBox(-1.5F, -1.0F, -5.0F, 3.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)),
         PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.1309F, -0.6981F, 0.0F)
      );
      PartDefinition RightEar2 = Left.addOrReplaceChild("RightEar2", CubeListBuilder.create(), PartPose.offset(-3.0F, -7.5F, 0.0F));
      PartDefinition RightEarPivot2 = RightEar2.addOrReplaceChild(
         "RightEarPivot2",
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
      PartDefinition LeftEar2 = Left.addOrReplaceChild("LeftEar2", CubeListBuilder.create(), PartPose.offset(3.0F, -7.5F, 0.0F));
      PartDefinition LeftEarPivot2 = LeftEar2.addOrReplaceChild(
         "LeftEarPivot2",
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
      PartDefinition Hair2 = Left.addOrReplaceChild(
         "Hair2",
         CubeListBuilder.create()
            .texOffs(0, 0)
            .addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F, new CubeDeformation(0.2F))
            .texOffs(24, 8)
            .addBox(-4.0F, -8.0F, -4.0F, 8.0F, 6.0F, 8.0F, new CubeDeformation(0.3F)),
         PartPose.offset(0.0F, 0.0F, 0.0F)
      );
      PartDefinition RightOffset = HeadRow.addOrReplaceChild("RightOffset", CubeListBuilder.create(), PartPose.offsetAndRotation(-6.0F, 0.0F, 1.0F, 0.0F, 0.0F, -0.2618F));
      PartDefinition Right = RightOffset.addOrReplaceChild(
         "Right",
         CubeListBuilder.create()
            .texOffs(0, 16)
            .addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F, new CubeDeformation(0.0F))
            .texOffs(15, 32)
            .addBox(-2.0F, -3.0F, -6.0F, 4.0F, 2.0F, 2.0F, new CubeDeformation(0.0F))
            .texOffs(24, 22)
            .addBox(-1.5F, -1.0F, -5.0F, 3.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)),
         PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.1309F, 0.6981F, 0.0F)
      );
      PartDefinition RightEar3 = Right.addOrReplaceChild("RightEar3", CubeListBuilder.create(), PartPose.offset(-3.0F, -7.5F, 0.0F));
      PartDefinition RightEarPivot3 = RightEar3.addOrReplaceChild(
         "RightEarPivot3",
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
      PartDefinition LeftEar3 = Right.addOrReplaceChild("LeftEar3", CubeListBuilder.create(), PartPose.offset(3.0F, -7.5F, 0.0F));
      PartDefinition LeftEarPivot3 = LeftEar3.addOrReplaceChild(
         "LeftEarPivot3",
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
      PartDefinition Hair3 = Right.addOrReplaceChild(
         "Hair3",
         CubeListBuilder.create()
            .texOffs(0, 0)
            .addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F, new CubeDeformation(0.2F))
            .texOffs(24, 8)
            .addBox(-4.0F, -8.0F, -4.0F, 8.0F, 6.0F, 8.0F, new CubeDeformation(0.3F)),
         PartPose.offset(0.0F, 0.0F, 0.0F)
      );
      PartDefinition Torso = partdefinition.addOrReplaceChild(
         "Torso",
         CubeListBuilder.create().texOffs(28, 28).addBox(-4.0F, 0.0F, -2.0F, 8.0F, 12.0F, 4.0F, new CubeDeformation(0.0F)),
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
      PartDefinition TailTertiary = TailSecondary.addOrReplaceChild("TailTertiary", CubeListBuilder.create(), PartPose.offset(0.0F, 0.75F, 2.5F));
      PartDefinition Base_r3 = TailTertiary.addOrReplaceChild(
         "Base_r3",
         CubeListBuilder.create().texOffs(28, 55).addBox(-2.0F, -1.2F, -1.95F, 4.0F, 4.0F, 4.0F, new CubeDeformation(-0.15F)),
         PartPose.offsetAndRotation(0.0F, 0.0F, 4.0F, 1.8326F, 0.0F, 0.0F)
      );
      PartDefinition RightArm2 = partdefinition.addOrReplaceChild(
         "RightArm2",
         CubeListBuilder.create().texOffs(16, 40).addBox(-3.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.0F)),
         PartPose.offsetAndRotation(-5.0F, 1.5F, 0.0F, 0.0F, 0.0F, 0.7854F)
      );
      PartDefinition RightArm = partdefinition.addOrReplaceChild(
         "RightArm",
         CubeListBuilder.create().texOffs(16, 40).addBox(-3.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.0F)),
         PartPose.offsetAndRotation(-5.0F, 5.5F, 0.0F, 0.0F, 0.0F, 0.7854F)
      );
      PartDefinition LeftArm2 = partdefinition.addOrReplaceChild(
         "LeftArm2",
         CubeListBuilder.create().texOffs(0, 44).addBox(-1.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.0F)),
         PartPose.offsetAndRotation(5.0F, 1.5F, 0.0F, 0.0F, 0.0F, -0.7854F)
      );
      PartDefinition LeftArm = partdefinition.addOrReplaceChild(
         "LeftArm",
         CubeListBuilder.create().texOffs(0, 44).addBox(-1.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.0F)),
         PartPose.offsetAndRotation(5.0F, 5.5F, 0.0F, 0.0F, 0.0F, -0.7854F)
      );
      return LayerDefinition.create(meshdefinition, 96, 96);
   }

   @Override
   public ModelPart getArm(HumanoidArm humanoidArm) {
      return switch (humanoidArm) {
         case LEFT -> this.UpperLeftArm;
         case RIGHT -> this.UpperRightArm;
         default -> throw new IncompatibleClassChangeError();
      };
   }

   @Override
   public ModelPart getLeg(HumanoidArm p_102852_) {
      return p_102852_ == HumanoidArm.LEFT ? this.LeftLeg : this.RightLeg;
   }

   @Override
   public ModelPart getHead() {
      return this.HeadLeft;
   }

   @Override
   public ModelPart getCenterHead() {
      return this.HeadMiddle;
   }

   @Override
   public ModelPart getOtherHead() {
      return this.HeadRight;
   }

   @Override
   public ModelPart getTorso() {
      return this.Torso;
   }

   public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer, int packedLight, int packedOverlay, int color) {
      poseStack.pushPose();
      this.scaleForBody(poseStack);
      this.RightLeg.render(poseStack, buffer, packedLight, packedOverlay);
      this.LeftLeg.render(poseStack, buffer, packedLight, packedOverlay);
      this.Torso.render(poseStack, buffer, packedLight, packedOverlay);
      this.RightArm.render(poseStack, buffer, packedLight, packedOverlay);
      this.LeftArm.render(poseStack, buffer, packedLight, packedOverlay);
      this.UpperRightArm.render(poseStack, buffer, packedLight, packedOverlay);
      this.UpperLeftArm.render(poseStack, buffer, packedLight, packedOverlay);
      poseStack.popPose();
      poseStack.pushPose();
      this.scaleForHead(poseStack);
      this.HeadRow.render(poseStack, buffer, packedLight, packedOverlay);
      poseStack.popPose();
   }

   @Override
   public void scaleForBody(PoseStack poseStack) {
      poseStack.translate(0.0, -0.28125, 0.0);
      poseStack.scale(1.2F, 1.2F, 1.2F);
   }

   @Override
   public void scaleForHead(PoseStack poseStack) {
      poseStack.translate(0.0, -0.28125, 0.0);
   }

   public HumanoidAnimator<PureWhiteLatexCerberus, PureWhiteLatexCerberusModel> getAnimator(PureWhiteLatexCerberus entity) {
      return this.animator;
   }

   public void translateToUpperHand(PureWhiteLatexCerberus entity, HumanoidArm arm, PoseStack poseStack) {
      this.getArm(arm).translateAndRotate(poseStack);
      poseStack.translate(0.0, (double)(this.animator.armLength - 12.0F) / 20.0, 0.0);
   }

   public void translateToLowerHand(PureWhiteLatexCerberus entity, HumanoidArm arm, PoseStack poseStack) {
      this.getOtherArm(arm).translateAndRotate(poseStack);
      poseStack.translate(0.0, (double)(this.animator.armLength - 12.0F) / 20.0, 0.0);
   }

   @Override
   public ModelPart getOtherArm(HumanoidArm humanoidArm) {
      return switch (humanoidArm) {
         case LEFT -> this.LeftArm;
         case RIGHT -> this.RightArm;
         default -> throw new IncompatibleClassChangeError();
      };
   }
}

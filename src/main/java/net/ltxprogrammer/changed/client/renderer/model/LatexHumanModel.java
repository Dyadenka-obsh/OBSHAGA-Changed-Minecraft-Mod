package net.ltxprogrammer.changed.client.renderer.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.ltxprogrammer.changed.Changed;
import net.ltxprogrammer.changed.client.renderer.animate.AnimatorPresets;
import net.ltxprogrammer.changed.client.renderer.animate.HumanoidAnimator;
import net.ltxprogrammer.changed.entity.beast.LatexHuman;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.PlayerModelPart;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class LatexHumanModel extends AdvancedHumanoidModel<LatexHuman> {
   public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(Changed.modResource("latex_human"), "main");
   public static final ModelLayerLocation LAYER_LOCATION_SLIM = new ModelLayerLocation(Changed.modResource("latex_human"), "main_slim");
   private final ModelPart RightLeg;
   private final ModelPart LeftLeg;
   private final ModelPart RightArm;
   private final ModelPart LeftArm;
   private final ModelPart Head;
   private final ModelPart Torso;
   private final ModelPart RightPants;
   private final ModelPart LeftPants;
   private final ModelPart RightSleeve;
   private final ModelPart LeftSleeve;
   private final ModelPart Hat;
   private final ModelPart Jacket;
   private final HumanoidAnimator<LatexHuman, LatexHumanModel> animator;

   public LatexHumanModel(ModelPart root) {
      super(root);
      this.RightLeg = root.getChild("RightLeg");
      this.LeftLeg = root.getChild("LeftLeg");
      this.Head = root.getChild("Head");
      this.Torso = root.getChild("Torso");
      this.RightArm = root.getChild("RightArm");
      this.LeftArm = root.getChild("LeftArm");
      this.RightPants = this.RightLeg.getChild("RightPants");
      this.LeftPants = this.LeftLeg.getChild("LeftPants");
      this.RightSleeve = this.RightArm.getChild("RightSleeve");
      this.LeftSleeve = this.LeftArm.getChild("LeftSleeve");
      this.Hat = this.Head.getChild("Hat");
      this.Jacket = this.Torso.getChild("Jacket");
      this.animator = HumanoidAnimator.<LatexHuman, LatexHumanModel>of(this)
         .hipOffset(-1.5F)
         .legLength(10.5F)
         .addPreset(AnimatorPresets.humanLike(this.Head, this.Torso, this.LeftArm, this.RightArm, this.LeftLeg, this.RightLeg));
   }

   public void defaultModelProperties() {
      this.Hat.visible = true;
      this.Jacket.visible = true;
      this.LeftPants.visible = true;
      this.RightPants.visible = true;
      this.LeftSleeve.visible = true;
      this.RightSleeve.visible = true;
   }

   public void setModelProperties(AbstractClientPlayer player) {
      this.Hat.visible = player.isModelPartShown(PlayerModelPart.HAT);
      this.Jacket.visible = player.isModelPartShown(PlayerModelPart.JACKET);
      this.LeftPants.visible = player.isModelPartShown(PlayerModelPart.LEFT_PANTS_LEG);
      this.RightPants.visible = player.isModelPartShown(PlayerModelPart.RIGHT_PANTS_LEG);
      this.LeftSleeve.visible = player.isModelPartShown(PlayerModelPart.LEFT_SLEEVE);
      this.RightSleeve.visible = player.isModelPartShown(PlayerModelPart.RIGHT_SLEEVE);
   }

   public static LayerDefinition createBodyLayer(boolean slim) {
      float armWidth = slim ? 3.0F : 4.0F;
      float rightArmOffset = slim ? 1.0F : 0.0F;
      CubeDeformation hatDeformation = new CubeDeformation(0.5F);
      CubeDeformation clothingDeformation = new CubeDeformation(0.25F);
      MeshDefinition meshdefinition = new MeshDefinition();
      PartDefinition partdefinition = meshdefinition.getRoot();
      PartDefinition RightLeg = partdefinition.addOrReplaceChild(
         "RightLeg",
         CubeListBuilder.create().texOffs(0, 16).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F, CubeDeformation.NONE),
         PartPose.offset(-2.0F, 12.0F, 0.0F)
      );
      PartDefinition RightPants = RightLeg.addOrReplaceChild(
         "RightPants",
         CubeListBuilder.create().texOffs(0, 32).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F, clothingDeformation),
         PartPose.offset(0.0F, 0.0F, 0.0F)
      );
      PartDefinition LeftLeg = partdefinition.addOrReplaceChild(
         "LeftLeg",
         CubeListBuilder.create().texOffs(16, 48).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F, CubeDeformation.NONE),
         PartPose.offset(2.0F, 12.0F, 0.0F)
      );
      PartDefinition LeftPants = LeftLeg.addOrReplaceChild(
         "LeftPants",
         CubeListBuilder.create().texOffs(0, 48).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F, clothingDeformation),
         PartPose.offset(0.0F, 0.0F, 0.0F)
      );
      PartDefinition Head = partdefinition.addOrReplaceChild(
         "Head",
         CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F, CubeDeformation.NONE),
         PartPose.offset(0.0F, 0.0F, 0.0F)
      );
      PartDefinition Hat = Head.addOrReplaceChild(
         "Hat",
         CubeListBuilder.create().texOffs(32, 0).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F, hatDeformation),
         PartPose.offset(0.0F, 0.0F, 0.0F)
      );
      PartDefinition Torso = partdefinition.addOrReplaceChild(
         "Torso",
         CubeListBuilder.create().texOffs(16, 16).addBox(-4.0F, 0.0F, -2.0F, 8.0F, 12.0F, 4.0F, CubeDeformation.NONE),
         PartPose.offset(0.0F, 0.0F, 0.0F)
      );
      PartDefinition Jacket = Torso.addOrReplaceChild(
         "Jacket",
         CubeListBuilder.create().texOffs(16, 32).addBox(-4.0F, 0.0F, -2.0F, 8.0F, 12.0F, 4.0F, clothingDeformation),
         PartPose.offset(0.0F, 0.0F, 0.0F)
      );
      PartDefinition RightArm = partdefinition.addOrReplaceChild(
         "RightArm",
         CubeListBuilder.create().texOffs(40, 16).addBox(-3.0F + rightArmOffset, -2.0F, -2.0F, armWidth, 12.0F, 4.0F, CubeDeformation.NONE),
         PartPose.offset(-5.0F, 2.0F, 0.0F)
      );
      PartDefinition RightSleeve = RightArm.addOrReplaceChild(
         "RightSleeve",
         CubeListBuilder.create().texOffs(40, 32).addBox(-3.0F + rightArmOffset, -2.0F, -2.0F, armWidth, 12.0F, 4.0F, clothingDeformation),
         PartPose.offset(0.0F, 0.0F, 0.0F)
      );
      PartDefinition LeftArm = partdefinition.addOrReplaceChild(
         "LeftArm",
         CubeListBuilder.create().texOffs(32, 48).addBox(-1.0F, -2.0F, -2.0F, armWidth, 12.0F, 4.0F, CubeDeformation.NONE),
         PartPose.offset(5.0F, 2.0F, 0.0F)
      );
      PartDefinition LeftSleeve = LeftArm.addOrReplaceChild(
         "LeftSleeve",
         CubeListBuilder.create().texOffs(48, 48).addBox(-1.0F, -2.0F, -2.0F, armWidth, 12.0F, 4.0F, clothingDeformation),
         PartPose.offset(0.0F, 0.0F, 0.0F)
      );
      return LayerDefinition.create(meshdefinition, 64, 64);
   }

   @Override
   public ModelPart getArm(HumanoidArm arm) {
      return arm == HumanoidArm.LEFT ? this.LeftArm : this.RightArm;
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

   public HumanoidAnimator<LatexHuman, LatexHumanModel> getAnimator(LatexHuman entity) {
      return this.animator;
   }
}

package net.ltxprogrammer.changed.client.renderer.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.List;
import net.ltxprogrammer.changed.Changed;
import net.ltxprogrammer.changed.client.animations.Limb;
import net.ltxprogrammer.changed.client.renderer.animate.AnimatorPresets;
import net.ltxprogrammer.changed.client.renderer.animate.HumanoidAnimator;
import net.ltxprogrammer.changed.client.tfanimations.HelperModel;
import net.ltxprogrammer.changed.client.tfanimations.TransfurHelper;
import net.ltxprogrammer.changed.entity.beast.LatexSnake;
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
public class LatexSnakeModel extends AdvancedHumanoidModel<LatexSnake> implements LeglessModel {
   public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(Changed.modResource("latex_snake"), "main");
   private final ModelPart RightArm;
   private final ModelPart LeftArm;
   private final ModelPart Head;
   private final ModelPart Torso;
   private final ModelPart Abdomen;
   private final ModelPart LowerAbdomen;
   private final ModelPart Tail;
   private final HumanoidAnimator<LatexSnake, LatexSnakeModel> animator;

   public LatexSnakeModel(ModelPart root) {
      super(root);
      this.Head = root.getChild("Head");
      this.Torso = root.getChild("Torso");
      this.Abdomen = root.getChild("Abdomen");
      this.LowerAbdomen = this.Abdomen.getChild("LowerAbdomen");
      this.Tail = this.LowerAbdomen.getChild("Tail");
      this.RightArm = root.getChild("RightArm");
      this.LeftArm = root.getChild("LeftArm");
      ModelPart TailPrimary = this.Tail.getChild("TailPrimary");
      ModelPart TailSecondary = TailPrimary.getChild("TailSecondary");
      ModelPart TailTertiary = TailSecondary.getChild("TailTertiary");
      ModelPart TailQuaternary = TailTertiary.getChild("TailQuaternary");
      ModelPart TailQuintary = TailQuaternary.getChild("TailQuintary");
      this.animator = HumanoidAnimator.<LatexSnake, LatexSnakeModel>of(this)
         .hipOffset(-1.5F)
         .torsoLength(9.0F)
         .legLength(9.5F)
         .addPreset(
            AnimatorPresets.snakeLike(
               this.Head,
               this.Torso,
               this.LeftArm,
               this.RightArm,
               this.Abdomen,
               this.LowerAbdomen,
               this.Tail,
               List.of(TailPrimary, TailSecondary, TailTertiary, TailQuaternary, TailQuintary)
            )
         );
   }

   public static LayerDefinition createBodyLayer() {
      MeshDefinition meshdefinition = new MeshDefinition();
      PartDefinition partdefinition = meshdefinition.getRoot();
      PartDefinition Head = partdefinition.addOrReplaceChild(
         "Head",
         CubeListBuilder.create()
            .texOffs(0, 0)
            .addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F, CubeDeformation.NONE)
            .texOffs(48, 0)
            .addBox(-2.0F, -3.0F, -5.5F, 4.0F, 2.0F, 2.0F, CubeDeformation.NONE)
            .texOffs(48, 4)
            .addBox(-1.5F, -1.0F, -5.0F, 3.0F, 1.0F, 1.0F, CubeDeformation.NONE),
         PartPose.offset(0.0F, -0.5F, 0.0F)
      );
      PartDefinition Torso = partdefinition.addOrReplaceChild(
         "Torso",
         CubeListBuilder.create().texOffs(0, 16).addBox(-4.0F, 0.0F, -2.0F, 8.0F, 9.0F, 4.0F, CubeDeformation.NONE),
         PartPose.offset(0.0F, -0.5F, 0.0F)
      );
      PartDefinition RightArm = partdefinition.addOrReplaceChild(
         "RightArm",
         CubeListBuilder.create().texOffs(32, 0).addBox(-3.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F, CubeDeformation.NONE),
         PartPose.offset(-5.0F, 1.5F, 0.0F)
      );
      PartDefinition LeftArm = partdefinition.addOrReplaceChild(
         "LeftArm",
         CubeListBuilder.create().texOffs(0, 29).addBox(-1.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F, CubeDeformation.NONE),
         PartPose.offset(5.0F, 1.5F, 0.0F)
      );
      PartDefinition Abdomen = partdefinition.addOrReplaceChild(
         "Abdomen",
         CubeListBuilder.create().texOffs(16, 36).addBox(-4.0F, 0.5F, -2.0F, 8.0F, 4.0F, 4.0F, new CubeDeformation(0.15F)),
         PartPose.offset(0.0F, 8.0F, 0.0F)
      );
      PartDefinition LowerAbdomen = Abdomen.addOrReplaceChild(
         "LowerAbdomen",
         CubeListBuilder.create().texOffs(24, 16).addBox(-4.0F, 0.75F, -2.5F, 8.0F, 6.0F, 4.0F, new CubeDeformation(0.35F)),
         PartPose.offset(0.0F, 2.75F, 0.5F)
      );
      PartDefinition Tail = LowerAbdomen.addOrReplaceChild(
         "Tail",
         CubeListBuilder.create().texOffs(24, 26).addBox(-4.0F, 0.25F, -3.0F, 8.0F, 6.0F, 4.0F, new CubeDeformation(0.25F)),
         PartPose.offset(0.0F, 5.5F, 0.5F)
      );
      PartDefinition TailPrimary = Tail.addOrReplaceChild(
         "TailPrimary",
         CubeListBuilder.create().texOffs(40, 36).addBox(-3.5F, 0.25F, -3.0F, 7.0F, 5.0F, 4.0F, new CubeDeformation(0.15F)),
         PartPose.offset(0.0F, 6.0F, 0.0F)
      );
      PartDefinition TailSecondary = TailPrimary.addOrReplaceChild(
         "TailSecondary",
         CubeListBuilder.create().texOffs(16, 44).addBox(-3.0F, 0.25F, -3.0F, 6.0F, 5.0F, 4.0F, CubeDeformation.NONE),
         PartPose.offset(0.0F, 5.0F, 0.0F)
      );
      PartDefinition TailTertiary = TailSecondary.addOrReplaceChild(
         "TailTertiary",
         CubeListBuilder.create().texOffs(0, 45).addBox(-2.0F, 0.25F, -2.5F, 4.0F, 5.0F, 3.0F, new CubeDeformation(0.25F)),
         PartPose.offset(0.0F, 5.0F, 0.0F)
      );
      PartDefinition TailQuaternary = TailTertiary.addOrReplaceChild(
         "TailQuaternary",
         CubeListBuilder.create().texOffs(36, 45).addBox(-1.5F, -0.05F, -2.5F, 3.0F, 5.0F, 3.0F, CubeDeformation.NONE),
         PartPose.offset(0.0F, 5.3F, 0.0F)
      );
      PartDefinition TailQuintary = TailQuaternary.addOrReplaceChild("TailQuintary", CubeListBuilder.create(), PartPose.offset(0.0F, 4.5F, 0.0F));
      PartDefinition Base_r1 = TailQuintary.addOrReplaceChild(
         "Base_r1",
         CubeListBuilder.create().texOffs(16, 29).addBox(2.0F, 1.5F, 0.0F, 2.0F, 4.0F, 2.0F, CubeDeformation.NONE),
         PartPose.offsetAndRotation(-3.0F, -1.05F, -2.0F, 0.0F, 0.0F, 0.0F)
      );
      return LayerDefinition.create(meshdefinition, 96, 96);
   }

   @Override
   public ModelPart getArm(HumanoidArm p_102852_) {
      return p_102852_ == HumanoidArm.LEFT ? this.LeftArm : this.RightArm;
   }

   @Override
   public ModelPart getLeg(HumanoidArm p_102852_) {
      return null;
   }

   @Override
   public ModelPart getAbdomen() {
      return this.Abdomen;
   }

   @Override
   public HelperModel getTransfurHelperModel(Limb limb) {
      return limb == Limb.ABDOMEN ? TransfurHelper.getLegless() : super.getTransfurHelperModel(limb);
   }

   public ModelPart getHead() {
      return this.Head;
   }

   @Override
   public ModelPart getTorso() {
      return this.Torso;
   }

   public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer, int packedLight, int packedOverlay, int color) {
      this.Abdomen.render(poseStack, buffer, packedLight, packedOverlay);
      this.Head.render(poseStack, buffer, packedLight, packedOverlay);
      this.Torso.render(poseStack, buffer, packedLight, packedOverlay);
      this.RightArm.render(poseStack, buffer, packedLight, packedOverlay);
      this.LeftArm.render(poseStack, buffer, packedLight, packedOverlay);
   }

   public HumanoidAnimator<LatexSnake, LatexSnakeModel> getAnimator(LatexSnake entity) {
      return this.animator;
   }

   public boolean shouldModelSit(LatexSnake entity) {
      return super.shouldModelSit(entity) || LeglessModel.shouldLeglessSit(entity);
   }
}

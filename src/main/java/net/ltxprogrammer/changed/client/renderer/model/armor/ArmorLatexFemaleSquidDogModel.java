package net.ltxprogrammer.changed.client.renderer.model.armor;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.List;
import net.ltxprogrammer.changed.Changed;
import net.ltxprogrammer.changed.client.animations.Limb;
import net.ltxprogrammer.changed.client.renderer.animate.AnimatorPresets;
import net.ltxprogrammer.changed.client.renderer.animate.HumanoidAnimator;
import net.ltxprogrammer.changed.client.renderer.model.DoubleArmedModel;
import net.ltxprogrammer.changed.client.tfanimations.HelperModel;
import net.ltxprogrammer.changed.client.tfanimations.TransfurHelper;
import net.ltxprogrammer.changed.entity.ChangedEntity;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

public class ArmorLatexFemaleSquidDogModel<T extends ChangedEntity>
   extends LatexHumanoidArmorModel<T, ArmorLatexFemaleSquidDogModel<T>>
   implements DoubleArmedModel<T> {
   public static final ArmorModelSet<ChangedEntity, ArmorLatexFemaleSquidDogModel<ChangedEntity>> MODEL_SET = ArmorModelSet.of(
      Changed.modResource("armor_latex_squid_dog_female_unified"), ArmorLatexFemaleSquidDogModel::createArmorLayer, ArmorLatexFemaleSquidDogModel::new
   );
   private final ModelPart Head;
   private final ModelPart Torso;
   private final ModelPart LeftLeg;
   private final ModelPart RightLeg;
   private final ModelPart LeftArm;
   private final ModelPart RightArm;
   private final ModelPart LeftArm2;
   private final ModelPart RightArm2;
   private final HumanoidAnimator<T, ArmorLatexFemaleSquidDogModel<T>> animator;

   public ArmorLatexFemaleSquidDogModel(ModelPart modelPart, ArmorModel model) {
      super(modelPart, model);
      this.Head = modelPart.getChild("Head");
      this.Torso = modelPart.getChild("Torso");
      this.LeftLeg = modelPart.getChild("LeftLeg");
      this.RightLeg = modelPart.getChild("RightLeg");
      this.LeftArm = modelPart.getChild("LeftArm");
      this.RightArm = modelPart.getChild("RightArm");
      this.LeftArm2 = modelPart.getChild("LeftArm2");
      this.RightArm2 = modelPart.getChild("RightArm2");
      ModelPart leftLowerLeg = this.LeftLeg.getChild("LeftLowerLeg");
      ModelPart leftFoot = leftLowerLeg.getChild("LeftFoot");
      ModelPart rightLowerLeg = this.RightLeg.getChild("RightLowerLeg");
      ModelPart rightFoot = rightLowerLeg.getChild("RightFoot");
      List<ModelPart> upperRightTentacle = List.of(this.Torso.getChild("RightUpperTentacle"));
      List<ModelPart> upperLeftTentacle = List.of(this.Torso.getChild("LeftUpperTentacle"));
      List<ModelPart> lowerRightTentacle = List.of(this.Torso.getChild("RightLowerTentacle"));
      List<ModelPart> lowerLeftTentacle = List.of(this.Torso.getChild("LeftLowerTentacle"));
      this.animator = HumanoidAnimator.<T, ArmorLatexFemaleSquidDogModel<T>>of(this)
         .hipOffset(-1.5F)
         .legLength(13.0F)
         .addPreset(
            AnimatorPresets.squidDogLikeArmor(
               this.Head,
               this.Torso,
               this.LeftArm2,
               this.RightArm2,
               this.LeftArm,
               this.RightArm,
               upperLeftTentacle,
               upperRightTentacle,
               lowerLeftTentacle,
               lowerRightTentacle,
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
      this.animator.torsoWidth = 5.2F;
   }

   public static LayerDefinition createArmorLayer(ArmorModel layer) {
      MeshDefinition meshdefinition = new MeshDefinition();
      PartDefinition partdefinition = meshdefinition.getRoot();
      ArmorLatexMaleSquidDogModel.addUnifiedSquogLegs(partdefinition, layer);
      PartDefinition Head = partdefinition.addOrReplaceChild(
         "Head",
         CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F, layer.dualDeformation),
         PartPose.offset(0.0F, -2.2F, 0.0F)
      );
      PartDefinition Torso = partdefinition.addOrReplaceChild(
         "Torso",
         CubeListBuilder.create().texOffs(16, 16).addBox(-4.0F, 0.1F, -2.2F, 8.0F, 12.0F, 4.0F, layer.dualDeformation.extend(0.1F)),
         PartPose.offset(0.0F, -2.2F, 0.0F)
      );
      addBreastplate(Torso, layer, 0.5F, -0.2F, 0.2F);
      PartDefinition RightUpperTentacle = Torso.addOrReplaceChild("RightUpperTentacle", CubeListBuilder.create(), PartPose.offset(-2.5F, 2.7F, 1.0F));
      PartDefinition TentaclePart_r1 = RightUpperTentacle.addOrReplaceChild(
         "TentaclePart_r1",
         CubeListBuilder.create()
            .texOffs(20, 23)
            .mirror()
            .addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 4.0F, layer.deformation.extend(-0.5F))
            .mirror(false),
         PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.192F, -0.4363F, -0.0524F)
      );
      PartDefinition RightLowerTentacle = Torso.addOrReplaceChild("RightLowerTentacle", CubeListBuilder.create(), PartPose.offset(-2.5F, 6.7F, 1.0F));
      PartDefinition TentaclePart_r2 = RightLowerTentacle.addOrReplaceChild(
         "TentaclePart_r2",
         CubeListBuilder.create()
            .texOffs(20, 23)
            .mirror()
            .addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 4.0F, layer.deformation.extend(-0.5F))
            .mirror(false),
         PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.192F, -0.4276F, 0.0524F)
      );
      PartDefinition LeftUpperTentacle = Torso.addOrReplaceChild("LeftUpperTentacle", CubeListBuilder.create(), PartPose.offset(2.5F, 2.7F, 1.0F));
      PartDefinition TentaclePart_r3 = LeftUpperTentacle.addOrReplaceChild(
         "TentaclePart_r3",
         CubeListBuilder.create().texOffs(20, 23).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 4.0F, layer.deformation.extend(-0.5F)),
         PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.192F, 0.4363F, 0.0524F)
      );
      PartDefinition LeftLowerTentacle = Torso.addOrReplaceChild("LeftLowerTentacle", CubeListBuilder.create(), PartPose.offset(2.5F, 6.7F, 1.0F));
      PartDefinition TentaclePart_r4 = LeftLowerTentacle.addOrReplaceChild(
         "TentaclePart_r4",
         CubeListBuilder.create().texOffs(20, 23).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 4.0F, layer.deformation.extend(-0.5F)),
         PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.192F, 0.4276F, -0.0524F)
      );
      PartDefinition RightArm = partdefinition.addOrReplaceChild(
         "RightArm",
         CubeListBuilder.create().texOffs(40, 16).addBox(-3.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F, layer.dualDeformation.extend(0.1F)),
         PartPose.offset(-5.2F, 3.9F, -0.2F)
      );
      PartDefinition RightArm2 = partdefinition.addOrReplaceChild(
         "RightArm2",
         CubeListBuilder.create().texOffs(40, 16).addBox(-3.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F, layer.dualDeformation.extend(0.1F)),
         PartPose.offset(-5.2F, -0.1F, -0.2F)
      );
      PartDefinition LeftArm = partdefinition.addOrReplaceChild(
         "LeftArm",
         CubeListBuilder.create()
            .texOffs(40, 16)
            .mirror()
            .addBox(-0.8F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F, layer.dualDeformation.extend(0.1F))
            .mirror(false),
         PartPose.offset(5.0F, 3.9F, -0.2F)
      );
      PartDefinition LeftArm2 = partdefinition.addOrReplaceChild(
         "LeftArm2",
         CubeListBuilder.create()
            .texOffs(40, 16)
            .mirror()
            .addBox(-0.8F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F, layer.dualDeformation.extend(0.1F))
            .mirror(false),
         PartPose.offset(5.0F, -0.1F, -0.2F)
      );
      return LayerDefinition.create(meshdefinition, 64, 32);
   }

   @Override
   public void prepareVisibility(EquipmentSlot armorSlot, ItemStack item) {
      super.prepareVisibility(armorSlot, item);
      if (armorSlot == EquipmentSlot.LEGS) {
         prepareUnifiedLegsForArmor(item, this.LeftLeg, this.RightLeg);
      }
   }

   @Override
   public void renderForSlot(
      T entity,
      RenderLayerParent<? super T, ?> parent,
      ItemStack stack,
      EquipmentSlot slot,
      PoseStack poseStack,
      VertexConsumer buffer,
      int packedLight,
      int packedOverlay,
      float red,
      float green,
      float blue,
      float alpha
   ) {
      poseStack.pushPose();
      this.scaleForSlot(parent, slot, poseStack);
      switch (slot) {
         case HEAD:
            this.Head.render(poseStack, buffer, packedLight, packedOverlay, net.minecraft.util.FastColor.ARGB32.colorFromFloat(alpha, red, green, blue));
            break;
         case CHEST:
            this.Torso.render(poseStack, buffer, packedLight, packedOverlay, net.minecraft.util.FastColor.ARGB32.colorFromFloat(alpha, red, green, blue));
            this.LeftArm.render(poseStack, buffer, packedLight, packedOverlay, net.minecraft.util.FastColor.ARGB32.colorFromFloat(alpha, red, green, blue));
            this.RightArm.render(poseStack, buffer, packedLight, packedOverlay, net.minecraft.util.FastColor.ARGB32.colorFromFloat(alpha, red, green, blue));
            this.LeftArm2.render(poseStack, buffer, packedLight, packedOverlay, net.minecraft.util.FastColor.ARGB32.colorFromFloat(alpha, red, green, blue));
            this.RightArm2.render(poseStack, buffer, packedLight, packedOverlay, net.minecraft.util.FastColor.ARGB32.colorFromFloat(alpha, red, green, blue));
            break;
         case LEGS:
            this.Torso.render(poseStack, buffer, packedLight, packedOverlay, net.minecraft.util.FastColor.ARGB32.colorFromFloat(alpha, red, green, blue));
            this.LeftLeg.render(poseStack, buffer, packedLight, packedOverlay, net.minecraft.util.FastColor.ARGB32.colorFromFloat(alpha, red, green, blue));
            this.RightLeg.render(poseStack, buffer, packedLight, packedOverlay, net.minecraft.util.FastColor.ARGB32.colorFromFloat(alpha, red, green, blue));
            break;
         case FEET:
            this.LeftLeg.render(poseStack, buffer, packedLight, packedOverlay, net.minecraft.util.FastColor.ARGB32.colorFromFloat(alpha, red, green, blue));
            this.RightLeg.render(poseStack, buffer, packedLight, packedOverlay, net.minecraft.util.FastColor.ARGB32.colorFromFloat(alpha, red, green, blue));
      }

      poseStack.popPose();
   }

   @Nullable
   @Override
   public HelperModel getTransfurHelperModel(Limb limb) {
      return limb == Limb.TORSO ? TransfurHelper.getFeminineTorso(this.armorModel) : super.getTransfurHelperModel(limb);
   }

   @Override
   public HumanoidAnimator<T, ArmorLatexFemaleSquidDogModel<T>> getAnimator(T entity) {
      return this.animator;
   }

   @Override
   public ModelPart getArm(HumanoidArm arm) {
      return arm == HumanoidArm.LEFT ? this.LeftArm2 : this.RightArm2;
   }

   @Override
   public ModelPart getLeg(HumanoidArm leg) {
      return leg == HumanoidArm.LEFT ? this.LeftLeg : this.RightLeg;
   }

   public ModelPart getHead() {
      return this.Head;
   }

   @Override
   public ModelPart getTorso() {
      return this.Torso;
   }

   @Override
   public void translateToUpperHand(ChangedEntity entity, HumanoidArm arm, PoseStack poseStack) {
   }

   @Override
   public void translateToLowerHand(ChangedEntity entity, HumanoidArm arm, PoseStack poseStack) {
   }

   @Override
   public ModelPart getOtherArm(HumanoidArm arm) {
      return arm == HumanoidArm.LEFT ? this.LeftArm : this.RightArm;
   }
}

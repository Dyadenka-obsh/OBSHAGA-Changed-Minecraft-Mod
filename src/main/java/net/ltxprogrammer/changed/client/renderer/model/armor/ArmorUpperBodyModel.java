package net.ltxprogrammer.changed.client.renderer.model.armor;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.List;
import java.util.Map;
import net.ltxprogrammer.changed.Changed;
import net.ltxprogrammer.changed.client.renderer.animate.AnimatorPresets;
import net.ltxprogrammer.changed.client.renderer.animate.HumanoidAnimator;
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

public class ArmorUpperBodyModel<T extends ChangedEntity> extends LatexHumanoidArmorModel<T, ArmorUpperBodyModel<T>> {
   public static final ArmorModelSet<ChangedEntity, ArmorUpperBodyModel<ChangedEntity>> MODEL_SET = ArmorModelSet.of(
      Changed.modResource("armor_upper_body"), ArmorUpperBodyModel::createArmorLayer, ArmorUpperBodyModel::new
   );
   public static final ModelPart EMPTY_PART = new ModelPart(List.of(), Map.of());
   private final ModelPart Head;
   private final ModelPart Torso;
   private final ModelPart LeftArm;
   private final ModelPart RightArm;
   private final HumanoidAnimator<T, ArmorUpperBodyModel<T>> animator;

   public ArmorUpperBodyModel(ModelPart modelPart, ArmorModel model) {
      super(modelPart, model);
      this.Head = modelPart.getChild("Head");
      this.Torso = modelPart.getChild("Torso");
      this.LeftArm = modelPart.getChild("LeftArm");
      this.RightArm = modelPart.getChild("RightArm");
      this.animator = HumanoidAnimator.<T, ArmorUpperBodyModel<T>>of(this)
         .addPreset(AnimatorPresets.upperBody(this.Head, this.Torso, this.LeftArm, this.RightArm))
         .addPreset(AnimatorPresets.aquaticUpperBody(this.Head, this.LeftArm, this.RightArm));
   }

   public static LayerDefinition createArmorLayer(ArmorModel layer) {
      MeshDefinition meshdefinition = new MeshDefinition();
      PartDefinition partdefinition = meshdefinition.getRoot();
      PartDefinition Head = partdefinition.addOrReplaceChild(
         "Head",
         CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F, -7.5F, -4.0F, 8.0F, 8.0F, 8.0F, layer.dualDeformation),
         PartPose.offset(0.0F, 25.0F, 0.0F)
      );
      PartDefinition Torso = partdefinition.addOrReplaceChild(
         "Torso",
         CubeListBuilder.create().texOffs(16, 16).addBox(-4.0F, 0.5F, -2.0F, 8.0F, 12.0F, 4.0F, layer.dualDeformation.extend(0.2F)),
         PartPose.offset(0.0F, 24.0F, 0.0F)
      );
      PartDefinition RightArm = partdefinition.addOrReplaceChild("RightArm", CubeListBuilder.create(), PartPose.offset(0.0F, 25.0F, 0.0F));
      PartDefinition RightArm_r1 = RightArm.addOrReplaceChild(
         "RightArm_r1",
         CubeListBuilder.create().texOffs(40, 16).addBox(1.0F, 22.5F, -2.0F, 4.0F, 12.0F, 4.0F, layer.dualDeformation),
         PartPose.offsetAndRotation(-4.0F, -24.0F, 0.0F, 0.0F, 0.0F, 0.0F)
      );
      PartDefinition LeftArm = partdefinition.addOrReplaceChild("LeftArm", CubeListBuilder.create(), PartPose.offset(0.0F, 25.0F, 0.0F));
      PartDefinition LeftArm_r1 = LeftArm.addOrReplaceChild(
         "LeftArm_r1",
         CubeListBuilder.create().texOffs(40, 16).mirror().addBox(-5.0F, 22.5F, -2.0F, 4.0F, 12.0F, 4.0F, layer.dualDeformation).mirror(false),
         PartPose.offsetAndRotation(4.0F, -24.0F, 0.0F, 0.0F, 0.0F, 0.0F)
      );
      return LayerDefinition.create(meshdefinition, 64, 32);
   }

   @Override
   public HumanoidAnimator<T, ArmorUpperBodyModel<T>> getAnimator(T entity) {
      return this.animator;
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
      }

      poseStack.popPose();
   }

   @Override
   public ModelPart getArm(HumanoidArm arm) {
      return arm == HumanoidArm.LEFT ? this.LeftArm : this.RightArm;
   }

   @Override
   public ModelPart getLeg(HumanoidArm leg) {
      return null;
   }

   public ModelPart getHead() {
      return this.Head;
   }

   @Override
   public ModelPart getTorso() {
      return this.Torso;
   }
}

package net.ltxprogrammer.changed.client.renderer.model.armor;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.List;
import net.ltxprogrammer.changed.client.renderer.animate.AnimatorPresets;
import net.ltxprogrammer.changed.client.renderer.animate.HumanoidAnimator;
import net.ltxprogrammer.changed.entity.ChangedEntity;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemStack;

public class ArmorLatexOrcaModel<T extends ChangedEntity> extends LatexHumanoidArmorModel<T, ArmorLatexOrcaModel<T>> {
   public static final ArmorModelSet<ChangedEntity, ArmorLatexOrcaModel<ChangedEntity>> MODEL_SET = ArmorModelSet.castOf(
      ArmorLatexMaleSharkModel.MODEL_SET, ArmorLatexOrcaModel::new
   );
   private final ModelPart Head;
   private final ModelPart Torso;
   private final ModelPart LeftLeg;
   private final ModelPart RightLeg;
   private final ModelPart LeftArm;
   private final ModelPart RightArm;
   private final ModelPart Tail;
   private final HumanoidAnimator<T, ArmorLatexOrcaModel<T>> animator;

   public ArmorLatexOrcaModel(ModelPart modelPart, ArmorModel model) {
      super(modelPart, model);
      this.Head = modelPart.getChild("Head");
      this.Torso = modelPart.getChild("Torso");
      this.LeftLeg = modelPart.getChild("LeftLeg");
      this.RightLeg = modelPart.getChild("RightLeg");
      this.LeftArm = modelPart.getChild("LeftArm");
      this.RightArm = modelPart.getChild("RightArm");
      this.Tail = this.Torso.getChild("Tail");
      ModelPart tailPrimary = this.Tail.getChild("TailPrimary");
      ModelPart tailSecondary = tailPrimary.getChild("TailSecondary");
      ModelPart leftLowerLeg = this.LeftLeg.getChild("LeftLowerLeg");
      ModelPart leftFoot = leftLowerLeg.getChild("LeftFoot");
      ModelPart rightLowerLeg = this.RightLeg.getChild("RightLowerLeg");
      ModelPart rightFoot = rightLowerLeg.getChild("RightFoot");
      this.animator = HumanoidAnimator.<T, ArmorLatexOrcaModel<T>>of(this)
         .hipOffset(-1.5F)
         .addPreset(
            AnimatorPresets.orcaLike(
               this.Head,
               this.Torso,
               this.LeftArm,
               this.RightArm,
               this.Tail,
               List.of(tailPrimary, tailSecondary),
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
   public void prepareVisibility(EquipmentSlot armorSlot, ItemStack item) {
      super.prepareVisibility(armorSlot, item);
      if (armorSlot == EquipmentSlot.LEGS) {
         prepareUnifiedLegsForArmor(item, this.LeftLeg, this.RightLeg, this.Tail);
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

   @Override
   public HumanoidAnimator<T, ArmorLatexOrcaModel<T>> getAnimator(T entity) {
      return this.animator;
   }

   @Override
   public ModelPart getArm(HumanoidArm arm) {
      return arm == HumanoidArm.LEFT ? this.LeftArm : this.RightArm;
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
}

package net.ltxprogrammer.changed.client.renderer.model.armor;

import net.minecraft.client.model.geom.LayerDefinitions;
import net.minecraft.client.model.geom.builders.CubeDeformation;

public enum ArmorModel {
   ARMOR_OUTER(
      "armor_outer",
      ArmorModel.ArmorModelType.ARMOR,
      LayerDefinitions.OUTER_ARMOR_DEFORMATION,
      LayerDefinitions.INNER_ARMOR_DEFORMATION,
      new CubeDeformation(0.95F),
      LatexHumanoidArmorModel.HIDDEN_CUBE,
      LatexHumanoidArmorModel.HIDDEN_CUBE,
      LayerDefinitions.OUTER_ARMOR_DEFORMATION
   ),
   ARMOR_INNER(
      "armor_inner",
      ArmorModel.ArmorModelType.ARMOR,
      LatexHumanoidArmorModel.HIDDEN_CUBE,
      LayerDefinitions.OUTER_ARMOR_DEFORMATION,
      LatexHumanoidArmorModel.HIDDEN_CUBE,
      LayerDefinitions.INNER_ARMOR_DEFORMATION,
      new CubeDeformation(0.45F),
      LayerDefinitions.INNER_ARMOR_DEFORMATION
   ),
   CLOTHING_OUTER(
      "clothing_outer",
      ArmorModel.ArmorModelType.CLOTHING,
      ARMOR_OUTER.deformation.extend(-0.75F),
      ARMOR_OUTER.inverseDeformation.extend(-0.66F),
      ARMOR_OUTER.slightDeformation.extend(-0.66F),
      ARMOR_OUTER.altDeformation.extend(-0.66F),
      ARMOR_OUTER.slightAltDeformation.extend(-0.66F),
      ARMOR_OUTER.dualDeformation.extend(-0.66F)
   ),
   CLOTHING_MIDDLE(
      "clothing_middle",
      ArmorModel.ArmorModelType.CLOTHING,
      ARMOR_INNER.deformation.extend(-0.2F),
      ARMOR_INNER.inverseDeformation.extend(-0.15F),
      ARMOR_INNER.slightDeformation.extend(-0.15F),
      ARMOR_INNER.altDeformation.extend(-0.15F),
      ARMOR_INNER.slightAltDeformation.extend(-0.15F),
      ARMOR_INNER.dualDeformation.extend(-0.15F)
   ),
   CLOTHING_INNER(
      "clothing_inner",
      ArmorModel.ArmorModelType.CLOTHING,
      ARMOR_INNER.deformation.extend(-0.25F),
      ARMOR_INNER.inverseDeformation.extend(-0.2F),
      ARMOR_INNER.slightDeformation.extend(-0.2F),
      ARMOR_INNER.altDeformation.extend(-0.2F),
      ARMOR_INNER.slightAltDeformation.extend(-0.2F),
      ARMOR_INNER.dualDeformation.extend(-0.2F)
   );

   public final String identifier;
   public final ArmorModel.ArmorModelType modelType;
   public final CubeDeformation deformation;
   public final CubeDeformation inverseDeformation;
   public final CubeDeformation slightDeformation;
   public final CubeDeformation altDeformation;
   public final CubeDeformation slightAltDeformation;
   public final CubeDeformation dualDeformation;

   private ArmorModel(
      String identifier,
      ArmorModel.ArmorModelType modelType,
      CubeDeformation deformation,
      CubeDeformation inverseDeformation,
      CubeDeformation slightDeformation,
      CubeDeformation altDeformation,
      CubeDeformation slightAltDeformation,
      CubeDeformation dualDeformation
   ) {
      this.identifier = identifier;
      this.modelType = modelType;
      this.deformation = deformation;
      this.inverseDeformation = inverseDeformation;
      this.slightDeformation = slightDeformation;
      this.altDeformation = altDeformation;
      this.slightAltDeformation = slightAltDeformation;
      this.dualDeformation = dualDeformation;
   }

   public boolean isArmor() {
      return this.modelType == ArmorModel.ArmorModelType.ARMOR;
   }

   public boolean isClothing() {
      return this.modelType == ArmorModel.ArmorModelType.CLOTHING;
   }

   public static enum ArmorModelType {
      ARMOR,
      CLOTHING;
   }
}

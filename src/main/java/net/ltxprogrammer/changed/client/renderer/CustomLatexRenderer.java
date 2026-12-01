package net.ltxprogrammer.changed.client.renderer;

import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.Predicate;
import java.util.stream.Stream;
import net.ltxprogrammer.changed.Changed;
import net.ltxprogrammer.changed.client.renderer.layers.CustomEyesLayer;
import net.ltxprogrammer.changed.client.renderer.layers.GasMaskLayer;
import net.ltxprogrammer.changed.client.renderer.layers.LatexParticlesLayer;
import net.ltxprogrammer.changed.client.renderer.layers.TaurChestPackLayer;
import net.ltxprogrammer.changed.client.renderer.layers.TransfurCapeLayer;
import net.ltxprogrammer.changed.client.renderer.model.AdvancedHumanoidModel;
import net.ltxprogrammer.changed.client.renderer.model.CustomLatexModel;
import net.ltxprogrammer.changed.client.renderer.model.armor.ArmorBuffMermaidSharkUpperBodyModel;
import net.ltxprogrammer.changed.client.renderer.model.armor.ArmorHeavyMermaidSharkUpperBodyModel;
import net.ltxprogrammer.changed.client.renderer.model.armor.ArmorLatexCentaurLowerModel;
import net.ltxprogrammer.changed.client.renderer.model.armor.ArmorLatexFemaleCatModel;
import net.ltxprogrammer.changed.client.renderer.model.armor.ArmorLatexFemaleDragonModel;
import net.ltxprogrammer.changed.client.renderer.model.armor.ArmorLatexFemaleSharkModel;
import net.ltxprogrammer.changed.client.renderer.model.armor.ArmorLatexFemaleTaurUpperModel;
import net.ltxprogrammer.changed.client.renderer.model.armor.ArmorLatexFemaleWolfModel;
import net.ltxprogrammer.changed.client.renderer.model.armor.ArmorLatexHeavyCatModel;
import net.ltxprogrammer.changed.client.renderer.model.armor.ArmorLatexHeavyDragonModel;
import net.ltxprogrammer.changed.client.renderer.model.armor.ArmorLatexHeavySharkModel;
import net.ltxprogrammer.changed.client.renderer.model.armor.ArmorLatexHeavyTaurUpperModel;
import net.ltxprogrammer.changed.client.renderer.model.armor.ArmorLatexHeavyWolfModel;
import net.ltxprogrammer.changed.client.renderer.model.armor.ArmorLatexMaleBuffCatModel;
import net.ltxprogrammer.changed.client.renderer.model.armor.ArmorLatexMaleBuffDragonModel;
import net.ltxprogrammer.changed.client.renderer.model.armor.ArmorLatexMaleBuffSharkModel;
import net.ltxprogrammer.changed.client.renderer.model.armor.ArmorLatexMaleBuffTaurUpperModel;
import net.ltxprogrammer.changed.client.renderer.model.armor.ArmorLatexMaleBuffWolfModel;
import net.ltxprogrammer.changed.client.renderer.model.armor.ArmorLatexMaleCatModel;
import net.ltxprogrammer.changed.client.renderer.model.armor.ArmorLatexMaleDragonModel;
import net.ltxprogrammer.changed.client.renderer.model.armor.ArmorLatexMaleSharkModel;
import net.ltxprogrammer.changed.client.renderer.model.armor.ArmorLatexMaleTaurUpperModel;
import net.ltxprogrammer.changed.client.renderer.model.armor.ArmorLatexMaleWolfModel;
import net.ltxprogrammer.changed.client.renderer.model.armor.ArmorMermaidSharkUpperBodyModel;
import net.ltxprogrammer.changed.client.renderer.model.armor.ArmorModel;
import net.ltxprogrammer.changed.client.renderer.model.armor.ArmorModelPicker;
import net.ltxprogrammer.changed.client.renderer.model.armor.ArmorSirenAbdomenModel;
import net.ltxprogrammer.changed.client.renderer.model.armor.ArmorSirenUpperBodyModel;
import net.ltxprogrammer.changed.client.renderer.model.armor.LatexHumanoidArmorModel;
import net.ltxprogrammer.changed.entity.ChangedEntity;
import net.ltxprogrammer.changed.entity.beast.CustomLatexEntity;
import net.ltxprogrammer.changed.item.AbdomenArmor;
import net.ltxprogrammer.changed.item.QuadrupedalArmor;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.client.renderer.entity.layers.SaddleLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlot.Type;

public class CustomLatexRenderer extends AdvancedHumanoidRenderer<CustomLatexEntity, CustomLatexModel> {
   public static final ResourceLocation DEFAULT_SKIN_LOCATION = Changed.modResource("textures/custom_latex.png");

   public CustomLatexRenderer(Context context) {
      super(
         context,
         new CustomLatexModel(context.bakeLayer(CustomLatexModel.LAYER_LOCATION)),
         new CustomLatexRenderer.CustomArmorPicker(context.getModelSet()),
         0.5F
      );
      this.addLayer(new LatexParticlesLayer<>(this, (CustomLatexModel)this.getModel()));
      this.addLayer(TransfurCapeLayer.normalCape(this, context.getModelSet()));
      this.addLayer(new CustomEyesLayer(this, context.getModelSet()));
      this.addLayer(new SaddleLayer(this, (CustomLatexModel)this.getModel(), Changed.modResource("textures/custom_latex_saddle.png")));
      this.addLayer(new TaurChestPackLayer(this, context.getModelSet()));
      this.addLayer(GasMaskLayer.forSnouted(this, context.getModelSet()));
   }

   public ResourceLocation getTextureLocation(CustomLatexEntity entity) {
      return DEFAULT_SKIN_LOCATION;
   }

   public static class CustomArmorPicker extends ArmorModelPicker<CustomLatexEntity, LatexHumanoidArmorModel<CustomLatexEntity, ?>> {
      private final Map<ArmorModel, ? extends LatexHumanoidArmorModel<ChangedEntity, ?>> bakedMaleCanine;
      private final Map<ArmorModel, ? extends LatexHumanoidArmorModel<ChangedEntity, ?>> bakedMaleFeline;
      private final Map<ArmorModel, ? extends LatexHumanoidArmorModel<ChangedEntity, ?>> bakedMaleShark;
      private final Map<ArmorModel, ? extends LatexHumanoidArmorModel<ChangedEntity, ?>> bakedMaleDragon;
      private final Map<ArmorModel, ? extends LatexHumanoidArmorModel<ChangedEntity, ?>> bakedChiseledCanine;
      private final Map<ArmorModel, ? extends LatexHumanoidArmorModel<ChangedEntity, ?>> bakedChiseledFeline;
      private final Map<ArmorModel, ? extends LatexHumanoidArmorModel<ChangedEntity, ?>> bakedChiseledShark;
      private final Map<ArmorModel, ? extends LatexHumanoidArmorModel<ChangedEntity, ?>> bakedChiseledDragon;
      private final Map<ArmorModel, ? extends LatexHumanoidArmorModel<ChangedEntity, ?>> bakedFemaleCanine;
      private final Map<ArmorModel, ? extends LatexHumanoidArmorModel<ChangedEntity, ?>> bakedFemaleFeline;
      private final Map<ArmorModel, ? extends LatexHumanoidArmorModel<ChangedEntity, ?>> bakedFemaleShark;
      private final Map<ArmorModel, ? extends LatexHumanoidArmorModel<ChangedEntity, ?>> bakedFemaleDragon;
      private final Map<ArmorModel, ? extends LatexHumanoidArmorModel<ChangedEntity, ?>> bakedHeavyCanine;
      private final Map<ArmorModel, ? extends LatexHumanoidArmorModel<ChangedEntity, ?>> bakedHeavyFeline;
      private final Map<ArmorModel, ? extends LatexHumanoidArmorModel<ChangedEntity, ?>> bakedHeavyShark;
      private final Map<ArmorModel, ? extends LatexHumanoidArmorModel<ChangedEntity, ?>> bakedHeavyDragon;
      private final Map<ArmorModel, ? extends LatexHumanoidArmorModel<ChangedEntity, ?>> bakedMaleTaurUpper;
      private final Map<ArmorModel, ? extends LatexHumanoidArmorModel<ChangedEntity, ?>> bakedMaleBuffTaurUpper;
      private final Map<ArmorModel, ? extends LatexHumanoidArmorModel<ChangedEntity, ?>> bakedFemaleTaurUpper;
      private final Map<ArmorModel, ? extends LatexHumanoidArmorModel<ChangedEntity, ?>> bakedHeavyTaurUpper;
      private final Map<ArmorModel, ? extends LatexHumanoidArmorModel<ChangedEntity, ?>> bakedMaleMerUpper;
      private final Map<ArmorModel, ? extends LatexHumanoidArmorModel<ChangedEntity, ?>> bakedMaleBuffMerUpper;
      private final Map<ArmorModel, ? extends LatexHumanoidArmorModel<ChangedEntity, ?>> bakedFemaleMerUpper;
      private final Map<ArmorModel, ? extends LatexHumanoidArmorModel<ChangedEntity, ?>> bakedHeavyMerUpper;
      private final Map<ArmorModel, ? extends LatexHumanoidArmorModel<ChangedEntity, ?>> bakedTaur;
      private final Map<ArmorModel, ? extends LatexHumanoidArmorModel<ChangedEntity, ?>> bakedMer;

      public CustomArmorPicker(EntityModelSet models) {
         this.bakedMaleCanine = ArmorLatexMaleWolfModel.MODEL_SET.createModels(models);
         this.bakedMaleFeline = ArmorLatexMaleCatModel.MODEL_SET.createModels(models);
         this.bakedMaleShark = ArmorLatexMaleSharkModel.MODEL_SET.createModels(models);
         this.bakedMaleDragon = ArmorLatexMaleDragonModel.MODEL_SET.createModels(models);
         this.bakedChiseledCanine = ArmorLatexMaleBuffWolfModel.MODEL_SET.createModels(models);
         this.bakedChiseledFeline = ArmorLatexMaleBuffCatModel.MODEL_SET.createModels(models);
         this.bakedChiseledShark = ArmorLatexMaleBuffSharkModel.MODEL_SET.createModels(models);
         this.bakedChiseledDragon = ArmorLatexMaleBuffDragonModel.MODEL_SET.createModels(models);
         this.bakedFemaleCanine = ArmorLatexFemaleWolfModel.MODEL_SET.createModels(models);
         this.bakedFemaleFeline = ArmorLatexFemaleCatModel.MODEL_SET.createModels(models);
         this.bakedFemaleShark = ArmorLatexFemaleSharkModel.MODEL_SET.createModels(models);
         this.bakedFemaleDragon = ArmorLatexFemaleDragonModel.MODEL_SET.createModels(models);
         this.bakedHeavyCanine = ArmorLatexHeavyWolfModel.MODEL_SET.createModels(models);
         this.bakedHeavyFeline = ArmorLatexHeavyCatModel.MODEL_SET.createModels(models);
         this.bakedHeavyShark = ArmorLatexHeavySharkModel.MODEL_SET.createModels(models);
         this.bakedHeavyDragon = ArmorLatexHeavyDragonModel.MODEL_SET.createModels(models);
         this.bakedMaleTaurUpper = ArmorLatexMaleTaurUpperModel.MODEL_SET.createModels(models);
         this.bakedMaleBuffTaurUpper = ArmorLatexMaleBuffTaurUpperModel.MODEL_SET.createModels(models);
         this.bakedFemaleTaurUpper = ArmorLatexFemaleTaurUpperModel.MODEL_SET.createModels(models);
         this.bakedHeavyTaurUpper = ArmorLatexHeavyTaurUpperModel.MODEL_SET.createModels(models);
         this.bakedMaleMerUpper = ArmorMermaidSharkUpperBodyModel.MODEL_SET.createModels(models);
         this.bakedMaleBuffMerUpper = ArmorBuffMermaidSharkUpperBodyModel.MODEL_SET.createModels(models);
         this.bakedFemaleMerUpper = ArmorSirenUpperBodyModel.MODEL_SET.createModels(models);
         this.bakedHeavyMerUpper = ArmorHeavyMermaidSharkUpperBodyModel.MODEL_SET.createModels(models);
         this.bakedTaur = ArmorLatexCentaurLowerModel.MODEL_SET_WITH_TORSO.createModels(models);
         this.bakedMer = ArmorSirenAbdomenModel.MODEL_SET.createModels(models);
      }

      public LatexHumanoidArmorModel<CustomLatexEntity, ?> getModelForSlot(CustomLatexEntity entity, EquipmentSlot slot) {
         Map<ArmorModel, LatexHumanoidArmorModel<CustomLatexEntity, ?>> set = this.getModelSetForSlot(entity, slot);

         return switch (entity.getLegType()) {
            case BIPEDAL -> (LatexHumanoidArmorModel)set.get(slot == EquipmentSlot.LEGS ? ArmorModel.ARMOR_INNER : ArmorModel.ARMOR_OUTER);
            case CENTAUR -> (LatexHumanoidArmorModel)set.get(QuadrupedalArmor.useInnerQuadrupedalModel(slot) ? ArmorModel.ARMOR_INNER : ArmorModel.ARMOR_OUTER);
            case MERMAID -> (LatexHumanoidArmorModel)set.get(AbdomenArmor.useInnerAbdomenModel(slot) ? ArmorModel.ARMOR_INNER : ArmorModel.ARMOR_OUTER);
         };
      }

      private Map<ArmorModel, ? extends LatexHumanoidArmorModel<?, ?>> getModelSetByTorso(
         CustomLatexEntity.TorsoType torsoType,
         Map<ArmorModel, ? extends LatexHumanoidArmorModel<?, ?>> male,
         Map<ArmorModel, ? extends LatexHumanoidArmorModel<?, ?>> maleBuff,
         Map<ArmorModel, ? extends LatexHumanoidArmorModel<?, ?>> female,
         Map<ArmorModel, ? extends LatexHumanoidArmorModel<?, ?>> heavy
      ) {
         return switch (torsoType) {
            case CHISELED -> maleBuff;
            case FEMALE -> female;
            case HEAVY -> heavy;
            default -> male;
         };
      }

      private Map<ArmorModel, ? extends LatexHumanoidArmorModel<?, ?>> getModelSetByTailAndTorso(
         CustomLatexEntity.TailType tailType, CustomLatexEntity.TorsoType torsoType
      ) {
         return switch (tailType) {
            case WOLF -> this.getModelSetByTorso(torsoType, this.bakedMaleCanine, this.bakedChiseledCanine, this.bakedFemaleCanine, this.bakedHeavyCanine);
            case CAT -> this.getModelSetByTorso(torsoType, this.bakedMaleFeline, this.bakedChiseledFeline, this.bakedFemaleFeline, this.bakedHeavyFeline);
            case SHARK -> this.getModelSetByTorso(torsoType, this.bakedMaleShark, this.bakedChiseledShark, this.bakedFemaleShark, this.bakedHeavyShark);
            case DRAGON -> this.getModelSetByTorso(torsoType, this.bakedMaleDragon, this.bakedChiseledDragon, this.bakedFemaleDragon, this.bakedHeavyDragon);
            default -> Map.of();
         };
      }

      public Map<ArmorModel, LatexHumanoidArmorModel<CustomLatexEntity, ?>> getModelSetForSlot(CustomLatexEntity entity, EquipmentSlot slot) {
         Map<ArmorModel, ? extends LatexHumanoidArmorModel<?, ?>> found = Map.of();
         switch (entity.getLegType()) {
            case BIPEDAL:
               found = this.getModelSetByTailAndTorso(entity.getTailType(), entity.getTorsoType());
               break;
            case CENTAUR:
               found = QuadrupedalArmor.useQuadrupedalModel(slot)
                  ? this.bakedTaur
                  : this.getModelSetByTorso(
                     entity.getTorsoType(), this.bakedMaleTaurUpper, this.bakedMaleBuffTaurUpper, this.bakedFemaleTaurUpper, this.bakedHeavyTaurUpper
                  );
               break;
            case MERMAID:
               found = QuadrupedalArmor.useQuadrupedalModel(slot)
                  ? this.bakedMer
                  : this.getModelSetByTorso(
                     entity.getTorsoType(), this.bakedMaleMerUpper, this.bakedMaleBuffMerUpper, this.bakedFemaleMerUpper, this.bakedHeavyMerUpper
                  );
         }

         return Map.copyOf((Map<ArmorModel, LatexHumanoidArmorModel<CustomLatexEntity, ?>>)found);
      }

      public void forEach(
         CustomLatexEntity entity, Predicate<ArmorModel> predicate, BiConsumer<ArmorModel, ? super LatexHumanoidArmorModel<CustomLatexEntity, ?>> consumer
      ) {
         Stream.of(EquipmentSlot.values())
            .filter(slot -> slot.getType() == Type.HUMANOID_ARMOR)
            .map(slot -> this.getModelSetForSlot(entity, slot))
            .forEach(set -> set.forEach((layer, model) -> {
                  if (predicate.test(layer)) {
                     consumer.accept(layer, model);
                  }
               }));
      }

      public void prepareAndSetupModels(
         CustomLatexEntity entity, float limbSwing, float limbSwingAmount, float partialTicks, float ageInTicks, float netHeadYaw, float headPitch
      ) {
         Stream.of(EquipmentSlot.values())
            .filter(slot -> slot.getType() == Type.HUMANOID_ARMOR)
            .map(slot -> this.getModelSetForSlot(entity, slot))
            .forEach(
               set -> {
                  LatexHumanoidArmorModel<CustomLatexEntity, ? extends AdvancedHumanoidModel<CustomLatexEntity>> inner = (LatexHumanoidArmorModel<CustomLatexEntity, ? extends AdvancedHumanoidModel<CustomLatexEntity>>)set.get(
                     ArmorModel.ARMOR_INNER
                  );
                  inner.prepareMobModel(entity, limbSwing, limbSwingAmount, partialTicks);
                  inner.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
                  LatexHumanoidArmorModel<CustomLatexEntity, ? extends AdvancedHumanoidModel<CustomLatexEntity>> outer = (LatexHumanoidArmorModel<CustomLatexEntity, ? extends AdvancedHumanoidModel<CustomLatexEntity>>)set.get(
                     ArmorModel.ARMOR_OUTER
                  );
                  outer.prepareMobModel(entity, limbSwing, limbSwingAmount, partialTicks);
                  outer.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
               }
            );
      }
   }
}

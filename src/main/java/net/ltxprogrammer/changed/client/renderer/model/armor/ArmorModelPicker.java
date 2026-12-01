package net.ltxprogrammer.changed.client.renderer.model.armor;

import java.util.Arrays;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.Predicate;
import net.ltxprogrammer.changed.item.AbdomenArmor;
import net.ltxprogrammer.changed.item.QuadrupedalArmor;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;

public abstract class ArmorModelPicker<T extends LivingEntity, M extends EntityModel<? super T>> {
   public abstract M getModelForSlot(T var1, EquipmentSlot var2);

   public abstract Map<ArmorModel, ? extends M> getModelSetForSlot(T var1, EquipmentSlot var2);

   public abstract void forEach(T var1, Predicate<ArmorModel> var2, BiConsumer<ArmorModel, ? super M> var3);

   public abstract void prepareAndSetupModels(T var1, float var2, float var3, float var4, float var5, float var6, float var7);

   public static <T extends LivingEntity, M extends EntityModel<? super T>> ArmorModelPicker<T, M> basic(
      final EntityModelSet models, final ArmorModelSet<? super T, ? extends M> full
   ) {
      return new ArmorModelPicker<T, M>() {
         final Map<ArmorModel, ? extends M> baked = full.createModels(models);

         @Override
         public M getModelForSlot(T entity, EquipmentSlot slot) {
            return (M)this.baked.get(slot == EquipmentSlot.LEGS ? ArmorModel.ARMOR_INNER : ArmorModel.ARMOR_OUTER);
         }

         @Override
         public Map<ArmorModel, ? extends M> getModelSetForSlot(T entity, EquipmentSlot slot) {
            return Map.copyOf(this.baked);
         }

         @Override
         public void forEach(T entity, Predicate<ArmorModel> predicate, BiConsumer<ArmorModel, ? super M> consumer) {
            Arrays.stream(ArmorModel.values()).filter(predicate).forEach(model -> consumer.accept(model, (M)this.baked.get(model)));
         }

         @Override
         public void prepareAndSetupModels(
            T entity, float limbSwing, float limbSwingAmount, float partialTicks, float ageInTicks, float netHeadYaw, float headPitch
         ) {
            M inner = (M)this.baked.get(ArmorModel.ARMOR_INNER);
            inner.prepareMobModel(entity, limbSwing, limbSwingAmount, partialTicks);
            inner.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
            M outer = (M)this.baked.get(ArmorModel.ARMOR_OUTER);
            outer.prepareMobModel(entity, limbSwing, limbSwingAmount, partialTicks);
            outer.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
         }
      };
   }

   public static <T extends LivingEntity, M extends EntityModel<? super T>> ArmorModelPicker<T, M> centaur(
      final EntityModelSet models, final ArmorModelSet<? super T, ? extends M> upperBody, final ArmorModelSet<? super T, ? extends M> lowerBody
   ) {
      return new ArmorModelPicker<T, M>() {
         final Map<ArmorModel, ? extends M> bakedUpper = upperBody.createModels(models);
         final Map<ArmorModel, ? extends M> bakedLower = lowerBody.createModels(models);

         @Override
         public M getModelForSlot(T entity, EquipmentSlot slot) {
            return (M)(QuadrupedalArmor.useQuadrupedalModel(slot)
               ? this.bakedLower.get(QuadrupedalArmor.useInnerQuadrupedalModel(slot) ? ArmorModel.ARMOR_INNER : ArmorModel.ARMOR_OUTER)
               : this.bakedUpper.get(slot == EquipmentSlot.LEGS ? ArmorModel.ARMOR_INNER : ArmorModel.ARMOR_OUTER));
         }

         @Override
         public Map<ArmorModel, ? extends M> getModelSetForSlot(T entity, EquipmentSlot slot) {
            return Map.copyOf(slot != EquipmentSlot.LEGS && slot != EquipmentSlot.FEET ? this.bakedUpper : this.bakedLower);
         }

         @Override
         public void forEach(T entity, Predicate<ArmorModel> predicate, BiConsumer<ArmorModel, ? super M> consumer) {
            Arrays.stream(ArmorModel.values()).filter(predicate).forEach(model -> {
               consumer.accept(model, (M)this.bakedUpper.get(model));
               consumer.accept(model, (M)this.bakedLower.get(model));
            });
         }

         @Override
         public void prepareAndSetupModels(
            T entity, float limbSwing, float limbSwingAmount, float partialTicks, float ageInTicks, float netHeadYaw, float headPitch
         ) {
            M innerUpper = (M)this.bakedUpper.get(ArmorModel.ARMOR_INNER);
            innerUpper.prepareMobModel(entity, limbSwing, limbSwingAmount, partialTicks);
            innerUpper.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
            M outerUpper = (M)this.bakedUpper.get(ArmorModel.ARMOR_OUTER);
            outerUpper.prepareMobModel(entity, limbSwing, limbSwingAmount, partialTicks);
            outerUpper.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
            M innerLower = (M)this.bakedLower.get(ArmorModel.ARMOR_INNER);
            innerLower.prepareMobModel(entity, limbSwing, limbSwingAmount, partialTicks);
            innerLower.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
            M outerLower = (M)this.bakedLower.get(ArmorModel.ARMOR_OUTER);
            outerLower.prepareMobModel(entity, limbSwing, limbSwingAmount, partialTicks);
            outerLower.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
         }
      };
   }

   public static <T extends LivingEntity, M extends EntityModel<? super T>> ArmorModelPicker<T, M> legless(
      final EntityModelSet models, final ArmorModelSet<? super T, ? extends M> upperBody, final ArmorModelSet<? super T, ? extends M> lowerBody
   ) {
      return new ArmorModelPicker<T, M>() {
         final Map<ArmorModel, ? extends M> bakedUpper = upperBody.createModels(models);
         final Map<ArmorModel, ? extends M> bakedLower = lowerBody.createModels(models);

         @Override
         public M getModelForSlot(T entity, EquipmentSlot slot) {
            return (M)(AbdomenArmor.useAbdomenModel(slot)
               ? this.bakedLower.get(AbdomenArmor.useInnerAbdomenModel(slot) ? ArmorModel.ARMOR_INNER : ArmorModel.ARMOR_OUTER)
               : this.bakedUpper.get(slot == EquipmentSlot.LEGS ? ArmorModel.ARMOR_INNER : ArmorModel.ARMOR_OUTER));
         }

         @Override
         public Map<ArmorModel, ? extends M> getModelSetForSlot(T entity, EquipmentSlot slot) {
            return Map.copyOf(slot != EquipmentSlot.LEGS && slot != EquipmentSlot.FEET ? this.bakedUpper : this.bakedLower);
         }

         @Override
         public void forEach(T entity, Predicate<ArmorModel> predicate, BiConsumer<ArmorModel, ? super M> consumer) {
            Arrays.stream(ArmorModel.values()).filter(predicate).forEach(model -> {
               consumer.accept(model, (M)this.bakedUpper.get(model));
               consumer.accept(model, (M)this.bakedLower.get(model));
            });
         }

         @Override
         public void prepareAndSetupModels(
            T entity, float limbSwing, float limbSwingAmount, float partialTicks, float ageInTicks, float netHeadYaw, float headPitch
         ) {
            M innerUpper = (M)this.bakedUpper.get(ArmorModel.ARMOR_INNER);
            innerUpper.prepareMobModel(entity, limbSwing, limbSwingAmount, partialTicks);
            innerUpper.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
            M outerUpper = (M)this.bakedUpper.get(ArmorModel.ARMOR_OUTER);
            outerUpper.prepareMobModel(entity, limbSwing, limbSwingAmount, partialTicks);
            outerUpper.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
            M innerLower = (M)this.bakedLower.get(ArmorModel.ARMOR_INNER);
            innerLower.prepareMobModel(entity, limbSwing, limbSwingAmount, partialTicks);
            innerLower.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
            M outerLower = (M)this.bakedLower.get(ArmorModel.ARMOR_OUTER);
            outerLower.prepareMobModel(entity, limbSwing, limbSwingAmount, partialTicks);
            outerLower.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
         }
      };
   }
}

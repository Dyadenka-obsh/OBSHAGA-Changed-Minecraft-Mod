package net.ltxprogrammer.changed.client.renderer.layers;

import com.google.common.collect.Maps;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.util.FastColor;
import net.ltxprogrammer.changed.client.renderer.AdvancedHumanoidRenderer;
import net.ltxprogrammer.changed.client.renderer.animate.HumanoidAnimator;
import net.ltxprogrammer.changed.client.renderer.model.AdvancedHumanoidModel;
import net.ltxprogrammer.changed.client.renderer.model.armor.ArmorModel;
import net.ltxprogrammer.changed.client.renderer.model.armor.ArmorModelPicker;
import net.ltxprogrammer.changed.client.renderer.model.armor.LatexHumanoidArmorModel;
import net.ltxprogrammer.changed.entity.ChangedEntity;
import net.ltxprogrammer.changed.extension.ChangedCompatibility;
import net.ltxprogrammer.changed.world.enchantments.FormFittingEnchantment;
import net.minecraft.client.model.Model;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.ModelManager;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.component.DyedItemColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.armortrim.ArmorTrim;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.client.ClientHooks;

@OnlyIn(Dist.CLIENT)
public class LatexHumanoidArmorLayer<T extends ChangedEntity, M extends AdvancedHumanoidModel<T>> extends RenderLayer<T, M> {
   private static final Map<String, ResourceLocation> ARMOR_LOCATION_CACHE = Maps.newHashMap();
   final AdvancedHumanoidRenderer<T, M> parent;
   public final ArmorModelPicker<T, ? extends LatexHumanoidArmorModel<? super T, ?>> modelPicker;
   private final TextureAtlas armorTrimAtlas;

   public LatexHumanoidArmorLayer(
      AdvancedHumanoidRenderer<T, M> parentModel, ArmorModelPicker<T, ? extends LatexHumanoidArmorModel<? super T, ?>> modelPicker, ModelManager modelManager
   ) {
      super(parentModel);
      this.parent = parentModel;
      this.modelPicker = modelPicker;
      this.armorTrimAtlas = modelManager.getAtlas(Sheets.ARMOR_TRIMS_SHEET);
   }

   public void render(
      PoseStack pose,
      MultiBufferSource buffers,
      int packedLight,
      T entity,
      float limbSwing,
      float limbSwingAmount,
      float partialTicks,
      float ageInTicks,
      float netHeadYaw,
      float headPitch
   ) {
      if (this.parent.shouldRenderArmor(entity)) {
         HumanoidAnimator<T, ? extends AdvancedHumanoidModel<T>> animator = (HumanoidAnimator<T, ? extends AdvancedHumanoidModel<T>>)this.parent
            .getModel(entity)
            .getAnimator(entity);
         this.modelPicker.forEach(entity, ArmorModel::isArmor, (layer, model) -> model.getAnimator(entity).copyProperties(animator));
         this.modelPicker.prepareAndSetupModels(entity, limbSwing, limbSwingAmount, partialTicks, ageInTicks, netHeadYaw, headPitch);
         boolean firstPerson = ChangedCompatibility.isFirstPersonRendering();
         if (!firstPerson || !entity.isVisuallySwimming()) {
            this.renderArmorPiece(pose, buffers, entity, EquipmentSlot.CHEST, packedLight, this.getArmorModel(entity, EquipmentSlot.CHEST));
         }

         this.renderArmorPiece(pose, buffers, entity, EquipmentSlot.LEGS, packedLight, this.getArmorModel(entity, EquipmentSlot.LEGS));
         this.renderArmorPiece(pose, buffers, entity, EquipmentSlot.FEET, packedLight, this.getArmorModel(entity, EquipmentSlot.FEET));
         if (!firstPerson) {
            this.renderArmorPiece(pose, buffers, entity, EquipmentSlot.HEAD, packedLight, this.getArmorModel(entity, EquipmentSlot.HEAD));
         }
      }
   }

   private void renderArmorPiece(
      PoseStack pose, MultiBufferSource buffers, T entity, EquipmentSlot slot, int packedLight, LatexHumanoidArmorModel<? super T, ?> model
   ) {
      ItemStack itemstack = FormFittingEnchantment.getFormFitted(entity, entity.getItemBySlot(slot), slot);
      if (itemstack.getItem() instanceof ArmorItem) {
         ArmorItem armoritem = (ArmorItem)itemstack.getItem();
         if (armoritem.getEquipmentSlot() == slot) {
            Model altModel = ClientHooks.getArmorModel(entity, itemstack, slot, model);
            if (altModel != model) {
               boolean flag = this.usesInnerModel(slot);
               if (itemstack.is(ItemTags.DYEABLE)) {
                  int i = DyedItemColor.getOrDefault(itemstack, -6265536);
                  float red = (float)(i >> 16 & 0xFF) / 255.0F;
                  float green = (float)(i >> 8 & 0xFF) / 255.0F;
                  float blue = (float)(i & 0xFF) / 255.0F;
                  this.renderModel(pose, buffers, packedLight, altModel, red, green, blue, this.getArmorResource(entity, itemstack, slot, null));
                  this.renderModel(pose, buffers, packedLight, altModel, 1.0F, 1.0F, 1.0F, this.getArmorResource(entity, itemstack, slot, "overlay"));
               } else {
                  this.renderModel(pose, buffers, packedLight, altModel, 1.0F, 1.0F, 1.0F, this.getArmorResource(entity, itemstack, slot, null));
               }

               Optional.ofNullable(itemstack.get(DataComponents.TRIM))
                  .ifPresent(trim -> this.renderTrim(armoritem.getMaterial(), pose, buffers, packedLight, trim, altModel, flag));
               if (itemstack.hasFoil()) {
                  this.renderGlint(pose, buffers, packedLight, altModel);
               }
            } else {
               boolean flagx = this.usesInnerModel(slot);
               if (itemstack.is(ItemTags.DYEABLE)) {
                  int i = DyedItemColor.getOrDefault(itemstack, -6265536);
                  float red = (float)(i >> 16 & 0xFF) / 255.0F;
                  float green = (float)(i >> 8 & 0xFF) / 255.0F;
                  float blue = (float)(i & 0xFF) / 255.0F;
                  this.renderModel(
                     entity, itemstack, slot, pose, buffers, packedLight, model, red, green, blue, this.getArmorResource(entity, itemstack, slot, null)
                  );
                  this.renderModel(
                     entity, itemstack, slot, pose, buffers, packedLight, model, 1.0F, 1.0F, 1.0F, this.getArmorResource(entity, itemstack, slot, "overlay")
                  );
               } else {
                  this.renderModel(
                     entity, itemstack, slot, pose, buffers, packedLight, model, 1.0F, 1.0F, 1.0F, this.getArmorResource(entity, itemstack, slot, null)
                  );
               }

               Optional.ofNullable(itemstack.get(DataComponents.TRIM))
                  .ifPresent(trim -> this.renderTrim(entity, itemstack, slot, armoritem.getMaterial(), pose, buffers, packedLight, trim, model, flagx));
               if (itemstack.hasFoil()) {
                  this.renderGlint(entity, itemstack, slot, pose, buffers, packedLight, model);
               }
            }
         }
      }
   }

   private void renderModel(
      T entity,
      ItemStack stack,
      EquipmentSlot slot,
      PoseStack pose,
      MultiBufferSource buffers,
      int packedLight,
      LatexHumanoidArmorModel<? super T, ?> model,
      float red,
      float green,
      float blue,
      ResourceLocation armorResource
   ) {
      model.prepareVisibility(slot, stack);
      model.renderForSlot(
         entity,
         (RenderLayerParent)this.parent,
         stack,
         slot,
         pose,
         buffers.getBuffer(RenderType.armorCutoutNoCull(armorResource)),
         packedLight,
         OverlayTexture.NO_OVERLAY,
         red,
         green,
         blue,
         1.0F
      );
   }

   private void renderModel(
      PoseStack pose, MultiBufferSource buffers, int packedLight, Model model, float red, float green, float blue, ResourceLocation armorResource
   ) {
      VertexConsumer vertexconsumer = buffers.getBuffer(RenderType.armorCutoutNoCull(armorResource));
      model.renderToBuffer(pose, vertexconsumer, packedLight, OverlayTexture.NO_OVERLAY, FastColor.ARGB32.colorFromFloat(1.0F, red, green, blue));
   }

   private void renderTrim(
      T entity,
      ItemStack stack,
      EquipmentSlot slot,
      Holder<ArmorMaterial> material,
      PoseStack pose,
      MultiBufferSource buffers,
      int packedLight,
      ArmorTrim trim,
      LatexHumanoidArmorModel<? super T, ?> model,
      boolean inner
   ) {
      model.prepareVisibility(slot, stack);

      ResourceLocation trimTexture = switch (slot) {
         case HEAD -> entity.getEntityShape().headShape.getTrimTexture(trim, material);
         case CHEST -> entity.getEntityShape().torsoShape.getTrimTexture(trim, material);
         case LEGS -> entity.getEntityShape().legsShape.getTrimTexture(trim, material);
         case FEET -> entity.getEntityShape().feetShape.getTrimTexture(trim, material);
         default -> null;
      };
      if (trimTexture == null) {
         trimTexture = inner ? trim.innerTexture(material) : trim.outerTexture(material);
      }

      TextureAtlasSprite textureatlassprite = this.armorTrimAtlas.getSprite(trimTexture);
      VertexConsumer vertexconsumer = textureatlassprite.wrap(buffers.getBuffer(Sheets.armorTrimsSheet(trim.pattern().value().decal())));
      model.renderForSlot(entity, (RenderLayerParent)this.parent, stack, slot, pose, vertexconsumer, packedLight, OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, 1.0F);
   }

   private void renderTrim(Holder<ArmorMaterial> material, PoseStack pose, MultiBufferSource buffers, int packedLight, ArmorTrim trim, Model model, boolean inner) {
      TextureAtlasSprite textureatlassprite = this.armorTrimAtlas.getSprite(inner ? trim.innerTexture(material) : trim.outerTexture(material));
      VertexConsumer vertexconsumer = textureatlassprite.wrap(buffers.getBuffer(Sheets.armorTrimsSheet(trim.pattern().value().decal())));
      model.renderToBuffer(pose, vertexconsumer, packedLight, OverlayTexture.NO_OVERLAY, -1);
   }

   private void renderGlint(
      T entity, ItemStack stack, EquipmentSlot slot, PoseStack pose, MultiBufferSource buffers, int packedLight, LatexHumanoidArmorModel<? super T, ?> model
   ) {
      model.prepareVisibility(slot, stack);
      model.renderForSlot(
         entity, (RenderLayerParent)this.parent, stack, slot, pose, buffers.getBuffer(RenderType.armorEntityGlint()), packedLight, OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, 1.0F
      );
   }

   private void renderGlint(PoseStack pose, MultiBufferSource buffers, int packedLight, Model model) {
      model.renderToBuffer(pose, buffers.getBuffer(RenderType.armorEntityGlint()), packedLight, OverlayTexture.NO_OVERLAY, -1);
   }

   public LatexHumanoidArmorModel<? super T, ?> getArmorModel(T entity, EquipmentSlot slot) {
      return (LatexHumanoidArmorModel<? super T, ?>)this.modelPicker.getModelForSlot(entity, slot);
   }

   private boolean usesInnerModel(EquipmentSlot p_117129_) {
      return p_117129_ == EquipmentSlot.LEGS;
   }

   public ResourceLocation getArmorResource(Entity entity, ItemStack stack, EquipmentSlot slot, @Nullable String type) {
      ArmorItem item = (ArmorItem)stack.getItem();
      ArmorMaterial material = item.getMaterial().value();
      boolean inner = this.usesInnerModel(slot);
      ArmorMaterial.Layer layer = material.layers().isEmpty() ? null : material.layers().get(0);
      if (type != null) {
         for (ArmorMaterial.Layer candidate : material.layers()) {
            if (!candidate.dyeable()) {
               layer = candidate;
               break;
            }
         }
      }
      if (layer == null) {
         return ResourceLocation.withDefaultNamespace("textures/models/armor/leather_layer_1.png");
      }
      return ClientHooks.getArmorTexture(entity, stack, layer, inner, slot);
   }
}

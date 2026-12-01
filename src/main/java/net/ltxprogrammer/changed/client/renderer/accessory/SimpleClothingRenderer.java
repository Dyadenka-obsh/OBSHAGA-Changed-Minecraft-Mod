package net.ltxprogrammer.changed.client.renderer.accessory;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.Optional;
import java.util.Set;
import java.util.function.Supplier;
import java.util.stream.Stream;
import net.ltxprogrammer.changed.client.FormRenderHandler;
import net.ltxprogrammer.changed.client.renderer.AdvancedHumanoidRenderer;
import net.ltxprogrammer.changed.client.renderer.layers.LatexHumanoidArmorLayer;
import net.ltxprogrammer.changed.client.renderer.model.AdvancedHumanoidModel;
import net.ltxprogrammer.changed.client.renderer.model.armor.ArmorHumanModel;
import net.ltxprogrammer.changed.client.renderer.model.armor.ArmorModel;
import net.ltxprogrammer.changed.client.renderer.model.armor.LatexHumanoidArmorModel;
import net.ltxprogrammer.changed.data.AccessorySlotContext;
import net.ltxprogrammer.changed.entity.ChangedEntity;
import net.ltxprogrammer.changed.item.Clothing;
import net.ltxprogrammer.changed.util.EntityUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

public class SimpleClothingRenderer implements AccessoryRenderer, TransitionalAccessory {
   protected final HumanoidModel clothingModel;
   protected final Set<SimpleClothingRenderer.ModelComponent> components;

   public SimpleClothingRenderer(ArmorModel humanoid, Set<SimpleClothingRenderer.ModelComponent> components) {
      this.components = components;
      this.clothingModel = new HumanoidModel(Minecraft.getInstance().getEntityModels().bakeLayer(ArmorHumanModel.MODEL_SET.getModelName(humanoid)));
   }

   @Override
   public Optional<HumanoidModel<?>> getBeforeModel(AccessorySlotContext<?> slotContext, RenderLayerParent<?, ?> renderLayerParent) {
      return Optional.of(this.clothingModel);
   }

   @Override
   public Stream<AdvancedHumanoidModel<?>> getAfterModels(AccessorySlotContext<?> slotContext, RenderLayerParent<?, ?> renderLayerParent) {
      if (renderLayerParent instanceof AdvancedHumanoidRenderer advancedHumanoidRenderer
         && EntityUtil.maybeGetOverlaying(slotContext.wearer()) instanceof ChangedEntity wearer) {
         LatexHumanoidArmorLayer layer = advancedHumanoidRenderer.getArmorLayer();
         return this.components
            .stream()
            .map(component -> Optional.of((LatexHumanoidArmorModel)layer.modelPicker.getModelSetForSlot(wearer, component.renderAs).get(component.armorModel)))
            .filter(Optional::isPresent)
            .map(Optional::get);
      }

      return Stream.empty();
   }

   @Override
   public Optional<ResourceLocation> getModelTexture(AccessorySlotContext<?> slotContext) {
      return slotContext.stack().getItem() instanceof Clothing clothing
         ? Optional.ofNullable(clothing.getTexture(slotContext.stack(), slotContext.wearer()))
         : Optional.empty();
   }

   @Override
   public <T extends LivingEntity, M extends EntityModel<T>> void render(
      AccessorySlotContext<T> slotContext,
      PoseStack matrixStack,
      RenderLayerParent<T, M> renderLayerParent,
      MultiBufferSource renderTypeBuffer,
      int light,
      float limbSwing,
      float limbSwingAmount,
      float partialTicks,
      float ageInTicks,
      float netHeadYaw,
      float headPitch
   ) {
      ItemStack stack = slotContext.stack();
      if (stack.getItem() instanceof Clothing clothing) {
         T entity = slotContext.wearer();
         ResourceLocation texture = clothing.getTexture(stack, entity);
         if (texture == null) {
            return;
         }

         if (entity instanceof ChangedEntity changedEntity && renderLayerParent instanceof AdvancedHumanoidRenderer advancedHumanoidRenderer) {
            LatexHumanoidArmorLayer layer = advancedHumanoidRenderer.getArmorLayer();

            for (SimpleClothingRenderer.ModelComponent component : this.components) {
               LatexHumanoidArmorModel model = (LatexHumanoidArmorModel)layer.modelPicker
                  .getModelSetForSlot((T)changedEntity, component.renderAs)
                  .get(component.armorModel);
               model.getAnimator(changedEntity).copyProperties(advancedHumanoidRenderer.getModel(changedEntity).getAnimator(changedEntity));
               model.prepareMobModel(changedEntity, limbSwing, limbSwingAmount, partialTicks);
               model.setupAnim(changedEntity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
               model.prepareVisibility(component.renderAs, stack);
               model.renderForSlot(
                  changedEntity,
                  advancedHumanoidRenderer,
                  stack,
                  component.renderAs,
                  matrixStack,
                  ItemRenderer.getArmorFoilBuffer(renderTypeBuffer, RenderType.armorCutoutNoCull(texture), stack.hasFoil()),
                  light,
                  OverlayTexture.NO_OVERLAY,
                  1.0F,
                  1.0F,
                  1.0F,
                  1.0F
               );
            }

            return;
         }

         if (renderLayerParent.getModel() instanceof HumanoidModel<?> baseModel) {
            baseModel.copyPropertiesTo(this.clothingModel);
            this.clothingModel
               .renderToBuffer(
                  matrixStack,
                  ItemRenderer.getArmorFoilBuffer(renderTypeBuffer, RenderType.armorCutoutNoCull(texture), stack.hasFoil()),
                  light,
                  OverlayTexture.NO_OVERLAY,
                  -1
               );
         }
      }
   }

   @Override
   public <T extends LivingEntity, M extends EntityModel<T>> void renderFirstPersonOnArms(
      AccessorySlotContext<T> slotContext,
      PoseStack matrixStack,
      RenderLayerParent<T, M> renderLayerParent,
      MultiBufferSource renderTypeBuffer,
      int light,
      HumanoidArm arm,
      PartPose armPose,
      float partialTicks
   ) {
      ItemStack stack = slotContext.stack();
      if (stack.getItem() instanceof Clothing clothing) {
         T entity = slotContext.wearer();
         ResourceLocation texture = clothing.getTexture(stack, entity);
         if (texture == null) {
            return;
         }

         if (entity instanceof ChangedEntity changedEntity && renderLayerParent instanceof AdvancedHumanoidRenderer advancedHumanoidRenderer) {
            LatexHumanoidArmorLayer layer = advancedHumanoidRenderer.getArmorLayer();

            for (SimpleClothingRenderer.ModelComponent component : this.components) {
               if (component.renderAs == EquipmentSlot.CHEST) {
                  LatexHumanoidArmorModel model = (LatexHumanoidArmorModel)layer.modelPicker
                     .getModelSetForSlot((T)changedEntity, component.renderAs)
                     .get(component.armorModel);
                  model.prepareMobModel(changedEntity, 0.0F, 0.0F, partialTicks);
                  model.prepareVisibility(component.renderAs, stack);
                  ModelPart armPart = model.getArm(arm);
                  armPart.loadPose(armPose);
                  FormRenderHandler.renderModelPartWithTexture(
                     model.getArm(arm),
                     matrixStack,
                     ItemRenderer.getArmorFoilBuffer(renderTypeBuffer, RenderType.armorCutoutNoCull(texture), stack.hasFoil()),
                     light,
                     1.0F
                  );
               }
            }

            return;
         }

         if (renderLayerParent.getModel() instanceof HumanoidModel<?> baseModel) {
            baseModel.copyPropertiesTo(this.clothingModel);
            ModelPart armPart = arm == HumanoidArm.RIGHT ? this.clothingModel.rightArm : this.clothingModel.leftArm;
            armPart.loadPose(armPose);
            FormRenderHandler.renderVanillaModelPartWithTexture(
               armPart, matrixStack, ItemRenderer.getArmorFoilBuffer(renderTypeBuffer, RenderType.armorCutoutNoCull(texture), stack.hasFoil()), light, 1.0F
            );
         }
      }
   }

   public static Supplier<AccessoryRenderer> of(ArmorModel armorModel, EquipmentSlot renderAs) {
      return () -> new SimpleClothingRenderer(armorModel, Set.of(new SimpleClothingRenderer.ModelComponent(armorModel, renderAs)));
   }

   public static Supplier<AccessoryRenderer> of(ArmorModel humanoidModel, Set<SimpleClothingRenderer.ModelComponent> components) {
      return () -> new SimpleClothingRenderer(humanoidModel, components);
   }

   public static record ModelComponent(ArmorModel armorModel, EquipmentSlot renderAs) {
   }
}

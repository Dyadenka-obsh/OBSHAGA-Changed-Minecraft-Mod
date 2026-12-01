package net.ltxprogrammer.changed.client.renderer.layers;

import com.mojang.blaze3d.vertex.PoseStack;
import net.ltxprogrammer.changed.Changed;
import net.ltxprogrammer.changed.client.renderer.model.AdvancedHumanoidModel;
import net.ltxprogrammer.changed.client.renderer.model.DarkLatexMaskModel;
import net.ltxprogrammer.changed.init.ChangedItems;
import net.ltxprogrammer.changed.util.Cacheable;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.HeadedModel;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;

public class DarkLatexMaskLayer<T extends LivingEntity, M extends EntityModel<T> & HeadedModel> extends RenderLayer<T, M> {
   private final Cacheable<DarkLatexMaskModel> maskModel;

   public DarkLatexMaskLayer(RenderLayerParent<T, M> parent, EntityModelSet modelSet) {
      super(parent);
      this.maskModel = Cacheable.of(() -> {
         try {
            return new DarkLatexMaskModel(modelSet.bakeLayer(DarkLatexMaskModel.LAYER_LOCATION));
         } catch (Exception var2x) {
            var2x.printStackTrace();
            Changed.LOGGER.error("Failed to initialize dark latex mask model. This error is likely from a mod incompatibility.");
            return null;
         }
      });
   }

   public void render(
      PoseStack pose,
      MultiBufferSource bufferSource,
      int i,
      T entity,
      float p_116670_,
      float p_116671_,
      float p_116672_,
      float p_116673_,
      float p_116674_,
      float p_116675_
   ) {
      if (entity.getItemBySlot(EquipmentSlot.HEAD).is(ChangedItems.DARK_LATEX_MASK.get())) {
         DarkLatexMaskModel mask = this.maskModel.getOrThrow();
         pose.pushPose();
         ModelPart modelpart = ((HeadedModel)this.getParentModel()).getHead();
         if (this.getParentModel() instanceof AdvancedHumanoidModel<?> model) {
            model.scaleForHead(pose);
         }

         modelpart.translateAndRotate(pose);
         pose.translate(0.0, -1.5625, -0.25);
         mask.renderToBuffer(pose, bufferSource.getBuffer(mask.renderType(mask.getTexture())), i, LivingEntityRenderer.getOverlayCoords(entity, 0.0F), -1);
         pose.popPose();
      }
   }
}

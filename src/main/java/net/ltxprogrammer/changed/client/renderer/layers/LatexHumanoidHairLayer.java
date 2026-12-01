package net.ltxprogrammer.changed.client.renderer.layers;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.ltxprogrammer.changed.client.renderer.model.AdvancedHumanoidModel;
import net.ltxprogrammer.changed.client.renderer.model.HairModel;
import net.ltxprogrammer.changed.client.renderer.model.hair.HairRemodel;
import net.ltxprogrammer.changed.entity.ChangedEntity;
import net.ltxprogrammer.changed.entity.HairStyle;
import net.ltxprogrammer.changed.util.Color3;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.resources.ResourceLocation;

public class LatexHumanoidHairLayer<T extends ChangedEntity, M extends AdvancedHumanoidModel<T>> extends RenderLayer<T, M> {
   private final HairModel modelUpper;
   private final HairModel modelLower;

   public LatexHumanoidHairLayer(RenderLayerParent<T, M> parent, EntityModelSet modelSet) {
      super(parent);
      this.modelUpper = HairRemodel.RIG_UPPER.apply(modelSet);
      this.modelLower = HairRemodel.RIG_LOWER.apply(modelSet);
   }

   public void render(
      PoseStack pose,
      MultiBufferSource bufferSource,
      int packedLight,
      T entity,
      float p_116670_,
      float p_116671_,
      float red,
      float green,
      float blue,
      float alpha
   ) {
      if (!entity.isInvisible()) {
         HairStyle style = entity.getHairStyle();
         if (!style.textureLayers.isEmpty()) {
            ModelPart head = ((AdvancedHumanoidModel)this.getParentModel()).getHead();
            pose.pushPose();
            pose.translate(head.x / 16.0F, head.y / 16.0F, head.z / 16.0F);
            int colorLayer = 0;
            int overlay = LivingEntityRenderer.getOverlayCoords(entity, 0.0F);

            for (ResourceLocation layer : style.textureLayers) {
               Color3 color = entity.getHairColor(colorLayer);
               VertexConsumer buffer = bufferSource.getBuffer(RenderType.entityCutoutNoCull(layer));
               this.modelLower.renderToBuffer(pose, buffer, packedLight, overlay, net.minecraft.util.FastColor.ARGB32.colorFromFloat(alpha, color.red(), color.green(), color.blue()));
               colorLayer++;
            }

            pose.popPose();
            pose.pushPose();
            head.translateAndRotate(pose);

            for (ResourceLocation layer : style.textureLayers) {
               Color3 color = entity.getHairColor(colorLayer);
               VertexConsumer buffer = bufferSource.getBuffer(RenderType.entityCutoutNoCull(layer));
               this.modelUpper.renderToBuffer(pose, buffer, packedLight, overlay, net.minecraft.util.FastColor.ARGB32.colorFromFloat(alpha, color.red(), color.green(), color.blue()));
               colorLayer++;
            }

            pose.popPose();
         }
      }
   }
}

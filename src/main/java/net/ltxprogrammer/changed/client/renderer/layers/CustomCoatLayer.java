package net.ltxprogrammer.changed.client.renderer.layers;

import com.mojang.blaze3d.vertex.PoseStack;
import net.ltxprogrammer.changed.client.FormRenderHandler;
import net.ltxprogrammer.changed.client.renderer.model.AdvancedHumanoidModel;
import net.ltxprogrammer.changed.entity.BasicPlayerInfo;
import net.ltxprogrammer.changed.entity.ChangedEntity;
import net.ltxprogrammer.changed.util.Color3;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.HumanoidArm;

public class CustomCoatLayer<M extends AdvancedHumanoidModel<T>, T extends ChangedEntity> extends RenderLayer<T, M> implements FirstPersonLayer<T> {
   private final M model;
   private final RenderType renderTypeDark;
   private final RenderType renderTypeLight;

   public CustomCoatLayer(RenderLayerParent<T, M> parent, M model, ResourceLocation textureBase) {
      super(parent);
      this.model = model;
      this.renderTypeDark = RenderType.entityCutout(ResourceLocation.fromNamespaceAndPath(textureBase.getNamespace(), textureBase.getPath() + "_dark.png"));
      this.renderTypeLight = RenderType.entityCutout(ResourceLocation.fromNamespaceAndPath(textureBase.getNamespace(), textureBase.getPath() + "_light.png"));
   }

   public void render(
      PoseStack pose,
      MultiBufferSource bufferSource,
      int packedLight,
      T entity,
      float limbSwing,
      float limbSwingAmount,
      float partialTicks,
      float ageInTicks,
      float netHeadYaw,
      float headPitch
   ) {
      if (!entity.isInvisible()) {
         BasicPlayerInfo info = entity.getBasicPlayerInfo();
         Color3 coatColor = info.getHairColor();
         int overlay = LivingEntityRenderer.getOverlayCoords(entity, 0.0F);
         this.model
            .renderToBuffer(
               pose,
               bufferSource.getBuffer(this.getRenderTypeForColor(coatColor)),
               packedLight,
               overlay,
               net.minecraft.util.FastColor.ARGB32.colorFromFloat(1.0F, coatColor.red(), coatColor.green(), coatColor.blue())
            );
      }
   }

   public RenderType getRenderTypeForColor(Color3 color) {
      return color.brightness() < 0.5F ? this.renderTypeDark : this.renderTypeLight;
   }

   public void renderFirstPersonOnArms(
      PoseStack stack, MultiBufferSource bufferSource, int packedLight, T entity, HumanoidArm arm, PartPose armPose, float partialTick
   ) {
      BasicPlayerInfo info = entity.getBasicPlayerInfo();
      Color3 coatColor = info.getHairColor();
      stack.pushPose();
      stack.scale(1.0002F, 1.0002F, 1.0002F);
      ModelPart armPart = this.model.getArm(arm);
      armPart.loadPose(armPose);
      FormRenderHandler.renderModelPartWithTexture(
         armPart, stack, bufferSource.getBuffer(this.getRenderTypeForColor(coatColor)), packedLight, coatColor.red(), coatColor.green(), coatColor.blue(), 1.0F
      );
      stack.popPose();
   }
}

package net.ltxprogrammer.changed.client.renderer.layers;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.function.Function;
import net.ltxprogrammer.changed.client.FormRenderHandler;
import net.ltxprogrammer.changed.client.renderer.model.AdvancedHumanoidModel;
import net.ltxprogrammer.changed.entity.ChangedEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.HumanoidArm;

public class LatexPartialLayer<T extends ChangedEntity, M extends AdvancedHumanoidModel<T>> extends RenderLayer<T, M> implements FirstPersonLayer<T> {
   private final M model;
   private final Function<T, ResourceLocation> textureFunction;

   public LatexPartialLayer(RenderLayerParent<T, M> parent, M model, ResourceLocation texture) {
      this(parent, model, (Function<T, ResourceLocation>)(entity -> texture));
   }

   public LatexPartialLayer(RenderLayerParent<T, M> parent, M model, Function<T, ResourceLocation> textureFunction) {
      super(parent);
      this.model = model;
      this.textureFunction = textureFunction;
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
      Minecraft minecraft = Minecraft.getInstance();
      boolean flag = minecraft.shouldEntityAppearGlowing(entity) && entity.isInvisible();
      if (!entity.isInvisible() || flag) {
         VertexConsumer vertexconsumer;
         if (flag) {
            vertexconsumer = bufferSource.getBuffer(RenderType.outline(this.textureFunction.apply(entity)));
         } else {
            vertexconsumer = bufferSource.getBuffer(this.renderType(entity));
         }

         this.model.prepareMobModel(entity, limbSwing, limbSwingAmount, partialTicks);
         this.model.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
         this.model.getAnimator(entity).applyPropertyModel(((AdvancedHumanoidModel)this.getParentModel()).preparePropertyModel(entity));
         this.model.renderToBuffer(pose, vertexconsumer, packedLight, LivingEntityRenderer.getOverlayCoords(entity, 0.0F), -1);
      }
   }

   public AdvancedHumanoidModel<T> getModel() {
      return this.model;
   }

   public Function<T, ResourceLocation> getTextureFunction() {
      return this.textureFunction;
   }

   public RenderType renderType(T entity) {
      return RenderType.entityCutoutNoCull(this.textureFunction.apply(entity));
   }

   public ModelPart getArm(HumanoidArm arm) {
      return this.model.getArm(arm);
   }

   public void renderFirstPersonOnArms(
      PoseStack stack, MultiBufferSource bufferSource, int packedLight, T entity, HumanoidArm arm, PartPose armPose, float partialTick
   ) {
      this.getModel().setupAnim(entity, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F);
      this.model.setupHand(entity);
      stack.pushPose();
      stack.scale(1.0002F, 1.0002F, 1.0002F);
      ModelPart armPart = this.model.getArm(arm);
      armPart.loadPose(armPose);
      FormRenderHandler.renderModelPartWithTexture(armPart, stack, bufferSource.getBuffer(this.renderType(entity)), packedLight, 1.0F);
      stack.popPose();
   }
}

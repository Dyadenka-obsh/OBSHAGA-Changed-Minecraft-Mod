package net.ltxprogrammer.changed.client.renderer.layers;

import com.mojang.blaze3d.vertex.PoseStack;
import net.ltxprogrammer.changed.client.FormRenderHandler;
import net.ltxprogrammer.changed.client.renderer.model.AdvancedHumanoidModel;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;

public class EmissiveBodyLayer<M extends EntityModel<T>, T extends LivingEntity> extends EyesLayer<T, M> implements FirstPersonLayer<T> {
   private final RenderType renderType;
   private final ResourceLocation emissiveTexture;

   public EmissiveBodyLayer(RenderLayerParent<T, M> p_116964_, ResourceLocation emissiveTexture) {
      super(p_116964_);
      this.renderType = RenderType.eyes(emissiveTexture);
      this.emissiveTexture = emissiveTexture;
   }

   public ResourceLocation getEmissiveTexture() {
      return this.emissiveTexture;
   }

   public RenderType renderType() {
      return this.renderType;
   }

   @Override
   public void renderFirstPersonOnArms(
      PoseStack stack, MultiBufferSource bufferSource, int packedLight, T entity, HumanoidArm arm, PartPose armPose, float partialTick
   ) {
      stack.pushPose();
      stack.scale(1.0002F, 1.0002F, 1.0002F);
      if (this.getParentModel() instanceof AdvancedHumanoidModel<?> armedModel) {
         ModelPart armPart = armedModel.getArm(arm);
         armPart.loadPose(armPose);
         FormRenderHandler.renderModelPartWithTexture(armedModel.getArm(arm), stack, bufferSource.getBuffer(this.renderType()), 15728880, 1.0F);
      }

      stack.popPose();
   }
}

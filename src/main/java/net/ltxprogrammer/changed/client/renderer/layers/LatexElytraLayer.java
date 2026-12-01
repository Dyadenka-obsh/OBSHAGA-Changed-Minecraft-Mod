package net.ltxprogrammer.changed.client.renderer.layers;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.ltxprogrammer.changed.client.renderer.model.AdvancedHumanoidModel;
import net.ltxprogrammer.changed.entity.ChangedEntity;
import net.minecraft.client.model.ElytraModel;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.PlayerModelPart;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;

public class LatexElytraLayer<T extends ChangedEntity, M extends AdvancedHumanoidModel<T>> extends RenderLayer<T, M> {
   private static final ResourceLocation WINGS_LOCATION = ResourceLocation.parse("textures/entity/elytra.png");
   private final ElytraModel<T> elytraModel;

   public LatexElytraLayer(RenderLayerParent<T, M> p_174493_, EntityModelSet p_174494_) {
      super(p_174493_);
      this.elytraModel = new ElytraModel<T>(p_174494_.bakeLayer(ModelLayers.ELYTRA)) {
         public void setupAnim(T p_102544_, float p_102545_, float p_102546_, float p_102547_, float p_102548_, float p_102549_) {
            float f = (float) (Math.PI / 12);
            float f1 = (float) (-Math.PI / 12);
            float f2 = 0.0F;
            float f3 = 0.0F;
            if (p_102544_.isFallFlying()) {
               float f4 = 1.0F;
               Vec3 vec3 = p_102544_.getDeltaMovement();
               if (vec3.y < 0.0) {
                  Vec3 vec31 = vec3.normalize();
                  f4 = 1.0F - (float)Math.pow(-vec31.y, 1.5);
               }

               f = f4 * (float) (Math.PI / 9) + (1.0F - f4) * f;
               f1 = f4 * (float) (-Math.PI / 2) + (1.0F - f4) * f1;
            } else if (p_102544_.isCrouching()) {
               f = (float) (Math.PI * 2.0 / 9.0);
               f1 = (float) (-Math.PI / 4);
               f2 = 3.0F;
               f3 = 0.08726646F;
            }

            this.leftWing.y = f2;
            if (p_102544_.getUnderlyingPlayer() instanceof AbstractClientPlayer abstractclientplayer) {
               abstractclientplayer.elytraRotX = abstractclientplayer.elytraRotX + (f - abstractclientplayer.elytraRotX) * 0.1F;
               abstractclientplayer.elytraRotY = abstractclientplayer.elytraRotY + (f3 - abstractclientplayer.elytraRotY) * 0.1F;
               abstractclientplayer.elytraRotZ = abstractclientplayer.elytraRotZ + (f1 - abstractclientplayer.elytraRotZ) * 0.1F;
               this.leftWing.xRot = abstractclientplayer.elytraRotX;
               this.leftWing.yRot = abstractclientplayer.elytraRotY;
               this.leftWing.zRot = abstractclientplayer.elytraRotZ;
            } else {
               this.leftWing.xRot = f;
               this.leftWing.zRot = f1;
               this.leftWing.yRot = f3;
            }

            this.rightWing.yRot = -this.leftWing.yRot;
            this.rightWing.y = this.leftWing.y;
            this.rightWing.xRot = this.leftWing.xRot;
            this.rightWing.zRot = -this.leftWing.zRot;
         }
      };
   }

   public void render(
      PoseStack p_116951_,
      MultiBufferSource p_116952_,
      int p_116953_,
      T p_116954_,
      float p_116955_,
      float p_116956_,
      float p_116957_,
      float p_116958_,
      float p_116959_,
      float p_116960_
   ) {
      ItemStack itemstack = p_116954_.getItemBySlot(EquipmentSlot.CHEST);
      if (this.shouldRender(itemstack, p_116954_)) {
         ResourceLocation resourcelocation;
         if (p_116954_.getUnderlyingPlayer() instanceof AbstractClientPlayer clientPlayer) {
            if (clientPlayer.getSkin().elytraTexture() != null) {
               resourcelocation = clientPlayer.getSkin().elytraTexture();
            } else if (TransfurCapeLayer.getCloakTextureLocation(p_116954_) != null && clientPlayer.isModelPartShown(PlayerModelPart.CAPE)) {
               resourcelocation = TransfurCapeLayer.getCloakTextureLocation(p_116954_);
            } else {
               resourcelocation = this.getElytraTexture(itemstack, p_116954_);
            }
         } else {
            resourcelocation = this.getElytraTexture(itemstack, p_116954_);
         }

         p_116951_.pushPose();
         p_116951_.translate(0.0, 0.0 + (double)((12.0F - ((AdvancedHumanoidModel)this.getParentModel()).getAnimator(p_116954_).legLength) / 8.0F), 0.125);
         ((AdvancedHumanoidModel)this.getParentModel()).copyPropertiesTo(this.elytraModel);
         this.elytraModel.setupAnim(p_116954_, p_116955_, p_116956_, p_116958_, p_116959_, p_116960_);
         VertexConsumer vertexconsumer = ItemRenderer.getArmorFoilBuffer(p_116952_, RenderType.armorCutoutNoCull(resourcelocation), itemstack.hasFoil());
         this.elytraModel.renderToBuffer(p_116951_, vertexconsumer, p_116953_, OverlayTexture.NO_OVERLAY, -1);
         p_116951_.popPose();
      }
   }

   public boolean shouldRender(ItemStack stack, T entity) {
      return stack.getItem() == Items.ELYTRA;
   }

   public ResourceLocation getElytraTexture(ItemStack stack, T entity) {
      return WINGS_LOCATION;
   }
}

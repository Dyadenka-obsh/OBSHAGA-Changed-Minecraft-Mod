package net.ltxprogrammer.changed.mixin.render;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.Nullable;
import net.ltxprogrammer.changed.client.LivingEntityRendererExtender;
import net.ltxprogrammer.changed.client.renderer.accessory.WornExoskeletonRenderer;
import net.ltxprogrammer.changed.client.renderer.layers.AccessoryLayer;
import net.ltxprogrammer.changed.client.tfanimations.TransfurAnimator;
import net.ltxprogrammer.changed.entity.robot.Exoskeleton;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({LivingEntityRenderer.class})
public abstract class LivingEntityRendererMixin<T extends LivingEntity, M extends EntityModel<T>> implements LivingEntityRendererExtender<T, M> {
   @Shadow
   @Final
   public List<RenderLayer<T, M>> layers;
   @Shadow
   protected M model;
   @Unique
   private final List<RenderLayer<T, M>> backupLayers = new ArrayList<>();

   @Shadow
   protected abstract boolean isBodyVisible(T var1);

   @Shadow
   public abstract M getModel();

   @Shadow
   @Nullable
   protected abstract RenderType getRenderType(T var1, boolean var2, boolean var3, boolean var4);

   @Shadow
   protected abstract float getWhiteOverlayProgress(T var1, float var2);

   @Shadow
   protected abstract float getAttackAnim(T var1, float var2);

   @Unique
   private void prepareLayers(T entity) {
      if (TransfurAnimator.isCapturing()) {
         this.backupLayers.addAll(this.layers);
         this.layers.clear();
         this.backupLayers.stream().filter(TransfurAnimator::isLayerAllowed).forEach(this.layers::add);
      }
   }

   @Unique
   private void unprepareLayers(T entity) {
      if (TransfurAnimator.isCapturing()) {
         this.layers.clear();
         this.layers.addAll(this.backupLayers);
         this.backupLayers.clear();
      }
   }

   @Override
   public void directRender(T entity, float yRot, float partialTicks, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight) {
      this.prepareLayers(entity);
      this.model.attackTime = this.getAttackAnim(entity, partialTicks);
      this.model.riding = false;
      this.model.young = entity.isBaby();
      this.model.setupAnim(entity, 0.0F, 0.0F, (float)entity.tickCount + partialTicks, 0.0F, 0.0F);
      boolean bodyVisible = this.isBodyVisible(entity);
      boolean shouldBeVisible = !bodyVisible && !entity.isInvisibleTo(Minecraft.getInstance().player);
      boolean shouldGlow = Minecraft.getInstance().shouldEntityAppearGlowing(entity);
      RenderType renderType = this.getRenderType(entity, bodyVisible, shouldBeVisible, shouldGlow);
      if (renderType != null) {
         int overlay = LivingEntityRenderer.getOverlayCoords(entity, this.getWhiteOverlayProgress(entity, partialTicks));
         this.model.renderToBuffer(poseStack, bufferSource.getBuffer(renderType), packedLight, overlay, -1);
      }

      for (RenderLayer<T, M> layer : this.layers) {
         layer.render(poseStack, bufferSource, packedLight, entity, 0.0F, 0.0F, partialTicks, 0.0F, 0.0F, 0.0F);
      }

      this.unprepareLayers(entity);
   }

   @Inject(
      method = {"render(Lnet/minecraft/world/entity/LivingEntity;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V"},
      at = {@At(
         value = "INVOKE",
         target = "Lcom/mojang/blaze3d/vertex/PoseStack;pushPose()V"
      )}
   )
   public void beforeRender(T entity, float yRot, float partialTicks, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, CallbackInfo ci) {
      this.prepareLayers(entity);
   }

   @Inject(
      method = {"render(Lnet/minecraft/world/entity/LivingEntity;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V"},
      at = {@At(
         value = "INVOKE",
         target = "Lcom/mojang/blaze3d/vertex/PoseStack;popPose()V"
      )}
   )
   public void afterRender(T entity, float yRot, float partialTicks, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, CallbackInfo ci) {
      this.unprepareLayers(entity);
   }

   @Inject(
      method = {"setupRotations"},
      at = {@At("HEAD")}
   )
   protected void setupModdedPose(T entity, PoseStack poseStack, float p_115319_, float p_115320_, float p_115321_, float scale, CallbackInfo ci) {
      Exoskeleton.getEntityExoskeleton(entity).ifPresent(pair -> AccessoryLayer.getRenderer((ItemLike)pair.getSecond()).ifPresent(renderer -> {
            if (renderer instanceof WornExoskeletonRenderer exoRenderer) {
               exoRenderer.getModel().animateWearerPose(entity, this.model, poseStack, (ItemStack)pair.getFirst());
            }
         }));
   }
}

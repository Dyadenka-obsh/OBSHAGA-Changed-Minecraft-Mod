package net.ltxprogrammer.changed.mixin.render;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import java.util.Map;
import net.ltxprogrammer.changed.ability.AbstractAbility;
import net.ltxprogrammer.changed.ability.GrabEntityAbilityInstance;
import net.ltxprogrammer.changed.ability.IAbstractChangedEntity;
import net.ltxprogrammer.changed.client.ChangedClient;
import net.ltxprogrammer.changed.client.animations.AnimationContainer;
import net.ltxprogrammer.changed.client.renderer.AdvancedHumanoidRenderer;
import net.ltxprogrammer.changed.client.renderer.layers.PlayerLayerWrapper;
import net.ltxprogrammer.changed.entity.LivingEntityDataExtension;
import net.ltxprogrammer.changed.entity.animation.AnimationCategory;
import net.ltxprogrammer.changed.init.ChangedAbilities;
import net.ltxprogrammer.changed.init.ChangedEntityRenderers;
import net.ltxprogrammer.changed.process.ProcessTransfur;
import net.ltxprogrammer.changed.util.EntityUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.resources.PlayerSkin;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.LevelReader;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({EntityRenderDispatcher.class})
public abstract class EntityRenderDispatcherMixin {
   @Shadow
   public Map<EntityType<?>, EntityRenderer<?>> renderers;

   @Shadow
   private static void renderShadow(
      PoseStack p_114458_, MultiBufferSource p_114459_, Entity p_114460_, float p_114461_, float p_114462_, LevelReader p_114463_, float p_114464_
   ) {
   }

   @Shadow
   public abstract <T extends Entity> EntityRenderer<? super T> getRenderer(T var1);

   @Shadow(
      remap = false
   )
   public abstract Map<PlayerSkin.Model, EntityRenderer<? extends Player>> getSkinMap();

   @Inject(
      method = {"render"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/entity/EntityRenderer;render(Lnet/minecraft/world/entity/Entity;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V"
      )}
   )
   public <E extends Entity> void adjustRiderOffset(
      E entity,
      double camX,
      double camY,
      double camZ,
      float p_114389_,
      float partialTicks,
      PoseStack poseStack,
      MultiBufferSource buffers,
      int p_114393_,
      CallbackInfo callback
   ) {
      if (Minecraft.getInstance().cameraEntity instanceof LivingEntity livingEntity && IAbstractChangedEntity.forEither(livingEntity) != null) {
         if (entity.getVehicle() == Minecraft.getInstance().cameraEntity && Minecraft.getInstance().options.getCameraType().isFirstPerson()) {
            double yRot = Math.toRadians((double)Mth.rotLerp(partialTicks, livingEntity.yBodyRotO, livingEntity.yBodyRot));
            poseStack.translate(Math.sin(yRot) * 0.5, 0.0, -Math.cos(yRot) * 0.5);
         }

         return;
      }
   }

   @Inject(
      method = {"render"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/entity/EntityRenderer;render(Lnet/minecraft/world/entity/Entity;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V"
      )}
   )
   public <E extends Entity> void animateOffset(
      E entity,
      double camX,
      double camY,
      double camZ,
      float p_114389_,
      float partialTicks,
      PoseStack poseStack,
      MultiBufferSource buffers,
      int p_114393_,
      CallbackInfo callback
   ) {
      if (entity instanceof LivingEntity livingEntity) {
         AnimationContainer.getForEntity(livingEntity)
            .flatMap(container -> container.getAnimationSafe(AnimationCategory.PROP))
            .ifPresent(
               instance -> {
                  if (!instance.isDone()) {
                     LivingEntity parent = instance.getParentEntity();
                     if (parent != null) {
                        double dx = Mth.lerp((double)partialTicks, parent.xOld, parent.getX())
                           - Mth.lerp((double)partialTicks, livingEntity.xOld, livingEntity.getX());
                        double dy = Mth.lerp((double)partialTicks, parent.yOld, parent.getY())
                           - Mth.lerp((double)partialTicks, livingEntity.yOld, livingEntity.getY());
                        double dz = Mth.lerp((double)partialTicks, parent.zOld, parent.getZ())
                           - Mth.lerp((double)partialTicks, livingEntity.zOld, livingEntity.getZ());
                        float dYBodyRot = Mth.lerp(partialTicks, parent.yBodyRotO, parent.yBodyRot)
                           - Mth.lerp(partialTicks, livingEntity.yBodyRotO, livingEntity.yBodyRot);
                        double transition = (double)instance.computeTransition(partialTicks);
                        poseStack.translate(Mth.lerp(transition, dx, 0.0), Mth.lerp(transition, dy, 0.0), Mth.lerp(transition, dz, 0.0));
                        poseStack.mulPose(Axis.YP.rotationDegrees(-dYBodyRot));
                     }
                  }
               }
            );
      }
   }

   @WrapOperation(
      method = {"render"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/entity/EntityRenderDispatcher;renderShadow(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;Lnet/minecraft/world/entity/Entity;FFLnet/minecraft/world/level/LevelReader;F)V"
      )}
   )
   public <E extends Entity> void maybeRenderShadow(
      PoseStack stack,
      MultiBufferSource blockpos,
      E entity,
      float shadowStrength,
      float partialTicks,
      LevelReader level,
      float radius,
      Operation<Void> original
   ) {
      if (!ChangedClient.isRenderingWaveVision()) {
         label24: {
            if (entity instanceof LivingEntityDataExtension ext && ext.getGrabbedBy() != null) {
               GrabEntityAbilityInstance grabAbility = AbstractAbility.getAbilityInstance(
                  ext.getGrabbedBy(), (AbstractAbility<GrabEntityAbilityInstance>)ChangedAbilities.GRAB_ENTITY_ABILITY.get()
               );
               if (grabAbility != null && !grabAbility.grabbedHasControl) {
                  return;
               }
               break label24;
            }

            if (entity instanceof LivingEntity living) {
               GrabEntityAbilityInstance grabAbility = AbstractAbility.getAbilityInstance(
                  living, (AbstractAbility<GrabEntityAbilityInstance>)ChangedAbilities.GRAB_ENTITY_ABILITY.get()
               );
               if (grabAbility != null && grabAbility.grabbedHasControl) {
                  return;
               }
            }
         }

         ProcessTransfur.ifPlayerTransfurred(EntityUtil.playerOrNull(entity), variant -> {
            float morph = variant.getMorphProgression(partialTicks);
            float morphRadius = Mth.lerp(morph, radius, this.getRenderer(variant.getChangedEntity()).shadowRadius);
            original.call(new Object[]{stack, blockpos, entity, shadowStrength, partialTicks, level, morphRadius});
         }, () -> original.call(new Object[]{stack, blockpos, entity, shadowStrength, partialTicks, level, radius}));
      }
   }

   @Inject(
      method = {"getRenderer"},
      at = {@At("HEAD")},
      cancellable = true
   )
   public <E extends Entity> void getRendererOrOverridden(E entity, CallbackInfoReturnable<EntityRenderer<? super E>> callback) {
      ChangedEntityRenderers.getComplexRenderer(entity).ifPresent(callback::setReturnValue);
   }

   @Inject(
      method = {"onResourceManagerReload"},
      at = {@At("RETURN")}
   )
   public void copyPlayerLayers(ResourceManager resources, CallbackInfo ci) {
      this.getSkinMap()
         .forEach(
            (skinModel, renderer) -> {
               String name = skinModel == PlayerSkin.Model.SLIM ? "slim" : "default";
               if (name.equals("default") && renderer instanceof LivingEntityRenderer<?, ?> playerRenderer) {
                  playerRenderer.layers
                     .stream()
                     .filter(PlayerLayerWrapper::isWrappable)
                     .forEach(layer -> ChangedEntityRenderers.getCopyPlayerLayers().forEach(type -> {
                           if (this.renderers.get(type) instanceof AdvancedHumanoidRenderer<?, ?> advanced) {
                              advanced.wrapLayer((RenderLayer<?, ?>)layer);
                           }
                        }));
               }

               if (renderer instanceof LivingEntityRenderer<?, ?> playerRenderer) {
                  playerRenderer.layers
                     .stream()
                     .filter(PlayerLayerWrapper::isWrappable)
                     .forEach(layer -> ChangedEntityRenderers.getComplexRenderers(name).forEach(type -> {
                           if (type instanceof AdvancedHumanoidRenderer<?, ?> advanced) {
                              advanced.wrapLayer(layer);
                           }
                        }));
               }
            }
         );
   }

   @WrapMethod(
      method = {"renderHitbox"}
   )
   private static void orRenderOverlayingHitbox(
      PoseStack poseStack, VertexConsumer buffer, Entity entity, float partialTick, float red, float green, float blue, Operation<Void> original
   ) {
      if (entity instanceof LivingEntity livingEntity) {
         original.call(new Object[]{poseStack, buffer, EntityUtil.maybeGetOverlaying(livingEntity), partialTick, red, green, blue});
      } else {
         original.call(new Object[]{poseStack, buffer, entity, partialTick, red, green, blue});
      }
   }
}

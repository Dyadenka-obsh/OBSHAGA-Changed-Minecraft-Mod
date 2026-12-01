package net.ltxprogrammer.changed.mixin.render;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.datafixers.util.Pair;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import net.ltxprogrammer.changed.Changed;
import net.ltxprogrammer.changed.ability.AbstractAbility;
import net.ltxprogrammer.changed.ability.GrabEntityAbilityInstance;
import net.ltxprogrammer.changed.client.ChangedClient;
import net.ltxprogrammer.changed.client.ChangedShaders;
import net.ltxprogrammer.changed.client.latexparticles.SetupContext;
import net.ltxprogrammer.changed.entity.LivingEntityDataExtension;
import net.ltxprogrammer.changed.init.ChangedAbilities;
import net.ltxprogrammer.changed.process.ProcessTransfur;
import net.ltxprogrammer.changed.util.EntityUtil;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.server.packs.resources.ResourceProvider;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.common.NeoForgeMod;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.fml.ModLoader;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@OnlyIn(Dist.CLIENT)
@Mixin({GameRenderer.class})
public abstract class GameRendererMixin {
   @Shadow
   @Final
   private Map<String, ShaderInstance> shaders;
   @Shadow
   @Final
   private Camera mainCamera;
   @Shadow
   @Final
   private Minecraft minecraft;

   @Shadow
   public abstract LightTexture lightTexture();

   @Shadow
   public abstract boolean isPanoramicMode();

   @Inject(
      method = {"getNightVisionScale"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void getNightVisionScale(LivingEntity livingEntity, float p_109110_, CallbackInfoReturnable<Float> callback) {
      ProcessTransfur.ifPlayerTransfurred(EntityUtil.playerOrNull(livingEntity), variant -> {
         if (variant.visionType.test(MobEffects.NIGHT_VISION)) {
            callback.setReturnValue(1.0F);
         }

         if (variant.getParent().getBreatheMode().canBreatheWater() && livingEntity.isEyeInFluidType((FluidType)NeoForgeMod.WATER_TYPE.value())) {
            callback.setReturnValue(0.85F);
         }
      });
   }

   @Inject(
      method = {"bobView"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void bobView(PoseStack pose, float partialTicks, CallbackInfo callback) {
      ProcessTransfur.ifPlayerTransfurred(EntityUtil.playerOrNull(Minecraft.getInstance().getCameraEntity()), variant -> {
         if (variant.getEntityShape().isLegless()) {
            callback.cancel();
         }
      });
   }

   @Inject(
      method = {"reloadShaders"},
      at = {@At("RETURN")}
   )
   public void reloadChangedShaders(ResourceProvider resourceManager, CallbackInfo callback) {
      if (net.neoforged.fml.ModLoader.hasErrors()) {
         Changed.LOGGER.error("Refusing to load shaders due to invalid loading state");
      } else {
         List<Pair<ShaderInstance, Consumer<ShaderInstance>>> shaderInstances = new ArrayList<>();

         try {
            ChangedShaders.reloadShaders(resourceManager, shaderInstances::add);
         } catch (IOException var5) {
            shaderInstances.forEach(instance -> ((ShaderInstance)instance.getFirst()).close());
            throw new RuntimeException("could not reload changed shaders", var5);
         }

         shaderInstances.forEach(pair -> {
            ShaderInstance instance = (ShaderInstance)pair.getFirst();
            this.shaders.put(instance.getName(), instance);
            ((Consumer)pair.getSecond()).accept(instance);
         });
      }
   }

   @WrapOperation(
      method = {"renderLevel"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/Minecraft;getCameraEntity()Lnet/minecraft/world/entity/Entity;"
      )},
      require = 0
   )
   public Entity overrideGrabbedEntity(Minecraft instance, Operation<Entity> original) {
      Entity entity = (Entity)original.call(new Object[]{instance});
      if (entity instanceof LivingEntityDataExtension ext && ext.getGrabbedBy() != null) {
         return (Entity)AbstractAbility.<GrabEntityAbilityInstance>getAbilityInstanceSafe(
               ext.getGrabbedBy(), (AbstractAbility<GrabEntityAbilityInstance>)ChangedAbilities.GRAB_ENTITY_ABILITY.get()
            )
            .map(ability -> ability.grabbedHasControl ? ability.grabbedEntity : null)
            .orElseGet(ext::getGrabbedBy);
      }

      return entity instanceof LivingEntity livingEntity
         ? AbstractAbility.<GrabEntityAbilityInstance>getAbilityInstanceSafe(
               livingEntity, (AbstractAbility<GrabEntityAbilityInstance>)ChangedAbilities.GRAB_ENTITY_ABILITY.get()
            )
            .map(ability -> ability.grabbedHasControl ? (Entity)ability.grabbedEntity : null)
            .orElse(entity)
         : entity;
   }

   @Inject(
      method = {"renderItemInHand"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/LightTexture;turnOffLightLayer()V"
      )}
   )
   public void hookFirstPersonParticles(Camera camera, float partialTicks, org.joml.Matrix4f modelViewMatrix, CallbackInfo ci) {
      PoseStack pose = new PoseStack();
      pose.mulPose(modelViewMatrix);
      ChangedClient.particleSystem.getOrThrow().render(pose, this.lightTexture(), camera, partialTicks, null, SetupContext.FIRST_PERSON);
   }
}

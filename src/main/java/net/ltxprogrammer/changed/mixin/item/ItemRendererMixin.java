package net.ltxprogrammer.changed.mixin.item;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import net.ltxprogrammer.changed.item.SpecializedItemRendering;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.ItemModelShaper;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin({ItemRenderer.class})
public abstract class ItemRendererMixin implements ResourceManagerReloadListener {
   @Shadow
   @Final
   private Minecraft minecraft;
   @Unique
   private ItemStack cachedStack;
   @Unique
   private Level cachedLevel;
   @Unique
   private LivingEntity cachedEntity;
   @Unique
   private int cachedSeed;

   @Shadow
   public abstract ItemModelShaper getItemModelShaper();

   @WrapMethod(
      method = {"getModel"}
   )
   public BakedModel cacheOverrideParams(ItemStack stack, Level level, LivingEntity entity, int seed, Operation<BakedModel> original) {
      this.cachedStack = stack;
      this.cachedLevel = level;
      this.cachedEntity = entity;
      this.cachedSeed = seed;
      return (BakedModel)original.call(new Object[]{stack, level, entity, seed});
   }

   @WrapOperation(
      method = {"render"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/neoforged/neoforge/client/ClientHooks;handleCameraTransforms(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/resources/model/BakedModel;Lnet/minecraft/world/item/ItemDisplayContext;Z)Lnet/minecraft/client/resources/model/BakedModel;",
         remap = false
      )}
   )
   public BakedModel getOverriddenModel(
      PoseStack poseStack,
      BakedModel model,
      ItemDisplayContext cameraTransformType,
      boolean applyLeftHandTransform,
      Operation<BakedModel> original,
      @Local(argsOnly = true) ItemStack stack
   ) {
      if (stack.getItem() instanceof SpecializedItemRendering special) {
         net.minecraft.client.resources.model.ModelResourceLocation modelName = special.getModelLocation(stack, cameraTransformType);
         if (modelName != null) {
            BakedModel newModel = this.getItemModelShaper().getModelManager().getModel(modelName);
            if (newModel != model && this.cachedStack == stack) {
               ClientLevel clientlevel = this.cachedLevel instanceof ClientLevel ? (ClientLevel)this.cachedLevel : null;
               newModel = newModel.getOverrides().resolve(newModel, stack, clientlevel, this.cachedEntity, this.cachedSeed);
            }

            model = newModel;
         }
      }

      return (BakedModel)original.call(new Object[]{poseStack, model, cameraTransformType, applyLeftHandTransform});
   }
}

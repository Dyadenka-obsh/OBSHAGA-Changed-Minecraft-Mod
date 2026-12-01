package net.ltxprogrammer.changed.mixin.render;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.ltxprogrammer.changed.client.ChangedClient;
import net.ltxprogrammer.changed.client.WaveVisionRenderer;
import net.ltxprogrammer.changed.init.ChangedTags;
import net.minecraft.client.renderer.block.BlockModelShaper;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin({BlockRenderDispatcher.class})
public abstract class BlockRenderDispatcherMixin {
   @WrapMethod(
      method = {"getBlockModel"}
   )
   public BakedModel maybeWrapBlockModelForWaveVision(BlockState state, Operation<BakedModel> original) {
      if (!ChangedClient.shouldBeRenderingWaveVision()) {
         return (BakedModel)original.call(new Object[]{state});
      } else {
         return (BakedModel)(state.is(ChangedTags.Blocks.CRYSTALLINE)
            ? new WaveVisionRenderer.WrappedModel((BakedModel)original.call(new Object[]{state}))
            : (BakedModel)original.call(new Object[]{state}));
      }
   }

   @WrapOperation(
      method = {"renderBreakingTexture(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/BlockAndTintGetter;Lcom/mojang/blaze3d/vertex/PoseStack;Lcom/mojang/blaze3d/vertex/VertexConsumer;Lnet/neoforged/neoforge/client/model/data/ModelData;)V"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/block/BlockModelShaper;getBlockModel(Lnet/minecraft/world/level/block/state/BlockState;)Lnet/minecraft/client/resources/model/BakedModel;"
      )}
   )
   public BakedModel maybeWrapBlockModelForWaveVision(BlockModelShaper instance, BlockState state, Operation<BakedModel> original) {
      if (!ChangedClient.shouldBeRenderingWaveVision()) {
         return (BakedModel)original.call(new Object[]{instance, state});
      } else {
         return (BakedModel)(state.is(ChangedTags.Blocks.CRYSTALLINE)
            ? new WaveVisionRenderer.WrappedModel((BakedModel)original.call(new Object[]{instance, state}))
            : (BakedModel)original.call(new Object[]{instance, state}));
      }
   }
}

package net.ltxprogrammer.changed.mixin.client;

import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.BufferBuilder;
import java.util.List;
import java.util.Map;
import net.ltxprogrammer.changed.client.ChangedClient;
import net.ltxprogrammer.changed.entity.latex.LatexType;
import net.ltxprogrammer.changed.init.ChangedLatexTypes;
import net.ltxprogrammer.changed.world.LatexCoverGetter;
import net.ltxprogrammer.changed.world.LatexCoverState;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.SectionBufferBuilderPack;
import net.minecraft.client.renderer.chunk.RenderChunk;
import net.minecraft.client.renderer.chunk.RenderChunkRegion;
import net.minecraft.client.renderer.chunk.SectionCompiler;
import net.minecraft.client.renderer.chunk.SectionCompiler.Results;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.neoforged.neoforge.client.event.AddSectionGeometryEvent.AdditionalSectionRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(SectionCompiler.class)
public abstract class ChunkRenderDispatcherMixin {
   @Shadow
   private BufferBuilder getOrBeginLayer(
      Map<RenderType, BufferBuilder> bufferLayers,
      SectionBufferBuilderPack sectionBufferBuilderPack,
      RenderType renderType
   ) {
      throw new AssertionError();
   }

   @Inject(
      method = "compile(Lnet/minecraft/core/SectionPos;Lnet/minecraft/client/renderer/chunk/RenderChunkRegion;Lcom/mojang/blaze3d/vertex/VertexSorting;Lnet/minecraft/client/renderer/SectionBufferBuilderPack;Ljava/util/List;)Lnet/minecraft/client/renderer/chunk/SectionCompiler$Results;",
      at = @At(
         value = "INVOKE",
         target = "Lnet/neoforged/neoforge/client/ClientHooks;addAdditionalGeometry(Ljava/util/List;Ljava/util/function/Function;Lnet/minecraft/client/renderer/chunk/RenderChunkRegion;Lcom/mojang/blaze3d/vertex/PoseStack;)V"
      )
   )
   private void compileLatexCovers(
      SectionPos sectionPos,
      RenderChunkRegion region,
      com.mojang.blaze3d.vertex.VertexSorting vertexSorting,
      SectionBufferBuilderPack sectionBufferBuilderPack,
      List<AdditionalSectionRenderer> additionalRenderers,
      CallbackInfoReturnable<Results> cir,
      @Local Map<RenderType, BufferBuilder> bufferLayers,
      @Local RandomSource randomSource
   ) {
      LatexCoverGetter coverGetter = LatexCoverGetter.extend(region, fetchPos -> {
         int cx = SectionPos.blockToSectionCoord(fetchPos.getX());
         int cz = SectionPos.blockToSectionCoord(fetchPos.getZ());
         if (cx < region.minChunkX || cx >= region.minChunkX + 3 || cz < region.minChunkZ || cz >= region.minChunkZ + 3) {
            return ((LatexType.None)ChangedLatexTypes.NONE.get()).defaultCoverState();
         }
         RenderChunk chunk = region.chunks[RenderChunkRegion.index(region.minChunkX, region.minChunkZ, cx, cz)];
         if (chunk == null) {
            return ((LatexType.None)ChangedLatexTypes.NONE.get()).defaultCoverState();
         }
         LevelChunk levelChunk = ((RenderChunkAccessor)(Object)chunk).getWrapped();
         return levelChunk == null ? ((LatexType.None)ChangedLatexTypes.NONE.get()).defaultCoverState() : LatexCoverState.getAt(levelChunk, fetchPos);
      });

      BlockPos minPos = sectionPos.origin();
      BlockPos maxPos = minPos.offset(15, 15, 15);
      for (BlockPos blockPos : BlockPos.betweenClosed(minPos, maxPos)) {
         LatexCoverState coverState = coverGetter.getLatexCover(blockPos);
         if (!coverState.isPresent()) {
            continue;
         }

         BlockState blockState = region.getBlockState(blockPos);
         RenderType renderType = ChangedClient.latexCoveredBlocksRenderer.get().getRenderType(coverState);
         BufferBuilder bufferBuilder = this.getOrBeginLayer(bufferLayers, sectionBufferBuilderPack, renderType);
         ChangedClient.latexCoveredBlocksRenderer.get().tesselate(
            region,
            coverGetter,
            blockPos,
            bufferBuilder,
            blockState,
            coverState,
            randomSource
         );
      }
   }
}

package net.ltxprogrammer.changed.mixin.compatibility.Sodium;

import com.llamalad7.mixinextras.sugar.Local;
import java.util.HashMap;
import java.util.Map;
import net.caffeinemc.mods.sodium.client.render.chunk.RenderSection;
import net.caffeinemc.mods.sodium.client.render.chunk.compile.ChunkBuildBuffers;
import net.caffeinemc.mods.sodium.client.render.chunk.compile.ChunkBuildContext;
import net.caffeinemc.mods.sodium.client.render.chunk.compile.ChunkBuildOutput;
import net.caffeinemc.mods.sodium.client.render.chunk.compile.tasks.ChunkBuilderMeshingTask;
import net.caffeinemc.mods.sodium.client.render.chunk.compile.tasks.ChunkBuilderTask;
import net.caffeinemc.mods.sodium.client.render.chunk.terrain.material.DefaultMaterials;
import net.caffeinemc.mods.sodium.client.render.chunk.terrain.material.Material;
import net.caffeinemc.mods.sodium.client.render.chunk.vertex.format.ChunkVertexEncoder.Vertex;
import net.caffeinemc.mods.sodium.client.util.task.CancellationToken;
import net.caffeinemc.mods.sodium.client.world.LevelSlice;
import net.ltxprogrammer.changed.block.LatexCoveringSource;
import net.ltxprogrammer.changed.client.ChangedClient;
import net.ltxprogrammer.changed.extension.sodium.OptimizedVertexBuilder;
import net.ltxprogrammer.changed.extension.sodium.WorldSliceExtension;
import net.ltxprogrammer.changed.world.LatexCoverGetter;
import net.ltxprogrammer.changed.world.LatexCoverState;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.chunk.VisGraph;
import net.minecraft.core.BlockPos;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(
   value = {ChunkBuilderMeshingTask.class},
   remap = false
)
public abstract class ChunkRenderRebuildTaskMixin extends ChunkBuilderTask<ChunkBuildOutput> {
   protected ChunkRenderRebuildTaskMixin(RenderSection render, int submitTime, org.joml.Vector3dc absoluteCameraPos) {
      super(render, submitTime, absoluteCameraPos);
   }

   @Unique
   public LatexCoverState getLatexCoverState(LevelSlice slice, BlockPos blockPos) {
      if ((Object)slice instanceof WorldSliceExtension ext) {
         return ext.getLatexCoverState(blockPos);
      } else {
         throw new IllegalStateException("LevelSlice not extended");
      }
   }

   @Inject(
      method = {"execute(Lnet/caffeinemc/mods/sodium/client/render/chunk/compile/ChunkBuildContext;Lnet/caffeinemc/mods/sodium/client/util/task/CancellationToken;)Lnet/caffeinemc/mods/sodium/client/render/chunk/compile/ChunkBuildOutput;"},
      at = {@At(
         value = "INVOKE",
         target = "Lit/unimi/dsi/fastutil/objects/Reference2ReferenceOpenHashMap;<init>()V"
      )}
   )
   public void addChangedSteps(
      ChunkBuildContext buildContext, CancellationToken cancellationToken, CallbackInfoReturnable<Object> cir, @Local VisGraph occluder
   ) {
      ChunkBuildBuffers buffers = buildContext.buffers;
      LevelSlice slice = buildContext.cache.getWorldSlice();
      MutableBlockPos blockPos = new MutableBlockPos();
      new MutableBlockPos();
      Vertex[] vertices = Vertex.uninitializedQuad();
      Map<RenderType, OptimizedVertexBuilder> builderCache = new HashMap<>();
      RandomSource random = RandomSource.create();
      int minX = this.render.getOriginX();
      int minY = this.render.getOriginY();
      int minZ = this.render.getOriginZ();
      int maxX = minX + 16;
      int maxY = minY + 16;
      int maxZ = minZ + 16;

      for (int y = minY; y < maxY; y++) {
         if (cancellationToken.isCancelled()) {
            return;
         }

         for (int z = minZ; z < maxZ; z++) {
            for (int x = minX; x < maxX; x++) {
               blockPos.set(x, y, z);
               BlockState blockState = slice.getBlockState(blockPos);
               if (blockState.getBlock() instanceof LatexCoveringSource source) {
                  source.getLatexCoverState(blockState, blockPos);
               }

               LatexCoverState latexCoverState = this.getLatexCoverState(slice, blockPos);
               if (latexCoverState.isPresent()) {
                  RenderType rendertype = ChangedClient.latexCoveredBlocksRenderer.get().getRenderType(latexCoverState);
                  Material material = DefaultMaterials.forRenderLayer(rendertype);
                  boolean rendered = ChangedClient.latexCoveredBlocksRenderer
                     .get()
                     .tesselate(
                        slice,
                        LatexCoverGetter.extend(slice, fetchPos -> this.getLatexCoverState(slice, fetchPos)),
                        blockPos,
                        builderCache.computeIfAbsent(rendertype, type -> new OptimizedVertexBuilder(vertices, buffers.get(material), material)),
                        blockState,
                        latexCoverState,
                        random
                     );
                  if (rendered) {
                     blockPos.set(x & 15, y & 15, z & 15);
                     occluder.setOpaque(blockPos);
                  }
               }
            }
         }
      }

      builderCache.values().forEach(OptimizedVertexBuilder::flush);
   }
}

package net.ltxprogrammer.changed.client;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.shaders.FogShape;
import com.mojang.blaze3d.shaders.Uniform;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexBuffer;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.logging.LogUtils;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectListIterator;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.Objects;
import net.ltxprogrammer.changed.Changed;
import net.ltxprogrammer.changed.data.MixedTexture;
import net.ltxprogrammer.changed.init.ChangedTextures;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.client.renderer.RenderType.CompositeRenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.chunk.SectionRenderDispatcher.RenderSection;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.SpriteContents;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.metadata.animation.AnimationMetadataSection;
import net.minecraft.client.resources.metadata.texture.TextureMetadataSection;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.client.ChunkRenderTypeSet;
import net.neoforged.neoforge.client.event.ModelEvent.BakingCompleted;
import net.neoforged.neoforge.client.model.BakedModelWrapper;
import net.neoforged.neoforge.client.model.data.ModelData;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.EventBusSubscriber.Bus;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.slf4j.Logger;

public class WaveVisionRenderer {
   public static final Logger LOGGER = LogUtils.getLogger();
   private static final String TEXTURE_SUFFIX = "_wave_resonance";
   private final LevelRenderer levelRenderer;
   private final Minecraft minecraft;
   private final ObjectArrayList<RenderSection> renderChunksInFrustum;
   private final EntityRenderDispatcher entityRenderDispatcher;
   private float waveEffect = 0.0F;
   private static DynamicTexture WAVE_RESONANCE_BLOCK_MASK_TEXTURE = null;
   public static final ResourceLocation WAVE_RESONANCE_BLOCK_MASK = Changed.modResource("wave_resonance_block_mask");
   public static final Vector3f LATEX_RESONANCE_NEUTRAL = new Vector3f(1.0F, 1.0F, 1.0F);

   public WaveVisionRenderer(
      LevelRenderer levelRenderer, Minecraft minecraft, ObjectArrayList<RenderSection> renderChunksInFrustum, EntityRenderDispatcher entityRenderDispatcher
   ) {
      this.levelRenderer = levelRenderer;
      this.minecraft = minecraft;
      this.renderChunksInFrustum = renderChunksInFrustum;
      this.entityRenderDispatcher = entityRenderDispatcher;
   }

   public void prepare(float waveEffect) {
      this.waveEffect = waveEffect;
   }

   public void renderAndSetupFog(ProfilerFiller profiler) {
      profiler.popPush("clear");
      RenderSystem.setShaderFogColor(0.0F, 0.0F, 0.0F);
      RenderSystem.clear(16640, Minecraft.ON_OSX);
      profiler.popPush("fog");
      RenderSystem.setShaderFogStart(12.0F);
      RenderSystem.setShaderFogEnd(48.0F);
      RenderSystem.setShaderFogShape(FogShape.SPHERE);
   }

   private void renderChunkLayer(RenderType renderType, PoseStack poseStack, double camX, double camY, double camZ, Matrix4f projectionMatrix) {
      this.renderChunkLayer(renderType, renderType, poseStack, camX, camY, camZ, projectionMatrix);
   }

   private void renderChunkLayer(
      RenderType renderType, RenderType actualRenderType, PoseStack poseStack, double camX, double camY, double camZ, Matrix4f projectionMatrix
   ) {
      RenderSystem.assertOnRenderThread();
      actualRenderType.setupRenderState();
      this.minecraft.getProfiler().push("filterempty");
      this.minecraft.getProfiler().popPush(() -> "render_" + renderType);
      ObjectListIterator<RenderSection> chunkInfoIterator = this.renderChunksInFrustum.listIterator();
      VertexFormat vertexformat = actualRenderType.format();
      ShaderInstance shader = RenderSystem.getShader();

      for (int k = 0; k < 12; k++) {
         int i = RenderSystem.getShaderTexture(k);
         shader.setSampler("Sampler" + k, i);
      }

      if (shader.MODEL_VIEW_MATRIX != null) {
         shader.MODEL_VIEW_MATRIX.set(poseStack.last().pose());
      }

      if (shader.PROJECTION_MATRIX != null) {
         shader.PROJECTION_MATRIX.set(projectionMatrix);
      }

      if (shader.COLOR_MODULATOR != null) {
         shader.COLOR_MODULATOR.set(RenderSystem.getShaderColor());
      }

      if (shader.FOG_START != null) {
         shader.FOG_START.set(RenderSystem.getShaderFogStart());
      }

      if (shader.FOG_END != null) {
         shader.FOG_END.set(RenderSystem.getShaderFogEnd());
      }

      if (shader.FOG_COLOR != null) {
         shader.FOG_COLOR.set(RenderSystem.getShaderFogColor());
      }

      if (shader.FOG_SHAPE != null) {
         shader.FOG_SHAPE.set(RenderSystem.getShaderFogShape().getIndex());
      }

      if (shader.TEXTURE_MATRIX != null) {
         shader.TEXTURE_MATRIX.set(RenderSystem.getTextureMatrix());
      }

      if (shader.GAME_TIME != null) {
         shader.GAME_TIME.set(RenderSystem.getShaderGameTime());
      }

      RenderSystem.setupShaderLights(shader);
      shader.apply();
      Uniform chunkOffset = shader.CHUNK_OFFSET;
      ObjectListIterator var21 = this.renderChunksInFrustum.iterator();

      while (var21.hasNext()) {
         RenderSection renderChunk = (RenderSection)var21.next();
         if (!renderChunk.getCompiled().isEmpty(renderType)) {
            VertexBuffer vertexbuffer = renderChunk.getBuffer(renderType);
            Objects.requireNonNull(vertexbuffer, () -> "Compiled chunk is missing layer buffer, but is non-empty, for render type " + renderType);
            BlockPos blockpos = renderChunk.getOrigin();
            if (chunkOffset != null) {
               chunkOffset.set(
                  (float)((double)blockpos.getX() - camX), (float)((double)blockpos.getY() - camY), (float)((double)blockpos.getZ() - camZ)
               );
               chunkOffset.upload();
            }

            vertexbuffer.bind();
            vertexbuffer.draw();
         }
      }

      if (chunkOffset != null) {
         chunkOffset.set(0.0F, 0.0F, 0.0F);
      }

      shader.clear();
      VertexBuffer.unbind();
      this.minecraft.getProfiler().pop();
      actualRenderType.clearRenderState();
   }

   public void renderTerrain(ProfilerFiller profiler, PoseStack poseStack, double camX, double camY, double camZ, Matrix4f projectionMatrix) {
      ChangedClient.resetWaveResonance();
      this.renderChunkLayer(RenderType.solid(), ChangedShaders.waveVisionSolid(), poseStack, camX, camY, camZ, projectionMatrix);
      ChangedClient.setWaveResonance(LATEX_RESONANCE_NEUTRAL);
      this.renderChunkLayer(ChangedShaders.waveVisionResonantSolidFixed(), poseStack, camX, camY, camZ, projectionMatrix);
      ChangedClient.resetWaveResonance();
      this.minecraft.getModelManager().getAtlas(TextureAtlas.LOCATION_BLOCKS).setBlurMipmap(false, (Integer)this.minecraft.options.mipmapLevels().get() > 0);
      this.renderChunkLayer(RenderType.cutoutMipped(), ChangedShaders.waveVisionCutoutMipped(), poseStack, camX, camY, camZ, projectionMatrix);
      ChangedClient.setWaveResonance(LATEX_RESONANCE_NEUTRAL);
      this.renderChunkLayer(ChangedShaders.waveVisionResonantCutoutMippedFixed(), poseStack, camX, camY, camZ, projectionMatrix);
      ChangedClient.resetWaveResonance();
      this.minecraft.getModelManager().getAtlas(TextureAtlas.LOCATION_BLOCKS).restoreLastBlurMipmap();
      this.renderChunkLayer(RenderType.cutout(), ChangedShaders.waveVisionCutout(), poseStack, camX, camY, camZ, projectionMatrix);
      ChangedClient.setWaveResonance(LATEX_RESONANCE_NEUTRAL);
      this.renderChunkLayer(ChangedShaders.waveVisionResonantCutoutFixed(), poseStack, camX, camY, camZ, projectionMatrix);
      ChangedClient.resetWaveResonance();
   }

   public void renderBlockEntity() {
   }

   public void renderEntity(Entity entity, double camX, double camY, double camZ, float partialTicks, PoseStack poseStack, MultiBufferSource bufferSource) {
      double x = Mth.lerp((double)partialTicks, entity.xOld, entity.getX());
      double y = Mth.lerp((double)partialTicks, entity.yOld, entity.getY());
      double z = Mth.lerp((double)partialTicks, entity.zOld, entity.getZ());
      float bodyRot = Mth.lerp(partialTicks, entity.yRotO, entity.getYRot());
      this.entityRenderDispatcher
         .render(
            entity, x - camX, y - camY, z - camZ, bodyRot, partialTicks, poseStack, bufferSource, this.entityRenderDispatcher.getPackedLightCoords(entity, partialTicks)
         );
   }

   public int renderEntities(
      ClientLevel level,
      Frustum frustum,
      Camera camera,
      PoseStack poseStack,
      double camX,
      double camY,
      double camZ,
      float partialTicks,
      MultiBufferSource bufferSource,
      Runnable submitDrawCall
   ) {
      int totalEntities = 0;
      ChangedClient.setWaveResonance(LATEX_RESONANCE_NEUTRAL);

      for (Entity entity : level.entitiesForRendering()) {
         if (this.entityRenderDispatcher.shouldRender(entity, frustum, camX, camY, camZ) || entity.hasIndirectPassenger(this.minecraft.player)) {
            BlockPos blockpos = entity.blockPosition();
            if ((level.isOutsideBuildHeight(blockpos.getY()) || this.levelRenderer.isSectionCompiled(blockpos))
               && (entity != camera.getEntity() || camera.isDetached() || camera.getEntity() instanceof LivingEntity && ((LivingEntity)camera.getEntity()).isSleeping())
               && (!(entity instanceof LocalPlayer) || camera.getEntity() == entity || entity == this.minecraft.player && !this.minecraft.player.isSpectator())) {
               totalEntities++;
               if (entity.tickCount == 0) {
                  entity.xOld = entity.getX();
                  entity.yOld = entity.getY();
                  entity.zOld = entity.getZ();
               }

               this.renderEntity(entity, camX, camY, camZ, partialTicks, poseStack, bufferSource);
            }
         }
      }

      submitDrawCall.run();
      ChangedClient.resetWaveResonance();
      return totalEntities;
   }

   private static ResourceLocation resolveResonanceTexture(ResourceLocation originalTexture) {
      return ResourceLocation.fromNamespaceAndPath(originalTexture.getNamespace(), originalTexture.getPath() + "_wave_resonance");
   }

   private static void loadImageIntoMask(NativeImage mask, TextureAtlasSprite originalSprite, Resource resource) throws IOException {
      try (InputStream stream = resource.open();
           NativeImage nativeimage = NativeImage.read(stream)) {
         AnimationMetadataSection animationMetadata = (AnimationMetadataSection)resource.metadata().getSection(AnimationMetadataSection.SERIALIZER).orElse(null);
         SpriteContents contents = originalSprite.contents();

         for (int y = 0; y < contents.height(); y++) {
            for (int x = 0; x < contents.width(); x++) {
               mask.setPixelRGBA(
                  x + originalSprite.getX(),
                  y + originalSprite.getY(),
                  MixedTexture.sampleNearest(nativeimage, animationMetadata, (float)x / (float)contents.width(), (float)y / (float)contents.height())
                     .toInt()
               );
            }
         }
      }
   }

   private static void fillMaskWithDefault(NativeImage mask, TextureAtlasSprite originalSprite) {
      mask.fillRect(originalSprite.getX(), originalSprite.getY(), originalSprite.contents().width(), originalSprite.contents().height(), -1);
   }

   private static void uploadResonanceMask() {
      WAVE_RESONANCE_BLOCK_MASK_TEXTURE.upload();
      ChangedTextures.lateRegisterTexture(WAVE_RESONANCE_BLOCK_MASK, () -> WAVE_RESONANCE_BLOCK_MASK_TEXTURE);
   }

   @EventBusSubscriber(
      value = {Dist.CLIENT},
      bus = Bus.MOD
   )
   public static class ModEvents {
      @SubscribeEvent
      public static void onModelBake(BakingCompleted event) {
         WaveVisionRenderer.LOGGER.info("Creating resonance block mask");
         ResourceManager resources = Minecraft.getInstance().getResourceManager();
         if (event.getModelManager().getAtlas(InventoryMenu.BLOCK_ATLAS) instanceof TextureAtlasExtender ext) {
            NativeImage maskBuilder = new NativeImage(ext.getWidth(), ext.getHeight(), false);
            ext.getSprites().forEach(sprite -> {
               ResourceLocation resonanceMask = MixedTexture.getResourceLocation(WaveVisionRenderer.resolveResonanceTexture(sprite.contents().name()));
               resources.getResource(resonanceMask).ifPresentOrElse(resource -> {
                  try {
                     WaveVisionRenderer.loadImageIntoMask(maskBuilder, sprite, resource);
                     WaveVisionRenderer.LOGGER.debug("Loaded {} into resonance mask", resonanceMask);
                  } catch (IOException var5) {
                     WaveVisionRenderer.fillMaskWithDefault(maskBuilder, sprite);
                  } catch (NullPointerException var6) {
                     WaveVisionRenderer.LOGGER.warn("Resource at {} gave a null InputStream", resonanceMask);
                     WaveVisionRenderer.fillMaskWithDefault(maskBuilder, sprite);
                  }
               }, () -> WaveVisionRenderer.fillMaskWithDefault(maskBuilder, sprite));
            });
            WaveVisionRenderer.LOGGER.info("Resonance block mask created");
            if (WaveVisionRenderer.WAVE_RESONANCE_BLOCK_MASK_TEXTURE != null) {
               WaveVisionRenderer.WAVE_RESONANCE_BLOCK_MASK_TEXTURE.releaseId();
            }

            WaveVisionRenderer.WAVE_RESONANCE_BLOCK_MASK_TEXTURE = new DynamicTexture(maskBuilder);
            if (!RenderSystem.isOnRenderThreadOrInit()) {
               RenderSystem.recordRenderCall(WaveVisionRenderer::uploadResonanceMask);
            } else {
               WaveVisionRenderer.uploadResonanceMask();
            }
         }
      }
   }

   public static class WaveVisionBufferSource extends RenderTypeOverride {
      public WaveVisionBufferSource(MultiBufferSource actualSource) {
         super(actualSource, WaveVisionRenderer.WaveVisionBufferSource::overwriteRenderType);
      }

      public static RenderType overwriteRenderType(RenderType renderType) {
         if (renderType.format() != DefaultVertexFormat.NEW_ENTITY) {
            return renderType;
         } else {
            return renderType instanceof CompositeRenderType composite
               ? composite.state()
                  .textureState
                  .cutoutTexture()
                  .map(
                     texture -> !texture.getPath().contains("dark_latex") && !texture.getPath().contains("phage_latex")
                           ? ChangedShaders.waveVisionEntity(texture)
                           : ChangedShaders.waveVisionEntityResonant(texture, WaveVisionRenderer.LATEX_RESONANCE_NEUTRAL)
                  )
                  .orElse(renderType)
               : renderType;
         }
      }
   }

   public static class WrappedModel extends BakedModelWrapper<BakedModel> {
      public WrappedModel(BakedModel wrapped) {
         super(wrapped);
      }

      public RenderType convertRenderType(@NotNull BlockState state, @NotNull RandomSource rand, @NotNull ModelData data, RenderType renderType) {
         if (renderType == RenderType.solid()) {
            return ChangedShaders.waveVisionResonantSolidFixed();
         } else if (renderType == RenderType.cutout()) {
            return ChangedShaders.waveVisionResonantCutoutFixed();
         } else {
            return renderType == RenderType.cutoutMipped() ? ChangedShaders.waveVisionResonantCutoutMippedFixed() : renderType;
         }
      }

      public RenderType backConvertRenderType(
         @NotNull BlockState state, @Nullable Direction side, @NotNull RandomSource rand, @NotNull ModelData data, RenderType renderType
      ) {
         if (renderType == ChangedShaders.waveVisionResonantSolidFixed()) {
            return RenderType.solid();
         } else if (renderType == ChangedShaders.waveVisionResonantCutoutFixed()) {
            return RenderType.cutout();
         } else {
            return renderType == ChangedShaders.waveVisionResonantCutoutMippedFixed() ? RenderType.cutoutMipped() : renderType;
         }
      }

      @NotNull
      public ChunkRenderTypeSet getRenderTypes(@NotNull BlockState state, @NotNull RandomSource rand, @NotNull ModelData data) {
         return ChangedClient.createRenderTypeSetWithOverride(
            super.getRenderTypes(state, rand, data), renderType -> this.convertRenderType(state, rand, data, renderType)
         );
      }

      @NotNull
      public List<BakedQuad> getQuads(
         @Nullable BlockState state, @Nullable Direction side, @NotNull RandomSource rand, @NotNull ModelData extraData, @Nullable RenderType renderType
      ) {
         return super.getQuads(state, side, rand, extraData, this.backConvertRenderType(state, side, rand, extraData, renderType));
      }
   }
}

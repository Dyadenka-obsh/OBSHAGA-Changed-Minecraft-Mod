package net.ltxprogrammer.changed.mixin.render;

import com.google.common.collect.Queues;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.SheetedDecalTextureGenerator;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexMultiConsumer;
import com.mojang.blaze3d.vertex.PoseStack.Pose;
import com.mojang.math.Axis;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap.Entry;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import it.unimi.dsi.fastutil.objects.ObjectListIterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.Set;
import java.util.SortedSet;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicReference;
import javax.annotation.Nullable;
import net.ltxprogrammer.changed.client.CameraExtender;
import net.ltxprogrammer.changed.client.ChangedClient;
import net.ltxprogrammer.changed.client.WaveVisionRenderer;
import net.ltxprogrammer.changed.extension.ChangedCompatibility;
import net.ltxprogrammer.changed.item.LoopedRecordItem;
import net.ltxprogrammer.changed.util.Cacheable;
import net.ltxprogrammer.changed.util.CameraUtil;
import net.minecraft.Util;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.FogRenderer;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.PostChain;
import net.minecraft.client.renderer.RenderBuffers;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.SectionOcclusionGraph;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.ViewArea;
import net.minecraft.client.renderer.MultiBufferSource.BufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher;
import net.minecraft.client.renderer.chunk.SectionRenderDispatcher;
import net.minecraft.client.renderer.chunk.SectionRenderDispatcher.RenderSection;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.resources.model.ModelBakery;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance.Attenuation;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.SectionPos;
import net.minecraft.server.level.BlockDestructionProgress;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.JukeboxSong;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.JukeboxBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;
import net.neoforged.neoforge.client.ClientHooks;
import net.neoforged.neoforge.client.event.ViewportEvent.ComputeCameraAngles;
import org.joml.Matrix4f;
import org.joml.Vector3d;
import org.slf4j.Logger;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({LevelRenderer.class})
public abstract class LevelRendererMixin {
   @Shadow
   @Final
   private Minecraft minecraft;
   @Shadow
   @Nullable
   private ClientLevel level;
   @Shadow
   private boolean captureFrustum;
   @Shadow
   private Frustum cullingFrustum;
   @Shadow
   @Nullable
   private Frustum capturedFrustum;
   @Shadow
   @Final
   private Vector3d frustumPos;
   @Shadow
   @Final
   private BlockEntityRenderDispatcher blockEntityRenderDispatcher;
   @Shadow
   @Final
   private EntityRenderDispatcher entityRenderDispatcher;
   @Shadow
   private int renderedEntities;
   @Shadow
   private int culledEntities;
   @Shadow
   @Nullable
   private RenderTarget itemEntityTarget;
   @Shadow
   @Nullable
   private RenderTarget weatherTarget;
   @Shadow
   @Nullable
   private RenderTarget entityTarget;
   @Shadow
   @Final
   private RenderBuffers renderBuffers;
   @Shadow
   @Final
   private ObjectArrayList<RenderSection> visibleSections;
   @Shadow
   @Final
   private Long2ObjectMap<SortedSet<BlockDestructionProgress>> destructionProgress;
   @Shadow
   @Final
   private Set<BlockEntity> globalBlockEntities;
   @Shadow
   @Nullable
   private PostChain entityEffect;
   @Shadow
   private int lastViewDistance;
   @Shadow
   private int lastCameraSectionX;
   @Shadow
   private int lastCameraSectionY;
   @Shadow
   private int lastCameraSectionZ;
   @Unique
   private double lastCameraX;
   @Unique
   private double lastCameraY;
   @Unique
   private double lastCameraZ;
   @Shadow
   @Nullable
   private SectionRenderDispatcher sectionRenderDispatcher;
   @Shadow
   @Nullable
   private ViewArea viewArea;
   @Shadow
   @Final
   private SectionOcclusionGraph sectionOcclusionGraph;
   @Shadow
   private double prevCamX;
   @Shadow
   private double prevCamY;
   @Shadow
   private double prevCamZ;
   @Shadow
   private double prevCamRotX;
   @Shadow
   private double prevCamRotY;
   @Shadow
   private boolean generateClouds;
   @Shadow
   @Final
   private static Logger LOGGER;
   @Unique
   private Cacheable<WaveVisionRenderer> waveVisionRendererCache;

   @Unique
   private WaveVisionRenderer getWaveVisionRenderer() {
      if (this.waveVisionRendererCache == null) {
         this.waveVisionRendererCache = Cacheable.of(
            () -> new WaveVisionRenderer((LevelRenderer)(Object)this, this.minecraft, this.visibleSections, this.entityRenderDispatcher)
         );
      }

      return this.waveVisionRendererCache.get();
   }

   @Shadow
   protected abstract void renderSectionLayer(RenderType var1, double var2, double var4, double var6, Matrix4f var8, Matrix4f var9);

   @Shadow
   protected abstract void notifyNearbyEntities(Level var1, BlockPos var2, boolean var3);

   @Shadow
   public abstract void renderSky(Matrix4f var1, Matrix4f var2, float var3, Camera var4, boolean var5, Runnable var6);

   @Shadow
   protected abstract void compileSections(Camera var1);

   @Shadow
   protected abstract void captureFrustum(Matrix4f var1, Matrix4f var2, double var3, double var5, double var7, Frustum var9);

   @Shadow
   protected abstract boolean shouldShowEntityOutlines();

   @Shadow
   public abstract boolean isSectionCompiled(BlockPos var1);

   @Shadow
   protected abstract void renderEntity(Entity var1, double var2, double var4, double var6, float var8, PoseStack var9, MultiBufferSource var10);

   @Shadow
   protected abstract void checkPoseStack(PoseStack var1);

   @Shadow
   protected abstract void renderHitOutline(PoseStack var1, VertexConsumer var2, Entity var3, double var4, double var6, double var8, BlockPos var10, BlockState var11);

   @Shadow
   public abstract void renderClouds(PoseStack var1, Matrix4f var2, Matrix4f var3, float var4, double var5, double var7, double var9);

   @Shadow
   protected abstract void renderSnowAndRain(LightTexture var1, float var2, double var3, double var5, double var7);

   @Shadow
   protected abstract void renderWorldBorder(Camera var1);

   @Shadow
   protected abstract void renderDebug(PoseStack var1, MultiBufferSource var2, Camera var3);

   @Shadow
   protected abstract void applyFrustum(Frustum var1);

   @Shadow
   public abstract void graphicsChanged();

   @WrapOperation(
      method = {"playJukeboxSong"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/resources/sounds/SimpleSoundInstance;forJukeboxSong(Lnet/minecraft/sounds/SoundEvent;Lnet/minecraft/world/phys/Vec3;)Lnet/minecraft/client/resources/sounds/SimpleSoundInstance;"
      )}
   )
   public SimpleSoundInstance orPlayLoopedTrack(
      SoundEvent event, Vec3 position, Operation<SimpleSoundInstance> original, @Local(argsOnly = true) BlockPos pos
   ) {
      if (this.level != null && this.level.getBlockEntity(pos) instanceof JukeboxBlockEntity jbe && jbe.getTheItem().getItem() instanceof LoopedRecordItem) {
         return new SimpleSoundInstance(
            event.getLocation(),
            SoundSource.RECORDS,
            4.0F,
            1.0F,
            SoundInstance.createUnseededRandom(),
            true,
            0,
            Attenuation.LINEAR,
            position.x,
            position.y,
            position.z,
            false
         );
      }

      return (SimpleSoundInstance)original.call(new Object[]{event, position});
   }

   @Inject(
      method = {"prepareCullFrustum"},
      at = {@At("TAIL")}
   )
   public void captureInverseMatrix(Vec3 cameraPosition, Matrix4f frustumMatrix, Matrix4f projectionMatrix, CallbackInfo ci) {
      GameRenderer gameRenderer = Minecraft.getInstance().gameRenderer;
      Camera camera = gameRenderer.getMainCamera();
      Matrix4f viewSpaceToWorldSpace = new Matrix4f();
      viewSpaceToWorldSpace.translate((float)cameraPosition.x, (float)cameraPosition.y, (float)cameraPosition.z);
      float xRot = camera.getXRot() * (float) (Math.PI / 180.0);
      float yRot = (camera.getYRot() + 180.0F) * (float) (Math.PI / 180.0);
      float zRot = ((CameraExtender)camera).getRoll() * (float) (Math.PI / 180.0);
      if (yRot != 0.0F) {
         viewSpaceToWorldSpace.rotate(Axis.YN.rotation(yRot));
      }

      if (xRot != 0.0F) {
         viewSpaceToWorldSpace.rotate(Axis.XN.rotation(xRot));
      }

      if (zRot != 0.0F) {
         viewSpaceToWorldSpace.rotate(Axis.ZN.rotation(zRot));
      }

      CameraUtil.setViewSpaceToWorldSpaceMatrix(viewSpaceToWorldSpace);
   }

   @WrapMethod(
      method = {"setBlockDirty(Lnet/minecraft/core/BlockPos;Z)V"}
   )
   public void ensureChunkIsUpdated(BlockPos blockPos, boolean important, Operation<Void> original) {
      original.call(new Object[]{blockPos, important});
      if (ChangedClient.shouldBeRenderingWaveVision()) {
         for (int z = blockPos.getZ() - 1; z <= blockPos.getZ() + 1; z++) {
            for (int x = blockPos.getX() - 1; x <= blockPos.getX() + 1; x++) {
               for (int y = blockPos.getY() - 1; y <= blockPos.getY() + 1; y++) {
                  this.viewArea.setDirty(SectionPos.blockToSectionCoord(x), SectionPos.blockToSectionCoord(y), SectionPos.blockToSectionCoord(z), important);
               }
            }
         }
      }
   }

   @Inject(
      method = {"allChanged"},
      at = {@At("HEAD")},
      cancellable = true
   )
   public void overrideAllChangedIfWaveVision(CallbackInfo ci) {
      if (ChangedClient.shouldBeRenderingWaveVision()) {
         ci.cancel();
         this.waveVisionAllChanged();
      }
   }

   @Unique
   public void waveVisionAllChanged() {
      if (this.level != null) {
         this.graphicsChanged();
         this.level.clearTintCaches();
         if (this.sectionRenderDispatcher != null && !ChangedCompatibility.shouldIgnoreWaveVisionRenderTypesOutsideOfWaveVision()) {
            this.sectionRenderDispatcher.setLevel(this.level);
         } else {
            this.sectionRenderDispatcher = new SectionRenderDispatcher(
               this.level, (LevelRenderer)(Object)this, Util.backgroundExecutor(), this.renderBuffers,
               this.minecraft.getBlockRenderer(), this.minecraft.getBlockEntityRenderDispatcher()
            );
         }

         this.generateClouds = true;
         ItemBlockRenderTypes.setFancy(Minecraft.useFancyGraphics());
         this.lastViewDistance = this.minecraft.options.getEffectiveRenderDistance();
         if (this.viewArea != null) {
            this.viewArea.releaseAllBuffers();
         }

         this.sectionRenderDispatcher.blockUntilClear();
         synchronized (this.globalBlockEntities) {
            this.globalBlockEntities.clear();
         }

         this.viewArea = new ViewArea(this.sectionRenderDispatcher, this.level, this.minecraft.options.getEffectiveRenderDistance(), (LevelRenderer)(Object)this);
         this.visibleSections.clear();
         Entity entity = this.minecraft.getCameraEntity();
         if (entity != null) {
            this.viewArea.repositionCamera(entity.getX(), entity.getZ());
         }
      }
   }

   @Unique
   private void waveVisionSetupRender(Camera camera, Frustum frustum, boolean frustumExists, boolean isSpectator) {
      Vec3 camPos = camera.getPosition();
      if (this.minecraft.options.getEffectiveRenderDistance() != this.lastViewDistance) {
         this.waveVisionAllChanged();
      }

      this.level.getProfiler().push("camera");
      double playerX = this.minecraft.player.getX();
      double playerY = this.minecraft.player.getY();
      double playerZ = this.minecraft.player.getZ();
      int chunkX = SectionPos.posToSectionCoord(playerX);
      int chunkY = SectionPos.posToSectionCoord(playerY);
      int chunkZ = SectionPos.posToSectionCoord(playerZ);
      if (this.lastCameraSectionX != chunkX || this.lastCameraSectionY != chunkY || this.lastCameraSectionZ != chunkZ) {
         this.lastCameraX = playerX;
         this.lastCameraY = playerY;
         this.lastCameraZ = playerZ;
         this.lastCameraSectionX = chunkX;
         this.lastCameraSectionY = chunkY;
         this.lastCameraSectionZ = chunkZ;
         this.viewArea.repositionCamera(playerX, playerZ);
      }

      this.sectionRenderDispatcher.setCamera(camPos);
      this.level.getProfiler().popPush("cull");
      this.minecraft.getProfiler().popPush("culling");
      this.prevCamX = Math.floor(camPos.x / 8.0);
      this.prevCamY = Math.floor(camPos.y / 8.0);
      this.prevCamZ = Math.floor(camPos.z / 8.0);
      this.minecraft.getProfiler().popPush("update");

      if (!frustumExists) {
         this.sectionOcclusionGraph.update(this.minecraft.smartCull, camera, frustum, this.visibleSections);
         double rotX = Math.floor((double)(camera.getXRot() / 2.0F));
         double rotY = Math.floor((double)(camera.getYRot() / 2.0F));
         if (this.sectionOcclusionGraph.consumeFrustumUpdate() || rotX != this.prevCamRotX || rotY != this.prevCamRotY) {
            this.applyFrustum(new Frustum(frustum).offsetToFullyIncludeCameraCube(8));
            this.prevCamRotX = rotX;
            this.prevCamRotY = rotY;
         }
      }

      this.minecraft.getProfiler().pop();
   }

   @Inject(
      method = {"renderSectionLayer"},
      at = {@At("RETURN")}
   )
   public void andRecordedTranslucent(
      RenderType renderType, double x, double y, double z, Matrix4f frustumMatrix, Matrix4f projectionMatrix, CallbackInfo ci
   ) {
      if (renderType == RenderType.translucent()) {
         ChangedClient.runRecordedTranslucentRender(this.renderBuffers.bufferSource(), renderType);
      }
   }

   @Inject(
      method = {"renderLevel"},
      at = {@At("HEAD")},
      cancellable = true
   )
   public void orRenderWaveVision(
      DeltaTracker deltaTracker,
      boolean renderBlockOutline,
      Camera camera,
      GameRenderer gameRenderer,
      LightTexture lightTexture,
      Matrix4f frustumMatrix,
      Matrix4f projectionMatrix,
      CallbackInfo ci
   ) {
      if (ChangedClient.shouldBeRenderingWaveVision()) {
         ci.cancel();
         float partialTicks = deltaTracker.getGameTimeDeltaPartialTick(false);
         PoseStack poseStack = new PoseStack();
         poseStack.mulPose(frustumMatrix);
         ChangedClient.setRenderingWaveVision(true);
         WaveVisionRenderer waveVisionRenderer = this.getWaveVisionRenderer();
         waveVisionRenderer.prepare(ChangedClient.setupWaveVisionEffect(partialTicks));
         RenderSystem.setShaderGameTime(this.level.getGameTime(), partialTicks);
         this.blockEntityRenderDispatcher.prepare(this.level, camera, this.minecraft.hitResult);
         this.entityRenderDispatcher.prepare(this.level, camera, this.minecraft.crosshairPickEntity);
         ProfilerFiller profiler = this.level.getProfiler();
         profiler.popPush("light_update_queue");
         this.level.pollLightUpdates();
         profiler.popPush("light_updates");
         this.level.getChunkSource().getLightEngine().runLightUpdates();
         Vec3 vec3 = camera.getPosition();
         double camX = vec3.x();
         double camY = vec3.y();
         double camZ = vec3.z();
         Matrix4f matrix4f = poseStack.last().pose();
         profiler.popPush("culling");
         boolean frustumExists = this.capturedFrustum != null;
         Frustum frustum;
         if (frustumExists) {
            frustum = this.capturedFrustum;
            frustum.prepare(this.frustumPos.x, this.frustumPos.y, this.frustumPos.z);
         } else {
            frustum = this.cullingFrustum;
         }

         this.minecraft.getProfiler().popPush("captureFrustum");
         if (this.captureFrustum) {
            this.captureFrustum(
               matrix4f, projectionMatrix, vec3.x, vec3.y, vec3.z, frustumExists ? new Frustum(matrix4f, projectionMatrix) : frustum
            );
            this.captureFrustum = false;
         }

         waveVisionRenderer.renderAndSetupFog(profiler);
         profiler.popPush("clear");
         RenderSystem.clear(16640, Minecraft.ON_OSX);
         profiler.popPush("terrain_setup");
         this.waveVisionSetupRender(camera, frustum, frustumExists, this.minecraft.player.isSpectator());
         profiler.popPush("compilechunks");
         this.compileSections(camera);
         profiler.popPush("terrain");
         ChangedClient.setWaveRenderPhase(ChangedClient.WaveVisionRenderPhase.TERRAIN);
         waveVisionRenderer.renderTerrain(profiler, poseStack, camX, camY, camZ, projectionMatrix);
         if (this.level.effects().constantAmbientLight()) {
            Lighting.setupNetherLevel();
         } else {
            Lighting.setupLevel();
         }

         profiler.popPush("entities");
         ChangedClient.setWaveRenderPhase(ChangedClient.WaveVisionRenderPhase.ENTITIES);
         this.renderedEntities = 0;
         this.culledEntities = 0;
         if (this.itemEntityTarget != null) {
            this.itemEntityTarget.clear(Minecraft.ON_OSX);
            this.itemEntityTarget.copyDepthFrom(this.minecraft.getMainRenderTarget());
            this.minecraft.getMainRenderTarget().bindWrite(false);
         }

         if (this.weatherTarget != null) {
            this.weatherTarget.clear(Minecraft.ON_OSX);
         }

         if (this.shouldShowEntityOutlines()) {
            this.entityTarget.clear(Minecraft.ON_OSX);
            this.minecraft.getMainRenderTarget().bindWrite(false);
         }

         BufferSource bufferSource = this.renderBuffers.bufferSource();
         WaveVisionRenderer.WaveVisionBufferSource overwrittenSource = new WaveVisionRenderer.WaveVisionBufferSource(bufferSource);
         this.renderedEntities = this.renderedEntities
            + waveVisionRenderer.renderEntities(
               this.level, frustum, camera, poseStack, camX, camY, camZ, partialTicks, overwrittenSource, bufferSource::endLastBatch
            );
         this.checkPoseStack(poseStack);
         bufferSource.endBatch(RenderType.entitySolid(TextureAtlas.LOCATION_BLOCKS));
         bufferSource.endBatch(RenderType.entityCutout(TextureAtlas.LOCATION_BLOCKS));
         bufferSource.endBatch(RenderType.entityCutoutNoCull(TextureAtlas.LOCATION_BLOCKS));
         bufferSource.endBatch(RenderType.entitySmoothCutout(TextureAtlas.LOCATION_BLOCKS));
         profiler.popPush("blockentities");
         ChangedClient.setWaveRenderPhase(ChangedClient.WaveVisionRenderPhase.BLOCK_ENTITIES);
         ObjectListIterator hitresult = this.visibleSections.iterator();

         while (hitresult.hasNext()) {
            RenderSection section = (RenderSection)hitresult.next();
            List<BlockEntity> list = section.getCompiled().getRenderableBlockEntities();
            if (!list.isEmpty()) {
               for (BlockEntity blockentity1 : list) {
                  net.minecraft.client.renderer.blockentity.BlockEntityRenderer<BlockEntity> renderer = this.blockEntityRenderDispatcher.getRenderer(blockentity1);
                  if (renderer != null && frustum.isVisible(renderer.getRenderBoundingBox(blockentity1))) {
                     BlockPos blockpos4 = blockentity1.getBlockPos();
                     MultiBufferSource multibuffersource1 = overwrittenSource;
                     poseStack.pushPose();
                     poseStack.translate((double)blockpos4.getX() - camX, (double)blockpos4.getY() - camY, (double)blockpos4.getZ() - camZ);
                     SortedSet<BlockDestructionProgress> sortedset = (SortedSet<BlockDestructionProgress>)this.destructionProgress.get(blockpos4.asLong());
                     if (sortedset != null && !sortedset.isEmpty()) {
                        int j1 = sortedset.last().getProgress();
                        if (j1 >= 0) {
                           Pose posestack$pose1 = poseStack.last();
                           VertexConsumer vertexconsumer = new SheetedDecalTextureGenerator(
                              this.renderBuffers.crumblingBufferSource().getBuffer((RenderType)ModelBakery.DESTROY_TYPES.get(j1)),
                              posestack$pose1,
                              1.0F
                           );
                           multibuffersource1 = p_194349_ -> {
                              VertexConsumer vertexconsumer3 = bufferSource.getBuffer(p_194349_);
                              return p_194349_.affectsCrumbling() ? VertexMultiConsumer.create(vertexconsumer, vertexconsumer3) : vertexconsumer3;
                           };
                        }
                     }

                     this.blockEntityRenderDispatcher.render(blockentity1, partialTicks, poseStack, multibuffersource1);
                     poseStack.popPose();
                  }
               }
            }
         }

         synchronized (this.globalBlockEntities) {
            for (BlockEntity blockentity : this.globalBlockEntities) {
               net.minecraft.client.renderer.blockentity.BlockEntityRenderer<BlockEntity> renderer = this.blockEntityRenderDispatcher.getRenderer(blockentity);
               if (renderer != null && frustum.isVisible(renderer.getRenderBoundingBox(blockentity))) {
                  BlockPos blockpos3 = blockentity.getBlockPos();
                  poseStack.pushPose();
                  poseStack.translate((double)blockpos3.getX() - camX, (double)blockpos3.getY() - camY, (double)blockpos3.getZ() - camZ);
                  this.blockEntityRenderDispatcher.render(blockentity, partialTicks, poseStack, bufferSource);
                  poseStack.popPose();
               }
            }
         }

         this.checkPoseStack(poseStack);
         bufferSource.endBatch(RenderType.solid());
         bufferSource.endBatch(RenderType.endPortal());
         bufferSource.endBatch(RenderType.endGateway());
         bufferSource.endBatch(Sheets.solidBlockSheet());
         bufferSource.endBatch(Sheets.cutoutBlockSheet());
         bufferSource.endBatch(Sheets.bedSheet());
         bufferSource.endBatch(Sheets.shulkerBoxSheet());
         bufferSource.endBatch(Sheets.signSheet());
         bufferSource.endBatch(Sheets.hangingSignSheet());
         bufferSource.endBatch(Sheets.chestSheet());
         this.renderBuffers.outlineBufferSource().endOutlineBatch();
         profiler.popPush("destroyProgress");
         ObjectIterator var40 = this.destructionProgress.long2ObjectEntrySet().iterator();

         while (var40.hasNext()) {
            Entry<SortedSet<BlockDestructionProgress>> entry = (Entry<SortedSet<BlockDestructionProgress>>)var40.next();
            BlockPos blockpos2 = BlockPos.of(entry.getLongKey());
            double d3 = (double)blockpos2.getX() - camX;
            double d4 = (double)blockpos2.getY() - camY;
            double d5 = (double)blockpos2.getZ() - camZ;
            if (!(d3 * d3 + d4 * d4 + d5 * d5 > 1024.0)) {
               SortedSet<BlockDestructionProgress> sortedset1 = (SortedSet<BlockDestructionProgress>)entry.getValue();
               if (sortedset1 != null && !sortedset1.isEmpty()) {
                  int k1 = sortedset1.last().getProgress();
                  poseStack.pushPose();
                  poseStack.translate((double)blockpos2.getX() - camX, (double)blockpos2.getY() - camY, (double)blockpos2.getZ() - camZ);
                  Pose posestack$pose = poseStack.last();
                  VertexConsumer vertexconsumer1 = new SheetedDecalTextureGenerator(
                     this.renderBuffers.crumblingBufferSource().getBuffer((RenderType)ModelBakery.DESTROY_TYPES.get(k1)),
                     posestack$pose,
                     1.0F
                  );
                  this.minecraft.getBlockRenderer().renderBreakingTexture(this.level.getBlockState(blockpos2), blockpos2, this.level, poseStack, vertexconsumer1);
                  poseStack.popPose();
               }
            }
         }

         this.checkPoseStack(poseStack);
         HitResult hitresultx = this.minecraft.hitResult;
         if (renderBlockOutline && hitresultx != null && hitresultx.getType() == Type.BLOCK) {
            profiler.popPush("outline");
            BlockPos blockpos1 = ((BlockHitResult)hitresultx).getBlockPos();
            BlockState blockstate = this.level.getBlockState(blockpos1);
            if (!ClientHooks.onDrawHighlight((LevelRenderer)(Object)this, camera, hitresultx, Minecraft.getInstance().getTimer(), poseStack, bufferSource)
               && !blockstate.isAir()
               && this.level.getWorldBorder().isWithinBounds(blockpos1)) {
               VertexConsumer vertexconsumer2 = bufferSource.getBuffer(RenderType.lines());
               this.renderHitOutline(poseStack, vertexconsumer2, camera.getEntity(), camX, camY, camZ, blockpos1, blockstate);
            }
         } else if (hitresultx != null && hitresultx.getType() == Type.ENTITY) {
            ClientHooks.onDrawHighlight((LevelRenderer)(Object)this, camera, hitresultx, Minecraft.getInstance().getTimer(), poseStack, bufferSource);
         }

         this.minecraft.debugRenderer.render(poseStack, bufferSource, camX, camY, camZ);
         bufferSource.endLastBatch();
         org.joml.Matrix4fStack posestack = RenderSystem.getModelViewStack();
         RenderSystem.applyModelViewMatrix();
         bufferSource.endBatch(Sheets.translucentCullBlockSheet());
         bufferSource.endBatch(Sheets.bannerSheet());
         bufferSource.endBatch(Sheets.shieldSheet());
         bufferSource.endBatch(RenderType.armorEntityGlint());
         bufferSource.endBatch(RenderType.glint());
         bufferSource.endBatch(RenderType.glintTranslucent());
         bufferSource.endBatch(RenderType.entityGlint());
         bufferSource.endBatch(RenderType.waterMask());
         this.renderBuffers.crumblingBufferSource().endBatch();
         bufferSource.endBatch(RenderType.lines());
         bufferSource.endBatch();
         posestack.pushMatrix();
         posestack.mul(poseStack.last().pose());
         RenderSystem.applyModelViewMatrix();
         this.renderDebug(poseStack, bufferSource, camera);
         bufferSource.endLastBatch();
         RenderSystem.depthMask(true);
         RenderSystem.disableBlend();
         posestack.popMatrix();
         RenderSystem.applyModelViewMatrix();
         FogRenderer.setupNoFog();
         ChangedClient.setRenderingWaveVision(false);
      }
   }
}

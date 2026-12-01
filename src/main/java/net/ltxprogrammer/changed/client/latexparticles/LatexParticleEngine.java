package net.ltxprogrammer.changed.client.latexparticles;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.Maps;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.logging.LogUtils;
import java.io.IOException;
import java.io.Reader;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.stream.Collectors;
import javax.annotation.Nullable;
import net.ltxprogrammer.changed.Changed;
import net.ltxprogrammer.changed.init.ChangedRegistry;
import net.minecraft.CrashReport;
import net.minecraft.CrashReportCategory;
import net.minecraft.ReportedException;
import net.minecraft.Util;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.ParticleStatus;
import net.minecraft.client.particle.ParticleDescription;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.texture.SpriteLoader;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.client.renderer.texture.SpriteLoader.Preparations;
import net.minecraft.resources.FileToIdConverter;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.PreparableReloadListener;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.PreparableReloadListener.PreparationBarrier;
import net.minecraft.util.GsonHelper;
import net.minecraft.util.RandomSource;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.entity.Entity;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import org.slf4j.Logger;

@OnlyIn(Dist.CLIENT)
public class LatexParticleEngine implements PreparableReloadListener {
   private static final Logger LOGGER = LogUtils.getLogger();
   private static final ResourceLocation PARTICLES_ATLAS_INFO = Changed.modResource("latex_particles");
   private static final FileToIdConverter PARTICLE_LISTER = FileToIdConverter.json("latex_particles");
   private final Minecraft minecraft;
   private final TextureManager textureManager;
   private final Map<ResourceLocation, LatexParticleEngine.MutableSpriteSet> spriteSets = Maps.newHashMap();
   private final TextureAtlas textureAtlas;
   private final Map<ParticleRenderType, List<LatexParticle>> particles = new HashMap<>();
   private boolean isReloading = false;
   private long lastLevelTick = -1L;

   public LatexParticleEngine(Minecraft minecraft) {
      this.minecraft = minecraft;
      this.textureManager = minecraft.getTextureManager();
      this.textureAtlas = new TextureAtlas(LatexParticleRenderType.LOCATION_PARTICLES);
      this.textureManager.register(LatexParticleRenderType.LOCATION_PARTICLES, this.textureAtlas);
   }

   public int countParticles() {
      return this.particles.values().stream().mapToInt(Collection::size).sum();
   }

   public int getMaxParticles() {
      return switch ((ParticleStatus)this.minecraft.options.particles().get()) {
         case ALL -> 8000;
         case DECREASED -> 2000;
         case MINIMAL -> 500;
         default -> throw new IncompatibleClassChangeError();
      };
   }

   public void addParticle(LatexParticleProvider<? extends LatexParticle> particleProvider) {
      if (this.countParticles() < this.getMaxParticles()) {
         LatexParticle particle = particleProvider.create(this.spriteSets.get(ChangedRegistry.LATEX_PARTICLE_TYPE.getKey(particleProvider.getParticleType())));
         this.particles.computeIfAbsent(particle.getRenderType(), type -> new ArrayList<>()).add(particle);
      }
   }

   public boolean tick() {
      if (this.minecraft.level == null) {
         this.particles.clear();
         return false;
      } else if (this.pauseForReload()) {
         return false;
      } else if (this.minecraft.level.getGameTime() == this.lastLevelTick) {
         return false;
      } else {
         this.lastLevelTick = this.minecraft.level.getGameTime();

         for (List<LatexParticle> particleSet : this.particles.values()) {
            for (LatexParticle particle : particleSet) {
               particle.tick();
            }
         }

         this.particles.values().forEach(particleSetx -> particleSetx.removeIf(LatexParticle::shouldExpire));
         return true;
      }
   }

   public void purgeParticles() {
      this.particles.clear();
   }

   public List<LatexParticle> getAllParticlesForEntity(Entity entity) {
      List<LatexParticle> result = new ArrayList<>();

      for (List<LatexParticle> particleSet : this.particles.values()) {
         for (LatexParticle particle : particleSet) {
            if (particle.isForEntity(entity)) {
               result.add(particle);
            }
         }
      }

      return result;
   }

   public void render(PoseStack poseStack, LightTexture lightTexture, Camera camera, float partialTicks, @Nullable Frustum clippingHelper, SetupContext context) {
      lightTexture.turnOnLightLayer();
      RenderSystem.enableDepthTest();
      RenderSystem.activeTexture(33986);
      RenderSystem.activeTexture(33984);
      org.joml.Matrix4fStack modelViewStack = RenderSystem.getModelViewStack();
      modelViewStack.pushMatrix();
      modelViewStack.mul(poseStack.last().pose());
      RenderSystem.applyModelViewMatrix();

      for (ParticleRenderType particlerendertype : this.particles.keySet()) {
         if (particlerendertype != ParticleRenderType.NO_RENDER) {
            List<LatexParticle> particleSet = this.particles.get(particlerendertype);
            if (particleSet != null) {
               RenderSystem.setShader(GameRenderer::getParticleShader);
               RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
               Tesselator tesselator = Tesselator.getInstance();
               BufferBuilder bufferbuilder = particlerendertype.begin(tesselator, this.textureManager);
               if (bufferbuilder != null) {
                  for (LatexParticle particle : particleSet) {
                     if (particle.getRenderType() == particlerendertype
                        && (clippingHelper == null || !particle.shouldCull() || clippingHelper.isVisible(particle.getBoundingBox()))) {
                        try {
                           particle.renderFromEvent(bufferbuilder, camera, partialTicks, context);
                        } catch (Throwable var18) {
                           CrashReport crashreport = CrashReport.forThrowable(var18, "Rendering Latex Particle");
                           CrashReportCategory crashreportcategory = crashreport.addCategory("Latex Particle being rendered");
                           crashreportcategory.setDetail("LatexParticle", particle::toString);
                           crashreportcategory.setDetail("LatexParticle Type", particlerendertype::toString);
                           throw new ReportedException(crashreport);
                        }
                     }
                  }

                  com.mojang.blaze3d.vertex.MeshData meshdata = bufferbuilder.build();
                  if (meshdata != null) {
                     com.mojang.blaze3d.vertex.BufferUploader.drawWithShader(meshdata);
                  }
               }
            }
         }
      }

      modelViewStack.popMatrix();
      RenderSystem.applyModelViewMatrix();
      RenderSystem.depthMask(true);
      RenderSystem.disableBlend();
      lightTexture.turnOffLightLayer();
   }

   private void clearParticles() {
      this.particles.clear();
   }

   public CompletableFuture<Void> reload(
      PreparationBarrier prepBarrier, ResourceManager resourceManager, ProfilerFiller profilerA, ProfilerFiller profilerB, Executor execA, Executor execB
   ) {
      @OnlyIn(Dist.CLIENT)
      record ParticleDefinition(ResourceLocation id, Optional<List<ResourceLocation>> sprites) {
      }

      CompletableFuture<Map<ResourceLocation, Resource>> resourcesFuture = CompletableFuture.supplyAsync(
            () -> PARTICLE_LISTER.listMatchingResources(resourceManager), execA
         );
      CompletableFuture<List<ParticleDefinition>> completablefuture = resourcesFuture
         .thenCompose(resources -> {
            List<CompletableFuture<ParticleDefinition>> list = new ArrayList<>(resources.size());
            resources.forEach((p_247903_, resource) -> {
               ResourceLocation resourcelocation = PARTICLE_LISTER.fileToId(p_247903_);
               list.add(CompletableFuture.supplyAsync(() -> {
                  this.spriteSets.put(resourcelocation, new LatexParticleEngine.MutableSpriteSet());
                  return new ParticleDefinition(resourcelocation, this.loadParticleDescription(resourcelocation, resource));
               }, execA));
            });
            return Util.sequence(list);
         });
      CompletableFuture<Preparations> completablefuture1 = SpriteLoader.create(this.textureAtlas)
         .loadAndStitch(resourceManager, PARTICLES_ATLAS_INFO, 0, execA)
         .thenCompose(Preparations::waitForUpload);
      return CompletableFuture.allOf(completablefuture1, completablefuture).<Void>thenCompose(prepBarrier::wait).thenAcceptAsync(p_247900_ -> {
         this.clearParticles();
         profilerB.startTick();
         profilerB.push("upload");
         Preparations spriteloader$preparations = completablefuture1.join();
         this.textureAtlas.upload(spriteloader$preparations);
         profilerB.popPush("bindSpriteSets");
         Set<ResourceLocation> set = new HashSet<>();
         TextureAtlasSprite textureatlassprite = spriteloader$preparations.missing();
         completablefuture.join().forEach(definition -> {
            Optional<List<ResourceLocation>> optional = definition.sprites();
            if (!optional.isEmpty()) {
               List<TextureAtlasSprite> list = new ArrayList<>();

               for (ResourceLocation resourcelocation : optional.get()) {
                  TextureAtlasSprite textureatlassprite1 = (TextureAtlasSprite)spriteloader$preparations.regions().get(resourcelocation);
                  if (textureatlassprite1 == null) {
                     set.add(resourcelocation);
                     list.add(textureatlassprite);
                  } else {
                     list.add(textureatlassprite1);
                  }
               }

               if (list.isEmpty()) {
                  list.add(textureatlassprite);
               }

               this.spriteSets.get(definition.id()).rebind(list);
            }
         });
         if (!set.isEmpty()) {
            LOGGER.warn("Missing particle sprites: {}", set.stream().sorted().<CharSequence>map(ResourceLocation::toString).collect(Collectors.joining(",")));
         }

         profilerB.pop();
         profilerB.endTick();
      }, execB);
   }

   private Optional<List<ResourceLocation>> loadParticleDescription(ResourceLocation location, Resource p_248793_) {
      if (!this.spriteSets.containsKey(location)) {
         LOGGER.debug("Redundant texture list for particle: {}", location);
         return Optional.empty();
      } else {
         try {
            Optional var5;
            try (Reader reader = p_248793_.openAsReader()) {
               ParticleDescription particledescription = ParticleDescription.fromJson(GsonHelper.parse(reader));
               var5 = Optional.of(particledescription.getTextures());
            }

            return var5;
         } catch (IOException var8) {
            throw new IllegalStateException("Failed to load description for particle " + location, var8);
         }
      }
   }

   public void close() {
      this.textureAtlas.clearTextureData();
   }

   public boolean pauseForReload() {
      return this.isReloading;
   }

   @OnlyIn(Dist.CLIENT)
   static class MutableSpriteSet implements SpriteSet {
      private List<TextureAtlasSprite> sprites;

      public TextureAtlasSprite get(int p_107413_, int p_107414_) {
         return this.sprites.get(p_107413_ * (this.sprites.size() - 1) / p_107414_);
      }

      public TextureAtlasSprite get(RandomSource p_107418_) {
         return this.sprites.get(p_107418_.nextInt(this.sprites.size()));
      }

      public void rebind(List<TextureAtlasSprite> p_107416_) {
         this.sprites = ImmutableList.copyOf(p_107416_);
      }
   }
}

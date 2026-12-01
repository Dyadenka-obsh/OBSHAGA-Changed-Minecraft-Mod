package net.ltxprogrammer.changed.data;

import com.google.common.collect.ImmutableMap;
import com.mojang.blaze3d.platform.NativeImage;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicBoolean;
import net.ltxprogrammer.changed.Changed;
import net.minecraft.client.renderer.texture.MissingTextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.resources.metadata.animation.AnimationMetadataSection;
import net.minecraft.client.resources.metadata.animation.FrameSize;
import net.minecraft.client.resources.model.Material;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.ResourceMetadata;
import net.minecraft.util.Mth;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@OnlyIn(Dist.CLIENT)
public class MixedTexture {
   private static final String CACHE_ROOT = "cache/changed_textures/";
   private static final Logger LOGGER = LogManager.getLogger(MixedTexture.class);
   private final ResourceLocation baseLocation;
   private final ResourceLocation overlayLocation;
   private final ResourceLocation name;
   public static final MixedTexture MISSING = new MixedTexture(
      MissingTextureAtlasSprite.getLocation(), MissingTextureAtlasSprite.getLocation(), MissingTextureAtlasSprite.getLocation()
   );
   private static final AtomicBoolean ATOMIC_LOCK = new AtomicBoolean(false);
   private static final Map<ResourceLocation, AnimationMetadataSection> IMAGE_META_CACHE = new HashMap<>();
   private static final Map<ResourceLocation, NativeImage> IMAGE_SETUP_CACHE = new HashMap<>();
   private static final int KERNEL_PASSES = 2;
   private static final float KERNEL_STEP = 0.0625F;
   private static final float DELTA_SCALE = 0.175F;
   private static final float[][] EDGE_DETECTION = new float[][]{{1.0F, 1.0F, 1.0F}, {1.0F, -8.0F, 1.0F}, {1.0F, 1.0F, 1.0F}};
   private static final float[][] BLUR_QUICK = new float[][]{{0.0625F, 0.125F, 0.0625F}, {0.125F, 0.25F, 0.125F}, {0.0625F, 0.125F, 0.0625F}};
   private static final float[][] BLUR = new float[][]{
      {0.06666667F, 0.06666667F, 0.06666667F}, {0.06666667F, 0.46666667F, 0.06666667F}, {0.06666667F, 0.06666667F, 0.06666667F}
   };
   private static final float[][] KERNEL = BLUR;

   public MixedTexture(ResourceLocation base, ResourceLocation overlay, ResourceLocation name) {
      this.baseLocation = base;
      this.overlayLocation = overlay;
      this.name = name;
   }

   public ResourceLocation getBaseLocation() {
      return this.baseLocation;
   }

   private static float frac(float fraction) {
      return fraction - (float)Math.floor((double)fraction);
   }

   private static float clamp(float val, float min, float max) {
      return Math.max(min, Math.min(max, val));
   }

   public static FrameSize imageSize(NativeImage image, @Nullable AnimationMetadataSection metadataSection) {
      return metadataSection != null ? metadataSection.calculateFrameSize(image.getWidth(), image.getHeight()) : new FrameSize(image.getWidth(), image.getHeight());
   }

   public static MixedTexture.RGBA sampleNearest(NativeImage image, @Nullable AnimationMetadataSection metadataSection, float u, float v) {
      FrameSize size = imageSize(image, metadataSection);
      return MixedTexture.RGBA.of(image.getPixelRGBA((int)((float)size.width() * frac(u)), (int)((float)size.height() * frac(v))));
   }

   public static MixedTexture.RGBA sampleLinear(NativeImage image, @Nullable AnimationMetadataSection metadataSection, float u, float v) {
      FrameSize size = imageSize(image, metadataSection);
      float actualX = (float)size.width() * frac(u);
      float actualY = (float)size.width() * frac(v);
      int floorX = Mth.floor(actualX);
      int ceilX = Mth.ceil(actualX);
      int floorY = Mth.floor(actualY);
      int ceilY = Mth.ceil(actualY);
      float lerpX = actualX - (float)floorX;
      float lerpY = actualY - (float)floorY;
      int safeWrapFloorX = floorX < 0 ? floorX + size.width() : floorX;
      int safeWrapFloorY = floorY < 0 ? floorY + size.height() : floorY;
      int safeWrapCeilX = ceilX >= size.width() ? ceilX - size.width() : ceilX;
      int safeWrapCeilY = ceilY >= size.height() ? ceilY - size.height() : ceilY;
      MixedTexture.RGBA corner1 = MixedTexture.RGBA.of(image.getPixelRGBA(safeWrapFloorX, safeWrapFloorY));
      MixedTexture.RGBA corner2 = MixedTexture.RGBA.of(image.getPixelRGBA(safeWrapCeilX, safeWrapFloorY));
      MixedTexture.RGBA corner3 = MixedTexture.RGBA.of(image.getPixelRGBA(safeWrapFloorX, safeWrapCeilY));
      MixedTexture.RGBA corner4 = MixedTexture.RGBA.of(image.getPixelRGBA(safeWrapCeilX, safeWrapCeilY));
      MixedTexture.RGBA left = corner1.lerp(lerpY, corner3);
      MixedTexture.RGBA right = corner2.lerp(lerpY, corner4);
      return left.lerp(lerpX, right);
   }

   public static ResourceLocation getResourceLocation(ResourceLocation location) {
      return ResourceLocation.fromNamespaceAndPath(location.getNamespace(), String.format("textures/%s%s", location.getPath(), ".png"));
   }

   public static void clearMemoryCache() {
      while (!ATOMIC_LOCK.compareAndSet(false, true)) {
      }

      IMAGE_META_CACHE.clear();
      IMAGE_SETUP_CACHE.forEach((location, nativeImage) -> nativeImage.close());
      IMAGE_SETUP_CACHE.clear();
      ATOMIC_LOCK.set(false);
   }

   public static boolean cacheExists(ResourceLocation mixedName) {
      if (!(Boolean)Changed.config.client.cacheGeneratedTextures.get()) {
         return false;
      } else {
         String path = "cache/changed_textures/" + mixedName.getNamespace() + "/" + mixedName.getPath();
         return Files.exists(Path.of(path));
      }
   }

   public static Optional<NativeImage> findCachedTexture(ResourceLocation mixedName, @Nullable String packSequenceHash) {
      if (!Changed.config.client.cacheGeneratedTextures.get()) {
         return Optional.empty();
      }
      String path = "cache/changed_textures/" + mixedName.getNamespace() + "/" + mixedName.getPath();
      if (!Files.exists(Path.of(path))) {
         return Optional.empty();
      }
      if (packSequenceHash != null) {
         if (!Files.exists(Path.of(path + ".cache"))) {
            return Optional.empty();
         }
         try (FileInputStream cacheFile = new FileInputStream(path + ".cache")) {
            String foundHash = new String(cacheFile.readAllBytes(), StandardCharsets.UTF_8);
            if (!foundHash.equals(packSequenceHash)) {
               return Optional.empty();
            }
         } catch (Exception e) {
            return Optional.empty();
         }
      }
      try (FileInputStream fileStream = new FileInputStream(path)) {
         return Optional.of(NativeImage.read(fileStream));
      } catch (Exception e) {
         return Optional.empty();
      }
   }

   private static void cacheMixedTexture(ResourceLocation mixedName, NativeImage image, @Nullable String packSequenceHash) {
      if ((Boolean)Changed.config.client.cacheGeneratedTextures.get()) {
         String path = "cache/changed_textures/" + mixedName.getNamespace() + "/" + mixedName.getPath();

         try {
            Path pathObject = Path.of(path);
            Files.createDirectories(pathObject.getParent());
            image.writeToFile(pathObject);
            if (packSequenceHash != null) {
               FileOutputStream cacheFile = new FileOutputStream(path + ".cache");
               cacheFile.write(packSequenceHash.getBytes(StandardCharsets.UTF_8));
               cacheFile.close();
            }
         } catch (Exception var6) {
            LOGGER.error("Failed to cache texture {}", mixedName, var6);
         }
      }
   }

   @Nullable
   public NativeImage load(@NotNull ResourceManager resourceManager, @Nullable String packSequenceHash) {
      try {
         while (!ATOMIC_LOCK.compareAndSet(false, true)) {
         }

         AnimationMetadataSection baseMetadata;
         NativeImage baseImage;
         if ((Boolean)Changed.config.client.memCacheBaseImages.get()) {
            baseMetadata = IMAGE_META_CACHE.computeIfAbsent(getResourceLocation(this.baseLocation), loc -> {
               try {
                  Resource resource = (Resource)resourceManager.getResource(loc).orElse(null);
                  Optional<ResourceMetadata> metaOpt = Optional.ofNullable(resource == null ? null : resource.metadata());
                  return metaOpt.<AnimationMetadataSection>flatMap(meta -> meta.getSection(AnimationMetadataSection.SERIALIZER)).orElse(null);
               } catch (IOException | RuntimeException var4x) {
                  return null;
               }
            });
            baseImage = IMAGE_SETUP_CACHE.computeIfAbsent(getResourceLocation(this.baseLocation), loc -> {
               try {
                  return NativeImage.read(((Resource)resourceManager.getResource(loc).orElseThrow()).open());
               } catch (IOException var3x) {
                  LOGGER.error(var3x);
                  return null;
               }
            });
         } else {
            try {
               Resource resource = (Resource)resourceManager.getResource(getResourceLocation(this.baseLocation)).orElse(null);
               Optional<ResourceMetadata> metaOpt = Optional.ofNullable(resource == null ? null : resource.metadata());
               baseMetadata = metaOpt.<AnimationMetadataSection>flatMap(meta -> meta.getSection(AnimationMetadataSection.SERIALIZER)).orElse(null);
            } catch (IOException | RuntimeException var26) {
               baseMetadata = null;
            }

            try {
               baseImage = NativeImage.read(((Resource)resourceManager.getResource(getResourceLocation(this.baseLocation)).orElseThrow()).open());
            } catch (IOException var25) {
               LOGGER.error(var25);
               baseImage = null;
            }
         }

         NativeImage overlayImage = IMAGE_SETUP_CACHE.computeIfAbsent(getResourceLocation(this.overlayLocation), loc -> {
            try {
               return NativeImage.read(((Resource)resourceManager.getResource(loc).orElseThrow()).open());
            } catch (IOException var3x) {
               return null;
            }
         });
         ATOMIC_LOCK.set(false);
         if (baseImage == null) {
            LOGGER.warn("Unable to load base image {}", getResourceLocation(this.baseLocation));
            return null;
         } else {
            FrameSize frameSize = imageSize(baseImage, baseMetadata);
            Optional<NativeImage> possibleCached = findCachedTexture(this.name, packSequenceHash);
            if (possibleCached.isPresent()
               && frameSize.width() == possibleCached.get().getWidth()
               && frameSize.height() == possibleCached.get().getHeight()) {
               return possibleCached.get();
            } else {
               NativeImage newImage = new NativeImage(frameSize.width(), frameSize.height(), false);
               float averageLevel = 0.0F;
               int averageLevelCounter = 0;

               for (int pass = 0; pass < 2; pass++) {
                  NativeImage sampleImage = pass == 0 ? baseImage : newImage;
                  AnimationMetadataSection sampleMeta = pass == 0 ? baseMetadata : null;

                  for (int y = 0; y < newImage.getHeight(); y++) {
                     for (int x = 0; x < newImage.getWidth(); x++) {
                        float u = (float)x / (float)newImage.getWidth();
                        float v = (float)y / (float)newImage.getHeight();
                        MixedTexture.RGBA baseColor = sampleNearest(sampleImage, sampleMeta, u, v);
                        if (!(baseColor.a > 1.0E-6F)) {
                           newImage.setPixelRGBA(x, y, 0);
                        } else {
                           MixedTexture.RGBA accumulator = MixedTexture.RGBA.of(0);

                           for (int dy = -1; dy <= 1; dy++) {
                              for (int dx = -1; dx <= 1; dx++) {
                                 float du = (float)dx * 0.0625F;
                                 float dv = (float)dy * 0.0625F;
                                 MixedTexture.RGBA sampledColor = sampleNearest(sampleImage, sampleMeta, u + du, v + dv);
                                 if (sampledColor.a > 1.0E-6F) {
                                    accumulator = accumulator.add(sampledColor.mul(KERNEL[dx + 1][dy + 1]));
                                 }
                              }
                           }

                           float avg = (accumulator.r + accumulator.g + accumulator.b) / 3.0F;
                           MixedTexture.RGBA newColor = new MixedTexture.RGBA(avg, avg, avg, baseColor.a);
                           newImage.setPixelRGBA(x, y, newColor.toInt());
                           averageLevel += avg;
                           averageLevelCounter++;
                        }
                     }
                  }
               }

               averageLevel /= (float)averageLevelCounter;

               for (int y = 0; y < newImage.getHeight(); y++) {
                  for (int xx = 0; xx < newImage.getWidth(); xx++) {
                     float u = (float)xx / (float)newImage.getWidth();
                     float v = (float)y / (float)newImage.getHeight();
                     MixedTexture.RGBA currentColor = sampleNearest(newImage, null, u, v);
                     MixedTexture.RGBA overlayColor = sampleLinear(overlayImage, null, u, v);
                     if (currentColor.a > 1.0E-6F) {
                        float delta = ((currentColor.r + currentColor.g + currentColor.b) / 3.0F - averageLevel) * 0.175F;
                        MixedTexture.RGBA newColor = new MixedTexture.RGBA(
                           overlayColor.r + delta, overlayColor.g + delta, overlayColor.b + delta, currentColor.a
                        );
                        newImage.setPixelRGBA(xx, y, newColor.toInt());
                     } else {
                        newImage.setPixelRGBA(xx, y, 0);
                     }
                  }
               }

               if (!(Boolean)Changed.config.client.memCacheBaseImages.get()) {
                  baseImage.close();
               }

               cacheMixedTexture(getResourceLocation(this.name), newImage, packSequenceHash);
               return newImage;
            }
         }
      } catch (Exception var27) {
         LOGGER.error("Failed to mix textures. {} + {}", this.baseLocation, this.overlayLocation, var27);
         return null;
      }
   }

   public static class OverlayBlock {
      public final ResourceLocation top;
      public final ResourceLocation side;
      public final ResourceLocation bottom;
      public final Material particleMaterial;
      private static final Map<String, Direction> NAME_TO_SIDE = ImmutableMap.<String, Direction>builder()
         .put("top", Direction.UP)
         .put("end", Direction.UP)
         .put("bottom", Direction.DOWN)
         .put("particle", Direction.UP)
         .put("side", Direction.NORTH)
         .put("texture", Direction.NORTH)
         .put("east", Direction.EAST)
         .put("west", Direction.WEST)
         .put("north", Direction.NORTH)
         .put("south", Direction.SOUTH)
         .put("cross", Direction.NORTH)
         .build();

      public ResourceLocation guessSide(String name) {
         return switch ((Direction)NAME_TO_SIDE.getOrDefault(name, Direction.NORTH)) {
            case UP -> this.top;
            case DOWN -> this.bottom;
            default -> this.side;
         };
      }

      public OverlayBlock(ResourceLocation top, ResourceLocation side, ResourceLocation bottom) {
         this.top = top;
         this.side = side;
         this.bottom = bottom;
         this.particleMaterial = new Material(TextureAtlas.LOCATION_BLOCKS, top);
      }
   }

   public static record RGBA(float r, float g, float b, float a) {
      public static MixedTexture.RGBA of(int integer) {
         return new MixedTexture.RGBA(
            (float)(integer & 0xFF) / 255.0F,
            (float)((integer & 0xFF00) >>> 8) / 255.0F,
            (float)((integer & 0xFF0000) >>> 16) / 255.0F,
            (float)((integer & 0xFF000000) >>> 24) / 255.0F
         );
      }

      public int toInt() {
         return (int)(MixedTexture.clamp(this.r, 0.0F, 1.0F) * 255.0F)
            + ((int)(MixedTexture.clamp(this.g, 0.0F, 1.0F) * 255.0F) << 8)
            + ((int)(MixedTexture.clamp(this.b, 0.0F, 1.0F) * 255.0F) << 16)
            + ((int)(MixedTexture.clamp(this.a, 0.0F, 1.0F) * 255.0F) << 24);
      }

      public MixedTexture.RGBA add(MixedTexture.RGBA rgba) {
         return new MixedTexture.RGBA(this.r + rgba.r, this.g + rgba.g, this.b + rgba.b, this.a + rgba.a);
      }

      public MixedTexture.RGBA mul(MixedTexture.RGBA rgba) {
         return new MixedTexture.RGBA(this.r * rgba.r, this.g * rgba.g, this.b * rgba.b, this.a * rgba.a);
      }

      public MixedTexture.RGBA mul(float s) {
         return new MixedTexture.RGBA(this.r * s, this.g * s, this.b * s, this.a * s);
      }

      public MixedTexture.RGBA lerp(float s, MixedTexture.RGBA rgba) {
         return new MixedTexture.RGBA(
            Mth.lerp(s, this.r, rgba.r), Mth.lerp(s, this.g, rgba.g), Mth.lerp(s, this.b, rgba.b), Mth.lerp(s, this.a, rgba.a)
         );
      }
   }
}

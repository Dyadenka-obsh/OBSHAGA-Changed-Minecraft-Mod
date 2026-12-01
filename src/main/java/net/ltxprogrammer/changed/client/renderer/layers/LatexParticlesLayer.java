package net.ltxprogrammer.changed.client.renderer.layers;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.PoseStack.Pose;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;
import net.ltxprogrammer.changed.client.ChangedClient;
import net.ltxprogrammer.changed.client.CubeExtender;
import net.ltxprogrammer.changed.client.ModelPartExtender;
import net.ltxprogrammer.changed.client.ModelPartStem;
import net.ltxprogrammer.changed.client.PoseStackExtender;
import net.ltxprogrammer.changed.client.SkinManagerExtender;
import net.ltxprogrammer.changed.client.latexparticles.LatexDripParticle;
import net.ltxprogrammer.changed.client.latexparticles.LatexParticle;
import net.ltxprogrammer.changed.client.latexparticles.SetupContext;
import net.ltxprogrammer.changed.client.latexparticles.SurfacePoint;
import net.ltxprogrammer.changed.client.renderer.model.AdvancedHumanoidModel;
import net.ltxprogrammer.changed.mixin.render.AgeableListModelAccessor;
import net.ltxprogrammer.changed.data.MixedTexture;
import net.ltxprogrammer.changed.util.Color3;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.AgeableListModel;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.ModelPart.Cube;
import net.minecraft.client.model.geom.ModelPart.Polygon;
import net.minecraft.client.model.geom.ModelPart.Vertex;
import net.minecraft.client.model.geom.builders.UVPair;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import org.joml.Vector3f;

public class LatexParticlesLayer<T extends LivingEntity, M extends EntityModel<T>> extends RenderLayer<T, M> implements FirstPersonLayer<T> {
   private final RenderLayerParent<T, M> parent;
   private final Minecraft minecraft;
   private final Predicate<ModelPart> canPartDrip;
   private final Map<EntityModel<T>, Function<T, ResourceLocation>> models = new HashMap<>();
   private static final NativeImage MISSING_TEXTURE = new NativeImage(1, 1, false);
   private static final Map<ResourceLocation, NativeImage> cachedTextures = new HashMap<>();
   private static Predicate<ModelPart> capturingPose = null;
   private static BiConsumer<ModelPart, Pose> handlePose = null;

   private static boolean always(ModelPart part) {
      return true;
   }

   public LatexParticlesLayer(RenderLayerParent<T, M> parent) {
      super(parent);
      this.parent = parent;
      this.minecraft = Minecraft.getInstance();
      this.canPartDrip = LatexParticlesLayer::always;
   }

   public LatexParticlesLayer(RenderLayerParent<T, M> parent, Predicate<ModelPart> canPartDrip) {
      super(parent);
      this.parent = parent;
      this.minecraft = Minecraft.getInstance();
      this.canPartDrip = canPartDrip;
   }

   public LatexParticlesLayer(RenderLayerParent<T, M> parent, M model) {
      super(parent);
      this.parent = parent;
      this.minecraft = Minecraft.getInstance();
      this.canPartDrip = LatexParticlesLayer::always;
      this.models.put(model, parent::getTextureLocation);
   }

   public LatexParticlesLayer(RenderLayerParent<T, M> parent, M model, Predicate<ModelPart> canPartDrip) {
      super(parent);
      this.parent = parent;
      this.minecraft = Minecraft.getInstance();
      this.canPartDrip = canPartDrip;
      this.models.put(model, parent::getTextureLocation);
   }

   public LatexParticlesLayer<T, M> addModel(EntityModel<T> model) {
      this.models.put(model, this.parent::getTextureLocation);
      return this;
   }

   public LatexParticlesLayer<T, M> addModel(EntityModel<T> model, Function<T, ResourceLocation> textureFetcher) {
      this.models.put(model, textureFetcher);
      return this;
   }

   public static void purgeTextureCache() {
      cachedTextures.values().forEach(NativeImage::close);
      cachedTextures.clear();
   }

   public NativeImage getImage(ResourceLocation name) {
      return cachedTextures.computeIfAbsent(
         name, resourceLocation -> this.tryFromDisk(resourceLocation).or(() -> this.trySkinDirectory(resourceLocation)).orElse(MISSING_TEXTURE)
      );
   }

   public Optional<NativeImage> tryFromDisk(ResourceLocation name) {
      return this.minecraft.getResourceManager().getResource(name).flatMap(resource -> {
         try {
            Optional var2;
            try (InputStream inputStream = resource.open()) {
               var2 = Optional.of(NativeImage.read(inputStream));
            }

            return var2;
         } catch (IOException var6) {
            return Optional.empty();
         }
      });
   }

   public Optional<NativeImage> trySkinDirectory(ResourceLocation name) {
      return ((SkinManagerExtender)Minecraft.getInstance().getSkinManager()).getSkinImage(name);
   }

   private static Vertex lerpVertex(Vertex a, Vertex b, float lerp) {
      return new Vertex(
         Mth.lerp(lerp, a.pos.x(), b.pos.x()),
         Mth.lerp(lerp, a.pos.y(), b.pos.y()),
         Mth.lerp(lerp, a.pos.z(), b.pos.z()),
         Mth.lerp(lerp, a.u, b.u),
         Mth.lerp(lerp, a.v, b.v)
      );
   }

   public static SurfacePoint findRandomSurface(ModelPart part, RandomSource random) {
      Cube cube = ((ModelPartExtender)(Object)part).getRandomCubeWeighted(random);
      Polygon polygon = ((CubeExtender)cube).getRandomPolygonWeighted(random);
      float lerpX = random.nextFloat();
      float lerpY = random.nextFloat();
      Vertex vertex = lerpVertex(
         lerpVertex(polygon.vertices[0], polygon.vertices[1], lerpX), lerpVertex(polygon.vertices[3], polygon.vertices[2], lerpX), lerpY
      );
      Vector3f scaledPos = new Vector3f();
      return new SurfacePoint(polygon.normal, vertex.pos.mul(0.0625F, scaledPos), new UVPair(vertex.u, vertex.v));
   }

   private Optional<EntityModel<T>> getRandomModel(RandomSource random) {
      if (this.models.isEmpty()) {
         return Optional.empty();
      } else {
         int indexToGet = random.nextInt(this.models.size());

         for (EntityModel<T> key : this.models.keySet()) {
            if (indexToGet-- == 0) {
               return Optional.of(key);
            }
         }

         return Optional.empty();
      }
   }

   public void createNewDripParticle(LivingEntity entity) {
      Optional<EntityModel<T>> optionalModel = this.getRandomModel(entity.getRandom());
      if (!optionalModel.isEmpty()) {
         EntityModel<T> model = optionalModel.get();
         List<ModelPartStem> partsWithCubes;
         if (model instanceof AdvancedHumanoidModel<?> advancedHumanoidModel) {
            partsWithCubes = advancedHumanoidModel.getAllParts()
               .filter(part -> !part.getLeaf().cubes.isEmpty())
               .filter(part -> this.canPartDrip.test(part.getLeaf()))
               .toList();
         } else if (model instanceof AgeableListModel<?> ageableListModel) {
            AgeableListModelAccessor accessor = (AgeableListModelAccessor)ageableListModel;
            partsWithCubes = Stream.concat(
                  StreamSupport.stream(accessor.callHeadParts().spliterator(), false),
                  StreamSupport.stream(accessor.callBodyParts().spliterator(), false)
               )
               .flatMap(ModelPartStem::streamFromRoot)
               .filter(part -> !part.getLeaf().cubes.isEmpty())
               .filter(part -> this.canPartDrip.test(part.getLeaf()))
               .toList();
         } else {
            partsWithCubes = List.of();
         }

         if (!partsWithCubes.isEmpty()) {
            ModelPartStem partToAttach = partsWithCubes.get(entity.level().random.nextInt(partsWithCubes.size()));
            SurfacePoint surface = findRandomSurface(partToAttach.getLeaf(), entity.level().random);
            NativeImage image = this.getImage(this.models.get(model).apply((T)entity));
            if (image != MISSING_TEXTURE) {
               MixedTexture.RGBA rgba = MixedTexture.sampleNearest(image, null, surface.uv().u(), surface.uv().v());
               Color3 color = new Color3(rgba.r(), rgba.g(), rgba.b());
               float alpha = rgba.a();
               if (!(alpha < 1.0E-5F)) {
                  ChangedClient.particleSystem.getOrThrow().addParticle(LatexDripParticle.of(entity, model, partToAttach, surface, color, alpha, 100));
               }
            }
         }
      }
   }

   public static boolean isCapturing() {
      return capturingPose != null;
   }

   public static boolean capture(ModelPart part, PoseStack pose) {
      if (capturingPose == null) {
         return false;
      } else {
         handlePose.accept(part, ((PoseStackExtender)pose).copyLast());
         return true;
      }
   }

   public void render(
      PoseStack pose, MultiBufferSource bufferSource, int packedLight, T entity, float f1, float f2, float partialTicks, float bobAmount, float f3, float f4
   ) {
      List<LatexParticle> particles = ChangedClient.particleSystem.getOrThrow().getAllParticlesForEntity(entity);
      if (!particles.isEmpty()) {
         capturingPose = part -> particles.stream().anyMatch(particle -> particle.wantsPartInfo(part));
         handlePose = (part, modelPose) -> particles.stream()
               .filter(particle -> particle.wantsPartInfo(part))
               .forEach(particle -> particle.handlePartPosition(part, modelPose));
         this.parent
            .getModel()
            .renderToBuffer(
               pose,
               bufferSource.getBuffer(this.parent.getModel().renderType(this.parent.getTextureLocation(entity))),
               packedLight,
               OverlayTexture.NO_OVERLAY,
               -1
            );
         handlePose = null;
         capturingPose = null;
         particles.forEach(particle -> {
            particle.setupForRender(pose, partialTicks, SetupContext.THIRD_PERSON);
            particle.renderFromLayer(bufferSource, partialTicks);
         });
      }
   }
}

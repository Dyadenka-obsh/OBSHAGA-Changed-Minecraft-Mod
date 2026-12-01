package net.ltxprogrammer.changed.client;
import net.minecraft.core.registries.BuiltInRegistries;

import com.google.common.annotations.VisibleForTesting;
import com.google.common.base.Splitter;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.datafixers.util.Pair;
import com.mojang.logging.LogUtils;
import com.mojang.math.Transformation;
import java.io.Reader;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.Map.Entry;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import net.ltxprogrammer.changed.Changed;
import net.ltxprogrammer.changed.entity.latex.IClientLatexTypeExtensions;
import net.ltxprogrammer.changed.entity.latex.LatexType;
import net.ltxprogrammer.changed.entity.latex.SpreadingLatexType;
import net.ltxprogrammer.changed.init.ChangedLatexTypes;
import net.ltxprogrammer.changed.init.ChangedRegistry;
import net.ltxprogrammer.changed.world.LatexCoverGetter;
import net.ltxprogrammer.changed.world.LatexCoverState;
import net.minecraft.CrashReport;
import net.minecraft.CrashReportCategory;
import net.minecraft.ReportedException;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.block.ModelBlockRenderer;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.BlockElement;
import net.minecraft.client.renderer.block.model.BlockModel;
import net.minecraft.client.renderer.block.model.ItemOverrides;
import net.minecraft.client.renderer.block.model.ItemTransforms;
import net.minecraft.client.renderer.block.model.MultiVariant;
import net.minecraft.client.renderer.block.model.Variant;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.BlockModelRotation;
import net.minecraft.client.resources.model.ModelState;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.FileToIdConverter;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.PreparableReloadListener;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.PreparableReloadListener.PreparationBarrier;
import net.minecraft.util.GsonHelper;
import net.minecraft.util.RandomSource;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.Property;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.client.NamedRenderTypeManager;
import net.neoforged.neoforge.client.model.IModelBuilder;
import net.neoforged.neoforge.client.model.data.ModelData;
import net.neoforged.neoforge.client.model.geometry.UnbakedGeometryHelper;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix3f;
import org.joml.Vector3f;
import org.slf4j.Logger;

public class LatexCoveredBlocksRenderer implements PreparableReloadListener {
   private static final Logger LOGGER = LogUtils.getLogger();
   private static final ResourceLocation BLOCK_ATLAS = InventoryMenu.BLOCK_ATLAS;
   public static final FileToIdConverter MODEL_LISTER = FileToIdConverter.json("latex_cover_models");
   public static final FileToIdConverter STATE_LISTER = FileToIdConverter.json("latex_cover_model_blockstates");
   private static final ResourceLocation RENDERTYPE_SOLID = ResourceLocation.fromNamespaceAndPath("minecraft", "solid");
   private static final LatexCoveredBlocksRenderer.LatexModelDefinition.Context LATEX_MODEL_DEFINITION_CONTEXT = new LatexCoveredBlocksRenderer.LatexModelDefinition.Context();
   private static final ResourceLocation DEFAULT_TOP = Changed.modResource("default_top");
   private static final ResourceLocation DEFAULT_BOTTOM = Changed.modResource("default_bottom");
   private static final ResourceLocation DEFAULT_NORTH = Changed.modResource("default_north");
   private static final ResourceLocation DEFAULT_SOUTH = Changed.modResource("default_south");
   private static final ResourceLocation DEFAULT_EAST = Changed.modResource("default_east");
   private static final ResourceLocation DEFAULT_WEST = Changed.modResource("default_west");
   private static final ResourceLocation DEFAULT_EXTRA = Changed.modResource("default_extra");
   private static final LatexCoveredBlocksRenderer.MultiVariantFaces DEFAULT_MODEL = new LatexCoveredBlocksRenderer.MultiVariantFaces(
      Map.of(
         Direction.UP,
         new Variant(DEFAULT_TOP, BlockModelRotation.X0_Y0.getRotation(), false, 0),
         Direction.DOWN,
         new Variant(DEFAULT_BOTTOM, BlockModelRotation.X0_Y0.getRotation(), false, 0),
         Direction.NORTH,
         new Variant(DEFAULT_NORTH, BlockModelRotation.X0_Y0.getRotation(), false, 0),
         Direction.SOUTH,
         new Variant(DEFAULT_SOUTH, BlockModelRotation.X0_Y0.getRotation(), false, 0),
         Direction.EAST,
         new Variant(DEFAULT_EAST, BlockModelRotation.X0_Y0.getRotation(), false, 0),
         Direction.WEST,
         new Variant(DEFAULT_WEST, BlockModelRotation.X0_Y0.getRotation(), false, 0)
      ),
      new Variant(DEFAULT_EXTRA, BlockModelRotation.X0_Y0.getRotation(), false, 0)
   );
   private final Minecraft minecraft;
   private final BlockRenderDispatcher dispatcher;
   private final ModelBlockRenderer modelRenderer;
   private Map<LatexType, LatexCoveredBlocksRenderer.ModelSet> defaultModelSets;
   private Map<BlockState, Map<LatexType, LatexCoveredBlocksRenderer.ModelSet>> specialModelSets = new HashMap<>();
   private static final ThreadLocal<LatexCoverGetter> threadLocal = ThreadLocal.withInitial(() -> null);
   private static final Splitter COMMA_SPLITTER = Splitter.on(',');
   private static final Splitter EQUAL_SPLITTER = Splitter.on('=').limit(2);

   public LatexCoveredBlocksRenderer(Minecraft minecraft) {
      this.minecraft = minecraft;
      this.dispatcher = minecraft.getBlockRenderer();
      this.modelRenderer = this.dispatcher.getModelRenderer();
   }

   private LatexCoveredBlocksRenderer.ModelSet getModelSet(BlockState blockState, LatexCoverState coverState) {
      return this.specialModelSets.getOrDefault(blockState, this.defaultModelSets).get(coverState.getType());
   }

   public RenderType getRenderType(LatexCoverState coverState) {
      return ChangedClient.shouldBeRenderingWaveVision()
            && ((SpreadingLatexType.DarkLatex)ChangedLatexTypes.DARK_LATEX.get()).isFriendlyTo(coverState.getType())
         ? ChangedShaders.waveVisionResonantSolid(WaveVisionRenderer.LATEX_RESONANCE_NEUTRAL)
         : RenderType.solid();
   }

   public static Optional<LatexCoverGetter> getLatexCoverStateGetter() {
      return Optional.ofNullable(threadLocal.get());
   }

   private boolean wrappedTesselate(
      BlockAndTintGetter level,
      LatexCoverGetter latexCoverGetter,
      BlockPos blockPos,
      VertexConsumer bufferBuilder,
      BlockState blockState,
      LatexCoverState coverState,
      RandomSource random
   ) {
      LatexCoveredBlocksRenderer.ModelSet modelSet = this.getModelSet(blockState, coverState);
      if (blockState.isCollisionShapeFullBlock(level, blockPos)) {
         return false;
      } else {
         int blockX0 = blockPos.getX() & 15;
         int blockY0 = blockPos.getY() & 15;
         int blockZ0 = blockPos.getZ() & 15;
         int lightColor = this.getLightColor(level, blockPos);
         boolean surfaceTop = coverState.getProperties().contains(SpreadingLatexType.UP) && (Boolean)coverState.getValue(SpreadingLatexType.UP);
         boolean surfaceBottom = coverState.getProperties().contains(SpreadingLatexType.DOWN) && (Boolean)coverState.getValue(SpreadingLatexType.DOWN);
         boolean surfaceNorth = coverState.getProperties().contains(SpreadingLatexType.NORTH) && (Boolean)coverState.getValue(SpreadingLatexType.NORTH);
         boolean surfaceSouth = coverState.getProperties().contains(SpreadingLatexType.SOUTH) && (Boolean)coverState.getValue(SpreadingLatexType.SOUTH);
         boolean surfaceEast = coverState.getProperties().contains(SpreadingLatexType.EAST) && (Boolean)coverState.getValue(SpreadingLatexType.EAST);
         boolean surfaceWest = coverState.getProperties().contains(SpreadingLatexType.WEST) && (Boolean)coverState.getValue(SpreadingLatexType.WEST);
         PoseStack poseStack = new PoseStack();
         poseStack.translate((float)blockX0, (float)blockY0, (float)blockZ0);
         long seed = coverState.getSeed(blockPos);
         RenderType renderType = this.getRenderType(coverState);
         threadLocal.set(latexCoverGetter);
         if (surfaceTop && modelSet.surfaceTop != null) {
            this.modelRenderer
               .tesselateWithAO(
                  level, modelSet.surfaceTop, blockState, blockPos, poseStack, bufferBuilder, true, random, seed, lightColor, ModelData.EMPTY, renderType
               );
         }

         if (surfaceBottom && modelSet.surfaceBottom != null) {
            this.modelRenderer
               .tesselateWithAO(
                  level, modelSet.surfaceBottom, blockState, blockPos, poseStack, bufferBuilder, true, random, seed, lightColor, ModelData.EMPTY, renderType
               );
         }

         if (surfaceNorth && modelSet.surfaceNorth != null) {
            this.modelRenderer
               .tesselateWithAO(
                  level, modelSet.surfaceNorth, blockState, blockPos, poseStack, bufferBuilder, true, random, seed, lightColor, ModelData.EMPTY, renderType
               );
         }

         if (surfaceSouth && modelSet.surfaceSouth != null) {
            this.modelRenderer
               .tesselateWithAO(
                  level, modelSet.surfaceSouth, blockState, blockPos, poseStack, bufferBuilder, true, random, seed, lightColor, ModelData.EMPTY, renderType
               );
         }

         if (surfaceEast && modelSet.surfaceEast != null) {
            this.modelRenderer
               .tesselateWithAO(
                  level, modelSet.surfaceEast, blockState, blockPos, poseStack, bufferBuilder, true, random, seed, lightColor, ModelData.EMPTY, renderType
               );
         }

         if (surfaceWest && modelSet.surfaceWest != null) {
            this.modelRenderer
               .tesselateWithAO(
                  level, modelSet.surfaceWest, blockState, blockPos, poseStack, bufferBuilder, true, random, seed, lightColor, ModelData.EMPTY, renderType
               );
         }

         if (modelSet.extra != null) {
            this.modelRenderer
               .tesselateWithAO(
                  level, modelSet.extra, blockState, blockPos, poseStack, bufferBuilder, true, random, seed, lightColor, ModelData.EMPTY, renderType
               );
         }

         threadLocal.remove();
         return true;
      }
   }

   private int getLightColor(BlockAndTintGetter level, BlockPos blockPos) {
      return LevelRenderer.getLightColor(level, blockPos);
   }

   private static void vertex(
      VertexConsumer consumer, double x, double y, double z, float red, float green, float blue, float alpha, float texCoordU, float texCoordV, int packedLight
   ) {
      consumer.addVertex((float)x, (float)y, (float)z).setColor(red, green, blue, alpha).setUv(texCoordU, texCoordV).setLight(packedLight).setNormal(0.0F, 1.0F, 0.0F);
   }

   public boolean tesselate(
      BlockAndTintGetter level,
      LatexCoverGetter latexCoverGetter,
      BlockPos blockPos,
      VertexConsumer bufferBuilder,
      BlockState blockState,
      LatexCoverState coverState,
      RandomSource random
   ) {
      try {
         return this.wrappedTesselate(level, latexCoverGetter, blockPos, bufferBuilder, blockState, coverState, random);
      } catch (Throwable var11) {
         CrashReport crashreport = CrashReport.forThrowable(var11, "Tesselating latex cover in world");
         CrashReportCategory crashreportcategory = crashreport.addCategory("Block being tesselated");
         CrashReportCategory.populateBlockDetails(crashreportcategory, level, blockPos, (BlockState)null);
         throw new ReportedException(crashreport);
      }
   }

   private static IModelBuilder<?> modelBuilderFor(TextureAtlasSprite particle, ResourceLocation namedRenderType) {
      return IModelBuilder.of(true, true, true, ItemTransforms.NO_TRANSFORMS, ItemOverrides.EMPTY, particle, NamedRenderTypeManager.get(namedRenderType));
   }

   private static CompletableFuture<Map<Block, LatexCoveredBlocksRenderer.LatexModelDefinition>> loadBlockStates(ResourceManager resources, Executor executor) {
      return CompletableFuture.<Map<ResourceLocation, Resource>>supplyAsync(() -> STATE_LISTER.listMatchingResources(resources), executor)
         .thenCompose(
            namedResources -> {
               List<CompletableFuture<Pair<Block, LatexCoveredBlocksRenderer.LatexModelDefinition>>> list = new ArrayList<>(namedResources.size());

               for (Entry<ResourceLocation, Resource> entry : namedResources.entrySet()) {
                  list.add(CompletableFuture.supplyAsync(() -> {
                     ResourceLocation blockId = STATE_LISTER.fileToId(entry.getKey());
                     if (!BuiltInRegistries.BLOCK.containsKey(blockId)) {
                        LOGGER.error("Skipping {} as it does not map to a block", blockId);
                        return null;
                     } else {
                        Block block = (Block)BuiltInRegistries.BLOCK.get(blockId);

                        try {
                           Pair var4x;
                           try (Reader reader = entry.getValue().openAsReader()) {
                              var4x = Pair.of(block, LatexCoveredBlocksRenderer.LatexModelDefinition.fromStream(LATEX_MODEL_DEFINITION_CONTEXT, reader));
                           }

                           return var4x;
                        } catch (Exception var8) {
                           LOGGER.error("Failed to load model definition {}", entry.getKey(), var8);
                           return null;
                        }
                     }
                  }, executor));
               }

               return Util.sequence(list)
                  .thenApply(result -> result.stream().filter(Objects::nonNull).collect(Collectors.toUnmodifiableMap(Pair::getFirst, Pair::getSecond)));
            }
         );
   }

   @Nullable
   static <T extends Comparable<T>> T getValueHelper(Property<T> property, String p_119278_) {
      return (T)property.getValue(p_119278_).orElse(null);
   }

   private static Predicate<BlockState> predicate(StateDefinition<Block, BlockState> stateDefinition, String text) {
      Map<Property<?>, Comparable<?>> map = Maps.newHashMap();

      for (String s : COMMA_SPLITTER.split(text)) {
         Iterator<String> iterator = EQUAL_SPLITTER.split(s).iterator();
         if (iterator.hasNext()) {
            String s1 = iterator.next();
            Property<?> property = stateDefinition.getProperty(s1);
            if (property != null && iterator.hasNext()) {
               String s2 = iterator.next();
               Comparable<?> comparable = getValueHelper((Property)property, s2);
               if (comparable == null) {
                  throw new RuntimeException("Unknown value: '" + s2 + "' for blockstate property: '" + s1 + "' " + property.getPossibleValues());
               }

               map.put(property, comparable);
            } else if (!s1.isEmpty()) {
               throw new RuntimeException("Unknown blockstate property: '" + s1 + "'");
            }
         }
      }

      Block block = (Block)stateDefinition.getOwner();
      return p_119262_ -> {
         if (p_119262_ != null && p_119262_.is(block)) {
            for (Entry<Property<?>, Comparable<?>> entry : map.entrySet()) {
               if (!Objects.equals(p_119262_.getValue(entry.getKey()), entry.getValue())) {
                  return false;
               }
            }

            return true;
         } else {
            return false;
         }
      };
   }

   private static CompletableFuture<Map<BlockState, Map<LatexType, LatexCoveredBlocksRenderer.ModelSet>>> bakeBlockStateModels(
      LatexCoveredBlocksRenderer.ModelResolver modelResolver, Map<Block, LatexCoveredBlocksRenderer.LatexModelDefinition> definitions
   ) {
      List<CompletableFuture<Map<BlockState, Map<LatexType, LatexCoveredBlocksRenderer.ModelSet>>>> futures = definitions.entrySet()
         .stream()
         .map(
            definitionEntry -> {
               List<CompletableFuture<Pair<String, Map<LatexType, LatexCoveredBlocksRenderer.ModelSet>>>> list = new ArrayList<>(
                  definitionEntry.getValue().getVariants().size()
               );
               definitionEntry.getValue()
                  .getVariants()
                  .forEach(
                     (text, faces) -> list.add(
                           LatexCoveredBlocksRenderer.ModelSet.resolveModels(faces, modelResolver).thenApply(modelSets -> Pair.of(text, modelSets))
                        )
                  );
               return Util.sequence(list)
                  .thenApply(result -> result.stream().filter(Objects::nonNull).collect(Collectors.toUnmodifiableMap(Pair::getFirst, Pair::getSecond)))
                  .thenApply(
                     blockStateToModelSet -> {
                        Map<BlockState, Map<LatexType, LatexCoveredBlocksRenderer.ModelSet>> blockStateMap = Maps.newHashMap();
                        StateDefinition<Block, BlockState> stateDefinition = ((Block)definitionEntry.getKey()).getStateDefinition();
                        blockStateToModelSet.forEach(
                           (text, modelSet) -> stateDefinition.getPossibleStates().stream().filter(predicate(stateDefinition, text)).forEach(blockState -> {
                                 if (blockStateMap.containsKey(blockState)) {
                                    throw new RuntimeException("Overlapping definition for " + blockState);
                                 } else {
                                    blockStateMap.put(blockState, modelSet);
                                 }
                              })
                        );
                        return blockStateMap;
                     }
                  );
            }
         )
         .toList();
      return Util.sequence(futures)
         .thenApply(list -> list.stream().flatMap(map -> map.entrySet().stream()).collect(Collectors.toMap(Entry::getKey, Entry::getValue)));
   }

   private static CompletableFuture<Map<ResourceLocation, BlockModel>> loadBlockModels(ResourceManager resources, Executor executor) {
      return CompletableFuture.<Map<ResourceLocation, Resource>>supplyAsync(() -> MODEL_LISTER.listMatchingResources(resources), executor)
         .thenCompose(
            namedResources -> {
               List<CompletableFuture<Pair<ResourceLocation, BlockModel>>> list = new ArrayList<>(namedResources.size());

               for (Entry<ResourceLocation, Resource> entry : namedResources.entrySet()) {
                  list.add(CompletableFuture.supplyAsync(() -> {
                     try {
                        Pair var2x;
                        try (Reader reader = entry.getValue().openAsReader()) {
                           var2x = Pair.of(MODEL_LISTER.fileToId(entry.getKey()), BlockModel.fromStream(reader));
                        }

                        return var2x;
                     } catch (Exception var6) {
                        LOGGER.error("Failed to load model {}", entry.getKey(), var6);
                        return null;
                     }
                  }, executor));
               }

               return Util.sequence(list)
                  .thenApply(result -> result.stream().filter(Objects::nonNull).collect(Collectors.toUnmodifiableMap(Pair::getFirst, Pair::getSecond)));
            }
         );
   }

   private static Stream<LatexType> getCoverTypes() {
      return ChangedRegistry.LATEX_TYPE.get().stream().filter(type -> type != ChangedLatexTypes.NONE.get());
   }

   private static void bakeElements(
      IModelBuilder<?> builder,
      List<BlockElement> elements,
      IClientLatexTypeExtensions properties,
      Function<ResourceLocation, TextureAtlasSprite> getSprite,
      ModelState modelState,
      ResourceLocation modelLocation
   ) {
      Matrix3f normalMatrix = modelState.getRotation().getNormalMatrix();
      elements.forEach(blockElement -> blockElement.faces.forEach((side, face) -> {
            Vector3f normal = new Vector3f((float)side.getStepX(), (float)side.getStepY(), (float)side.getStepZ());
            normal.mul(normalMatrix);
            Direction apparentDirection = Direction.getNearest(normal.x, normal.y, normal.z);
            TextureAtlasSprite sprite = getSprite.apply(properties.getTextureForFace(apparentDirection));
            BakedQuad quad = UnbakedGeometryHelper.bakeElementFace(blockElement, face, sprite, side, modelState);
            if (face.cullForDirection() == null) {
               builder.addUnculledFace(quad);
            } else {
               builder.addCulledFace(face.cullForDirection(), quad);
            }
         }));
   }

   private static CompletableFuture<BakedModel> bakeModelAsync(
      BlockModel unbakedModel,
      IClientLatexTypeExtensions properties,
      Function<ResourceLocation, TextureAtlasSprite> getSprite,
      ModelState modelState,
      ResourceLocation modelLocation,
      Executor executor
   ) {
      return CompletableFuture.supplyAsync(
         () -> {
            IModelBuilder<? extends IModelBuilder<?>> builder = (IModelBuilder<? extends IModelBuilder<?>>)modelBuilderFor(
               getSprite.apply(properties.getTextureForParticle()), properties.getNamedRenderType()
            );
            bakeElements(builder, unbakedModel.getElements(), properties, getSprite, modelState, modelLocation);
            return builder.build();
         },
         executor
      );
   }

   public CompletableFuture<Void> reload(
      PreparationBarrier barrier,
      ResourceManager resources,
      ProfilerFiller profilerA,
      ProfilerFiller profilerB,
      Executor backgroundExecutor,
      Executor minecraftExecutor
   ) {
      return loadBlockModels(resources, backgroundExecutor)
         .thenApply(
            unbakedModels -> LatexCoveredBlocksRenderer.ModelResolver.forUnbakedMapAndAtlas(
                  (Map<ResourceLocation, BlockModel>)unbakedModels, this.minecraft.getTextureAtlas(BLOCK_ATLAS), backgroundExecutor
               )
         )
         .<LatexCoveredBlocksRenderer.ModelResolver>thenCompose(barrier::wait)
         .thenCompose(resolver -> LatexCoveredBlocksRenderer.ModelSet.resolveModels(DEFAULT_MODEL, resolver).thenApplyAsync(defaultModelSets -> {
               this.defaultModelSets = (Map<LatexType, LatexCoveredBlocksRenderer.ModelSet>)defaultModelSets;
               return resolver;
            }, minecraftExecutor))
         .thenCombine(loadBlockStates(resources, minecraftExecutor), LatexCoveredBlocksRenderer::bakeBlockStateModels)
         .thenCompose(Function.identity())
         .thenAcceptAsync(
            bakedModels -> this.specialModelSets = (Map<BlockState, Map<LatexType, LatexCoveredBlocksRenderer.ModelSet>>)bakedModels, minecraftExecutor
         );
   }

   public static class LatexModelDefinition {
      private final Map<String, LatexCoveredBlocksRenderer.MultiVariantFaces> variants = Maps.newLinkedHashMap();

      public static LatexCoveredBlocksRenderer.LatexModelDefinition fromStream(
         LatexCoveredBlocksRenderer.LatexModelDefinition.Context context, Reader p_111542_
      ) {
         return (LatexCoveredBlocksRenderer.LatexModelDefinition)GsonHelper.fromJson(
            context.gson, p_111542_, LatexCoveredBlocksRenderer.LatexModelDefinition.class
         );
      }

      public static LatexCoveredBlocksRenderer.LatexModelDefinition fromJsonElement(
         LatexCoveredBlocksRenderer.LatexModelDefinition.Context context, JsonElement p_250730_
      ) {
         return (LatexCoveredBlocksRenderer.LatexModelDefinition)context.gson.fromJson(p_250730_, LatexCoveredBlocksRenderer.LatexModelDefinition.class);
      }

      public LatexModelDefinition(Map<String, LatexCoveredBlocksRenderer.MultiVariantFaces> variants) {
         this.variants.putAll(variants);
      }

      public LatexModelDefinition(List<LatexCoveredBlocksRenderer.LatexModelDefinition> definitions) {
         for (LatexCoveredBlocksRenderer.LatexModelDefinition definition : definitions) {
            this.variants.putAll(definition.variants);
         }
      }

      @VisibleForTesting
      public boolean hasVariant(String variantName) {
         return this.variants.get(variantName) != null;
      }

      @VisibleForTesting
      public LatexCoveredBlocksRenderer.MultiVariantFaces getVariant(String variantName) {
         LatexCoveredBlocksRenderer.MultiVariantFaces multivariant = this.variants.get(variantName);
         if (multivariant == null) {
            throw new LatexCoveredBlocksRenderer.LatexModelDefinition.MissingVariantException();
         } else {
            return multivariant;
         }
      }

      @Override
      public boolean equals(Object object) {
         if (this == object) {
            return true;
         } else {
            return object instanceof LatexCoveredBlocksRenderer.LatexModelDefinition latexModelDefinition
               ? this.variants.equals(latexModelDefinition.variants)
               : false;
         }
      }

      @Override
      public int hashCode() {
         return 31 * this.variants.hashCode();
      }

      public Map<String, LatexCoveredBlocksRenderer.MultiVariantFaces> getVariants() {
         return this.variants;
      }

      @VisibleForTesting
      public Set<LatexCoveredBlocksRenderer.MultiVariantFaces> getMultiVariants() {
         return Sets.newHashSet(this.variants.values());
      }

      @OnlyIn(Dist.CLIENT)
      public static final class Context {
         protected final Gson gson = new GsonBuilder()
            .registerTypeAdapter(LatexCoveredBlocksRenderer.LatexModelDefinition.class, new LatexCoveredBlocksRenderer.LatexModelDefinition.Deserializer())
            .registerTypeAdapter(Variant.class, new net.minecraft.client.renderer.block.model.Variant.Deserializer())
            .registerTypeAdapter(MultiVariant.class, new net.minecraft.client.renderer.block.model.MultiVariant.Deserializer())
            .registerTypeAdapter(LatexCoveredBlocksRenderer.MultiVariantFaces.class, new LatexCoveredBlocksRenderer.MultiVariantFaces.Deserializer())
            .create();
         private StateDefinition<Block, BlockState> definition;

         public StateDefinition<Block, BlockState> getDefinition() {
            return this.definition;
         }

         public void setDefinition(StateDefinition<Block, BlockState> p_111553_) {
            this.definition = p_111553_;
         }
      }

      @OnlyIn(Dist.CLIENT)
      public static class Deserializer implements JsonDeserializer<LatexCoveredBlocksRenderer.LatexModelDefinition> {
         public LatexCoveredBlocksRenderer.LatexModelDefinition deserialize(JsonElement p_111559_, Type p_111560_, JsonDeserializationContext p_111561_) throws JsonParseException {
            JsonObject jsonobject = p_111559_.getAsJsonObject();
            Map<String, LatexCoveredBlocksRenderer.MultiVariantFaces> map = this.getVariants(p_111561_, jsonobject);
            if (!map.isEmpty()) {
               return new LatexCoveredBlocksRenderer.LatexModelDefinition(map);
            } else {
               throw new JsonParseException("'variants' not found");
            }
         }

         protected Map<String, LatexCoveredBlocksRenderer.MultiVariantFaces> getVariants(JsonDeserializationContext p_111556_, JsonObject p_111557_) {
            Map<String, LatexCoveredBlocksRenderer.MultiVariantFaces> map = Maps.newHashMap();
            if (p_111557_.has("variants")) {
               JsonObject jsonobject = GsonHelper.getAsJsonObject(p_111557_, "variants");

               for (Entry<String, JsonElement> entry : jsonobject.entrySet()) {
                  map.put(
                     entry.getKey(),
                     (LatexCoveredBlocksRenderer.MultiVariantFaces)p_111556_.deserialize(entry.getValue(), LatexCoveredBlocksRenderer.MultiVariantFaces.class)
                  );
               }
            }

            return map;
         }
      }

      @OnlyIn(Dist.CLIENT)
      protected class MissingVariantException extends RuntimeException {
      }
   }

   public interface ModelResolver {
      CompletableFuture<BakedModel> resolve(LatexType var1, ResourceLocation var2, ModelState var3);

      default LatexCoveredBlocksRenderer.TypedModelResolver withType(LatexType type) {
         return (modelLocation, modelState) -> this.resolve(type, modelLocation, modelState);
      }

      static LatexCoveredBlocksRenderer.ModelResolver forUnbakedMapAndAtlas(
         Map<ResourceLocation, BlockModel> models, Function<ResourceLocation, TextureAtlasSprite> getSprite, Executor executor
      ) {
         return (latexType, modelLocation, modelState) -> LatexCoveredBlocksRenderer.bakeModelAsync(
               models.get(modelLocation), IClientLatexTypeExtensions.of(latexType), getSprite, modelState, modelLocation, executor
            );
      }
   }

   public static class ModelSet {
      @Nullable
      private final BakedModel surfaceTop;
      @Nullable
      private final BakedModel surfaceBottom;
      @Nullable
      private final BakedModel surfaceNorth;
      @Nullable
      private final BakedModel surfaceSouth;
      @Nullable
      private final BakedModel surfaceEast;
      @Nullable
      private final BakedModel surfaceWest;
      @Nullable
      private final BakedModel extra;

      public ModelSet(
         @Nullable BakedModel surfaceTop,
         @Nullable BakedModel surfaceBottom,
         @Nullable BakedModel surfaceNorth,
         @Nullable BakedModel surfaceSouth,
         @Nullable BakedModel surfaceEast,
         @Nullable BakedModel surfaceWest,
         @Nullable BakedModel extra
      ) {
         this.surfaceTop = surfaceTop;
         this.surfaceBottom = surfaceBottom;
         this.surfaceNorth = surfaceNorth;
         this.surfaceSouth = surfaceSouth;
         this.surfaceEast = surfaceEast;
         this.surfaceWest = surfaceWest;
         this.extra = extra;
      }

      private static CompletableFuture<BakedModel> getOrNull(@Nullable Variant variant, LatexCoveredBlocksRenderer.TypedModelResolver resolver) {
         return variant == null
            ? CompletableFuture.completedFuture(null)
            : resolver.resolve(variant.getModelLocation(), variant)
               .exceptionally(
                  e -> {
                     ResourceLocation modelLocation = variant.getModelLocation();
                     if (!modelLocation.equals(LatexCoveredBlocksRenderer.DEFAULT_BOTTOM)
                        && !modelLocation.equals(LatexCoveredBlocksRenderer.DEFAULT_TOP)
                        && !modelLocation.equals(LatexCoveredBlocksRenderer.DEFAULT_NORTH)
                        && !modelLocation.equals(LatexCoveredBlocksRenderer.DEFAULT_SOUTH)
                        && !modelLocation.equals(LatexCoveredBlocksRenderer.DEFAULT_EAST)
                        && !modelLocation.equals(LatexCoveredBlocksRenderer.DEFAULT_WEST)
                        && !modelLocation.equals(LatexCoveredBlocksRenderer.DEFAULT_EXTRA)) {
                        LatexCoveredBlocksRenderer.LOGGER.error("Failed to resolve model {} : {}", variant.getModelLocation(), e);
                        return null;
                     } else {
                        return null;
                     }
                  }
               );
      }

      public static CompletableFuture<Map<LatexType, LatexCoveredBlocksRenderer.ModelSet>> resolveModels(
         LatexCoveredBlocksRenderer.MultiVariantFaces multiVariantFaces, LatexCoveredBlocksRenderer.ModelResolver resolver
      ) {
         List<CompletableFuture<Pair<LatexType, LatexCoveredBlocksRenderer.ModelSet>>> modelSetByType = LatexCoveredBlocksRenderer.getCoverTypes()
            .map(
               latexType -> {
                  LatexCoveredBlocksRenderer.TypedModelResolver typedResolver = resolver.withType(latexType);
                  return Util.sequence(
                        List.of(
                           getOrNull(multiVariantFaces.faces.get(Direction.UP), typedResolver),
                           getOrNull(multiVariantFaces.faces.get(Direction.DOWN), typedResolver),
                           getOrNull(multiVariantFaces.faces.get(Direction.NORTH), typedResolver),
                           getOrNull(multiVariantFaces.faces.get(Direction.SOUTH), typedResolver),
                           getOrNull(multiVariantFaces.faces.get(Direction.EAST), typedResolver),
                           getOrNull(multiVariantFaces.faces.get(Direction.WEST), typedResolver),
                           getOrNull(multiVariantFaces.extra, typedResolver)
                        )
                     )
                     .thenApply(
                        bakedModels -> Pair.of(
                              latexType,
                              new LatexCoveredBlocksRenderer.ModelSet(
                                 (BakedModel)bakedModels.get(0),
                                 (BakedModel)bakedModels.get(1),
                                 (BakedModel)bakedModels.get(2),
                                 (BakedModel)bakedModels.get(3),
                                 (BakedModel)bakedModels.get(4),
                                 (BakedModel)bakedModels.get(5),
                                 (BakedModel)bakedModels.get(6)
                              )
                           )
                     );
               }
            )
            .toList();
         return Util.sequence(modelSetByType)
            .thenApply(result -> result.stream().filter(Objects::nonNull).collect(Collectors.toUnmodifiableMap(Pair::getFirst, Pair::getSecond)));
      }

      @Nullable
      public BakedModel getModel(Direction surface) {
         return switch (surface) {
            case UP -> this.surfaceTop;
            case DOWN -> this.surfaceBottom;
            case NORTH -> this.surfaceNorth;
            case SOUTH -> this.surfaceSouth;
            case EAST -> this.surfaceEast;
            case WEST -> this.surfaceWest;
            default -> throw new IncompatibleClassChangeError();
         };
      }

      @Nullable
      public TextureAtlasSprite getParticleIcon() {
         return this.surfaceTop == null ? null : this.surfaceTop.getParticleIcon(ModelData.EMPTY);
      }

      @Nullable
      public BakedModel getExtraModel() {
         return this.extra;
      }
   }

   public static class MultiVariantFaces {
      private final Map<Direction, Variant> faces;
      private final Variant extra;

      public MultiVariantFaces(Map<Direction, Variant> faces, Variant extra) {
         this.faces = faces;
         this.extra = extra;
      }

      @OnlyIn(Dist.CLIENT)
      public static class Deserializer implements JsonDeserializer<LatexCoveredBlocksRenderer.MultiVariantFaces> {
         private Variant deserializeOrNull(JsonElement element, JsonDeserializationContext context) {
            return element.isJsonNull() ? null : (Variant)context.deserialize(element, Variant.class);
         }

         public LatexCoveredBlocksRenderer.MultiVariantFaces deserialize(JsonElement element, Type type, JsonDeserializationContext context) throws JsonParseException {
            Map<Direction, Variant> map = Maps.newHashMap();
            if (!element.isJsonObject()) {
               throw new JsonParseException("Element is an object");
            } else {
               JsonObject object = element.getAsJsonObject();
               if (object.has("top")) {
                  map.put(Direction.UP, this.deserializeOrNull(object.get("top"), context));
               } else {
                  map.put(Direction.UP, new Variant(LatexCoveredBlocksRenderer.DEFAULT_TOP, Transformation.identity(), false, 1));
               }

               if (object.has("bottom")) {
                  map.put(Direction.DOWN, this.deserializeOrNull(object.get("bottom"), context));
               } else {
                  map.put(Direction.DOWN, new Variant(LatexCoveredBlocksRenderer.DEFAULT_BOTTOM, Transformation.identity(), false, 1));
               }

               if (object.has("north")) {
                  map.put(Direction.NORTH, this.deserializeOrNull(object.get("north"), context));
               } else {
                  map.put(Direction.NORTH, new Variant(LatexCoveredBlocksRenderer.DEFAULT_NORTH, Transformation.identity(), false, 1));
               }

               if (object.has("south")) {
                  map.put(Direction.SOUTH, this.deserializeOrNull(object.get("south"), context));
               } else {
                  map.put(Direction.SOUTH, new Variant(LatexCoveredBlocksRenderer.DEFAULT_SOUTH, Transformation.identity(), false, 1));
               }

               if (object.has("east")) {
                  map.put(Direction.EAST, this.deserializeOrNull(object.get("east"), context));
               } else {
                  map.put(Direction.EAST, new Variant(LatexCoveredBlocksRenderer.DEFAULT_EAST, Transformation.identity(), false, 1));
               }

               if (object.has("west")) {
                  map.put(Direction.WEST, this.deserializeOrNull(object.get("west"), context));
               } else {
                  map.put(Direction.WEST, new Variant(LatexCoveredBlocksRenderer.DEFAULT_WEST, Transformation.identity(), false, 1));
               }

               Variant extraModel;
               if (object.has("extra")) {
                  extraModel = this.deserializeOrNull(object.get("extra"), context);
               } else {
                  extraModel = new Variant(LatexCoveredBlocksRenderer.DEFAULT_EXTRA, Transformation.identity(), false, 1);
               }

               return new LatexCoveredBlocksRenderer.MultiVariantFaces(map, extraModel);
            }
         }
      }
   }

   public interface TypedModelResolver {
      CompletableFuture<BakedModel> resolve(ResourceLocation var1, ModelState var2);
   }
}

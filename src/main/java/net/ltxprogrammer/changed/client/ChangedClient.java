package net.ltxprogrammer.changed.client;
import net.minecraft.core.registries.BuiltInRegistries;

import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;
import net.ltxprogrammer.changed.Changed;
import net.ltxprogrammer.changed.client.animations.AnimationAssociations;
import net.ltxprogrammer.changed.client.animations.AnimationDefinitions;
import net.ltxprogrammer.changed.client.debug.ChangedDebugRenderer;
import net.ltxprogrammer.changed.client.latexparticles.LatexParticleEngine;
import net.ltxprogrammer.changed.client.latexparticles.SetupContext;
import net.ltxprogrammer.changed.client.renderer.ChangedEntityWithOutLevelRenderer;
import net.ltxprogrammer.changed.client.renderer.blockentity.ChangedBlockEntityWithoutLevelRenderer;
import net.ltxprogrammer.changed.client.renderer.layers.FirstPersonLayer;
import net.ltxprogrammer.changed.client.renderer.layers.LatexParticlesLayer;
import net.ltxprogrammer.changed.client.sound.GasSFX;
import net.ltxprogrammer.changed.entity.ChangedEntity;
import net.ltxprogrammer.changed.entity.VisionType;
import net.ltxprogrammer.changed.entity.variant.TransfurVariantInstance;
import net.ltxprogrammer.changed.init.ChangedBlocks;
import net.ltxprogrammer.changed.init.ChangedEntities;
import net.ltxprogrammer.changed.init.ChangedFluids;
import net.ltxprogrammer.changed.init.ChangedItems;
import net.ltxprogrammer.changed.item.Syringe;
import net.ltxprogrammer.changed.process.ProcessTransfur;
import net.ltxprogrammer.changed.util.Cacheable;
import net.ltxprogrammer.changed.util.EntityUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.ParticleStatus;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.BiomeColors;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.core.BlockPos;
import net.minecraft.server.packs.resources.PreparableReloadListener;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.FoliageColor;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.AABB;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.client.ChunkRenderTypeSet;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent.Block;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent.Item;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent.Stage;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.fml.event.lifecycle.FMLLoadCompleteEvent;
import org.joml.Vector3f;

@OnlyIn(Dist.CLIENT)
public class ChangedClient {
   public static long clientTicks = 0L;
   public static final Cacheable<LatexParticleEngine> particleSystem = Cacheable.of(() -> new LatexParticleEngine(Minecraft.getInstance()));
   public static final Cacheable<ChangedBlockEntityWithoutLevelRenderer> itemRenderer = Cacheable.of(
      () -> new ChangedBlockEntityWithoutLevelRenderer(Minecraft.getInstance().getBlockEntityRenderDispatcher(), Minecraft.getInstance().getEntityModels())
   );
   public static final Cacheable<ChangedEntityWithOutLevelRenderer> itemEntityRenderer = Cacheable.of(
      () -> new ChangedEntityWithOutLevelRenderer(Minecraft.getInstance().getBlockEntityRenderDispatcher(), Minecraft.getInstance().getEntityModels(), Minecraft.getInstance().getEntityRenderDispatcher())
   );
   public static final Cacheable<AbilityColors> abilityColors = Cacheable.of(AbilityColors::createDefault);
   public static final Cacheable<AbilityRenderer> abilityRenderer = Cacheable.of(
      () -> new AbilityRenderer(Minecraft.getInstance().getTextureManager(), Minecraft.getInstance().getModelManager(), abilityColors.getOrThrow())
   );
   public static final Cacheable<LatexCoveredBlocksRenderer> latexCoveredBlocksRenderer = Cacheable.of(
      () -> new LatexCoveredBlocksRenderer(Minecraft.getInstance())
   );
   public static final Cacheable<WallSignTextureManager> wallSigns = Cacheable.of(() -> new WallSignTextureManager(Minecraft.getInstance().getTextureManager()));
   public static final Cacheable<ChangedDebugRenderer> debugRenderer = Cacheable.of(() -> new ChangedDebugRenderer(Minecraft.getInstance()));
   private static final ThreadLocal<Function<RenderType, RenderType>> CHUNK_RENDER_TYPE_SET_OVERRIDE = ThreadLocal.withInitial(() -> null);
   private static List<Consumer<VertexConsumer>> TRANSLUCENT_CONSUMERS = new ArrayList<>();
   private static ChangedClient.WaveVisionRenderPhase phase = ChangedClient.WaveVisionRenderPhase.TERRAIN;
   private static boolean renderingWaveVision = false;
   private static float waveEffect = 0.0F;
   private static Vector3f waveResonance = new Vector3f(0.0F);

   public static ChunkRenderTypeSet createRenderTypeSetWithOverride(ChunkRenderTypeSet toWrap, Function<RenderType, RenderType> function) {
      CHUNK_RENDER_TYPE_SET_OVERRIDE.set(function);
      return ChunkRenderTypeSet.of(toWrap.asList());
   }

   public static Function<RenderType, RenderType> acceptNextRenderTypeSetOverride() {
      Function<RenderType, RenderType> next = CHUNK_RENDER_TYPE_SET_OVERRIDE.get();
      CHUNK_RENDER_TYPE_SET_OVERRIDE.remove();
      return next;
   }

   public static void registerEventListeners() {
      Changed.addEventListener(ChangedClient::afterRenderStage);
      Changed.addEventListener(ChangedClient::onClientTick);
   }

   public static void onClientFinishSetup(FMLLoadCompleteEvent event) {
      event.enqueueWork(() -> {
         ChangedFluids.APPLY_RENDER_LAYERS.forEach(Runnable::run);
      });
   }

   public static void onRegisterClientExtensions(net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent event) {
      event.registerFluidType(new net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions() {
         private static final net.minecraft.resources.ResourceLocation STILL = Changed.modResource("block/dark_latex_block_top");
         private static final net.minecraft.resources.ResourceLocation FLOW = Changed.modResource("block/dark_latex_fluid_flow");
         private static final net.minecraft.resources.ResourceLocation OVERLAY = Changed.modResource("block/dark_latex_fluid_overlay");
         private static final net.minecraft.resources.ResourceLocation RENDER_OVERLAY = Changed.modResource("textures/block/dark_latex_fluid_flow.png");
         @Override public net.minecraft.resources.ResourceLocation getStillTexture() { return STILL; }
         @Override public net.minecraft.resources.ResourceLocation getFlowingTexture() { return FLOW; }
         @Override public net.minecraft.resources.ResourceLocation getOverlayTexture() { return OVERLAY; }
         @Override public net.minecraft.resources.ResourceLocation getRenderOverlayTexture(Minecraft mc) { return RENDER_OVERLAY; }
      }, ChangedFluids.DARK_LATEX_FLUID.get());

      event.registerFluidType(new net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions() {
         private static final net.minecraft.resources.ResourceLocation STILL = Changed.modResource("block/white_latex_block_top");
         private static final net.minecraft.resources.ResourceLocation FLOW = Changed.modResource("block/white_latex_fluid_flow");
         private static final net.minecraft.resources.ResourceLocation OVERLAY = Changed.modResource("block/white_latex_fluid_overlay");
         private static final net.minecraft.resources.ResourceLocation RENDER_OVERLAY = Changed.modResource("textures/block/white_latex_fluid_flow.png");
         @Override public net.minecraft.resources.ResourceLocation getStillTexture() { return STILL; }
         @Override public net.minecraft.resources.ResourceLocation getFlowingTexture() { return FLOW; }
         @Override public net.minecraft.resources.ResourceLocation getOverlayTexture() { return OVERLAY; }
         @Override public net.minecraft.resources.ResourceLocation getRenderOverlayTexture(Minecraft mc) { return RENDER_OVERLAY; }
      }, ChangedFluids.WHITE_LATEX_FLUID.get());

      event.registerFluidType(new net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions() {
         private static final net.minecraft.resources.ResourceLocation GAS = Changed.modResource("block/skunk_gas");
         @Override public net.minecraft.resources.ResourceLocation getStillTexture() { return GAS; }
         @Override public net.minecraft.resources.ResourceLocation getFlowingTexture() { return GAS; }
         @Override public int getTintColor() { return 0x7FFFFFFF; }
      }, ChangedFluids.SKUNK_TRANSFUR_GAS.get());

      event.registerFluidType(new net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions() {
         private static final net.minecraft.resources.ResourceLocation GAS = Changed.modResource("block/tiger_gas");
         @Override public net.minecraft.resources.ResourceLocation getStillTexture() { return GAS; }
         @Override public net.minecraft.resources.ResourceLocation getFlowingTexture() { return GAS; }
         @Override public int getTintColor() { return 0x7FFFFFFF; }
      }, ChangedFluids.TIGER_TRANSFUR_GAS.get());

      event.registerFluidType(new net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions() {
         private static final net.minecraft.resources.ResourceLocation GAS = Changed.modResource("block/wolf_gas");
         @Override public net.minecraft.resources.ResourceLocation getStillTexture() { return GAS; }
         @Override public net.minecraft.resources.ResourceLocation getFlowingTexture() { return GAS; }
         @Override public int getTintColor() { return 0x7FFFFFFF; }
      }, ChangedFluids.WOLF_TRANSFUR_GAS.get());

      event.registerItem(new net.neoforged.neoforge.client.extensions.common.IClientItemExtensions() {
         @Override
         public net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer getCustomRenderer() {
            return ChangedClient.itemRenderer.get();
         }
      }, ChangedBlocks.PILLOWS.values().stream().map(holder -> holder.get().asItem()).toArray(net.minecraft.world.item.Item[]::new));
   }

   public static void registerReloadListeners(Consumer<PreparableReloadListener> resourceManager) {
      resourceManager.accept(particleSystem.getOrThrow());
      resourceManager.accept((PreparableReloadListener)abilityRenderer.getOrThrow());
      resourceManager.accept(latexCoveredBlocksRenderer.getOrThrow());
      resourceManager.accept((PreparableReloadListener)wallSigns.getOrThrow());
      resourceManager.accept(AnimationDefinitions.INSTANCE);
      resourceManager.accept(AnimationAssociations.INSTANCE);
   }

   public static void afterRenderStage(RenderLevelStageEvent event) {
      if (event.getStage() == Stage.AFTER_PARTICLES) {
         particleSystem.get()
            .render(
               event.getPoseStack(),
               Minecraft.getInstance().gameRenderer.lightTexture(),
               event.getCamera(),
               event.getPartialTick().getGameTimeDeltaPartialTick(false),
               event.getFrustum(),
               SetupContext.THIRD_PERSON
            );
         FirstPersonLayer.renderFirstPersonLayersOnFace(event.getPoseStack(), event.getCamera(), event.getPartialTick().getGameTimeDeltaPartialTick(false));
      }
   }

   public static double getAcceptableParticleDistanceSqr() {
      return switch ((ParticleStatus)Minecraft.getInstance().options.particles().get()) {
         case ALL -> 1.0E16;
         case DECREASED -> 4096.0;
         case MINIMAL -> 256.0;
         default -> 16384.0;
      };
   }

   protected static void addLatexParticleToChangedEntity(ChangedEntity entity) {
      if (!particleSystem.getOrThrow().pauseForReload()) {
         if (!(entity.getRandom().nextFloat() > entity.getDripRate(1.0F - entity.computeHealthRatio()))) {
            if (Minecraft.getInstance().cameraEntity == null || !(entity.distanceToSqr(Minecraft.getInstance().cameraEntity) > getAcceptableParticleDistanceSqr())) {
               if (Minecraft.getInstance().getEntityRenderDispatcher().getRenderer(entity) instanceof LivingEntityRenderer<?, ?> livingEntityRenderer) {
                  for (RenderLayer<? extends LivingEntity, ? extends EntityModel<? extends LivingEntity>> layer : livingEntityRenderer.layers) {
                     if (layer instanceof LatexParticlesLayer<?, ?> latexParticlesLayer) {
                        latexParticlesLayer.createNewDripParticle(entity);
                        break;
                     }
                  }
               }
            }
         }
      }
   }

   protected static void addLatexParticleToAssimilatedEntity(PathfinderMob entity) {
      if (!particleSystem.getOrThrow().pauseForReload()) {
         if (ProcessTransfur.isMobAssimilated(entity)) {
            if (!(entity.getRandom().nextFloat() > 0.05F)) {
               if (Minecraft.getInstance().cameraEntity == null || !(entity.distanceToSqr(Minecraft.getInstance().cameraEntity) > getAcceptableParticleDistanceSqr())) {
                  if (Minecraft.getInstance().getEntityRenderDispatcher().getRenderer(entity) instanceof LivingEntityRenderer<?, ?> livingEntityRenderer) {
                     for (RenderLayer<? extends LivingEntity, ? extends EntityModel<? extends LivingEntity>> layer : livingEntityRenderer.layers) {
                        if (layer instanceof LatexParticlesLayer<?, ?> latexParticlesLayer) {
                           latexParticlesLayer.createNewDripParticle(entity);
                           break;
                        }
                     }
                  }
               }
            }
         }
      }
   }

   protected static void addLatexParticleToPlayer(Player entity) {
      ProcessTransfur.ifPlayerTransfurred(entity, (Consumer<net.ltxprogrammer.changed.entity.variant.TransfurVariantInstance<?>>) variant -> addLatexParticleToChangedEntity(variant.getChangedEntity()));
   }

   public static void onClientTick(ClientTickEvent.Post event) {
      Minecraft minecraft = Minecraft.getInstance();
      if (minecraft.level != null && particleSystem.getOrThrow().tick()) {
         BlockPos cameraPos = minecraft.gameRenderer.getMainCamera().getBlockPosition();
         AABB aabb = AABB.of(BoundingBox.fromCorners(cameraPos.offset(-64, -64, -64), cameraPos.offset(64, 64, 64)));
         minecraft.level.getEntitiesOfClass(ChangedEntity.class, aabb).forEach(ChangedClient::addLatexParticleToChangedEntity);
         minecraft.level.getEntitiesOfClass(Player.class, aabb).forEach(ChangedClient::addLatexParticleToPlayer);
         minecraft.level.getEntitiesOfClass(PathfinderMob.class, aabb).forEach(ChangedClient::addLatexParticleToAssimilatedEntity);
      }

      clientTicks++;
      GasSFX.ensureGasSfx();
   }

   public static void runRecordedTranslucentRender(MultiBufferSource buffers, RenderType renderType) {
      VertexConsumer buffer = buffers.getBuffer(renderType);
      TRANSLUCENT_CONSUMERS.forEach(consumer -> consumer.accept(buffer));
      TRANSLUCENT_CONSUMERS.clear();
   }

   public static void recordTranslucentRender(MultiBufferSource buffers, RenderType renderType, Consumer<VertexConsumer> consumer) {
      if (renderType == RenderType.translucent()) {
         TRANSLUCENT_CONSUMERS.add(consumer);
      } else {
         consumer.accept(buffers.getBuffer(renderType));
      }
   }

   public static ChangedClient.WaveVisionRenderPhase getWaveRenderPhase() {
      return phase;
   }

   public static void setWaveRenderPhase(ChangedClient.WaveVisionRenderPhase phase) {
      ChangedClient.phase = phase;
   }

   public static boolean shouldBeRenderingWaveVision() {
      Minecraft minecraft = Minecraft.getInstance();
      return minecraft == null
         ? false
         : ProcessTransfur.getPlayerTransfurVariantSafe(EntityUtil.playerOrNull(minecraft.cameraEntity))
            .map(variant -> variant.visionType == VisionType.WAVE_VISION)
            .orElse(false);
   }

   public static float setupWaveVisionEffect(float partialTicks) {
      float effect = ProcessTransfur.getPlayerTransfurVariantSafe(EntityUtil.playerOrNull(Minecraft.getInstance().cameraEntity))
         .filter(variant -> variant.visionType == VisionType.WAVE_VISION)
         .map(TransfurVariantInstance::getTicksInWaveVision)
         .map(ticks -> (float)ticks.intValue() + partialTicks)
         .orElse(0.0F);
      waveEffect = effect * 0.5F;
      return waveEffect;
   }

   public static void setRenderingWaveVision(boolean renderingWaveVision) {
      ChangedClient.renderingWaveVision = renderingWaveVision;
   }

   public static boolean isRenderingWaveVision() {
      return renderingWaveVision;
   }

   public static float getWaveEffect() {
      return waveEffect;
   }

   public static void setWaveResonance(Vector3f resonance) {
      waveResonance = resonance;
   }

   public static void resetWaveResonance() {
      waveResonance = new Vector3f(0.0F);
   }

   public static Vector3f getWaveResonance() {
      return waveResonance;
   }

   public static void onBlockColorsInit(Block event) {
      event.register((state, level, pos, layer) -> {
         return switch (layer) {
            case 0 -> level != null && pos != null ? BiomeColors.getAverageFoliageColor(level, pos) : FoliageColor.getDefaultColor();
            case 1 -> 16777215;
            default -> -1;
         };
      }, new net.minecraft.world.level.block.Block[]{(net.minecraft.world.level.block.Block)ChangedBlocks.ORANGE_TREE_LEAVES.get()});
   }

   public static void onItemColorsInit(Item event) {
      event.register(
         (stack, layer) -> {
            return switch (layer) {
               case 0 -> Syringe.getVariant(stack) != null
               ? ChangedEntities.getEntityColorBack(BuiltInRegistries.ENTITY_TYPE.getKey(Syringe.getVariant(stack).getEntityType()))
               : 15790320;
               case 1 -> Syringe.getVariant(stack) != null
               ? ChangedEntities.getEntityColorFront(BuiltInRegistries.ENTITY_TYPE.getKey(Syringe.getVariant(stack).getEntityType()))
               : 15790320;
               default -> -1;
            };
         },
         new ItemLike[]{(ItemLike)ChangedItems.LATEX_SYRINGE.get(), (ItemLike)ChangedItems.LATEX_TIPPED_ARROW.get(), (ItemLike)ChangedItems.LATEX_FLASK.get()}
      );
      event.register(
         (stack, layer) -> layer > 0
            ? -1
            : net.minecraft.util.FastColor.ARGB32.opaque(
               net.minecraft.world.item.component.DyedItemColor.getOrDefault(
                  stack, net.minecraft.world.item.component.DyedItemColor.LEATHER_COLOR
               )
            ),
         ChangedItems.LEATHER_LOWER_ABDOMEN_ARMOR.get(),
         ChangedItems.LEATHER_UPPER_ABDOMEN_ARMOR.get(),
         ChangedItems.LEATHER_QUADRUPEDAL_BOOTS.get(),
         ChangedItems.LEATHER_QUADRUPEDAL_LEGGINGS.get()
      );
      event.register((stack, layer) -> {
         return switch (layer) {
            case 0 -> FoliageColor.getDefaultColor();
            case 1 -> 16777215;
            default -> -1;
         };
      }, new ItemLike[]{(ItemLike)ChangedBlocks.ORANGE_TREE_LEAVES.get()});
   }

   public static enum WaveVisionRenderPhase {
      TERRAIN,
      ENTITIES,
      BLOCK_ENTITIES;
   }
}

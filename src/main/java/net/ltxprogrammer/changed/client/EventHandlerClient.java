package net.ltxprogrammer.changed.client;
import net.ltxprogrammer.changed.network.ChangedPackets;

import com.mojang.blaze3d.platform.GlUtil;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.datafixers.util.Pair;
import net.ltxprogrammer.changed.Changed;
import net.ltxprogrammer.changed.ability.AbstractAbility;
import net.ltxprogrammer.changed.ability.GrabEntityAbility;
import net.ltxprogrammer.changed.ability.GrabEntityAbilityInstance;
import net.ltxprogrammer.changed.client.gui.ContentWarningScreen;
import net.ltxprogrammer.changed.client.renderer.layers.DarkLatexMaskLayer;
import net.ltxprogrammer.changed.client.renderer.layers.GasMaskLayer;
import net.ltxprogrammer.changed.client.renderer.layers.LatexParticlesLayer;
import net.ltxprogrammer.changed.client.tfanimations.TransfurAnimator;
import net.ltxprogrammer.changed.effect.particle.EmoteParticle;
import net.ltxprogrammer.changed.effect.particle.GasParticle;
import net.ltxprogrammer.changed.effect.particle.LatexDripParticle;
import net.ltxprogrammer.changed.effect.particle.TscSweepParticle;
import net.ltxprogrammer.changed.entity.ChangedEntity;
import net.ltxprogrammer.changed.entity.LivingEntityDataExtension;
import net.ltxprogrammer.changed.entity.PlayerDataExtension;
import net.ltxprogrammer.changed.entity.PlayerMover;
import net.ltxprogrammer.changed.entity.SeatEntity;
import net.ltxprogrammer.changed.entity.latex.IClientLatexTypeExtensions;
import net.ltxprogrammer.changed.entity.variant.TransfurVariantInstance;
import net.ltxprogrammer.changed.fluid.AbstractLatexFluid;
import net.ltxprogrammer.changed.init.ChangedAbilities;
import net.ltxprogrammer.changed.init.ChangedGameRules;
import net.ltxprogrammer.changed.init.ChangedParticles;
import net.ltxprogrammer.changed.init.ChangedTags;
import net.ltxprogrammer.changed.network.packet.QueryTransfurPacket;
import net.ltxprogrammer.changed.process.ProcessTransfur;
import net.ltxprogrammer.changed.util.Color3;
import net.ltxprogrammer.changed.util.PatreonBenefits;
import net.ltxprogrammer.changed.world.LatexCoverGetter;
import net.ltxprogrammer.changed.world.LatexCoverHitResult;
import net.ltxprogrammer.changed.world.LatexCoverState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent;
import net.neoforged.neoforge.client.event.RegisterNamedRenderTypesEvent;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;
import net.neoforged.neoforge.client.event.RenderHandEvent;
import net.neoforged.neoforge.client.event.RenderNameTagEvent;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent.Clone;
import net.neoforged.neoforge.client.event.EntityRenderersEvent.AddLayers;
import net.neoforged.neoforge.client.event.InputEvent.InteractionKeyMappingTriggered;
import net.neoforged.neoforge.client.event.RenderHighlightEvent.Block;
import net.neoforged.neoforge.client.event.RenderLivingEvent.Pre;
import net.neoforged.neoforge.client.event.ScreenEvent.Opening;
import net.neoforged.neoforge.client.event.ViewportEvent.ComputeFogColor;
import net.neoforged.neoforge.client.event.ViewportEvent.RenderFog;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.util.TriState;

@OnlyIn(Dist.CLIENT)
public class EventHandlerClient {
   private boolean shouldEntityBeRendered(LivingEntity entity) {
      if (entity instanceof LivingEntityDataExtension ext && ext.getGrabbedBy() != null) {
         GrabEntityAbilityInstance grabAbility = AbstractAbility.getAbilityInstance(
            ext.getGrabbedBy(), (AbstractAbility<GrabEntityAbilityInstance>)ChangedAbilities.GRAB_ENTITY_ABILITY.get()
         );
         if (grabAbility != null && !grabAbility.shouldRenderGrabbedEntity()) {
            return false;
         }
      }

      GrabEntityAbilityInstance entityGrabAbility = AbstractAbility.getAbilityInstance(
         entity, (AbstractAbility<GrabEntityAbilityInstance>)ChangedAbilities.GRAB_ENTITY_ABILITY.get()
      );
      if (entityGrabAbility != null && !entityGrabAbility.shouldRenderLatex()) {
         return false;
      } else if (entity.isDeadOrDying() && entity.getLastDamageSource() != null && entity.getLastDamageSource().is(ChangedTags.DamageTypes.IS_TRANSFUR)) {
         return false;
      } else {
         if (entity.getVehicle() instanceof SeatEntity seat && seat.shouldSeatedBeInvisible()) {
            return false;
         }

         return true;
      }
   }

   @OnlyIn(Dist.CLIENT)
   @SubscribeEvent
   public void onRenderEntityPre(Pre<?, ?> event) {
      if (!this.shouldEntityBeRendered(event.getEntity())) {
         event.setCanceled(true);
      }
   }

   @OnlyIn(Dist.CLIENT)
   @SubscribeEvent
   public void onRenderPlayerPre(net.neoforged.neoforge.client.event.RenderPlayerEvent.Pre event) {
      Player player = event.getEntity();
      if (!event.isCanceled()) {
         if (!this.shouldEntityBeRendered(event.getEntity())) {
            event.setCanceled(true);
         } else {
            if (player instanceof PlayerDataExtension ext && ext.isPlayerMover((PlayerMover<?>)PlayerMover.LATEX_SWIM.get())) {
               event.setCanceled(true);
               return;
            }

            if (!player.isRemoved() && !player.isSpectator() && !TransfurAnimator.shouldRenderHuman()) {
               if (RenderOverride.renderOverrides(
                  player, null, event.getPoseStack(), event.getMultiBufferSource(), event.getPackedLight(), event.getPartialTick()
               )) {
                  event.setCanceled(true);
               } else if (ProcessTransfur.isPlayerTransfurred(player)) {
                  event.setCanceled(true);
                  FormRenderHandler.renderForm(player, event.getPoseStack(), event.getMultiBufferSource(), event.getPackedLight(), event.getPartialTick());
               }
            }
         }
      }
   }

   @OnlyIn(Dist.CLIENT)
   @SubscribeEvent
   public void onRenderHand(RenderHandEvent event) {
      Minecraft mc = Minecraft.getInstance();
      if (!mc.player.isRemoved()) {
         FormRenderHandler.lastPartialTick = event.getPartialTick();
      }
   }

   public static void onRegisterParticles(RegisterParticleProvidersEvent event) {
      event.registerSpriteSet((ParticleType)ChangedParticles.DRIPPING_LATEX.get(), LatexDripParticle.Provider::new);
      event.registerSpriteSet((ParticleType)ChangedParticles.GAS.get(), GasParticle.Provider::new);
      event.registerSpriteSet((ParticleType)ChangedParticles.EMOTE.get(), EmoteParticle.Provider::new);
      event.registerSpriteSet((ParticleType)ChangedParticles.TSC_SWEEP_ATTACK.get(), TscSweepParticle.Provider::new);
   }

   public static void onRegisterModelRenderTypes(RegisterNamedRenderTypesEvent event) {
      event.register(Changed.modResource("emissive"), RenderType.cutout(), RenderType.eyes(TextureAtlas.LOCATION_BLOCKS));
   }

   @OnlyIn(Dist.CLIENT)
   @SubscribeEvent
   public void onRenderFog(RenderFog event) {
      if (event.getCamera().getBlockAtCamera().getFluidState().getType() instanceof AbstractLatexFluid abstractLatexFluid) {
         event.setNearPlaneDistance(0.25F);
         event.setFarPlaneDistance(1.0F);
         event.setCanceled(true);
      }
   }

   @OnlyIn(Dist.CLIENT)
   @SubscribeEvent
   public void onFogColors(ComputeFogColor event) {
      if (event.getCamera().getBlockAtCamera().getFluidState().getType() instanceof AbstractLatexFluid abstractLatexFluid) {
         Color3 var4 = IClientLatexTypeExtensions.of(abstractLatexFluid.getLatexType()).getColor();
         event.setRed(var4.red());
         event.setGreen(var4.green());
         event.setBlue(var4.blue());
      }
   }

   @OnlyIn(Dist.CLIENT)
   @SubscribeEvent
   public void onRespawn(Clone event) {
      ChangedPackets.sendToServer(QueryTransfurPacket.Builder.of(event.getNewPlayer()));
   }

   @OnlyIn(Dist.CLIENT)
   @SubscribeEvent
   public void onInputEvent(InteractionKeyMappingTriggered event) {
      if (event.isAttack() || event.isUseItem()) {
         LocalPlayer localPlayer = Minecraft.getInstance().player;
         ProcessTransfur.ifPlayerTransfurred(
            localPlayer, (java.util.function.Consumer<net.ltxprogrammer.changed.entity.variant.TransfurVariantInstance<?>>) variant -> variant.ifHasAbility((AbstractAbility<GrabEntityAbilityInstance>)ChangedAbilities.GRAB_ENTITY_ABILITY.get(), ability -> {
                  if (ability.grabbedEntity != null && !ability.suited) {
                     event.setCanceled(true);
                     event.setSwingHand(false);
                  }
               })
         );
         GrabEntityAbility.getGrabberSafe(localPlayer)
            .flatMap(entity -> entity.getAbilityInstanceSafe((AbstractAbility<? extends GrabEntityAbilityInstance>)ChangedAbilities.GRAB_ENTITY_ABILITY.get()))
            .ifPresent(ability -> {
               if (!ability.grabbedHasControl) {
                  event.setCanceled(true);
                  event.setSwingHand(false);
               }
            });
      }
   }

   @OnlyIn(Dist.CLIENT)
   public static void onRegisterReloadListenerEvent(RegisterClientReloadListenersEvent event) {
      ChangedClient.registerReloadListeners(event::registerReloadListener);
   }

   @OnlyIn(Dist.CLIENT)
   @SubscribeEvent
   public void onSetScreen(Opening event) {
      if (event.getNewScreen() instanceof TitleScreen) {
         if (GlUtil.getOpenGLVersion().contains("Mesa")) {
            Changed.LOGGER.warn("Mesa graphics driver detected, certain visual features will be disabled");
            Changed.config.client.renderDripParticlesWithNormal.set(false);
         }

         if ((Boolean)Changed.config.client.showContentWarning.get()) {
            event.setNewScreen(new ContentWarningScreen());
         }
      }
   }

   public static <T extends LivingEntity, M extends EntityModel<T>, R extends LivingEntityRenderer<T, M>> void addLatexParticles(
      AddLayers event, EntityType<T> entityType
   ) {
      R renderer = (R)event.getRenderer(entityType);
      if (renderer != null) {
         renderer.addLayer(new LatexParticlesLayer(renderer, (M)renderer.getModel()));
      } else {
         Changed.LOGGER.warn("Renderer not present for {} in AddLayers event", entityType);
      }
   }

   @OnlyIn(Dist.CLIENT)
   public static void addChangedLayers(AddLayers event) {
      event.getSkins().stream().map(name -> Pair.of(name, event.getSkin(name))).forEach(pair -> {
         if (pair.getSecond() instanceof PlayerRenderer renderer) {
            renderer.addLayer(new DarkLatexMaskLayer(renderer, event.getEntityModels()));
            renderer.addLayer(new GasMaskLayer(renderer, event.getEntityModels()));
         }
      });
      addLatexParticles(event, EntityType.BEE);
      addLatexParticles(event, EntityType.RABBIT);
   }

   @OnlyIn(Dist.CLIENT)
   @EventBusSubscriber(
      modid = Changed.MODID,
      value = {Dist.CLIENT}
   )
   public static class ForgeEventHandler {
      @OnlyIn(Dist.CLIENT)
      @SubscribeEvent
      public static void onNameFormat(RenderNameTagEvent event) {
         if (event.getEntity() instanceof ChangedEntity changedEntity && changedEntity.getUnderlyingPlayer() != null) {
            if (!(Boolean)Changed.config.server.showTFNametags.get()) {
               event.setCanRender(TriState.FALSE);
               return;
            }

            TransfurVariantInstance<?> variant = ProcessTransfur.getPlayerTransfurVariant(changedEntity.getUnderlyingPlayer());
            if (variant != null && variant.isTransfurring()) {
               event.setCanRender(TriState.FALSE);
               return;
            }

            event.setContent(PatreonBenefits.getPlayerName(changedEntity.getUnderlyingPlayer()));
            return;
         }

         if (event.getEntity() instanceof Player player) {
            event.setContent(PatreonBenefits.getPlayerName(player, event.getContent()));
         }
      }

      @SubscribeEvent
      public static void onChangedVariant(ProcessTransfur.EntityVariantAssigned.ChangedVariant event) {
         if (!event.livingEntity.level().isClientSide) {
            if (event.oldVariant != event.newVariant && event.context != null) {
               int duration = event.livingEntity.level().getGameRules().getBoolean(ChangedGameRules.RULE_DO_TRANSFUR_ANIMATION)
                  ? (int)(event.context.cause().getDuration() * 20.0F)
                  : 40;
               event.livingEntity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, duration, 4, false, false));
               if (event.oldVariant == null && event.livingEntity.tickCount >= 20) {
                  if (event.livingEntity instanceof Player player && player.isCreative()) {
                     return;
                  }

                  event.livingEntity.addEffect(new MobEffectInstance(MobEffects.CONFUSION, duration, 1, false, false));
                  if (event.newVariant.getEntityType().is(ChangedTags.EntityTypes.LATEX)) {
                     event.livingEntity.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, duration, 1, false, false));
                  }
               }
            }
         }
      }

      @SubscribeEvent
      public static void onRenderBlockHighlight(Block event) {
         if (event.getTarget() instanceof LatexCoverHitResult) {
            event.setCanceled(true);
         }

         ClientLevel level = Minecraft.getInstance().level;
         LatexCoverGetter getter = LatexCoverGetter.wrap(level);
         BlockPos blockPos = event.getTarget().getBlockPos();
         LatexCoverState state = LatexCoverState.getAt(level, blockPos);
         if (!state.isAir() && level.getWorldBorder().isWithinBounds(blockPos)) {
            VertexConsumer bufferBuilder = event.getMultiBufferSource().getBuffer(RenderType.lines());
            Vec3 vec3 = event.getCamera().getPosition();
            double d0 = vec3.x();
            double d1 = vec3.y();
            double d2 = vec3.z();
            LevelRenderer.renderVoxelShape(
               event.getPoseStack(),
               bufferBuilder,
               state.getShape(getter, blockPos, CollisionContext.of(event.getCamera().getEntity())),
               (double)blockPos.getX() - d0,
               (double)blockPos.getY() - d1,
               (double)blockPos.getZ() - d2,
               0.0F,
               0.0F,
               0.0F,
               0.4F,
               false
            );
         }
      }

      @SubscribeEvent
      public static void onRenderGuiLayerPre(net.neoforged.neoforge.client.event.RenderGuiLayerEvent.Pre event) {
         if (!event.getName().equals(net.neoforged.neoforge.client.gui.VanillaGuiLayers.AIR_LEVEL)) {
            return;
         }
         TransfurVariantInstance<?> variant = ProcessTransfur.getPlayerTransfurVariant(
            net.ltxprogrammer.changed.util.EntityUtil.playerOrNull(Minecraft.getInstance().getCameraEntity())
         );
         if (variant != null && variant.breatheMode.canBreatheWater() && variant.getHost().getAirSupply() >= variant.getHost().getMaxAirSupply()) {
            event.setCanceled(true);
         }
      }
   }
}

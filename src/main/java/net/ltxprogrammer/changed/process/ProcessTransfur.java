package net.ltxprogrammer.changed.process;

import com.mojang.logging.LogUtils;
import it.unimi.dsi.fastutil.objects.Object2ObjectArrayMap;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;
import javax.annotation.Nullable;
import net.ltxprogrammer.changed.Changed;
import net.ltxprogrammer.changed.ability.IAbstractChangedEntity;
import net.ltxprogrammer.changed.ability.ILatexAssimilatedEntity;
import net.ltxprogrammer.changed.entity.AccessoryEntities;
import net.ltxprogrammer.changed.entity.ChangedEntity;
import net.ltxprogrammer.changed.entity.LivingEntityDataExtension;
import net.ltxprogrammer.changed.entity.PathFinderMobDataExtension;
import net.ltxprogrammer.changed.entity.PlayerDataExtension;
import net.ltxprogrammer.changed.entity.TransfurCause;
import net.ltxprogrammer.changed.entity.TransfurContext;
import net.ltxprogrammer.changed.entity.ai.AssimilationBehavior;
import net.ltxprogrammer.changed.entity.ai.EntityAssimilationBehavior;
import net.ltxprogrammer.changed.entity.ai.ImmediateTransfurDecision;
import net.ltxprogrammer.changed.entity.ai.LatexAssimilationDecision;
import net.ltxprogrammer.changed.entity.ai.NonLatexAssimilationDecision;
import net.ltxprogrammer.changed.entity.latex.LatexType;
import net.ltxprogrammer.changed.entity.variant.TransfurVariant;
import net.ltxprogrammer.changed.entity.variant.TransfurVariantInstance;
import net.ltxprogrammer.changed.extension.ChangedCompatibility;
import net.ltxprogrammer.changed.init.ChangedAttributes;
import net.ltxprogrammer.changed.init.ChangedDamageSources;
import net.ltxprogrammer.changed.init.ChangedFunctionTags;
import net.ltxprogrammer.changed.init.ChangedFusions;
import net.ltxprogrammer.changed.init.ChangedGameRules;
import net.ltxprogrammer.changed.init.ChangedRegistry;
import net.ltxprogrammer.changed.init.ChangedTags;
import net.ltxprogrammer.changed.init.ChangedTransfurVariants;
import net.ltxprogrammer.changed.network.ChangedPackets;
import net.ltxprogrammer.changed.network.packet.SyncTransfurPacket;
import net.ltxprogrammer.changed.network.packet.SyncTransfurProgressPacket;
import net.ltxprogrammer.changed.util.EntityUtil;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.Difficulty;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.WrappedGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.Foods;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.Event;
import net.neoforged.bus.api.ICancellableEvent;
import net.neoforged.fml.event.IModBusEvent;
import net.neoforged.neoforge.common.CommonHooks;
import net.neoforged.neoforge.common.damagesource.DamageContainer;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingShieldBlockEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent.Pre;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.server.ServerLifecycleHooks;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.ApiStatus.Internal;
import org.slf4j.Logger;

public class ProcessTransfur {
   private static final Logger LOGGER = LogUtils.getLogger();
   private static final Map<ResourceLocation, EntityAssimilationBehavior<?>> ASSIMILATED_MOB_TRANSFUR_LOGIC = new Object2ObjectArrayMap();
   private static final Map<ResourceLocation, EntityAssimilationBehavior<?>> OLD_ASSIMILATION_MAP = new Object2ObjectArrayMap();

   @Internal
   public static void gatherMobAssimilations() {
      ASSIMILATED_MOB_TRANSFUR_LOGIC.clear();
      ProcessTransfur.GatherMobAssimilationsEvent gatherEvent = new ProcessTransfur.GatherMobAssimilationsEvent(ASSIMILATED_MOB_TRANSFUR_LOGIC);
      ChangedTransfurVariants.addChangedMobAssimilations(gatherEvent);
      ASSIMILATED_MOB_TRANSFUR_LOGIC.putAll(OLD_ASSIMILATION_MAP);
      Changed.postModLoadingEvent(gatherEvent);
   }

   @Deprecated(
      forRemoval = true
   )
   public static <T extends LivingEntity> void registerMobAssimilation(EntityType<T> entityType, EntityAssimilationBehavior<T> entityAssimilationBehavior) {
      OLD_ASSIMILATION_MAP.put(BuiltInRegistries.ENTITY_TYPE.getKey(entityType), entityAssimilationBehavior);
   }

   @Deprecated(
      forRemoval = true
   )
   public static <T extends LivingEntity> void registerMobAssimilation(
      DeferredHolder<EntityType<?>, EntityType<T>> entityType, EntityAssimilationBehavior<T> entityAssimilationBehavior
   ) {
      OLD_ASSIMILATION_MAP.put(entityType.getId(), entityAssimilationBehavior);
   }

   public static <T extends LivingEntity> EntityAssimilationBehavior<T> getDefaultEntityAssimilationBehavior(T entity) {
      if (entity instanceof Player) {
         return (EntityAssimilationBehavior<T>)EntityAssimilationBehavior.defaultPlayer();
      } else {
         return (EntityAssimilationBehavior<T>)(entity.getType().is(ChangedTags.EntityTypes.HUMANOIDS) ? EntityAssimilationBehavior.defaultHumanoid() : null);
      }
   }

   public static <T extends LivingEntity> EntityAssimilationBehavior<T> getEntityAssimilationBehavior(T entity) {
      if (entity == null) {
         return null;
      } else {
         ResourceLocation key = BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType());
         return !ASSIMILATED_MOB_TRANSFUR_LOGIC.containsKey(key)
            ? getDefaultEntityAssimilationBehavior(entity)
            : (EntityAssimilationBehavior)ASSIMILATED_MOB_TRANSFUR_LOGIC.get(key);
      }
   }

   @Nullable
   public static AssimilationBehavior computeAssimilationBehavior(LivingEntity assimilationVictim, @Nullable LatexAssimilationDecision<?> decision) {
      if (decision == null) {
         return null;
      } else {
         AssimilationBehavior fusionBehavior = ChangedFusions.INSTANCE.getFusionBehavior(assimilationVictim, decision.context());
         if (fusionBehavior != null) {
            return fusionBehavior;
         } else {
            EntityAssimilationBehavior<LivingEntity> behavior = getEntityAssimilationBehavior(assimilationVictim);
            if (behavior == null) {
               return null;
            } else {
               TransfurEvents.LatexAssimilationDecisionEvent event = new TransfurEvents.LatexAssimilationDecisionEvent(assimilationVictim, decision);
               return Changed.postModEvent(event) ? null : behavior.latexAssimilateVictimBehavior(assimilationVictim, event.getDecision());
            }
         }
      }
   }

   @Nullable
   public static AssimilationBehavior computeAssimilationBehavior(LivingEntity assimilationVictim, @Nullable NonLatexAssimilationDecision<?> decision) {
      if (decision == null) {
         return null;
      } else {
         EntityAssimilationBehavior<LivingEntity> behavior = getEntityAssimilationBehavior(assimilationVictim);
         if (behavior == null) {
            return null;
         } else {
            TransfurEvents.NonLatexAssimilationDecisionEvent event = new TransfurEvents.NonLatexAssimilationDecisionEvent(assimilationVictim, decision);
            return Changed.postModEvent(event) ? null : behavior.nonLatexAssimilateVictimBehavior(assimilationVictim, event.getDecision());
         }
      }
   }

   @Nullable
   public static AssimilationBehavior computeAssimilationBehavior(LivingEntity assimilationTarget, @Nullable ImmediateTransfurDecision<?> decision) {
      if (decision == null) {
         return null;
      } else {
         EntityAssimilationBehavior<LivingEntity> behavior = getEntityAssimilationBehavior(assimilationTarget);
         if (behavior == null) {
            return null;
         } else {
            TransfurEvents.ImmediateTransfurDecisionEvent event = new TransfurEvents.ImmediateTransfurDecisionEvent(assimilationTarget, decision);
            return Changed.postModEvent(event) ? null : behavior.immediateTransfurTargetBehavior(assimilationTarget, event.getDecision());
         }
      }
   }

   public static void onAbsorbEntity(IAbstractChangedEntity source) {
      if (!Changed.postModEvent(new TransfurEvents.AbsorbedEntityEvent(source))) {
         source.getEntity().heal(14.0F);
         if (source.getEntity() instanceof Player player) {
            player.getFoodData().eat(Foods.COOKED_BEEF);
         }

         source.getEntity().addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 600, 0));
      }
   }

   public static void onAssimilateEntity(IAbstractChangedEntity source) {
      if (!Changed.postModEvent(new TransfurEvents.AssimilatedEntityEvent(source))) {
         source.getEntity().heal(4.0F);
         if (source.getEntity() instanceof Player player) {
            player.getFoodData().eat(Foods.COOKIE);
         }
      }
   }

   public static void onNewlyTransfurred(IAbstractChangedEntity entity) {
      forceNearbyToRetarget(entity.getLevel(), entity.getEntity());
      if (!Changed.postModEvent(new TransfurEvents.NewlyTransfurredEntityEvent(entity))) {
         entity.getEntity().heal(10.0F);
         if (entity.getEntity() instanceof Player player) {
            player.getFoodData().eat(10, 1.0F);
         }
      }
   }

   public static void onNewlyAssimilated(ILatexAssimilatedEntity entity) {
      forceNearbyToRetarget(entity.getLevel(), entity.getEntity());
      if (!Changed.postModEvent(new TransfurEvents.NewlyAssimilatedEntityEvent(entity))) {
         entity.getEntity().heal(10.0F);
      }
   }

   public static void onNewlyFused(IAbstractChangedEntity entity) {
      if (!Changed.postModEvent(new TransfurEvents.NewlyFusedEntityEvent(entity))) {
         entity.getEntity().heal(10.0F);
         if (entity.getEntity() instanceof Player player) {
            player.getFoodData().eat(10, 1.0F);
         }
      }
   }

   public static void setPlayerTransfurProgress(Player player, float progress) {
      if (player instanceof PlayerDataExtension ext) {
         float oldProgress = ext.getTransfurProgress();
         if (progress != oldProgress) {
            ext.setTransfurProgress(progress);
            if (!player.level().isClientSide) {
               ChangedPackets.sendToAllPlayers(new SyncTransfurProgressPacket(player.getId(), progress));
            }
         }
      }
   }

   public static float getPlayerTransfurProgress(Player player) {
      return player instanceof PlayerDataExtension ext ? ext.getTransfurProgress() : 0.0F;
   }

   public static float checkBlocked(LivingEntity blocker, float amount, IAbstractChangedEntity source) {
      if (source == null || amount <= 0.0F) {
         return amount;
      } else if (blocker instanceof LivingEntityDataExtension ext) {
         float blocked = 0.0F;
         DamageSource pseudoSource = blocker.level().damageSources().mobAttack(source.getEntity());
         if (blocker.isDamageSourceBlocked(pseudoSource)) {
            LivingShieldBlockEvent ev = CommonHooks.onDamageBlock(blocker, new DamageContainer(pseudoSource, amount), true);
            if (!ev.isCanceled() && ev.getBlocked()) {
               if (ev.shieldDamage() > 0.0F) {
                  ext.do_hurtCurrentlyUsedShield(ev.shieldDamage());
               }

               blocked = ev.getBlockedDamage();
               amount -= ev.getBlockedDamage();
               if (!pseudoSource.is(DamageTypeTags.IS_PROJECTILE)) {
                  ext.do_blockUsingShield(source.getEntity());
               }

               if (blocker instanceof ServerPlayer serverPlayer && blocked > 0.0F && blocked < Float.MAX_VALUE) {
                  serverPlayer.awardStat(Stats.CUSTOM.get(Stats.DAMAGE_BLOCKED_BY_SHIELD), Math.round(blocked * 10.0F));
               }

               blocker.level().broadcastEntityEvent(blocker, (byte)29);
            }
         }

         return amount;
      } else {
         return amount;
      }
   }

   @Deprecated
   public static boolean progressTransfur(LivingEntity entity, float amount, TransfurVariant<?> transfurVariant) {
      return progressTransfur(entity, amount, transfurVariant, TransfurContext.hazard(TransfurCause.GRAB_REPLICATE));
   }

   @Deprecated
   public static boolean progressTransfur(LivingEntity entity, float amount, TransfurVariant<?> transfurVariant, TransfurContext context) {
      return progressTransfur(
         entity,
         LatexAssimilationDecision.strong(
            context.cause() == TransfurCause.GRAB_ABSORB ? LatexAssimilationDecision.Method.ABSORPTION : LatexAssimilationDecision.Method.REPLICATION,
            transfurVariant,
            context,
            amount
         )
      );
   }

   public static boolean progressTransfur(LivingEntity entity, LatexAssimilationDecision<?> decision) {
      AssimilationBehavior behavior = computeAssimilationBehavior(entity, decision);
      if (behavior == null) {
         return false;
      } else {
         AtomicBoolean completed = new AtomicBoolean(false);
         behavior.appendTransfurListener(newEntity -> completed.set(true)).stepAssimilate();
         return completed.getAcquire();
      }
   }

   public static boolean progressTransfur(LivingEntity entity, NonLatexAssimilationDecision<?> decision) {
      AssimilationBehavior behavior = computeAssimilationBehavior(entity, decision);
      if (behavior == null) {
         return false;
      } else {
         AtomicBoolean completed = new AtomicBoolean(false);
         behavior.appendTransfurListener(newEntity -> completed.set(true)).stepAssimilate();
         return completed.getAcquire();
      }
   }

   public static LivingEntity changeTransfur(LivingEntity entity, TransfurVariant<?> transfurVariant) {
      if (entity instanceof Player player) {
         setPlayerTransfurVariant(player, transfurVariant);
         return player;
      } else {
         return transfurVariant.replaceEntity(entity).getEntity();
      }
   }

   public static void tickPlayerTransfurProgress(Player player) {
      if (!isPlayerTransfurred(player) && !player.level().isClientSide) {
         float progress = getPlayerTransfurProgress(player);
         if (progress <= 0.0F) {
            TransfurEvents.TickPlayerTransfurProgressEvent event = new TransfurEvents.TickPlayerTransfurProgressEvent(player, progress, 0.0F);
            if (Changed.postModEvent(event)) {
               return;
            }

            setPlayerTransfurProgress(player, Math.max(progress + event.getDeltaProgress(), 0.0F));
         } else {
            int deltaTicks = Math.max((player.tickCount - player.getLastHurtByMobTimestamp()) / 8 - 20, 0);
            float scaledDeltaTicks = -Math.max((float)deltaTicks * 0.001F, 0.0F);
            TransfurEvents.TickPlayerTransfurProgressEvent event = new TransfurEvents.TickPlayerTransfurProgressEvent(player, progress, scaledDeltaTicks);
            if (Changed.postModEvent(event)) {
               return;
            }

            setPlayerTransfurProgress(player, Math.max(progress + event.getDeltaProgress(), 0.0F));
         }
      }
   }

   public static TransfurVariantInstance<?> getPlayerTransfurVariant(Player player) {
      return player instanceof PlayerDataExtension ext ? ext.getTransfurVariant() : null;
   }

   @NotNull
   public static Optional<TransfurVariantInstance<?>> getPlayerTransfurVariantSafe(Player player) {
      return player instanceof PlayerDataExtension ext ? Optional.ofNullable(ext.getTransfurVariant()) : Optional.empty();
   }

   public static double getEntityTransfurTolerance(LivingEntity entity) {
      return entity.getAttributeValue(ChangedAttributes.TRANSFUR_TOLERANCE);
   }

   public static void removePlayerTransfurVariant(Player player) {
      setPlayerTransfurVariant(player, null, null, player.level().getGameRules().getBoolean(ChangedGameRules.RULE_DO_TRANSFUR_ANIMATION) ? 0.0F : 1.0F);
   }

   @Deprecated
   @Nullable
   public static TransfurVariantInstance<?> setPlayerTransfurVariant(Player player, @Nullable TransfurVariant<?> ogVariant) {
      return setPlayerTransfurVariant(
         player, ogVariant, null, player.level().getGameRules().getBoolean(ChangedGameRules.RULE_DO_TRANSFUR_ANIMATION) ? 0.0F : 1.0F
      );
   }

   @Nullable
   public static TransfurVariantInstance<?> setPlayerTransfurVariant(Player player, @Nullable TransfurVariant<?> ogVariant, @Nullable TransfurCause cause) {
      return setPlayerTransfurVariant(
         player, ogVariant, TransfurContext.hazard(cause), player.level().getGameRules().getBoolean(ChangedGameRules.RULE_DO_TRANSFUR_ANIMATION) ? 0.0F : 1.0F
      );
   }

   @Nullable
   public static TransfurVariantInstance<?> setPlayerTransfurVariant(Player player, @Nullable TransfurVariant<?> ogVariant, @Nullable TransfurContext context) {
      return setPlayerTransfurVariant(
         player, ogVariant, context, player.level().getGameRules().getBoolean(ChangedGameRules.RULE_DO_TRANSFUR_ANIMATION) ? 0.0F : 1.0F
      );
   }

   @Nullable
   public static TransfurVariantInstance<?> setPlayerTransfurVariant(
      Player player, @Nullable TransfurVariant<?> ogVariant, @Nullable TransfurContext context, float progress
   ) {
      return setPlayerTransfurVariant(player, ogVariant, context, progress, false);
   }

   @Nullable
   public static TransfurVariantInstance<?> setPlayerTransfurVariant(
      Player player, @Nullable TransfurVariant<?> ogVariant, @Nullable TransfurContext context, float progress, boolean temporaryFromSuit
   ) {
      return setPlayerTransfurVariant(player, ogVariant, context, progress, temporaryFromSuit, variant -> {
      });
   }

   @Nullable
   public static TransfurVariantInstance<?> setPlayerTransfurVariant(
      Player player,
      @Nullable TransfurVariant<?> ogVariant,
      @Nullable TransfurContext context,
      float progress,
      boolean temporaryFromSuit,
      Consumer<TransfurVariantInstance<?>> preProcess
   ) {
      PlayerDataExtension playerDataExtension = (PlayerDataExtension)player;
      ProcessTransfur.EntityVariantAssigned event = new ProcessTransfur.EntityVariantAssigned(player, ogVariant, context);
      Changed.postModEvent(event);
      TransfurVariant<?> variant = event.variant;
      if (ChangedCompatibility.isPlayerUsedByOtherMod(player)) {
         variant = null;
      }

      TransfurVariantInstance<?> oldVariant = playerDataExtension.getTransfurVariant();
      if (variant != null && oldVariant != null && variant == oldVariant.getParent()) {
         return oldVariant;
      } else if (variant == null && oldVariant == null) {
         return null;
      } else {
         if (oldVariant != null && oldVariant.getChangedEntity() != null) {
            oldVariant.getChangedEntity().discard();
         }

         TransfurVariantInstance<?> instance = TransfurVariantInstance.variantFor(variant, player);
         if (instance != null) {
            preProcess.accept(instance);
            Changed.postModEvent(new TransfurEvents.PreProcessTransfurVariantInstanceEvent(player, variant, context, instance, progress, temporaryFromSuit));
         }

         playerDataExtension.setTransfurVariant(instance);
         if (instance != null) {
            instance.transfurProgressionO = progress;
            instance.transfurProgression = progress;
         }

         if (oldVariant != null) {
            oldVariant.unhookAll(player);
            if (instance != null) {
               instance.willSurviveTransfur = oldVariant.willSurviveTransfur;
               instance.transfurProgressionO = oldVariant.transfurProgressionO;
               instance.transfurProgression = oldVariant.transfurProgression;
               instance.transfurContext = oldVariant.transfurContext;
            }
         }

         if (instance != null) {
            if (context != null) {
               instance.transfurContext = context;
            }

            instance.setTemporaryForSuit(temporaryFromSuit);
         }

         player.setHealth(Math.min(player.getHealth(), player.getMaxHealth()));
         if (variant != null && !event.isRedundant() && !instance.isTemporaryFromSuit()) {
            Changed.postModEvent(new ProcessTransfur.EntityVariantAssigned.ChangedVariant(player, variant, context));
            ChangedFunctionTags.ON_TRANSFUR.execute(ServerLifecycleHooks.getCurrentServer(), player);
         }

         AccessoryEntities.INSTANCE.forceReloadAccessories(player);
         if (player instanceof ServerPlayer serverPlayer) {
            ChangedPackets.sendToPlayersTrackingEntityAndSelf(serverPlayer, SyncTransfurPacket.Builder.of(player));
         }

         return instance;
      }
   }

   public static TransfurVariantInstance<?> setPlayerTransfurVariantNamed(Player player, ResourceLocation variant) {
      return setPlayerTransfurVariant(player, ChangedRegistry.TRANSFUR_VARIANT.getValue(variant));
   }

   public static boolean isPlayerPermTransfurred(Player player) {
      return getPlayerTransfurVariantSafe(player).map(variant -> !variant.isTemporaryFromSuit()).orElse(false);
   }

   public static boolean isPlayerTransfurred(Player player) {
      if (player instanceof PlayerDataExtension ext && ext.isTransfurred()) {
         return true;
      }

      return false;
   }

   public static <R> R ifPlayerTransfurred(Player player, Function<TransfurVariantInstance<?>, R> isLatex, Supplier<R> notLatex) {
      TransfurVariantInstance<?> variant = getPlayerTransfurVariant(player);
      return variant != null ? isLatex.apply(variant) : notLatex.get();
   }

   public static <R> R ifPlayerTransfurred(Player player, Function<TransfurVariantInstance<?>, R> isLatex) {
      TransfurVariantInstance<?> variant = getPlayerTransfurVariant(player);
      return variant != null ? isLatex.apply(variant) : null;
   }

   public static boolean ifPlayerTransfurred(Player player, Consumer<TransfurVariantInstance<?>> isLatex, Runnable notLatex) {
      TransfurVariantInstance<?> variant = getPlayerTransfurVariant(player);
      if (variant != null) {
         isLatex.accept(variant);
      } else {
         notLatex.run();
      }

      return variant != null;
   }

   public static boolean ifPlayerTransfurred(Player player, Consumer<TransfurVariantInstance<?>> isLatex) {
      TransfurVariantInstance<?> variant = getPlayerTransfurVariant(player);
      if (variant != null) {
         isLatex.accept(variant);
      }

      return variant != null;
   }

   public static boolean ifPlayerTransfurred(Player player, BiConsumer<Player, TransfurVariantInstance<?>> isLatex) {
      TransfurVariantInstance<?> variant = getPlayerTransfurVariant(player);
      if (variant != null) {
         isLatex.accept(player, variant);
      }

      return variant != null;
   }

   public static boolean isPlayerNotLatex(Player player) {
      TransfurVariantInstance<?> variant = getPlayerTransfurVariant(player);
      return variant == null || !variant.getParent().getEntityType().is(ChangedTags.EntityTypes.LATEX);
   }

   public static boolean isPlayerLatex(Player player) {
      TransfurVariantInstance<?> variant = getPlayerTransfurVariant(player);
      return variant != null && variant.getParent().getEntityType().is(ChangedTags.EntityTypes.LATEX);
   }

   public static Optional<TransfurVariant<?>> getEntityVariant(LivingEntity livingEntity) {
      if (livingEntity instanceof ChangedEntity entity) {
         return Optional.ofNullable(entity.getSelfVariant());
      } else {
         return livingEntity instanceof Player player
            ? Optional.ofNullable(((PlayerDataExtension)player).getTransfurVariant()).map(TransfurVariantInstance::getParent)
            : Optional.empty();
      }
   }

   public static boolean hasVariant(LivingEntity entity) {
      return TransfurVariant.getEntityVariant(entity) != null;
   }

   public static boolean isMobAssimilated(LivingEntity entity) {
      if (entity instanceof PathFinderMobDataExtension ext && ext.isLatexAssimilated()) {
         return true;
      }

      return false;
   }

   private static boolean isNonGoo(LivingEntity entity) {
      return entity instanceof ChangedEntity
         ? !entity.getType().is(ChangedTags.EntityTypes.LATEX)
         : ifPlayerTransfurred(EntityUtil.playerOrNull(entity), variant -> !variant.getParent().getEntityType().is(ChangedTags.EntityTypes.LATEX), () -> true);
   }

   public static ItemStack getEntityAttackItem(LivingEntity entity) {
      return entity.swingingArm != null ? entity.getItemInHand(entity.swingingArm) : ItemStack.EMPTY;
   }

   public static void onLivingDamaged(Pre event) {
      if (TransfurVariant.getEntityVariant(event.getEntity()) != null) {
         if (event.getSource().getEntity() instanceof LivingEntity livingEntity) {
            IAbstractChangedEntity.forEitherSafe(livingEntity)
               .map(IAbstractChangedEntity::getChangedEntity)
               .ifPresent(victim -> victim.onDamagedBy(livingEntity));
         }

         if (!isNonGoo(event.getEntity())) {
            if (event.getSource().getEntity() instanceof LivingEntity livingEntity && getEntityAttackItem(livingEntity).is(ChangedTags.Items.TSC_WEAPON)) {
               event.setNewDamage(event.getNewDamage() * 1.5F);
               return;
            }

            if (event.getSource().is(ChangedTags.DamageTypes.LATEX_WEAK_TO)) {
               event.setNewDamage(event.getNewDamage() * 1.5F);
            }
         }
      }
   }

   public static boolean killPlayerByAbsorption(Player player, LivingEntity source) {
      player.invulnerableTime = 0;
      player.hurt(ChangedDamageSources.entityAbsorb(player.level().registryAccess(), source), Float.MAX_VALUE);
      if (!Float.isFinite(player.getHealth())) {
         player.setHealth(0.0F);
      }

      return player.isDeadOrDying();
   }

   public static boolean killPlayerByTransfur(Player player, LivingEntity source) {
      player.invulnerableTime = 0;
      player.hurt(ChangedDamageSources.entityTransfur(player.level().registryAccess(), source), Float.MAX_VALUE);
      if (!Float.isFinite(player.getHealth())) {
         player.setHealth(0.0F);
      }

      return player.isDeadOrDying();
   }

   public static float difficultyAdjustTransfurAmount(Difficulty difficulty, float amount) {
      return difficultyAdjustTransfurAmount(difficulty, amount, null);
   }

   public static float difficultyAdjustTransfurAmount(Difficulty difficulty, float amount, @Nullable IAbstractChangedEntity source) {
      if (source != null && source.isPlayer()) {
         return amount;
      } else {
         if (difficulty == Difficulty.EASY) {
            amount = Math.min(amount / 2.0F + 1.0F, amount);
         }

         if (difficulty == Difficulty.HARD) {
            amount = amount * 3.0F / 2.0F;
         }

         return amount;
      }
   }

   public static void onLivingAttacked(LivingIncomingDamageEvent event) {
      if (event.getEntity().getPersistentData().contains("changed:player_id")) {
         event.setCanceled(true);
      } else if (!event.getSource().is(ChangedTags.DamageTypes.IS_TRANSFUR)
         && !event.getSource().is(DamageTypeTags.IS_PROJECTILE)
         && !event.getEntity().isDamageSourceBlocked(event.getSource())) {
         if (event.getSource().is(ChangedTags.DamageTypes.LATEX_IMMUNE_TO) && !isNonGoo(event.getEntity())) {
            event.setCanceled(true);
         } else if (event.getSource().getEntity() instanceof LivingEntity sourceEntity && hasVariant(sourceEntity) && !isNonGoo(sourceEntity)) {
            if (sourceEntity.hasPassenger(event.getEntity()) || event.getEntity().hasPassenger(sourceEntity)) {
               event.setCanceled(true);
            } else if (!event.getSource().is(ChangedTags.DamageTypes.IGNORES_FACTION_IMMUNITY)) {
               LatexType factionD = LatexType.getEntityLatexType(event.getEntity());
               LatexType factionS = LatexType.getEntityLatexType(sourceEntity);
               if (factionD != null && factionS != null && factionS.isFriendlyTo(factionD)) {
                  event.setCanceled(true);
               }
            }
         }
      }
   }

   public static void onLivingDeath(LivingDeathEvent event) {
      if (event.getEntity().getPersistentData().contains("changed:player_id")) {
         event.setCanceled(true);
      }
   }

   @Deprecated
   public static void transfur(LivingEntity entity, Level level, TransfurVariant<?> variant, boolean keepConscious) {
      transfur(entity, level, variant, keepConscious, TransfurContext.hazard(TransfurCause.GRAB_REPLICATE));
   }

   public static void forceNearbyToRetarget(Level level, LivingEntity entity) {
      for (PathfinderMob targettingEntity : level.getEntitiesOfClass(PathfinderMob.class, entity.getBoundingBox().inflate(64.0))) {
         if (targettingEntity instanceof ChangedEntity || isMobAssimilated(targettingEntity)) {
            if (targettingEntity.getLastHurtByMob() == entity) {
               targettingEntity.setLastHurtByMob(null);
            }

            if (targettingEntity.getTarget() == entity) {
               targettingEntity.setTarget(null);
               targettingEntity.targetSelector.tick();
               targettingEntity.targetSelector.getAvailableGoals().stream().filter(WrappedGoal::isRunning).forEach(WrappedGoal::stop);
            }
         }
      }
   }

   @Deprecated
   public static void transfur(LivingEntity entity, Level level, TransfurVariant<?> variant, boolean keepConscious, TransfurContext context) {
      IAbstractChangedEntity source = context.source() == null ? null : (IAbstractChangedEntity)context.source().left().orElse(null);
      ImmediateTransfurDecision<? extends ChangedEntity> decision = keepConscious
         ? ImmediateTransfurDecision.safe((TransfurVariant<? extends ChangedEntity>)variant, context.cause(), source)
         : ImmediateTransfurDecision.unsafe((TransfurVariant<? extends ChangedEntity>)variant, context.cause(), source);
      transfur(entity, decision);
   }

   public static void transfur(LivingEntity entity, ImmediateTransfurDecision<?> decision) {
      AssimilationBehavior behavior = computeAssimilationBehavior(entity, decision);
      if (behavior != null) {
         behavior.stepAssimilate();
      }
   }

   public static class EntityVariantAssigned extends Event {
      public final LivingEntity livingEntity;
      @Nullable
      public final TransfurVariant<?> previousVariant;
      @Nullable
      public final TransfurVariant<?> originalVariant;
      @Nullable
      public final TransfurContext context;
      @Nullable
      public TransfurVariant<?> variant;

      public EntityVariantAssigned(LivingEntity livingEntity, @Nullable TransfurVariant<?> variant, @Nullable TransfurContext context) {
         this.livingEntity = livingEntity;
         this.previousVariant = TransfurVariant.getEntityVariant(livingEntity);
         this.originalVariant = variant;
         this.context = context;
         this.variant = variant;
      }

      public boolean isRedundant() {
         if (this.livingEntity.tickCount < 20 || this.previousVariant == this.originalVariant) {
            return true;
         } else {
            return this.previousVariant != null && this.originalVariant != null
               ? this.previousVariant.getEntityType() == this.originalVariant.getEntityType()
               : false;
         }
      }

      public static class ChangedVariant extends Event {
         public final LivingEntity livingEntity;
         @Nullable
         public final TransfurVariant<?> oldVariant;
         @Nullable
         public final TransfurVariant<?> newVariant;
         @Nullable
         public final TransfurContext context;

         public ChangedVariant(LivingEntity livingEntity, @Nullable TransfurVariant<?> variant, @Nullable TransfurContext context) {
            this.livingEntity = livingEntity;
            this.oldVariant = TransfurVariant.getEntityVariant(livingEntity);
            this.newVariant = variant;
            this.context = context;
         }
      }
   }

   public static class GatherMobAssimilationsEvent extends Event implements IModBusEvent {
      private final Map<ResourceLocation, EntityAssimilationBehavior<?>> backingMap;

      public GatherMobAssimilationsEvent(Map<ResourceLocation, EntityAssimilationBehavior<?>> backingMap) {
         this.backingMap = backingMap;
      }

      @Nullable
      protected <T extends LivingEntity> EntityAssimilationBehavior<T> getBehavior(ResourceLocation key) {
         return !this.backingMap.containsKey(key) ? null : (EntityAssimilationBehavior)this.backingMap.get(key);
      }

      @Nullable
      public <T extends LivingEntity> EntityAssimilationBehavior<T> getBehavior(EntityType<T> entityType) {
         return this.getBehavior(BuiltInRegistries.ENTITY_TYPE.getKey(entityType));
      }

      @Nullable
      public <T extends LivingEntity> EntityAssimilationBehavior<T> getBehavior(DeferredHolder<EntityType<?>, EntityType<T>> entityType) {
         return this.getBehavior(entityType.getId());
      }

      protected <T extends LivingEntity> void register(
         ResourceLocation key, EntityAssimilationBehavior<T> entityAssimilationBehavior, ProcessTransfur.GatherMobAssimilationsEvent.OverrideBehavior behavior
      ) {
         EntityAssimilationBehavior<LivingEntity> existing = this.getBehavior(key);
         if (existing == null || behavior == ProcessTransfur.GatherMobAssimilationsEvent.OverrideBehavior.FORCE_VALUE) {
            this.backingMap.put(key, entityAssimilationBehavior);
         }
      }

      public <T extends LivingEntity> void register(EntityType<T> entityType, EntityAssimilationBehavior<T> entityAssimilationBehavior) {
         this.register(
            BuiltInRegistries.ENTITY_TYPE.getKey(entityType),
            entityAssimilationBehavior,
            ProcessTransfur.GatherMobAssimilationsEvent.OverrideBehavior.FORCE_VALUE
         );
      }

      public <T extends LivingEntity> void register(
         DeferredHolder<EntityType<?>, EntityType<T>> entityType, EntityAssimilationBehavior<T> entityAssimilationBehavior
      ) {
         this.register(entityType.getId(), entityAssimilationBehavior, ProcessTransfur.GatherMobAssimilationsEvent.OverrideBehavior.FORCE_VALUE);
      }

      public <T extends LivingEntity> void register(
         EntityType<T> entityType,
         EntityAssimilationBehavior<T> entityAssimilationBehavior,
         ProcessTransfur.GatherMobAssimilationsEvent.OverrideBehavior behavior
      ) {
         this.register(BuiltInRegistries.ENTITY_TYPE.getKey(entityType), entityAssimilationBehavior, behavior);
      }

      public <T extends LivingEntity> void register(
         DeferredHolder<EntityType<?>, EntityType<T>> entityType,
         EntityAssimilationBehavior<T> entityAssimilationBehavior,
         ProcessTransfur.GatherMobAssimilationsEvent.OverrideBehavior behavior
      ) {
         this.register(entityType.getId(), entityAssimilationBehavior, behavior);
      }

      public static enum OverrideBehavior {
         FORCE_VALUE,
         IGNORE;
      }
   }

   public static class KeepConsciousEvent extends Event {
      public final Player player;
      public final TransfurVariant<?> variant;
      public final TransfurContext context;
      public final boolean keepConscious;
      public boolean shouldKeepConscious;

      public KeepConsciousEvent(Player player, TransfurVariant<?> variant, TransfurContext context, boolean keepConscious) {
         this.player = player;
         this.variant = variant;
         this.context = context;
         this.keepConscious = keepConscious;
         this.shouldKeepConscious = keepConscious;
      }
   }

   public static class TransfurAttackEvent extends Event implements ICancellableEvent {
      public final LivingEntity target;
      public final TransfurVariant<?> variant;
      public final TransfurContext context;

      public TransfurAttackEvent(LivingEntity target, TransfurVariant<?> variant, TransfurContext context) {
         this.target = target;
         this.variant = variant;
         this.context = context;
      }
   }
}

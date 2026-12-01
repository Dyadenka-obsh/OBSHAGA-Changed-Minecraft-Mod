package net.ltxprogrammer.changed.entity.variant;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.UnmodifiableIterator;
import com.google.common.collect.ImmutableMap.Builder;
import com.mojang.datafixers.util.Pair;
import it.unimi.dsi.fastutil.objects.ReferenceArraySet;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.function.BiFunction;
import java.util.function.Consumer;
import java.util.function.Supplier;
import javax.annotation.Nullable;
import net.ltxprogrammer.changed.ability.AbstractAbility;
import net.ltxprogrammer.changed.ability.AbstractAbilityInstance;
import net.ltxprogrammer.changed.ability.GrabEntityAbility;
import net.ltxprogrammer.changed.ability.GrabEntityAbilityInstance;
import net.ltxprogrammer.changed.ability.IAbstractChangedEntity;
import net.ltxprogrammer.changed.data.AccessorySlots;
import net.ltxprogrammer.changed.entity.AccessoryEntities;
import net.ltxprogrammer.changed.entity.ChangedEntity;
import net.ltxprogrammer.changed.entity.MiningStrength;
import net.ltxprogrammer.changed.entity.TransfurCause;
import net.ltxprogrammer.changed.entity.TransfurContext;
import net.ltxprogrammer.changed.entity.TransfurMode;
import net.ltxprogrammer.changed.entity.UseItemMode;
import net.ltxprogrammer.changed.entity.VisionType;
import net.ltxprogrammer.changed.entity.latex.LatexType;
import net.ltxprogrammer.changed.extension.ChangedCompatibility;
import net.ltxprogrammer.changed.init.ChangedAbilities;
import net.ltxprogrammer.changed.init.ChangedAttributes;
import net.ltxprogrammer.changed.init.ChangedEntities;
import net.ltxprogrammer.changed.init.ChangedGameRules;
import net.ltxprogrammer.changed.init.ChangedRegistry;
import net.ltxprogrammer.changed.init.ChangedTags;
import net.ltxprogrammer.changed.item.ExtendedItemProperties;
import net.ltxprogrammer.changed.network.ChangedPackets;
import net.ltxprogrammer.changed.network.packet.BasicPlayerInfoPacket;
import net.ltxprogrammer.changed.network.packet.SyncMoversPacket;
import net.ltxprogrammer.changed.network.packet.SyncTransfurPacket;
import net.ltxprogrammer.changed.process.Pale;
import net.ltxprogrammer.changed.process.ProcessTransfur;
import net.ltxprogrammer.changed.util.Cacheable;
import net.ltxprogrammer.changed.util.Color3;
import net.ltxprogrammer.changed.util.EntityUtil;
import net.ltxprogrammer.changed.util.ItemUtil;
import net.ltxprogrammer.changed.util.KeyStateTracker;
import net.ltxprogrammer.changed.util.TagUtil;
import net.ltxprogrammer.changed.util.Transition;
import net.ltxprogrammer.changed.util.UniversalDist;
import net.ltxprogrammer.changed.world.LatexCoverHitResult;
import net.ltxprogrammer.changed.world.LatexCoverState;
import net.minecraft.Util;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.Leashable;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.EquipmentSlot.Type;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeMap;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.common.NeoForgeMod;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.living.LivingBreatheEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingFallEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerRespawnEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.EntityInteract;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.LeftClickBlock;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.RightClickBlock;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.RightClickItem;
import net.neoforged.neoforge.event.tick.PlayerTickEvent.Post;
import net.neoforged.neoforge.fluids.FluidType;
import org.jetbrains.annotations.NotNull;

public abstract class TransfurVariantInstance<T extends ChangedEntity> {
   private static final Cacheable<AttributeMap> DEFAULT_PLAYER_ATTRIBUTES = Cacheable.of(() -> new AttributeMap(Player.createAttributes().build()));
   protected final TransfurVariant<T> parent;
   protected final T entity;
   private final Player host;
   public final ImmutableMap<AbstractAbility<?>, AbstractAbilityInstance> abilityInstances;
   public AbstractAbility<?> selectedAbility = null;
   public AbstractAbility<?> menuAbility = null;
   public KeyStateTracker abilityKey = new KeyStateTracker();
   public TransfurMode transfurMode;
   public TransfurVariant.BreatheMode breatheMode;
   public VisionType visionType;
   public MiningStrength miningStrength;
   public UseItemMode itemUseMode;
   public int ageAsVariant = 0;
   protected int air = -100;
   protected int jumpCharges = 0;
   private boolean dead;
   public int ticksBreathingUnderwater;
   public int ticksFlying;
   protected int ticksSinceLastAbilityActivity = 0;
   private int ticksInWaveVision = 0;
   private final Map<Holder<Attribute>, Double> previousAttributes = new HashMap<>();
   private final Map<Holder<Attribute>, Double> newAttributes = new HashMap<>();
   public float transfurProgressionO = 0.0F;
   public float transfurProgression = 0.0F;
   public TransfurContext transfurContext = TransfurContext.hazard(TransfurCause.ATTACK_REPLICATE_LEFT);
   public boolean willSurviveTransfur = true;
   protected boolean isTemporaryFromSuit = false;

   public void refreshAttributes() {
      this.newAttributes.clear();
   }

   private void captureBaseline(Map<Holder<Attribute>, Double> baseValues, AttributeMap attributeMap) {
      baseValues.clear();
      baseValues.putAll(this.getBaseAttributeValues(attributeMap));
   }

   private Map<Holder<Attribute>, Double> getBaseAttributeValues(AttributeMap attributeMap) {
      Map<Holder<Attribute>, Double> map = new HashMap<>();
      BuiltInRegistries.ATTRIBUTE.holders().filter(attributeMap::hasAttribute).forEach(attribute -> map.put(attribute, attributeMap.getBaseValue(attribute)));
      return map;
   }

   public CompoundTag save() {
      CompoundTag tag = new CompoundTag();
      tag.putInt("ageAsVariant", this.ageAsVariant);
      tag.putInt("jumpCharges", this.jumpCharges);
      tag.putBoolean("dead", this.dead);
      tag.putInt("ticksBreathingUnderwater", this.ticksBreathingUnderwater);
      tag.putInt("ticksFlying", this.ticksFlying);
      tag.put("previousAttributes", TagUtil.createMap(this.previousAttributes, (attribute, base, map) -> {
         ResourceLocation id = BuiltInRegistries.ATTRIBUTE.getKey((Attribute)attribute.value());
         if (id != null) {
            map.putDouble(id.toString(), base);
         }
      }));
      tag.put("newAttributes", TagUtil.createMap(this.newAttributes, (attribute, base, map) -> {
         ResourceLocation id = BuiltInRegistries.ATTRIBUTE.getKey((Attribute)attribute.value());
         if (id != null) {
            map.putDouble(id.toString(), base);
         }
      }));
      tag.putFloat("transfurProgressionO", this.transfurProgressionO);
      tag.putFloat("transfurProgression", this.transfurProgression);
      tag.putBoolean("willSurviveTransfur", this.willSurviveTransfur);
      tag.put("transfurContext", this.transfurContext.toTag());
      tag.putBoolean("isTemporaryFromSuit", this.isTemporaryFromSuit);
      tag.put("abilities", this.saveAbilities());
      CompoundTag entityData = this.entity.savePlayerVariantData();
      if (!entityData.isEmpty()) {
         tag.put("entityData", entityData);
      }

      return tag;
   }

   public void load(CompoundTag tag) {
      this.ageAsVariant = tag.getInt("ageAsVariant");
      this.jumpCharges = tag.getInt("jumpCharges");
      this.dead = tag.getBoolean("dead");
      this.ticksBreathingUnderwater = tag.getInt("ticksBreathingUnderwater");
      this.ticksFlying = tag.getInt("ticksFlying");
      TagUtil.readMap(
         tag.getCompound("previousAttributes"),
         (key, map) -> Util.ifElse(
               BuiltInRegistries.ATTRIBUTE.getHolder(ResourceLocation.parse(key)),
               attribute -> this.previousAttributes.put(attribute, map.getDouble(key)),
               () -> TagUtil.LOGGER.warn("Missing registered attribute {}", key)
            )
      );
      TagUtil.readMap(
         tag.getCompound("newAttributes"),
         (key, map) -> Util.ifElse(
               BuiltInRegistries.ATTRIBUTE.getHolder(ResourceLocation.parse(key)),
               attribute -> this.newAttributes.put(attribute, map.getDouble(key)),
               () -> TagUtil.LOGGER.warn("Missing registered attribute {}", key)
            )
      );
      if (this.previousAttributes.isEmpty() && this.newAttributes.isEmpty()) {
         this.captureBaseline(this.previousAttributes, DEFAULT_PLAYER_ATTRIBUTES.get());
         this.captureBaseline(this.newAttributes, this.entity.getAttributes());
         this.mapAttributes(
            this.host,
            this.previousAttributes,
            TransfurVariantInstance::noOp,
            this.newAttributes,
            TransfurVariantInstance::correctScaling,
            this.getMorphProgression()
         );
      }

      if (this.previousAttributes.isEmpty()) {
         this.captureBaseline(this.previousAttributes, DEFAULT_PLAYER_ATTRIBUTES.get());
      }

      if (this.newAttributes.isEmpty()) {
         this.captureBaseline(this.newAttributes, this.entity.getAttributes());
      }

      this.transfurProgressionO = tag.getFloat("transfurProgressionO");
      this.transfurProgression = tag.getFloat("transfurProgression");
      this.willSurviveTransfur = tag.getBoolean("willSurviveTransfur");
      this.isTemporaryFromSuit = tag.getBoolean("isTemporaryFromSuit");
      this.transfurContext = TransfurContext.fromTag(tag.getCompound("transfurContext"), this.host.level());
      this.loadAbilities(tag.getCompound("abilities"));
      if (tag.contains("entityData")) {
         this.entity.readPlayerVariantData(tag.getCompound("entityData"));
      }
   }

   public void handleRespawn() {
      this.captureBaseline(this.previousAttributes, this.host.getAttributes());
      this.mapAttributes(
         this.host,
         this.previousAttributes,
         TransfurVariantInstance::noOp,
         this.newAttributes,
         TransfurVariantInstance::correctScaling,
         this.getMorphProgression()
      );
   }

   public int getTicksSinceLastAbilityActivity() {
      return this.ticksSinceLastAbilityActivity;
   }

   public void resetTicksSinceLastAbilityActivity() {
      this.ticksSinceLastAbilityActivity = 0;
   }

   public float getTransfurProgression(float partial) {
      return Mth.lerp(Mth.positiveModulo(partial, 1.0F), this.transfurProgressionO, this.transfurProgression);
   }

   public float getMorphProgression() {
      return Transition.easeInOutSine(Mth.clamp(Mth.map(this.transfurProgression, 0.45F, 0.8F, 0.0F, 1.0F), 0.0F, 1.0F));
   }

   public float getMorphProgression(float partial) {
      return Transition.easeInOutSine(Mth.clamp(Mth.map(this.getTransfurProgression(partial), 0.45F, 0.8F, 0.0F, 1.0F), 0.0F, 1.0F));
   }

   public boolean isTransfurring() {
      return this.transfurProgression < 1.0F;
   }

   public boolean shouldApplyAbilities() {
      return this.transfurProgression >= 1.0F;
   }

   public Color3 getTransfurColor() {
      return this.getChangedEntity().getTransfurColor(this.transfurContext.cause());
   }

   public TransfurVariantInstance(TransfurVariant<T> parent, Player host) {
      this.parent = parent;
      this.entity = parent.generateForm(host, host.level());
      this.host = host;
      this.transfurMode = parent.transfurMode;
      this.breatheMode = parent.breatheMode;
      this.visionType = parent.visionType;
      this.miningStrength = parent.miningStrength;
      this.itemUseMode = parent.itemUseMode;
      Builder<AbstractAbility<?>, AbstractAbilityInstance> builder = new Builder();
      ReferenceArraySet<AbstractAbility<?>> abilityExclusivity = new ReferenceArraySet();
      parent.abilities.forEach(abilityFunction -> {
         AbstractAbility<?> ability = (AbstractAbility<?>)abilityFunction.apply(this.parent.getEntityType());
         if (ability != null && abilityExclusivity.add(ability)) {
            builder.put(ability, ability.makeInstance(IAbstractChangedEntity.forPlayer(host)));
         }
      });
      this.abilityInstances = builder.build();
      if (!this.abilityInstances.isEmpty()) {
         this.selectedAbility = (AbstractAbility<?>)this.abilityInstances.keySet().asList().get(0);
      }
   }

   @Nullable
   public static TransfurVariantInstance<?> variantFor(@Nullable TransfurVariant<?> variant, @NotNull Player host) {
      return variant != null ? UniversalDist.createVariantFor(variant, host) : null;
   }

   public boolean isTemporaryFromSuit() {
      return this.isTemporaryFromSuit;
   }

   public void setTemporaryForSuit(boolean value) {
      this.isTemporaryFromSuit = value;
   }

   public boolean checkForTemporary() {
      IAbstractChangedEntity grabber = GrabEntityAbility.getGrabber(this.host);
      if (!this.isTemporaryFromSuit && grabber != null) {
         GrabEntityAbilityInstance ability = grabber.getAbilityInstance((AbstractAbility<GrabEntityAbilityInstance>)ChangedAbilities.GRAB_ENTITY_ABILITY.get());
         return ability != null && ability.grabbedEntity == this.host ? false : false;
      } else {
         return false;
      }
   }

   public TransfurVariant<T> getParent() {
      return this.parent;
   }

   public ResourceLocation getFormId() {
      return this.parent.getFormId();
   }

   public T getChangedEntity() {
      return this.entity;
   }

   public Player getHost() {
      return this.host;
   }

   public <A extends AbstractAbilityInstance> boolean hasAbility(AbstractAbility<A> ability) {
      return this.abilityInstances.containsKey(ability);
   }

   public <A extends AbstractAbilityInstance> A getAbilityInstance(AbstractAbility<A> ability) {
      try {
         return (A)this.abilityInstances.get(ability);
      } catch (Exception var3) {
         return null;
      }
   }

   public <A extends AbstractAbilityInstance> boolean ifHasAbility(AbstractAbility<A> ability, Consumer<A> consumer) {
      try {
         A instance = (A)this.abilityInstances.get(ability);
         if (instance != null) {
            consumer.accept(instance);
         }

         return instance != null;
      } catch (Exception var41) {
         return false;
      }
   }

   public static void onEntityAttack(LivingIncomingDamageEvent event) {
      if (GrabEntityAbility.isEntityNoControl(event.getSource().getEntity())) {
         event.setCanceled(true);
      }
   }

   public static void onEntityRightClick(EntityInteract event) {
      if (GrabEntityAbility.isEntityNoControl(event.getEntity())) {
         event.setCanceled(true);
      } else {
         ProcessTransfur.ifPlayerTransfurred(event.getEntity(), variant -> {
            if (!variant.getItemUseMode().canUseHand(event.getHand())) {
               event.setCanceled(true);
            }
         });
      }
   }

   public static void onItemRightClick(RightClickItem event) {
      if (GrabEntityAbility.isEntityNoControl(event.getEntity())) {
         event.setCanceled(true);
      } else {
         ProcessTransfur.ifPlayerTransfurred(event.getEntity(), variant -> {
            if (!variant.getItemUseMode().canUseHand(event.getHand())) {
               event.setCanceled(true);
            }
         });
      }
   }

   public static void onBlockRightClick(RightClickBlock event) {
      if (GrabEntityAbility.isEntityNoControl(event.getEntity())) {
         event.setCanceled(true);
      } else {
         ProcessTransfur.ifPlayerTransfurred(event.getEntity(), variant -> {
            if (!variant.getItemUseMode().interactWithBlocks) {
               event.setCanceled(true);
            }
         });
         if (event.getHitVec() instanceof LatexCoverHitResult) {
            event.setCancellationResult(LatexCoverState.handleInteractionEvent(event));
            event.setCanceled(true);
         }
      }
   }

   public static void onBlockLeftClick(LeftClickBlock event) {
      if (GrabEntityAbility.isEntityNoControl(event.getEntity())) {
         event.setCanceled(true);
      } else {
         ProcessTransfur.ifPlayerTransfurred(event.getEntity(), variant -> {
            if (!variant.getItemUseMode().breakBlocks && !event.getEntity().getAbilities().instabuild) {
               event.setCanceled(true);
            }
         });
      }
   }

   public static void onLivingFallEvent(LivingFallEvent event) {
      AttributeMap attributes = event.getEntity().getAttributes();
      if (attributes.hasAttribute(ChangedAttributes.FALL_RESISTANCE)) {
         event.setDistance(event.getDistance() / (float)attributes.getValue(ChangedAttributes.FALL_RESISTANCE));
      }
   }

   public EntityDimensions getTransfurDimensions(Pose pose, EntityDimensions preTransfurDimensions) {
      ChangedEntity changedEntity = this.getChangedEntity();
      float morphProgress = this.getMorphProgression();
      if (morphProgress < 1.0F) {
         EntityDimensions latexDim = changedEntity.getDimensions(pose);
         float width = Mth.lerp(morphProgress, preTransfurDimensions.width(), latexDim.width());
         float height = Mth.lerp(morphProgress, preTransfurDimensions.height(), latexDim.height());
         float eyeHeight = Mth.lerp(morphProgress, preTransfurDimensions.eyeHeight(), latexDim.eyeHeight());
         return (latexDim.fixed() ? EntityDimensions.fixed(width, height) : EntityDimensions.scalable(width, height)).withEyeHeight(eyeHeight);
      } else {
         return changedEntity.getDimensions(pose);
      }
   }

   public float getTransfurEyeHeight(Pose pose, float preTransfurEyeHeight) {
      ChangedEntity changedEntity = this.getChangedEntity();
      float morphProgress = this.getMorphProgression();
      return morphProgress < 1.0F ? Mth.lerp(morphProgress, preTransfurEyeHeight, changedEntity.getEyeHeight(pose)) : changedEntity.getEyeHeight(pose);
   }

   public static void onPlayerTick(Post event) {
      Player player = event.getEntity();
      Pale.tickPaleExposure(player);
      ProcessTransfur.ifPlayerTransfurred(player, instance -> {
         if (ChangedCompatibility.isPlayerUsedByOtherMod(player)) {
            ProcessTransfur.removePlayerTransfurVariant(player);
         } else {
            instance.tick();
            if (!player.isSpectator()) {
               if (!instance.entity.level().isClientSide) {
                  Leashable.tickLeash(instance.entity);
               }

               instance.getChangedEntity().variantTick(player.level());
            }
         }
      });
   }

   public static void onPlayerDeath(LivingDeathEvent event) {
      if (event.getEntity() instanceof Player player) {
         ProcessTransfur.ifPlayerTransfurred(player, instance -> {
            instance.setDead();
            instance.unhookAll(player);
         });
      }
   }

   public static void onPlayerSpawn(PlayerRespawnEvent event) {
      ProcessTransfur.ifPlayerTransfurred(event.getEntity(), instance -> {
         if (instance.isDead() && !event.getEntity().level().getGameRules().getBoolean(ChangedGameRules.RULE_KEEP_FORM)) {
            ProcessTransfur.removePlayerTransfurVariant(event.getEntity());
         }
      });
      AccessoryEntities.INSTANCE.forceReloadAccessories(event.getEntity());
   }

   public static void onPlayerJoin(EntityJoinLevelEvent event) {
      if (event.getEntity() instanceof ServerPlayer serverPlayer) {
         ChangedPackets.sendToPlayer(serverPlayer, BasicPlayerInfoPacket.EMPTY);
         SyncTransfurPacket.Builder builderTf = new SyncTransfurPacket.Builder();
         builderTf.addPlayer(serverPlayer, true);
         if (builderTf.worthSending()) {
            ChangedPackets.sendToPlayer(serverPlayer, builderTf.build());
         }

         SyncMoversPacket.Builder builderMover = new SyncMoversPacket.Builder();
         builderMover.addPlayer(serverPlayer, true);
         if (builderMover.worthSending()) {
            ChangedPackets.sendToPlayer(serverPlayer, builderMover.build());
         }

         ChangedPackets.sendToPlayer(serverPlayer, AccessoryEntities.INSTANCE.syncPacket(serverPlayer));
      }
   }

   public void setDead() {
      this.dead = true;
   }

   public boolean isDead() {
      return this.dead;
   }

   public int getJumpCharges() {
      return this.jumpCharges;
   }

   public void decJumpCharges() {
      this.jumpCharges--;
   }

   protected double lerp(double a, double b, double x) {
      return a * (1.0 - x) + b * x;
   }

   protected double clamp(double min, double max, double x) {
      return Math.max(Math.min(x, max), min);
   }

   public static void syncEntityPosRotWithEntity(LivingEntity set, LivingEntity get) {
      set.setDeltaMovement(get.getDeltaMovement());
      set.setPos(get.getX(), get.getY(), get.getZ());
      set.setXRot(get.getXRot());
      set.setYRot(get.getYRot());
      set.xRotO = get.xRotO;
      set.yRotO = get.yRotO;
      set.xOld = get.xOld;
      set.yOld = get.yOld;
      set.zOld = get.zOld;
      set.yBodyRot = get.yBodyRot;
      set.yBodyRotO = get.yBodyRotO;
      set.yHeadRot = get.yHeadRot;
      set.yHeadRotO = get.yHeadRotO;
      set.xo = get.xo;
      set.yo = get.yo;
      set.zo = get.zo;
      set.xxa = get.xxa;
      set.yya = get.yya;
      set.zza = get.zza;
      set.walkDist = get.walkDist;
      set.walkDistO = get.walkDistO;
      set.moveDist = get.moveDist;
   }

   public static void syncEntityAndPlayer(ChangedEntity living, Player player) {
      living.xCloak = player.xCloak;
      living.yCloak = player.yCloak;
      living.zCloak = player.zCloak;
      living.xCloakO = player.xCloakO;
      living.yCloakO = player.yCloakO;
      living.zCloakO = player.zCloakO;
      living.oBob = player.oBob;
      living.bob = player.bob;
      living.tickCount = player.tickCount;
      living.getActiveEffectsMap().clear();
      living.setUnderlyingPlayer(player);
      living.mirrorLiving(player);
      living.setHealth(living.getMaxHealth() * (player.getHealth() / player.getMaxHealth()));
      living.setAirSupply(player.getAirSupply());
      living.setInvisible(player.isInvisible());
      living.setInvulnerable(player.isInvulnerable());
      living.setUUID(player.getUUID());
      living.setGlowingTag(player.isCurrentlyGlowing());
      living.setRemainingFireTicks(player.getRemainingFireTicks());
      living.setTicksFrozen(player.getTicksFrozen());
      living.setArrowCount(player.getArrowCount());
      living.getActiveEffectsMap().putAll(player.getActiveEffectsMap());
      TagUtil.replace(player.getPersistentData(), living.getPersistentData());
      specialEntityPlayerSync(living, player);
   }

   private static void specialEntityPlayerSync(ChangedEntity living, Player player) {
      living.setLeftHanded(player.getMainArm() == HumanoidArm.LEFT);
      living.setAggressive(player.isUsingItem());
   }

   public static void syncInventory(ChangedEntity living, Player player, boolean reset) {
      for (EquipmentSlot value : EquipmentSlot.values()) {
         boolean shouldReset = reset && (value == EquipmentSlot.MAINHAND || value == EquipmentSlot.OFFHAND);
         if (!ItemStack.isSameItem(living.getItemBySlot(value), shouldReset ? ItemStack.EMPTY : player.getItemBySlot(value))) {
            living.setItemSlot(value, shouldReset ? ItemStack.EMPTY : player.getItemBySlot(value).copy());
         }
      }
   }

   public void sync(Player player) {
      if (this.entity != null) {
         syncInventory(this.entity, player, true);
         syncEntityAndPlayer(this.entity, player);
         syncInventory(this.entity, player, false);
      }
   }

   public boolean canWear(Player player, ItemStack itemStack, EquipmentSlot slot) {
      if (slot != EquipmentSlot.MAINHAND && !itemStack.isEmpty()) {
         if (itemStack.getItem() instanceof ExtendedItemProperties wearableItem) {
            if (!wearableItem.allowedInSlot(itemStack, player, slot)) {
               return false;
            }
         } else {
            boolean shapeFits = switch (slot) {
               case HEAD -> this.getEntityShape().getHeadShape() == ClothingShape.Head.ANTHRO;
               case CHEST -> this.getEntityShape().getTorsoShape() == ClothingShape.Torso.ANTHRO;
               case LEGS -> this.getEntityShape().getLegsShape() == ClothingShape.Legs.BIPEDAL;
               case FEET -> this.getEntityShape().getFeetShape() == ClothingShape.Feet.BIPEDAL;
               default -> true;
            };
            if (!shapeFits) {
               return false;
            }
         }

         return this.entity.isItemAllowedInSlot(itemStack, slot);
      } else {
         return true;
      }
   }

   protected static double correctScaling(Holder<Attribute> attribute, double original) {
      if (attribute.value() == Attributes.MOVEMENT_SPEED.value()) {
         return original * 0.1;
      } else if (attribute.value() == NeoForgeMod.SWIM_SPEED.value()) {
         return original * Mth.map(original, 1.0, 5.0, 1.0, 0.75);
      } else {
         return attribute.value() == ChangedAttributes.GRAB_STRUGGLE_STRENGTH.get()
            ? original * 42.0
            : ChangedCompatibility.correctAttributeScaling(attribute, original);
      }
   }

   protected static double noOp(Holder<Attribute> attribute, double original) {
      return original;
   }

   protected void mapAttributes(Player player, Map<Holder<Attribute>, Double> variantAttributes, BiFunction<Holder<Attribute>, Double, Double> fixer) {
      this.mapAttributes(player, variantAttributes, fixer, variantAttributes, fixer, 1.0F);
   }

   protected void mapAttributes(
      Player player,
      Map<Holder<Attribute>, Double> variantAttributes0,
      BiFunction<Holder<Attribute>, Double, Double> fixer0,
      Map<Holder<Attribute>, Double> variantAttributes1,
      BiFunction<Holder<Attribute>, Double, Double> fixer1,
      float alpha
   ) {
      AttributeMap hostAttributes = player.getAttributes();
      float healthPercentage = player.getHealth() / player.getMaxHealth();
      BuiltInRegistries.ATTRIBUTE.holders().filter(variantAttributes0::containsKey).filter(variantAttributes1::containsKey).forEach(attribute -> {
         AttributeInstance hostAttributeInstance = hostAttributes.getInstance(attribute);
         if (hostAttributeInstance != null) {
            double base0 = fixer0.apply(attribute, variantAttributes0.get(attribute));
            double base1 = fixer1.apply(attribute, variantAttributes1.get(attribute));
            double newBase = Mth.lerp((double)alpha, base0, base1);
            hostAttributeInstance.setBaseValue(newBase);
         }
      });
      player.getAbilities().setWalkingSpeed((float)hostAttributes.getInstance(Attributes.MOVEMENT_SPEED).getBaseValue());
      player.setHealth(healthPercentage * player.getMaxHealth());
   }

   protected void checkBreakItems(Player player) {
      if (this.getParent().is(ChangedTags.TransfurVariants.BREAK_ITEMS_ON_TF) && !player.getAbilities().instabuild) {
         float morph = this.getMorphProgression();
         ItemUtil.getWearingItems(this.entity, ChangedTags.Items.WILL_BREAK_ON_TF)
            .forEach(
               slottedItem -> {
                  ItemStack itemStack = slottedItem.itemStack();
                  int currentDamage = itemStack.getDamageValue();
                  int newDamage = (int)Math.ceil((double)Mth.lerp(morph, 0.0F, (float)itemStack.getMaxDamage()));
                  if (newDamage > currentDamage) {
                     itemStack.setDamageValue(newDamage);
                  }

                  if (newDamage >= itemStack.getMaxDamage()) {
                     player.awardStat(Stats.ITEM_BROKEN.get(itemStack.getItem()));
                     slottedItem.slot()
                        .ifLeft(slot -> player.onEquippedItemBroken(itemStack.getItem(), slot))
                        .ifRight(slotType -> AccessorySlots.onBrokenAccessory(player, slotType));
                     itemStack.shrink(1);
                  }
               }
            );
      }
   }

   protected void tickTransfurProgress() {
      this.transfurProgressionO = this.transfurProgression;
      if (this.transfurProgression < 1.0F) {
         this.transfurProgression = this.transfurProgression + 1.0F / this.transfurContext.cause().getDuration() * 0.05F;
         if (!this.host.level().getGameRules().getBoolean(ChangedGameRules.RULE_DO_TRANSFUR_ANIMATION)) {
            this.transfurProgressionO = 1.0F;
            this.transfurProgression = 1.0F;
         }

         if (this.host.level().getGameRules().getBoolean(ChangedGameRules.RULE_KEEP_BRAIN)) {
            this.willSurviveTransfur = true;
         }

         this.checkBreakItems(this.host);
         this.mapAttributes(
            this.host,
            this.previousAttributes,
            TransfurVariantInstance::noOp,
            this.newAttributes,
            TransfurVariantInstance::correctScaling,
            this.getMorphProgression()
         );
         if (this.transfurProgression >= 1.0F && this.willSurviveTransfur) {
            AccessoryEntities.INSTANCE.forceReloadAccessories(this.host);
         }
      }
   }

   protected boolean meetsCriteriaForFlying() {
      return (float)this.host.getFoodData().getFoodLevel() <= 6.0F
         ? false
         : !this.host.isEyeInFluidType((FluidType)NeoForgeMod.WATER_TYPE.value()) && this.host.getVehicle() == null;
   }

   public boolean canElytraGlide() {
      return this.parent.canGlide;
   }

   public boolean canCreativeFly() {
      return this.parent.canGlide;
   }

   protected void tickFlying() {
      if (this.canCreativeFly() && this.shouldApplyAbilities()) {
         if (!this.host.isCreative() && !this.host.isSpectator()) {
            boolean meetsCriteria = this.meetsCriteriaForFlying();
            if (!meetsCriteria && this.host.getAbilities().mayfly) {
               this.host.getAbilities().mayfly = false;
               this.host.getAbilities().flying = false;
               this.host.onUpdateAbilities();
            } else if (meetsCriteria && !this.host.getAbilities().mayfly) {
               this.host.getAbilities().mayfly = true;
               this.host.onUpdateAbilities();
            }

            if (this.host.getAbilities().flying) {
               float horizontalPenalty = this.host.isSprinting() ? 0.825F : 0.8F;
               float verticalPenalty = this.host.getDeltaMovement().y > 0.0 ? 0.45F : 0.8F;
               this.host.setDeltaMovement(this.host.getDeltaMovement().multiply((double)horizontalPenalty, (double)verticalPenalty, (double)horizontalPenalty));
               this.host.causeFoodExhaustion(this.host.isSprinting() ? 0.05F : 0.025F);
            }
         }

         if (!this.host.isSpectator() && this.host.getAbilities().flying) {
            this.ticksFlying++;
         } else {
            this.ticksFlying = 0;
         }
      } else {
         this.ticksFlying = 0;
      }
   }

   public static void onLivingBreathe(LivingBreatheEvent event) {
      ProcessTransfur.ifPlayerTransfurred(EntityUtil.playerOrNull(event.getEntity()), variant -> {
         if (variant.shouldApplyAbilities()) {
            variant.tickBreathing(event);
         }
      });
   }

   protected void tickBreathing(LivingBreatheEvent event) {
      if (this.shouldApplyAbilities()) {
         if (this.breatheMode == TransfurVariant.BreatheMode.NONE) {
            this.ticksBreathingUnderwater = 0;
            event.setCanBreathe(true);
            event.setConsumeAirAmount(0);
            event.setRefillAirAmount(0);
         } else if (this.host.isEyeInFluidType(Fluids.WATER.getFluidType())) {
            if (this.breatheMode.canBreatheWater()) {
               this.ticksBreathingUnderwater++;
               event.setCanBreathe(true);
            } else {
               this.ticksBreathingUnderwater = 0;
            }
         } else {
            if (!this.breatheMode.canBreatheAir()) {
               event.setCanBreathe(false);
               event.setRefillAirAmount(0);
            }

            this.ticksBreathingUnderwater = 0;
         }
      }
   }

   protected void tickAbilities() {
      UnmodifiableIterator instance = this.abilityInstances.values().iterator();

      while (instance.hasNext()) {
         AbstractAbilityInstance instancex = (AbstractAbilityInstance)instance.next();
         instancex.getController().tickCoolDown();
      }

      if (!this.isTemporaryFromSuit() && this.shouldApplyAbilities()) {
         instance = this.abilityInstances.values().iterator();

         while (instance.hasNext()) {
            AbstractAbilityInstance instancex = (AbstractAbilityInstance)instance.next();
            instancex.tickIdle();
         }

         if (this.selectedAbility != null) {
            AbstractAbilityInstance instancex = (AbstractAbilityInstance)this.abilityInstances.get(this.selectedAbility);
            if (instancex != null) {
               AbstractAbility.Controller controller = instancex.getController();
               this.abilityKey.handleStateUpdates((isDown, wasDown, unique) -> {
                  boolean oldState = controller.exchangeKeyState(isDown);
                  if (isDown || controller.isCoolingDown()) {
                     this.resetTicksSinceLastAbilityActivity();
                  }

                  if (!this.host.isUsingItem() && !controller.isCoolingDown()) {
                     instancex.getUseType().check(isDown, oldState, unique, controller);
                  }
               });
            }
         }

         if (this.menuAbility != null) {
            AbstractAbilityInstance instancex = (AbstractAbilityInstance)this.abilityInstances.get(this.menuAbility);
            if (instancex != null && this.host.containerMenu != this.host.inventoryMenu) {
               instancex.tick();
            } else {
               if (instancex != null) {
                  instancex.stopUsing();
               }

               this.menuAbility = null;
            }
         }
      }
   }

   public void tick() {
      if (!this.checkForTemporary()) {
         if (this.ageAsVariant == 0 && this.transfurProgression >= 1.0F) {
            this.checkBreakItems(this.host);
         }

         this.ageAsVariant++;
         if (this.previousAttributes.isEmpty()) {
            if (this.transfurProgression == 0.0F) {
               this.captureBaseline(this.previousAttributes, this.host.getAttributes());
            } else {
               this.captureBaseline(this.previousAttributes, DEFAULT_PLAYER_ATTRIBUTES.get());
            }
         }

         if (this.newAttributes.isEmpty()) {
            this.captureBaseline(this.newAttributes, this.entity.getAttributes());
            this.mapAttributes(
               this.host,
               this.previousAttributes,
               TransfurVariantInstance::noOp,
               this.newAttributes,
               TransfurVariantInstance::correctScaling,
               this.getMorphProgression()
            );
         }

         this.tickTransfurProgress();
         this.host.refreshDimensions();
         if (this.host.onGround()) {
            this.jumpCharges = this.parent.extraJumpCharges;
         }

         this.tickFlying();
         if (this.shouldApplyAbilities()) {
            this.ticksSinceLastAbilityActivity++;
         }

         Arrays.stream(EquipmentSlot.values()).filter(slot -> slot.getType() == Type.HUMANOID_ARMOR).forEach(slot -> {
            ItemStack itemStack = this.host.getItemBySlot(slot);
            if (!this.canWear(this.host, itemStack, slot)) {
               ItemStack copy = itemStack.copy();
               itemStack.setCount(0);
               if (!this.host.addItem(copy)) {
                  this.host.drop(copy, false);
               }
            }
         });
         if (this.getEntityShape().isLegless() && this.host.isEyeInFluidType((FluidType)NeoForgeMod.WATER_TYPE.value()) && this.shouldApplyAbilities()) {
            this.host.setPose(Pose.SWIMMING);
         }

         if (this.host.getAttributeBaseValue(NeoForgeMod.SWIM_SPEED) > 1.0) {
            this.host.setNoGravity(this.host.isEyeInFluidType((FluidType)NeoForgeMod.WATER_TYPE.value()));
         }

         if (this.visionType == VisionType.BLIND) {
            this.host.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 20, 1, false, false, false));
         }

         if (this.visionType == VisionType.WAVE_VISION) {
            this.ticksInWaveVision++;
         } else {
            this.ticksInWaveVision = 0;
         }

         this.tickAbilities();
         this.sync(this.host);
      }
   }

   public CompoundTag saveAbilities() {
      CompoundTag tagAbilities = new CompoundTag();
      ResourceLocation selectedKey = ChangedRegistry.ABILITY.getKey(this.selectedAbility);
      if (selectedKey != null) {
         TagUtil.putResourceLocation(tagAbilities, "selectedAbility", selectedKey);
      }

      this.abilityInstances.forEach((name, ability) -> {
         CompoundTag tagAbility = new CompoundTag();
         ability.saveData(tagAbility);
         if (!tagAbility.isEmpty()) {
            tagAbilities.put(Objects.requireNonNull(ChangedRegistry.ABILITY.getKey(ability.ability)).toString(), tagAbility);
         }
      });
      return tagAbilities;
   }

   public void loadAbilities(CompoundTag tagAbilities) {
      if (tagAbilities.contains("selectedAbility")) {
         AbstractAbility<?> savedSelected = ChangedRegistry.ABILITY.getValue(TagUtil.getResourceLocation(tagAbilities, "selectedAbility"));
         if (this.abilityInstances.containsKey(savedSelected)) {
            this.selectedAbility = savedSelected;
         }
      }

      this.abilityInstances.forEach((name, instance) -> {
         String abName = Objects.requireNonNull(ChangedRegistry.ABILITY.getKey(name)).toString();
         if (tagAbilities.contains(abName)) {
            CompoundTag abilityTag = tagAbilities.getCompound(abName);
            instance.readData(abilityTag);
         }
      });
   }

   public void unhookAll(Player player) {
      this.abilityInstances.forEach((name, ability) -> ability.onRemove());
      this.mapAttributes(player, this.previousAttributes, TransfurVariantInstance::noOp);
      player.setHealth(Math.min(player.getMaxHealth(), player.getHealth()));
      if (this.canCreativeFly()) {
         player.getAbilities().mayfly = player.isCreative() || player.isSpectator();
         if (!player.isCreative() && !player.isSpectator()) {
            player.getAbilities().flying = false;
         }

         player.onUpdateAbilities();
      }

      player.setNoGravity(false);
      player.refreshDimensions();
   }

   public LatexType getLatexType() {
      return this.entity.getLatexType();
   }

   public boolean is(TransfurVariant<?> variant) {
      return this.parent.is(variant);
   }

   public boolean is(Supplier<? extends TransfurVariant<?>> variant) {
      return this.parent.is(variant);
   }

   @Nullable
   public AbstractAbilityInstance getSelectedAbility() {
      return (AbstractAbilityInstance)this.abilityInstances.get(this.selectedAbility);
   }

   public void setSelectedAbility(AbstractAbility<?> ability) {
      if (this.abilityInstances.containsKey(ability)) {
         this.resetTicksSinceLastAbilityActivity();
         AbstractAbilityInstance instance = (AbstractAbilityInstance)this.abilityInstances.get(ability);
         if (instance.getUseType() != AbstractAbility.UseType.MENU) {
            if (this.selectedAbility != ability) {
               instance.onSelected();
            }

            this.selectedAbility = ability;
         } else {
            instance.startUsing();
            this.menuAbility = ability;
         }
      }
   }

   public UseItemMode getItemUseMode() {
      GrabEntityAbilityInstance instance = this.getAbilityInstance((AbstractAbility<GrabEntityAbilityInstance>)ChangedAbilities.GRAB_ENTITY_ABILITY.get());
      return instance != null && instance.shouldAnimateArms() ? UseItemMode.NONE : this.itemUseMode;
   }

   public float getSwimEfficiency() {
      if (!this.newAttributes.containsKey(NeoForgeMod.SWIM_SPEED)) {
         return 1.0F;
      } else {
         double baselineSwim = DEFAULT_PLAYER_ATTRIBUTES.get().getBaseValue(NeoForgeMod.SWIM_SPEED);
         double intendedSwim = this.newAttributes.get(NeoForgeMod.SWIM_SPEED);
         return (float)(baselineSwim / intendedSwim);
      }
   }

   public float getSprintEfficiency() {
      if (!this.newAttributes.containsKey(Attributes.MOVEMENT_SPEED)) {
         return 1.0F;
      } else {
         double baselineSprint = DEFAULT_PLAYER_ATTRIBUTES.get().getBaseValue(Attributes.MOVEMENT_SPEED);
         double intendedSprint = this.newAttributes.get(Attributes.MOVEMENT_SPEED) * 0.1;
         return (float)(baselineSprint / intendedSprint);
      }
   }

   public float getFoodEfficiency() {
      if (!this.host.isSwimming() && !this.host.isEyeInFluidType((FluidType)NeoForgeMod.WATER_TYPE.value()) && !this.host.isInWater()) {
         return this.host.onGround() && this.host.isSprinting() ? this.getSprintEfficiency() : 1.0F;
      } else {
         return this.getSwimEfficiency();
      }
   }

   public int getTicksInWaveVision() {
      return this.ticksInWaveVision;
   }

   public EntityShape getEntityShape() {
      return this.entity.getEntityShape();
   }

   public void prepareForRender(float partialTicks) {
   }

   public Pair<Color3, Color3> getColors() {
      return ChangedEntities.getEntityColor(this.entity);
   }
}

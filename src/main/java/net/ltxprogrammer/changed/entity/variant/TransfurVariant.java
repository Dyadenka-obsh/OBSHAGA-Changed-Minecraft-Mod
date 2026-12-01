package net.ltxprogrammer.changed.entity.variant;

import com.google.common.collect.ImmutableList;
import com.mojang.datafixers.util.Either;
import com.mojang.datafixers.util.Pair;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.BiPredicate;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import net.ltxprogrammer.changed.Changed;
import net.ltxprogrammer.changed.ability.AbstractAbility;
import net.ltxprogrammer.changed.ability.IAbstractChangedEntity;
import net.ltxprogrammer.changed.ability.ILatexAssimilatedEntity;
import net.ltxprogrammer.changed.data.AccessorySlotType;
import net.ltxprogrammer.changed.entity.AccessoryEntities;
import net.ltxprogrammer.changed.entity.ChangedEntity;
import net.ltxprogrammer.changed.entity.MiningStrength;
import net.ltxprogrammer.changed.entity.PlayerDataExtension;
import net.ltxprogrammer.changed.entity.TransfurCause;
import net.ltxprogrammer.changed.entity.TransfurContext;
import net.ltxprogrammer.changed.entity.TransfurMode;
import net.ltxprogrammer.changed.entity.UseItemMode;
import net.ltxprogrammer.changed.entity.VisionType;
import net.ltxprogrammer.changed.init.ChangedAbilities;
import net.ltxprogrammer.changed.init.ChangedAccessorySlots;
import net.ltxprogrammer.changed.init.ChangedEntities;
import net.ltxprogrammer.changed.init.ChangedFusions;
import net.ltxprogrammer.changed.init.ChangedRegistry;
import net.ltxprogrammer.changed.init.ChangedSounds;
import net.ltxprogrammer.changed.init.ChangedTags;
import net.ltxprogrammer.changed.init.ChangedTransfurVariants;
import net.ltxprogrammer.changed.process.ProcessTransfur;
import net.ltxprogrammer.changed.process.TransfurEvents;
import net.ltxprogrammer.changed.util.Color3;
import net.ltxprogrammer.changed.util.EntityUtil;
import net.ltxprogrammer.changed.util.UniversalDist;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.EquipmentSlot.Type;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Block;
import net.neoforged.bus.api.Event;
import net.neoforged.fml.event.IModBusEvent;
import org.jetbrains.annotations.NotNull;

public class TransfurVariant<T extends ChangedEntity> {
   public static final String NBT_PLAYER_ID = "changed:player_id";
   public static final ResourceLocation SPECIAL_LATEX = Changed.modResource("form_special");
   private static final List<ResourceLocation> SPECIAL_LATEX_FORMS = new ArrayList<>();
   private static final AtomicInteger NEXT_ENTITY_ID = new AtomicInteger(-70000000);
   public final Supplier<EntityType<T>> ctor;
   public final TransfurVariant.BreatheMode breatheMode;
   public final boolean canGlide;
   public final int extraJumpCharges;
   public final boolean canClimb;
   public final VisionType visionType;
   public final MiningStrength miningStrength;
   public final UseItemMode itemUseMode;
   @Nullable
   public final BiPredicate<T, PathfinderMob> scares;
   public final TransfurMode transfurMode;
   public final ImmutableList<Function<EntityType<?>, ? extends AbstractAbility<?>>> abilities;
   public final float cameraZOffset;
   public final ResourceLocation sound;

   public static Stream<TransfurVariant<?>> getPublicTransfurVariants() {
      return ChangedRegistry.TRANSFUR_VARIANT
         .getValues()
         .stream()
         .filter(variant -> !SPECIAL_LATEX_FORMS.contains(ChangedRegistry.TRANSFUR_VARIANT.getKey((TransfurVariant<?>)variant)));
   }

   public static boolean shouldScareVillager(ChangedEntity entity, AbstractVillager villager) {
      return entity.getType().is(ChangedTags.EntityTypes.LATEX);
   }

   public ResourceLocation getFormId() {
      return ChangedRegistry.TRANSFUR_VARIANT.getKey(this);
   }

   public TransfurMode transfurMode() {
      return this.transfurMode;
   }

   public boolean isGendered() {
      return ChangedTransfurVariants.Gendered.hasOpposite(this);
   }

   public int getTicksRequiredToFreeze(Level level) {
      return ((ChangedEntity)ChangedEntities.getCachedEntity(level, this.ctor.get())).getTicksRequiredToFreeze();
   }

   @Deprecated
   public boolean isFusionOf(TransfurVariant<?> variantA, TransfurVariant<?> variantB) {
      return variantA != null && variantB != null && ChangedFusions.INSTANCE.getFusionsFor(variantA, variantB).anyMatch(fusion -> fusion == this);
   }

   @Deprecated
   public boolean isFusionOf(TransfurVariant<?> variantA, Class<? extends LivingEntity> clazz) {
      return variantA != null && clazz != null && ChangedFusions.INSTANCE.getFusionsFor(variantA, clazz).anyMatch(fusion -> fusion == this);
   }

   @Deprecated(
      forRemoval = true
   )
   public float swimMultiplier() {
      return 1.0F;
   }

   @Deprecated(
      forRemoval = true
   )
   public float landMultiplier() {
      return 1.0F;
   }

   public boolean is(@Nullable TransfurVariant<?> variant) {
      return variant != null && this.getEntityType() == variant.getEntityType();
   }

   public boolean is(@Nullable Supplier<? extends TransfurVariant<?>> variant) {
      return variant != null && this.getEntityType() == variant.get().getEntityType();
   }

   public boolean is(TagKey<TransfurVariant<?>> tagKey) {
      return ChangedRegistry.TRANSFUR_VARIANT
         .get()
         .getTag(tagKey)
         .map(holders -> holders.contains(ChangedRegistry.TRANSFUR_VARIANT.get().wrapAsHolder(this)))
         .orElse(false);
   }

   public static int getNextEntId() {
      return NEXT_ENTITY_ID.getAndDecrement();
   }

   @Override
   public String toString() {
      return String.valueOf(this.getFormId());
   }

   public TransfurVariant(
      Supplier<EntityType<T>> ctor,
      TransfurVariant.BreatheMode breatheMode,
      boolean canGlide,
      int extraJumpCharges,
      boolean canClimb,
      VisionType visionType,
      MiningStrength miningStrength,
      UseItemMode itemUseMode,
      @Nullable BiPredicate<T, PathfinderMob> scares,
      TransfurMode transfurMode,
      List<Function<EntityType<?>, ? extends AbstractAbility<?>>> abilities,
      float cameraZOffset,
      ResourceLocation sound
   ) {
      this.ctor = ctor;
      this.breatheMode = breatheMode;
      this.miningStrength = miningStrength;
      this.visionType = visionType;
      this.canGlide = canGlide;
      this.extraJumpCharges = extraJumpCharges;
      this.itemUseMode = itemUseMode;
      this.abilities = ImmutableList.copyOf(abilities);
      this.canClimb = canClimb;
      this.scares = scares;
      this.transfurMode = transfurMode;
      this.cameraZOffset = cameraZOffset;
      this.sound = sound;
   }

   private T createChangedEntity(Level level) {
      T entity = (T)this.ctor.get().create(level);
      entity.setId(getNextEntId());
      entity.setSilent(true);
      entity.goalSelector.removeAllGoals(goal -> true);
      return entity;
   }

   public EntityType<T> getEntityType() {
      return this.ctor.get();
   }

   public T generateForm(@NotNull Player player, Level level) {
      T latexForm = this.createChangedEntity(level);
      latexForm.setUnderlyingPlayer(player);
      latexForm.moveTo(player.getX(), player.getY(), player.getZ(), player.getYRot(), 0.0F);
      latexForm.setCustomName(player.getDisplayName());
      if (UniversalDist.isLocalPlayer(player)) {
         latexForm.setCustomNameVisible(false);
      }

      return latexForm;
   }

   public ChangedEntity spawnAtEntity(@NotNull LivingEntity entity) {
      ChangedEntity newEntity = (ChangedEntity)this.ctor.get().create(entity.level());
      newEntity.finalizeSpawn(
         (ServerLevelAccessor)entity.level(), entity.level().getCurrentDifficultyAt(newEntity.blockPosition()), MobSpawnType.MOB_SUMMONED, null
      );
      newEntity.moveTo(entity.getX(), entity.getY(), entity.getZ(), entity.getYRot(), entity.getXRot());
      entity.level().addFreshEntity(newEntity);
      return newEntity;
   }

   public IAbstractChangedEntity replaceEntity(@NotNull LivingEntity entity) {
      return this.replaceEntity(entity, (LivingEntity)null);
   }

   public IAbstractChangedEntity replaceEntity(@NotNull LivingEntity entity, @Nullable IAbstractChangedEntity cause) {
      return this.replaceEntity(entity, cause == null ? null : cause.getEntity());
   }

   public IAbstractChangedEntity replaceEntity(@NotNull LivingEntity entity, @Nullable ILatexAssimilatedEntity cause) {
      return this.replaceEntity(entity, cause == null ? null : cause.getEntity());
   }

   public IAbstractChangedEntity replaceEntity(@NotNull LivingEntity entity, @Nullable Either<IAbstractChangedEntity, ILatexAssimilatedEntity> cause) {
      return this.replaceEntity(entity, cause == null ? null : (LivingEntity)cause.map(IAbstractChangedEntity::getEntity, ILatexAssimilatedEntity::getEntity));
   }

   public IAbstractChangedEntity replaceEntity(@NotNull LivingEntity entity, @Nullable LivingEntity cause) {
      ChangedEntity newEntity = this.spawnAtEntity(entity);
      TransfurEvents.ReplaceEntityEvent event = new TransfurEvents.ReplaceEntityEvent(entity, this, cause, newEntity);
      Changed.postModEvent(event);
      cause = event.getCauseOfReplacement();
      if (entity.hasCustomName()) {
         newEntity.setCustomName(entity.getCustomName());
         newEntity.setCustomNameVisible(entity.isCustomNameVisible());
         newEntity.setPersistenceRequired();
      }

      if (entity instanceof Mob mob) {
         newEntity.setNoAi(mob.isNoAi());
         newEntity.setLeftHanded(mob.isLeftHanded());
      }

      if (entity instanceof Player player) {
         newEntity.getBasicPlayerInfo().copyFrom(((PlayerDataExtension)player).getBasicPlayerInfo());
         if (ProcessTransfur.isPlayerTransfurred(player)) {
            newEntity.copyTraitsFrom(IAbstractChangedEntity.forPlayer(player));
         }

         if (!ProcessTransfur.killPlayerByTransfur(player, (LivingEntity)(cause != null ? cause : newEntity))) {
            newEntity.discard();
            TransfurVariantInstance<?> instance = ProcessTransfur.setPlayerTransfurVariant(
               player, this, TransfurContext.hazard(TransfurCause.GRAB_REPLICATE), 1.0F
            );
            instance.willSurviveTransfur = true;
            ProcessTransfur.onNewlyTransfurred(IAbstractChangedEntity.forPlayer(player));
            return IAbstractChangedEntity.forPlayer(player);
         }
      } else if (entity instanceof ChangedEntity changedEntity) {
         newEntity.copyTraitsFrom(IAbstractChangedEntity.forEntity(changedEntity));
         Arrays.stream(EquipmentSlot.values()).forEach(slot -> newEntity.setItemSlot(slot, entity.getItemBySlot(slot).copy()));
         changedEntity.discard();
      } else {
         Arrays.stream(EquipmentSlot.values())
            .filter(slot -> slot.getType() == Type.HUMANOID_ARMOR)
            .forEach(slot -> newEntity.setItemSlot(slot, entity.getItemBySlot(slot).copy()));
         Arrays.stream(EquipmentSlot.values()).filter(slot -> slot.getType() == Type.HAND).forEach(slot -> {
            if (entity.getRandom().nextFloat() < 0.05F) {
               Block.popResource(entity.level(), entity.blockPosition(), entity.getItemBySlot(slot).copy());
            }
         });
         entity.discard();
      }

      entity.invulnerableTime = 30;
      return IAbstractChangedEntity.forEntity(newEntity);
   }

   public TransfurVariant.BreatheMode getBreatheMode() {
      return this.breatheMode;
   }

   public boolean canDoubleJump() {
      return this.extraJumpCharges > 0;
   }

   @Deprecated
   public boolean rideable() {
      return AccessoryEntities.INSTANCE.canEntityTypeUseSlot(this.getEntityType()).test((AccessorySlotType)ChangedAccessorySlots.LOWER_BODY.get());
   }

   public static <T extends ChangedEntity> TransfurVariant<T> registerSpecial(TransfurVariant<T> variant) {
      SPECIAL_LATEX_FORMS.add(variant.getFormId());
      return variant;
   }

   public static TransfurVariant<?> findEntityTransfurVariant(ChangedEntity entity) {
      for (TransfurVariant<?> variant : ChangedRegistry.TRANSFUR_VARIANT.getValues()) {
         if (variant.ctor != null && variant.ctor.get().equals(entity.getType())) {
            return variant;
         }
      }

      return null;
   }

   public static TransfurVariant<?> getEntityVariant(LivingEntity entity) {
      return ProcessTransfur.ifPlayerTransfurred(
         EntityUtil.playerOrNull(entity),
         TransfurVariantInstance::getParent,
         () -> entity instanceof ChangedEntity changedEntity ? changedEntity.getSelfVariant() : null
      );
   }

   @Deprecated
   public Pair<Color3, Color3> getColors() {
      Pair<Integer, Integer> ints = ChangedEntities.getEntityColor(BuiltInRegistries.ENTITY_TYPE.getKey(this.getEntityType()));
      return Pair.of(Color3.fromInt((Integer)ints.getFirst()), Color3.fromInt((Integer)ints.getSecond()));
   }

   public static enum BreatheMode {
      NORMAL,
      WATER,
      ANY,
      NONE;

      public boolean canBreatheWater() {
         return this == WATER || this == ANY;
      }

      public boolean canBreatheAir() {
         return this == NORMAL || this == ANY;
      }

      public boolean hasAquaAffinity() {
         return this.canBreatheWater();
      }
   }

   public static class Builder<T extends ChangedEntity> {
      final Supplier<EntityType<T>> entityType;
      TransfurVariant.BreatheMode breatheMode = TransfurVariant.BreatheMode.NORMAL;
      boolean canGlide = false;
      int extraJumpCharges = 0;
      boolean reducedFall = false;
      boolean canClimb = false;
      VisionType visionType = VisionType.NORMAL;
      MiningStrength miningStrength = MiningStrength.NORMAL;
      int legCount = 2;
      UseItemMode itemUseMode = UseItemMode.NORMAL;
      @Nullable
      BiPredicate<T, PathfinderMob> scares = null;
      TransfurMode transfurMode = TransfurMode.REPLICATION;
      List<Function<EntityType<?>, ? extends AbstractAbility<?>>> abilities = new ArrayList<>();
      float cameraZOffset = 0.0F;
      ResourceLocation sound = ChangedSounds.TRANSFUR_BY_LATEX.getId();

      public Builder(Supplier<EntityType<T>> entityType) {
         this.entityType = entityType;
         TransfurVariant.UniversalAbilitiesEvent event = new TransfurVariant.UniversalAbilitiesEvent(this.abilities);
         event.addAbility(
            event.isOfTag(ChangedTags.EntityTypes.LATEX).and(event.isNotOfTag(ChangedTags.EntityTypes.PARTIAL_LATEX)), ChangedAbilities.SWITCH_TRANSFUR_MODE
         );
         event.addAbility(
            event.isOfTag(ChangedTags.EntityTypes.LATEX)
               .and(event.isNotOfTag(ChangedTags.EntityTypes.ARMLESS))
               .and(event.isNotOfTag(ChangedTags.EntityTypes.PARTIAL_LATEX)),
            ChangedAbilities.GRAB_ENTITY_ABILITY
         );
         Changed.postModLoadingEvent(event);
         this.scares(AbstractVillager.class, TransfurVariant::shouldScareVillager);
      }

      public void ignored() {
      }

      public static <T extends ChangedEntity> TransfurVariant.Builder<T> of(Supplier<EntityType<T>> entityType) {
         return new TransfurVariant.Builder<>(entityType);
      }

      public TransfurVariant.Builder<T> gills() {
         return this.gills(false);
      }

      public TransfurVariant.Builder<T> gills(boolean suffocateOnLand) {
         this.breatheMode = suffocateOnLand ? TransfurVariant.BreatheMode.WATER : TransfurVariant.BreatheMode.ANY;
         return this;
      }

      public TransfurVariant.Builder<T> breatheMode(TransfurVariant.BreatheMode mode) {
         this.breatheMode = mode;
         return this;
      }

      public TransfurVariant.Builder<T> noVision() {
         this.visionType = VisionType.BLIND;
         return this;
      }

      public TransfurVariant.Builder<T> noVision(boolean v) {
         this.visionType = v ? VisionType.BLIND : this.visionType;
         return this;
      }

      public TransfurVariant.Builder<T> reducedFall(boolean v) {
         this.reducedFall = v;
         return this;
      }

      public TransfurVariant.Builder<T> canClimb() {
         this.canClimb = true;
         return this;
      }

      public TransfurVariant.Builder<T> canClimb(boolean v) {
         this.canClimb = v;
         return this;
      }

      public <E extends PathfinderMob> TransfurVariant.Builder<T> scares(Class<E> type) {
         BiPredicate<T, PathfinderMob> predicate = (aggressor, target) -> type.isInstance(target);
         this.scares = this.scares == null ? predicate : this.scares.or(predicate);
         return this;
      }

      public <E extends PathfinderMob> TransfurVariant.Builder<T> scares(Class<E> type, BiPredicate<T, E> predicate) {
         BiPredicate<T, PathfinderMob> wrappingPredicate = (aggressor, target) -> type.isInstance(target) && predicate.test(aggressor, (E)target);
         this.scares = this.scares == null ? wrappingPredicate : this.scares.or(wrappingPredicate);
         return this;
      }

      public TransfurVariant.Builder<T> scares(List<Class<? extends PathfinderMob>> v) {
         BiPredicate<T, PathfinderMob> predicate = (aggressor, target) -> {
            for (Class<? extends PathfinderMob> clazz : v) {
               if (clazz.isInstance(target)) {
                  return true;
               }
            }

            return false;
         };
         this.scares = this.scares == null ? predicate : this.scares.or(predicate);
         return this;
      }

      public TransfurVariant.Builder<T> glide() {
         return this.glide(true);
      }

      public TransfurVariant.Builder<T> glide(boolean enable) {
         this.canGlide = enable;
         return this;
      }

      public TransfurVariant.Builder<T> doubleJump() {
         return this.extraJumps(1);
      }

      public TransfurVariant.Builder<T> extraJumps(int count) {
         this.extraJumpCharges = count;
         return this;
      }

      public TransfurVariant.Builder<T> addAbility(Function<EntityType<?>, ? extends AbstractAbility<?>> ability) {
         if (ability != null) {
            this.abilities.add(ability);
         }

         return this;
      }

      public TransfurVariant.Builder<T> addAbility(Supplier<? extends AbstractAbility<?>> ability) {
         if (ability != null) {
            this.abilities.add(type -> ability.get());
         }

         return this;
      }

      public TransfurVariant.Builder<T> abilities(List<Function<EntityType<?>, ? extends AbstractAbility<?>>> abilities) {
         this.abilities = new ArrayList<>(abilities);
         return this;
      }

      public TransfurVariant.Builder<T> extraHands() {
         return this.addAbility(ChangedAbilities.SWITCH_HANDS);
      }

      public TransfurVariant.Builder<T> rideable() {
         return this.addAbility(ChangedAbilities.ACCESS_CHEST);
      }

      public TransfurVariant.Builder<T> absorbing() {
         return this.transfurMode(TransfurMode.ABSORPTION);
      }

      public TransfurVariant.Builder<T> replicating() {
         return this.transfurMode(TransfurMode.REPLICATION);
      }

      public TransfurVariant.Builder<T> nightVision() {
         this.visionType = VisionType.NIGHT_VISION;
         return this;
      }

      public TransfurVariant.Builder<T> nightVision(boolean v) {
         this.visionType = v ? VisionType.NIGHT_VISION : this.visionType;
         return this;
      }

      public TransfurVariant.Builder<T> visionType(VisionType type) {
         this.visionType = type;
         return this;
      }

      public TransfurVariant.Builder<T> weakMining() {
         this.miningStrength = MiningStrength.WEAK;
         return this;
      }

      public TransfurVariant.Builder<T> weakMining(boolean v) {
         this.miningStrength = v ? MiningStrength.WEAK : this.miningStrength;
         return this;
      }

      public TransfurVariant.Builder<T> miningStrength(MiningStrength strength) {
         this.miningStrength = strength;
         return this;
      }

      public TransfurVariant.Builder<T> transfurMode(TransfurMode mode) {
         this.transfurMode = mode;
         return this;
      }

      public TransfurVariant.Builder<T> noLegs() {
         this.legCount = 0;
         return this;
      }

      public TransfurVariant.Builder<T> hasLegs(boolean v) {
         this.legCount = 2;
         return this;
      }

      public TransfurVariant.Builder<T> quadrupedal() {
         this.legCount = 4;
         return this;
      }

      public TransfurVariant.Builder<T> disableItems() {
         this.itemUseMode = UseItemMode.NONE;
         return this;
      }

      public TransfurVariant.Builder<T> holdItemsInMouth() {
         this.itemUseMode = UseItemMode.MOUTH;
         return this;
      }

      public TransfurVariant.Builder<T> itemUseMode(UseItemMode v) {
         this.itemUseMode = v;
         return this;
      }

      public TransfurVariant.Builder<T> cameraZOffset(float v) {
         this.cameraZOffset = v;
         return this;
      }

      public TransfurVariant.Builder<T> sound(ResourceLocation event) {
         this.sound = event;
         return this;
      }

      public TransfurVariant<T> build() {
         return new TransfurVariant<>(
            this.entityType,
            this.breatheMode,
            this.canGlide,
            this.extraJumpCharges,
            this.canClimb,
            this.visionType,
            this.miningStrength,
            this.itemUseMode,
            this.scares,
            this.transfurMode,
            this.abilities,
            this.cameraZOffset,
            this.sound
         );
      }
   }

   public static class UniversalAbilitiesEvent extends Event implements IModBusEvent {
      private final List<Function<EntityType<?>, ? extends AbstractAbility<?>>> abilities;

      public UniversalAbilitiesEvent(List<Function<EntityType<?>, ? extends AbstractAbility<?>>> abilities) {
         this.abilities = abilities;
      }

      public void addAbility(Supplier<? extends AbstractAbility<?>> ability) {
         this.abilities.add(type -> ability.get());
      }

      public void addAbility(Predicate<EntityType<?>> predicate, Supplier<? extends AbstractAbility<?>> ability) {
         this.abilities.add(type -> predicate.test(type) ? ability.get() : null);
      }

      public void addAbility(Function<EntityType<?>, ? extends AbstractAbility<?>> ability) {
         this.abilities.add(ability);
      }

      public Predicate<EntityType<?>> isOfTag(TagKey<EntityType<?>> tag) {
         return type -> type.is(tag);
      }

      public Predicate<EntityType<?>> isNotOfTag(TagKey<EntityType<?>> tag) {
         return type -> !type.is(tag);
      }
   }
}

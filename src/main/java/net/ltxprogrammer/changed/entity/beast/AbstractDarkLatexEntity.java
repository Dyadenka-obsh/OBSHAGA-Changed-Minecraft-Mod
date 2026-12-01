package net.ltxprogrammer.changed.entity.beast;

import com.google.common.collect.Lists;
import com.mojang.datafixers.util.Pair;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Predicate;
import net.ltxprogrammer.changed.ability.AbstractAbility;
import net.ltxprogrammer.changed.ability.AbstractAbilityInstance;
import net.ltxprogrammer.changed.ability.GrabEntityAbilityInstance;
import net.ltxprogrammer.changed.ability.IAbstractChangedEntity;
import net.ltxprogrammer.changed.advancements.critereon.TameLatexTrigger;
import net.ltxprogrammer.changed.entity.TamableLatexEntity;
import net.ltxprogrammer.changed.entity.ai.DarkLatexAttackCondition;
import net.ltxprogrammer.changed.entity.ai.DarkLatexAttackType;
import net.ltxprogrammer.changed.entity.ai.DarkLatexCaveHarvestGoal;
import net.ltxprogrammer.changed.entity.ai.DarkLatexCaveTorchingGoal;
import net.ltxprogrammer.changed.entity.ai.DarkLatexFavor;
import net.ltxprogrammer.changed.entity.ai.DarkLatexFishingGoal;
import net.ltxprogrammer.changed.entity.ai.DarkLatexInventory;
import net.ltxprogrammer.changed.entity.ai.DarkLatexSuitOwnerGoal;
import net.ltxprogrammer.changed.entity.ai.DarkLatexTargetType;
import net.ltxprogrammer.changed.entity.ai.LatexFollowOwnerGoal;
import net.ltxprogrammer.changed.entity.ai.LatexOwnerHurtByTargetGoal;
import net.ltxprogrammer.changed.entity.ai.LatexOwnerHurtTargetGoal;
import net.ltxprogrammer.changed.entity.latex.LatexType;
import net.ltxprogrammer.changed.init.ChangedAbilities;
import net.ltxprogrammer.changed.init.ChangedCriteriaTriggers;
import net.ltxprogrammer.changed.init.ChangedItems;
import net.ltxprogrammer.changed.init.ChangedLatexTypes;
import net.ltxprogrammer.changed.init.ChangedSounds;
import net.ltxprogrammer.changed.network.ChangedPackets;
import net.ltxprogrammer.changed.network.packet.GrabEntityPacket;
import net.ltxprogrammer.changed.network.syncher.ChangedEntityDataSerializers;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetEquipmentPacket;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializer;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.network.syncher.SynchedEntityData.Builder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.players.OldUsersConverter;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.ai.attributes.AttributeMap;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.Goal.Flag;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.PickaxeItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.scores.PlayerTeam;
import net.neoforged.neoforge.common.Tags.Items;
import org.jetbrains.annotations.Nullable;

public abstract class AbstractDarkLatexEntity extends AbstractLatexWolf implements DarkLatexEntity, TamableLatexEntity {
   protected static final EntityDataAccessor<Byte> DATA_FLAGS_ID = SynchedEntityData.defineId(AbstractDarkLatexEntity.class, EntityDataSerializers.BYTE);
   protected static final EntityDataAccessor<Optional<UUID>> DATA_OWNERUUID_ID = SynchedEntityData.defineId(
      AbstractDarkLatexEntity.class, EntityDataSerializers.OPTIONAL_UUID
   );
   protected static final EntityDataAccessor<DarkLatexTargetType> DATA_TARGET_TYPE_ID = SynchedEntityData.defineId(
      AbstractDarkLatexEntity.class, (EntityDataSerializer)ChangedEntityDataSerializers.DARK_LATEX_TARGET_TYPE.get()
   );
   protected static final EntityDataAccessor<DarkLatexAttackType> DATA_ATTACK_TYPE_ID = SynchedEntityData.defineId(
      AbstractDarkLatexEntity.class, (EntityDataSerializer)ChangedEntityDataSerializers.DARK_LATEX_ATTACK_TYPE.get()
   );
   protected static final EntityDataAccessor<DarkLatexAttackCondition> DATA_ATTACK_CONDITION_ID = SynchedEntityData.defineId(
      AbstractDarkLatexEntity.class, (EntityDataSerializer)ChangedEntityDataSerializers.DARK_LATEX_ATTACK_CONDITION.get()
   );
   protected static final EntityDataAccessor<DarkLatexFavor> DATA_FAVOR_ID = SynchedEntityData.defineId(
      AbstractDarkLatexEntity.class, (EntityDataSerializer)ChangedEntityDataSerializers.DARK_LATEX_FAVOR.get()
   );
   @Nullable
   protected DarkLatexInventory inventory = null;
   @Nullable
   protected GrabEntityAbilityInstance grabEntityAbilityInstance = null;
   public static final int OWNER_HOSTILE_DURATION_TICKS = 600;

   public AbstractDarkLatexEntity(EntityType<? extends AbstractLatexWolf> p_19870_, Level p_19871_) {
      super(p_19870_, p_19871_);
   }

   @Nullable
   @Override
   protected Goal makeHurtByTargetGoal() {
      return new HurtByTargetGoal(this, new Class[]{AbstractDarkLatexEntity.class}).setAlertOthers(new Class[0]);
   }

   public GrabEntityAbilityInstance createGrabAbility() {
      return new GrabEntityAbilityInstance((AbstractAbility<?>)ChangedAbilities.GRAB_ENTITY_ABILITY.get(), IAbstractChangedEntity.forEntity(this));
   }

   public DarkLatexInventory createInventory() {
      return new DarkLatexInventory(this);
   }

   @Nullable
   public DarkLatexInventory getInventory() {
      return this.inventory;
   }

   @Nullable
   public GrabEntityAbilityInstance getGrabAbility() {
      return this.grabEntityAbilityInstance;
   }

   @Override
   public <A extends AbstractAbilityInstance> A getAbilityInstance(AbstractAbility<A> ability) {
      return (A)(this.grabEntityAbilityInstance != null && ability == this.grabEntityAbilityInstance.ability
         ? this.grabEntityAbilityInstance
         : super.getAbilityInstance(ability));
   }

   public ItemStack getItemInHand(InteractionHand hand) {
      if (this.inventory == null) {
         return super.getItemInHand(hand);
      } else {
         return hand == InteractionHand.OFF_HAND ? this.inventory.getItem(28) : this.inventory.getSelected();
      }
   }

   public ItemStack getItemBySlot(EquipmentSlot slot) {
      if (this.inventory == null) {
         return super.getItemBySlot(slot);
      } else {
         switch (slot.getType()) {
            case HAND:
               return switch (slot) {
                  case MAINHAND -> this.inventory.getSelected();
                  case OFFHAND -> this.inventory.getItem(28);
                  default -> ItemStack.EMPTY;
               };
            default:
               return super.getItemBySlot(slot);
         }
      }
   }

   protected void updateControlFlags() {
      super.updateControlFlags();
      this.goalSelector.setControlFlag(Flag.MOVE, !this.isInteractingWith(this.getOwner()));
   }

   @Override
   public void aiStep() {
      super.aiStep();
      if (this.inventory != null && !this.isInteractingWith(this.getOwner()) && !this.level().isClientSide) {
         List<Pair<EquipmentSlot, ItemStack>> list = null;
         ItemStack mainHandItem = this.getItemInHand(InteractionHand.MAIN_HAND);
         ItemStack offHandItem = this.getItemInHand(InteractionHand.OFF_HAND);
         if (mainHandItem != super.getItemBySlot(EquipmentSlot.MAINHAND)) {
            super.setItemSlot(EquipmentSlot.MAINHAND, mainHandItem);
            if (list == null) {
               list = Lists.newArrayListWithCapacity(2);
            }

            list.add(Pair.of(EquipmentSlot.MAINHAND, mainHandItem));
         }

         if (offHandItem != super.getItemBySlot(EquipmentSlot.OFFHAND)) {
            super.setItemSlot(EquipmentSlot.OFFHAND, offHandItem);
            if (list == null) {
               list = Lists.newArrayListWithCapacity(2);
            }

            list.add(Pair.of(EquipmentSlot.OFFHAND, offHandItem));
         }

         if (list != null && !list.isEmpty()) {
            ((ServerLevel)this.level()).getChunkSource().broadcast(this, new ClientboundSetEquipmentPacket(this.getId(), list));
         }
      }
   }

   public SlotAccess getSlot(int slotIndex) {
      if (this.inventory == null) {
         return super.getSlot(slotIndex);
      } else {
         return slotIndex >= 0 && slotIndex < this.inventory.items.size() ? SlotAccess.forContainer(this.inventory, slotIndex) : super.getSlot(slotIndex);
      }
   }

   @Override
   protected void registerGoals() {
      super.registerGoals();
      this.goalSelector.addGoal(1, new DarkLatexSuitOwnerGoal(this, 0.28, true));
      this.goalSelector.addGoal(2, new DarkLatexFishingGoal(this, 0.3, 24, 3));
      this.goalSelector.addGoal(2, new DarkLatexCaveHarvestGoal(this, 0.3, 24, 3));
      this.goalSelector.addGoal(3, new DarkLatexCaveTorchingGoal(this, 0.3, 16, 3));
      this.goalSelector.addGoal(6, new LatexFollowOwnerGoal<>(this, 0.35, 10.0F, 2.0F, false));
      this.targetSelector.addGoal(1, new LatexOwnerHurtByTargetGoal<AbstractDarkLatexEntity>(this));
      this.targetSelector.addGoal(2, new LatexOwnerHurtTargetGoal<AbstractDarkLatexEntity>(this));
   }

   @Override
   protected void defineSynchedData(Builder builder) {
      super.defineSynchedData(builder);
      builder.define(DATA_FLAGS_ID, (byte)0);
      builder.define(DATA_OWNERUUID_ID, Optional.empty());
      builder.define(DATA_TARGET_TYPE_ID, DarkLatexTargetType.TRANSFURABLE_ENTITIES);
      builder.define(DATA_ATTACK_TYPE_ID, DarkLatexAttackType.TRY_TRANSFUR);
      builder.define(DATA_ATTACK_CONDITION_ID, DarkLatexAttackCondition.ALWAYS);
      builder.define(DATA_FAVOR_ID, DarkLatexFavor.NONE);
   }

   public void onSyncedDataUpdated(EntityDataAccessor<?> accessor) {
      super.onSyncedDataUpdated(accessor);
      if (DATA_OWNERUUID_ID.equals(accessor)) {
         if (this.inventory == null) {
            this.inventory = this.createInventory();
         }

         if (this.grabEntityAbilityInstance == null) {
            this.grabEntityAbilityInstance = this.createGrabAbility();
         }
      }
   }

   @Override
   public void readAdditionalSaveData(CompoundTag tag) {
      super.readAdditionalSaveData(tag);
      UUID uuid;
      if (tag.hasUUID("Owner")) {
         uuid = tag.getUUID("Owner");
      } else {
         String s = tag.getString("Owner");
         uuid = OldUsersConverter.convertMobOwnerIfNecessary(this.getServer(), s);
      }

      if (tag.contains("FollowOwner")) {
         this.setFollowOwner(tag.getBoolean("FollowOwner"));
      }

      if (uuid != null) {
         try {
            this.setOwnerUUID(uuid);
            this.setTame(true);
         } catch (Throwable var4) {
            this.setTame(false);
         }
      }

      if (tag.contains("Inventory")) {
         ListTag listtag = tag.getList("Inventory", 10);
         this.inventory = this.createInventory();
         this.inventory.load(listtag, this.registryAccess());
         this.inventory.selected = tag.getInt("SelectedItemSlot");
         this.grabEntityAbilityInstance = this.createGrabAbility();
         DarkLatexTargetType.fromSerial(tag.getString("TargetType")).result().ifPresent(this::setTargetType);
         DarkLatexAttackType.fromSerial(tag.getString("AttackType")).result().ifPresent(this::setAttackType);
         DarkLatexAttackCondition.fromSerial(tag.getString("AttackCondition")).result().ifPresent(this::setAttackCondition);
         DarkLatexFavor.fromSerial(tag.getString("FavorToOwner")).result().ifPresent(this::setFavor);
      }
   }

   @Override
   public void addAdditionalSaveData(CompoundTag tag) {
      super.addAdditionalSaveData(tag);
      if (this.getOwnerUUID() != null) {
         tag.putUUID("Owner", this.getOwnerUUID());
      }

      tag.putBoolean("FollowOwner", this.isFollowingOwner());
      if (this.inventory != null) {
         tag.put("Inventory", this.inventory.save(new ListTag(), this.registryAccess()));
         tag.putInt("SelectedItemSlot", this.inventory.selected);
         tag.putString("TargetType", this.getTargetType().getSerializedName());
         tag.putString("AttackType", this.getAttackType().getSerializedName());
         tag.putString("AttackCondition", this.getAttackCondition().getSerializedName());
         tag.putString("FavorToOwner", this.getCurrentFavor().getSerializedName());
      }
   }

   @Override
   public boolean isMaskless() {
      return false;
   }

   @Override
   public LatexType getLatexType() {
      return (LatexType)ChangedLatexTypes.DARK_LATEX.get();
   }

   @Override
   protected boolean targetSelectorTest(LivingEntity livingEntity) {
      LivingEntity owner = this.getOwner();
      if (livingEntity == owner) {
         return false;
      } else {
         if (owner != null && livingEntity instanceof TamableLatexEntity tamableLatexEntity && tamableLatexEntity.getOwner() == owner) {
            return false;
         }

         Predicate<LivingEntity> superPredicate = x$0 -> super.targetSelectorTest(x$0);
         if (owner != null) {
            superPredicate = switch (this.getAttackCondition()) {
               case NEVER -> target -> false;
               case ALWAYS -> this.getTargetType().forEntity(this);
               case OWNER_IS_HOSTILE -> this.getTargetType().forEntity(this).and(target -> owner.tickCount - owner.getLastHurtMobTimestamp() < 600);
            };
         }

         if (!this.isMaskless()) {
            if (livingEntity.distanceToSqr(this) <= 1.0) {
               return superPredicate.test(livingEntity);
            }

            if (this.getLevelBrightnessAt(livingEntity.blockPosition()) >= 5) {
               return superPredicate.test(livingEntity);
            }

            Vec3 delta = livingEntity.getDeltaMovement();
            Vec3 xyMovement = delta.subtract(0.0, delta.y, 0.0);
            if (livingEntity.getPose() == Pose.CROUCHING || xyMovement.lengthSqr() < 1.0E-5F) {
               return false;
            }
         }

         return superPredicate.test(livingEntity);
      }
   }

   @Nullable
   public UUID getOwnerUUID() {
      return (UUID)((Optional)this.entityData.get(DATA_OWNERUUID_ID)).orElse(null);
   }

   public DarkLatexTargetType getTargetType() {
      return (DarkLatexTargetType)this.entityData.get(DATA_TARGET_TYPE_ID);
   }

   public DarkLatexAttackType getAttackType() {
      return (DarkLatexAttackType)this.entityData.get(DATA_ATTACK_TYPE_ID);
   }

   public DarkLatexAttackCondition getAttackCondition() {
      return (DarkLatexAttackCondition)this.entityData.get(DATA_ATTACK_CONDITION_ID);
   }

   public DarkLatexFavor getCurrentFavor() {
      DarkLatexFavor favor = (DarkLatexFavor)this.entityData.get(DATA_FAVOR_ID);
      if (!this.canDoFavor(favor)) {
         favor = DarkLatexFavor.NONE;
      }

      return favor;
   }

   public void setTargetType(DarkLatexTargetType value) {
      this.entityData.set(DATA_TARGET_TYPE_ID, value);
   }

   public void setAttackType(DarkLatexAttackType value) {
      this.entityData.set(DATA_ATTACK_TYPE_ID, value);
   }

   public void setAttackCondition(DarkLatexAttackCondition value) {
      this.entityData.set(DATA_ATTACK_CONDITION_ID, value);
   }

   public void setFavor(DarkLatexFavor value) {
      if (!this.canDoFavor(value)) {
         value = DarkLatexFavor.NONE;
      }

      this.entityData.set(DATA_FAVOR_ID, value);
      LivingEntity owner = this.getOwner();
      if (value != DarkLatexFavor.SUIT_OWNER) {
         if (owner != null && this.grabEntityAbilityInstance != null && this.grabEntityAbilityInstance.grabbedEntity == owner) {
            this.grabEntityAbilityInstance.releaseEntity(false);
            ChangedPackets.sendToPlayersTrackingEntity(this, new GrabEntityPacket(this, owner, GrabEntityPacket.GrabType.RELEASE));
            ChangedSounds.broadcastSound(this, ChangedSounds.LATEX_UNSUIT_ENTITY, 1.0F, 1.0F);
         }

         if (this.getTarget() == owner) {
            this.setTarget(null);
         }
      }
   }

   @Override
   public void copyTraitsFrom(IAbstractChangedEntity entity) {
      super.copyTraitsFrom(entity);
      if (entity.getChangedEntity() instanceof AbstractDarkLatexEntity darkLatexEntity) {
         this.setTame(darkLatexEntity.isTame());
         this.setOwnerUUID(darkLatexEntity.getOwnerUUID());
         this.setFollowOwner(darkLatexEntity.isFollowingOwner());
         this.setCustomName(darkLatexEntity.getCustomName());
         this.setUnderlyingPlayer(darkLatexEntity.getUnderlyingPlayer());
         if (darkLatexEntity.inventory != null) {
            this.inventory = this.createInventory();
            this.grabEntityAbilityInstance = this.createGrabAbility();
            ListTag items = new ListTag();
            darkLatexEntity.inventory.save(items, this.registryAccess());
            this.inventory.load(items, this.registryAccess());
            darkLatexEntity.inventory.clearContent();
         }
      }
   }

   @Override
   public boolean isPreventingPlayerRest(Player player) {
      return this.isTame() && player.getUUID().equals(this.getOwnerUUID()) ? false : super.isPreventingPlayerRest(player);
   }

   protected void spawnTamingParticles(boolean success) {
      ParticleOptions particleoptions = ParticleTypes.HEART;
      if (!success) {
         particleoptions = ParticleTypes.SMOKE;
      }

      for (int i = 0; i < 7; i++) {
         double d0 = this.random.nextGaussian() * 0.02;
         double d1 = this.random.nextGaussian() * 0.02;
         double d2 = this.random.nextGaussian() * 0.02;
         this.level().addParticle(particleoptions, this.getRandomX(1.0), this.getRandomY() + 0.5, this.getRandomZ(1.0), d0, d1, d2);
      }
   }

   protected void spawnHeartParticles() {
      this.spawnTamingParticles(true);
   }

   public void handleEntityEvent(byte event) {
      if (event == 7) {
         this.spawnTamingParticles(true);
      } else if (event == 6) {
         this.spawnTamingParticles(false);
      } else if (event == 18) {
         this.spawnHeartParticles();
      } else {
         super.handleEntityEvent(event);
      }
   }

   @Nullable
   public LivingEntity getOwner() {
      try {
         UUID uuid = this.getOwnerUUID();
         return uuid == null ? null : this.level().getPlayerByUUID(uuid);
      } catch (IllegalArgumentException var21) {
         return null;
      }
   }

   public void setOwnerUUID(@Nullable UUID uuid) {
      this.entityData.set(DATA_OWNERUUID_ID, Optional.ofNullable(uuid));
   }

   public boolean isInteractingWith(LivingEntity entity) {
      return false;
   }

   public boolean canDoFavor(DarkLatexFavor favor) {
      return true;
   }

   public void tame(Player player) {
      this.setTame(true);
      this.setFollowOwner(true);
      this.setOwnerUUID(player.getUUID());
      if (player instanceof ServerPlayer serverPlayer) {
         ((TameLatexTrigger)ChangedCriteriaTriggers.TAME_LATEX.get()).trigger(serverPlayer, this);
      }
   }

   protected InteractionResult tamedInteract(Player player, InteractionHand hand) {
      return InteractionResult.sidedSuccess(player.level().isClientSide);
   }

   protected InteractionResult mobInteract(Player player, InteractionHand hand) {
      ItemStack itemstack = player.getItemInHand(hand);
      Item item = itemstack.getItem();
      if (this.level().isClientSide) {
         boolean flag = this.isOwnedBy(player) || this.isTame();
         return flag ? InteractionResult.CONSUME : InteractionResult.PASS;
      } else if (this.isTame()) {
         if (this.isTame() && this.isTameItem(itemstack) && this.getHealth() < this.getMaxHealth()) {
            itemstack.shrink(1);
            this.heal(2.0F);
            this.level().broadcastEntityEvent(this, (byte)7);
            return InteractionResult.SUCCESS;
         } else {
            InteractionResult interactionresult = super.mobInteract(player, hand);
            return (!interactionresult.consumesAction() || this.isBaby()) && this.isOwnedBy(player) ? this.tamedInteract(player, hand) : interactionresult;
         }
      } else {
         return super.mobInteract(player, hand);
      }
   }

   @Override
   public boolean isFollowingOwner() {
      return ((Byte)this.entityData.get(DATA_FLAGS_ID) & 1) != 0;
   }

   @Override
   public void setFollowOwner(boolean value) {
      byte b0 = (Byte)this.entityData.get(DATA_FLAGS_ID);
      if (value) {
         this.entityData.set(DATA_FLAGS_ID, (byte)(b0 | 1));
      } else {
         this.entityData.set(DATA_FLAGS_ID, (byte)(b0 & -2));
      }
   }

   @Override
   public boolean wantsToAttack(LivingEntity target, LivingEntity owner) {
      if (target instanceof AbstractDarkLatexEntity) {
         return false;
      } else {
         return this.getAttackCondition() == DarkLatexAttackCondition.NEVER ? false : TamableLatexEntity.super.wantsToAttack(target, owner);
      }
   }

   public void checkDespawn() {
      if (!this.isTame()) {
         super.checkDespawn();
      }
   }

   @Override
   public boolean isTame() {
      return ((Byte)this.entityData.get(DATA_FLAGS_ID) & 4) != 0;
   }

   public void setTame(boolean tame) {
      byte b0 = (Byte)this.entityData.get(DATA_FLAGS_ID);
      if (tame) {
         this.entityData.set(DATA_FLAGS_ID, (byte)(b0 | 4));
      } else {
         this.entityData.set(DATA_FLAGS_ID, (byte)(b0 & -5));
      }

      this.reassessTameGoals();
      if (tame && this.inventory == null) {
         this.inventory = this.createInventory();
      }

      if (tame && this.grabEntityAbilityInstance == null) {
         this.grabEntityAbilityInstance = this.createGrabAbility();
      }
   }

   protected void reassessTameGoals() {
   }

   public boolean isOwnedBy(LivingEntity entity) {
      return entity == this.getOwner();
   }

   public boolean canAttack(LivingEntity entity) {
      return !this.isOwnedBy(entity) && super.canAttack(entity);
   }

   public PlayerTeam getTeam() {
      if (this.isTame()) {
         LivingEntity livingentity = this.getOwner();
         if (livingentity != null) {
            return livingentity.getTeam();
         }
      }

      return super.getTeam();
   }

   public boolean isAlliedTo(Entity entity) {
      if (this.isTame()) {
         LivingEntity livingentity = this.getOwner();
         if (entity == livingentity) {
            return true;
         }

         if (livingentity != null) {
            return livingentity.isAlliedTo(entity);
         }
      }

      return super.isAlliedTo(entity);
   }

   public void die(DamageSource source) {
      Component deathMessage = this.getCombatTracker().getDeathMessage();
      super.die(source);
      if (this.dead
         && !this.level().isClientSide
         && this.level().getGameRules().getBoolean(GameRules.RULE_SHOWDEATHMESSAGES)
         && this.getOwner() instanceof ServerPlayer) {
         this.getOwner().sendSystemMessage(deathMessage);
      }
   }

   protected void dropEquipment() {
      super.dropEquipment();
      if (this.inventory != null) {
         this.inventory.dropAll();
      }
   }

   public boolean canPickUpLoot() {
      return this.inventory != null;
   }

   public void setItemSlot(EquipmentSlot equipmentSlot, ItemStack itemStack) {
      if (this.inventory == null || equipmentSlot.isArmor()) {
         super.setItemSlot(equipmentSlot, itemStack);
      } else if (equipmentSlot == EquipmentSlot.MAINHAND) {
         this.inventory.setItem(this.inventory.selected, itemStack);
      } else {
         this.inventory.setItem(28, itemStack);
      }
   }

   protected void pickUpItem(ItemEntity itemEntity) {
      if (this.inventory == null) {
         super.pickUpItem(itemEntity);
      } else {
         ItemStack itemStack = itemEntity.getItem();
         ItemStack copy = itemStack.copy();
         EquipmentSlot equipmentSlot = this.getEquipmentSlotForItem(itemStack);
         if (equipmentSlot != null && equipmentSlot.isArmor()) {
            ItemStack currentArmor = this.getItemBySlot(equipmentSlot);
            if (this.canReplaceCurrentItem(itemStack, currentArmor)) {
               this.setItemSlot(equipmentSlot, itemStack.split(1));
               this.inventory.placeItemBackInInventory(currentArmor);
               int delta = copy.getCount() - itemStack.getCount();
               copy.setCount(delta);
               this.take(itemEntity, delta);
               if (itemStack.isEmpty()) {
                  itemEntity.discard();
                  itemStack.setCount(delta);
               }

               this.onItemPickup(itemEntity);
               return;
            }
         }

         if (this.inventory.add(itemStack)) {
            int tookAmount = copy.getCount() - itemStack.getCount();
            copy.setCount(tookAmount);
            this.take(itemEntity, tookAmount);
            if (itemStack.isEmpty()) {
               itemEntity.discard();
               itemStack.setCount(tookAmount);
            }

            this.onItemPickup(itemEntity);
         }
      }
   }

   protected boolean isTameItem(ItemStack stack) {
      return stack.is((Item)ChangedItems.ORANGE.get());
   }

   @Override
   public void onDamagedBy(LivingEntity source) {
      super.onDamagedBy(source);
      if (source instanceof Player player && player.isCreative()) {
         return;
      }

      if (this.getAttackCondition() != DarkLatexAttackCondition.NEVER) {
         double d0 = this.getAttributeValue(Attributes.FOLLOW_RANGE);
         AABB aabb = AABB.unitCubeFromLowerCorner(this.position()).inflate(d0, 10.0, d0);
         this.level().getEntitiesOfClass(AbstractDarkLatexEntity.class, aabb, EntitySelector.NO_SPECTATORS).forEach(nearby -> {
            if (nearby.getTarget() == null && !nearby.isAlliedTo(source)) {
               nearby.setTarget(source);
            }
         });
      }
   }

   @Override
   protected void setAttributes(AttributeMap attributes) {
      super.setAttributes(attributes);
      attributes.getInstance(Attributes.FOLLOW_RANGE).setBaseValue(25.0);
   }

   @Override
   public boolean tryTransfurTarget(Entity entity) {
      if (entity instanceof LivingEntity livingEntity && this.getUnderlyingPlayer() == null && !this.getAttackType().test(this, livingEntity)) {
         return false;
      }

      return super.tryTransfurTarget(entity);
   }

   @Override
   public void tick() {
      super.tick();
      if (!this.level().isClientSide) {
         this.updateHeldItemChoice();
         this.updateOffhandItemChoice();
      }

      if (this.grabEntityAbilityInstance != null) {
         this.grabEntityAbilityInstance.tickIdle();
         if (this.grabEntityAbilityInstance.grabbedEntity == this.getOwner() && this.grabEntityAbilityInstance.grabbedEntity != null) {
            this.grabEntityAbilityInstance.grabbedHasControl = true;
            this.grabEntityAbilityInstance.suited = true;
         }
      }
   }

   protected int findSlotForTransfur() {
      return this.inventory == null ? -1 : this.inventory.getFreeSlot();
   }

   protected int findSlotForCombat() {
      if (this.inventory == null) {
         return -1;
      } else {
         double bestScore = 0.0;
         int bestSlot = this.inventory.selected;

         for (int i = 0; i < this.inventory.getContainerSize(); i++) {
            ItemStack itemStack = this.inventory.getItem(i);
            if (!itemStack.isEmpty()) {
               double[] score = new double[]{0.0};
               itemStack.forEachModifier(EquipmentSlot.MAINHAND, (attribute, modifier) -> {
                  if (attribute.equals(Attributes.ATTACK_DAMAGE) || attribute.equals(Attributes.ATTACK_SPEED)) {
                     score[0] += modifier.amount();
                  }
               });
               if (score[0] > bestScore) {
                  bestScore = score[0];
                  bestSlot = i;
               }
            }
         }

         return bestSlot;
      }
   }

   protected int findSlotForFishingRod() {
      if (this.inventory == null) {
         return -1;
      } else {
         for (int i = 0; i < this.inventory.getContainerSize(); i++) {
            ItemStack slot = this.inventory.getItem(i);
            if (!slot.isEmpty() && slot.is(Items.TOOLS_FISHING_ROD)) {
               return i;
            }
         }

         return this.inventory.selected;
      }
   }

   protected int findSlotForPickaxe() {
      if (this.inventory == null) {
         return -1;
      } else {
         Tier bestTier = null;
         int bestSlot = this.inventory.selected;

         for (int i = 0; i < this.inventory.getContainerSize(); i++) {
            ItemStack slot = this.inventory.getItem(i);
            if (!slot.isEmpty()) {
               Item var6 = slot.getItem();
               if (var6 instanceof PickaxeItem) {
                  PickaxeItem pickaxeItem = (PickaxeItem)var6;
                  if (bestTier == null || pickaxeItem.getTier().getSpeed() > bestTier.getSpeed()) {
                     bestTier = pickaxeItem.getTier();
                     bestSlot = i;
                  }
               }
            }
         }

         return bestSlot;
      }
   }

   protected int findSlotForNonCombat() {
      if (this.inventory == null) {
         return -1;
      } else if (this.getCurrentFavor() == DarkLatexFavor.FISHING) {
         return this.findSlotForFishingRod();
      } else if (this.getCurrentFavor() == DarkLatexFavor.CAVING) {
         return this.findSlotForPickaxe();
      } else {
         for (int i = 0; i < this.inventory.getContainerSize(); i++) {
            ItemStack slot = this.inventory.getItem(i);
            if (slot.isEmpty() && this.getCurrentFavor() == DarkLatexFavor.SUIT_OWNER) {
               return i;
            }
         }

         return this.inventory.selected;
      }
   }

   public void updateHeldItemChoice() {
      if (this.inventory != null && !this.isInteractingWith(this.getOwner())) {
         LivingEntity target = this.getTarget();
         boolean inCombat = target != null && target != this.getOwner();
         boolean wantTransfur = inCombat && this.getAttackType().test(this, target);
         if (inCombat) {
            if (wantTransfur) {
               this.inventory.selected = this.findSlotForTransfur();
            }

            if (!wantTransfur || this.inventory.selected == -1) {
               this.inventory.selected = this.findSlotForCombat();
            }
         } else {
            if (this.getAttackCondition() == DarkLatexAttackCondition.ALWAYS && this.getCurrentFavor() == DarkLatexFavor.NONE) {
               this.inventory.selected = this.findSlotForCombat();
            }

            if (this.getAttackCondition() != DarkLatexAttackCondition.ALWAYS || this.inventory.selected == -1 || this.getCurrentFavor() != DarkLatexFavor.NONE) {
               this.inventory.selected = this.findSlotForNonCombat();
            }
         }

         if (this.inventory.selected == -1) {
            this.inventory.selected = this.findSlotForNonCombat();
         }

         if (this.inventory.selected == -1) {
            this.inventory.selected = 0;
         }
      }
   }

   protected void swapSlotWithOffhand(int swapWith) {
      if (this.inventory != null) {
         ItemStack slot = this.inventory.getItem(swapWith);
         this.inventory.setItem(swapWith, this.inventory.getItem(28));
         this.inventory.setItem(28, slot);
      }
   }

   public void updateOffhandItemChoice() {
      if (this.inventory != null && !this.isInteractingWith(this.getOwner())) {
         for (int slotIndex = 0; slotIndex < this.inventory.getContainerSize(); slotIndex++) {
            if (slotIndex != 28) {
               ItemStack slot = this.inventory.getItem(slotIndex);
               if (!slot.isEmpty()) {
                  if (slot.is(net.minecraft.world.item.Items.TORCH) && this.getCurrentFavor() == DarkLatexFavor.CAVING) {
                     this.swapSlotWithOffhand(slotIndex);
                     return;
                  }

                  if (slot.is(Items.TOOLS_SHIELD) && this.getCurrentFavor() != DarkLatexFavor.CAVING) {
                     this.swapSlotWithOffhand(slotIndex);
                     return;
                  }
               }
            }
         }
      }
   }
}

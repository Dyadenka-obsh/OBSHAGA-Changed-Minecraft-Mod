package net.ltxprogrammer.changed.mixin.entity;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Map.Entry;
import javax.annotation.Nullable;
import net.ltxprogrammer.changed.Changed;
import net.ltxprogrammer.changed.ability.AbstractAbility;
import net.ltxprogrammer.changed.ability.GrabEntityAbility;
import net.ltxprogrammer.changed.ability.GrabEntityAbilityInstance;
import net.ltxprogrammer.changed.block.StasisChamber;
import net.ltxprogrammer.changed.block.ThreeXThreeSection;
import net.ltxprogrammer.changed.block.WearableBlock;
import net.ltxprogrammer.changed.block.WhiteLatexTransportInterface;
import net.ltxprogrammer.changed.block.entity.StasisChamberBlockEntity;
import net.ltxprogrammer.changed.data.AccessorySlotContext;
import net.ltxprogrammer.changed.data.AccessorySlotType;
import net.ltxprogrammer.changed.data.AccessorySlots;
import net.ltxprogrammer.changed.entity.AccessoryEntities;
import net.ltxprogrammer.changed.entity.ChangedEntity;
import net.ltxprogrammer.changed.entity.LivingEntityDataExtension;
import net.ltxprogrammer.changed.entity.PathFinderMobDataExtension;
import net.ltxprogrammer.changed.entity.PlayerDataExtension;
import net.ltxprogrammer.changed.entity.PlayerMoverInstance;
import net.ltxprogrammer.changed.entity.SeatEntity;
import net.ltxprogrammer.changed.entity.ai.EntityAssimilationBehavior;
import net.ltxprogrammer.changed.entity.latex.SpreadingLatexType;
import net.ltxprogrammer.changed.entity.variant.TransfurVariantInstance;
import net.ltxprogrammer.changed.fluid.AbstractLatexFluid;
import net.ltxprogrammer.changed.fluid.Gas;
import net.ltxprogrammer.changed.fluid.TransfurGas;
import net.ltxprogrammer.changed.init.ChangedAbilities;
import net.ltxprogrammer.changed.init.ChangedAttributes;
import net.ltxprogrammer.changed.init.ChangedBlockEntities;
import net.ltxprogrammer.changed.init.ChangedBlocks;
import net.ltxprogrammer.changed.init.ChangedRegistry;
import net.ltxprogrammer.changed.init.ChangedTags;
import net.ltxprogrammer.changed.item.AccessoryItem;
import net.ltxprogrammer.changed.item.ExtendedItemProperties;
import net.ltxprogrammer.changed.item.SpecializedAnimations;
import net.ltxprogrammer.changed.network.packet.AccessorySyncPacket;
import net.ltxprogrammer.changed.process.ProcessTransfur;
import net.ltxprogrammer.changed.util.EntityUtil;
import net.ltxprogrammer.changed.world.LatexCoverState;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeMap;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.control.MoveControl;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForgeMod;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.network.PacketDistributor;
import org.apache.commons.lang3.mutable.MutableFloat;
import org.apache.commons.lang3.mutable.MutableInt;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({LivingEntity.class})
public abstract class LivingEntityMixin extends Entity implements LivingEntityDataExtension {
   @Unique
   public int controlDisabledFor = 0;
   @Unique
   public int controlInvertedFor = 0;
   @Unique
   @Nullable
   public LivingEntity grabbedBy = null;
   @Unique
   public AccessorySlots accessorySlots = (AccessorySlots)Util.make(
      new AccessorySlots((LivingEntity)(Object)this),
      slots -> slots.initialize(
            AccessoryEntities.INSTANCE.canEntityTypeUseSlot(AccessoryEntities.getApparentEntityType(slots.owner)),
            AccessorySlots.defaultInvalidHandler(slots.owner)
         )
   );
   @Unique
   @Nullable
   private Gas eyeInGas = null;
   @Shadow
   protected boolean jumping;

   public LivingEntityMixin(EntityType<?> p_19870_, Level p_19871_) {
      super(p_19870_, p_19871_);
   }

   @Override
   public int getNoControlTicks() {
      return this.controlDisabledFor;
   }

   @Override
   public void setNoControlTicks(int ticks) {
      this.controlDisabledFor = ticks;
   }

   @Override
   public int getInvertControlTicks() {
      return this.controlInvertedFor;
   }

   @Override
   public void setInvertControlTicks(int ticks) {
      this.controlInvertedFor = ticks;
   }

   @Nullable
   @Override
   public LivingEntity getGrabbedBy() {
      return this.grabbedBy;
   }

   @Override
   public void setGrabbedBy(@Nullable LivingEntity grabbedBy) {
      this.grabbedBy = grabbedBy;
   }

   @Override
   public Optional<AccessorySlots> getAccessorySlots() {
      return Optional.of(this.accessorySlots);
   }

   @Inject(
      method = {"updateFallFlying"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void updateFallFlying(CallbackInfo callback) {
      if (!this.level().isClientSide) {
         ProcessTransfur.ifPlayerTransfurred(EntityUtil.playerOrNull((LivingEntity)(Object)this), (player, variant) -> {
            if (variant.canElytraGlide()) {
               this.setSharedFlag(7, player.isFallFlying() && !player.onGround() && !player.isPassenger() && !player.hasEffect(MobEffects.LEVITATION));
               callback.cancel();
            }
         });
      }
   }

   @Inject(
      method = {"onClimbable"},
      at = {@At("HEAD")},
      cancellable = true
   )
   public void onClimbable(CallbackInfoReturnable<Boolean> callback) {
      ProcessTransfur.ifPlayerTransfurred(EntityUtil.playerOrNull((LivingEntity)(Object)this), variant -> {
         if (variant.getParent().canClimb && this.horizontalCollision) {
            callback.setReturnValue(true);
         }
      });
   }

   @WrapMethod(
      method = {"getJumpPower"}
   )
   public float getJumpPower(Operation<Float> original) {
      AttributeMap attributes = this.getAttributes();
      return attributes.hasAttribute(ChangedAttributes.JUMP_STRENGTH)
         ? (Float)original.call(new Object[0]) * (float)attributes.getValue(ChangedAttributes.JUMP_STRENGTH)
         : (Float)original.call(new Object[0]);
   }

   @Inject(
      method = {"hasEffect"},
      at = {@At("HEAD")},
      cancellable = true
   )
   public void hasEffect(net.minecraft.core.Holder<MobEffect> effect, CallbackInfoReturnable<Boolean> callback) {
      ProcessTransfur.ifPlayerTransfurred(EntityUtil.playerOrNull((LivingEntity)(Object)this), (player, variant) -> {
         if (variant.visionType.test(effect)) {
            callback.setReturnValue(true);
         }

         if (variant.miningStrength.test(effect)) {
            callback.setReturnValue(true);
         }

         if (effect.is(MobEffects.NIGHT_VISION) && WhiteLatexTransportInterface.isEntityInWhiteLatex(player)) {
            callback.setReturnValue(true);
         }

         if (variant.breatheMode.canBreatheWater() && effect.is(MobEffects.CONDUIT_POWER) && this.isEyeInFluidType((FluidType)NeoForgeMod.WATER_TYPE.value())) {
            callback.setReturnValue(true);
         }
      });
   }

   @Inject(
      method = {"getEffect"},
      at = {@At("HEAD")},
      cancellable = true
   )
   public void getEffect(net.minecraft.core.Holder<MobEffect> effect, CallbackInfoReturnable<MobEffectInstance> callback) {
      ProcessTransfur.ifPlayerTransfurred(EntityUtil.playerOrNull((LivingEntity)(Object)this), (player, variant) -> {
         if (variant.visionType.test(effect)) {
            callback.setReturnValue(new MobEffectInstance(effect, 300, 1, false, false));
         }

         if (variant.miningStrength.test(effect)) {
            callback.setReturnValue(new MobEffectInstance(effect, 300, 1, false, false));
         }

         if (effect.is(MobEffects.NIGHT_VISION) && WhiteLatexTransportInterface.isEntityInWhiteLatex(player)) {
            callback.setReturnValue(new MobEffectInstance(MobEffects.NIGHT_VISION, 300, 1, false, false));
         }

         if (variant.breatheMode.canBreatheWater() && effect.is(MobEffects.CONDUIT_POWER) && this.isEyeInFluidType((FluidType)NeoForgeMod.WATER_TYPE.value())) {
            callback.setReturnValue(new MobEffectInstance(MobEffects.CONDUIT_POWER, 300, 1, false, false));
         }
      });
   }

   @Inject(
      method = {"getEquipmentSlotForItem"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void getEquipmentSlotForItem(ItemStack stack, CallbackInfoReturnable<EquipmentSlot> callback) {
      if (stack.getItem() instanceof BlockItem blockItem && blockItem.getBlock() instanceof WearableBlock wearableBlock) {
         callback.setReturnValue(wearableBlock.getEquipmentSlot());
      }
   }

   @WrapMethod(
      method = {"isVisuallySwimming"}
   )
   private boolean isVariantVisuallySwimming(Operation<Boolean> original) {
      return ProcessTransfur.getPlayerTransfurVariantSafe(EntityUtil.playerOrNull((LivingEntity)(Object)this))
         .map(TransfurVariantInstance::getChangedEntity)
         .map(ChangedEntity::isVisuallySwimming)
         .orElseGet(() -> (Boolean)original.call(new Object[0]));
   }

   @Inject(
      method = {"triggerItemUseEffects"},
      at = {@At("HEAD")},
      cancellable = true
   )
   protected void triggerItemUseEffects(ItemStack itemStack, int particleCount, CallbackInfo callbackInfo) {
      if (!itemStack.isEmpty()
         && itemStack.getItem() instanceof SpecializedAnimations specialized
         && specialized.triggerItemUseEffects((LivingEntity)(Object)this, itemStack, particleCount)) {
         callbackInfo.cancel();
      }
   }

   @Unique
   private Map<AccessorySlotType, ItemStack> collectAccessoryChanges() {
      Map<AccessorySlotType, ItemStack> map = null;

      for (AccessorySlotType slotType : ChangedRegistry.ACCESSORY_SLOTS.get()) {
         ItemStack lastStack = this.accessorySlots.getLastItem(slotType);
         ItemStack newStack = this.accessorySlots.getItem(slotType).orElse(ItemStack.EMPTY);
         if (lastStack.getItem() != newStack.getItem() && this.tickCount > 5) {
            if (lastStack.getItem() instanceof AccessoryItem accessoryItem) {
               accessoryItem.accessoryRemoved(new AccessorySlotContext((LivingEntity)(Object)this, slotType, lastStack));
            }

            if (newStack.getItem() instanceof AccessoryItem accessoryItem) {
               accessoryItem.accessoryEquipped(new AccessorySlotContext((LivingEntity)(Object)this, slotType, newStack));
            }
         }

         if (!ItemStack.matches(newStack, lastStack)) {
            if (map == null) {
               map = new HashMap<>();
            }

            map.put(slotType, newStack);
            if (!lastStack.isEmpty()) {
               lastStack.forEachModifier(slotType.getEquivalentSlot(), (attr, mod) -> {
                  AttributeInstance inst = this.getAttributes().getInstance(attr);
                  if (inst != null) {
                     inst.removeModifier(mod);
                  }
               });
            }

            if (!newStack.isEmpty()) {
               newStack.forEachModifier(slotType.getEquivalentSlot(), (attr, mod) -> {
                  AttributeInstance inst = this.getAttributes().getInstance(attr);
                  if (inst != null && !inst.hasModifier(mod.id())) {
                     inst.addTransientModifier(mod);
                  }
               });
            }
         }
      }

      return map;
   }

   @Unique
   private void handleAccessoryChanges(Map<AccessorySlotType, ItemStack> map) {
      map.forEach((slotType, stack) -> this.accessorySlots.setLastItem(slotType, stack.copy()));
      net.neoforged.neoforge.network.PacketDistributor.sendToPlayersTrackingEntityAndSelf((LivingEntity)(Object)this, new AccessorySyncPacket(this.getId(), map));
   }

   @Inject(
      method = {"detectEquipmentUpdates"},
      at = {@At("RETURN")}
   )
   private void detectAccessoryUpdates(CallbackInfo ci) {
      Map<AccessorySlotType, ItemStack> map = this.collectAccessoryChanges();
      if (map != null && !map.isEmpty()) {
         this.handleAccessoryChanges(map);
      }
   }

   @Unique
   private void checkForGas() {
      this.eyeInGas = null;
      double yCheck = this.getEyeY() - 0.11111111;
      BlockPos blockpos = EntityUtil.getBlock(this.getX(), yCheck, this.getZ());
      FluidState fluidstate = this.level().getFluidState(blockpos);
      double yFluid = (double)((float)blockpos.getY() + fluidstate.getHeight(this.level(), blockpos));
      if (yFluid > yCheck && fluidstate.getType() instanceof Gas transfurGas) {
         this.eyeInGas = transfurGas;
      }

      BlockState blockstate = this.level().getBlockState(blockpos);
      if (blockstate.is(ChangedBlocks.STASIS_CHAMBER.get())) {
         this.level()
            .getBlockEntity(
               blockstate.getValue(StasisChamber.SECTION)
                  .getRelative(blockpos, blockstate.getValue(HorizontalDirectionalBlock.FACING), ThreeXThreeSection.CENTER),
               ChangedBlockEntities.STASIS_CHAMBER.get()
            )
            .filter(chamber -> (double)chamber.getFluidYHeight() > yCheck)
            .flatMap(StasisChamberBlockEntity::getFluidType)
            .ifPresent(fluid -> {
               this.forgeFluidTypeOnEyes = fluid.getFluidType();
               if (fluid instanceof Gas gas) {
                  this.eyeInGas = gas;
               }
            });
      }
   }

   @WrapOperation(
      method = {"getDamageAfterMagicAbsorb"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/world/item/enchantment/EnchantmentHelper;getDamageProtection(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/damagesource/DamageSource;)F"
      )}
   )
   public float andAccessorySlots(
      ServerLevel level, LivingEntity entity, DamageSource damageSource, Operation<Float> original
   ) {
      MutableFloat total = new MutableFloat((Float)original.call(new Object[]{level, entity, damageSource}));
      this.accessorySlots.forEachSlot((slot, itemStack) -> {
         if (!itemStack.isEmpty() && itemStack.getItem() instanceof AccessoryItem accessoryItem) {
            ItemEnchantments enchantments = EnchantmentHelper.getEnchantmentsForCrafting(itemStack);

            for (Object2IntMap.Entry<Holder<Enchantment>> entry : enchantments.entrySet()) {
               if (accessoryItem.isConsideredByEnchantment(new AccessorySlotContext<>((LivingEntity)(Object)this, slot, itemStack), entry.getKey())) {
                  entry.getKey().value().modifyDamageProtection(level, entry.getIntValue(), itemStack, (LivingEntity)(Object)this, damageSource, total);
               }
            }
         }
      });
      return total.floatValue();
   }

   @Override
   public <T extends Gas> Optional<T> isEyeInGas(Class<T> clazz) {
      return Optional.ofNullable(this.eyeInGas).flatMap(gas -> clazz.isAssignableFrom(gas.getClass()) ? Optional.of((T)gas) : Optional.empty());
   }

   @Override
   public void do_hurtCurrentlyUsedShield(float blocked) {
      this.hurtCurrentlyUsedShield(blocked);
   }

   @Override
   public void do_blockUsingShield(LivingEntity attacker) {
      this.blockUsingShield(attacker);
   }

   @Inject(
      method = {"tick"},
      at = {@At("HEAD")}
   )
   public void tick(CallbackInfo callback) {
      if (this.controlDisabledFor > 0) {
         if ((Object)this instanceof Mob mob) {
            MoveControl move = mob.getMoveControl();
            move.setWantedPosition(move.getWantedX(), move.getWantedY(), move.getWantedZ(), move.getSpeedModifier());
         }

         this.controlDisabledFor--;
      }

      if (this.controlInvertedFor > 0) {
         if ((Object)this instanceof Mob mob) {
            MoveControl move = mob.getMoveControl();
            move.setWantedPosition(move.getWantedX(), move.getWantedY(), move.getWantedZ(), move.getSpeedModifier());
         }

         this.controlInvertedFor--;
      }

      if (this.grabbedBy != null) {
         if (this.grabbedBy.isDeadOrDying() || this.grabbedBy.isRemoved()) {
            this.grabbedBy = null;
         }

         if (this.grabbedBy instanceof Player player && player.isSpectator()) {
            this.grabbedBy = null;
         }
      }

      this.checkForGas();
      AccessorySlots.getForEntity((LivingEntity)(Object)this).ifPresent(AccessorySlots::tick);
   }

   @WrapMethod(
      method = {"canStandOnFluid"}
   )
   public boolean canStandOnFluid(FluidState state, Operation<Boolean> original) {
      return state.getType() instanceof AbstractLatexFluid latexFluid && latexFluid.canEntityStandOn((LivingEntity)(Object)this)
         || (Boolean)original.call(new Object[]{state});
   }

   @WrapMethod(
      method = {"breakItem"}
   )
   public void useDifferentBreakSound(ItemStack itemStack, Operation<Void> original) {
      if (itemStack.getItem() instanceof ExtendedItemProperties extended && !itemStack.isEmpty()) {
         if (!this.isSilent()) {
            this.level()
               .playLocalSound(
                  this.getX(),
                  this.getY(),
                  this.getZ(),
                  extended.getBreakSound(itemStack),
                  this.getSoundSource(),
                  0.8F,
                  0.8F + this.level().random.nextFloat() * 0.4F,
                  false
               );
         }

         this.spawnItemParticles(itemStack, 5);
         return;
      }

      original.call(new Object[]{itemStack});
   }

   @Shadow
   public abstract boolean canStandOnFluid(FluidState var1);

   @Shadow
   public abstract boolean hasEffect(net.minecraft.core.Holder<MobEffect> var1);

   @Shadow
   public abstract AttributeInstance getAttribute(net.minecraft.core.Holder<Attribute> var1);

   @Shadow
   protected abstract boolean isAffectedByFluids();

   @Shadow
   public abstract Vec3 getFluidFallingAdjustedMovement(double var1, boolean var3, Vec3 var4);

   @Shadow
   public abstract ItemStack getItemBySlot(EquipmentSlot var1);

   @Shadow
   protected abstract void spawnItemParticles(ItemStack var1, int var2);

   @Shadow
   protected abstract void hurtCurrentlyUsedShield(float var1);

   @Shadow
   protected abstract void blockUsingShield(LivingEntity var1);

   @Shadow
   public abstract AttributeMap getAttributes();

   @Unique
   private boolean isInLatex() {
      return !this.firstTick && this.fluidHeight.getDouble(ChangedTags.Fluids.LATEX) > 0.0;
   }

   @Inject(
      method = {"travel"},
      at = {@At("HEAD")}
   )
   public void travel(Vec3 direction, CallbackInfo callback) {
      if (this.isEffectiveAi() || this.isControlledByLocalInstance()) {
         double d0 = ((LivingEntity)(Object)this).getGravity();
         boolean flag = this.getDeltaMovement().y <= 0.0;
         if (flag && ((LivingEntity)(Object)this).hasEffect(MobEffects.SLOW_FALLING)) {
            this.resetFallDistance();
         }
         FluidState fluidstate = this.level().getFluidState(this.blockPosition());
         if (this.isInLatex() && this.isAffectedByFluids() && !this.canStandOnFluid(fluidstate)) {
            double d8 = this.getY();
            this.moveRelative(0.02F, direction);
            this.move(MoverType.SELF, this.getDeltaMovement());
            if (this.getFluidHeight(ChangedTags.Fluids.LATEX) <= this.getFluidJumpThreshold()) {
               this.setDeltaMovement(this.getDeltaMovement().multiply(0.5, 0.8F, 0.5));
               Vec3 vec33 = this.getFluidFallingAdjustedMovement(d0, flag, this.getDeltaMovement());
               this.setDeltaMovement(vec33);
            } else {
               this.setDeltaMovement(this.getDeltaMovement().scale(0.5));
            }

            if (!this.isNoGravity()) {
               this.setDeltaMovement(this.getDeltaMovement().add(0.0, -d0 / 4.0, 0.0));
            }

            Vec3 vec34 = this.getDeltaMovement();
            if (this.horizontalCollision && this.isFree(vec34.x, vec34.y + 0.6F - this.getY() + d8, vec34.z)) {
               this.setDeltaMovement(vec34.x, 0.3F, vec34.z);
            }
         }
      }
   }

   @WrapOperation(
      method = {"travel"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/world/level/block/state/BlockState;getFriction(Lnet/minecraft/world/level/LevelReader;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/entity/Entity;)F",
         remap = false
      )}
   )
   public float getFrictionForEntity(BlockState instance, LevelReader levelReader, BlockPos pos, Entity entity, Operation<Float> original) {
      return EntityUtil.getFrictionOnBlock(instance, instance.getFriction(levelReader, pos, entity), levelReader, pos, entity);
   }

   @Inject(
      method = {"push"},
      at = {@At("HEAD")},
      cancellable = true
   )
   public void pushEntityIfNotGrabbed(Entity entity, CallbackInfo callback) {
      GrabEntityAbilityInstance ability = AbstractAbility.getAbilityInstance(
         (LivingEntity)(Object)this, (AbstractAbility<GrabEntityAbilityInstance>)ChangedAbilities.GRAB_ENTITY_ABILITY.get()
      );
      if (ability != null && ability.grabbedEntity == entity) {
         callback.cancel();
      } else if (this.grabbedBy == entity) {
         callback.cancel();
      }
   }

   @Inject(
      method = {"isBlocking"},
      at = {@At("RETURN")},
      cancellable = true
   )
   public void isControllerBlocking(CallbackInfoReturnable<Boolean> cir) {
      if (!(Boolean)cir.getReturnValue()) {
         LivingEntity controlling = GrabEntityAbility.getControllingEntity((LivingEntity)(Object)this);
         if (controlling != (LivingEntity)(Object)this) {
            cir.setReturnValue(controlling.isBlocking());
         }
      }
   }

   @Inject(
      method = {"increaseAirSupply"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void maybeAddAir(int current, CallbackInfoReturnable<Integer> cir) {
      TransfurGas.validEntityInGas((LivingEntity)(Object)this).ifPresent(gas -> cir.setReturnValue(current));
   }

   @Inject(
      method = {"checkBedExists"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void bedExistsOrIsStabilized(CallbackInfoReturnable<Boolean> cir) {
      if (StasisChamber.isEntityStabilized((LivingEntity)(Object)this)) {
         cir.setReturnValue(true);
      }
   }

   @Inject(
      method = {"isSleeping"},
      at = {@At("HEAD")},
      cancellable = true
   )
   public void isSleepingOrStabilized(CallbackInfoReturnable<Boolean> cir) {
      if (StasisChamber.isEntityStabilized((LivingEntity)(Object)this)) {
         cir.setReturnValue(true);
      }
   }

   @Inject(
      method = {"stopSleeping"},
      at = {@At("HEAD")},
      cancellable = true
   )
   public void unlessIsStabilizedAndMultiplayer(CallbackInfo ci) {
      if ((LivingEntity)(Object)this instanceof Player
         && this.level() instanceof ServerLevel serverLevel
         && serverLevel.players().stream().filter(player -> !player.isSpectator()).count() == 1L) {
         if (this.getVehicle() instanceof SeatEntity seatEntity) {
            this.level()
               .getBlockEntity(seatEntity.getAttachedBlockPos(), ChangedBlockEntities.STASIS_CHAMBER.get())
               .ifPresent(StasisChamberBlockEntity::trimSchedule);
         }
      } else {
         if (StasisChamber.isEntityStabilized((LivingEntity)(Object)this)) {
            ci.cancel();
         }
      }
   }

   @Inject(
      method = {"getBedOrientation"},
      at = {@At("HEAD")},
      cancellable = true
   )
   public void getStasisChamberOrientation(CallbackInfoReturnable<Direction> cir) {
      if (this.getVehicle() instanceof SeatEntity seatEntity) {
         seatEntity.getAttachedBlockState()
            .map(state -> state.getBedDirection(this.level(), seatEntity.getAttachedBlockPos()))
            .ifPresent(cir::setReturnValue);
      }
   }

   @Inject(
      method = {"addAdditionalSaveData"},
      at = {@At("RETURN")}
   )
   public void addExtendedData(CompoundTag tag, CallbackInfo ci) {
      tag.put("ChangedAccessorySlots", this.accessorySlots.save());
      if (this instanceof PathFinderMobDataExtension ext && ext.isLatexAssimilated() && (Boolean)Changed.config.server.doMobAssimilation.get()) {
         tag.putBoolean("ChangedIsAssimilated", true);
      }
   }

   @Inject(
      method = {"readAdditionalSaveData"},
      at = {@At("RETURN")}
   )
   public void readExtendedData(CompoundTag tag, CallbackInfo ci) {
      if (tag.contains("ChangedAccessorySlots")) {
         this.accessorySlots.load(tag.getCompound("ChangedAccessorySlots"));
      }

      LivingEntity behavior = (LivingEntity)(Object)this;
      if (behavior instanceof PathfinderMob pathfinder
         && pathfinder instanceof PathFinderMobDataExtension ext
         && tag.contains("ChangedIsAssimilated")
         && tag.getBoolean("ChangedIsAssimilated")
         && !ext.isLatexAssimilated()
         && ProcessTransfur.getEntityAssimilationBehavior(pathfinder) instanceof EntityAssimilationBehavior.InjectEntityWithTransfurGoals behaviorx
         && (Boolean)Changed.config.server.doMobAssimilation.get()) {
         behaviorx.assimilate(pathfinder);
      }
   }

   @Inject(
      method = {"dropEquipment"},
      at = {@At("RETURN")}
   )
   public void dropAccessories(CallbackInfo ci) {
      if (!this.level().getGameRules().getBoolean(GameRules.RULE_KEEPINVENTORY)) {
         for (int i = 0; i < this.accessorySlots.getContainerSize(); i++) {
            ItemStack itemstack = this.accessorySlots.getItem(i);
            if (!itemstack.isEmpty() && EnchantmentHelper.has(itemstack, net.minecraft.world.item.enchantment.EnchantmentEffectComponents.PREVENT_EQUIPMENT_DROP)) {
               this.accessorySlots.removeItemNoUpdate(i);
            }
         }

         this.accessorySlots.dropAll(AccessorySlots.dropItemHandler((LivingEntity)(Object)this));
      }
   }

   @WrapOperation(
      method = {"playBlockFallSound"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/world/level/block/state/BlockState;getSoundType(Lnet/minecraft/world/level/LevelReader;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/entity/Entity;)Lnet/minecraft/world/level/block/SoundType;",
         remap = false
      )}
   )
   public SoundType extendedSoundEvent(BlockState instance, LevelReader reader, BlockPos blockPos, Entity entity, Operation<SoundType> original) {
      LatexCoverState coverState = LatexCoverState.getAt(reader, blockPos.above());
      if (coverState.isAir()) {
         return (SoundType)original.call(new Object[]{instance, reader, blockPos, entity});
      } else if (coverState.getProperties().contains(SpreadingLatexType.DOWN) && !(Boolean)coverState.getValue(SpreadingLatexType.DOWN)) {
         return (SoundType)original.call(new Object[]{instance, reader, blockPos, entity});
      } else {
         SoundType coveredSound = coverState.getSoundType(reader, blockPos.above(), entity);
         return coveredSound != null ? coveredSound : (SoundType)original.call(new Object[]{instance, reader, blockPos, entity});
      }
   }

   // TODO(stage-8): port getDamageProtection(ServerLevel, LivingEntity, DamageSource) for accessory slots in 1.21.1
   /*
   @WrapOperation(
      method = {"getDamageAfterMagicAbsorb"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/world/item/enchantment/EnchantmentHelper;getDamageProtection(Ljava/lang/Iterable;Lnet/minecraft/world/damagesource/DamageSource;)I"
      )}
   )
   public int andAccessorySlots(Iterable<ItemStack> armorSlots, DamageSource damageSource, Operation<Integer> original) {
      ...
   }
   */

   // TODO(stage-8): getEyeHeight(Pose, EntityDimensions) moved into EntityDimensions.withEyeHeight() in 1.21.1
   /*
   @WrapMethod(
      method = {"getEyeHeight(Lnet/minecraft/world/entity/Pose;Lnet/minecraft/world/entity/EntityDimensions;)F"}
   )
   protected float getEyeHeight(Pose pose, EntityDimensions dimensions, Operation<Float> original) {
      ...
   }
   */

   // TODO(stage-8): canEnterPose removed in 1.21.1; port to Player.canPlayerFitWithinBlocksAndEntitiesWhen if needed
}

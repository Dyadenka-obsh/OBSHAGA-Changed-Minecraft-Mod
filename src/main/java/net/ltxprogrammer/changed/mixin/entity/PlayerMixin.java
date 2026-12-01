package net.ltxprogrammer.changed.mixin.entity;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.ltxprogrammer.changed.Changed;
import net.ltxprogrammer.changed.ability.AbstractAbility;
import net.ltxprogrammer.changed.ability.GrabEntityAbilityInstance;
import net.ltxprogrammer.changed.ability.tree.AbilityTreeInstance;
import net.ltxprogrammer.changed.block.StasisChamber;
import net.ltxprogrammer.changed.block.WhiteLatexTransportInterface;
import net.ltxprogrammer.changed.data.AccessorySlots;
import net.ltxprogrammer.changed.entity.BasicPlayerInfo;
import net.ltxprogrammer.changed.entity.ChangedEntity;
import net.ltxprogrammer.changed.entity.PlayerDataExtension;
import net.ltxprogrammer.changed.entity.PlayerMoverInstance;
import net.ltxprogrammer.changed.entity.SeatEntity;
import net.ltxprogrammer.changed.entity.variant.EntityShape;
import net.ltxprogrammer.changed.entity.variant.TransfurVariantInstance;
import net.ltxprogrammer.changed.init.ChangedAbilities;
import net.ltxprogrammer.changed.init.ChangedAttributes;
import net.ltxprogrammer.changed.init.ChangedSounds;
import net.ltxprogrammer.changed.init.ChangedTags;
import net.ltxprogrammer.changed.network.packet.SyncMoversPacket;
import net.ltxprogrammer.changed.process.ProcessTransfur;
import net.ltxprogrammer.changed.util.CameraUtil;
import net.ltxprogrammer.changed.util.EntityUtil;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Abilities;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForgeMod;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({Player.class})
public abstract class PlayerMixin extends LivingEntity implements PlayerDataExtension {
   @Shadow
   @Final
   private Abilities abilities;
   @Unique
   @Nullable
   public PlayerMoverInstance<?> playerMover = null;
   @Unique
   public TransfurVariantInstance<?> latexVariant = null;
   @Unique
   public float transfurProgress = 0.0F;
   @Unique
   public CameraUtil.TugData wantToLookAt;
   @Unique
   public int paleExposure;
   @Unique
   public BasicPlayerInfo basicPlayerInfo = new BasicPlayerInfo();
   @Unique
   public AbilityTreeInstance abilityTree = new AbilityTreeInstance();
   @Unique
   private float foodEfficiency = 1.0F;

   @Shadow
   public abstract boolean isSwimming();

   @Shadow
   public abstract boolean isSpectator();

   @Shadow
   protected abstract boolean canPlayerFitWithinBlocksAndEntitiesWhen(Pose pose);

   protected PlayerMixin(EntityType<? extends LivingEntity> p_20966_, Level p_20967_) {
      super(p_20966_, p_20967_);
   }

   @Inject(
      method = {"updatePlayerPose"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void changed$updatePlayerPose(CallbackInfo ci) {
      if (StasisChamber.isEntityStabilized((LivingEntity)(Object)this)) {
         this.setPose(Pose.STANDING);
         ci.cancel();
         return;
      }

      EntityShape.getShapeOf((LivingEntity)(Object)this)
         .filter(EntityShape::isLegless)
         .ifPresent(shape -> {
            if (this.isEyeInFluidType(NeoForgeMod.WATER_TYPE.value()) && this.canPlayerFitWithinBlocksAndEntitiesWhen(Pose.SWIMMING)) {
               this.setPose(Pose.SWIMMING);
               ci.cancel();
            }
         });
   }

   @Inject(
      method = {"tryToStartFallFlying"},
      at = {@At("HEAD")},
      cancellable = true
   )
   protected void tryToStartFallFlying(CallbackInfoReturnable<Boolean> ci) {
      Player player = (Player)(Object)this;
      if (this.latexVariant != null
         && this.latexVariant.canElytraGlide()
         && !player.onGround()
         && !player.isFallFlying()
         && !player.isInWater()
         && !player.hasEffect(MobEffects.LEVITATION)) {
         player.startFallFlying();
         ci.setReturnValue(true);
         ci.cancel();
      }
   }

   @Inject(
      method = {"tick"},
      at = {@At("HEAD")}
   )
   public void tickPre(CallbackInfo ci) {
      ProcessTransfur.tickPlayerTransfurProgress((Player)(Object)this);
   }

   @Inject(
      method = {"tick"},
      at = {@At("RETURN")}
   )
   public void tickPost(CallbackInfo ci) {
      CameraUtil.TugData tug = CameraUtil.getTugData((Player)(Object)this);
      if (tug != null) {
         if (tug.shouldExpire(this)) {
            CameraUtil.resetTugData((Player)(Object)this);
            return;
         }

         tug.ticksExpire--;
      }
   }

   @Inject(
      method = {"getHurtSound"},
      at = {@At("HEAD")},
      cancellable = true
   )
   protected void getHurtSound(DamageSource source, CallbackInfoReturnable<SoundEvent> ci) {
      if (source.is(ChangedTags.DamageTypes.IS_TRANSFUR) && source.getEntity() != null) {
         ci.setReturnValue((SoundEvent)ChangedSounds.TRANSFUR_HURT.get());
      }
   }

   @Inject(
      method = {"getSwimSound"},
      at = {@At("HEAD")},
      cancellable = true
   )
   protected void getSwimSound(CallbackInfoReturnable<SoundEvent> ci) {
      if (WhiteLatexTransportInterface.isEntityInWhiteLatex(this)) {
         ci.setReturnValue((SoundEvent)net.minecraft.core.registries.BuiltInRegistries.SOUND_EVENT.get(ResourceLocation.parse("block.slime_block.step")));
         ci.cancel();
      }
   }

   @Inject(
      method = {"attack"},
      at = {@At("HEAD")},
      cancellable = true
   )
   public void transfurAttack(Entity target, CallbackInfo ci) {
      if (target instanceof LivingEntity livingEntity) {
         ProcessTransfur.ifPlayerTransfurred(
            EntityUtil.playerOrNull(this),
            (player, variant) -> {
               ItemStack attackingItem = this.getItemInHand(InteractionHand.MAIN_HAND);
               boolean[] hasTransfurDamage = {false};
               if (!attackingItem.isEmpty()) {
                  attackingItem.forEachModifier(EquipmentSlot.MAINHAND, (attr, mod) -> {
                     if (attr.equals(ChangedAttributes.TRANSFUR_DAMAGE)) {
                        hasTransfurDamage[0] = true;
                     }
                  });
               }
               boolean weaponContributes = attackingItem.isEmpty() || hasTransfurDamage[0];
               if (weaponContributes && variant.getChangedEntity().tryTransfurTarget(target)) {
                  attackingItem.hurtEnemy(livingEntity, player);
                  ci.cancel();
               }
            }
         );
      }
   }

   @Inject(
      method = {"attack"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/world/item/enchantment/EnchantmentHelper;doPostAttackEffects(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/damagesource/DamageSource;)V"
      )},
      require = 0
   )
   public void accessoryAttack(Entity target, CallbackInfo ci) {
      if (!this.level().isClientSide) {
         AccessorySlots.getForEntity(this).ifPresent(slots -> slots.onEntityAttack(InteractionHand.MAIN_HAND, target));
      }
   }

   @Inject(
      method = {"setItemSlot"},
      at = {@At("HEAD")},
      cancellable = true
   )
   public void denyInvalidArmor(EquipmentSlot slot, ItemStack item, CallbackInfo ci) {
      ProcessTransfur.ifPlayerTransfurred(EntityUtil.playerOrNull(this), (player, variant) -> {
         if (!variant.canWear(player, item, slot) && slot != EquipmentSlot.MAINHAND) {
            ci.cancel();
            this.setItemSlot(EquipmentSlot.MAINHAND, item);
         }
      });
   }

   @Override
   public TransfurVariantInstance<?> getTransfurVariant() {
      return this.latexVariant;
   }

   @Override
   public void setTransfurVariant(TransfurVariantInstance<?> latexVariant) {
      this.latexVariant = latexVariant;
   }

   @NotNull
   @Override
   public float getTransfurProgress() {
      return this.transfurProgress;
   }

   @Override
   public void setTransfurProgress(@NotNull float transfurProgress) {
      this.transfurProgress = transfurProgress;
   }

   @Override
   public CameraUtil.TugData getTugData() {
      return this.wantToLookAt;
   }

   @Override
   public void setTugData(CameraUtil.TugData data) {
      this.wantToLookAt = data;
   }

   @Override
   public int getPaleExposure() {
      return this.paleExposure;
   }

   @Override
   public void setPaleExposure(int paleExposure) {
      this.paleExposure = paleExposure;
   }

   @Inject(
      method = {"makeStuckInBlock"},
      at = {@At("HEAD")},
      cancellable = true
   )
   public void makeStuckInBlock(BlockState state, Vec3 v3, CallbackInfo ci) {
      if (this.latexVariant != null && this.latexVariant.getParent().canClimb && state.is(Blocks.COBWEB)) {
         ci.cancel();
      }
   }

   @Override
   public void setFoodEfficiency(float efficiency) {
      this.foodEfficiency = efficiency;
   }

   @WrapOperation(
      method = {"causeFoodExhaustion"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/world/food/FoodData;addExhaustion(F)V"
      )}
   )
   public void efficientFoodExhaustion(FoodData instance, float amount, Operation<Void> original) {
      original.call(new Object[]{instance, amount * this.foodEfficiency});
   }

   @Inject(
      method = {"tick"},
      at = {@At("RETURN")}
   )
   public void checkGrabbed(CallbackInfo ci) {
      LivingEntity grabbedBy = this.getGrabbedBy();
      GrabEntityAbilityInstance ability = AbstractAbility.getAbilityInstance(
         grabbedBy, (AbstractAbility<GrabEntityAbilityInstance>)ChangedAbilities.GRAB_ENTITY_ABILITY.get()
      );
      if (ability != null && !ability.grabbedHasControl) {
         this.noPhysics = true;
         this.setOnGround(false);
      }
   }

   @Inject(
      method = {"wantsToStopRiding"},
      at = {@At("HEAD")},
      cancellable = true
   )
   public void forceRiding(CallbackInfoReturnable<Boolean> cir) {
      if (this.getVehicle() instanceof SeatEntity seatEntity && !seatEntity.canSeatedDismount()) {
         cir.setReturnValue(false);
      }
   }

   @Nullable
   @Override
   public PlayerMoverInstance<?> getPlayerMover() {
      return this.playerMover;
   }

   @Override
   public void setPlayerMover(@Nullable PlayerMoverInstance<?> playerMover) {
      if (this.playerMover != null) {
         this.playerMover.onRemove((Player)(Object)this);
      }

      this.playerMover = playerMover;
      if (this.playerMover != null) {
         this.playerMover.onAdd((Player)(Object)this);
      }

      if (!this.level().isClientSide) {
         PacketDistributor.sendToPlayersTrackingEntityAndSelf((Player)(Object)this, SyncMoversPacket.Builder.of((Player)(Object)this, false));
      }
   }

   @Override
   public BasicPlayerInfo getBasicPlayerInfo() {
      return this.basicPlayerInfo;
   }

   @Override
   public void setBasicPlayerInfo(BasicPlayerInfo basicPlayerInfo) {
      this.basicPlayerInfo = basicPlayerInfo;
   }

   @Override
   public AbilityTreeInstance getAbilityTree() {
      return this.abilityTree;
   }

   @WrapMethod(
      method = {"getDefaultDimensions"}
   )
   public EntityDimensions changed$getTransfurDimensions(Pose pose, Operation<EntityDimensions> original) {
      EntityDimensions baseDimensions = (EntityDimensions)original.call(new Object[]{pose});
      EntityDimensions dimensions = this.getTransfurVariant() == null
         ? baseDimensions
         : this.getTransfurVariant().getTransfurDimensions(pose, baseDimensions);
      PlayerMoverInstance<?> mover = this.getPlayerMover();
      if (mover != null) {
         dimensions = mover.getDimensions(this, pose, dimensions);
         dimensions = dimensions.withEyeHeight(mover.getEyeHeight(this, pose, dimensions.eyeHeight()));
      }

      return dimensions;
   }

   @WrapOperation(
      method = {"travel"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/world/level/material/FluidState;isEmpty()Z"
      )}
   )
   public boolean canSwimInAir(FluidState instance, Operation<Boolean> original) {
      return (this.getTransfurVariant() == null || !this.getTransfurVariant().getChangedEntity().canSwimInFluidType(instance.getFluidType()))
         && (Boolean)original.call(new Object[]{instance});
   }

   public boolean canStartSwimming() {
      return this.getTransfurVariant() != null ? this.getTransfurVariant().getChangedEntity().canStartSwimming() : super.canStartSwimming();
   }

   public boolean canSwimInFluidType(FluidType type) {
      return this.getTransfurVariant() != null ? this.getTransfurVariant().getChangedEntity().canSwimInFluidType(type) : super.canSwimInFluidType(type);
   }

   @WrapMethod(
      method = {"getFlyingSpeed"}
   )
   public float changed$getTransfurFlyingSpeed(Operation<Float> original) {
      return this.getTransfurVariant() != null ? this.getTransfurVariant().getChangedEntity().getFlyingSpeed() : (Float)original.call(new Object[0]);
   }
}

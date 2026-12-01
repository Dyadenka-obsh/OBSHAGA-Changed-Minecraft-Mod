package net.ltxprogrammer.changed.mixin.entity;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import java.util.Optional;
import java.util.function.BiPredicate;
import net.ltxprogrammer.changed.ability.AbstractAbility;
import net.ltxprogrammer.changed.ability.GrabEntityAbility;
import net.ltxprogrammer.changed.ability.GrabEntityAbilityInstance;
import net.ltxprogrammer.changed.block.StasisChamber;
import net.ltxprogrammer.changed.entity.LivingEntityDataExtension;
import net.ltxprogrammer.changed.entity.SeatEntity;
import net.ltxprogrammer.changed.entity.latex.SpreadingLatexType;
import net.ltxprogrammer.changed.entity.variant.EntityShape;
import net.ltxprogrammer.changed.entity.variant.TransfurVariantInstance;
import net.ltxprogrammer.changed.init.ChangedAbilities;
import net.ltxprogrammer.changed.init.ChangedAttributes;
import net.ltxprogrammer.changed.process.ProcessTransfur;
import net.ltxprogrammer.changed.util.EntityUtil;
import net.ltxprogrammer.changed.world.LatexCoverGetter;
import net.ltxprogrammer.changed.world.LatexCoverState;
import net.minecraft.commands.CommandSource;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.Nameable;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.entity.EntityAccess;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForgeMod;
import net.neoforged.neoforge.common.extensions.IEntityExtension;
import net.neoforged.neoforge.fluids.FluidType;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({Entity.class})
public abstract class EntityMixin implements Nameable, EntityAccess, CommandSource, IEntityExtension {
   @Unique
   private boolean isCallingIsInWall = false;

   @Unique
   @NotNull
   private Entity asEntity() {
      return (Entity)(Object)this;
   }

   @Inject(
      method = {"getTicksRequiredToFreeze"},
      at = {@At("HEAD")},
      cancellable = true
   )
   public void getTicksRequiredToFreeze(CallbackInfoReturnable<Integer> callback) {
      ProcessTransfur.ifPlayerTransfurred(EntityUtil.playerOrNull(this.asEntity()), (java.util.function.Consumer<TransfurVariantInstance<?>>) variant -> callback.setReturnValue(variant.getChangedEntity().getTicksRequiredToFreeze()));
   }

   @Inject(
      method = {"isSwimming"},
      at = {@At("HEAD")},
      cancellable = true
   )
   public void isSwimming(CallbackInfoReturnable<Boolean> ci) {
      ProcessTransfur.ifPlayerTransfurred(EntityUtil.playerOrNull((Entity)(Object)this), variant -> {
         if (!variant.getChangedEntity().isAllowedToSwim()) {
            ci.setReturnValue(false);
         }
      });
   }

   @Inject(
      method = {"interact"},
      at = {@At("HEAD")},
      cancellable = true
   )
   public void interact(Player player, InteractionHand hand, CallbackInfoReturnable<InteractionResult> callback) {
      ProcessTransfur.ifPlayerTransfurred(
         EntityUtil.playerOrNull(this.asEntity()), (java.util.function.Consumer<TransfurVariantInstance<?>>) variant -> callback.setReturnValue(variant.getChangedEntity().interact(player, hand))
      );
   }

   @Inject(
      method = {"getPassengerAttachmentPoint"},
      at = {@At("HEAD")},
      cancellable = true
   )
   public void getPassengerAttachmentPoint(
      Entity entity, net.minecraft.world.entity.EntityDimensions dimensions, float partialTick, CallbackInfoReturnable<net.minecraft.world.phys.Vec3> callback
   ) {
      ProcessTransfur.ifPlayerTransfurred(
         EntityUtil.playerOrNull(this.asEntity()),
         (java.util.function.Consumer<TransfurVariantInstance<?>>) variant -> callback.setReturnValue(variant.getChangedEntity().getPassengerAttachmentPoint(entity, dimensions, partialTick))
      );
   }

   @Inject(
      method = {"getVehicleAttachmentPoint"},
      at = {@At("RETURN")},
      cancellable = true
   )
   public void getVehicleAttachmentPoint(Entity vehicle, CallbackInfoReturnable<net.minecraft.world.phys.Vec3> callback) {
      ProcessTransfur.ifPlayerTransfurred(
         EntityUtil.playerOrNull(this.asEntity()),
         (java.util.function.Consumer<TransfurVariantInstance<?>>) variant -> {
            net.minecraft.world.phys.Vec3 original = callback.getReturnValue();
            net.minecraft.world.phys.Vec3 target = variant.getChangedEntity().getVehicleAttachmentPoint(vehicle);
            float progress = variant.getMorphProgression();
            callback.setReturnValue(
               new net.minecraft.world.phys.Vec3(
                  net.minecraft.util.Mth.lerp(progress, original.x, target.x),
                  net.minecraft.util.Mth.lerp(progress, original.y, target.y),
                  net.minecraft.util.Mth.lerp(progress, original.z, target.z)
               )
            );
         }
      );
   }

   @WrapMethod(
      method = {"setPose"}
   )
   public void setVariantPose(Pose pose, Operation<Void> original) {
      original.call(new Object[]{pose});
      ProcessTransfur.getPlayerTransfurVariantSafe(EntityUtil.playerOrNull((Entity)(Object)this))
         .map(TransfurVariantInstance::getChangedEntity)
         .ifPresent(entity -> entity.setPose(pose));
   }

   @WrapMethod(
      method = {"isInWall"}
   )
   public boolean wrapIsInWall(Operation<Boolean> original) {
      this.isCallingIsInWall = true;
      Boolean result = (Boolean)original.call(new Object[0]);
      this.isCallingIsInWall = false;
      return result;
   }

   @Inject(
      method = {"getEyePosition()Lnet/minecraft/world/phys/Vec3;"},
      at = {@At("HEAD")},
      cancellable = true
   )
   public final void getEyePosition(CallbackInfoReturnable<Vec3> callback) {
      ProcessTransfur.ifPlayerTransfurred(EntityUtil.playerOrNull(this.asEntity()), (player, variant) -> {
         float z = Mth.lerp(variant.getMorphProgression(), 0.0F, variant.getParent().cameraZOffset);
         if (!(Math.abs(z) < 1.0E-4F)) {
            if (!this.isCallingIsInWall) {
               double yRot = Math.toRadians((double)player.yBodyRot);
               Vec3 vec = new Vec3(player.getX(), player.getEyeY(), player.getZ());
               callback.setReturnValue(vec.add(-Math.sin(yRot) * (double)z, 0.0, Math.cos(yRot) * (double)z));
            }
         }
      });
   }

   @Inject(
      method = {"getEyePosition(F)Lnet/minecraft/world/phys/Vec3;"},
      at = {@At("HEAD")},
      cancellable = true
   )
   public final void getEyePosition(float v, CallbackInfoReturnable<Vec3> callback) {
      ProcessTransfur.ifPlayerTransfurred(EntityUtil.playerOrNull(this.asEntity()), (player, variant) -> {
         float z = Mth.lerp(variant.getMorphProgression(), 0.0F, variant.getParent().cameraZOffset);
         if (!(Math.abs(z) < 1.0E-4F)) {
            if (!this.isCallingIsInWall) {
               double yRot = Math.toRadians((double)Mth.rotLerp(v, player.yBodyRotO, player.yBodyRot));
               double d0 = Mth.lerp((double)v, player.xo + -Math.sin(yRot) * (double)z, player.getX() + -Math.sin(yRot) * (double)z);
               double d1 = Mth.lerp((double)v, player.yo, player.getY()) + (double)player.getEyeHeight();
               double d2 = Mth.lerp((double)v, player.zo + Math.cos(yRot) * (double)z, player.getZ() + Math.cos(yRot) * (double)z);
               callback.setReturnValue(new Vec3(d0, d1, d2));
            }
         }
      });
   }

   @Shadow
   public abstract Vec3 getEyePosition();

   @Inject(
      method = {"isInvisible"},
      at = {@At("RETURN")},
      cancellable = true
   )
   public void hideSeatedEntity(CallbackInfoReturnable<Boolean> cir) {
      if (!(Boolean)cir.getReturnValue()) {
         Entity shouldRender = (Entity)(Object)this;
         if (shouldRender instanceof LivingEntity livingEntity
            && livingEntity.getVehicle() != null
            && livingEntity.getVehicle() instanceof SeatEntity seat
            && seat.shouldSeatedBeInvisible()) {
            cir.setReturnValue(true);
         }
      }

      if (this instanceof LivingEntityDataExtension ext) {
         boolean shouldRender = AbstractAbility.<GrabEntityAbilityInstance>getAbilityInstanceSafe(
               ext.getGrabbedBy(), (AbstractAbility<GrabEntityAbilityInstance>)ChangedAbilities.GRAB_ENTITY_ABILITY.get()
            )
            .map(ability -> !ability.suited || ability.grabbedHasControl)
            .orElse(true);
         if (!shouldRender) {
            cir.setReturnValue(true);
         }
      }
   }

   @Inject(
      method = {"isSilent"},
      at = {@At("RETURN")},
      cancellable = true
   )
   public void makeGrabbedEntityQuiet(CallbackInfoReturnable<Boolean> cir) {
      if (this instanceof LivingEntityDataExtension ext) {
         boolean shouldRender = AbstractAbility.<GrabEntityAbilityInstance>getAbilityInstanceSafe(
               ext.getGrabbedBy(), (AbstractAbility<GrabEntityAbilityInstance>)ChangedAbilities.GRAB_ENTITY_ABILITY.get()
            )
            .map(ability -> !ability.suited || ability.grabbedHasControl)
            .orElse(true);
         if (!shouldRender) {
            cir.setReturnValue(true);
         }
      }
   }

   @Inject(
      method = {"isAttackable"},
      at = {@At("RETURN")},
      cancellable = true
   )
   public void ignoreGrabbedEntities(CallbackInfoReturnable<Boolean> cir) {
      Entity var3 = (Entity)(Object)this;
      if (var3 instanceof LivingEntity livingEntity) {
         GrabEntityAbility.getGrabberSafe(livingEntity)
            .flatMap(
               grabber -> grabber.getAbilityInstanceSafe((AbstractAbility<? extends GrabEntityAbilityInstance>)ChangedAbilities.GRAB_ENTITY_ABILITY.get())
            )
            .ifPresent(ability -> {
               if (ability.suited) {
                  cir.setReturnValue(false);
               }
            });
      }
   }

   @WrapOperation(
      method = {"move"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/world/level/Level;clip(Lnet/minecraft/world/level/ClipContext;)Lnet/minecraft/world/phys/BlockHitResult;"
      )}
   )
   public BlockHitResult extendedClip(Level instance, ClipContext clipContext, Operation<BlockHitResult> original) {
      return LatexCoverGetter.wrap(instance).clip(clipContext, (BlockHitResult)original.call(new Object[]{instance, clipContext}));
   }

   @WrapOperation(
      method = {"pick"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/world/level/Level;clip(Lnet/minecraft/world/level/ClipContext;)Lnet/minecraft/world/phys/BlockHitResult;"
      )}
   )
   public BlockHitResult extendedPick(Level instance, ClipContext clipContext, Operation<BlockHitResult> original) {
      return LatexCoverGetter.wrap(instance).clip(clipContext, (BlockHitResult)original.call(new Object[]{instance, clipContext}));
   }

   @WrapOperation(
      method = {"checkFallDamage"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/world/level/block/Block;fallOn(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/entity/Entity;F)V"
      )}
   )
   public void extendedFallOn(Block instance, Level level, BlockState state, BlockPos blockPos, Entity entity, float distance, Operation<Void> original) {
      LatexCoverState coverState = LatexCoverState.getAt(level, blockPos.above());
      if (coverState.isAir() || !coverState.getType().fallOn(level, state, blockPos, coverState, blockPos.above(), entity, distance)) {
         original.call(new Object[]{instance, level, state, blockPos, entity, distance});
      }
   }

   @WrapOperation(
      method = {"move"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/world/level/block/Block;updateEntityAfterFallOn(Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/world/entity/Entity;)V"
      )}
   )
   public void extendedUpdateFallOn(Block instance, BlockGetter level, Entity entity, Operation<Void> original) {
      LatexCoverState coverState = LatexCoverState.getAt(entity.level(), entity.getOnPosLegacy());
      if (coverState.isAir() || !coverState.getType().updateEntityAfterFallOn(LatexCoverGetter.extendDefault(level), instance, coverState, entity)) {
         original.call(new Object[]{instance, level, entity});
      }
   }

   @WrapOperation(
      method = {"move"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/world/level/block/Block;stepOn(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/entity/Entity;)V"
      )}
   )
   public void extendedStepOn(Block instance, Level level, BlockPos blockPos, BlockState state, Entity entity, Operation<Void> original) {
      LatexCoverState coverState = LatexCoverState.getAt(level, blockPos.above());
      if (coverState.isAir() || !coverState.getType().stepOn(level, blockPos.above(), coverState, blockPos, state, entity)) {
         original.call(new Object[]{instance, level, blockPos, state, entity});
      }
   }

   @WrapOperation(
      method = {"playCombinationStepSounds", "playMuffledStepSound"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/world/level/block/state/BlockState;getSoundType(Lnet/minecraft/world/level/LevelReader;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/entity/Entity;)Lnet/minecraft/world/level/block/SoundType;",
         remap = false
      )},
      remap = false
   )
   protected SoundType maybeGetLatexCoverSound(BlockState instance, LevelReader reader, BlockPos blockPos, Entity entity, Operation<SoundType> original) {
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

   @WrapOperation(
      method = {"playStepSound"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/world/level/block/state/BlockState;getSoundType(Lnet/minecraft/world/level/LevelReader;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/entity/Entity;)Lnet/minecraft/world/level/block/SoundType;",
         remap = false
      )}
   )
   protected SoundType maybeGetLatexCoverSoundRemapped(BlockState instance, LevelReader reader, BlockPos blockPos, Entity entity, Operation<SoundType> original) {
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

   // TODO(stage-8): NeoForge 1.21.1 uses changeDimension(DimensionTransition); port carryPassengers if needed

   @WrapMethod(
      method = {"getFluidTypeHeight"},
      remap = false
   )
   public double orGetTransfurFluidHeight(FluidType type, Operation<Double> original) {
      TransfurVariantInstance<?> variant = ProcessTransfur.getPlayerTransfurVariant(EntityUtil.playerOrNull(this.asEntity()));
      return variant == null
         ? (Double)original.call(new Object[]{type})
         : Math.max(variant.getChangedEntity().getFluidTypeHeight(type), (Double)original.call(new Object[]{type}));
   }

   @WrapMethod(
      method = {"isInFluidType(Ljava/util/function/BiPredicate;Z)Z"},
      remap = false
   )
   public boolean orIsTransfurInFluidType(BiPredicate<FluidType, Double> predicate, boolean forAllTypes, Operation<Boolean> original) {
      TransfurVariantInstance<?> variant = ProcessTransfur.getPlayerTransfurVariant(EntityUtil.playerOrNull(this.asEntity()));
      if (variant == null) {
         return (Boolean)original.call(new Object[]{predicate, forAllTypes});
      } else {
         return forAllTypes
            ? variant.getChangedEntity().isInFluidType(predicate, true) && (Boolean)original.call(new Object[]{predicate, true})
            : variant.getChangedEntity().isInFluidType(predicate, false) || (Boolean)original.call(new Object[]{predicate, false});
      }
   }

   @WrapMethod(
      method = {"getMaxAirSupply"}
   )
   public int getTransfurMaxAirSupply(Operation<Integer> original) {
      TransfurVariantInstance<?> variant = ProcessTransfur.getPlayerTransfurVariant(EntityUtil.playerOrNull(this.asEntity()));
      return variant == null
         ? (Integer)original.call(new Object[0])
         : Math.round(20.0F * (float)variant.getHost().getAttributes().getValue(ChangedAttributes.AIR_CAPACITY));
   }
}

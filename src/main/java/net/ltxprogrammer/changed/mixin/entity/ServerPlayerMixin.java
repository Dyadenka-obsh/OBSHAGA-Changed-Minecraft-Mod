package net.ltxprogrammer.changed.mixin.entity;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.mojang.authlib.GameProfile;
import java.util.UUID;
import net.ltxprogrammer.changed.Changed;
import net.ltxprogrammer.changed.ability.AbstractAbility;
import net.ltxprogrammer.changed.ability.GrabEntityAbilityInstance;
import net.ltxprogrammer.changed.data.AccessorySlots;
import net.ltxprogrammer.changed.entity.ChangedEntity;
import net.ltxprogrammer.changed.entity.PlayerDataExtension;
import net.ltxprogrammer.changed.entity.PlayerMover;
import net.ltxprogrammer.changed.entity.PlayerMoverInstance;
import net.ltxprogrammer.changed.entity.variant.TransfurVariant;
import net.ltxprogrammer.changed.entity.variant.TransfurVariantInstance;
import net.ltxprogrammer.changed.init.ChangedAbilities;
import net.ltxprogrammer.changed.init.ChangedGameRules;
import net.ltxprogrammer.changed.init.ChangedRegistry;
import net.ltxprogrammer.changed.init.ChangedTags;
import net.ltxprogrammer.changed.init.ChangedTransfurVariants;
import net.ltxprogrammer.changed.network.packet.MountTransfurPacket;
import net.ltxprogrammer.changed.process.Pale;
import net.ltxprogrammer.changed.process.ProcessTransfur;
import net.ltxprogrammer.changed.util.InputWrapper;
import net.ltxprogrammer.changed.util.TagUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.FloatTag;
import net.minecraft.nbt.IntTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.HangingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.neoforged.fml.LogicalSide;
import net.neoforged.neoforge.network.PacketDistributor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({ServerPlayer.class})
public abstract class ServerPlayerMixin extends Player implements PlayerDataExtension {
   @Shadow
   private int spawnInvulnerableTime;

   public ServerPlayerMixin(Level p_36114_, BlockPos p_36115_, float p_36116_, GameProfile p_36117_) {
      super(p_36114_, p_36115_, p_36116_, p_36117_);
   }

   @Inject(
      method = {"restoreFrom"},
      at = {@At("HEAD")}
   )
   public void restoreFrom(ServerPlayer player, boolean restore, CallbackInfo callbackInfo) {
      ServerPlayer self = (ServerPlayer)(Object)this;
      if (player instanceof PlayerDataExtension ext) {
         this.setBasicPlayerInfo(ext.getBasicPlayerInfo());
      }

      if (player.level().getGameRules().getBoolean(ChangedGameRules.RULE_KEEP_FORM) || restore) {
         ProcessTransfur.ifPlayerTransfurred(
            player,
            oldVariant -> {
               if (oldVariant.willSurviveTransfur) {
                  if (restore || !oldVariant.getParent().is(ChangedTags.TransfurVariants.TEMPORARY_ONLY)) {
                     TransfurVariantInstance<?> newVariant = ProcessTransfur.setPlayerTransfurVariant(
                        self, oldVariant.getParent(), oldVariant.transfurContext, oldVariant.transfurProgression
                     );
                     if (newVariant != null) {
                        newVariant.load(oldVariant.save());
                        newVariant.handleRespawn();
                     }
                  }
               }
            }
         );
      }

      this.getAccessorySlots().ifPresent(slots -> slots.replaceWith(AccessorySlots.getForEntity(player).orElse(null)));
   }

   @WrapMethod(
      method = {"hurt"}
   )
   private boolean ignoreInvulnForTFKill(DamageSource source, float damage, Operation<Boolean> original) {
      int oldSpawnInvulnerableTime = this.spawnInvulnerableTime;
      boolean wrapInvuln;
      if (this.spawnInvulnerableTime > 0 && this.getTransfurVariant() != null && source.is(ChangedTags.DamageTypes.IS_TRANSFUR)) {
         this.spawnInvulnerableTime = 0;
         wrapInvuln = true;
      } else {
         wrapInvuln = false;
      }

      Boolean result = (Boolean)original.call(new Object[]{source, damage});
      if (wrapInvuln) {
         this.spawnInvulnerableTime = oldSpawnInvulnerableTime;
      }

      return result;
   }

   // TODO(stage-8): NeoForge 1.21.1 uses changeDimension(DimensionTransition); port carryPassengers if needed
   /*
   @WrapMethod(
      method = {"changeDimension"},
      remap = false
   )
   public Entity carryPassengers(ServerLevel newLevel, ITeleporter teleporter, Operation<Entity> original) {
      return (Entity)original.call(new Object[]{newLevel, teleporter});
   }
   */

   @Unique
   private void readTransfurVariant(CompoundTag tag) {
      if (tag.contains("TransfurVariant")) {
         ResourceLocation variantId = TagUtil.getResourceLocation(tag, "TransfurVariant");
         TransfurVariant<?> variant = ChangedRegistry.TRANSFUR_VARIANT.getValue(variantId);
         if (variant == null) {
            Changed.LOGGER.warn("Missing transfur variant registry entry for {}, falling back", variantId);
            variant = (TransfurVariant<?>)ChangedTransfurVariants.FALLBACK_VARIANT.get();
         }

         TransfurVariantInstance<?> variantInstance = ProcessTransfur.setPlayerTransfurVariant(this, variant, null, 1.0F, false, preApplyVariant -> {
            if (tag.contains("Leash", 10) || tag.contains("leash", 10) || tag.contains("leash", 11)) {
               ChangedEntity changedEntity = preApplyVariant.getChangedEntity();
               net.minecraft.world.entity.Leashable.LeashData leashData = changedEntity.readLeashData(tag);
               if (leashData != null) {
                  changedEntity.setLeashData(leashData);
               }
            }
         });
         if (variantInstance == null) {
            Changed.LOGGER.warn("Instanced transfur variant is null");
            return;
         }

         if (tag.contains("TransfurVariantData")) {
            variantInstance.load(tag.getCompound("TransfurVariantData"));
         } else {
            if (tag.contains("TransfurVariantAge")) {
               variantInstance.ageAsVariant = tag.getInt("TransfurVariantAge");
            }

            if (tag.contains("TransfurAbilities")) {
               variantInstance.loadAbilities(tag.getCompound("TransfurAbilities"));
            }
         }
      }
   }

   @Inject(
      method = {"readAdditionalSaveData"},
      at = {@At("RETURN")}
   )
   protected void readAdditionalSaveData(CompoundTag tag, CallbackInfo ci) {
      if (tag.contains("PaleExposure")) {
         Pale.setPaleExposure(this, tag.getInt("PaleExposure"));
      }

      if (tag.contains("TransfurProgress")) {
         if (tag.get("TransfurProgress") instanceof IntTag intTag) {
            ProcessTransfur.setPlayerTransfurProgress(this, (float)intTag.getAsInt() * 0.001F);
         } else if (tag.get("TransfurProgress") instanceof FloatTag floatTag) {
            ProcessTransfur.setPlayerTransfurProgress(this, floatTag.getAsFloat());
         }
      }

      this.readTransfurVariant(tag);
      if (tag.contains("PlayerMover")) {
         try {
            PlayerMover<?> mover = ChangedRegistry.PLAYER_MOVER.getValue(TagUtil.getResourceLocation(tag, "PlayerMover"));
            this.setPlayerMover(mover != null ? mover.createInstance() : null);
            if (tag.contains("PlayerMoverInstance") && this.getPlayerMover() != null) {
               this.getPlayerMover().readFrom(tag.getCompound("PlayerMoverInstance"));
            }
         } catch (Exception var6) {
            var6.printStackTrace();
         }
      }
   }

   @Inject(
      method = {"addAdditionalSaveData"},
      at = {@At("RETURN")}
   )
   protected void addAdditionalSaveData(CompoundTag tag, CallbackInfo ci) {
      tag.putInt("PaleExposure", Pale.getPaleExposure(this));
      tag.putFloat("TransfurProgress", ProcessTransfur.getPlayerTransfurProgress(this));
      ProcessTransfur.ifPlayerTransfurred(this, variant -> {
         TagUtil.putResourceLocation(tag, "TransfurVariant", variant.getFormId());
         tag.put("TransfurVariantData", variant.save());
         ChangedEntity entity = variant.getChangedEntity();
         if (entity.getLeashHolder() != null) {
            CompoundTag compoundtag2 = new CompoundTag();
            if (entity.getLeashHolder() instanceof LivingEntity) {
               UUID uuid = entity.getLeashHolder().getUUID();
               compoundtag2.putUUID("UUID", uuid);
            } else if (entity.getLeashHolder() instanceof HangingEntity) {
               BlockPos blockpos = ((HangingEntity)entity.getLeashHolder()).getPos();
               compoundtag2.putInt("X", blockpos.getX());
               compoundtag2.putInt("Y", blockpos.getY());
               compoundtag2.putInt("Z", blockpos.getZ());
            }

            tag.put("Leash", compoundtag2);
         }
         entity.writeLeashData(tag, entity.getLeashData());
      });
      PlayerMoverInstance<?> mover = this.getPlayerMover();
      if (mover != null) {
         try {
            TagUtil.putResourceLocation(tag, "PlayerMover", ChangedRegistry.PLAYER_MOVER.get().getKey(mover.parent));
            CompoundTag moverTag = new CompoundTag();
            mover.saveTo(moverTag);
            tag.put("PlayerMoverInstance", moverTag);
         } catch (Exception var5) {
            var5.printStackTrace();
         }
      }
   }

   @Inject(
      method = {"stopRiding"},
      at = {@At("HEAD")}
   )
   public void stopRiding(CallbackInfo callbackInfo) {
      if (this.getVehicle() instanceof Player) {
         PacketDistributor.sendToAllPlayers(new MountTransfurPacket(this.getId(), this.getId()));
      }
   }

   public void aiStep() {
      super.aiStep();
      if (this.getPlayerMover() != null) {
         this.getPlayerMover().aiStep(this, InputWrapper.from(this), LogicalSide.SERVER);
      }
   }

   protected void serverAiStep() {
      super.serverAiStep();
      if (this.getPlayerMover() != null) {
         this.getPlayerMover().serverAiStep(this, InputWrapper.from(this), LogicalSide.SERVER);
      }
   }

   @Inject(
      method = {"checkMovementStatistics"},
      at = {@At("HEAD")}
   )
   public void applyFoodEfficiency(double dX, double dY, double dZ, CallbackInfo ci) {
      TransfurVariantInstance<?> variant = this.getTransfurVariant();
      this.setFoodEfficiency(variant == null ? 1.0F : variant.getFoodEfficiency());
   }

   @Inject(
      method = {"checkMovementStatistics"},
      at = {@At("RETURN")}
   )
   public void resetFoodEfficiency(double dX, double dY, double dZ, CallbackInfo ci) {
      this.setFoodEfficiency(1.0F);
   }

   @Inject(
      method = {"tick"},
      at = {@At("HEAD")}
   )
   public void tick(CallbackInfo callback) {
      PlayerMoverInstance<?> playerMover = this.getPlayerMover();
      if (playerMover != null && playerMover.shouldRemoveMover(this, InputWrapper.from(this), LogicalSide.SERVER)) {
         this.setPlayerMover(null);
      }
   }
}

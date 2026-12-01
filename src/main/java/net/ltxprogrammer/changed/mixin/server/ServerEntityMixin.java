package net.ltxprogrammer.changed.mixin.server;

import java.util.List;
import java.util.function.Consumer;
import net.ltxprogrammer.changed.Changed;
import net.ltxprogrammer.changed.ability.IAbstractChangedEntity;
import net.ltxprogrammer.changed.entity.ChangedEntity;
import net.ltxprogrammer.changed.entity.LivingEntityDataExtension;
import net.ltxprogrammer.changed.entity.PathFinderMobDataExtension;
import net.ltxprogrammer.changed.entity.beast.DoubleHeadedEntity;
import net.ltxprogrammer.changed.entity.beast.TripleHeadedEntity;
import net.ltxprogrammer.changed.network.packet.AccessorySyncPacket;
import net.ltxprogrammer.changed.network.packet.AssimilatedEntitySyncPacket;
import net.ltxprogrammer.changed.network.packet.BasicPlayerInfoPacket;
import net.ltxprogrammer.changed.network.packet.MultiRotateHeadPacket;
import net.ltxprogrammer.changed.network.packet.SetTransfurVariantDataPacket;
import net.ltxprogrammer.changed.network.packet.SyncMoversPacket;
import net.ltxprogrammer.changed.network.packet.SyncTransfurPacket;
import net.ltxprogrammer.changed.process.ProcessTransfur;
import net.ltxprogrammer.changed.util.EntityUtil;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.neoforged.neoforge.network.bundle.PacketAndPayloadAcceptor;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.network.syncher.SynchedEntityData.DataValue;
import net.minecraft.server.level.ServerEntity;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.network.protocol.common.ClientboundCustomPayloadPacket;
import net.neoforged.neoforge.network.PacketDistributor;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({ServerEntity.class})
public abstract class ServerEntityMixin {
   @Shadow
   @Final
   private Entity entity;
   @Unique
   private int yHead2Rotp;
   @Unique
   private int xHead2Rotp;
   @Unique
   private int yHead3Rotp;
   @Unique
   private int xHead3Rotp;

   @Inject(
      method = {"sendDirtyEntityData"},
      at = {@At("RETURN")}
   )
   private void andSendLatexVariant(CallbackInfo ci) {
      ProcessTransfur.ifPlayerTransfurred(EntityUtil.playerOrNull(this.entity), variant -> {
         ChangedEntity entity = variant.getChangedEntity();
         SynchedEntityData synchedentitydata = entity.getEntityData();
         List<DataValue<?>> data = synchedentitydata.packDirty();
         if (data != null && !data.isEmpty()) {
            SetTransfurVariantDataPacket packet = new SetTransfurVariantDataPacket(this.entity.getId(), data);
            PacketDistributor.sendToPlayersTrackingEntityAndSelf(this.entity, packet);
         }
      });
   }

   @Inject(
      method = {"sendPairingData"},
      at = {@At("RETURN")}
   )
   private void andSendChangedData(ServerPlayer packetListener, PacketAndPayloadAcceptor<ClientGamePacketListener> connectionSend, CallbackInfo ci) {
      if (this.entity instanceof Player player) {
         BasicPlayerInfoPacket.Builder builderBPI = new BasicPlayerInfoPacket.Builder();
         if (packetListener != player) {
            builderBPI.addPlayer(player);
         }

         if (builderBPI.worthSending()) {
            connectionSend.accept(new ClientboundCustomPayloadPacket(builderBPI.build()));
         }

         SyncTransfurPacket.Builder builderTf = new SyncTransfurPacket.Builder();
         builderTf.addPlayer(player, true);
         if (builderTf.worthSending()) {
            connectionSend.accept(new ClientboundCustomPayloadPacket(builderTf.build()));
         }

         SyncMoversPacket.Builder builderMover = new SyncMoversPacket.Builder();
         builderMover.addPlayer(player, true);
         if (builderMover.worthSending()) {
            connectionSend.accept(new ClientboundCustomPayloadPacket(builderMover.build()));
         }
      }

      if (this.entity instanceof LivingEntityDataExtension ext) {
         ext.getAccessorySlots()
            .ifPresent(
               slots -> {
                  if (!slots.isEmpty()) {
                     connectionSend.accept(
                        new ClientboundCustomPayloadPacket(new AccessorySyncPacket(this.entity.getId(), slots))
                     );
                  }
               }
            );
      }

      if (this.entity instanceof PathFinderMobDataExtension ext && ext.isLatexAssimilated()) {
         connectionSend.accept(
            new ClientboundCustomPayloadPacket(new AssimilatedEntitySyncPacket(this.entity.getId(), true))
         );
      }
   }

   @Inject(
      method = {"sendChanges"},
      at = {@At("RETURN")}
   )
   private void andSendCustomChanges(CallbackInfo ci) {
      IAbstractChangedEntity.forEitherSafe(this.entity)
         .map(IAbstractChangedEntity::getChangedEntity)
         .ifPresent(
            effectedEntity -> {
               int yH2 = 0;
               int xH2 = 0;
               int yH3 = 0;
               int xH3 = 0;
               boolean send = false;
               if (effectedEntity instanceof DoubleHeadedEntity doubleHeadedEntity) {
                  yH2 = Mth.floor(doubleHeadedEntity.getHead2YRot() * 256.0F / 360.0F);
                  if (Math.abs(yH2 - this.yHead2Rotp) >= 1) {
                     send = true;
                  }

                  this.yHead2Rotp = yH2;
                  xH2 = Mth.floor(doubleHeadedEntity.getHead2XRot() * 256.0F / 360.0F);
                  if (Math.abs(xH2 - this.xHead2Rotp) >= 1) {
                     send = true;
                  }

                  this.xHead2Rotp = xH2;
               }

               if (effectedEntity instanceof TripleHeadedEntity tripleHeadedEntity) {
                  yH3 = Mth.floor(tripleHeadedEntity.getRightHeadYRot() * 256.0F / 360.0F);
                  if (Math.abs(yH3 - this.yHead3Rotp) >= 1) {
                     send = true;
                  }

                  this.yHead3Rotp = yH3;
                  xH3 = Mth.floor(tripleHeadedEntity.getRightHeadXRot() * 256.0F / 360.0F);
                  if (Math.abs(xH3 - this.xHead3Rotp) >= 1) {
                     send = true;
                  }

                  this.xHead3Rotp = xH3;
               }

               if (send) {
                  PacketDistributor.sendToPlayersTrackingEntityAndSelf(
                     this.entity,
                     new MultiRotateHeadPacket(this.entity, (byte)yH2, (byte)xH2, (byte)yH3, (byte)xH3)
                  );
               }
            }
         );
   }
}

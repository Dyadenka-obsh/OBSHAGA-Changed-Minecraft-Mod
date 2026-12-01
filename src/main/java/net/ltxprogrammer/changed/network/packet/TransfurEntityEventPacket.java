package net.ltxprogrammer.changed.network.packet;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import net.ltxprogrammer.changed.Changed;
import net.ltxprogrammer.changed.process.ProcessTransfur;
import net.ltxprogrammer.changed.util.EntityUtil;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.neoforged.fml.LogicalSide;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.jetbrains.annotations.NotNull;

public class TransfurEntityEventPacket implements ChangedPacket {
   public static final CustomPacketPayload.Type<TransfurEntityEventPacket> TYPE = new CustomPacketPayload.Type<>(Changed.modResource("transfur_entity_event"));
   private final int entityId;
   private final byte eventId;

   public TransfurEntityEventPacket(Player host, byte event) {
      this.entityId = host.getId();
      this.eventId = event;
   }

   public TransfurEntityEventPacket(RegistryFriendlyByteBuf buffer) {
      this.entityId = buffer.readInt();
      this.eventId = buffer.readByte();
   }

   @NotNull
   @Override
   public CustomPacketPayload.Type<TransfurEntityEventPacket> type() {
      return TYPE;
   }

   @Override
   public void write(RegistryFriendlyByteBuf buffer) {
      buffer.writeInt(this.entityId);
      buffer.writeByte(this.eventId);
   }

   @Override
   public CompletableFuture<Void> handle(IPayloadContext context, CompletableFuture<Level> levelFuture, Executor sidedExecutor) {
      if (context.flow().getReceptionSide() == LogicalSide.CLIENT) {
         return levelFuture.thenAccept(level -> ProcessTransfur.ifPlayerTransfurred(EntityUtil.playerOrNull(level.getEntity(this.entityId)), variant -> {
               variant.getChangedEntity().handleEntityEvent(this.eventId);
            }));
      } else {
         return CompletableFuture.failedFuture(this.makeIllegalSideException(context.flow().getReceptionSide(), LogicalSide.CLIENT));
      }
   }
}

package net.ltxprogrammer.changed.network.packet;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import net.ltxprogrammer.changed.Changed;
import net.ltxprogrammer.changed.network.ChangedPackets;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.neoforged.fml.LogicalSide;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.jetbrains.annotations.NotNull;

public class QueryTransfurPacket implements ChangedPacket {
   public static final CustomPacketPayload.Type<QueryTransfurPacket> TYPE = new CustomPacketPayload.Type<>(Changed.modResource("query_transfur"));
   private final List<Integer> changedForms;
   private static final ResourceLocation NO_FORM = Changed.modResource("no_form");

   public QueryTransfurPacket(List<Integer> changedForms) {
      this.changedForms = changedForms;
   }

   public QueryTransfurPacket(RegistryFriendlyByteBuf buffer) {
      this.changedForms = buffer.readList(FriendlyByteBuf::readVarInt);
   }

   @NotNull
   @Override
   public CustomPacketPayload.Type<QueryTransfurPacket> type() {
      return TYPE;
   }

   @Override
   public void write(RegistryFriendlyByteBuf buffer) {
      buffer.writeCollection(this.changedForms, FriendlyByteBuf::writeVarInt);
   }

   @Override
   public CompletableFuture<Void> handle(IPayloadContext context, CompletableFuture<Level> levelFuture, Executor sidedExecutor) {
      if (context.flow().getReceptionSide() == LogicalSide.SERVER) {
         return levelFuture.thenAccept(level -> {
            if (context.player() instanceof ServerPlayer sender) {
               SyncTransfurPacket.Builder builder = new SyncTransfurPacket.Builder();
               this.changedForms.forEach(id -> {
                  if (sender.level().getEntity(id) instanceof Player player) {
                     builder.addPlayer(player, false);
                  }
               });
               if (builder.worthSending()) {
                  ChangedPackets.sendToPlayer(sender, builder.build());
               }
            }
         });
      } else {
         return CompletableFuture.failedFuture(this.makeIllegalSideException(context.flow().getReceptionSide(), LogicalSide.SERVER));
      }
   }

   public static class Builder {
      private final List<Integer> changedForms = new ArrayList<>();

      public void addPlayer(Player player) {
         this.changedForms.add(player.getId());
      }

      public QueryTransfurPacket build() {
         return new QueryTransfurPacket(this.changedForms);
      }

      public static QueryTransfurPacket of(Player player) {
         QueryTransfurPacket.Builder builder = new QueryTransfurPacket.Builder();
         builder.addPlayer(player);
         return builder.build();
      }
   }
}

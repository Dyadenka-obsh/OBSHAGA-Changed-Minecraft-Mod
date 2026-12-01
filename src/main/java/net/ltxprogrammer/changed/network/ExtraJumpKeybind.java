package net.ltxprogrammer.changed.network;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import net.ltxprogrammer.changed.Changed;
import net.ltxprogrammer.changed.network.packet.ChangedPacket;
import net.ltxprogrammer.changed.process.ProcessTransfur;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.neoforged.fml.LogicalSide;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.jetbrains.annotations.NotNull;

public class ExtraJumpKeybind implements ChangedPacket {
   public static final CustomPacketPayload.Type<ExtraJumpKeybind> TYPE = new CustomPacketPayload.Type<>(Changed.modResource("extra_jump_keybind"));
   private static final Component CONTAINER_TITLE = Component.translatable("container.changed.extra_hands");

   public ExtraJumpKeybind() {
   }

   public ExtraJumpKeybind(RegistryFriendlyByteBuf buffer) {
   }

   @NotNull
   @Override
   public CustomPacketPayload.Type<ExtraJumpKeybind> type() {
      return TYPE;
   }

   @Override
   public void write(RegistryFriendlyByteBuf buffer) {
   }

   @Override
   public CompletableFuture<Void> handle(IPayloadContext context, CompletableFuture<Level> levelFuture, Executor sidedExecutor) {
      if (context.flow().getReceptionSide() == LogicalSide.SERVER) {
         return levelFuture.thenAccept(level -> {
            if (context.player() instanceof ServerPlayer sender) {
               ProcessTransfur.ifPlayerTransfurred(sender, (player, variant) -> {
                  if (variant.getJumpCharges() > 0) {
                     variant.decJumpCharges();
                     player.jumpFromGround();
                  }
               });
            }
         });
      } else {
         return CompletableFuture.failedFuture(this.makeIllegalSideException(context.flow().getReceptionSide(), LogicalSide.SERVER));
      }
   }
}

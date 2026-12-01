package net.ltxprogrammer.changed.network.packet;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import net.ltxprogrammer.changed.Changed;
import net.ltxprogrammer.changed.init.ChangedLatexTypes;
import net.ltxprogrammer.changed.world.LatexCoverState;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.level.Level;
import net.neoforged.fml.LogicalSide;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.jetbrains.annotations.NotNull;

public class LatexCoverUpdatePacket implements ChangedPacket {
   public static final CustomPacketPayload.Type<LatexCoverUpdatePacket> TYPE = new CustomPacketPayload.Type<>(Changed.modResource("latex_cover_update"));
   private final BlockPos pos;
   private final LatexCoverState latexCoverState;

   public LatexCoverUpdatePacket(BlockPos pos, LatexCoverState state) {
      this.pos = pos;
      this.latexCoverState = state;
   }

   public LatexCoverUpdatePacket(RegistryFriendlyByteBuf buffer) {
      this.pos = buffer.readBlockPos();
      this.latexCoverState = ChangedLatexTypes.getLatexCoverStateIDMap().byId(buffer.readVarInt());
   }

   @NotNull
   @Override
   public CustomPacketPayload.Type<LatexCoverUpdatePacket> type() {
      return TYPE;
   }

   @Override
   public void write(RegistryFriendlyByteBuf buffer) {
      buffer.writeBlockPos(this.pos);
      buffer.writeVarInt(ChangedLatexTypes.getLatexCoverStateIDMap().getId(this.latexCoverState));
   }

   @Override
   public CompletableFuture<Void> handle(IPayloadContext context, CompletableFuture<Level> levelFuture, Executor sidedExecutor) {
      if (context.flow().getReceptionSide() == LogicalSide.CLIENT) {
         return levelFuture.thenAccept(level -> LatexCoverState.setServerVerifiedAt(level, this.pos, this.latexCoverState, 19));
      } else {
         return CompletableFuture.failedFuture(this.makeIllegalSideException(context.flow().getReceptionSide(), LogicalSide.CLIENT));
      }
   }
}

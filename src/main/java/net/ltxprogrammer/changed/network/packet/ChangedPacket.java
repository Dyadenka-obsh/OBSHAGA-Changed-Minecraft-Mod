package net.ltxprogrammer.changed.network.packet;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.level.Level;
import net.neoforged.fml.LogicalSide;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public interface ChangedPacket extends CustomPacketPayload {
    void write(RegistryFriendlyByteBuf buffer);

    CompletableFuture<Void> handle(IPayloadContext context, CompletableFuture<Level> levelFuture, Executor sidedExecutor);

    default Exception makeIllegalSideException(LogicalSide receivedSide) {
        return new IllegalStateException("Packet received on " + receivedSide + " cannot be handled");
    }

    default Exception makeIllegalSideException(LogicalSide receivedSide, LogicalSide expectedSide) {
        return new IllegalStateException("Packet received on " + receivedSide + " cannot be handled. Expected to receive on " + expectedSide);
    }

    interface Handler<T extends ChangedPacket> {
        CompletableFuture<Void> accept(T packet, IPayloadContext context, CompletableFuture<Level> levelFuture, Executor sidedExecutor);
    }
}

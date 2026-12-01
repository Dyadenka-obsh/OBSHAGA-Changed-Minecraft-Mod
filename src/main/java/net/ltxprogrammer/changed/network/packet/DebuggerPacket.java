package net.ltxprogrammer.changed.network.packet;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.function.Function;
import net.ltxprogrammer.changed.Changed;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.jetbrains.annotations.NotNull;

public class DebuggerPacket implements ChangedPacket {
    public static final CustomPacketPayload.Type<DebuggerPacket> TYPE = new CustomPacketPayload.Type<>(Changed.modResource("debugger"));
    private final ResourceLocation identifier;
    private final DebuggerPacket.Payload payload;
    private static final Map<ResourceLocation, Function<RegistryFriendlyByteBuf, DebuggerPacket.Payload>> SUB_HANDLERS = new HashMap<>();

    public static void registerDebugPacket(ResourceLocation identifier, Function<RegistryFriendlyByteBuf, DebuggerPacket.Payload> packetReader) {
        SUB_HANDLERS.put(identifier, packetReader);
    }

    public DebuggerPacket(DebuggerPacket.Payload payload) {
        this.identifier = payload.getIdentifier();
        this.payload = payload;
    }

    public DebuggerPacket(RegistryFriendlyByteBuf buffer) {
        this.identifier = buffer.readResourceLocation();
        Function<RegistryFriendlyByteBuf, DebuggerPacket.Payload> reader = SUB_HANDLERS.get(this.identifier);
        if (reader == null) {
            throw new IllegalStateException("Unknown debugger packet identifier: " + this.identifier);
        }
        this.payload = reader.apply(buffer);
    }

    @NotNull
    @Override
    public CustomPacketPayload.Type<DebuggerPacket> type() {
        return TYPE;
    }

    @Override
    public void write(RegistryFriendlyByteBuf buffer) {
        buffer.writeResourceLocation(this.identifier);
        this.payload.write(buffer);
    }

    @Override
    public CompletableFuture<Void> handle(IPayloadContext context, CompletableFuture<Level> levelFuture, Executor sidedExecutor) {
        return this.payload.handle(context, levelFuture, sidedExecutor);
    }

    public static DebuggerPacket of(DebuggerPacket.Payload payload) {
        return new DebuggerPacket(payload);
    }

    public abstract static class Payload implements ChangedPacket {
        private final ResourceLocation identifier;

        public Payload(ResourceLocation identifier) {
            this.identifier = identifier;
        }

        public final ResourceLocation getIdentifier() {
            return this.identifier;
        }

        @NotNull
        @Override
        public CustomPacketPayload.Type<DebuggerPacket> type() {
            return TYPE;
        }

        public DebuggerPacket wrap() {
            return DebuggerPacket.of(this);
        }
    }
}

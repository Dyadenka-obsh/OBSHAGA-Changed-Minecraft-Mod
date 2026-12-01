package net.ltxprogrammer.changed.network.packet;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import net.ltxprogrammer.changed.Changed;
import net.ltxprogrammer.changed.util.UniversalDist;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.level.Level;
import net.neoforged.fml.LogicalSide;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.jetbrains.annotations.NotNull;

public class CustomLevelEventPacket implements ChangedPacket {
    public static final CustomPacketPayload.Type<CustomLevelEventPacket> TYPE = new CustomPacketPayload.Type<>(Changed.modResource("custom_level_event"));
    private final int type;
    private final BlockPos pos;
    private final int data;
    private final boolean globalEvent;

    public CustomLevelEventPacket(int type, BlockPos pos, int data, boolean globalEvent) {
        this.type = type;
        this.pos = pos;
        this.data = data;
        this.globalEvent = globalEvent;
    }

    public CustomLevelEventPacket(RegistryFriendlyByteBuf buffer) {
        this.type = buffer.readInt();
        this.pos = buffer.readBlockPos();
        this.data = buffer.readInt();
        this.globalEvent = buffer.readBoolean();
    }

    @NotNull
    @Override
    public CustomPacketPayload.Type<CustomLevelEventPacket> type() {
        return TYPE;
    }

    public boolean isGlobalEvent() {
        return this.globalEvent;
    }

    @Override
    public void write(RegistryFriendlyByteBuf buffer) {
        buffer.writeInt(this.type);
        buffer.writeBlockPos(this.pos);
        buffer.writeInt(this.data);
        buffer.writeBoolean(this.globalEvent);
    }

    @Override
    public CompletableFuture<Void> handle(IPayloadContext context, CompletableFuture<Level> levelFuture, Executor sidedExecutor) {
        if (context.flow().getReceptionSide() == LogicalSide.CLIENT) {
            return levelFuture.thenAccept(level -> UniversalDist.getLevelExtension(level).customLevelEvent(level, this.type, this.pos, this.data));
        } else {
            return CompletableFuture.failedFuture(this.makeIllegalSideException(context.flow().getReceptionSide(), LogicalSide.CLIENT));
        }
    }
}

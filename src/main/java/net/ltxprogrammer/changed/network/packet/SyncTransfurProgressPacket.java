package net.ltxprogrammer.changed.network.packet;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import net.ltxprogrammer.changed.Changed;
import net.ltxprogrammer.changed.process.ProcessTransfur;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.neoforged.fml.LogicalSide;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.jetbrains.annotations.NotNull;

public class SyncTransfurProgressPacket implements ChangedPacket {
    public static final CustomPacketPayload.Type<SyncTransfurProgressPacket> TYPE = new CustomPacketPayload.Type<>(Changed.modResource("sync_transfur_progress"));
    private final int id;
    private final float progress;

    public SyncTransfurProgressPacket(int id, float progress) {
        this.id = id;
        this.progress = progress;
    }

    public SyncTransfurProgressPacket(RegistryFriendlyByteBuf buffer) {
        this.id = buffer.readVarInt();
        this.progress = buffer.readFloat();
    }

    @NotNull
    @Override
    public CustomPacketPayload.Type<SyncTransfurProgressPacket> type() {
        return TYPE;
    }

    @Override
    public void write(RegistryFriendlyByteBuf buffer) {
        buffer.writeVarInt(this.id);
        buffer.writeFloat(this.progress);
    }

    @Override
    public CompletableFuture<Void> handle(IPayloadContext context, CompletableFuture<Level> levelFuture, Executor sidedExecutor) {
        if (context.flow().getReceptionSide() == LogicalSide.CLIENT) {
            return levelFuture.thenAccept(level -> {
                if (level.getEntity(this.id) instanceof Player player) {
                    float oldProgress = ProcessTransfur.getPlayerTransfurProgress(player);
                    if (!(Math.abs(oldProgress - this.progress) < 0.02F)) {
                        ProcessTransfur.setPlayerTransfurProgress(player, this.progress);
                    }
                }
            });
        } else {
            return CompletableFuture.failedFuture(this.makeIllegalSideException(context.flow().getReceptionSide(), LogicalSide.CLIENT));
        }
    }
}

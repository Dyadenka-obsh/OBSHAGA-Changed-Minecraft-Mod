package net.ltxprogrammer.changed.network.packet;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import net.ltxprogrammer.changed.Changed;
import net.ltxprogrammer.changed.entity.PathFinderMobDataExtension;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.level.Level;
import net.neoforged.fml.LogicalSide;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.jetbrains.annotations.NotNull;

public class AssimilatedEntitySyncPacket implements ChangedPacket {
    public static final CustomPacketPayload.Type<AssimilatedEntitySyncPacket> TYPE = new CustomPacketPayload.Type<>(Changed.modResource("assimilated_entity_sync"));
    private final int entityId;
    private final boolean assimilated;

    public AssimilatedEntitySyncPacket(int entityId, boolean assimilated) {
        this.entityId = entityId;
        this.assimilated = assimilated;
    }

    public AssimilatedEntitySyncPacket(RegistryFriendlyByteBuf buffer) {
        this.entityId = buffer.readInt();
        this.assimilated = buffer.readBoolean();
    }

    @NotNull
    @Override
    public CustomPacketPayload.Type<AssimilatedEntitySyncPacket> type() {
        return TYPE;
    }

    @Override
    public void write(RegistryFriendlyByteBuf buffer) {
        buffer.writeInt(this.entityId);
        buffer.writeBoolean(this.assimilated);
    }

    @Override
    public CompletableFuture<Void> handle(IPayloadContext context, CompletableFuture<Level> levelFuture, Executor sidedExecutor) {
        if (context.flow().getReceptionSide() == LogicalSide.CLIENT) {
            return levelFuture.thenAccept(level -> {
                if (level.getEntity(this.entityId) instanceof PathFinderMobDataExtension ext) {
                    ext.markAsLatexAssimilated(this.assimilated);
                } else {
                    throw new IllegalStateException("Entity is not a living entity");
                }
            });
        } else {
            return CompletableFuture.failedFuture(this.makeIllegalSideException(context.flow().getReceptionSide(), LogicalSide.CLIENT));
        }
    }
}

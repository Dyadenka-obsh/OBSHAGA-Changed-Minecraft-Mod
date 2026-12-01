package net.ltxprogrammer.changed.network.packet;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import net.ltxprogrammer.changed.Changed;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.neoforged.fml.LogicalSide;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.jetbrains.annotations.NotNull;

public class MountTransfurPacket implements ChangedPacket {
    public static final CustomPacketPayload.Type<MountTransfurPacket> TYPE = new CustomPacketPayload.Type<>(Changed.modResource("mount_transfur"));
    private final int entity;
    private final int mount;

    public MountTransfurPacket(int entity, int mount) {
        this.entity = entity;
        this.mount = mount;
    }

    public MountTransfurPacket(RegistryFriendlyByteBuf buffer) {
        this.entity = buffer.readVarInt();
        this.mount = buffer.readVarInt();
    }

    @NotNull
    @Override
    public CustomPacketPayload.Type<MountTransfurPacket> type() {
        return TYPE;
    }

    @Override
    public void write(RegistryFriendlyByteBuf buffer) {
        buffer.writeVarInt(this.entity);
        buffer.writeVarInt(this.mount);
    }

    @Override
    public CompletableFuture<Void> handle(IPayloadContext context, CompletableFuture<Level> levelFuture, Executor sidedExecutor) {
        if (context.flow().getReceptionSide() == LogicalSide.CLIENT) {
            return levelFuture.thenAccept(level -> {
                Entity rider = level.getEntity(this.entity);
                if (rider == null) {
                    return;
                }
                if (this.entity == this.mount) {
                    rider.stopRiding();
                } else {
                    Entity target = level.getEntity(this.mount);
                    if (target != null) {
                        rider.startRiding(target);
                    }
                }
            });
        } else {
            return CompletableFuture.failedFuture(this.makeIllegalSideException(context.flow().getReceptionSide(), LogicalSide.CLIENT));
        }
    }
}

package net.ltxprogrammer.changed.network.packet;

import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import net.ltxprogrammer.changed.Changed;
import net.ltxprogrammer.changed.block.entity.SeatableBlockEntity;
import net.ltxprogrammer.changed.entity.SeatEntity;
import net.ltxprogrammer.changed.init.ChangedEntities;
import net.ltxprogrammer.changed.network.ChangedPackets;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.neoforged.fml.LogicalSide;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.jetbrains.annotations.NotNull;

public class SeatEntityInfoPacket implements ChangedPacket {
    public static final CustomPacketPayload.Type<SeatEntityInfoPacket> TYPE = new CustomPacketPayload.Type<>(Changed.modResource("seat_entity_info"));
    private final BlockPos position;
    private final Optional<Integer> id;

    public SeatEntityInfoPacket(BlockPos position) {
        this.position = position;
        this.id = Optional.empty();
    }

    public SeatEntityInfoPacket(SeatEntity entity) {
        this.position = entity.getAttachedBlockPos();
        this.id = Optional.of(entity.getId());
    }

    public SeatEntityInfoPacket(RegistryFriendlyByteBuf buffer) {
        this.position = buffer.readBlockPos();
        this.id = buffer.readOptional(FriendlyByteBuf::readInt);
    }

    @NotNull
    @Override
    public CustomPacketPayload.Type<SeatEntityInfoPacket> type() {
        return TYPE;
    }

    @Override
    public void write(RegistryFriendlyByteBuf buffer) {
        buffer.writeBlockPos(this.position);
        buffer.writeOptional(this.id, FriendlyByteBuf::writeInt);
    }

    @Override
    public CompletableFuture<Void> handle(IPayloadContext context, CompletableFuture<Level> levelFuture, Executor sidedExecutor) {
        if (context.flow().getReceptionSide() == LogicalSide.CLIENT) {
            return levelFuture.thenAccept(level -> {
                if (level.getBlockEntity(this.position) instanceof SeatableBlockEntity seat) {
                    this.id.ifPresentOrElse(id -> {
                        if (seat.getEntityHolder() != null) {
                            seat.getEntityHolder().setId(id);
                        } else {
                            SeatEntity entity = ChangedEntities.SEAT_ENTITY.get().create(level);
                            if (entity != null) {
                                entity.setId(id);
                                seat.setEntityHolder(entity);
                            }
                        }
                    }, () -> seat.setEntityHolder(null));
                } else {
                    throw new IllegalArgumentException("Entity at " + this.position + " is not a seat");
                }
            });
        } else {
            if (context.player() instanceof ServerPlayer sender) {
                SeatEntityInfoPacket response;
                if (sender.level().getBlockEntity(this.position) instanceof SeatableBlockEntity seat && seat.getEntityHolder() != null) {
                    response = new SeatEntityInfoPacket(seat.getEntityHolder());
                } else {
                    response = new SeatEntityInfoPacket(this.position);
                }
                ChangedPackets.sendToPlayer(sender, response);
            }
            return CompletableFuture.completedFuture(null);
        }
    }
}

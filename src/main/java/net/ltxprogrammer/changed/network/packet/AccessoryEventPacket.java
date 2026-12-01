package net.ltxprogrammer.changed.network.packet;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import net.ltxprogrammer.changed.Changed;
import net.ltxprogrammer.changed.data.AccessorySlotType;
import net.ltxprogrammer.changed.data.AccessorySlots;
import net.ltxprogrammer.changed.init.ChangedRegistry;
import net.ltxprogrammer.changed.network.ChangedPackets;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.neoforged.fml.LogicalSide;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.jetbrains.annotations.NotNull;

public class AccessoryEventPacket implements ChangedPacket {
    public static final CustomPacketPayload.Type<AccessoryEventPacket> TYPE = new CustomPacketPayload.Type<>(Changed.modResource("accessory_event"));
    private final int entityId;
    private final AccessorySlotType slotType;
    private final int eventId;

    public AccessoryEventPacket(int entityId, AccessorySlotType slotType, int eventId) {
        this.entityId = entityId;
        this.slotType = slotType;
        this.eventId = eventId;
    }

    public AccessoryEventPacket(RegistryFriendlyByteBuf buffer) {
        this.entityId = buffer.readInt();
        this.slotType = ChangedRegistry.ACCESSORY_SLOTS.readRegistryObject(buffer);
        this.eventId = buffer.readInt();
    }

    @NotNull
    @Override
    public CustomPacketPayload.Type<AccessoryEventPacket> type() {
        return TYPE;
    }

    @Override
    public void write(RegistryFriendlyByteBuf buffer) {
        buffer.writeInt(this.entityId);
        ChangedRegistry.ACCESSORY_SLOTS.writeRegistryObject(buffer, this.slotType);
        buffer.writeInt(this.eventId);
    }

    @Override
    public CompletableFuture<Void> handle(IPayloadContext context, CompletableFuture<Level> levelFuture, Executor sidedExecutor) {
        if (context.flow().getReceptionSide() == LogicalSide.CLIENT) {
            return levelFuture.thenAccept(level -> {
                if (level.getEntity(this.entityId) instanceof LivingEntity livingEntity) {
                    AccessorySlots.getForEntity(livingEntity)
                        .flatMap(slots -> slots.getItem(this.slotType))
                        .ifPresent(itemStack -> this.slotType.handleEvent(livingEntity, itemStack, this.eventId));
                } else {
                    throw new IllegalStateException("Entity is not a living entity");
                }
            });
        } else {
            if (context.player() instanceof ServerPlayer entity) {
                AccessorySlots.getForEntity(entity)
                    .flatMap(slots -> slots.getItem(this.slotType))
                    .ifPresent(itemStack -> this.slotType.handleEvent(entity, itemStack, this.eventId));
                ChangedPackets.sendToPlayersTrackingEntityAndSelf(entity, this);
            }
            return CompletableFuture.completedFuture(null);
        }
    }
}

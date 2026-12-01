package net.ltxprogrammer.changed.network.packet;

import com.mojang.datafixers.util.Either;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import net.ltxprogrammer.changed.Changed;
import net.ltxprogrammer.changed.data.AccessorySlotType;
import net.ltxprogrammer.changed.data.AccessorySlots;
import net.ltxprogrammer.changed.util.UniversalDist;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.fml.LogicalSide;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.jetbrains.annotations.NotNull;

public class AccessorySyncPacket implements ChangedPacket {
    public static final CustomPacketPayload.Type<AccessorySyncPacket> TYPE = new CustomPacketPayload.Type<>(Changed.modResource("accessory_sync"));
    private final int entityId;
    private final boolean partial;
    private final AccessorySlots slots;
    private ItemStack carryRequest = null;

    public AccessorySyncPacket(int entityId, AccessorySlots slots) {
        this.entityId = entityId;
        this.partial = false;
        this.slots = slots;
    }

    public AccessorySyncPacket(int entityId, ItemStack carryRequest) {
        this.entityId = entityId;
        this.partial = false;
        this.slots = AccessorySlots.DUMMY;
        this.carryRequest = carryRequest;
    }

    public AccessorySyncPacket(int entityId, Map<AccessorySlotType, ItemStack> slots) {
        this.entityId = entityId;
        this.partial = true;
        this.slots = new AccessorySlots(null);
        this.slots.initialize(slots::containsKey, ignored -> {});
        slots.forEach(this.slots::setItem);
    }

    public AccessorySyncPacket(RegistryFriendlyByteBuf buffer) {
        this.entityId = buffer.readInt();
        this.partial = buffer.readBoolean();
        this.slots = new AccessorySlots(null);
        if (buffer.readBoolean()) {
            this.slots.readNetwork(buffer);
        } else {
            this.carryRequest = ItemStack.OPTIONAL_STREAM_CODEC.decode(buffer);
        }
    }

    @NotNull
    @Override
    public CustomPacketPayload.Type<AccessorySyncPacket> type() {
        return TYPE;
    }

    @Override
    public void write(RegistryFriendlyByteBuf buffer) {
        buffer.writeInt(this.entityId);
        buffer.writeBoolean(this.partial);
        if (this.carryRequest == null) {
            buffer.writeBoolean(true);
            this.slots.writeNetwork(buffer);
        } else {
            buffer.writeBoolean(false);
            ItemStack.OPTIONAL_STREAM_CODEC.encode(buffer, this.carryRequest);
        }
    }

    @Override
    public CompletableFuture<Void> handle(IPayloadContext context, CompletableFuture<Level> levelFuture, Executor sidedExecutor) {
        if (context.flow().getReceptionSide() == LogicalSide.CLIENT) {
            return levelFuture.thenAccept(level -> {
                if (level.getEntity(this.entityId) instanceof LivingEntity livingEntity) {
                    AccessorySlots.getForEntity(livingEntity).ifPresent(accessorySlots -> accessorySlots.setAll(this.slots, !this.partial));
                } else {
                    throw new IllegalStateException("Entity is not a living entity");
                }
            });
        } else {
            if (context.player() instanceof ServerPlayer sender) {
                return levelFuture.thenAccept(
                    level -> UniversalDist.openAccessoryAccessMenu(sender, this.carryRequest == null ? ItemStack.EMPTY : this.carryRequest)
                );
            } else {
                return CompletableFuture.failedFuture(new IllegalStateException("Sender is null (Shouldn't be possible)"));
            }
        }
    }
}

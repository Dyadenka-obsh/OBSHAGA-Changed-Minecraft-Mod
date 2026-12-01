package net.ltxprogrammer.changed.network.packet;

import com.mojang.datafixers.util.Pair;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import net.ltxprogrammer.changed.Changed;
import net.ltxprogrammer.changed.entity.TransfurCause;
import net.ltxprogrammer.changed.entity.TransfurContext;
import net.ltxprogrammer.changed.entity.variant.TransfurVariant;
import net.ltxprogrammer.changed.entity.variant.TransfurVariantInstance;
import net.ltxprogrammer.changed.init.ChangedRegistry;
import net.ltxprogrammer.changed.network.ChangedPackets;
import net.ltxprogrammer.changed.process.ProcessTransfur;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.neoforged.fml.LogicalSide;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.jetbrains.annotations.NotNull;

public class SyncTransfurPacket implements ChangedPacket {
    public static final CustomPacketPayload.Type<SyncTransfurPacket> TYPE = new CustomPacketPayload.Type<>(Changed.modResource("sync_transfur"));
    private final Map<Integer, SyncTransfurPacket.Listing> changedForms;

    public SyncTransfurPacket(Map<Integer, SyncTransfurPacket.Listing> changedForms) {
        this.changedForms = changedForms;
    }

    public SyncTransfurPacket(RegistryFriendlyByteBuf buffer) {
        this.changedForms = new HashMap<>();
        buffer.readList(next -> new Pair<>(next.readVarInt(), SyncTransfurPacket.Listing.fromStream(next)))
            .forEach(pair -> this.changedForms.put(pair.getFirst(), pair.getSecond()));
    }

    @NotNull
    @Override
    public CustomPacketPayload.Type<SyncTransfurPacket> type() {
        return TYPE;
    }

    @Override
    public void write(RegistryFriendlyByteBuf buffer) {
        buffer.writeCollection(this.changedForms.entrySet(), (next, form) -> {
            next.writeVarInt(form.getKey());
            form.getValue().toStream(next);
        });
    }

    @Override
    public CompletableFuture<Void> handle(IPayloadContext context, CompletableFuture<Level> levelFuture, Executor sidedExecutor) {
        if (context.flow().getReceptionSide() == LogicalSide.CLIENT) {
            return levelFuture.thenAccept(level -> this.changedForms.forEach((id, listing) -> {
                if (level.getEntity(id) instanceof Player player) {
                    TransfurVariant<?> listingVariant = ChangedRegistry.TRANSFUR_VARIANT.getValue(listing.form);
                    TransfurVariantInstance<?> variant = ProcessTransfur.setPlayerTransfurVariant(
                        player, listingVariant, TransfurContext.hazard(listing.cause), listing.progress, listing.temporaryFromSuit
                    );
                    if (variant != null) {
                        variant.load(listing.data);
                    }
                } else {
                    Changed.LOGGER.warn("Failed to find player specified in SyncTransfurPacket, {}", id);
                }
            }));
        } else {
            if (context.player() instanceof ServerPlayer sender) {
                SyncTransfurPacket.Listing senderListing = this.changedForms.get(sender.getId());
                if (senderListing != null) {
                    ChangedPackets.sendToAllPlayers(new SyncTransfurPacket(Map.of(sender.getId(), senderListing)));
                }
            }
            return CompletableFuture.completedFuture(null);
        }
    }

    public static class Builder {
        private final Map<Integer, SyncTransfurPacket.Listing> changedForms = new HashMap<>();

        public void addPlayer(Player player, boolean excludeNormal) {
            ProcessTransfur.ifPlayerTransfurred(
                player,
                variant -> this.changedForms.put(
                    player.getId(),
                    new SyncTransfurPacket.Listing(
                        ChangedRegistry.TRANSFUR_VARIANT.getID(variant.getParent()),
                        variant.transfurContext.cause(),
                        variant.transfurProgression,
                        variant.isTemporaryFromSuit(),
                        variant.save()
                    )
                ),
                () -> {
                    if (!excludeNormal) {
                        this.changedForms.put(player.getId(), new SyncTransfurPacket.Listing(-1, TransfurCause.DEFAULT, 0.0F, false, new CompoundTag()));
                    }
                }
            );
        }

        public boolean worthSending() {
            return !this.changedForms.isEmpty();
        }

        public SyncTransfurPacket build() {
            return new SyncTransfurPacket(this.changedForms);
        }

        public static SyncTransfurPacket of(Player player) {
            SyncTransfurPacket.Builder builder = new SyncTransfurPacket.Builder();
            builder.addPlayer(player, false);
            return builder.build();
        }
    }

    public record Listing(int form, TransfurCause cause, float progress, boolean temporaryFromSuit, CompoundTag data) {
        static SyncTransfurPacket.Listing fromStream(FriendlyByteBuf buf) {
            return new SyncTransfurPacket.Listing(
                buf.readInt(), buf.readEnum(TransfurCause.class), buf.readFloat(), buf.readBoolean(), (CompoundTag) buf.readNbt(NbtAccounter.unlimitedHeap())
            );
        }

        void toStream(FriendlyByteBuf buf) {
            buf.writeInt(this.form);
            buf.writeEnum(this.cause);
            buf.writeFloat(this.progress);
            buf.writeBoolean(this.temporaryFromSuit);
            buf.writeNbt(this.data);
        }
    }
}

package net.ltxprogrammer.changed.network.packet;

import com.mojang.datafixers.util.Pair;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import net.ltxprogrammer.changed.Changed;
import net.ltxprogrammer.changed.entity.PlayerDataExtension;
import net.ltxprogrammer.changed.entity.PlayerMoverInstance;
import net.ltxprogrammer.changed.init.ChangedRegistry;
import net.ltxprogrammer.changed.network.ChangedPackets;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.neoforged.fml.LogicalSide;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.jetbrains.annotations.NotNull;

public class SyncMoversPacket implements ChangedPacket {
    public static final CustomPacketPayload.Type<SyncMoversPacket> TYPE = new CustomPacketPayload.Type<>(Changed.modResource("sync_movers"));
    private final Map<Integer, SyncMoversPacket.Listing> movers;

    public SyncMoversPacket(@NotNull Map<Integer, SyncMoversPacket.Listing> movers) {
        this.movers = movers;
    }

    public SyncMoversPacket(RegistryFriendlyByteBuf buffer) {
        this.movers = new HashMap<>();
        buffer.readList(next -> new Pair<>(next.readVarInt(), SyncMoversPacket.Listing.fromStream(next)))
            .forEach(pair -> this.movers.put(pair.getFirst(), pair.getSecond()));
    }

    @NotNull
    @Override
    public CustomPacketPayload.Type<SyncMoversPacket> type() {
        return TYPE;
    }

    @Override
    public void write(RegistryFriendlyByteBuf buffer) {
        buffer.writeCollection(this.movers.entrySet(), (next, form) -> {
            next.writeVarInt(form.getKey());
            form.getValue().toStream(next);
        });
    }

    @Override
    public CompletableFuture<Void> handle(IPayloadContext context, CompletableFuture<Level> levelFuture, Executor sidedExecutor) {
        if (context.flow().getReceptionSide() == LogicalSide.CLIENT) {
            return levelFuture.thenAccept(level -> this.movers.forEach((id, listing) -> {
                if (level.getEntity(id) instanceof PlayerDataExtension ext) {
                    ext.setPlayerMoverType(listing.mover == -1 ? null : ChangedRegistry.PLAYER_MOVER.getValue(listing.mover));
                    PlayerMoverInstance<?> mover = ext.getPlayerMover();
                    if (mover != null) {
                        mover.readFrom(listing.data);
                    }
                }
            }));
        } else {
            if (context.player() instanceof ServerPlayer) {
                ChangedPackets.sendToAllPlayers(this);
            }
            return CompletableFuture.completedFuture(null);
        }
    }

    public static class Builder {
        private final Map<Integer, SyncMoversPacket.Listing> movers = new HashMap<>();

        public void addPlayer(Player player, boolean excludeNormal) {
            if (player instanceof PlayerDataExtension ext && ext.getPlayerMover() != null) {
                CompoundTag tag = new CompoundTag();
                ext.getPlayerMover().saveTo(tag);
                this.movers.put(player.getId(), new SyncMoversPacket.Listing(ChangedRegistry.PLAYER_MOVER.getID(ext.getPlayerMover().parent), tag));
                return;
            }
            if (!excludeNormal) {
                this.movers.put(player.getId(), new SyncMoversPacket.Listing(-1, new CompoundTag()));
            }
        }

        public boolean worthSending() {
            return !this.movers.isEmpty();
        }

        public SyncMoversPacket build() {
            return new SyncMoversPacket(this.movers);
        }

        public static SyncMoversPacket of(Player player, boolean excludeNormal) {
            SyncMoversPacket.Builder builder = new SyncMoversPacket.Builder();
            builder.addPlayer(player, excludeNormal);
            return builder.build();
        }
    }

    public record Listing(int mover, CompoundTag data) {
        static SyncMoversPacket.Listing fromStream(FriendlyByteBuf buf) {
            return new SyncMoversPacket.Listing(buf.readInt(), buf.readNbt());
        }

        void toStream(FriendlyByteBuf buf) {
            buf.writeInt(this.mover);
            buf.writeNbt(this.data);
        }
    }
}

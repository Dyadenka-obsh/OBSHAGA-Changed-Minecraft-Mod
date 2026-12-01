package net.ltxprogrammer.changed.network.packet;

import com.mojang.datafixers.util.Pair;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import net.ltxprogrammer.changed.Changed;
import net.ltxprogrammer.changed.entity.BasicPlayerInfo;
import net.ltxprogrammer.changed.entity.PlayerDataExtension;
import net.ltxprogrammer.changed.network.ChangedPackets;
import net.ltxprogrammer.changed.util.UniversalDist;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.neoforged.fml.LogicalSide;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.jetbrains.annotations.NotNull;

public class BasicPlayerInfoPacket implements ChangedPacket {
    public static final CustomPacketPayload.Type<BasicPlayerInfoPacket> TYPE = new CustomPacketPayload.Type<>(Changed.modResource("basic_player_info"));
    public static final BasicPlayerInfoPacket EMPTY = new BasicPlayerInfoPacket(Map.of());
    private final Map<Integer, BasicPlayerInfo> playerInfos;

    public BasicPlayerInfoPacket(Map<Integer, BasicPlayerInfo> playerInfos) {
        this.playerInfos = playerInfos;
    }

    public BasicPlayerInfoPacket(RegistryFriendlyByteBuf buffer) {
        this.playerInfos = new HashMap<>();
        buffer.readList(next -> new Pair<>(next.readVarInt(), new BasicPlayerInfo(next.readNbt())))
            .forEach(pair -> this.playerInfos.put(pair.getFirst(), pair.getSecond()));
    }

    @NotNull
    @Override
    public CustomPacketPayload.Type<BasicPlayerInfoPacket> type() {
        return TYPE;
    }

    @Override
    public void write(RegistryFriendlyByteBuf buffer) {
        buffer.writeCollection(this.playerInfos.entrySet(), (next, form) -> {
            next.writeVarInt(form.getKey());
            CompoundTag bpiTag = new CompoundTag();
            form.getValue().save(bpiTag);
            next.writeNbt(bpiTag);
        });
    }

    @Override
    public CompletableFuture<Void> handle(IPayloadContext context, CompletableFuture<Level> levelFuture, Executor sidedExecutor) {
        if (context.flow().getReceptionSide() == LogicalSide.CLIENT) {
            return levelFuture.thenAccept(level -> {
                Player localPlayer = UniversalDist.getLocalPlayer();
                if (!this.playerInfos.isEmpty()) {
                    this.playerInfos.forEach((id, listing) -> {
                        Entity entity = level.getEntity(id);
                        if (entity instanceof PlayerDataExtension extx && entity != localPlayer) {
                            extx.getBasicPlayerInfo().copyFrom(listing);
                        }
                    });
                } else if (localPlayer != null) {
                    ChangedPackets.sendToServer(BasicPlayerInfoPacket.Builder.of(localPlayer));
                }
            });
        } else {
            if (context.player() instanceof ServerPlayer sender && sender instanceof PlayerDataExtension ext && this.playerInfos.containsKey(sender.getId())) {
                BasicPlayerInfo received = this.playerInfos.get(sender.getId());
                ext.getBasicPlayerInfo().copyFrom(received);
                ChangedPackets.sendToPlayersTrackingEntity(sender, new BasicPlayerInfoPacket(Map.of(sender.getId(), received)));
            }
            return CompletableFuture.completedFuture(null);
        }
    }

    public static class Builder {
        private final Map<Integer, BasicPlayerInfo> playerInfos = new HashMap<>();

        public void addPlayer(Player player) {
            if (player instanceof PlayerDataExtension ext) {
                this.playerInfos.put(player.getId(), ext.getBasicPlayerInfo());
            }
        }

        public boolean worthSending() {
            return !this.playerInfos.isEmpty();
        }

        public BasicPlayerInfoPacket build() {
            return new BasicPlayerInfoPacket(this.playerInfos);
        }

        public static BasicPlayerInfoPacket of(Player player) {
            BasicPlayerInfoPacket.Builder builder = new BasicPlayerInfoPacket.Builder();
            builder.addPlayer(player);
            return builder.build();
        }
    }
}

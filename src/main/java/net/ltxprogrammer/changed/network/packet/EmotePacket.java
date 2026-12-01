package net.ltxprogrammer.changed.network.packet;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import net.ltxprogrammer.changed.Changed;
import net.ltxprogrammer.changed.entity.Emote;
import net.ltxprogrammer.changed.process.ProcessEmote;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.neoforged.fml.LogicalSide;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.jetbrains.annotations.NotNull;

public class EmotePacket implements ChangedPacket {
    public static final CustomPacketPayload.Type<EmotePacket> TYPE = new CustomPacketPayload.Type<>(Changed.modResource("emote"));
    private final int entity;
    private final Emote emote;

    public EmotePacket(int entity, Emote emote) {
        this.entity = entity;
        this.emote = emote;
    }

    public EmotePacket(RegistryFriendlyByteBuf buffer) {
        this.entity = buffer.readVarInt();
        this.emote = Emote.values()[buffer.readInt()];
    }

    @NotNull
    @Override
    public CustomPacketPayload.Type<EmotePacket> type() {
        return TYPE;
    }

    @Override
    public void write(RegistryFriendlyByteBuf buffer) {
        buffer.writeVarInt(this.entity);
        buffer.writeInt(this.emote.ordinal());
    }

    @Override
    public CompletableFuture<Void> handle(IPayloadContext context, CompletableFuture<Level> levelFuture, Executor sidedExecutor) {
        if (context.flow().getReceptionSide() == LogicalSide.CLIENT) {
            return levelFuture.thenAccept(level -> {
                if (level.getEntity(this.entity) instanceof Player player) {
                    ProcessEmote.playerEmote(player, this.emote);
                }
            });
        } else {
            return CompletableFuture.failedFuture(this.makeIllegalSideException(context.flow().getReceptionSide(), LogicalSide.CLIENT));
        }
    }
}

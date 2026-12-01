package net.ltxprogrammer.changed.network.packet;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import net.ltxprogrammer.changed.Changed;
import net.ltxprogrammer.changed.util.UniversalDist;
import net.ltxprogrammer.changed.world.inventory.UpdateableMenu;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.neoforged.fml.LogicalSide;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.jetbrains.annotations.NotNull;

public class MenuUpdatePacket implements ChangedPacket {
    public static final CustomPacketPayload.Type<MenuUpdatePacket> TYPE = new CustomPacketPayload.Type<>(Changed.modResource("menu_update"));
    private final int containerId;
    private final CompoundTag payload;

    public MenuUpdatePacket(int containerId, CompoundTag payload) {
        this.containerId = containerId;
        this.payload = payload;
    }

    public MenuUpdatePacket(RegistryFriendlyByteBuf byteBuf) {
        this.containerId = byteBuf.readInt();
        this.payload = byteBuf.readNbt();
    }

    @NotNull
    @Override
    public CustomPacketPayload.Type<MenuUpdatePacket> type() {
        return TYPE;
    }

    @Override
    public void write(RegistryFriendlyByteBuf buffer) {
        buffer.writeInt(this.containerId);
        buffer.writeNbt(this.payload);
    }

    @Override
    public CompletableFuture<Void> handle(IPayloadContext context, CompletableFuture<Level> levelFuture, Executor sidedExecutor) {
        if (context.flow().getReceptionSide() == LogicalSide.CLIENT) {
            return levelFuture.thenAccept(level -> {
                Player player = UniversalDist.getLocalPlayer();
                if (player != null
                    && player.containerMenu != null
                    && player.containerMenu.containerId == this.containerId
                    && player.containerMenu instanceof UpdateableMenu updateableMenu) {
                    updateableMenu.update(this.payload, context.flow().getReceptionSide(), null);
                }
            });
        } else {
            return levelFuture.thenAccept(level -> {
                if (context.player() instanceof ServerPlayer player
                    && player.containerMenu instanceof UpdateableMenu updateableMenu
                    && player.containerMenu.containerId == this.containerId) {
                    updateableMenu.update(this.payload, context.flow().getReceptionSide(), player);
                }
            });
        }
    }
}

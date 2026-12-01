package net.ltxprogrammer.changed.network.packet;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import net.ltxprogrammer.changed.Changed;
import net.ltxprogrammer.changed.entity.PlayerDataExtension;
import net.ltxprogrammer.changed.util.CameraUtil;
import net.ltxprogrammer.changed.util.UniversalDist;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.level.Level;
import net.neoforged.fml.LogicalSide;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.jetbrains.annotations.NotNull;

public class TugCameraPacket implements ChangedPacket {
    public static final CustomPacketPayload.Type<TugCameraPacket> TYPE = new CustomPacketPayload.Type<>(Changed.modResource("tug_camera"));
    private final CameraUtil.TugData tug;

    public TugCameraPacket(CameraUtil.TugData tug) {
        this.tug = tug;
    }

    public TugCameraPacket(RegistryFriendlyByteBuf buffer) {
        this.tug = CameraUtil.TugData.readFromBuffer(buffer);
    }

    @NotNull
    @Override
    public CustomPacketPayload.Type<TugCameraPacket> type() {
        return TYPE;
    }

    @Override
    public void write(RegistryFriendlyByteBuf buffer) {
        this.tug.writeToBuffer(buffer);
    }

    @Override
    public CompletableFuture<Void> handle(IPayloadContext context, CompletableFuture<Level> levelFuture, Executor sidedExecutor) {
        if (context.flow().getReceptionSide() == LogicalSide.CLIENT) {
            return levelFuture.thenAccept(level -> {
                if (UniversalDist.getLocalPlayer() instanceof PlayerDataExtension ext) {
                    ext.setTugData(this.tug);
                }
            });
        } else {
            return CompletableFuture.failedFuture(this.makeIllegalSideException(context.flow().getReceptionSide(), LogicalSide.CLIENT));
        }
    }
}

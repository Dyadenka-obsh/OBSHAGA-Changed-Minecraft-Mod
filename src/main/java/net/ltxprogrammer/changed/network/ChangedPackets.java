package net.ltxprogrammer.changed.network;

import java.util.concurrent.CompletableFuture;
import java.util.function.Function;
import net.ltxprogrammer.changed.Changed;
import net.ltxprogrammer.changed.block.CustomFallable;
import net.ltxprogrammer.changed.entity.AccessoryEntities;
import net.ltxprogrammer.changed.network.ExtraJumpKeybind;
import net.ltxprogrammer.changed.network.VariantAbilityActivate;
import net.ltxprogrammer.changed.network.packet.AbilityPayloadPacket;
import net.ltxprogrammer.changed.network.packet.AccessoryEventPacket;
import net.ltxprogrammer.changed.network.packet.AccessorySyncPacket;
import net.ltxprogrammer.changed.network.packet.AnimationEventPacket;
import net.ltxprogrammer.changed.network.packet.AssimilatedEntitySyncPacket;
import net.ltxprogrammer.changed.network.packet.BasicPlayerInfoPacket;
import net.ltxprogrammer.changed.network.packet.ChangedPacket;
import net.ltxprogrammer.changed.network.packet.CustomLevelEventPacket;
import net.ltxprogrammer.changed.network.packet.DebuggerPacket;
import net.ltxprogrammer.changed.network.packet.EmotePacket;
import net.ltxprogrammer.changed.network.packet.GrabEntityPacket;
import net.ltxprogrammer.changed.network.packet.LatexCoverUpdatePacket;
import net.ltxprogrammer.changed.network.packet.MenuUpdatePacket;
import net.ltxprogrammer.changed.network.packet.MountTransfurPacket;
import net.ltxprogrammer.changed.network.packet.MultiRotateHeadPacket;
import net.ltxprogrammer.changed.network.packet.QueryTransfurPacket;
import net.ltxprogrammer.changed.network.packet.SeatEntityInfoPacket;
import net.ltxprogrammer.changed.network.packet.SectionLatexCoversUpdatePacket;
import net.ltxprogrammer.changed.network.packet.ServerboundSetGluBlockPacket;
import net.ltxprogrammer.changed.network.packet.SetTransfurVariantDataPacket;
import net.ltxprogrammer.changed.network.packet.SyncMoversPacket;
import net.ltxprogrammer.changed.network.packet.SyncSwitchPacket;
import net.ltxprogrammer.changed.network.packet.SyncTransfurPacket;
import net.ltxprogrammer.changed.network.packet.SyncTransfurProgressPacket;
import net.ltxprogrammer.changed.network.packet.SyncVariantAbilityPacket;
import net.ltxprogrammer.changed.network.packet.TransfurEntityEventPacket;
import net.ltxprogrammer.changed.network.packet.TugCameraPacket;
import net.ltxprogrammer.changed.network.packet.debugger.FacilityAddPiecesPayload;
import net.ltxprogrammer.changed.util.UniversalDist;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadHandler;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

public class ChangedPackets {
    public static final String PROTOCOL_VERSION = "1";

    public static void registerPackets(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar(Changed.MODID).versioned(PROTOCOL_VERSION);

        registerPlayToClient(registrar, MountTransfurPacket.TYPE, MountTransfurPacket::new);
        registerPlayToClient(registrar, CustomFallable.UpdateFallingBlockEntityData.TYPE, CustomFallable.UpdateFallingBlockEntityData::new);
        registerPlayToClient(registrar, CustomLevelEventPacket.TYPE, CustomLevelEventPacket::new);
        registerPlayToClient(registrar, DebuggerPacket.TYPE, DebuggerPacket::new);
        registerPlayToClient(registrar, AbilityPayloadPacket.TYPE, AbilityPayloadPacket::new);
        registerPlayBidirectional(registrar, AccessoryEventPacket.TYPE, AccessoryEventPacket::new);
        registerPlayToClient(registrar, AccessoryEntities.SyncPacket.TYPE, AccessoryEntities.SyncPacket::new);
        registerPlayBidirectional(registrar, AccessorySyncPacket.TYPE, AccessorySyncPacket::new);
        registerPlayToClient(registrar, (CustomPacketPayload.Type) AnimationEventPacket.TYPE, AnimationEventPacket::new);
        registerPlayToClient(registrar, AssimilatedEntitySyncPacket.TYPE, AssimilatedEntitySyncPacket::new);
        registerPlayBidirectional(registrar, BasicPlayerInfoPacket.TYPE, BasicPlayerInfoPacket::new);
        registerPlayToClient(registrar, EmotePacket.TYPE, EmotePacket::new);
        registerPlayBidirectional(registrar, GrabEntityPacket.TYPE, GrabEntityPacket::new);
        registerPlayToClient(registrar, GrabEntityPacket.AnnounceEscapeSeed.TYPE, GrabEntityPacket.AnnounceEscapeSeed::new);
        registerPlayBidirectional(registrar, GrabEntityPacket.EscapeKeyState.TYPE, GrabEntityPacket.EscapeKeyState::new);
        registerPlayBidirectional(registrar, GrabEntityPacket.GrabKeyState.TYPE, GrabEntityPacket.GrabKeyState::new);
        registerPlayToClient(registrar, GrabEntityPacket.SyncGrabStrength.TYPE, GrabEntityPacket.SyncGrabStrength::new);
        registerPlayBidirectional(registrar, SeatEntityInfoPacket.TYPE, SeatEntityInfoPacket::new);
        registerPlayBidirectional(registrar, SyncMoversPacket.TYPE, SyncMoversPacket::new);
        registerPlayBidirectional(registrar, SyncTransfurPacket.TYPE, SyncTransfurPacket::new);
        registerPlayToClient(registrar, SyncTransfurProgressPacket.TYPE, SyncTransfurProgressPacket::new);
        registerPlayBidirectional(registrar, SyncVariantAbilityPacket.TYPE, SyncVariantAbilityPacket::new);
        registerPlayToClient(registrar, TugCameraPacket.TYPE, TugCameraPacket::new);
        registerPlayBidirectional(registrar, MenuUpdatePacket.TYPE, MenuUpdatePacket::new);
        registerPlayToClient(registrar, LatexCoverUpdatePacket.TYPE, LatexCoverUpdatePacket::new);
        registerPlayToClient(registrar, MultiRotateHeadPacket.TYPE, MultiRotateHeadPacket::new);
        registerPlayToServer(registrar, QueryTransfurPacket.TYPE, QueryTransfurPacket::new);
        registerPlayToClient(registrar, SectionLatexCoversUpdatePacket.TYPE, SectionLatexCoversUpdatePacket::new);
        registerPlayToServer(registrar, ServerboundSetGluBlockPacket.TYPE, ServerboundSetGluBlockPacket::new);
        registerPlayToClient(registrar, SetTransfurVariantDataPacket.TYPE, SetTransfurVariantDataPacket::new);
        registerPlayBidirectional(registrar, SyncSwitchPacket.TYPE, SyncSwitchPacket::new);
        registerPlayToClient(registrar, TransfurEntityEventPacket.TYPE, TransfurEntityEventPacket::new);
        registerPlayBidirectional(registrar, VariantAbilityActivate.TYPE, VariantAbilityActivate::new);
        registerPlayToServer(registrar, ExtraJumpKeybind.TYPE, ExtraJumpKeybind::new);
        DebuggerPacket.registerDebugPacket(FacilityAddPiecesPayload.IDENTIFIER, FacilityAddPiecesPayload::new);
    }

    public static <T extends ChangedPacket> void registerPlayToClient(
        PayloadRegistrar registrar,
        CustomPacketPayload.Type<T> type,
        Function<RegistryFriendlyByteBuf, T> decoder
    ) {
        registrar.playToClient(type, createCodec(type, decoder), wrapHandler(type, ChangedPacket::handle));
    }

    public static <T extends ChangedPacket> void registerPlayToServer(
        PayloadRegistrar registrar,
        CustomPacketPayload.Type<T> type,
        Function<RegistryFriendlyByteBuf, T> decoder
    ) {
        registrar.playToServer(type, createCodec(type, decoder), wrapHandler(type, ChangedPacket::handle));
    }

    public static <T extends ChangedPacket> void registerPlayBidirectional(
        PayloadRegistrar registrar,
        CustomPacketPayload.Type<T> type,
        Function<RegistryFriendlyByteBuf, T> decoder
    ) {
        registrar.playBidirectional(type, createCodec(type, decoder), wrapHandler(type, ChangedPacket::handle));
    }

    private static <T extends ChangedPacket> StreamCodec<RegistryFriendlyByteBuf, T> createCodec(
        CustomPacketPayload.Type<T> type,
        Function<RegistryFriendlyByteBuf, T> decoder
    ) {
        return CustomPacketPayload.codec(
            (packet, buffer) -> {
                try {
                    packet.write(buffer);
                } catch (Exception e) {
                    throw new RuntimeException("Exception while encoding " + type.id() + ": " + e, e);
                }
            },
            buffer -> {
                try {
                    return decoder.apply(buffer);
                } catch (Exception e) {
                    throw new RuntimeException("Exception while decoding " + type.id() + ": " + e, e);
                }
            }
        );
    }

    private static <T extends ChangedPacket> IPayloadHandler<T> wrapHandler(
        CustomPacketPayload.Type<T> type,
        ChangedPacket.Handler<T> handler
    ) {
        return (packet, context) -> {
            CompletableFuture<Level> levelFuture = CompletableFuture.completedFuture(UniversalDist.getLevel(context));
            CompletableFuture<Void> future = handler.accept(packet, context, levelFuture, context::enqueueWork)
                .exceptionally(error -> {
                    Changed.LOGGER.error("Exception while handling {}: {}", type.id(), error);
                    return null;
                });
            if (future.isDone()) {
                levelFuture.cancel(false);
            }
        };
    }

    public static void sendToServer(CustomPacketPayload payload) {
        PacketDistributor.sendToServer(payload);
    }

    public static void sendToPlayer(ServerPlayer player, CustomPacketPayload payload) {
        PacketDistributor.sendToPlayer(player, payload);
    }

    public static void sendToAllPlayers(CustomPacketPayload payload) {
        PacketDistributor.sendToAllPlayers(payload);
    }

    public static void sendToPlayersTrackingEntity(Entity entity, CustomPacketPayload payload) {
        PacketDistributor.sendToPlayersTrackingEntity(entity, payload);
    }

    public static void sendToPlayersTrackingEntityAndSelf(Entity entity, CustomPacketPayload payload) {
        PacketDistributor.sendToPlayersTrackingEntityAndSelf(entity, payload);
    }

    public static void sendToPlayersTrackingChunk(ServerLevel level, ChunkPos chunkPos, CustomPacketPayload payload) {
        PacketDistributor.sendToPlayersTrackingChunk(level, chunkPos, payload);
    }

    public static void sendToPlayersNear(
        ServerLevel level, ServerPlayer excluded, double x, double y, double z, double radius, CustomPacketPayload payload
    ) {
        PacketDistributor.sendToPlayersNear(level, excluded, x, y, z, radius, payload);
    }
}

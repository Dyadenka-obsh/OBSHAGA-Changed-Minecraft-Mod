package net.ltxprogrammer.changed.util;

import java.util.List;
import javax.annotation.Nullable;
import net.ltxprogrammer.changed.entity.animation.AnimationCategory;
import net.ltxprogrammer.changed.entity.animation.AnimationEvent;
import net.ltxprogrammer.changed.entity.animation.AnimationParameters;
import net.ltxprogrammer.changed.entity.variant.TransfurVariant;
import net.ltxprogrammer.changed.entity.variant.TransfurVariantInstance;
import net.ltxprogrammer.changed.server.ServerTransfurVariantInstance;
import net.ltxprogrammer.changed.world.LevelExtension;
import net.ltxprogrammer.changed.world.data.ActiveFacilityInstance;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.phys.HitResult;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.neoforged.neoforge.server.ServerLifecycleHooks;
import org.jetbrains.annotations.NotNull;

public class UniversalDist {
    public interface ClientBridge {
        @Nullable
        TransfurVariantInstance<?> createVariantFor(@NotNull TransfurVariant<?> variant, @NotNull Player host);

        @Nullable
        LevelExtension getLevelExtension(LevelAccessor level);

        void openGluBlock(Player player, BlockEntity gluBlockEntity);

        default <T extends AnimationParameters> void dispatchAnimation(
            LivingEntity entity,
            AnimationEvent<T> event,
            @Nullable AnimationCategory category,
            @Nullable T parameters,
            List<LivingEntity> propEntities,
            List<ItemStack> propItems
        ) {}

        default void addFacilityPieces(DimensionType dimensionType, List<ActiveFacilityInstance.PieceGenerationInfo> pieces) {}
    }

    public interface ServerBridge {
        @Nullable
        LevelExtension getLevelExtension(LevelAccessor level);

        default void openAccessoryAccessMenu(ServerPlayer player, ItemStack carryRequest) {}
    }

    @Nullable
    private static ClientBridge clientBridge = null;
    @Nullable
    private static ServerBridge serverBridge = null;

    public static void registerClientBridge(ClientBridge bridge) {
        clientBridge = bridge;
    }

    public static void registerServerBridge(ServerBridge bridge) {
        serverBridge = bridge;
    }

    @Deprecated
    public static Level getLevel() {
        if (FMLEnvironment.dist == Dist.CLIENT) {
            Level level = ClientDist.getLevel();
            if (level != null) {
                return level;
            }
        }
        return ServerDist.getLevel();
    }

    public static Level getLevel(IPayloadContext context) {
        if (FMLEnvironment.dist == Dist.CLIENT && context.flow().isClientbound()) {
            return ClientDist.getLevel();
        }
        return context.player().level();
    }

    public static LevelExtension getLevelExtension(LevelAccessor level) {
        if (FMLEnvironment.dist == Dist.CLIENT && clientBridge != null) {
            LevelExtension ext = clientBridge.getLevelExtension(level);
            if (ext != null) {
                return ext;
            }
        }
        if (serverBridge != null) {
            LevelExtension ext = serverBridge.getLevelExtension(level);
            if (ext != null) {
                return ext;
            }
        }
        return LevelExtension.INSTANCE;
    }

    public static void displayClientMessage(Component component, boolean notInChat) {
        if (FMLEnvironment.dist == Dist.CLIENT) {
            ClientDist.displayClientMessage(component, notInChat);
        }
    }

    @Nullable
    public static Player getLocalPlayer() {
        return FMLEnvironment.dist == Dist.CLIENT ? ClientDist.getLocalPlayer() : null;
    }

    @Nullable
    public static Entity getCameraEntity() {
        return FMLEnvironment.dist == Dist.CLIENT ? ClientDist.getCameraEntity() : null;
    }

    public static boolean isClientRemotePlayer(LivingEntity entity) {
        if (!(entity instanceof Player player)) {
            return false;
        }
        return player.level().isClientSide && !isLocalPlayer(player);
    }

    public static boolean isLocalPlayer(LivingEntity entity) {
        return entity == getLocalPlayer();
    }

    public static boolean isLocalPlayer(Player player) {
        return player == getLocalPlayer();
    }

    @Nullable
    public static HitResult getLocalHitResult() {
        return FMLEnvironment.dist == Dist.CLIENT ? ClientDist.getLocalHitResult() : null;
    }

    public static void openGluBlock(Player player, BlockEntity gluBlockEntity) {
        if (FMLEnvironment.dist == Dist.CLIENT && clientBridge != null) {
            clientBridge.openGluBlock(player, gluBlockEntity);
        }
    }

    public static void addFacilityPieces(DimensionType dimensionType, List<ActiveFacilityInstance.PieceGenerationInfo> pieces) {
        if (FMLEnvironment.dist == Dist.CLIENT && clientBridge != null) {
            clientBridge.addFacilityPieces(dimensionType, pieces);
        }
    }

    public static <T extends AnimationParameters> void dispatchAnimation(
        LivingEntity entity,
        AnimationEvent<T> event,
        @Nullable AnimationCategory category,
        @Nullable T parameters,
        List<LivingEntity> propEntities,
        List<ItemStack> propItems
    ) {
        if (FMLEnvironment.dist == Dist.CLIENT && clientBridge != null) {
            clientBridge.dispatchAnimation(entity, event, category, parameters, propEntities, propItems);
        }
    }

    public static void openAccessoryAccessMenu(ServerPlayer player, ItemStack carryRequest) {
        if (serverBridge != null) {
            serverBridge.openAccessoryAccessMenu(player, carryRequest);
        }
    }

    @Nullable
    public static TransfurVariantInstance<?> createVariantFor(@NotNull TransfurVariant<?> variant, @NotNull Player host) {
        if (host instanceof ServerPlayer serverPlayer) {
            return ServerDist.createVariantFor(variant, serverPlayer);
        }
        if (FMLEnvironment.dist == Dist.CLIENT && clientBridge != null) {
            return clientBridge.createVariantFor(variant, host);
        }
        return null;
    }

    public static class ClientDist {
        public static Level getLevel() {
            return Minecraft.getInstance().level;
        }

        public static Player getLocalPlayer() {
            return Minecraft.getInstance().player;
        }

        public static void displayClientMessage(Component component, boolean notInChat) {
            if (Minecraft.getInstance().player != null) {
                Minecraft.getInstance().player.displayClientMessage(component, notInChat);
            }
        }

        public static Entity getCameraEntity() {
            return Minecraft.getInstance().cameraEntity;
        }

        public static HitResult getLocalHitResult() {
            return Minecraft.getInstance().hitResult;
        }
    }

    public static class ServerDist {
        public static Level getLevel() {
            var server = ServerLifecycleHooks.getCurrentServer();
            return server != null ? server.overworld() : null;
        }

        public static TransfurVariantInstance<?> createVariantFor(TransfurVariant<?> variant, @NotNull ServerPlayer host) {
            return new ServerTransfurVariantInstance<>(variant, host);
        }
    }
}

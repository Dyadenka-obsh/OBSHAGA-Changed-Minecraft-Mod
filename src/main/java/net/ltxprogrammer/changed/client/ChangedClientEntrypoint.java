package net.ltxprogrammer.changed.client;

import net.ltxprogrammer.changed.Changed;
import net.ltxprogrammer.changed.block.entity.GluBlockEntity;
import net.ltxprogrammer.changed.client.gui.GluBlockEditScreen;
import net.ltxprogrammer.changed.entity.variant.TransfurVariant;
import net.ltxprogrammer.changed.entity.variant.TransfurVariantInstance;
import net.ltxprogrammer.changed.util.UniversalDist;
import net.ltxprogrammer.changed.world.LevelExtension;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent;
import net.neoforged.neoforge.common.NeoForge;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@Mod(value = Changed.MODID, dist = Dist.CLIENT)
public class ChangedClientEntrypoint {
    public ChangedClientEntrypoint(IEventBus modEventBus) {
        UniversalDist.registerClientBridge(new UniversalDist.ClientBridge() {
            @Override
            public @Nullable TransfurVariantInstance<?> createVariantFor(@NotNull TransfurVariant<?> variant, @NotNull Player host) {
                if (host instanceof LocalPlayer localPlayer) {
                    return new LocalTransfurVariantInstance<>(variant, localPlayer);
                } else if (host instanceof net.minecraft.client.player.AbstractClientPlayer clientPlayer) {
                    return new ClientTransfurVariantInstance<>(variant, clientPlayer);
                }
                return null;
            }

            @Override
            public @Nullable LevelExtension getLevelExtension(LevelAccessor level) {
                return level instanceof ClientLevel ? ClientLevelExtension.INSTANCE : null;
            }

            @Override
            public void openGluBlock(Player player, BlockEntity gluBlockEntity) {
                if (gluBlockEntity instanceof GluBlockEntity glu) {
                    Minecraft.getInstance().setScreen(new GluBlockEditScreen(glu));
                }
            }

            @Override
            public void addFacilityPieces(
                net.minecraft.world.level.dimension.DimensionType dimensionType,
                java.util.List<net.ltxprogrammer.changed.world.data.ActiveFacilityInstance.PieceGenerationInfo> pieces
            ) {
                ChangedClient.debugRenderer.get().facilityDebugRenderer.addPieces(dimensionType, pieces);
            }
        });

        modEventBus.addListener(ChangedClient::onClientFinishSetup);
        modEventBus.addListener(ChangedClient::onRegisterClientExtensions);
        modEventBus.addListener((RegisterClientReloadListenersEvent event) ->
            ChangedClient.registerReloadListeners(event::registerReloadListener)
        );
        modEventBus.addListener(ChangedClient::onBlockColorsInit);
        modEventBus.addListener(ChangedClient::onItemColorsInit);
        modEventBus.addListener(ChangedOverlays::registerOverlays);
        modEventBus.addListener(EventHandlerClient::addChangedLayers);
        modEventBus.addListener(EventHandlerClient::onRegisterParticles);
        modEventBus.addListener(EventHandlerClient::onRegisterModelRenderTypes);
        modEventBus.addListener(AbilityRenderer::onRegisterModels);
        modEventBus.addListener(RecipeCategories::registerCategories);

        ChangedClient.registerEventListeners();
        NeoForge.EVENT_BUS.register(new EventHandlerClient());
    }
}

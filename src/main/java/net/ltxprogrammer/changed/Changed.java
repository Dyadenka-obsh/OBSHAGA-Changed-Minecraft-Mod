package net.ltxprogrammer.changed;

import java.util.function.Consumer;
import net.ltxprogrammer.changed.ability.tree.AbilityTrees;
import net.ltxprogrammer.changed.block.WhiteLatexTransportInterface;
import net.ltxprogrammer.changed.client.latexparticles.LatexParticleType;
import net.ltxprogrammer.changed.data.BuiltinRepositorySource;
import net.ltxprogrammer.changed.entity.AccessoryEntities;
import net.ltxprogrammer.changed.entity.HairStyle;
import net.ltxprogrammer.changed.entity.PlayerMover;
import net.ltxprogrammer.changed.entity.variant.TransfurVariantInstance;
import net.ltxprogrammer.changed.extension.ChangedCompatibility;
import net.ltxprogrammer.changed.init.ChangedGameRules;
import net.ltxprogrammer.changed.item.ExtendedItemProperties;
import net.ltxprogrammer.changed.process.ProcessTransfur;
import net.ltxprogrammer.changed.util.PatreonBenefits;
import net.ltxprogrammer.changed.world.features.structures.facility.FacilityZoneEntities;
import net.ltxprogrammer.changed.init.ChangedAbilities;
import net.ltxprogrammer.changed.init.ChangedFusions;
import net.ltxprogrammer.changed.init.ChangedAbilityTreeCodecs;
import net.ltxprogrammer.changed.init.ChangedAccessorySlots;
import net.ltxprogrammer.changed.init.ChangedAnimationEvents;
import net.ltxprogrammer.changed.init.ChangedAttributes;
import net.ltxprogrammer.changed.init.ChangedBlockEntities;
import net.ltxprogrammer.changed.init.ChangedBlockStateProviders;
import net.ltxprogrammer.changed.init.ChangedBlocks;
import net.ltxprogrammer.changed.init.ChangedCriteriaTriggers;
import net.ltxprogrammer.changed.init.ChangedDataComponents;
import net.ltxprogrammer.changed.init.ChangedEffects;
import net.ltxprogrammer.changed.init.ChangedEntities;
import net.ltxprogrammer.changed.init.ChangedFacilityPieceTypes;
import net.ltxprogrammer.changed.init.ChangedFacilityZones;
import net.ltxprogrammer.changed.init.ChangedFeatures;
import net.ltxprogrammer.changed.init.ChangedFluids;
import net.ltxprogrammer.changed.init.ChangedGameRules;
import net.ltxprogrammer.changed.init.ChangedItems;
import net.ltxprogrammer.changed.init.ChangedLatexTypes;
import net.ltxprogrammer.changed.init.ChangedLootItemFunctions;
import net.ltxprogrammer.changed.init.ChangedMenus;
import net.ltxprogrammer.changed.init.ChangedParticles;
import net.ltxprogrammer.changed.init.ChangedRecipeSerializers;
import net.ltxprogrammer.changed.init.ChangedRecipeTypes;
import net.ltxprogrammer.changed.init.ChangedRegistry;
import net.ltxprogrammer.changed.init.ChangedStructurePieceTypes;
import net.ltxprogrammer.changed.init.ChangedStructureTypes;
import net.ltxprogrammer.changed.init.ChangedSounds;
import net.ltxprogrammer.changed.init.ChangedTabs;
import net.ltxprogrammer.changed.init.ChangedTransfurVariants;
import net.ltxprogrammer.changed.init.ChangedWallSigns;
import net.ltxprogrammer.changed.network.ChangedPackets;
import net.ltxprogrammer.changed.network.syncher.ChangedEntityDataSerializers;
import net.ltxprogrammer.changed.world.features.structures.FacilityPieces;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.ComposterBlock;
import net.neoforged.bus.api.Event;
import net.neoforged.bus.api.ICancellableEvent;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModLoader;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.IModBusEvent;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.AddPackFindersEvent;
import net.neoforged.neoforge.event.AddReloadListenerEvent;
import net.neoforged.neoforge.registries.NewRegistryEvent;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Mod(Changed.MODID)
public class Changed {
    private static Changed instance;
    public static final String MODID = "changed";
    public static final Logger LOGGER = LogManager.getLogger(Changed.class);
    public static ChangedConfig config;
    public static net.ltxprogrammer.changed.world.ChangedDataFixer dataFixer;

    public Changed(IEventBus modEventBus, ModContainer modContainer) {
        instance = this;
        config = new ChangedConfig(modContainer);

        modEventBus.addListener(NewRegistryEvent.class, ChangedRegistry::onCreateRegistries);
        modEventBus.addListener(this::commonSetup);
        modEventBus.addListener(this::customPacks);
        modEventBus.addListener(ChangedAttributes::modifyEntityAttributes);
        modEventBus.addListener(ChangedEntities::registerAttributes);
        modEventBus.addListener(ChangedEntities::registerSpawnPlacements);
        modEventBus.addListener(ChangedEntities::init);
        modEventBus.addListener(ChangedPackets::registerPackets);
        modEventBus.addListener(this::registerCapabilities);

        ChangedAttributes.REGISTRY.register(modEventBus);
        ChangedCriteriaTriggers.REGISTRY.register(modEventBus);
        ChangedDataComponents.REGISTRY.register(modEventBus);
        ChangedEffects.REGISTRY.register(modEventBus);
        ChangedEntityDataSerializers.REGISTRY.register(modEventBus);
        ChangedFeatures.REGISTRY_FEATURE.register(modEventBus);
        ChangedFeatures.REGISTRY_PROCESSOR.register(modEventBus);
        ChangedFluids.REGISTRY_TYPES.register(modEventBus);
        ChangedFluids.REGISTRY_FLUIDS.register(modEventBus);
        ChangedTabs.REGISTRY.register(modEventBus);
        ChangedParticles.REGISTRY.register(modEventBus);
        ChangedRecipeSerializers.REGISTRY.register(modEventBus);
        ChangedRecipeTypes.REGISTRY.register(modEventBus);
        ChangedSounds.REGISTRY.register(modEventBus);
        ChangedItems.REGISTRY.register(modEventBus);
        ChangedBlocks.REGISTRY.register(modEventBus);
        ChangedBlockEntities.REGISTRY.register(modEventBus);
        ChangedEntities.REGISTRY.register(modEventBus);
        ChangedTransfurVariants.REGISTRY.register(modEventBus);
        ChangedWallSigns.REGISTRY.register(modEventBus);
        ChangedMenus.REGISTRY.register(modEventBus);
        ChangedFacilityZones.REGISTRY.register(modEventBus);
        ChangedFacilityPieceTypes.REGISTRY.register(modEventBus);
        ChangedStructurePieceTypes.REGISTRY.register(modEventBus);
        ChangedStructureTypes.REGISTRY.register(modEventBus);
        ChangedBlockStateProviders.REGISTRY.register(modEventBus);
        ChangedLootItemFunctions.REGISTRY.register(modEventBus);
        ChangedAbilities.REGISTRY.register(modEventBus);
        ChangedAbilityTreeCodecs.NODE_EFFECT_REGISTRY.register(modEventBus);
        ChangedAbilityTreeCodecs.EFFECT_CONDITION_REGISTRY.register(modEventBus);
        ChangedAccessorySlots.REGISTRY.register(modEventBus);
        ChangedAnimationEvents.REGISTRY.register(modEventBus);
        ChangedLatexTypes.REGISTRY.register(modEventBus);
        HairStyle.REGISTRY.register(modEventBus);
        PlayerMover.REGISTRY.register(modEventBus);
        LatexParticleType.REGISTRY.register(modEventBus);

        NeoForge.EVENT_BUS.addListener((AddReloadListenerEvent event) -> {
            event.addListener(FacilityPieces.INSTANCE);
            event.addListener(FacilityZoneEntities.INSTANCE);
            event.addListener(AccessoryEntities.INSTANCE);
            event.addListener(ChangedFusions.INSTANCE);
            event.addListener(AbilityTrees.INSTANCE);
            ChangedCompatibility.addDataListeners(event);
        });

        NeoForge.EVENT_BUS.addListener(WhiteLatexTransportInterface::onPlayerTick);
        NeoForge.EVENT_BUS.addListener(ExtendedItemProperties::onEntityTick);
        NeoForge.EVENT_BUS.addListener(ProcessTransfur::onLivingDamaged);
        NeoForge.EVENT_BUS.addListener(ProcessTransfur::onLivingAttacked);
        NeoForge.EVENT_BUS.addListener(ProcessTransfur::onLivingDeath);
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent e) -> TransfurVariantInstance.onEntityAttack(e));
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.EntityInteract e) -> TransfurVariantInstance.onEntityRightClick(e));
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.RightClickItem e) -> TransfurVariantInstance.onItemRightClick(e));
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.RightClickBlock e) -> TransfurVariantInstance.onBlockRightClick(e));
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.LeftClickBlock e) -> TransfurVariantInstance.onBlockLeftClick(e));
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.entity.living.LivingFallEvent e) -> TransfurVariantInstance.onLivingFallEvent(e));
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.tick.PlayerTickEvent.Post e) -> TransfurVariantInstance.onPlayerTick(e));
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.entity.living.LivingDeathEvent e) -> TransfurVariantInstance.onPlayerDeath(e));
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerRespawnEvent e) -> TransfurVariantInstance.onPlayerSpawn(e));
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.entity.EntityJoinLevelEvent e) -> TransfurVariantInstance.onPlayerJoin(e));
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.entity.living.LivingBreatheEvent e) -> TransfurVariantInstance.onLivingBreathe(e));
    }

    private void commonSetup(FMLCommonSetupEvent event) {
        dataFixer = new net.ltxprogrammer.changed.world.ChangedDataFixer();
        var ignoredGameRules = ChangedGameRules.RULE_KEEP_BRAIN;
        event.enqueueWork(() -> {
            if (!config.common.downloadPatreonContent.get()) {
                LOGGER.info("Patreon benefits is disabled on this client. Patrons will not receive benefits visible to this client.");
                return;
            }
            try {
                PatreonBenefits.loadBenefits();
            } catch (Exception ex) {
                LOGGER.error("Failed to load Patreon Benefits. Patrons will not receive benefits visible to this client.", ex);
            }
        });
        event.enqueueWork(() -> {
            ComposterBlock.COMPOSTABLES.put(ChangedBlocks.ORANGE_TREE_LEAVES.get().asItem(), 0.3F);
            ComposterBlock.COMPOSTABLES.put(ChangedBlocks.ORANGE_TREE_SAPLING.get().asItem(), 0.3F);
            ComposterBlock.COMPOSTABLES.put(ChangedItems.ORANGE.get(), 0.65F);
        });
        event.enqueueWork(ProcessTransfur::gatherMobAssimilations);
    }

    public static Changed getInstance() {
        return instance;
    }

    private void registerCapabilities(net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent event) {
        event.registerItem(
            net.neoforged.neoforge.capabilities.Capabilities.FluidHandler.ITEM,
            (stack, ctx) -> new net.neoforged.neoforge.fluids.capability.wrappers.FluidBucketWrapper(stack),
            ChangedItems.DARK_LATEX_BUCKET.get(),
            ChangedItems.WHITE_LATEX_BUCKET.get()
        );
    }

    private void customPacks(AddPackFindersEvent event) {
        try {
            switch (event.getPackType()) {
                case CLIENT_RESOURCES, SERVER_DATA ->
                    event.addRepositorySource(new BuiltinRepositorySource(event.getPackType(), MODID));
            }
        } catch (Exception e) {
            LOGGER.error("Failed to register builtin packs", e);
        }
    }

    public static ResourceLocation modResource(String path) {
        return ResourceLocation.fromNamespaceAndPath(MODID, path);
    }

    public static String modResourceStr(String path) {
        return MODID + ":" + path;
    }

    public static <T extends Event & IModBusEvent> void postModLoadingEvent(T event) {
        ModLoader.postEvent(event);
    }

    public static <T extends Event> void addEventListener(Consumer<T> listener) {
        NeoForge.EVENT_BUS.addListener(listener);
    }

    public static <T extends Event> boolean postModEvent(T event) {
        NeoForge.EVENT_BUS.post(event);
        return event instanceof ICancellableEvent cancellable && cancellable.isCanceled();
    }
}

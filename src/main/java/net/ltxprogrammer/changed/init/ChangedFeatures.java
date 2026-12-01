package net.ltxprogrammer.changed.init;

import net.ltxprogrammer.changed.Changed;
import net.ltxprogrammer.changed.world.features.structures.ChestLootTableProcessor;
import net.ltxprogrammer.changed.world.features.structures.GluReplacementProcessor;
import net.ltxprogrammer.changed.world.features.structures.HangingBlockFixerProcessor;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.features.FeatureUtils;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ChangedFeatures {
    public static final DeferredRegister<Feature<?>> REGISTRY_FEATURE = DeferredRegister.create(Registries.FEATURE, Changed.MODID);
    public static final DeferredRegister<StructureProcessorType<?>> REGISTRY_PROCESSOR = DeferredRegister.create(Registries.STRUCTURE_PROCESSOR, Changed.MODID);

    public static final DeferredHolder<StructureProcessorType<?>, StructureProcessorType<ChestLootTableProcessor>> CHEST_LOOT_TABLE_PROCESSOR = REGISTRY_PROCESSOR.register(
        "chest_loot_table_processor", () -> () -> ChestLootTableProcessor.CODEC
    );
    public static final DeferredHolder<StructureProcessorType<?>, StructureProcessorType<GluReplacementProcessor>> GLU_REPLACEMENT_PROCESSOR = REGISTRY_PROCESSOR.register(
        "glu_replacement_processor", () -> () -> GluReplacementProcessor.CODEC
    );
    public static final DeferredHolder<StructureProcessorType<?>, StructureProcessorType<HangingBlockFixerProcessor>> HANGING_BLOCK_FIXER_PROCESSOR = REGISTRY_PROCESSOR.register(
        "hanging_block_fixer_processor", () -> () -> HangingBlockFixerProcessor.CODEC
    );

    public static final ResourceKey<ConfiguredFeature<?, ?>> ORANGE_TREE = ResourceKey.create(Registries.CONFIGURED_FEATURE, Changed.modResource("orange_tree"));
}

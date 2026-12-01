package net.ltxprogrammer.changed.init;

import java.util.function.Consumer;
import net.ltxprogrammer.changed.Changed;
import net.ltxprogrammer.changed.world.LatexCoverState;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSet;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSet.Builder;

public class ChangedLootContextParamSets {
    public static final LootContextParamSet LATEX_COVER = register(
        "latex_cover",
        builder -> builder.required(LatexCoverState.LOOT_CONTEXT_PARAM)
            .required(LootContextParams.ORIGIN)
            .required(LootContextParams.TOOL)
            .optional(LootContextParams.THIS_ENTITY)
            .optional(LootContextParams.EXPLOSION_RADIUS)
    );

    private static LootContextParamSet register(String name, Consumer<Builder> builderConsumer) {
        Builder builder = LootContextParamSet.builder();
        builderConsumer.accept(builder);
        LootContextParamSet paramSet = builder.build();
        ResourceLocation id = Changed.modResource(name);
        LootContextParamSet existing = LootContextParamSets.REGISTRY.put(id, paramSet);
        if (existing != null) {
            throw new IllegalStateException("Loot table parameter set " + id + " is already registered");
        }
        return paramSet;
    }
}

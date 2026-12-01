package net.ltxprogrammer.changed.init;

import net.ltxprogrammer.changed.Changed;
import net.ltxprogrammer.changed.data.DeferredStateProvider;
import net.ltxprogrammer.changed.data.MixedStateProvider;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProviderType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ChangedBlockStateProviders {
   public static final DeferredRegister<BlockStateProviderType<?>> REGISTRY = DeferredRegister.create(Registries.BLOCK_STATE_PROVIDER_TYPE, Changed.MODID);
   public static final DeferredHolder<BlockStateProviderType<?>, BlockStateProviderType<DeferredStateProvider>> DEFERRED_STATE_PROVIDER = REGISTRY.register(
      "deferred_state_provider", () -> new BlockStateProviderType<>(DeferredStateProvider.CODEC)
   );
   public static final DeferredHolder<BlockStateProviderType<?>, BlockStateProviderType<MixedStateProvider>> MIXED_STATE_PROVIDER = REGISTRY.register(
      "mixed_state_provider", () -> new BlockStateProviderType<>(MixedStateProvider.CODEC)
   );
}

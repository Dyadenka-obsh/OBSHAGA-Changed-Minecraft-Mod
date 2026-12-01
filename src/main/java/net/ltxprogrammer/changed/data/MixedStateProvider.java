package net.ltxprogrammer.changed.data;

import com.google.common.collect.ImmutableList;
import com.mojang.serialization.MapCodec;
import java.util.List;
import net.ltxprogrammer.changed.init.ChangedBlockStateProviders;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.util.random.WeightedEntry;
import net.minecraft.util.random.WeightedEntry.Wrapper;
import net.minecraft.util.random.WeightedRandom;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProviderType;

public class MixedStateProvider extends BlockStateProvider {
   public static final MapCodec<MixedStateProvider> CODEC = Wrapper.codec(BlockStateProvider.CODEC)
      .listOf()
      .fieldOf("entries")
      .xmap(MixedStateProvider::new, MixedStateProvider::unwrap);
   private final List<Wrapper<BlockStateProvider>> items;
   private final int totalWeight;

   public MixedStateProvider(List<Wrapper<BlockStateProvider>> items) {
      this.items = items;
      this.totalWeight = WeightedRandom.getTotalWeight(items);
   }

   public List<Wrapper<BlockStateProvider>> unwrap() {
      return this.items;
   }

   @Override
   protected BlockStateProviderType<?> type() {
      return ChangedBlockStateProviders.MIXED_STATE_PROVIDER.get();
   }

   @Override
   public BlockState getState(RandomSource random, BlockPos blockPos) {
      int i = random.nextInt(this.totalWeight);
      return WeightedRandom.getWeightedItem(this.items, i).get().data().getState(random, blockPos);
   }

   public static MixedStateProvider.Builder builder() {
      return new MixedStateProvider.Builder();
   }

   public static class Builder {
      private final ImmutableList.Builder<Wrapper<BlockStateProvider>> items = ImmutableList.builder();

      public MixedStateProvider.Builder add(BlockStateProvider provider, int weight) {
         this.items.add(WeightedEntry.wrap(provider, weight));
         return this;
      }

      public MixedStateProvider build() {
         return new MixedStateProvider(this.items.build());
      }
   }
}

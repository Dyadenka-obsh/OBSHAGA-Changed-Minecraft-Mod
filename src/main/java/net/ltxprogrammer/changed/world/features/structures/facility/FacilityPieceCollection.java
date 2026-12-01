package net.ltxprogrammer.changed.world.features.structures.facility;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableList.Builder;
import java.util.Optional;
import java.util.stream.Stream;
import net.ltxprogrammer.changed.util.StreamUtil;
import net.minecraft.util.RandomSource;
import net.minecraft.util.random.WeightedRandom;

public class FacilityPieceCollection {
   private final ImmutableList<ConfiguredFacilityPiece> pieces;
   private final int totalWeight;

   FacilityPieceCollection(Builder<ConfiguredFacilityPiece> pieces) {
      this.pieces = pieces.build();
      this.totalWeight = WeightedRandom.getTotalWeight(this.pieces);
   }

   boolean contains(FacilityPiece facilityPiece) {
      return this.pieces.stream().map(ConfiguredFacilityPiece::getFacilityPiece).anyMatch(facilityPiece::equals);
   }

   boolean contains(ConfiguredFacilityPiece facilityPiece) {
      return this.pieces.stream().anyMatch(facilityPiece::equals);
   }

   public Stream<ConfiguredFacilityPiece> stream() {
      return this.pieces.stream();
   }

   public Stream<ConfiguredFacilityPiece> shuffledStream(RandomSource random) {
      return StreamUtil.weightedShuffledStream(this.pieces, random, this.totalWeight);
   }

   public Optional<ConfiguredFacilityPiece> findNextPiece(RandomSource random) {
      if (this.totalWeight == 0) {
         return Optional.empty();
      } else {
         int i = random.nextInt(this.totalWeight);
         return WeightedRandom.getWeightedItem(this.pieces, i);
      }
   }
}

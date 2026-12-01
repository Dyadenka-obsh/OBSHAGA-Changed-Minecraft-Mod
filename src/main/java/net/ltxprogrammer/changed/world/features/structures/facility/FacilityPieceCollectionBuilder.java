package net.ltxprogrammer.changed.world.features.structures.facility;
import net.minecraft.core.registries.Registries;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableList.Builder;
import java.util.Set;
import net.ltxprogrammer.changed.data.RegistryElementPredicate;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.random.Weight;

public class FacilityPieceCollectionBuilder {
   private final Builder<ConfiguredFacilityPiece> builder = ImmutableList.builder();
   public static final int WEIGHT_COMMON = 20;
   public static final int WEIGHT_LESSCOMMON = 14;
   public static final int WEIGHT_UNCOMMON = 10;
   public static final int WEIGHT_RARE = 5;
   public static final int WEIGHT_VERY_RARE = 1;

   public FacilityPieceCollectionBuilder register(ConfiguredFacilityPiece piece) {
      this.builder.add(piece);
      return this;
   }

   public FacilityPieceCollectionBuilder register(ResourceLocation pieceName, FacilityPiece piece) {
      this.register(pieceName, 20, piece);
      return this;
   }

   public FacilityPieceCollectionBuilder register(ResourceLocation pieceName, int weight, FacilityPiece piece) {
      this.builder
         .add(
            new ConfiguredFacilityPiece(piece, Weight.of(weight), 0, 10, Set.of(), RegistryElementPredicate.forAll(Registries.BIOME))
               .setName(pieceName)
         );
      return this;
   }

   public FacilityPieceCollectionBuilder register(ResourceLocation pieceName, Weight weight, FacilityPiece piece) {
      this.builder.add(new ConfiguredFacilityPiece(piece, weight, 0, 10, Set.of(), RegistryElementPredicate.forAll(Registries.BIOME)).setName(pieceName));
      return this;
   }

   public FacilityPieceCollectionBuilder registerAll(Iterable<ConfiguredFacilityPiece> pieces) {
      this.builder.addAll(pieces);
      return this;
   }

   public FacilityPieceCollection build() {
      return new FacilityPieceCollection(this.builder);
   }
}

package net.ltxprogrammer.changed.world.features.structures.facility;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import net.ltxprogrammer.changed.init.ChangedFacilityPieceTypes;
import net.ltxprogrammer.changed.world.features.structures.FacilityPieces;
import net.ltxprogrammer.changed.world.features.structures.LootTables;
import net.ltxprogrammer.changed.world.features.structures.facility.types.PieceType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.random.WeightedRandomList;

public class FacilityStaircaseSection extends FacilitySinglePiece {
   private static final WeightedRandomList<WeightedPieceNeighborSupplier> VALID_NEIGHBORS_MINIMUM = WeightedRandomList.create(
      new WeightedPieceNeighborSupplier[]{WeightedPieceNeighborSupplier.of(ChangedFacilityPieceTypes.STAIRCASE_SECTION, 1)}
   );
   private static final WeightedRandomList<WeightedPieceNeighborSupplier> VALID_NEIGHBORS_HIGH = WeightedRandomList.create(
      new WeightedPieceNeighborSupplier[]{
         WeightedPieceNeighborSupplier.of(ChangedFacilityPieceTypes.STAIRCASE_SECTION, 5),
         WeightedPieceNeighborSupplier.of(ChangedFacilityPieceTypes.STAIRCASE_END, 1)
      }
   );
   private static final WeightedRandomList<WeightedPieceNeighborSupplier> VALID_NEIGHBORS_LOW = WeightedRandomList.create(
      new WeightedPieceNeighborSupplier[]{
         WeightedPieceNeighborSupplier.of(ChangedFacilityPieceTypes.STAIRCASE_SECTION, 2),
         WeightedPieceNeighborSupplier.of(ChangedFacilityPieceTypes.STAIRCASE_END, 5)
      }
   );
   private static final WeightedRandomList<WeightedPieceNeighborSupplier> VALID_NEIGHBORS_MAXIMUM = WeightedRandomList.create(
      new WeightedPieceNeighborSupplier[]{WeightedPieceNeighborSupplier.of(ChangedFacilityPieceTypes.STAIRCASE_END, 1)}
   );

   public FacilityStaircaseSection(ResourceLocation templateName) {
      super((PieceType<?>)ChangedFacilityPieceTypes.STAIRCASE_SECTION.get(), templateName, Optional.of(LootTables.LOW_TIER_LAB));
   }

   public FacilityStaircaseSection(ResourceLocation templateName, Optional<ResourceLocation> lootTable) {
      super((PieceType<?>)ChangedFacilityPieceTypes.STAIRCASE_SECTION.get(), templateName, lootTable);
   }

   public FacilityStaircaseSection(ResourceLocation templateName, Optional<ResourceLocation> lootTable, List<FacilityPieceEvent> events) {
      super((PieceType<?>)ChangedFacilityPieceTypes.STAIRCASE_SECTION.get(), templateName, lootTable, events);
   }

   @Override
   public WeightedRandomList<WeightedPieceNeighborSupplier> getValidNeighbors(FacilityGenerationStack stack) {
      int min = stack.getParentPieceBoundingBox().minY();
      if (min > stack.getChunkGenerator().getSeaLevel() - 20) {
         return VALID_NEIGHBORS_MINIMUM;
      } else if (min < stack.getContext().heightAccessor().getMinBuildHeight() + 20) {
         return VALID_NEIGHBORS_MAXIMUM;
      } else {
         FacilityPieceCollection staircaseSections = FacilityPieces.getPiecesOfType((PieceType<?>)ChangedFacilityPieceTypes.STAIRCASE_SECTION.get());
         int sections = stack.sequentialMatch(staircaseSections::contains);
         if (min < stack.getContext().heightAccessor().getMinBuildHeight() + 60) {
            if (sections <= 0) {
               return VALID_NEIGHBORS_MINIMUM;
            } else {
               return sections > 3 ? VALID_NEIGHBORS_MAXIMUM : VALID_NEIGHBORS_LOW;
            }
         } else if (sections < 3) {
            return VALID_NEIGHBORS_MINIMUM;
         } else {
            return sections > 7 ? VALID_NEIGHBORS_MAXIMUM : VALID_NEIGHBORS_HIGH;
         }
      }
   }

   @Override
   public boolean isValidGeneration(FacilityPieces.PlacedFacilityPiece parent, Set<FacilityPieces.PlacedFacilityPiece> directDependents) {
      return !directDependents.isEmpty();
   }
}

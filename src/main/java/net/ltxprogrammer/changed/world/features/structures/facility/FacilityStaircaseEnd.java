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

public class FacilityStaircaseEnd extends FacilitySinglePiece {
   private static final WeightedRandomList<WeightedPieceNeighborSupplier> VALID_NEIGHBORS = WeightedRandomList.create(
      new WeightedPieceNeighborSupplier[]{WeightedPieceNeighborSupplier.of(ChangedFacilityPieceTypes.SPLIT, 1)}
   );

   public FacilityStaircaseEnd(ResourceLocation templateName) {
      super((PieceType<?>)ChangedFacilityPieceTypes.STAIRCASE_END.get(), templateName, Optional.of(LootTables.LOW_TIER_LAB));
   }

   public FacilityStaircaseEnd(ResourceLocation templateName, Optional<ResourceLocation> lootTable) {
      super((PieceType<?>)ChangedFacilityPieceTypes.STAIRCASE_END.get(), templateName, lootTable);
   }

   public FacilityStaircaseEnd(ResourceLocation templateName, Optional<ResourceLocation> lootTable, List<FacilityPieceEvent> events) {
      super((PieceType<?>)ChangedFacilityPieceTypes.STAIRCASE_END.get(), templateName, lootTable, events);
   }

   @Override
   public WeightedRandomList<WeightedPieceNeighborSupplier> getValidNeighbors(FacilityGenerationStack stack) {
      return VALID_NEIGHBORS;
   }

   @Override
   public boolean isValidGeneration(FacilityPieces.PlacedFacilityPiece parent, Set<FacilityPieces.PlacedFacilityPiece> directDependents) {
      return !directDependents.isEmpty();
   }
}

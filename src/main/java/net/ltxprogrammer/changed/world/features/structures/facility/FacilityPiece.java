package net.ltxprogrammer.changed.world.features.structures.facility;

import java.util.List;
import java.util.Set;
import net.ltxprogrammer.changed.world.features.structures.FacilityPieces;
import net.ltxprogrammer.changed.world.features.structures.facility.types.PieceType;
import net.minecraft.util.random.WeightedRandomList;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;

public abstract class FacilityPiece {
   public final PieceType<?> type;

   protected FacilityPiece(PieceType<?> type) {
      this.type = type;
   }

   public PieceType<?> getType() {
      return this.type;
   }

   public abstract WeightedRandomList<WeightedPieceNeighborSupplier> getValidNeighbors(FacilityGenerationStack var1);

   public abstract FacilityPieceInstance createStructurePiece(StructureTemplateManager var1, int var2);

   public abstract boolean isValidGeneration(FacilityPieces.PlacedFacilityPiece var1, Set<FacilityPieces.PlacedFacilityPiece> var2);

   public List<FacilityPieceEvent> getEvents() {
      return List.of();
   }
}

package net.ltxprogrammer.changed.world.features.structures.facility;

import java.util.function.Supplier;
import net.ltxprogrammer.changed.world.features.structures.facility.types.PieceType;
import net.minecraft.util.random.Weight;
import net.minecraft.util.random.WeightedEntry;

public record WeightedPieceNeighborSupplier(Supplier<? extends PieceType<?>> pieceType, int weight) implements WeightedEntry {
   public Weight getWeight() {
      return Weight.of(this.weight);
   }

   public PieceType<?> getPieceType() {
      return (PieceType<?>)this.pieceType.get();
   }

   public static WeightedPieceNeighborSupplier of(Supplier<? extends PieceType<?>> pieceType, int weight) {
      return new WeightedPieceNeighborSupplier(pieceType, weight);
   }
}

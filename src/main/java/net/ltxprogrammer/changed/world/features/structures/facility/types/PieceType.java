package net.ltxprogrammer.changed.world.features.structures.facility.types;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import net.ltxprogrammer.changed.init.ChangedRegistry;
import net.ltxprogrammer.changed.world.features.structures.facility.FacilityPiece;
import net.minecraft.resources.ResourceLocation;

public abstract class PieceType<T extends FacilityPiece> {
   public abstract MapCodec<T> getCodec();

   public boolean shouldConsumeSpan() {
      return true;
   }

   public boolean canBeReplacedBy(PieceType<?> other) {
      return false;
   }

   @Override
   public String toString() {
      ResourceLocation key = ChangedRegistry.FACILITY_PIECE_TYPES.getKey(this);
      return key == null ? super.toString() : key.toString();
   }
}

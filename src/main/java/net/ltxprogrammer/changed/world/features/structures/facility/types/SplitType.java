package net.ltxprogrammer.changed.world.features.structures.facility.types;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import net.ltxprogrammer.changed.init.ChangedRegistry;
import net.ltxprogrammer.changed.world.features.structures.facility.FacilitySinglePiece;
import net.ltxprogrammer.changed.world.features.structures.facility.FacilitySplitSection;
import net.minecraft.resources.ResourceLocation;

public class SplitType extends PieceType<FacilitySplitSection> {
   public static final MapCodec<FacilitySplitSection> CODEC = RecordCodecBuilder.mapCodec(
      instance -> instance.group(
               ResourceLocation.CODEC.fieldOf("template").forGetter(piece -> piece.templateName),
               Codec.INT.fieldOf("expected_dependents").orElse(2).forGetter(piece -> piece.expectedDependents),
               ResourceLocation.CODEC.optionalFieldOf("loot_table").forGetter(piece -> piece.lootTable),
               ChangedRegistry.FACILITY_EVENTS.get().byNameCodec().listOf().fieldOf("events").orElseGet(List::of).forGetter(FacilitySinglePiece::getEvents)
            )
            .apply(instance, FacilitySplitSection::new)
   );

   @Override
   public MapCodec<FacilitySplitSection> getCodec() {
      return CODEC;
   }
}

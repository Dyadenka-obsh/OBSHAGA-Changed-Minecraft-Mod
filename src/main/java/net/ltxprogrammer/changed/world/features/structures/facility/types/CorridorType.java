package net.ltxprogrammer.changed.world.features.structures.facility.types;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import net.ltxprogrammer.changed.init.ChangedFacilityPieceTypes;
import net.ltxprogrammer.changed.init.ChangedRegistry;
import net.ltxprogrammer.changed.world.features.structures.facility.FacilityCorridorSection;
import net.ltxprogrammer.changed.world.features.structures.facility.FacilitySinglePiece;
import net.minecraft.resources.ResourceLocation;

public class CorridorType extends PieceType<FacilityCorridorSection> {
   public static final MapCodec<FacilityCorridorSection> CODEC = RecordCodecBuilder.mapCodec(
      instance -> instance.group(
               ResourceLocation.CODEC.fieldOf("template").forGetter(entrance -> entrance.templateName),
               ResourceLocation.CODEC.optionalFieldOf("loot_table").forGetter(entrance -> entrance.lootTable),
               ChangedRegistry.FACILITY_EVENTS.get().byNameCodec().listOf().fieldOf("events").orElseGet(List::of).forGetter(FacilitySinglePiece::getEvents)
            )
            .apply(instance, FacilityCorridorSection::new)
   );

   @Override
   public MapCodec<FacilityCorridorSection> getCodec() {
      return CODEC;
   }

   @Override
   public boolean canBeReplacedBy(PieceType<?> other) {
      return other == ChangedFacilityPieceTypes.TRANSITION.get() || other == ChangedFacilityPieceTypes.SPLIT.get();
   }
}

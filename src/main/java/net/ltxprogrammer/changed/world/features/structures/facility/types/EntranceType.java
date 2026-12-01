package net.ltxprogrammer.changed.world.features.structures.facility.types;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import net.ltxprogrammer.changed.init.ChangedRegistry;
import net.ltxprogrammer.changed.world.features.structures.facility.FacilityEntrance;
import net.ltxprogrammer.changed.world.features.structures.facility.FacilitySinglePiece;
import net.minecraft.resources.ResourceLocation;

public class EntranceType extends PieceType<FacilityEntrance> {
   public static final MapCodec<FacilityEntrance> CODEC = RecordCodecBuilder.mapCodec(
      instance -> instance.group(
               ResourceLocation.CODEC.fieldOf("template").forGetter(entrance -> entrance.templateName),
               ResourceLocation.CODEC.optionalFieldOf("loot_table").forGetter(entrance -> entrance.lootTable),
               ChangedRegistry.FACILITY_EVENTS.get().byNameCodec().listOf().fieldOf("events").orElseGet(List::of).forGetter(FacilitySinglePiece::getEvents)
            )
            .apply(instance, FacilityEntrance::new)
   );

   @Override
   public MapCodec<FacilityEntrance> getCodec() {
      return CODEC;
   }
}

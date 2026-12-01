package net.ltxprogrammer.changed.world.features.structures.facility.types;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import net.ltxprogrammer.changed.init.ChangedRegistry;
import net.ltxprogrammer.changed.world.features.structures.facility.FacilitySinglePiece;
import net.ltxprogrammer.changed.world.features.structures.facility.FacilityTransitionSection;
import net.minecraft.resources.ResourceLocation;

public class TransitionType extends PieceType<FacilityTransitionSection> {
   public static final MapCodec<FacilityTransitionSection> CODEC = RecordCodecBuilder.mapCodec(
      instance -> instance.group(
               ResourceLocation.CODEC.fieldOf("template").forGetter(entrance -> entrance.templateName),
               ResourceLocation.CODEC.optionalFieldOf("loot_table").forGetter(entrance -> entrance.lootTable),
               ChangedRegistry.FACILITY_EVENTS.get().byNameCodec().listOf().fieldOf("events").orElseGet(List::of).forGetter(FacilitySinglePiece::getEvents)
            )
            .apply(instance, FacilityTransitionSection::new)
   );

   @Override
   public MapCodec<FacilityTransitionSection> getCodec() {
      return CODEC;
   }

   @Override
   public boolean canBeReplacedBy(PieceType<?> other) {
      return other == this;
   }
}

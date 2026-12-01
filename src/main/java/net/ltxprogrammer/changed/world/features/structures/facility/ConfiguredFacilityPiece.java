package net.ltxprogrammer.changed.world.features.structures.facility;
import net.minecraft.core.registries.Registries;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.Set;
import net.ltxprogrammer.changed.data.RegistryElementPredicate;
import net.ltxprogrammer.changed.init.ChangedRegistry;
import net.ltxprogrammer.changed.world.features.structures.facility.types.PieceType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.random.Weight;
import net.minecraft.util.random.WeightedEntry;
import net.minecraft.world.level.biome.Biome;

public class ConfiguredFacilityPiece implements WeightedEntry {
   public static Codec<ConfiguredFacilityPiece> CODEC = RecordCodecBuilder.create(
      instance -> instance.group(
               ChangedRegistry.FACILITY_PIECE_TYPES
                  .get()
                  .byNameCodec()
                  .<FacilityPiece>dispatch("type", FacilityPiece::getType, PieceType::getCodec)
                  .fieldOf("piece")
                  .forGetter(ConfiguredFacilityPiece::getFacilityPiece),
               Weight.CODEC.fieldOf("spawn_weight").forGetter(ConfiguredFacilityPiece::getWeight),
               Codec.INT.fieldOf("minimum").orElse(0).forGetter(ConfiguredFacilityPiece::getMinimum),
               Codec.INT.fieldOf("maximum").orElse(20).forGetter(ConfiguredFacilityPiece::getMaximum),
               ChangedRegistry.FACILITY_ZONES
                  .get()
                  .byNameCodec()
                  .listOf()
                  .xmap(Set::copyOf, List::copyOf)
                  .fieldOf("neighboring_zones")
                  .forGetter(ConfiguredFacilityPiece::getConnectsTo),
               RegistryElementPredicate.codec(Registries.BIOME)
                  .fieldOf("surface_biome")
                  .orElseGet(() -> RegistryElementPredicate.forAll(Registries.BIOME))
                  .forGetter(ConfiguredFacilityPiece::getSurfaceBiomePredicate)
            )
            .apply(instance, ConfiguredFacilityPiece::new)
   );
   public final FacilityPiece facilityPiece;
   public final Weight spawnWeight;
   public final int minimum;
   public final int maximum;
   public final Set<Zone> connectsTo;
   public final RegistryElementPredicate<Biome> surfaceBiomePredicate;
   private ResourceLocation name;

   public ConfiguredFacilityPiece(
      FacilityPiece facilityPiece, Weight spawnWeight, int minimum, int maximum, Set<Zone> connectsTo, RegistryElementPredicate<Biome> surfaceBiomePredicate
   ) {
      this.facilityPiece = facilityPiece;
      this.spawnWeight = spawnWeight;
      this.minimum = minimum;
      this.maximum = maximum;
      this.connectsTo = connectsTo;
      this.surfaceBiomePredicate = surfaceBiomePredicate;
   }

   public FacilityPiece getFacilityPiece() {
      return this.facilityPiece;
   }

   public int getMinimum() {
      return this.minimum;
   }

   public int getMaximum() {
      return this.maximum;
   }

   public Weight getWeight() {
      return this.spawnWeight;
   }

   public Set<Zone> getConnectsTo() {
      return this.connectsTo;
   }

   public RegistryElementPredicate<Biome> getSurfaceBiomePredicate() {
      return this.surfaceBiomePredicate;
   }

   public ResourceLocation getName() {
      return this.name;
   }

   public ConfiguredFacilityPiece setName(ResourceLocation name) {
      this.name = name;
      return this;
   }

   public List<FacilityPieceEvent> getEvents() {
      return this.facilityPiece.getEvents();
   }

   @Override
   public String toString() {
      return this.name.toString();
   }
}

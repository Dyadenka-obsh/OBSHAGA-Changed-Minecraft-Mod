package net.ltxprogrammer.changed.world.features.structures.facility;
import net.minecraft.core.registries.BuiltInRegistries;

import com.google.gson.JsonObject;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.JsonOps;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.annotation.Nonnull;
import net.ltxprogrammer.changed.Changed;
import net.ltxprogrammer.changed.init.ChangedRegistry;
import net.ltxprogrammer.changed.util.ResourceUtil;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimplePreparableReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.entity.EntityType;
import org.jetbrains.annotations.NotNull;

public class FacilityZoneEntities extends SimplePreparableReloadListener<List<FacilityZoneEntities.ZoneEntitiesDefinition>> {
   public static final FacilityZoneEntities INSTANCE = new FacilityZoneEntities();
   private final Map<Zone, List<FacilityZoneEntities.ZoneEntitiesDefinition>> facilityZoneSpawns = new HashMap<>();

   private FacilityZoneEntities.ZoneEntitiesDefinition processJSONFile(JsonObject root) {
      return (FacilityZoneEntities.ZoneEntitiesDefinition)((Pair)FacilityZoneEntities.ZoneEntitiesDefinition.CODEC
            .decode(JsonOps.INSTANCE, root)
            .getOrThrow(RuntimeException::new))
         .getFirst();
   }

   @NotNull
   public List<FacilityZoneEntities.ZoneEntitiesDefinition> prepare(ResourceManager resources, @Nonnull ProfilerFiller profiler) {
      return ResourceUtil.processJSONResources(
         new ArrayList<>(),
         resources,
         "facility_zone_spawns",
         (list, filename, id, json) -> list.add(this.processJSONFile(json)),
         (exception, filename) -> Changed.LOGGER.error("Failed to load facility zone spawn configuration from \"{}\" : {}", filename, exception)
      );
   }

   protected void apply(@NotNull List<FacilityZoneEntities.ZoneEntitiesDefinition> output, @NotNull ResourceManager resources, @NotNull ProfilerFiller profiler) {
      for (Zone zone : ChangedRegistry.FACILITY_ZONES.get()) {
         this.facilityZoneSpawns.put(zone, output.stream().filter(definition -> definition.zone == zone).toList());
      }
   }

   public final List<FacilityZoneEntities.ZoneEntitiesDefinition> getSpawns(Zone zone) {
      return this.facilityZoneSpawns.get(zone);
   }

   public static record EntitySpawnDefinition(EntityType<?> entityType, int weight, int minimum, int maximum, int cost) {
      public static final Codec<FacilityZoneEntities.EntitySpawnDefinition> CODEC = RecordCodecBuilder.create(
         instance -> instance.group(
                  BuiltInRegistries.ENTITY_TYPE.byNameCodec().fieldOf("type").forGetter(FacilityZoneEntities.EntitySpawnDefinition::entityType),
                  Codec.INT.fieldOf("weight").forGetter(FacilityZoneEntities.EntitySpawnDefinition::weight),
                  Codec.INT.fieldOf("minimum").forGetter(FacilityZoneEntities.EntitySpawnDefinition::minimum),
                  Codec.INT.fieldOf("maximum").forGetter(FacilityZoneEntities.EntitySpawnDefinition::maximum),
                  Codec.INT.fieldOf("cost").forGetter(FacilityZoneEntities.EntitySpawnDefinition::cost)
               )
               .apply(instance, FacilityZoneEntities.EntitySpawnDefinition::new)
      );
   }

   public static record ZoneEntitiesDefinition(Zone zone, int available, List<FacilityZoneEntities.EntitySpawnDefinition> spawns) {
      public static final Codec<FacilityZoneEntities.ZoneEntitiesDefinition> CODEC = RecordCodecBuilder.create(
         instance -> instance.group(
                  ChangedRegistry.FACILITY_ZONES.get().byNameCodec().fieldOf("zone").forGetter(FacilityZoneEntities.ZoneEntitiesDefinition::zone),
                  Codec.INT.fieldOf("available").forGetter(FacilityZoneEntities.ZoneEntitiesDefinition::available),
                  FacilityZoneEntities.EntitySpawnDefinition.CODEC.listOf().fieldOf("spawns").forGetter(FacilityZoneEntities.ZoneEntitiesDefinition::spawns)
               )
               .apply(instance, FacilityZoneEntities.ZoneEntitiesDefinition::new)
      );
   }
}

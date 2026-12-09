package net.ltxprogrammer.changed.world.features.structures.facility;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableMap.Builder;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import net.ltxprogrammer.changed.Changed;
import net.ltxprogrammer.changed.init.ChangedRegistry;
import net.ltxprogrammer.changed.init.ChangedStructurePieceTypes;
import net.ltxprogrammer.changed.world.data.ActiveFacilityInstance;
import net.ltxprogrammer.changed.world.data.ChangedGameDataAccessor;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;

public class FacilityKeystone extends StructurePiece {
   private ActiveFacilityInstance.Header header;
   private Map<Zone, List<FacilityKeystone.PieceEntry>> piecesByZone;
   private static final Codec<Map<Zone, List<FacilityKeystone.PieceEntry>>> PIECES_BY_ZONE_CODEC = Codec.unboundedMap(
      ChangedRegistry.FACILITY_ZONES.get().byNameCodec(), Codec.list(FacilityKeystone.PieceEntry.CODEC)
   );

   public FacilityKeystone(int genDepth, Map<Zone, List<FacilityKeystone.PieceEntry>> piecesByZone, BoundingBox entrance, RandomSource random) {
      super((StructurePieceType)ChangedStructurePieceTypes.FACILITY_KEYSTONE.get(), genDepth, entrance);
      this.piecesByZone = piecesByZone;
      this.header = new ActiveFacilityInstance.Header();
      this.header
         .initialize(
            (BoundingBox)BoundingBox.encapsulatingBoxes(piecesByZone.values().stream().flatMap(Collection::stream).map(FacilityKeystone.PieceEntry::region)::iterator)
               .orElseThrow(() -> new IllegalStateException("Unable to calculate BoundingBox without pieces")),
            random
         );
   }

   public FacilityKeystone(StructureTemplateManager manager, CompoundTag tag) {
      super((StructurePieceType)ChangedStructurePieceTypes.FACILITY_KEYSTONE.get(), tag);
      this.header = ((Pair<ActiveFacilityInstance.Header, ?>)ActiveFacilityInstance.Header.CODEC
            .decode(NbtOps.INSTANCE, tag.get("header"))
            .getOrThrow())
         .getFirst();
      this.piecesByZone = ((Pair<Map<Zone, List<FacilityKeystone.PieceEntry>>, ?>)PIECES_BY_ZONE_CODEC.decode(NbtOps.INSTANCE, tag.get("piecesByZone"))
            .getPartialOrThrow())
         .getFirst();
   }

   protected void addAdditionalSaveData(StructurePieceSerializationContext context, CompoundTag tag) {
      tag.put("header", ActiveFacilityInstance.Header.CODEC.encodeStart(NbtOps.INSTANCE, this.header).getOrThrow());
      tag.put("piecesByZone", PIECES_BY_ZONE_CODEC.encodeStart(NbtOps.INSTANCE, this.piecesByZone).getOrThrow());
   }

   public void postProcess(
      WorldGenLevel level,
      StructureManager p_226770_,
      ChunkGenerator p_226771_,
      RandomSource p_226772_,
      BoundingBox p_226773_,
      ChunkPos p_226774_,
      BlockPos p_226775_
   ) {
      if (level.getLevel() instanceof ChangedGameDataAccessor gameDataAccessor) {
         CompletableFuture.runAsync(() -> {
            String resourceName = this.header.getResourceName();
            if (!gameDataAccessor.getChangedGameData().facilities.stream().anyMatch(facility -> facility.getHeader().getResourceName().equals(resourceName))) {
               gameDataAccessor.getChangedGameData().trackNewFacility(this.createActiveFacilityInstance());
            }
         }, level.getServer());
      }
   }

   public ActiveFacilityInstance createActiveFacilityInstance() {
      try {
         Builder<Zone, ActiveFacilityInstance.ZoneInfo> zoneInfoBuilder = ImmutableMap.builder();
         this.piecesByZone
            .forEach(
               (zone, boundingBox) -> zoneInfoBuilder.put(
                     zone,
                     new ActiveFacilityInstance.ZoneInfo(
                        FacilityZoneEntities.INSTANCE.getSpawns(zone).stream().map(ActiveFacilityInstance.SpawnInfo::new).toList(),
                        boundingBox.stream().map(entry -> new ActiveFacilityInstance.PieceInfo(entry.pieceName, entry.region, entry.events)).toList(),
                        Optional.empty()
                     )
                  )
            );
         ActiveFacilityInstance facilityInstance = new ActiveFacilityInstance(zoneInfoBuilder.build(), Optional.empty());
         facilityInstance.setHeader(this.header);
         return facilityInstance;
      } catch (Exception var3) {
         Changed.LOGGER.error("Exception while creating ActiveFacilityInstance", var3);
         throw var3;
      }
   }

   public String toString() {
      return "Site " + this.header.name;
   }

   public static record PieceEntry(ResourceLocation pieceName, BoundingBox region, List<FacilityPieceEvent> events) {
      private static final Codec<FacilityKeystone.PieceEntry> CODEC = RecordCodecBuilder.create(
         instance -> instance.group(
                  ResourceLocation.CODEC.fieldOf("name").forGetter(FacilityKeystone.PieceEntry::pieceName),
                  BoundingBox.CODEC.fieldOf("region").forGetter(FacilityKeystone.PieceEntry::region),
                  ChangedRegistry.FACILITY_EVENTS
                     .get()
                     .byNameCodec()
                     .listOf()
                     .fieldOf("events")
                     .orElseGet(List::of)
                     .forGetter(FacilityKeystone.PieceEntry::events)
               )
               .apply(instance, FacilityKeystone.PieceEntry::new)
      );
   }
}

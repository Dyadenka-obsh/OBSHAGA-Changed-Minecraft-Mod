package net.ltxprogrammer.changed.world.data;

import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.ReferenceArrayList;
import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.BiConsumer;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import net.ltxprogrammer.changed.init.ChangedRegistry;
import net.ltxprogrammer.changed.world.features.structures.facility.FacilityPieceEvent;
import net.ltxprogrammer.changed.world.features.structures.facility.FacilityZoneEntities;
import net.ltxprogrammer.changed.world.features.structures.facility.Zone;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.core.Vec3i;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.random.Weight;
import net.minecraft.util.random.WeightedEntry;
import net.minecraft.util.random.WeightedRandomList;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnPlacementType;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.ChunkSource;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.storage.DimensionDataStorage;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class ActiveFacilityInstance {
   private ActiveFacilityInstance.Header header;
   private final Map<Zone, ActiveFacilityInstance.ZoneInfo> zoneInfos;
   @Nullable
   private CompoundTag persistentData;
   private boolean dirty = false;
   public static final Codec<ActiveFacilityInstance> CODEC = RecordCodecBuilder.create(
      instance -> instance.group(
               Codec.unboundedMap(ChangedRegistry.FACILITY_ZONES.get().byNameCodec(), ActiveFacilityInstance.ZoneInfo.CODEC)
                  .fieldOf("zoneInfos")
                  .forGetter(facility -> facility.zoneInfos),
               CompoundTag.CODEC.optionalFieldOf("persistentData").forGetter(facility -> {
                  CompoundTag additional = new CompoundTag();
                  facility.saveAdditionalData(additional);
                  if (!additional.isEmpty()) {
                     facility.getOrCreatePersistentData().put("additionalData", additional);
                  }

                  return Optional.ofNullable(facility.persistentData);
               })
            )
            .apply(instance, ActiveFacilityInstance::new)
   );

   public void setHeader(ActiveFacilityInstance.Header header) {
      this.header = header;
   }

   public ActiveFacilityInstance.Header getHeader() {
      return this.header;
   }

   public ActiveFacilityInstance(Map<Zone, ActiveFacilityInstance.ZoneInfo> zoneInfos, Optional<CompoundTag> persistentData) {
      this.zoneInfos = zoneInfos;
      this.persistentData = persistentData.orElse(null);
      persistentData.ifPresent(tag -> {
         CompoundTag additional = tag.getCompound("additionalData");
         if (!additional.isEmpty()) {
            this.readAdditionalData(additional);
         }
      });
   }

   public boolean isDirty() {
      return this.dirty;
   }

   public void setDirty(boolean value) {
      this.dirty = value;
   }

   public void saveToFile(DimensionDataStorage dataStorage, BiConsumer<File, Tag> tagWriter) {
      File file = dataStorage.getDataFile("facilities/" + this.getHeader().getResourceName());
      CODEC.encodeStart(NbtOps.INSTANCE, this).result().ifPresent(tag -> {
         tagWriter.accept(file, tag);
         this.setDirty(false);
      });
   }

   public static Stream<File> discoverInstances(DimensionDataStorage dataStorage) {
      File[] files = dataStorage.getDataFile("facilities/hook").getParentFile().listFiles((dir, name) -> name.endsWith(".dat"));
      return files == null ? Stream.empty() : Arrays.stream(files);
   }

   public void tick(ServerLevel level) {
      Runnable markDirty = () -> this.setDirty(true);
      this.zoneInfos.forEach((zone, info) -> info.tick(level, markDirty, zone));
   }

   @Nullable
   public CompoundTag getPersistentData() {
      return this.persistentData;
   }

   @NotNull
   public CompoundTag getOrCreatePersistentData() {
      if (this.persistentData == null) {
         this.persistentData = new CompoundTag();
      }

      return this.persistentData;
   }

   public void saveAdditionalData(@NotNull CompoundTag tag) {
   }

   public void readAdditionalData(@NotNull CompoundTag tag) {
   }

   public List<ActiveFacilityInstance.PieceGenerationInfo> getPieceGenerationInfos() {
      List<ActiveFacilityInstance.PieceGenerationInfo> gathered = new ArrayList<>();
      this.zoneInfos
         .forEach(
            (zone, zoneInfo) -> zoneInfo.pieceRegions
                  .forEach(pieceInfo -> gathered.add(new ActiveFacilityInstance.PieceGenerationInfo(pieceInfo.pieceName, pieceInfo.region, zone)))
         );
      return gathered;
   }

   public static class Header {
      public String name;
      public ChunkPos minimum;
      public ChunkPos maximum;
      public static final Codec<ChunkPos> CHUNK_POS_CODEC = Codec.INT_STREAM
         .comapFlatMap(
            stream -> Util.fixedSize(stream, 2).map(values -> new ChunkPos(values[0], values[1])),
            chunkPos -> IntStream.of(chunkPos.x, chunkPos.z)
         )
         .stable();
      public static final Codec<ActiveFacilityInstance.Header> CODEC = RecordCodecBuilder.create(
         instance -> instance.group(
                  Codec.STRING.fieldOf("name").forGetter(header -> header.name),
                  CHUNK_POS_CODEC.fieldOf("minimum").forGetter(header -> header.minimum),
                  CHUNK_POS_CODEC.fieldOf("maximum").forGetter(header -> header.maximum)
               )
               .apply(instance, ActiveFacilityInstance.Header::new)
      );
      private static final List<String> NAME_FRAGMENTS = (List<String>)Util.make(new ArrayList(24), ActiveFacilityInstance.Header::initializeNameFragments);

      public Header() {
      }

      public Header(String name, ChunkPos minimum, ChunkPos maximum) {
         this.name = name;
         this.minimum = minimum;
         this.maximum = maximum;
      }

      public String getResourceName() {
         return String.format("%s_%s.%s_%s.%s", this.name, this.minimum.x, this.minimum.z, this.maximum.x, this.maximum.z);
      }

      public Component getDisplayName() {
         return Component.translatable("facility.site", new Object[]{this.name});
      }

      public boolean readInfoFromName(String fileName) {
         try {
            String[] splits = fileName.split("_");
            this.name = splits[0];
            String[] minSplits = splits[1].split("\\.");
            this.minimum = new ChunkPos(Integer.parseInt(minSplits[0]), Integer.parseInt(minSplits[1]));
            String[] maxSplits = splits[2].split("\\.");
            this.maximum = new ChunkPos(Integer.parseInt(maxSplits[0]), Integer.parseInt(maxSplits[1]));
            return true;
         } catch (Exception var5) {
            return false;
         }
      }

      public boolean shouldBeLoaded(ChunkSource chunkSource) {
         for (int z = this.minimum.z; z <= this.maximum.z; z++) {
            for (int x = this.minimum.x; x <= this.maximum.x; x++) {
               if (chunkSource.hasChunk(x, z)) {
                  return true;
               }
            }
         }

         return false;
      }

      private static void initializeNameFragments(List<String> list) {
         list.add("Alpha");
         list.add("Beta");
         list.add("Gamma");
         list.add("Delta");
         list.add("Epsilon");
         list.add("Zeta");
         list.add("Eta");
         list.add("Theta");
         list.add("Iota");
         list.add("Kappa");
         list.add("Lambda");
         list.add("Mu");
         list.add("Nu");
         list.add("Xi");
         list.add("Omicron");
         list.add("Pi");
         list.add("Rho");
         list.add("Sigma");
         list.add("Tau");
         list.add("Ipsilon");
         list.add("Phi");
         list.add("Chi");
         list.add("Psi");
         list.add("Omega");
      }

      public static String generateRandomName(RandomSource random) {
         int nameLength = random.nextInt(2, 4);
         List<String> fragments = new ArrayList<>(NAME_FRAGMENTS);
         StringBuilder stringBuilder = new StringBuilder();

         for (int i = 0; i < nameLength; i++) {
            int index = random.nextInt(fragments.size());
            if (i > 0) {
               stringBuilder.append(" ");
            }

            stringBuilder.append(fragments.get(index));
            fragments.remove(index);
         }

         return stringBuilder.toString();
      }

      public void initialize(BoundingBox facilitySpan, RandomSource random) {
         this.minimum = new ChunkPos(SectionPos.blockToSectionCoord(facilitySpan.minX()), SectionPos.blockToSectionCoord(facilitySpan.minZ()));
         this.maximum = new ChunkPos(SectionPos.blockToSectionCoord(facilitySpan.maxX()), SectionPos.blockToSectionCoord(facilitySpan.maxZ()));
         this.name = generateRandomName(random);
      }
   }

   public static record PieceGenerationInfo(ResourceLocation pieceName, BoundingBox region, Zone zone) {
   }

   public static class PieceInfo {
      public final ResourceLocation pieceName;
      public final BoundingBox region;
      public final int availableSpawns;
      public int spawnedEntities;
      @Nullable
      private CompoundTag persistentData;
      private final List<FacilityPieceEvent> pieceEvents = new ReferenceArrayList();
      private List<ServerPlayer> playersInside = List.of();
      public static final Codec<ActiveFacilityInstance.PieceInfo> CODEC = RecordCodecBuilder.create(
         instance -> instance.group(
                  ResourceLocation.CODEC.fieldOf("pieceName").forGetter(info -> info.pieceName),
                  BoundingBox.CODEC.fieldOf("region").forGetter(info -> info.region),
                  Codec.INT.fieldOf("availableSpawns").forGetter(info -> info.availableSpawns),
                  Codec.INT.fieldOf("spawnedEntities").forGetter(info -> info.spawnedEntities),
                  CompoundTag.CODEC.optionalFieldOf("persistentData").forGetter(info -> {
                     CompoundTag additional = new CompoundTag();
                     info.saveAdditionalData(additional);
                     if (!additional.isEmpty()) {
                        info.getOrCreatePersistentData().put("additionalData", additional);
                     }

                     return Optional.ofNullable(info.persistentData);
                  })
               )
               .apply(instance, ActiveFacilityInstance.PieceInfo::new)
      );

      public PieceInfo(ResourceLocation pieceName, BoundingBox region, int availableSpawns, int spawnedEntities, Optional<CompoundTag> persistentData) {
         this.pieceName = pieceName;
         this.region = region;
         this.availableSpawns = availableSpawns;
         this.spawnedEntities = spawnedEntities;
         this.persistentData = persistentData.orElse(null);
         persistentData.ifPresent(tag -> {
            CompoundTag additional = tag.getCompound("additionalData");
            if (!additional.isEmpty()) {
               this.readAdditionalData(additional);
            }
         });
      }

      public PieceInfo(ResourceLocation pieceName, BoundingBox region, List<FacilityPieceEvent> events) {
         this(pieceName, region, getAvailableSpawns(region), 0, Optional.empty());
         this.pieceEvents.addAll(events);
      }

      public BoundingBox getRegion() {
         return this.region;
      }

      public boolean isInside(Vec3i position) {
         return this.region.isInside(position);
      }

      public boolean isInside(Entity entity) {
         return BlockPos.betweenClosedStream(entity.getBoundingBox()).anyMatch(this::isInside);
      }

      private static int getAvailableSpawns(BoundingBox region) {
         int mass = (region.getXSpan() - 2) * (region.getYSpan() - 2) * (region.getZSpan() - 2);
         return Mth.clamp(mass / 64, 0, 4);
      }

      public boolean isNotExhausted() {
         return this.spawnedEntities < this.availableSpawns;
      }

      @Nullable
      public CompoundTag getPersistentData() {
         return this.persistentData;
      }

      @NotNull
      public CompoundTag getOrCreatePersistentData() {
         if (this.persistentData == null) {
            this.persistentData = new CompoundTag();
         }

         return this.persistentData;
      }

      public void saveAdditionalData(@NotNull CompoundTag tag) {
         if (!this.pieceEvents.isEmpty()) {
            ListTag eventsListTag = new ListTag();

            for (FacilityPieceEvent event : this.pieceEvents) {
               eventsListTag.add(StringTag.valueOf(ChangedRegistry.FACILITY_EVENTS.getKey(event).toString()));
            }

            tag.put("events", eventsListTag);
         }
      }

      public void readAdditionalData(@NotNull CompoundTag tag) {
         this.pieceEvents.clear();
         if (tag.contains("events")) {
            tag.getList("events", 8)
               .stream()
               .map(StringTag.class::cast)
               .map(StringTag::getAsString)
               .<ResourceLocation>map(ResourceLocation::parse)
               .forEach(key -> {
                  FacilityPieceEvent event = ChangedRegistry.FACILITY_EVENTS.getValue(key);
                  if (event != null) {
                     this.pieceEvents.add(event);
                  }
               });
         }
      }

      public boolean removeEvent(FacilityPieceEvent event) {
         return this.pieceEvents.remove(event);
      }

      @Override
      public String toString() {
         return this.pieceName.toString();
      }

      public List<ServerPlayer> getPlayersInside() {
         return List.copyOf(this.playersInside);
      }

      public void tick(ServerLevel level, Runnable markDirty, Zone zone, List<ServerPlayer> playersInZone) {
         if (!this.pieceEvents.isEmpty()) {
            List<FacilityPieceEvent> pieceEventsCopy = new ReferenceArrayList(this.pieceEvents);
            pieceEventsCopy.forEach(event -> event.onPieceTick(level, this, zone, markDirty));
         }

         List<ServerPlayer> nextPlayersInPiece = new ReferenceArrayList();
         playersInZone.forEach(serverPlayer -> {
            if (this.isInside(serverPlayer)) {
               nextPlayersInPiece.add(serverPlayer);
            }
         });
         this.playersInside.forEach(serverPlayer -> {
            if (!nextPlayersInPiece.contains(serverPlayer)) {
               this.onPlayerLeave(level, serverPlayer, zone, markDirty);
            }
         });
         nextPlayersInPiece.forEach(serverPlayer -> {
            if (!this.playersInside.contains(serverPlayer)) {
               this.onPlayerEnter(level, serverPlayer, zone, markDirty);
            }
         });
         this.playersInside = nextPlayersInPiece;
      }

      protected void onPlayerEnter(ServerLevel level, ServerPlayer player, Zone zone, Runnable markDirty) {
         if (!this.pieceEvents.isEmpty()) {
            List<FacilityPieceEvent> pieceEventsCopy = new ReferenceArrayList(this.pieceEvents);
            pieceEventsCopy.forEach(event -> event.onPlayerEnterPiece(level, player, this, zone, markDirty));
         }
      }

      protected void onPlayerLeave(ServerLevel level, ServerPlayer player, Zone zone, Runnable markDirty) {
         if (!this.pieceEvents.isEmpty()) {
            List<FacilityPieceEvent> pieceEventsCopy = new ReferenceArrayList(this.pieceEvents);
            pieceEventsCopy.forEach(event -> event.onPlayerLeavePiece(level, player, this, zone, markDirty));
         }
      }
   }

   public static class SpawnInfo implements WeightedEntry {
      public final List<ActiveFacilityInstance.SpawnInfo.EntityInfo> spawns;
      public int available;
      public static final Codec<ActiveFacilityInstance.SpawnInfo> CODEC = RecordCodecBuilder.create(
         instance -> instance.group(
                  Codec.list(ActiveFacilityInstance.SpawnInfo.EntityInfo.CODEC).fieldOf("spawns").forGetter(ActiveFacilityInstance.SpawnInfo::getSpawns),
                  Codec.INT.fieldOf("available").forGetter(info -> info.available)
               )
               .apply(instance, ActiveFacilityInstance.SpawnInfo::new)
      );

      public List<ActiveFacilityInstance.SpawnInfo.EntityInfo> getSpawns() {
         return this.spawns;
      }

      public SpawnInfo(FacilityZoneEntities.ZoneEntitiesDefinition definition) {
         this.spawns = definition.spawns().stream().map(spawnDefinition -> new ActiveFacilityInstance.SpawnInfo.EntityInfo(spawnDefinition, 0)).toList();
         this.available = definition.available();
      }

      public SpawnInfo(List<ActiveFacilityInstance.SpawnInfo.EntityInfo> spawns, int available) {
         this.spawns = spawns;
         this.available = available;
      }

      public Weight getWeight() {
         return Weight.of(
            this.spawns
               .stream()
               .filter(ActiveFacilityInstance.SpawnInfo.EntityInfo::isNotExhausted)
               .map(ActiveFacilityInstance.SpawnInfo.EntityInfo::getWeight)
               .reduce(0, (sum, info) -> sum + info.asInt(), Integer::sum)
         );
      }

      public boolean isNotExhausted() {
         return this.spawns.stream().noneMatch(ActiveFacilityInstance.SpawnInfo.EntityInfo::isNotExhausted)
            ? false
            : this.spawns
               .stream()
               .filter(ActiveFacilityInstance.SpawnInfo.EntityInfo::isNotExhausted)
               .anyMatch(info -> info.definition.cost() <= this.available);
      }

      public static class EntityInfo implements WeightedEntry {
         public final FacilityZoneEntities.EntitySpawnDefinition definition;
         public int spawnedCount;
         public static final Codec<ActiveFacilityInstance.SpawnInfo.EntityInfo> CODEC = RecordCodecBuilder.create(
            instance -> instance.group(
                     FacilityZoneEntities.EntitySpawnDefinition.CODEC.fieldOf("definition").forGetter(info -> info.definition),
                     Codec.INT.fieldOf("spawnedCount").forGetter(info -> info.spawnedCount)
                  )
                  .apply(instance, ActiveFacilityInstance.SpawnInfo.EntityInfo::new)
         );

         public EntityInfo(FacilityZoneEntities.EntitySpawnDefinition definition, int spawnedCount) {
            this.definition = definition;
            this.spawnedCount = spawnedCount;
         }

         public Weight getWeight() {
            return Weight.of(this.definition.weight());
         }

         public boolean isNotExhausted() {
            return this.spawnedCount < this.definition.maximum();
         }
      }
   }

   public static class ZoneInfo {
      public final List<ActiveFacilityInstance.SpawnInfo> spawnLists;
      public final List<ActiveFacilityInstance.PieceInfo> pieceRegions;
      @Nullable
      public final BoundingBox zoneRegion;
      @Nullable
      private CompoundTag persistentData;
      public static final Codec<ActiveFacilityInstance.ZoneInfo> CODEC = RecordCodecBuilder.create(
         instance -> instance.group(
                  Codec.list(ActiveFacilityInstance.SpawnInfo.CODEC).fieldOf("spawnLists").forGetter(info -> info.spawnLists),
                  Codec.list(ActiveFacilityInstance.PieceInfo.CODEC).fieldOf("pieceRegions").forGetter(info -> info.pieceRegions),
                  CompoundTag.CODEC.optionalFieldOf("persistentData").forGetter(info -> {
                     CompoundTag additional = new CompoundTag();
                     info.saveAdditionalData(additional);
                     if (!additional.isEmpty()) {
                        info.getOrCreatePersistentData().put("additionalData", additional);
                     }

                     return Optional.ofNullable(info.persistentData);
                  })
               )
               .apply(instance, ActiveFacilityInstance.ZoneInfo::new)
      );

      public ZoneInfo(
         List<ActiveFacilityInstance.SpawnInfo> spawnLists, List<ActiveFacilityInstance.PieceInfo> pieceRegions, Optional<CompoundTag> persistentData
      ) {
         this.spawnLists = spawnLists;
         this.pieceRegions = pieceRegions;
         this.zoneRegion = (BoundingBox)BoundingBox.encapsulatingBoxes(pieceRegions.stream().map(ActiveFacilityInstance.PieceInfo::getRegion)::iterator).orElse(null);
         this.persistentData = persistentData.orElse(null);
         persistentData.ifPresent(tag -> {
            CompoundTag additional = tag.getCompound("additionalData");
            if (!additional.isEmpty()) {
               this.readAdditionalData(additional);
            }
         });
      }

      public Optional<Pair<ActiveFacilityInstance.SpawnInfo, ActiveFacilityInstance.SpawnInfo.EntityInfo>> getNextSpawn(RandomSource random) {
         return WeightedRandomList.create(this.spawnLists.stream().filter(ActiveFacilityInstance.SpawnInfo::isNotExhausted).toList())
            .getRandom(random)
            .map(info -> Pair.of(info, WeightedRandomList.create(info.getSpawns())))
            .map(pair -> pair.mapSecond(list -> list.getRandom(random)))
            .filter(pair -> ((Optional)pair.getSecond()).isPresent())
            .map(pair -> pair.mapSecond(Optional::get));
      }

      public Entity spawnRandomAt(ServerLevel level, @Nullable ActiveFacilityInstance.PieceInfo piece) {
         if (piece == null) {
            return null;
         } else {
            return !piece.isNotExhausted()
               ? null
               : this.getNextSpawn(level.getRandom())
                  .map(
                     pair -> {
                        EntityType<?> entityType = ((ActiveFacilityInstance.SpawnInfo.EntityInfo)pair.getSecond()).definition.entityType();
                        SpawnPlacementType spawnType = SpawnPlacements.getPlacementType(((ActiveFacilityInstance.SpawnInfo.EntityInfo)pair.getSecond()).definition.entityType());
                        List<BlockPos> possibleSpawns = BlockPos.betweenClosedStream(piece.region)
                           .filter(
                              blockPos -> {
                                 BlockPos blockPos1 = blockPos.below();
                                 BlockPos blockPos2 = blockPos.above();
                                 return (piece.isInside(blockPos) || this.pieceRegions.stream().anyMatch(boundingBox -> boundingBox.isInside(blockPos)))
                                    && (piece.isInside(blockPos1) || this.pieceRegions.stream().anyMatch(boundingBox -> boundingBox.isInside(blockPos1)))
                                    && (piece.isInside(blockPos2) || this.pieceRegions.stream().anyMatch(boundingBox -> boundingBox.isInside(blockPos2)));
                              }
                           )
                           .filter(blockPos -> {
                              BlockPos blockPos1 = blockPos.below();
                              BlockPos blockPos2 = blockPos.above();
                              return level.isLoaded(blockPos) && level.isLoaded(blockPos1) && level.isLoaded(blockPos2);
                           })
                           .filter(blockPos -> spawnType.isSpawnPositionOk(level, blockPos, entityType))
                           .<BlockPos>map(BlockPos::new)
                           .toList();
                        if (possibleSpawns.isEmpty()) {
                           return null;
                        } else {
                           Entity entity = entityType.spawn(level, (BlockPos)Util.getRandom(possibleSpawns, level.getRandom()), MobSpawnType.STRUCTURE);
                           if (entity == null) {
                              return null;
                           } else {
                              if (entity instanceof Mob mob) {
                                 mob.setPersistenceRequired();
                              }

                              ActiveFacilityInstance.SpawnInfo var10000 = (ActiveFacilityInstance.SpawnInfo)pair.getFirst();
                              var10000.available = var10000.available - ((ActiveFacilityInstance.SpawnInfo.EntityInfo)pair.getSecond()).definition.cost();
                              ((ActiveFacilityInstance.SpawnInfo.EntityInfo)pair.getSecond()).spawnedCount++;
                              piece.spawnedEntities++;
                              return entity;
                           }
                        }
                     }
                  )
                  .orElse(null);
         }
      }

      public Entity spawnRandom(ServerLevel level) {
         List<ActiveFacilityInstance.PieceInfo> pieces = this.pieceRegions.stream().filter(ActiveFacilityInstance.PieceInfo::isNotExhausted).toList();
         return pieces.isEmpty() ? null : this.spawnRandomAt(level, (ActiveFacilityInstance.PieceInfo)Util.getRandom(pieces, level.random));
      }

      @Nullable
      public CompoundTag getPersistentData() {
         return this.persistentData;
      }

      @NotNull
      public CompoundTag getOrCreatePersistentData() {
         if (this.persistentData == null) {
            this.persistentData = new CompoundTag();
         }

         return this.persistentData;
      }

      public void saveAdditionalData(@NotNull CompoundTag tag) {
      }

      public void readAdditionalData(@NotNull CompoundTag tag) {
      }

      public void tick(ServerLevel level, Runnable markDirty, Zone zone) {
         Entity entity = this.spawnRandom(level);
         if (entity != null) {
            markDirty.run();
         }

         if (this.zoneRegion != null) {
            List<ServerPlayer> playersInZone = level.getPlayers(serverPlayer -> BlockPos.betweenClosedStream(serverPlayer.getBoundingBox()).anyMatch(this.zoneRegion::isInside));
            this.pieceRegions.forEach(info -> info.tick(level, markDirty, zone, playersInZone));
         }
      }
   }
}

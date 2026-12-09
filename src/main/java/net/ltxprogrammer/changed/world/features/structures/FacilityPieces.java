package net.ltxprogrammer.changed.world.features.structures;

import com.google.common.collect.HashMultimap;
import com.google.common.collect.Multimap;
import com.google.gson.JsonObject;
import com.mojang.datafixers.util.Pair;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.JsonOps;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectListIterator;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.Stack;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Predicate;
import java.util.stream.Stream;
import javax.annotation.Nonnull;
import net.ltxprogrammer.changed.Changed;
import net.ltxprogrammer.changed.block.GluBlock;
import net.ltxprogrammer.changed.init.ChangedFacilityPieceTypes;
import net.ltxprogrammer.changed.init.ChangedRegistry;
import net.ltxprogrammer.changed.init.ChangedTags;
import net.ltxprogrammer.changed.util.CollectionUtil;
import net.ltxprogrammer.changed.util.ResourceUtil;
import net.ltxprogrammer.changed.util.StreamUtil;
import net.ltxprogrammer.changed.world.features.structures.facility.ConfiguredFacilityPiece;
import net.ltxprogrammer.changed.world.features.structures.facility.FacilityGenerationStack;
import net.ltxprogrammer.changed.world.features.structures.facility.FacilityKeystone;
import net.ltxprogrammer.changed.world.features.structures.facility.FacilityPiece;
import net.ltxprogrammer.changed.world.features.structures.facility.FacilityPieceCollection;
import net.ltxprogrammer.changed.world.features.structures.facility.FacilityPieceCollectionBuilder;
import net.ltxprogrammer.changed.world.features.structures.facility.FacilityPieceInstance;
import net.ltxprogrammer.changed.world.features.structures.facility.GatherFacilityPiecesEvent;
import net.ltxprogrammer.changed.world.features.structures.facility.GenStep;
import net.ltxprogrammer.changed.world.features.structures.facility.WeightedPieceNeighborSupplier;
import net.ltxprogrammer.changed.world.features.structures.facility.Zone;
import net.ltxprogrammer.changed.world.features.structures.facility.types.PieceType;
import net.ltxprogrammer.changed.world.features.structures.facility.types.StaircaseEndType;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.Direction.Plane;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimplePreparableReloadListener;
import net.minecraft.util.Mth;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.WorldgenRandom;
import net.minecraft.world.level.levelgen.Heightmap.Types;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure.GenerationContext;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePiecesBuilder;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;

public class FacilityPieces extends SimplePreparableReloadListener<Set<ConfiguredFacilityPiece>> {
   public static FacilityPieces INSTANCE = new FacilityPieces();
   private static final Logger LOGGER = LogUtils.getLogger();
   private final Map<PieceType<?>, FacilityPieceCollection> facilityPieceCollections = new HashMap<>();
   private final Set<Zone> zonesWithDefinedPieces = new HashSet<>();

   private ConfiguredFacilityPiece processJSONFile(JsonObject root) {
      return (ConfiguredFacilityPiece)((Pair)ConfiguredFacilityPiece.CODEC.decode(JsonOps.INSTANCE, root).getOrThrow(RuntimeException::new)).getFirst();
   }

   @NotNull
   public Set<ConfiguredFacilityPiece> prepare(ResourceManager resources, @Nonnull ProfilerFiller profiler) {
      return ResourceUtil.processJSONResources(new HashSet<>(), resources, "worldgen/changed/facility", (list, filename, id, json) -> {
         ConfiguredFacilityPiece configured = this.processJSONFile(json).setName(id);
         if (configured.minimum > 0 && configured.facilityPiece.getType() != ChangedFacilityPieceTypes.ROOM.get()) {
            LOGGER.warn("Facility piece {} has a nonzero minimum place count, but is not supported for its type: {}", id, configured.facilityPiece.getType());
         }

         list.add(configured);
      }, (exception, filename) -> LOGGER.error("Failed to load facility piece configuration from \"{}\" : {}", filename, exception));
   }

   protected void apply(@NotNull Set<ConfiguredFacilityPiece> output, @NotNull ResourceManager resources, @NotNull ProfilerFiller profiler) {
      this.facilityPieceCollections.clear();
      this.zonesWithDefinedPieces.clear();

      for (PieceType<?> pieceType : ChangedRegistry.FACILITY_PIECE_TYPES.get()) {
         FacilityPieceCollectionBuilder builder = new FacilityPieceCollectionBuilder();
         output.stream().filter(piece -> piece.getFacilityPiece().getType() == pieceType).forEach(builder::register);
         Changed.postModLoadingEvent(new GatherFacilityPiecesEvent(pieceType, builder));
         this.facilityPieceCollections.put(pieceType, builder.build());
         this.facilityPieceCollections
            .get(pieceType)
            .stream()
            .map(ConfiguredFacilityPiece::getConnectsTo)
            .flatMap(Collection::stream)
            .forEach(this.zonesWithDefinedPieces::add);
      }
   }

   public static FacilityPieceCollection getPiecesOfType(PieceType<?> pieceType) {
      return INSTANCE.facilityPieceCollections.get(pieceType);
   }

   public static boolean isNotCompletelyInsideRegion(BoundingBox boundingBox, BoundingBox region) {
      return boundingBox.minX() < region.minX()
         || boundingBox.minY() < region.minY()
         || boundingBox.minZ() < region.minZ()
         || boundingBox.maxX() > region.maxX()
         || boundingBox.maxY() > region.maxY()
         || boundingBox.maxZ() > region.maxZ();
   }

   private static Predicate<ConfiguredFacilityPiece> pieceConnectsToZone(Zone zone) {
      return configuredFacilityPiece -> configuredFacilityPiece.getConnectsTo().isEmpty() || configuredFacilityPiece.getConnectsTo().contains(zone);
   }

   private static Predicate<ConfiguredFacilityPiece> pieceConnectsToZones(Zone zone, Zone wantedZone) {
      return zone == wantedZone
         ? pieceConnectsToZone(zone)
         : configuredFacilityPiece -> configuredFacilityPiece.getConnectsTo().isEmpty()
               || configuredFacilityPiece.getConnectsTo().contains(zone) && configuredFacilityPiece.getConnectsTo().contains(wantedZone);
   }

   private static Predicate<ConfiguredFacilityPiece> meetsPiecePositionRequirements(FacilityPieces.FacilityGenerationContext context, BoundingBox region) {
      BlockPos center = region.getCenter();
      Set<Holder<Biome>> surfaceBiomes = context.structureContext
         .biomeSource()
         .getBiomesWithin(center.getX(), context.structureContext.chunkGenerator().getSeaLevel(), center.getZ(), 8, context.structureContext.randomState().sampler());
      return configuredFacilityPiece -> surfaceBiomes.stream().anyMatch(configuredFacilityPiece.surfaceBiomePredicate::testHolder);
   }

   private static Predicate<Zone> meetsZonePositionRequirements(FacilityPieces.FacilityGenerationContext context, BoundingBox region) {
      BlockPos center = region.getCenter();
      Set<Holder<Biome>> surfaceBiomes = context.structureContext
         .biomeSource()
         .getBiomesWithin(center.getX(), context.structureContext.chunkGenerator().getSeaLevel(), center.getZ(), 8, context.structureContext.randomState().sampler());
      return zone -> surfaceBiomes.stream().anyMatch(zone.getSurfaceBiomePredicate()::testHolder);
   }

   private static Predicate<ConfiguredFacilityPiece> hasNotReachedMaximum(FacilityPieces.FacilityGenerationContext facilityContext) {
      return nextConfiguredPiece -> nextConfiguredPiece.facilityPiece.getType() == ChangedFacilityPieceTypes.SEAL.get()
            ? true
            : facilityContext.configuredPieceCounts.getOrDefault(nextConfiguredPiece, 0) < nextConfiguredPiece.getMaximum();
   }

   private static int sequentialMatch(Stack<ConfiguredFacilityPiece> stack, Predicate<ConfiguredFacilityPiece> predicate, boolean includingNonSpan) {
      int nonSpan = 0;

      for (int i = stack.size() - 1; i >= 0; i--) {
         ConfiguredFacilityPiece element = stack.elementAt(i);
         if (!includingNonSpan && !element.getFacilityPiece().getType().shouldConsumeSpan()) {
            nonSpan++;
         } else if (!predicate.test(element)) {
            return stack.size() - (i + 1) - nonSpan;
         }
      }

      return stack.size() - nonSpan;
   }

   private static Predicate<ConfiguredFacilityPiece> limitAttempts(PieceType<?> pieceType, Zone zone, int maximumCount) {
      AtomicInteger countedPieces = new AtomicInteger(0);
      AtomicBoolean logEvent = new AtomicBoolean(true);
      return configuredFacilityPiece -> {
         boolean result = countedPieces.getAndIncrement() < maximumCount;
         if (!result && logEvent.getAndSet(false)) {
            Changed.LOGGER
               .debug(
                  "Hit maximum attempts ({}) for piece type {} in zone {} while placing {}", maximumCount, pieceType, zone, configuredFacilityPiece.getName()
               );
         }

         return result;
      };
   }

   private static Optional<FacilityPieces.PlacedFacilityPiece> treeGenerate(
      FacilityPieces.FacilityGenerationContext facilityContext,
      Stack<ConfiguredFacilityPiece> stack,
      FacilityPieceInstance parentStructure,
      GenStep start,
      int genDepth,
      BoundingBox allowedRegion,
      int zoneProtection
   ) {
      BlockPos center = parentStructure.getBoundingBox().getCenter();
      if (center.getY() > facilityContext.structureContext.chunkGenerator().getSeaLevel() - 30) {
         Set<Holder<Biome>> pieceBiomes = facilityContext.structureContext
            .biomeSource()
            .getBiomesWithin(center.getX(), center.getY(), center.getZ(), 2, facilityContext.structureContext.randomState().sampler());
         if (pieceBiomes.stream().anyMatch(pieceBiome -> pieceBiome.is(ChangedTags.Biomes.DENY_FACILITY_PLACEMENT))) {
            return Optional.empty();
         }
      }

      WorldgenRandom random = facilityContext.structureContext.random();
      ConfiguredFacilityPiece configuredParent = stack.peek();
      FacilityPiece parent = configuredParent.getFacilityPiece();
      Zone zone = start.getZone();
      int zoneLength = sequentialMatch(
         stack, configuredPiece -> configuredPiece.getConnectsTo().isEmpty() || configuredPiece.getConnectsTo().contains(zone), false
      );
      Stream<PieceType<?>> pieceTypeStream = StreamUtil.weightedShuffledStream(start.validTypes(), random).map(WeightedPieceNeighborSupplier::getPieceType);
      if (parent.type == ChangedFacilityPieceTypes.STAIRCASE_START.get() || parent.type == ChangedFacilityPieceTypes.STAIRCASE_SECTION.get()) {
         pieceTypeStream = Stream.concat(pieceTypeStream, Stream.of((StaircaseEndType)ChangedFacilityPieceTypes.STAIRCASE_END.get()));
      } else if (genDepth <= 0) {
         pieceTypeStream = Stream.of((PieceType)ChangedFacilityPieceTypes.ROOM.get(), (PieceType)ChangedFacilityPieceTypes.SEAL.get());
      }

      Stream<Pair<PieceType<?>, Zone>> pieceZoneStream = pieceTypeStream.mapMulti(
         (pieceTypex, sink) -> {
            if (zoneProtection <= 0
               && zone != null
               && zoneLength > zone.getMinimumLength()
               && pieceTypex.canBeReplacedBy((PieceType<?>)ChangedFacilityPieceTypes.TRANSITION.get())) {
               int zoneDelta = zoneLength - zone.getMinimumLength();
               if (random.nextInt(4) < zoneDelta) {
                  facilityContext.getRemainingZonesToGenerate(zone)
                     .filter(meetsZonePositionRequirements(facilityContext, parentStructure.getBoundingBox()))
                     .forEach(nextZonex -> sink.accept(Pair.of((PieceType)ChangedFacilityPieceTypes.TRANSITION.get(), nextZonex)));
                  sink.accept(Pair.of(pieceTypex, zone));
               } else {
                  sink.accept(Pair.of(pieceTypex, zone));
                  facilityContext.getRemainingZonesToGenerate(zone)
                     .filter(meetsZonePositionRequirements(facilityContext, parentStructure.getBoundingBox()))
                     .forEach(nextZonex -> sink.accept(Pair.of((PieceType)ChangedFacilityPieceTypes.TRANSITION.get(), nextZonex)));
               }
            } else {
               sink.accept(Pair.of(pieceTypex, zone));
            }
         }
      );
      Iterator<Pair<PieceType<?>, Zone>> pieceZoneIterator = pieceZoneStream.iterator();

      while (pieceZoneIterator.hasNext()) {
         Pair<PieceType<?>, Zone> pair = pieceZoneIterator.next();
         PieceType<?> pieceType = (PieceType<?>)pair.getFirst();
         Zone nextZone = (Zone)pair.getSecond();
         Iterator<ConfiguredFacilityPiece> configuredFacilityPieceIterator = INSTANCE.facilityPieceCollections
            .get(pieceType)
            .shuffledStream(random)
            .filter(
               hasNotReachedMaximum(facilityContext)
                  .and(pieceConnectsToZones(zone, nextZone))
                  .and(meetsPiecePositionRequirements(facilityContext, parentStructure.getBoundingBox()))
                  .and(limitAttempts(pieceType, nextZone, (Integer)Changed.config.server.facilityPlacementAttemptsPerPieceType.get()))
            )
            .iterator();

         while (configuredFacilityPieceIterator.hasNext()) {
            ConfiguredFacilityPiece nextConfiguredPiece = configuredFacilityPieceIterator.next();
            FacilityPiece nextPiece = nextConfiguredPiece.getFacilityPiece();
            FacilityPieceInstance nextStructure = nextPiece.createStructurePiece(facilityContext.structureContext.structureTemplateManager(), genDepth);
            if (nextStructure.setupBoundingBox(facilityContext.builder, start.blockInfo(), random, allowedRegion)) {
               FacilityPieces.PlacedFacilityPiece placed = new FacilityPieces.PlacedFacilityPiece(nextZone, nextConfiguredPiece, nextStructure);
               BlockPos startPos = GluBlock.getConnection(start.blockInfo().pos(), start.blockInfo().state());
               facilityContext.addPiece(placed);
               int nextSpan = pieceType.shouldConsumeSpan() ? genDepth - 1 : genDepth;
               stack.push(nextConfiguredPiece);
               FacilityGenerationStack genStack = new FacilityGenerationStack(stack, nextStructure.getBoundingBox(), facilityContext.structureContext, nextSpan);
               ObjectArrayList<GenStep> starts = new ObjectArrayList();
               nextStructure.addSteps(genStack, starts);
               Util.shuffle(starts, random);
               boolean firstStart = true;
               Set<FacilityPieces.PlacedFacilityPiece> directDependents = new HashSet<>();
               ObjectListIterator var29 = starts.iterator();

               while (var29.hasNext()) {
                  GenStep next = (GenStep)var29.next();
                  if (!next.blockInfo().pos().equals(startPos)) {
                     BlockPos connectorPos = GluBlock.getConnection(next.blockInfo().pos(), next.blockInfo().state());
                     if (!parentStructure.getBoundingBox().isInside(connectorPos)
                        && !directDependents.stream().map(placedDependent -> placedDependent.instance.getBoundingBox()).anyMatch(box -> box.isInside(connectorPos))) {
                        Optional<FacilityPieces.PlacedFacilityPiece> childRoom = treeGenerate(
                           facilityContext,
                           stack,
                           nextStructure,
                           next,
                           firstStart ? nextSpan : nextSpan - 5,
                           allowedRegion,
                           firstStart ? Math.max(zoneProtection - 1, 0) : 5
                        );
                        if (childRoom.isPresent()) {
                           firstStart = false;
                        }

                        childRoom.ifPresent(placedChild -> {
                           directDependents.add(placedChild);
                           placedChild.setParent(placed);
                        });
                     }
                  }
               }

               stack.pop();
               facilityContext.registerDependents(placed, directDependents);
               if (nextPiece.isValidGeneration(new FacilityPieces.PlacedFacilityPiece(zone, configuredParent, parentStructure), directDependents)) {
                  return Optional.of(placed);
               }

               LOGGER.debug("{} denied generation with {} direct dependent(s)", placed.definition.getName(), directDependents.size());
               facilityContext.removePieceAndDependents(placed);
            }
         }
      }

      return Optional.empty();
   }

   private static Optional<FacilityPieces.PlacedFacilityPiece> tryReplaceRoom(
      FacilityPieces.FacilityGenerationContext facilityContext, ConfiguredFacilityPiece requiredPiece, BoundingBox allowedRegion
   ) {
      WorldgenRandom random = facilityContext.structureContext.random();
      List<FacilityPieces.PlacedFacilityPiece> replaceableRooms = facilityContext.piecesByZone
         .entrySet()
         .stream()
         .filter(entry -> requiredPiece.connectsTo.isEmpty() || requiredPiece.connectsTo.contains(entry.getKey()))
         .flatMap(entry -> entry.getValue().stream())
         .filter(
            placedPiece -> placedPiece.parent != null
                  && placedPiece.definition.getFacilityPiece().getType() == ChangedFacilityPieceTypes.ROOM.get()
                  && facilityContext.pieceDependents.get(placedPiece).isEmpty()
                  && facilityContext.configuredPieceCounts.getOrDefault(placedPiece.definition, 0) > placedPiece.definition.minimum
         )
         .filter(placedPiece -> meetsPiecePositionRequirements(facilityContext, placedPiece.parent.instance.getBoundingBox()).test(requiredPiece))
         .toList();
      Stream<FacilityPieces.PlacedFacilityPiece> replacedRoomStream = replaceableRooms.stream().map(replacingPiece -> {
         FacilityPieces.PlacedFacilityPiece parent = replacingPiece.getParent();
         if (parent == null) {
            return null;
         }
         List<GenStep> starts = new ArrayList<>();
         parent.instance.addSteps(null, starts);
         if (starts.isEmpty()) {
            return null;
         } else {
            facilityContext.removePieceAndDependents(replacingPiece);
            FacilityPiece nextPiece = requiredPiece.getFacilityPiece();
            FacilityPieceInstance nextStructure = nextPiece.createStructurePiece(facilityContext.structureContext.structureTemplateManager(), 0);

            for (GenStep start : starts) {
               if (nextStructure.setupBoundingBox(facilityContext.builder, start.blockInfo(), random, allowedRegion)) {
                  FacilityPieces.PlacedFacilityPiece placed = new FacilityPieces.PlacedFacilityPiece(start.getZone(), requiredPiece, nextStructure);
                  placed.setParent(parent);
                  facilityContext.addPiece(placed);
                  facilityContext.registerDependents(parent, Set.of(placed));
                  return placed;
               }
            }

            facilityContext.addPiece(replacingPiece);
            facilityContext.registerDependents(parent, Set.of(replacingPiece));
            return null;
         }
      }).filter(Objects::nonNull);
      return replacedRoomStream.findFirst();
   }

   private static Optional<FacilityPieces.PlacedFacilityPiece> tryPlaceEntrance(
      FacilityPieces.FacilityGenerationContext facilityContext, int genDepth, BlockPos blockPos
   ) {
      Optional<ConfiguredFacilityPiece> entranceNewOpt = INSTANCE.facilityPieceCollections
         .get(ChangedFacilityPieceTypes.ENTRANCE.get())
         .shuffledStream(facilityContext.structureContext.random())
         .filter(meetsPiecePositionRequirements(facilityContext, new BoundingBox(blockPos).inflatedBy(7)))
         .findFirst();
      if (entranceNewOpt.isEmpty()) {
         return Optional.empty();
      } else {
         ConfiguredFacilityPiece entranceNew = entranceNewOpt.get();
         FacilityPieceInstance entrancePiece = entranceNew.getFacilityPiece().createStructurePiece(facilityContext.structureContext.structureTemplateManager(), genDepth);
         ArrayList<Direction> directions = new ArrayList<>(Plane.HORIZONTAL.stream().toList());
         CollectionUtil.shuffle(directions, facilityContext.structureContext.random());

         for (Direction dir : directions) {
            entrancePiece.setRotation(dir);
            entrancePiece.setupBoundingBoxOnBottomCenter(blockPos);
            BoundingBox entranceBB = entrancePiece.getBoundingBox();
            int minXminZ = facilityContext.structureContext
               .chunkGenerator()
               .getBaseHeight(
                  entranceBB.minX() + 1,
                  entranceBB.minZ() + 1,
                  Types.WORLD_SURFACE_WG,
                  facilityContext.structureContext.heightAccessor(),
                  facilityContext.structureContext.randomState()
               );
            int minXmaxZ = facilityContext.structureContext
               .chunkGenerator()
               .getBaseHeight(
                  entranceBB.minX() + 1,
                  entranceBB.maxZ() - 1,
                  Types.WORLD_SURFACE_WG,
                  facilityContext.structureContext.heightAccessor(),
                  facilityContext.structureContext.randomState()
               );
            int maxXminZ = facilityContext.structureContext
               .chunkGenerator()
               .getBaseHeight(
                  entranceBB.maxX() - 1,
                  entranceBB.minZ() + 1,
                  Types.WORLD_SURFACE_WG,
                  facilityContext.structureContext.heightAccessor(),
                  facilityContext.structureContext.randomState()
               );
            int maxXmaxZ = facilityContext.structureContext
               .chunkGenerator()
               .getBaseHeight(
                  entranceBB.maxX() - 1,
                  entranceBB.maxZ() - 1,
                  Types.WORLD_SURFACE_WG,
                  facilityContext.structureContext.heightAccessor(),
                  facilityContext.structureContext.randomState()
               );
            int min = Math.min(Math.min(minXminZ, minXmaxZ), Math.min(maxXminZ, maxXmaxZ));
            int max = Math.max(Math.max(minXminZ, minXmaxZ), Math.max(maxXminZ, maxXmaxZ));
            entrancePiece.setupBoundingBoxOnBottomCenter(new BlockPos(blockPos.getX(), min, blockPos.getZ()));
            if (max - min < 3) {
               break;
            }

            BlockPos testPos = entrancePiece.getRandomStart(facilityContext.structureContext.random());
            double minX = Mth.lerp(
               (double)(testPos.getZ() - entranceBB.minZ()) / (double)entranceBB.getZSpan(), (double)minXminZ, (double)minXmaxZ
            );
            double maxX = Mth.lerp(
               (double)(testPos.getZ() - entranceBB.minZ()) / (double)entranceBB.getZSpan(), (double)maxXminZ, (double)maxXmaxZ
            );
            double height = Mth.lerp((double)(testPos.getX() - entranceBB.minX()) / (double)entranceBB.getXSpan(), minX, maxX);
            if ((double)testPos.getY() < height) {
               break;
            }
         }

         Optional<Zone> zone = entrancePiece.getGluBlocks().stream().map(info -> GluBlock.getZone(info.nbt())).filter(Objects::nonNull).findAny();
         if (zone.isEmpty()) {
            Changed.LOGGER.warn("Facility entrance piece {} is missing glu blocks", entranceNew.getName());
            return Optional.empty();
         } else {
            return Optional.of(new FacilityPieces.PlacedFacilityPiece(zone.get(), entranceNew, entrancePiece));
         }
      }
   }

   public static Optional<FacilityKeystone> generateFacility(StructurePiecesBuilder builder, GenerationContext context, int genDepth, BoundingBox allowedRegion) {
      BlockPos chunkCenter = context.chunkPos().getMiddleBlockPosition(0);
      BlockPos surfacePos = chunkCenter.atY(
         context.chunkGenerator().getBaseHeight(chunkCenter.getX(), chunkCenter.getZ(), Types.WORLD_SURFACE_WG, context.heightAccessor(), context.randomState())
      );
      FacilityPieces.FacilityGenerationContext facilityGenerationContext = new FacilityPieces.FacilityGenerationContext(builder, context);
      Optional<FacilityPieces.PlacedFacilityPiece> entranceOpt = tryPlaceEntrance(facilityGenerationContext, genDepth, surfacePos);
      if (entranceOpt.isEmpty()) {
         return Optional.empty();
      } else {
         FacilityPieces.PlacedFacilityPiece entrance = entranceOpt.get();
         facilityGenerationContext.addPiece(entrance);
         Stack<ConfiguredFacilityPiece> stack = new Stack<>();
         List<GenStep> starts = new ArrayList<>();
         stack.push(entrance.definition);
         entrance.instance.addSteps(new FacilityGenerationStack(stack, entrance.instance.getBoundingBox(), context, genDepth), starts);
         Set<FacilityPieces.PlacedFacilityPiece> directDependents = new HashSet<>();
         if (genDepth > 0) {
            starts.forEach(
               start -> treeGenerate(facilityGenerationContext, stack, entrance.instance, start, genDepth - 1, allowedRegion, 0)
                     .ifPresent(directDependents::add)
            );
         }

         stack.pop();
         if (directDependents.isEmpty()) {
            LOGGER.debug("Skipping entrance that failed to generate neighbors");
            return Optional.empty();
         } else {
            List<Pair<ConfiguredFacilityPiece, Integer>> requiredMap = INSTANCE.facilityPieceCollections
               .values()
               .stream()
               .flatMap(collection -> collection.shuffledStream(context.random()))
               .filter(piece -> piece.getFacilityPiece().getType() == ChangedFacilityPieceTypes.ROOM.get())
               .filter(piece -> piece.getMinimum() > facilityGenerationContext.configuredPieceCounts.getOrDefault(piece, 0))
               .map(configured -> Pair.of(configured, configured.getMinimum() - facilityGenerationContext.configuredPieceCounts.getOrDefault(configured, 0)))
               .toList();
            StreamUtil.shuffledStream(requiredMap, context.random()).forEach(pair -> {
               ConfiguredFacilityPiece requiredPiece = (ConfiguredFacilityPiece)pair.getFirst();
               int count = (Integer)pair.getSecond();
               LOGGER.debug("Attempting to put {} count of {} in generating facility", count, requiredPiece.getName());

               while (count-- > 0) {
                  Optional<FacilityPieces.PlacedFacilityPiece> forcedRoom = tryReplaceRoom(facilityGenerationContext, requiredPiece, allowedRegion);
                  if (!forcedRoom.isPresent()) {
                     LOGGER.debug("Failed to insert {} into facility, skipping remainder", requiredPiece.getName());
                     break;
                  }

                  LOGGER.debug("Successfully inserted {} into facility", requiredPiece.getName());
               }
            });
            Map<Zone, List<FacilityKeystone.PieceEntry>> zoneBoundingBoxes = new HashMap<>();
            facilityGenerationContext.piecesByZone
               .forEach(
                  (zone, pieces) -> zoneBoundingBoxes.put(
                        zone,
                        pieces.stream()
                           .map(pair -> new FacilityKeystone.PieceEntry(pair.definition.getName(), pair.instance.getBoundingBox(), pair.definition.getEvents()))
                           .toList()
                     )
               );

            try {
               return Optional.of(new FacilityKeystone(genDepth, zoneBoundingBoxes, entrance.instance.getBoundingBox(), context.random()));
            } catch (Exception var15) {
               return Optional.empty();
            }
         }
      }
   }

   public static class FacilityGenerationContext {
      public final StructurePiecesBuilder builder;
      public final GenerationContext structureContext;
      public final Map<ConfiguredFacilityPiece, Integer> configuredPieceCounts = new HashMap<>();
      public final Map<Zone, List<FacilityPieces.PlacedFacilityPiece>> piecesByZone = new HashMap<>();
      public final Multimap<FacilityPieces.PlacedFacilityPiece, FacilityPieces.PlacedFacilityPiece> pieceDependents = HashMultimap.create();

      public FacilityGenerationContext(StructurePiecesBuilder builder, GenerationContext structureContext) {
         this.builder = builder;
         this.structureContext = structureContext;
      }

      public Stream<Zone> getRemainingZonesToGenerate(Zone currentZone) {
         return FacilityPieces.INSTANCE
            .zonesWithDefinedPieces
            .stream()
            .filter(zone -> (!zone.isUnique() || !this.piecesByZone.containsKey(zone) || this.piecesByZone.get(zone).isEmpty()) && currentZone != zone);
      }

      private void removeReferencesTo(FacilityPieces.PlacedFacilityPiece piece) {
         StructurePiecesBuilderExtender extender = (StructurePiecesBuilderExtender)this.builder;
         extender.removePiece(piece.instance);
         this.pieceDependents.removeAll(piece);
         this.pieceDependents.values().removeIf(dependent -> dependent == piece);
         this.configuredPieceCounts.computeIfPresent(piece.definition, (k, v) -> Math.max(0, v - 1));
         this.piecesByZone.forEach((zone, list) -> list.removeIf(placed -> placed.instance == piece.instance));
      }

      public void removePieceAndDependents(FacilityPieces.PlacedFacilityPiece placed) {
         ArrayList<FacilityPieces.PlacedFacilityPiece> dependents = new ArrayList<>(this.pieceDependents.get(placed));
         dependents.forEach(this::removeReferencesTo);
         this.removeReferencesTo(placed);
      }

      public void addPiece(FacilityPieces.PlacedFacilityPiece placed) {
         this.builder.addPiece(placed.instance);
         this.configuredPieceCounts.compute(placed.definition, (configuredPiece, count) -> count == null ? 1 : count + 1);
         this.piecesByZone.computeIfAbsent(placed.zone, toMap -> new ArrayList<>()).add(placed);
      }

      public void registerDependents(FacilityPieces.PlacedFacilityPiece placed, Set<FacilityPieces.PlacedFacilityPiece> directDependents) {
         this.pieceDependents.putAll(placed, directDependents);
         directDependents.forEach(directDependent -> this.pieceDependents.putAll(placed, this.pieceDependents.get(directDependent)));
      }
   }

   public static class PlacedFacilityPiece {
      private final Zone zone;
      private final ConfiguredFacilityPiece definition;
      private final FacilityPieceInstance instance;
      FacilityPieces.PlacedFacilityPiece parent;

      public PlacedFacilityPiece(Zone zone, ConfiguredFacilityPiece definition, FacilityPieceInstance instance) {
         this.zone = zone;
         this.definition = definition;
         this.instance = instance;
      }

      public Zone getZone() {
         return this.zone;
      }

      public ConfiguredFacilityPiece getDefinition() {
         return this.definition;
      }

      public FacilityPieceInstance getInstance() {
         return this.instance;
      }

      public void setParent(FacilityPieces.PlacedFacilityPiece placed) {
         this.parent = placed;
      }

      public FacilityPieces.PlacedFacilityPiece getParent() {
         return this.parent;
      }
   }
}

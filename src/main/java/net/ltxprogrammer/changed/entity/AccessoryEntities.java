package net.ltxprogrammer.changed.entity;

import com.google.common.collect.HashMultimap;
import com.google.common.collect.Multimap;
import com.google.gson.JsonObject;
import com.mojang.datafixers.util.Pair;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import javax.annotation.Nonnull;
import net.ltxprogrammer.changed.Changed;
import net.ltxprogrammer.changed.data.AccessorySlotType;
import net.ltxprogrammer.changed.data.AccessorySlots;
import net.ltxprogrammer.changed.data.RegistryElementPredicate;
import net.ltxprogrammer.changed.entity.beast.CustomLatexEntity;
import net.ltxprogrammer.changed.init.ChangedRegistry;
import net.ltxprogrammer.changed.network.ChangedPackets;
import net.ltxprogrammer.changed.network.packet.AccessorySyncPacket;
import net.ltxprogrammer.changed.network.packet.ChangedPacket;
import net.ltxprogrammer.changed.util.Cacheable;
import net.ltxprogrammer.changed.util.EntityUtil;
import net.ltxprogrammer.changed.util.ResourceUtil;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimplePreparableReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.neoforged.fml.LogicalSide;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class AccessoryEntities extends SimplePreparableReloadListener<List<Pair<RegistryElementPredicate<EntityType<?>>, AccessorySlotType>>> {
    public static final AccessoryEntities INSTANCE = new AccessoryEntities();

    @FunctionalInterface
    public interface AccessoryMenuReopenHook {
        void reopenIfNeeded(ServerPlayer player);
    }

    @Nullable
    private static AccessoryMenuReopenHook menuReopenHook = null;

    public static void setMenuReopenHook(AccessoryMenuReopenHook hook) {
        menuReopenHook = hook;
    }

    private List<Pair<RegistryElementPredicate<EntityType<?>>, AccessorySlotType>> validEntitiesPreCache = null;
    private final Cacheable<Multimap<EntityType<?>, AccessorySlotType>> validEntities = Cacheable.<Multimap<EntityType<?>, AccessorySlotType>>of(() -> {
        Multimap<EntityType<?>, AccessorySlotType> working = HashMultimap.create();
        if (this.validEntitiesPreCache != null) {
            this.validEntitiesPreCache.forEach(pair ->
                pair.getFirst().getValues().forEach(entityType -> working.put(entityType, pair.getSecond()))
            );
            this.validEntitiesPreCache = null;
        }
        return working;
    }).preResolved(HashMultimap.create());

    public static EntityType<?> getApparentEntityType(LivingEntity entity) {
        entity = EntityUtil.maybeGetOverlaying(entity);
        if (entity instanceof CustomLatexEntity customLatex) {
            return customLatex.getEntityTypeForAccessories();
        }
        return entity.getType();
    }

    public void forceReloadAccessories(LivingEntity entity) {
        AccessorySlots.getForEntity(entity).ifPresent(slots -> {
            Set<AccessorySlotType> slotsBefore = slots.getSlotTypes().collect(Collectors.toSet());
            if (slots.initialize(this.canEntityTypeUseSlot(getApparentEntityType(entity)), AccessorySlots.defaultInvalidHandler(entity))) {
                Set<AccessorySlotType> slotsAfter = slots.getSlotTypes().collect(Collectors.toSet());
                if (!entity.level().isClientSide) {
                    ChangedPackets.sendToPlayersTrackingEntityAndSelf(entity, new AccessorySyncPacket(entity.getId(), slots));
                    if ((!slotsBefore.containsAll(slotsAfter) || !slotsAfter.containsAll(slotsBefore))
                        && entity instanceof ServerPlayer player
                        && menuReopenHook != null) {
                        menuReopenHook.reopenIfNeeded(player);
                    }
                }
            }
        });
    }

    public Predicate<AccessorySlotType> canEntityTypeUseSlot(EntityType<?> entityType) {
        Collection<AccessorySlotType> allowedSlots = this.validEntities.get().get(entityType);
        return allowedSlots::contains;
    }

    private List<Pair<RegistryElementPredicate<EntityType<?>>, AccessorySlotType>> processJSONFile(JsonObject root) {
        List<Pair<RegistryElementPredicate<EntityType<?>>, AccessorySlotType>> working = new ArrayList<>();
        root.getAsJsonArray("entities").forEach(entity -> {
            RegistryElementPredicate<EntityType<?>> predicate = RegistryElementPredicate.parseString(BuiltInRegistries.ENTITY_TYPE, entity.getAsString());
            predicate.throwIfMissing();
            root.getAsJsonArray("slots").forEach(slot ->
                working.add(Pair.of(predicate, ChangedRegistry.ACCESSORY_SLOTS.getValue(ResourceLocation.parse(slot.getAsString()))))
            );
        });
        return working;
    }

    @NotNull
    @Override
    protected List<Pair<RegistryElementPredicate<EntityType<?>>, AccessorySlotType>> prepare(
        @NotNull ResourceManager resources, @Nonnull ProfilerFiller profiler
    ) {
        return ResourceUtil.processJSONResources(
            new ArrayList<>(),
            resources,
            "accessories/entities",
            (list, filename, id, json) -> list.addAll(this.processJSONFile(json)),
            (exception, filename) -> Changed.LOGGER.error("Failed to load entities for AccessorySlots from \"{}\" : {}", filename, exception)
        );
    }

    @Override
    protected void apply(
        @NotNull List<Pair<RegistryElementPredicate<EntityType<?>>, AccessorySlotType>> output,
        @NotNull ResourceManager resources,
        @NotNull ProfilerFiller profiler
    ) {
        this.validEntitiesPreCache = output;
        this.validEntities.clear();
    }

    public AccessoryEntities.SyncPacket syncPacket() {
        return new AccessoryEntities.SyncPacket(this.validEntities.get());
    }

    public AccessoryEntities.SyncPacket syncPacket(ServerPlayer receiver) {
        return AccessorySlots.getForEntity(receiver)
            .map(slots -> new AccessoryEntities.SyncPacket(this.validEntities.get(), new AccessorySyncPacket(receiver.getId(), slots)))
            .orElseGet(this::syncPacket);
    }

    public static class SyncPacket implements ChangedPacket {
        public static final CustomPacketPayload.Type<SyncPacket> TYPE = new CustomPacketPayload.Type<>(
            Changed.modResource("accessory_entities_sync")
        );

        private final Multimap<EntityType<?>, AccessorySlotType> map;
        @Nullable
        private final AccessorySyncPacket receiverAccessories;

        protected SyncPacket(Multimap<EntityType<?>, AccessorySlotType> map) {
            this(map, null);
        }

        protected SyncPacket(Multimap<EntityType<?>, AccessorySlotType> map, @Nullable AccessorySyncPacket receiverAccessories) {
            this.map = map;
            this.receiverAccessories = receiverAccessories;
        }

        public SyncPacket(RegistryFriendlyByteBuf buffer) {
            this.map = HashMultimap.create();
            buffer.readMap(FriendlyByteBuf::readInt, mapBuffer -> mapBuffer.readCollection(HashSet::new, FriendlyByteBuf::readInt))
                .forEach((key, slots) -> {
                    EntityType<?> entityType = BuiltInRegistries.ENTITY_TYPE.byId(key);
                    for (Integer slotTypeId : slots) {
                        this.map.put(entityType, ChangedRegistry.ACCESSORY_SLOTS.getValue(slotTypeId));
                    }
                });
            this.receiverAccessories = buffer.readOptional(buf -> new AccessorySyncPacket((RegistryFriendlyByteBuf) buf)).orElse(null);
        }

        @Override
        public CustomPacketPayload.Type<SyncPacket> type() {
            return TYPE;
        }

        @Override
        public void write(RegistryFriendlyByteBuf buffer) {
            HashMap<Integer, Set<Integer>> intMap = new HashMap<>();
            this.map.forEach((entityType, slotType) ->
                intMap.computeIfAbsent(BuiltInRegistries.ENTITY_TYPE.getId(entityType), id -> new HashSet<>())
                    .add(ChangedRegistry.ACCESSORY_SLOTS.getID(slotType))
            );
            buffer.writeMap(intMap, FriendlyByteBuf::writeInt, (setBuffer, intSet) -> setBuffer.writeCollection(intSet, FriendlyByteBuf::writeInt));
            buffer.writeOptional(Optional.ofNullable(this.receiverAccessories), (opt, v) -> v.write((RegistryFriendlyByteBuf) opt));
        }

        @Override
        public CompletableFuture<Void> handle(IPayloadContext context, CompletableFuture<Level> levelFuture, Executor sidedExecutor) {
            if (context.flow().isClientbound()) {
                AccessoryEntities.INSTANCE.validEntities.clear();
                AccessoryEntities.INSTANCE.validEntities.forceValue(this.map);
                return this.receiverAccessories != null
                    ? this.receiverAccessories.handle(context, levelFuture, sidedExecutor)
                    : CompletableFuture.completedFuture(null);
            }
            return CompletableFuture.failedFuture(this.makeIllegalSideException(LogicalSide.SERVER, LogicalSide.CLIENT));
        }
    }
}

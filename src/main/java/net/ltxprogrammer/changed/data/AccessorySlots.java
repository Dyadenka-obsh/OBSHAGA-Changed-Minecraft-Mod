package net.ltxprogrammer.changed.data;

import com.mojang.datafixers.util.Pair;
import it.unimi.dsi.fastutil.objects.Object2ObjectArrayMap;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.Map.Entry;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.BiConsumer;
import java.util.function.BiFunction;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import net.ltxprogrammer.changed.Changed;
import net.ltxprogrammer.changed.entity.ChangedEntity;
import net.ltxprogrammer.changed.entity.LivingEntityDataExtension;
import net.ltxprogrammer.changed.extension.ChangedCompatibility;
import net.ltxprogrammer.changed.init.ChangedRegistry;
import net.ltxprogrammer.changed.init.ChangedSounds;
import net.ltxprogrammer.changed.item.AccessoryItem;
import net.ltxprogrammer.changed.item.ExtendedItemProperties;
import net.ltxprogrammer.changed.network.ChangedPackets;
import net.ltxprogrammer.changed.network.packet.AccessoryEventPacket;
import net.ltxprogrammer.changed.network.packet.AccessorySyncPacket;
import net.ltxprogrammer.changed.util.Cacheable;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.gameevent.GameEvent;
import net.neoforged.bus.api.Event;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class AccessorySlots implements Container {
    private static final Logger LOGGER = LogManager.getLogger(AccessorySlots.class);

    @Nullable
    public final LivingEntity owner;
    private final Map<AccessorySlotType, ItemStack> items = new Object2ObjectArrayMap<>();
    private final Map<AccessorySlotType, ItemStack> lastItems = new Object2ObjectArrayMap<>();
    private final List<ItemStack> invalidItems = new ObjectArrayList<>();
    private final Cacheable<List<AccessorySlotType>> orderedSlots = Cacheable.of(() -> {
        ChangedRegistry.RegistryHolder<AccessorySlotType> registry = ChangedRegistry.ACCESSORY_SLOTS;
        ArrayList<Pair<AccessorySlotType, Integer>> sorted = new ArrayList<>(
            registry.getValues().stream().filter(this.items::containsKey).map(slotType -> Pair.of(slotType, registry.getID(slotType))).toList()
        );
        sorted.sort(Comparator.comparingInt(Pair::getSecond));
        return sorted.stream().map(Pair::getFirst).toList();
    });
    public static final AccessorySlots DUMMY = new AccessorySlots(null);

    public static void openAccessoriesMenu(@NotNull LivingEntity entity, ItemStack carried) {
        if (entity.level().isClientSide) {
            ChangedPackets.sendToServer(new AccessorySyncPacket(entity.getId(), carried));
        }
    }

    public AccessorySlots(@Nullable LivingEntity owner) {
        this.owner = owner;
    }

    public AccessorySlots() {
        this.owner = null;
    }

    @Nullable
    public AccessorySlotType getSlotTypeByIndex(int slot) {
        List<AccessorySlotType> sorted = this.orderedSlots.get();
        return !sorted.isEmpty() && sorted.size() > slot ? sorted.get(slot) : null;
    }

    public List<AccessorySlotType> getOrderedSlots() {
        return this.orderedSlots.get();
    }

    @Nullable
    public Integer getSlotIndexByType(AccessorySlotType slotType) {
        List<AccessorySlotType> sorted = this.orderedSlots.get();
        for (int i = 0; i < sorted.size(); i++) {
            if (sorted.get(i) == slotType) {
                return i;
            }
        }
        return null;
    }

    public static Optional<AccessorySlots> getForEntity(LivingEntity livingEntity) {
        if (livingEntity instanceof ChangedEntity changedEntity && changedEntity.getUnderlyingPlayer() != null) {
            return getForEntity(changedEntity.getUnderlyingPlayer());
        }
        return livingEntity instanceof LivingEntityDataExtension extension ? extension.getAccessorySlots() : Optional.empty();
    }

    public static boolean isWearing(LivingEntity livingEntity, Predicate<ItemStack> predicate) {
        return getForEntity(livingEntity).map(slots -> slots.getItems().anyMatch(predicate)).orElse(false);
    }

    public static boolean isSlotAvailable(LivingEntity livingEntity, AccessorySlotType slot) {
        return getForEntity(livingEntity).flatMap(slots -> slots.getItem(slot)).map(ItemStack::isEmpty).orElse(false);
    }

    public static boolean tryReplaceSlot(LivingEntity livingEntity, AccessorySlotType slot, ItemStack itemStack) {
        return getForEntity(livingEntity)
            .filter(slots -> slots.hasSlot(slot))
            .map(slots -> {
                Consumer<ItemStack> invalidHandler = defaultInvalidHandler(livingEntity);
                Optional<ItemStack> oldStack = slots.getItem(slot);
                oldStack.ifPresent(invalidHandler);
                slots.setItem(slot, itemStack);
                if (itemStack.isEmpty()) {
                    return true;
                }
                slots.getSlotTypes()
                    .filter(otherSlot -> otherSlot != slot)
                    .forEach(otherSlot -> {
                        ItemStack otherStack = slots.getItem(otherSlot).orElse(ItemStack.EMPTY);
                        if (otherStack.isEmpty()) {
                            return;
                        }
                        if (itemStack.getItem() instanceof AccessoryItem accessoryItem
                            && (!accessoryItem.allowedWith(itemStack, otherStack, livingEntity, slot, otherSlot)
                                || accessoryItem.shouldDisableSlot(new AccessorySlotContext<>(livingEntity, slot, itemStack), otherSlot))) {
                            invalidHandler.accept(otherStack);
                            slots.setItem(otherSlot, ItemStack.EMPTY);
                        }
                        if (otherStack.getItem() instanceof AccessoryItem accessoryItem
                            && (!accessoryItem.allowedWith(otherStack, itemStack, livingEntity, otherSlot, slot)
                                || accessoryItem.shouldDisableSlot(new AccessorySlotContext<>(livingEntity, otherSlot, otherStack), slot))) {
                            invalidHandler.accept(otherStack);
                            slots.setItem(otherSlot, ItemStack.EMPTY);
                        }
                    });
                return true;
            })
            .orElse(false);
    }

    public static void equipEventAndSound(LivingEntity entity, ItemStack stack) {
        if (stack.getItem() instanceof ExtendedItemProperties ext) {
            Holder<SoundEvent> soundevent = ext.getEquipSound(stack);
            if (!stack.isEmpty() && soundevent != null && !entity.isSpectator()) {
                entity.gameEvent(GameEvent.EQUIP);
                if (!entity.level().isClientSide) {
                    ChangedSounds.broadcastSound(entity, soundevent.value().getLocation(), 1.0F, 1.0F);
                }
            }
        }
    }

    public static void onBrokenAccessory(LivingEntity livingEntity, AccessorySlotType slotType) {
        if (!livingEntity.level().isClientSide) {
            ChangedPackets.sendToPlayersTrackingEntityAndSelf(livingEntity, new AccessoryEventPacket(livingEntity.getId(), slotType, 1));
        }
    }

    public static void onInteractAccessory(LivingEntity livingEntity, AccessorySlotType slotType) {
        AccessoryEventPacket packet = new AccessoryEventPacket(livingEntity.getId(), slotType, 2);
        if (livingEntity.level().isClientSide) {
            ChangedPackets.sendToServer(packet);
        } else {
            ChangedPackets.sendToPlayersTrackingEntityAndSelf(livingEntity, packet);
        }
    }

    public boolean isItemAllowedWithOthers(AccessorySlotType slotType, ItemStack stack) {
        if (!slotType.canHoldItem(stack, this.owner)) {
            return false;
        }
        if (stack.isEmpty()) {
            return true;
        }
        return ChangedRegistry.ACCESSORY_SLOTS
            .getValues()
            .stream()
            .filter(otherSlotType -> otherSlotType != slotType)
            .allMatch(otherSlotType -> {
                ItemStack otherStack = this.getItem(otherSlotType).orElse(ItemStack.EMPTY);
                if (otherStack.isEmpty()) {
                    return true;
                }
                if (stack.getItem() instanceof AccessoryItem accessoryItem
                    && (!accessoryItem.allowedWith(stack, otherStack, this.owner, slotType, otherSlotType)
                        || accessoryItem.shouldDisableSlot(new AccessorySlotContext<>(this.owner, slotType, stack), otherSlotType))) {
                    return false;
                }
                if (otherStack.getItem() instanceof AccessoryItem accessoryItem
                    && (!accessoryItem.allowedWith(otherStack, stack, this.owner, otherSlotType, slotType)
                        || accessoryItem.shouldDisableSlot(new AccessorySlotContext<>(this.owner, otherSlotType, otherStack), slotType))) {
                    return false;
                }
                return true;
            });
    }

    public boolean initialize(Predicate<AccessorySlotType> allowedSlots, Consumer<ItemStack> removed) {
        AtomicBoolean stateChanged = new AtomicBoolean(!this.invalidItems.isEmpty());
        this.invalidItems.forEach(removed);
        this.invalidItems.clear();

        for (AccessorySlotType slotType : this.items.keySet().stream().filter(allowedSlots.negate().or(Objects::isNull)).collect(Collectors.toSet())) {
            removed.accept(this.items.get(slotType));
            this.items.remove(slotType);
            stateChanged.set(true);
        }

        ChangedRegistry.ACCESSORY_SLOTS.getValues().stream().filter(allowedSlots).forEach(slotType -> this.items.computeIfAbsent(slotType, x -> {
            stateChanged.set(true);
            return ItemStack.EMPTY;
        }));
        this.items
            .entrySet()
            .stream()
            .filter(entry -> !this.isItemAllowedWithOthers(entry.getKey(), entry.getValue()))
            .filter(entry -> !entry.getValue().isEmpty())
            .map(Entry::getKey)
            .toList()
            .forEach(slotType -> {
                removed.accept(this.items.get(slotType));
                this.items.put(slotType, ItemStack.EMPTY);
                stateChanged.set(true);
            });
        this.orderedSlots.clear();
        return stateChanged.getAcquire();
    }

    public void tick() {
        for (Entry<AccessorySlotType, ItemStack> entry : this.items.entrySet()) {
            if (entry.getKey() != null && entry.getValue().getItem() instanceof AccessoryItem accessoryItem) {
                accessoryItem.accessoryTick(AccessorySlotContext.of(this.owner, entry.getKey()));
            }
        }
    }

    public void onEntitySwing(InteractionHand hand) {
        for (Entry<AccessorySlotType, ItemStack> entry : this.items.entrySet()) {
            if (entry.getKey() != null && entry.getValue().getItem() instanceof AccessoryItem accessoryItem) {
                accessoryItem.accessorySwing(AccessorySlotContext.of(this.owner, entry.getKey()), hand);
            }
        }
    }

    public void onEntityAttack(InteractionHand hand, Entity target) {
        for (Entry<AccessorySlotType, ItemStack> entry : this.items.entrySet()) {
            if (entry.getKey() != null && entry.getValue().getItem() instanceof AccessoryItem accessoryItem) {
                accessoryItem.accessoryAttack(AccessorySlotContext.of(this.owner, entry.getKey()), hand, target);
            }
        }
    }

    public float onEntityDamage(DamageSource source, float amount) {
        for (Entry<AccessorySlotType, ItemStack> entry : this.items.entrySet()) {
            if (entry.getKey() != null && entry.getValue().getItem() instanceof AccessoryItem accessoryItem) {
                amount = accessoryItem.accessoryHurt(AccessorySlotContext.of(this.owner, entry.getKey()), source, amount);
            }
        }
        return amount;
    }

    public boolean moveToSlot(@Nullable AccessorySlotType slot, ItemStack stack) {
        if (slot == null || !this.items.containsKey(slot) || !this.isItemAllowedWithOthers(slot, stack)) {
            return false;
        }
        ItemStack oldStack = this.items.get(slot);
        if (oldStack.isEmpty()) {
            this.items.put(slot, stack.copy());
            stack.setCount(0);
        } else if (ItemStack.isSameItemSameComponents(stack, oldStack)) {
            int maxMove = oldStack.getMaxStackSize() - oldStack.getCount();
            int toMove = Math.min(stack.getCount(), maxMove);
            oldStack.grow(toMove);
            stack.shrink(toMove);
        }
        return stack.isEmpty();
    }

    public void forEachAttributeModifier(BiConsumer<Holder<Attribute>, AttributeModifier> consumer) {
        this.forEachSlot((slotType, stack) -> stack.forEachModifier(slotType.getEquivalentSlot(), consumer));
    }

    public boolean quickMoveStack(ItemStack stack) {
        for (AccessorySlotType slot : this.items.keySet()) {
            if (this.moveToSlot(slot, stack)) {
                return true;
            }
        }
        return stack.isEmpty();
    }

    public boolean hasSlot(AccessorySlotType slotType) {
        return this.items.containsKey(slotType);
    }

    public void forEachSlot(BiConsumer<AccessorySlotType, ItemStack> consumer) {
        for (Entry<AccessorySlotType, ItemStack> entry : this.items.entrySet()) {
            if (entry.getKey() != null) {
                consumer.accept(entry.getKey(), entry.getValue());
            }
        }
    }

    public void forEachItem(Consumer<ItemStack> consumer) {
        for (ItemStack stack : this.items.values()) {
            if (!stack.isEmpty()) {
                consumer.accept(stack);
            }
        }
    }

    public Stream<ItemStack> getItems() {
        return this.items.values().stream().filter(stack -> !stack.isEmpty());
    }

    public Stream<AccessorySlotType> getSlotTypes() {
        return this.items.keySet().stream();
    }

    @NotNull
    public Optional<ItemStack> getItem(AccessorySlotType slotType) {
        return this.items.containsKey(slotType) ? Optional.of(this.items.get(slotType)) : Optional.empty();
    }

    public ItemStack getLastItem(AccessorySlotType slotType) {
        return Objects.requireNonNullElse(this.lastItems.get(slotType), ItemStack.EMPTY);
    }

    public void setLastItem(AccessorySlotType slotType, ItemStack stack) {
        this.lastItems.put(slotType, stack);
    }

    public Set<AccessorySlotType> getAccessorySlotsForItem(ItemStack stack) {
        return this.items.keySet().stream().filter(slotType -> slotType.canHoldItem(stack, this.owner)).collect(Collectors.toSet());
    }

    public <T> Stream<T> getMergedStream(BiFunction<AccessorySlotType, ItemStack, T> mapper) {
        return this.items.entrySet().stream().mapMulti((entry, sink) -> sink.accept(mapper.apply(entry.getKey(), entry.getValue())));
    }

    public boolean anyItemMatches(Predicate<ItemStack> predicate) {
        return this.getItems().anyMatch(predicate);
    }

    private void emptySlots() {
        this.items.keySet().forEach(slotType -> this.items.put(slotType, ItemStack.EMPTY));
    }

    public CompoundTag save(HolderLookup.Provider provider) {
        CompoundTag tag = new CompoundTag();
        this.forEachSlot((slotType, stack) -> {
            ResourceLocation key = ChangedRegistry.ACCESSORY_SLOTS.getKey(slotType);
            if (key != null) {
                tag.put(key.toString(), stack.saveOptional(provider));
            }
        });
        return tag;
    }

    public CompoundTag save() {
        return this.save(Objects.requireNonNull(this.owner, "AccessorySlots owner required when saving without provider").registryAccess());
    }

    public void load(HolderLookup.Provider provider, CompoundTag tag) {
        this.emptySlots();
        tag.getAllKeys().forEach(key -> {
            ResourceLocation id = ResourceLocation.parse(key);
            ItemStack value = ItemStack.parseOptional(provider, tag.getCompound(key));
            if (!ChangedRegistry.ACCESSORY_SLOTS.get().containsKey(id)) {
                this.invalidItems.add(value);
                LOGGER.warn("Could not find slot of type {}", id);
            } else {
                AccessorySlotType slotType = ChangedRegistry.ACCESSORY_SLOTS.getValue(id);
                this.items.put(slotType, value);
                this.orderedSlots.clear();
            }
        });
    }

    public void load(CompoundTag tag) {
        this.load(Objects.requireNonNull(this.owner, "AccessorySlots owner required when loading without provider").registryAccess(), tag);
    }

    public void writeNetwork(RegistryFriendlyByteBuf buffer) {
        buffer.writeMap(
            this.items,
            ChangedRegistry.ACCESSORY_SLOTS::writeRegistryObject,
            (byteBuf, stack) -> ItemStack.OPTIONAL_STREAM_CODEC.encode(buffer, stack)
        );
    }

    public void readNetwork(RegistryFriendlyByteBuf buffer) {
        this.emptySlots();
        this.items.putAll(
            buffer.readMap(
                ChangedRegistry.ACCESSORY_SLOTS::readRegistryObject,
                byteBuf -> ItemStack.OPTIONAL_STREAM_CODEC.decode(buffer)
            )
        );
    }

    public void setAll(AccessorySlots other, boolean empty) {
        if (empty) {
            this.items.clear();
        }
        this.items.putAll(other.items);
    }

    public static Consumer<ItemStack> defaultInvalidHandler(LivingEntity entity) {
        return entity instanceof Player player ? stack -> ItemHandlerHelper.giveItemToPlayer(player, stack) : dropItemHandler(entity);
    }

    public static Consumer<ItemStack> dropItemHandler(LivingEntity entity) {
        return entity instanceof Player player
            ? stack -> {
                if (!stack.isEmpty()) {
                    player.drop(stack, true, false);
                }
            }
            : stack -> {
                if (!stack.isEmpty()) {
                    ItemEntity itemEntity = new ItemEntity(entity.level(), entity.getX(), entity.getY() + 0.5, entity.getZ(), stack);
                    itemEntity.setPickUpDelay(40);
                    itemEntity.setDeltaMovement(itemEntity.getDeltaMovement().multiply(0.0, 1.0, 0.0));
                    entity.level().addFreshEntity(itemEntity);
                }
            };
    }

    @Override
    public int getContainerSize() {
        return (int) this.items.keySet().stream().filter(Objects::nonNull).count();
    }

    @Override
    public boolean isEmpty() {
        return this.items.values().stream().allMatch(ItemStack::isEmpty);
    }

    @Override
    public ItemStack getItem(int id) {
        return Objects.requireNonNullElse(this.items.get(this.getSlotTypeByIndex(id)), ItemStack.EMPTY);
    }

    @Override
    public ItemStack removeItem(int id, int count) {
        AccessorySlotType slotType = this.getSlotTypeByIndex(id);
        return slotType != null && !this.items.get(slotType).isEmpty() && count > 0 ? this.items.get(slotType).split(count) : ItemStack.EMPTY;
    }

    @Override
    public ItemStack removeItemNoUpdate(int id) {
        AccessorySlotType slotType = this.getSlotTypeByIndex(id);
        ItemStack taken = this.items.get(slotType);
        if (taken.isEmpty()) {
            return ItemStack.EMPTY;
        }
        this.items.put(slotType, ItemStack.EMPTY);
        return taken;
    }

    public void setItem(@Nullable AccessorySlotType slotType, ItemStack stack) {
        if (slotType != null && this.items.containsKey(slotType)) {
            this.items.put(slotType, stack);
        }
    }

    @Override
    public void setItem(int id, ItemStack stack) {
        this.items.put(this.getSlotTypeByIndex(id), stack);
    }

    @Override
    public void setChanged() {
    }

    @Override
    public boolean stillValid(@NotNull Player player) {
        return this.owner != null && !this.owner.isRemoved() && !(player.distanceToSqr(this.owner) > 64.0);
    }

    @Override
    public void clearContent() {
        this.items.clear();
    }

    public void replaceWith(@Nullable AccessorySlots other) {
        this.invalidItems.addAll(this.items.values());
        this.items.clear();
        if (other != null) {
            this.items.putAll(other.items);
        }
    }

    public void dropAll(Consumer<ItemStack> consumer) {
        this.items.entrySet().stream().filter(entry -> {
            DropItemEvent event = new DropItemEvent(this.owner, entry.getKey(), entry.getValue());
            ChangedCompatibility.shouldAccessoryDropOnDeath(event);
            Changed.postModEvent(event);
            return event.shouldDrop();
        }).forEach(entry -> consumer.accept(entry.getValue()));
        this.items.keySet().forEach(slotType -> this.items.put(slotType, ItemStack.EMPTY));
    }

    public boolean hasSpaceFor(ItemStack stack) {
        for (AccessorySlotType slot : this.items.keySet()) {
            if (this.isItemAllowedWithOthers(slot, stack)) {
                ItemStack oldStack = this.items.get(slot);
                if (oldStack.isEmpty()) {
                    return true;
                }
                if (ItemStack.isSameItemSameComponents(stack, oldStack)) {
                    int maxMove = oldStack.getMaxStackSize() - oldStack.getCount();
                    int toMove = Math.min(stack.getCount(), maxMove);
                    if (toMove > 0) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    public static class DropItemEvent extends Event {
        protected final LivingEntity entity;
        protected final AccessorySlotType slot;
        protected final ItemStack stack;
        protected boolean doDrop = true;

        public DropItemEvent(LivingEntity entity, AccessorySlotType slot, ItemStack stack) {
            this.entity = entity;
            this.slot = slot;
            this.stack = stack;
        }

        public LivingEntity getEntity() {
            return this.entity;
        }

        public ItemStack getStack() {
            return this.stack;
        }

        public void keepItem() {
            this.doDrop = false;
        }

        public void dropItem() {
            this.doDrop = true;
        }

        public boolean shouldDrop() {
            return this.doDrop;
        }
    }
}

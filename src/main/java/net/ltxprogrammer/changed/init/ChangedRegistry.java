package net.ltxprogrammer.changed.init;

import com.mojang.serialization.MapCodec;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Supplier;
import javax.annotation.Nullable;
import net.ltxprogrammer.changed.Changed;
import net.ltxprogrammer.changed.ability.AbstractAbility;
import net.ltxprogrammer.changed.ability.tree.AbilityTree;
import net.ltxprogrammer.changed.ability.tree.condition.AbstractCondition;
import net.ltxprogrammer.changed.client.latexparticles.LatexParticleType;
import net.ltxprogrammer.changed.data.AccessorySlotType;
import net.ltxprogrammer.changed.entity.HairStyle;
import net.ltxprogrammer.changed.entity.PlayerMover;
import net.ltxprogrammer.changed.entity.animation.AnimationEvent;
import net.ltxprogrammer.changed.entity.decoration.WallSignVariant;
import net.ltxprogrammer.changed.entity.latex.LatexType;
import net.ltxprogrammer.changed.entity.variant.TransfurVariant;
import net.ltxprogrammer.changed.world.LatexCoverState;
import net.ltxprogrammer.changed.world.features.structures.facility.FacilityPieceEvent;
import net.ltxprogrammer.changed.world.features.structures.facility.Zone;
import net.ltxprogrammer.changed.world.features.structures.facility.types.PieceType;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.IdMap;
import net.minecraft.core.IdMapper;
import net.minecraft.core.Registry;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.levelgen.DebugLevelSource;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NewRegistryEvent;
import net.neoforged.neoforge.registries.RegistryBuilder;
import net.neoforged.neoforge.registries.callback.BakeCallback;
import net.neoforged.neoforge.registries.callback.ClearCallback;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public abstract class ChangedRegistry<T> {
    private static final Logger LOGGER = LogManager.getLogger(ChangedRegistry.class);
    private static final int MAX_VARINT = 2147483646;
    private static final Map<ResourceKey<Registry<?>>, Registry<?>> REGISTRIES = new HashMap<>();

    public static final RegistryHolder<TransfurVariant<?>> TRANSFUR_VARIANT = new RegistryHolder<>(registryKey("latex_variant"));
    public static final RegistryHolder<AbstractAbility<?>> ABILITY = new RegistryHolder<>(registryKey("ability"));
    public static final RegistryHolder<HairStyle> HAIR_STYLE = new RegistryHolder<>(registryKey("hair_style"));
    public static final RegistryHolder<PlayerMover<?>> PLAYER_MOVER = new RegistryHolder<>(registryKey("player_mover"));
    public static final RegistryHolder<LatexParticleType<?>> LATEX_PARTICLE_TYPE = new RegistryHolder<>(
        registryKey("latex_particle_type")
    );
    public static final RegistryHolder<AnimationEvent<?>> ANIMATION_EVENTS = new RegistryHolder<>(registryKey("animation_events"));
    public static final RegistryHolder<AccessorySlotType> ACCESSORY_SLOTS = new RegistryHolder<>(registryKey("accessory_slots"));
    public static final RegistryHolder<LatexType> LATEX_TYPE = new RegistryHolder<>(registryKey("latex_type"));
    public static final RegistryHolder<WallSignVariant> WALL_SIGN_VARIANT = new RegistryHolder<>(registryKey("wall_sign_variant"));
    public static final RegistryHolder<PieceType<?>> FACILITY_PIECE_TYPES = new RegistryHolder<>(
        registryKey("facility/piece_types")
    );
    public static final RegistryHolder<Zone> FACILITY_ZONES = new RegistryHolder<>(registryKey("facility_zones"));
    public static final RegistryHolder<FacilityPieceEvent> FACILITY_EVENTS = new RegistryHolder<>(registryKey("facility/events"));
    public static final RegistryHolder<MapCodec<? extends AbilityTree.NodeEffect>> ABILITY_NODE_EFFECTS = new RegistryHolder<>(
        registryKey("ability/node_effects")
    );
    public static final RegistryHolder<MapCodec<? extends AbstractCondition>> ABILITY_EFFECT_CONDITIONS = new RegistryHolder<>(
        registryKey("ability/effect_conditions")
    );

    public static void onCreateRegistries(NewRegistryEvent event) {
        createRegistry(event, TRANSFUR_VARIANT.key, builder -> {
            builder.defaultKey(Changed.modResource("form_white_latex_wolf/male"));
        });
        createRegistry(event, ABILITY.key);
        createRegistry(event, HAIR_STYLE.key, builder -> builder.defaultKey(Changed.modResource("bald")));
        createRegistry(event, PLAYER_MOVER.key, builder -> builder.defaultKey(Changed.modResource("default")));
        createRegistry(event, LATEX_PARTICLE_TYPE.key);
        createRegistry(event, ANIMATION_EVENTS.key);
        createRegistry(event, ACCESSORY_SLOTS.key);
        createRegistry(event, LATEX_TYPE.key, builder -> {
            builder.defaultKey(Changed.modResource("none"));
            builder.onClear((ClearCallback<LatexType>) (registry, full) -> ChangedLatexTypes.LATEXCOVERSTATE_TO_ID.clear());
            builder.onBake((BakeCallback<LatexType>) registry -> {
                ClearableObjectIntIdentityMap<LatexCoverState> stateMap = ChangedLatexTypes.LATEXCOVERSTATE_TO_ID;
                stateMap.clear();
                for (LatexType type : registry) {
                    for (LatexCoverState state : type.getStateDefinition().getPossibleStates()) {
                        stateMap.add(state);
                        state.initCache();
                    }
                }
                DebugLevelSource.initValidStates();
            });
        });
        createRegistry(event, WALL_SIGN_VARIANT.key);
        createRegistry(event, FACILITY_PIECE_TYPES.key);
        createRegistry(event, FACILITY_ZONES.key);
        createRegistry(event, FACILITY_EVENTS.key);
        createRegistry(event, ABILITY_NODE_EFFECTS.key);
        createRegistry(event, ABILITY_EFFECT_CONDITIONS.key);
    }

    private static <T> void createRegistry(NewRegistryEvent event, ResourceKey<Registry<T>> key) {
        createRegistry(event, key, null);
    }

    @SuppressWarnings("unchecked")
    private static <T> void createRegistry(
        NewRegistryEvent event,
        ResourceKey<Registry<T>> key,
        @Nullable Consumer<RegistryBuilder<T>> additionalBuilder
    ) {
        RegistryBuilder<T> builder = new RegistryBuilder<>(key).sync(true).maxId(MAX_VARINT);
        if (additionalBuilder != null) {
            additionalBuilder.accept(builder);
        }

        Registry<T> registry = builder.create();
        event.register(registry);
        REGISTRIES.put((ResourceKey<Registry<?>>) (ResourceKey<?>) key, registry);
        LOGGER.info("Created registry {}", key);
    }

    private ChangedRegistry() {
    }

    private static <T> ResourceKey<Registry<T>> registryKey(String name) {
        return ResourceKey.createRegistryKey(Changed.modResource(name));
    }

    public static class ClearableObjectIntIdentityMap<I> extends IdMapper<I> {
        @Override
        public int getId(I key) {
            return this.tToId.containsKey(key) ? this.tToId.getInt(key) : -1;
        }

        public void clear() {
            this.tToId.clear();
            this.idToT.clear();
            this.nextId = 0;
        }

        public void remove(I key) {
            boolean hadId = this.tToId.containsKey(key);
            int prev = this.tToId.removeInt(key);
            if (hadId) {
                this.idToT.set(prev, null);
            }
        }
    }

    public static class RegistryHolder<T> implements Supplier<Registry<T>> {
        public final ResourceKey<Registry<T>> key;

        public RegistryHolder(ResourceKey<Registry<T>> key) {
            this.key = key;
        }

        @Override
        @SuppressWarnings("unchecked")
        public Registry<T> get() {
            Registry<?> registry = REGISTRIES.get(this.key);
            if (registry == null) {
                throw new IllegalStateException("Cannot access registry " + this.key + " before creation");
            }
            return (Registry<T>) registry;
        }

        @Nullable
        public ResourceLocation getKey(T value) {
            if (value == null) {
                return null;
            }
            Registry<T> registry = this.get();
            if (registry instanceof net.minecraft.core.DefaultedRegistry<T>) {
                return registry.getResourceKey(value).map(ResourceKey::location).orElse(null);
            }
            return registry.getKey(value);
        }

        public Optional<ResourceLocation> getKeySafe(T value) {
            return Optional.ofNullable(this.getKey(value));
        }

        @Nullable
        public T getValue(@Nullable ResourceLocation key) {
            if (key == null) {
                return null;
            }
            return this.get().getOptional(key).orElse(null);
        }

        public Set<ResourceLocation> getKeys() {
            return this.get().keySet();
        }

        public Collection<T> getValues() {
            return this.get().stream().toList();
        }

        public int getID(T value) {
            if (value == null) {
                return -1;
            }
            Registry<T> registry = this.get();
            if (registry instanceof net.minecraft.core.DefaultedRegistry<T>) {
                return registry.getResourceKey(value).isPresent() ? registry.getId(value) : -1;
            }
            return registry.getId(value);
        }

        @Nullable
        public T getValue(int id) {
            if (id < 0) {
                return null;
            }
            return this.get().getHolder(id).map(net.minecraft.core.Holder::value).orElse(null);
        }

        public Optional<Holder<T>> getHolder(T value) {
            Registry<T> reg = this.get();
            return reg.getResourceKey(value).flatMap(reg::getHolder).map(h -> h);
        }

        public Optional<Holder<T>> getHolder(ResourceLocation name) {
            return this.get().getHolder(name).map(h -> h);
        }

        public Optional<Holder<T>> getHolder(ResourceKey<T> name) {
            return this.get().getHolder(name).map(h -> h);
        }

        public void writeRegistryObject(FriendlyByteBuf buffer, T value) {
            buffer.writeInt(this.getID(value));
        }

        public T readRegistryObject(FriendlyByteBuf buffer) {
            return this.getValue(buffer.readInt());
        }

        public DeferredRegister<T> createDeferred(String modId) {
            return DeferredRegister.create(this.key, modId);
        }

        public ResourceKey<T> createResourceKey(ResourceLocation resourceLocation) {
            return ResourceKey.create(this.key, resourceLocation);
        }

        public IdMap<T> asIdMap() {
            return this.get();
        }

        public HolderLookup<T> asLookup() {
            return this.get().asLookup();
        }
    }
}

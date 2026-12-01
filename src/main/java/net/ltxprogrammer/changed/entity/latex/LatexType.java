package net.ltxprogrammer.changed.entity.latex;

import com.google.common.collect.ImmutableMap;
import it.unimi.dsi.fastutil.objects.Reference2ObjectArrayMap;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Consumer;
import javax.annotation.Nullable;
import net.ltxprogrammer.changed.Changed;
import net.ltxprogrammer.changed.entity.ChangedEntity;
import net.ltxprogrammer.changed.entity.TransfurCause;
import net.ltxprogrammer.changed.entity.variant.TransfurVariant;
import net.ltxprogrammer.changed.init.ChangedLatexTypes;
import net.ltxprogrammer.changed.init.ChangedLootContextParamSets;
import net.ltxprogrammer.changed.init.ChangedRegistry;
import net.ltxprogrammer.changed.util.EntityUtil;
import net.ltxprogrammer.changed.world.LatexCoverGetter;
import net.ltxprogrammer.changed.world.LatexCoverState;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.StateHolder;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.loading.FMLEnvironment;

public abstract class LatexType {
    protected final StateDefinition<LatexType, LatexCoverState> coverStateDefinition = this.createStateDefinition();
    private LatexCoverState defaultCoverState = this.coverStateDefinition.any();
    private Object renderProperties;

    protected LatexType() {
        this.initClient();
    }

    @Override
    public String toString() {
        return "LatexType{" + ChangedRegistry.LATEX_TYPE.getKey(this) + "}";
    }

    protected void registerDefaultCoverState(LatexCoverState state) {
        this.defaultCoverState = state;
    }

    private StateDefinition<LatexType, LatexCoverState> createStateDefinition() {
        return Util.make(new Builder<LatexType, LatexCoverState>(this), this::buildStateDefinition)
            .create(LatexType::defaultCoverState, LatexCoverState::new);
    }

    protected void buildStateDefinition(Builder<LatexType, LatexCoverState> builder) {
    }

    public StateDefinition<LatexType, LatexCoverState> getStateDefinition() {
        return this.coverStateDefinition;
    }

    public final LatexCoverState defaultCoverState() {
        return this.defaultCoverState;
    }

    public LatexCoverState sourceCoverState() {
        return this.defaultCoverState();
    }

    public LatexCoverState mirror(LatexCoverState state, Mirror mirror) {
        return state;
    }

    public LatexCoverState rotate(LatexCoverState state, Rotation rotation) {
        return state;
    }

    public void updateIndirectNeighbourShapes(LatexCoverState state, LevelAccessor level, BlockPos blockPos, int flags, int timeToLive) {
    }

    public void onPlace(LatexCoverState state, Level level, BlockPos blockPos, LatexCoverState oldState, boolean flag) {
    }

    public void onRemove(LatexCoverState state, Level level, BlockPos blockPos, LatexCoverState oldState, boolean flag) {
    }

    public void onStruckByLighting(LatexCoverState state, Level level, BlockPos strikePosition, LightningBolt lightningBolt) {
    }

    public void animateTick(LatexCoverState state, Level level, BlockPos pos, RandomSource random) {
    }

    public abstract ResourceLocation getLootTable();

    public long getSeed(LatexCoverState state, BlockPos blockPos) {
        return Mth.getSeed(blockPos);
    }

    public static List<ItemStack> getDrops(LatexCoverState state, ServerLevel level, BlockPos blockPos) {
        LootParams.Builder builder = new LootParams.Builder(level)
            .withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(blockPos))
            .withParameter(LootContextParams.TOOL, ItemStack.EMPTY)
            .withOptionalParameter(LootContextParams.BLOCK_ENTITY, null);
        return state.getDrops(builder);
    }

    public static List<ItemStack> getDrops(LatexCoverState state, ServerLevel level, BlockPos blockPos, @Nullable Entity source, ItemStack tool) {
        LootParams.Builder builder = new LootParams.Builder(level)
            .withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(blockPos))
            .withParameter(LootContextParams.TOOL, tool)
            .withOptionalParameter(LootContextParams.THIS_ENTITY, source)
            .withOptionalParameter(LootContextParams.BLOCK_ENTITY, null);
        return state.getDrops(builder);
    }

    public static void dropResources(LatexCoverState state, Level level, BlockPos blockPos) {
        if (level instanceof ServerLevel serverLevel) {
            getDrops(state, serverLevel, blockPos).forEach(stack -> Block.popResource(level, blockPos, stack));
            state.spawnAfterBreak(serverLevel, blockPos, ItemStack.EMPTY, true);
        }
    }

    public static void dropResources(LatexCoverState state, LevelAccessor level, BlockPos blockPos) {
        if (level instanceof ServerLevel serverLevel) {
            getDrops(state, serverLevel, blockPos).forEach(stack -> Block.popResource(serverLevel, blockPos, stack));
            state.spawnAfterBreak(serverLevel, blockPos, ItemStack.EMPTY, true);
        }
    }

    public static void dropResources(LatexCoverState state, Level level, BlockPos blockPos, @Nullable Entity source, ItemStack tool) {
        dropResources(state, level, blockPos, source, tool, true);
    }

    public static void dropResources(LatexCoverState state, Level level, BlockPos blockPos, @Nullable Entity source, ItemStack tool, boolean dropXp) {
        if (level instanceof ServerLevel serverLevel) {
            getDrops(state, serverLevel, blockPos, source, tool).forEach(stack -> Block.popResource(level, blockPos, stack));
            state.spawnAfterBreak(serverLevel, blockPos, tool, dropXp);
        }
    }

    private void initClient() {
        if (FMLEnvironment.dist == Dist.CLIENT) {
            this.initializeClient(properties -> {
                if ((Object) properties == this) {
                    throw new IllegalStateException("Don't extend IClientLatexTypeExtensions in your latex type, use an anonymous class instead.");
                }
                this.renderProperties = properties;
            });
        }
    }

    public LatexCoverState updateShape(
        LatexCoverState state, Direction direction, BlockState neighborState, LevelAccessor level, BlockPos blockPos, BlockPos neighborPos
    ) {
        return state;
    }

    public LatexCoverState updateShape(
        LatexCoverState state, Direction direction, LatexCoverState neighborState, LevelAccessor level, BlockPos blockPos, BlockPos neighborPos
    ) {
        return state;
    }

    public LatexCoverState updateInPlace(LatexCoverState state, BlockState oldState, BlockState newState, LevelAccessor level, BlockPos pos) {
        return state;
    }

    public VoxelShape getShape(LatexCoverState state, LatexCoverGetter level, BlockPos blockPos, CollisionContext context) {
        return Shapes.block();
    }

    public VoxelShape getCollisionShape(LatexCoverState state, LatexCoverGetter level, BlockPos blockPos, CollisionContext context) {
        return this.getShape(state, level, blockPos, context);
    }

    public VoxelShape getSwimShape(LatexCoverState state, LatexCoverGetter level, BlockPos blockPos, CollisionContext context) {
        return this.getShape(state, level, blockPos, context);
    }

    public VoxelShape getVisualShape(LatexCoverState state, LatexCoverGetter level, BlockPos blockPos, CollisionContext context) {
        return this.getCollisionShape(state, level, blockPos, context);
    }

    public VoxelShape getInteractionShape(LatexCoverState state, LatexCoverGetter level, BlockPos blockPos) {
        return Shapes.empty();
    }

    public boolean shouldResetFallDamage(LatexCoverState state, LatexCoverGetter level, BlockPos blockPos, CollisionContext context) {
        return false;
    }

    public Object getRenderPropertiesInternal() {
        return this.renderProperties;
    }

    public void initializeClient(Consumer<IClientLatexTypeExtensions> consumer) {
    }

    public void randomTick(LatexCoverState state, ServerLevel level, BlockPos blockPos, RandomSource random) {
    }

    public void entityInside(LatexCoverState state, Level level, BlockPos blockPos, Entity entity) {
    }

    public void spawnAfterBreak(LatexCoverState state, ServerLevel level, BlockPos blockPos, ItemStack itemStack, boolean dropXp) {
    }

    public List<ItemStack> getDrops(LatexCoverState coverState, LootParams.Builder builder) {
        ResourceLocation resourcelocation = this.getLootTable();
        if (resourcelocation.equals(BuiltInLootTables.EMPTY.location())) {
            return Collections.emptyList();
        }
        LootParams lootparams = builder.withParameter(LatexCoverState.LOOT_CONTEXT_PARAM, coverState).create(ChangedLootContextParamSets.LATEX_COVER);
        ServerLevel serverlevel = lootparams.getLevel();
        LootTable loottable = serverlevel.getServer().reloadableRegistries().getLootTable(ResourceKey.create(Registries.LOOT_TABLE, resourcelocation));
        return loottable.getRandomItems(lootparams);
    }

    public InteractionResult use(LatexCoverState state, Level level, Player player, InteractionHand hand, BlockHitResult hitVec) {
        return InteractionResult.CONSUME;
    }

    public boolean isAir() {
        return false;
    }

    public boolean is(TagKey<LatexType> tag) {
        return ChangedRegistry.LATEX_TYPE.getHolder(this).map(holder -> holder.is(tag)).orElse(false);
    }

    @Nullable
    public Item getGooItem() {
        return null;
    }

    @Nullable
    public Item getBucketItem() {
        return null;
    }

    @Nullable
    public Block getBlock() {
        return null;
    }

    @Nullable
    public EntityType<?> getPupEntityType(RandomSource random) {
        return null;
    }

    @Nullable
    public TransfurVariant<?> getTransfurVariant(TransfurCause cause, RandomSource random) {
        return null;
    }

    @Nullable
    public static LatexType getEntityLatexType(@Nullable Entity entity) {
        if (entity instanceof LivingEntity livingEntity && EntityUtil.maybeGetOverlaying(livingEntity) instanceof ChangedEntity changedEntity) {
            return changedEntity.getLatexType();
        }
        return null;
    }

    public boolean isHostileTo(@Nullable LatexType otherType) {
        return otherType == null;
    }

    public boolean isFriendlyTo(@Nullable LatexType otherType) {
        return false;
    }

    public Vec3 findClosestSurface(LatexCoverState state, Vec3 position, @Nullable Axis axis) {
        return position;
    }

    public boolean fallOn(
        Level level, BlockState originalState, BlockPos originalPos, LatexCoverState coverState, BlockPos coverPos, Entity entity, float distance
    ) {
        return false;
    }

    public boolean updateEntityAfterFallOn(LatexCoverGetter level, Block originalBlock, LatexCoverState state, Entity entity) {
        return false;
    }

    public boolean stepOn(Level level, BlockPos coverPos, LatexCoverState coverState, BlockPos originalPos, BlockState originalState, Entity entity) {
        return false;
    }

    @Nullable
    public SoundType getSoundType(LatexCoverState state, LevelReader level, BlockPos pos, @Nullable Entity entity) {
        return null;
    }

    public boolean canOcclude(LatexCoverState latexCoverState, BlockGetter level, BlockPos pos, LatexCoverState other, BlockPos otherPos) {
        return false;
    }

    public void onLatexCoverStateChange(LatexCoverState state, Level level, BlockPos blockPos, LatexCoverState oldState) {
    }

    public static CompoundTag writeLatexCoverState(LatexCoverState latexCoverState) {
        CompoundTag compoundtag = new CompoundTag();
        compoundtag.putString("Name", String.valueOf(ChangedRegistry.LATEX_TYPE.getKey(latexCoverState.getType())));
        Map<Property<?>, Comparable<?>> values = latexCoverState.getValues();
        if (!values.isEmpty()) {
            CompoundTag properties = new CompoundTag();
            for (Map.Entry<Property<?>, Comparable<?>> entry : values.entrySet()) {
                Property<?> property = entry.getKey();
                properties.putString(property.getName(), getPropertyName(property, entry.getValue()));
            }
            compoundtag.put("Properties", properties);
        }
        return compoundtag;
    }

    @SuppressWarnings("unchecked")
    private static <T extends Comparable<T>> String getPropertyName(Property<T> property, Comparable<?> value) {
        return property.getName((T) value);
    }

    public static LatexCoverState readLatexCoverState(HolderGetter<LatexType> registry, CompoundTag tag) {
        if (!tag.contains("Name", 8)) {
            return ChangedLatexTypes.NONE.get().defaultCoverState();
        }
        ResourceLocation resourcelocation = ResourceLocation.parse(tag.getString("Name"));
        Optional<? extends Holder<LatexType>> optional = registry.get(ChangedRegistry.LATEX_TYPE.createResourceKey(resourcelocation));
        if (optional.isEmpty()) {
            return ChangedLatexTypes.NONE.get().defaultCoverState();
        }
        LatexType cover = optional.get().value();
        LatexCoverState coverState = cover.defaultCoverState();
        if (tag.contains("Properties", 10)) {
            CompoundTag compoundtag = tag.getCompound("Properties");
            StateDefinition<LatexType, LatexCoverState> statedefinition = cover.getStateDefinition();
            for (String s : compoundtag.getAllKeys()) {
                Property<?> property = statedefinition.getProperty(s);
                if (property != null) {
                    coverState = setValueHelper(coverState, property, s, compoundtag, tag);
                }
            }
        }
        return coverState;
    }

    private static <S extends StateHolder<?, S>, T extends Comparable<T>> S setValueHelper(
        S state, Property<T> property, String propertyName, CompoundTag properties, CompoundTag fullTag
    ) {
        Optional<T> optional = property.getValue(properties.getString(propertyName));
        if (optional.isPresent()) {
            return state.setValue(property, optional.get());
        }
        Changed.LOGGER.warn("Unable to read property: {} with value: {} for coverstate: {}", propertyName, properties.getString(propertyName), fullTag);
        return state;
    }

    public static LatexCoverState updateFromNeighbourShapes(LatexCoverState coverState, LevelAccessor level, BlockPos blockPos) {
        LatexCoverState nextCoverState = coverState;
        MutableBlockPos mutablePos = new MutableBlockPos();
        for (Direction direction : LatexCoverState.UPDATE_SHAPE_ORDER) {
            mutablePos.setWithOffset(blockPos, direction);
            nextCoverState = nextCoverState.updateShape(direction, level.getBlockState(mutablePos), level, blockPos, mutablePos);
        }
        return nextCoverState;
    }

    public static class None extends LatexType {
        @Override
        public ResourceLocation getLootTable() {
            return BuiltInLootTables.EMPTY.location();
        }

        @Override
        public VoxelShape getShape(LatexCoverState state, LatexCoverGetter level, BlockPos blockPos, CollisionContext context) {
            return Shapes.empty();
        }

        @Override
        public InteractionResult use(LatexCoverState state, Level level, Player player, InteractionHand hand, BlockHitResult hitVec) {
            return InteractionResult.PASS;
        }

        @Override
        public boolean isAir() {
            return true;
        }
    }
}

package net.ltxprogrammer.changed.entity.latex;

import com.mojang.datafixers.util.Pair;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.ltxprogrammer.changed.Changed;
import net.ltxprogrammer.changed.block.AbstractDoubleTransfurCrystal;
import net.ltxprogrammer.changed.block.DarkLatexBlock;
import net.ltxprogrammer.changed.block.LatexCoveringSource;
import net.ltxprogrammer.changed.block.WhiteLatexBlock;
import net.ltxprogrammer.changed.block.WhiteLatexTransportInterface;
import net.ltxprogrammer.changed.entity.ChangedEntity;
import net.ltxprogrammer.changed.entity.TransfurCause;
import net.ltxprogrammer.changed.entity.animation.StunAnimationParameters;
import net.ltxprogrammer.changed.entity.beast.WhiteLatexEntity;
import net.ltxprogrammer.changed.entity.variant.TransfurVariant;
import net.ltxprogrammer.changed.init.ChangedAnimationEvents;
import net.ltxprogrammer.changed.init.ChangedBlocks;
import net.ltxprogrammer.changed.init.ChangedEffects;
import net.ltxprogrammer.changed.init.ChangedEntities;
import net.ltxprogrammer.changed.init.ChangedGameRules;
import net.ltxprogrammer.changed.init.ChangedItems;
import net.ltxprogrammer.changed.init.ChangedLatexTypes;
import net.ltxprogrammer.changed.init.ChangedParticles;
import net.ltxprogrammer.changed.init.ChangedTags;
import net.ltxprogrammer.changed.init.ChangedTransfurVariants;
import net.ltxprogrammer.changed.process.ProcessTransfur;
import net.ltxprogrammer.changed.util.Color3;
import net.ltxprogrammer.changed.util.EntityUtil;
import net.ltxprogrammer.changed.util.UniversalDist;
import net.ltxprogrammer.changed.world.LatexCoverGetter;
import net.ltxprogrammer.changed.world.LatexCoverState;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.SupportType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.bus.api.Event;
import net.neoforged.bus.api.ICancellableEvent;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public abstract class SpreadingLatexType extends LatexType {
    public static final IntegerProperty SATURATION = IntegerProperty.create("saturation", 0, 15);
    public static final BooleanProperty UP = BlockStateProperties.UP;
    public static final BooleanProperty DOWN = BlockStateProperties.DOWN;
    public static final BooleanProperty NORTH = BlockStateProperties.NORTH;
    public static final BooleanProperty SOUTH = BlockStateProperties.SOUTH;
    public static final BooleanProperty EAST = BlockStateProperties.EAST;
    public static final BooleanProperty WEST = BlockStateProperties.WEST;
    public static final EnumMap<Direction, BooleanProperty> FACES = Util.make(new EnumMap<>(Direction.class), map -> {
        map.put(Direction.UP, UP);
        map.put(Direction.DOWN, DOWN);
        map.put(Direction.NORTH, NORTH);
        map.put(Direction.SOUTH, SOUTH);
        map.put(Direction.EAST, EAST);
        map.put(Direction.WEST, WEST);
    });

    private final Map<LatexCoverState, VoxelShape> cachedShapes;
    private final Map<LatexCoverState, VoxelShape> cachedShapesSwim;
    private static final float FACTION_BENEFIT = 1.1F;
    private static final float FACTION_HINDER = 0.5F;
    private static final float NEUTRAL_HINDER = 0.75F;

    public SpreadingLatexType() {
        this.registerDefaultCoverState(
            this.coverStateDefinition.any()
                .setValue(SATURATION, 0)
                .setValue(UP, false)
                .setValue(DOWN, false)
                .setValue(NORTH, false)
                .setValue(SOUTH, false)
                .setValue(EAST, false)
                .setValue(WEST, false)
        );
        this.cachedShapes = Util.make(new HashMap<>(), map ->
            this.coverStateDefinition.getPossibleStates().forEach(state -> map.computeIfAbsent(this.getVisualState(state), this::computeShapeForState))
        );
        this.cachedShapesSwim = Util.make(new HashMap<>(), map ->
            this.coverStateDefinition.getPossibleStates().forEach(state -> map.computeIfAbsent(this.getVisualState(state), this::computeSwimShapeForState))
        );
    }

    @Override
    public boolean canOcclude(LatexCoverState latexCoverState, BlockGetter level, BlockPos pos, LatexCoverState other, BlockPos otherPos) {
        return other.getType() == this && FACES.values().stream().filter(other::getValue).allMatch(latexCoverState::getValue);
    }

    protected LatexCoverState getVisualState(LatexCoverState state) {
        return state.setValue(SATURATION, 0);
    }

    protected VoxelShape computeShapeForState(LatexCoverState state) {
        return Shapes.or(
            state.getValue(UP) ? Block.box(0.0, 14.0, 0.0, 16.0, 16.0, 16.0) : Shapes.empty(),
            state.getValue(DOWN) ? Block.box(0.0, 0.0, 0.0, 16.0, 2.0, 16.0) : Shapes.empty(),
            state.getValue(NORTH) ? Block.box(0.0, 0.0, 0.0, 16.0, 16.0, 2.0) : Shapes.empty(),
            state.getValue(SOUTH) ? Block.box(0.0, 0.0, 14.0, 16.0, 16.0, 16.0) : Shapes.empty(),
            state.getValue(EAST) ? Block.box(14.0, 0.0, 0.0, 16.0, 16.0, 16.0) : Shapes.empty(),
            state.getValue(WEST) ? Block.box(0.0, 0.0, 0.0, 2.0, 16.0, 16.0) : Shapes.empty()
        );
    }

    protected VoxelShape computeSwimShapeForState(LatexCoverState state) {
        return Shapes.or(
            state.getValue(UP) ? Block.box(0.0, 14.0, 0.0, 16.0, 16.0, 16.0) : Shapes.empty(),
            state.getValue(DOWN) ? Block.box(0.0, 0.0, 0.0, 16.0, 2.0, 16.0) : Shapes.empty(),
            state.getValue(NORTH) ? Block.box(0.0, 0.0, 0.0, 16.0, 16.0, 2.0) : Shapes.empty(),
            state.getValue(SOUTH) ? Block.box(0.0, 0.0, 14.0, 16.0, 16.0, 16.0) : Shapes.empty(),
            state.getValue(EAST) ? Block.box(14.0, 0.0, 0.0, 16.0, 16.0, 16.0) : Shapes.empty(),
            state.getValue(WEST) ? Block.box(0.0, 0.0, 0.0, 2.0, 16.0, 16.0) : Shapes.empty()
        );
    }

    @Override
    protected void buildStateDefinition(Builder<LatexType, LatexCoverState> builder) {
        builder.add(SATURATION, UP, DOWN, NORTH, SOUTH, EAST, WEST);
    }

    public void defaultCoverBehavior(SpreadingLatexType.CoveringBlockEvent event) {
        if (event.originalState.is(Blocks.SHORT_GRASS)
            || event.originalState.is(BlockTags.SMALL_FLOWERS)
            || event.originalState.is(BlockTags.SAPLINGS)
            || event.originalState.is(Blocks.FERN)) {
            event.setPlannedState(Blocks.DEAD_BUSH.defaultBlockState());
        }
    }

    @Override
    public LatexCoverState mirror(LatexCoverState state, Mirror mirror) {
        return switch (mirror) {
            case FRONT_BACK -> state.setValue(NORTH, state.getValue(SOUTH)).setValue(SOUTH, state.getValue(NORTH));
            case LEFT_RIGHT -> state.setValue(EAST, state.getValue(WEST)).setValue(WEST, state.getValue(EAST));
            default -> state;
        };
    }

    @Override
    public LatexCoverState rotate(LatexCoverState state, Rotation rotation) {
        return switch (rotation) {
            case CLOCKWISE_90 -> state.setValue(EAST, state.getValue(NORTH))
                .setValue(SOUTH, state.getValue(EAST))
                .setValue(WEST, state.getValue(SOUTH))
                .setValue(NORTH, state.getValue(WEST));
            case CLOCKWISE_180 -> state.setValue(SOUTH, state.getValue(NORTH))
                .setValue(WEST, state.getValue(EAST))
                .setValue(NORTH, state.getValue(SOUTH))
                .setValue(EAST, state.getValue(WEST));
            case COUNTERCLOCKWISE_90 -> state.setValue(WEST, state.getValue(NORTH))
                .setValue(NORTH, state.getValue(EAST))
                .setValue(EAST, state.getValue(SOUTH))
                .setValue(SOUTH, state.getValue(WEST));
            default -> state;
        };
    }

    public boolean canSpread(LatexCoverState state) {
        return Changed.config.server.unlimitedLatexSpread.get() || state.getValue(SATURATION) < 15;
    }

    public boolean shouldDecay(LatexCoverState state, LevelReader level, BlockPos blockPos) {
        if (Changed.config.server.unlimitedLatexSpread.get()) {
            return false;
        }
        int thisSaturation = state.getValue(SATURATION);
        if (level.getBlockState(blockPos).getBlock() instanceof LatexCoveringSource) {
            return false;
        }
        if (Arrays.stream(Direction.values()).map(FACES::get).noneMatch(state::getValue)) {
            return true;
        }
        return Arrays.stream(Direction.values())
            .map(blockPos::relative)
            .map(checkPos -> LatexCoverState.getAt(level, checkPos))
            .filter(otherState -> otherState.is(this))
            .noneMatch(otherState -> otherState.getValue(SATURATION) < thisSaturation);
    }

    public static boolean canExistOnSurface(
        BlockGetter level, BlockPos sourcePos, BlockState sourceState, BlockPos neighborPos, BlockState neighbor, Direction surfaceNormal
    ) {
        boolean neighborSurfacePresent = !neighbor.is(
            surfaceNormal == Direction.UP ? ChangedTags.Blocks.DENY_LATEX_COVER : ChangedTags.Blocks.DENY_LATEX_COVER_CLIMB
        ) && neighbor.isFaceSturdy(level, neighborPos, surfaceNormal, SupportType.FULL);
        return neighborSurfacePresent && !sourceState.isFaceSturdy(level, sourcePos, surfaceNormal.getOpposite(), SupportType.FULL);
    }

    public LatexCoverState spreadState(LevelReader level, BlockPos blockPos, LatexCoverState state) {
        state = state.setValue(
            SATURATION,
            Changed.config.server.unlimitedLatexSpread.get() ? state.getValue(SATURATION) : Math.min(15, state.getValue(SATURATION) + 1)
        );
        BlockState sourceState = level.getBlockState(blockPos);

        for (Direction direction : Direction.values()) {
            BooleanProperty face = FACES.get(direction);
            BlockPos checkPos = blockPos.relative(direction);
            BlockState checkState = level.getBlockState(checkPos);
            state = state.setValue(face, canExistOnSurface(level, blockPos, sourceState, checkPos, checkState, direction.getOpposite()));
        }

        return FACES.values().stream().noneMatch(state::getValue) && level.getBlockState(blockPos).isAir()
            ? ChangedLatexTypes.NONE.get().defaultCoverState()
            : state;
    }

    @Override
    public void randomTick(LatexCoverState state, ServerLevel level, BlockPos blockPos, RandomSource random) {
        if (this.shouldDecay(state, level, blockPos)) {
            LatexCoverState.setAtAndUpdate(level, blockPos, ChangedLatexTypes.NONE.get().defaultCoverState());
            return;
        }
        if (!this.canSpread(state)) {
            return;
        }
        int growthRate = level.getGameRules().getInt(ChangedGameRules.RULE_LATEX_GROWTH_RATE);
        if (growthRate == 0 || !level.isAreaLoaded(blockPos, 3) || random.nextInt(10 * growthRate) < 600) {
            return;
        }

        BlockState sourceState = level.getBlockState(blockPos);
        Direction checkDir = Direction.getRandom(random);
        MutableBlockPos checkPos = blockPos.relative(checkDir).mutable();
        BlockState checkState = level.getBlockState(checkPos);
        LatexCoverState checkCoverState = LatexCoverState.getAt(level, checkPos);
        boolean isAirOrLessThanSpread = checkCoverState.isAir()
            || (checkCoverState.is(this) && checkCoverState.getValue(SATURATION) > state.getValue(SATURATION) + 1);
        if (!checkState.is(ChangedTags.Blocks.DENY_LATEX_COVER) && !checkState.isCollisionShapeFullBlock(level, checkPos) && isAirOrLessThanSpread) {
            if (checkPos.subtract(blockPos).getY() > 0 && random.nextInt(3) > 0) {
                return;
            }
            if (Arrays.stream(Direction.values()).noneMatch(
                direction -> canExistOnSurface(level, blockPos, sourceState, checkPos, level.getBlockState(checkPos.relative(direction)), direction.getOpposite())
            )) {
                return;
            }

            SpreadingLatexType.CoveringBlockEvent event = new SpreadingLatexType.CoveringBlockEvent(
                this, checkState, checkState, this.spreadState(level, checkPos, state), checkPos, level
            );
            this.defaultCoverBehavior(event);
            if (Changed.postModEvent(event)) {
                return;
            }

            level.setBlockAndUpdate(checkPos, event.getPlannedState());
            LatexCoverState.setAtAndUpdate(level, checkPos, event.plannedCoverState);
            event.getPostProcess().accept(level, checkPos);
        }
    }

    @Override
    public void onStruckByLighting(LatexCoverState state, Level level, BlockPos strikePosition, LightningBolt lightningBolt) {
        super.onStruckByLighting(state, level, strikePosition, lightningBolt);
        if (level.isClientSide) {
            return;
        }
        Set<Pair<BlockPos, LatexCoverState>> latexNodes = LatexCoverState.collectConnectedLatex(LatexCoverGetter.wrap(level), strikePosition, 16);

        for (LivingEntity living : level.getEntitiesOfClass(
            LivingEntity.class,
            new AABB(strikePosition).inflate(24.0),
            entity -> EntitySelector.NO_CREATIVE_OR_SPECTATOR.test(entity)
                && EntityUtil.maybeGetOverlaying(entity) instanceof ChangedEntity changedEntity
                && changedEntity.getLatexType() == ChangedLatexTypes.WHITE_LATEX.get()
        )) {
            boolean entityInWhiteLatex = WhiteLatexTransportInterface.isEntityInWhiteLatex(living);
            if ((entityInWhiteLatex || latexNodes.stream().map(Pair::getFirst).anyMatch(pos -> living.blockPosition().equals(pos)))
                && living.addEffect(new MobEffectInstance(ChangedEffects.SHOCK, 80, 0, true, true))) {
                ChangedAnimationEvents.broadcastEntityAnimation(
                    living, ChangedAnimationEvents.SHOCK_STUN.get(), StunAnimationParameters.INSTANCE
                );
            }
        }

        LatexCoverState.setAtAndUpdate(level, strikePosition, ChangedLatexTypes.NONE.get().defaultCoverState());
        for (Direction value : Direction.values()) {
            LatexCoverState.setAtAndUpdate(level, strikePosition.relative(value), ChangedLatexTypes.NONE.get().defaultCoverState());
        }
    }

    @Override
    public LatexCoverState updateShape(
        LatexCoverState state, Direction direction, BlockState neighborState, LevelAccessor level, BlockPos blockPos, BlockPos neighborPos
    ) {
        BlockState sourceState = level.getBlockState(blockPos);
        LatexCoverState wantedState = state.setValue(
            FACES.get(direction), canExistOnSurface(level, blockPos, sourceState, neighborPos, neighborState, direction.getOpposite())
        );
        return FACES.values().stream().noneMatch(wantedState::getValue) && level.getBlockState(blockPos).isAir()
            ? ChangedLatexTypes.NONE.get().defaultCoverState()
            : wantedState;
    }

    @Override
    public LatexCoverState updateShape(
        LatexCoverState state, Direction direction, LatexCoverState neighborState, LevelAccessor level, BlockPos blockPos, BlockPos neighborPos
    ) {
        if (neighborState.getType() != this) {
            return state;
        }
        return neighborState.getValue(SATURATION) < state.getValue(SATURATION) ? this.spreadState(level, blockPos, neighborState) : state;
    }

    @Override
    public LatexCoverState updateInPlace(LatexCoverState state, BlockState oldState, BlockState newState, LevelAccessor level, BlockPos pos) {
        LatexCoverState wantedState;
        if (newState.isAir()) {
            wantedState = state;
        } else if (newState.getBlock() instanceof LatexCoveringSource source) {
            wantedState = source.getLatexCoverState(newState, pos);
        } else if (!newState.is(ChangedTags.Blocks.DENY_LATEX_COVER) && !newState.isCollisionShapeFullBlock(level, pos)) {
            wantedState = state;
        } else {
            wantedState = ChangedLatexTypes.NONE.get().defaultCoverState();
        }

        return wantedState.getType() instanceof SpreadingLatexType && FACES.values().stream().noneMatch(wantedState::getValue) && newState.isAir()
            ? ChangedLatexTypes.NONE.get().defaultCoverState()
            : wantedState;
    }

    @Override
    public VoxelShape getShape(LatexCoverState state, LatexCoverGetter level, BlockPos blockPos, CollisionContext context) {
        return this.cachedShapes.get(this.getVisualState(state));
    }

    @Override
    public VoxelShape getSwimShape(LatexCoverState state, LatexCoverGetter level, BlockPos blockPos, CollisionContext context) {
        return this.cachedShapesSwim.get(this.getVisualState(state));
    }

    @Override
    public InteractionResult use(LatexCoverState state, Level level, Player player, InteractionHand hand, BlockHitResult hitVec) {
        ItemStack itemStack = player.getItemInHand(hand);
        if (itemStack.is(ItemTags.SHOVELS)
            && UniversalDist.getLevelExtension(player.level()).destroyLatexCover(level, hitVec.getBlockPos(), true, player)) {
            itemStack.hurtAndBreak(1, player, LivingEntity.getSlotForHand(hand));
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        return super.use(state, level, player, hand, hitVec);
    }

    @Override
    public Vec3 findClosestSurface(LatexCoverState state, Vec3 position, @Nullable Axis axis) {
        Vec3 normal = position.multiply(2.0, 2.0, 2.0).add(-1.0, -1.0, -1.0);
        Direction closest = null;
        double bestDot = -1.0;

        for (Direction checkDir : Direction.values()) {
            if (state.getValue(FACES.get(checkDir))) {
                double dotValue = normal.x * checkDir.getNormal().getX()
                    + normal.y * checkDir.getNormal().getY()
                    + normal.z * checkDir.getNormal().getZ();
                if (checkDir.getAxis() == axis) {
                    dotValue += 0.1;
                }
                if (dotValue > bestDot) {
                    bestDot = dotValue;
                    closest = checkDir;
                }
            }
        }

        return closest == null
            ? position
            : new Vec3(
                Mth.lerp(Mth.abs(closest.getNormal().getX()), position.x, Mth.clamp(position.x + closest.getNormal().getX(), 0.0, 1.0)),
                Mth.lerp(Mth.abs(closest.getNormal().getY()), position.y, Mth.clamp(position.y + closest.getNormal().getY(), 0.0, 1.0)),
                Mth.lerp(Mth.abs(closest.getNormal().getZ()), position.z, Mth.clamp(position.z + closest.getNormal().getZ(), 0.0, 1.0))
            );
    }

    @Override
    public boolean fallOn(
        Level level, BlockState originalState, BlockPos originalPos, LatexCoverState coverState, BlockPos coverPos, Entity entity, float distance
    ) {
        if (coverState.getValue(DOWN) && this.isFriendlyTo(LatexType.getEntityLatexType(entity))) {
            entity.resetFallDistance();
            return true;
        }
        return super.fallOn(level, originalState, originalPos, coverState, coverPos, entity, distance);
    }

    private static void multiplyMotion(Entity entity, float mul) {
        entity.setDeltaMovement(entity.getDeltaMovement().multiply(mul, mul, mul));
    }

    @Override
    public boolean stepOn(Level level, BlockPos coverPos, LatexCoverState coverState, BlockPos originalPos, BlockState originalState, Entity entity) {
        if (!coverState.getValue(DOWN)) {
            return super.stepOn(level, coverPos, coverState, originalPos, originalState, entity);
        }
        if (entity instanceof LivingEntity livingEntity && EntityUtil.maybeGetOverlaying(livingEntity) instanceof ChangedEntity checkEntity) {
            LatexType type = checkEntity.getLatexType();
            if (this.isFriendlyTo(type)) {
                if (!entity.isInWater()) {
                    multiplyMotion(entity, FACTION_BENEFIT);
                }
                return super.stepOn(level, coverPos, coverState, originalPos, originalState, entity);
            }
            multiplyMotion(entity, this.isHostileTo(type) ? FACTION_HINDER : NEUTRAL_HINDER);
            return super.stepOn(level, coverPos, coverState, originalPos, originalState, entity);
        }

        if (entity instanceof LivingEntity) {
            multiplyMotion(entity, NEUTRAL_HINDER);
        }
        return super.stepOn(level, coverPos, coverState, originalPos, originalState, entity);
    }

    @Nullable
    @Override
    public SoundType getSoundType(LatexCoverState state, LevelReader level, BlockPos pos, @Nullable Entity entity) {
        Block block = this.getBlock();
        return block == null ? null : block.defaultBlockState().getSoundType(level, pos, entity);
    }

    @Override
    public void animateTick(LatexCoverState coverState, Level level, BlockPos blockPos, RandomSource random) {
        if (Changed.config.client.latexBlocksDrip.get()) {
            for (int i = 0; i < random.nextInt(1) + 1; i++) {
                this.trySpawnDripParticles(level, blockPos, coverState, level.getBlockState(blockPos));
            }
        }
    }

    private void trySpawnDripParticles(Level level, BlockPos blockPos, LatexCoverState coverState, BlockState blockState) {
        if (!blockState.getFluidState().isEmpty() || level.random.nextFloat() < 0.95F) {
            return;
        }
        VoxelShape shape;
        if (blockState.getBlock() instanceof LatexCoveringSource) {
            shape = blockState.getCollisionShape(level, blockPos);
        } else {
            if (!coverState.getValue(UP)) {
                return;
            }
            shape = coverState.setValue(DOWN, false)
                .setValue(NORTH, false)
                .setValue(EAST, false)
                .setValue(SOUTH, false)
                .setValue(WEST, false)
                .getCollisionShape(LatexCoverGetter.wrap(level), blockPos);
        }

        double d0 = shape.max(Axis.Y);
        if (d0 >= 1.0 && !blockState.is(BlockTags.IMPERMEABLE)) {
            double d1 = shape.min(Axis.Y);
            if (d1 > 0.0) {
                this.spawnParticle(level, blockPos, shape, blockPos.getY() + d1 - 0.05);
            } else {
                BlockPos blockpos = blockPos.below();
                BlockState blockstate = level.getBlockState(blockpos);
                VoxelShape voxelshape1 = blockstate.getCollisionShape(level, blockpos);
                double d2 = voxelshape1.max(Axis.Y);
                if ((d2 < 1.0 || !blockstate.isCollisionShapeFullBlock(level, blockpos)) && blockstate.getFluidState().isEmpty()) {
                    this.spawnParticle(level, blockPos, shape, blockPos.getY() - 0.05);
                }
            }
        }
    }

    private void spawnParticle(Level level, BlockPos blockPos, VoxelShape shape, double yOffset) {
        this.spawnFluidParticle(
            level,
            blockPos.getX() + shape.min(Axis.X),
            blockPos.getX() + shape.max(Axis.X),
            blockPos.getZ() + shape.min(Axis.Z),
            blockPos.getZ() + shape.max(Axis.Z),
            yOffset
        );
    }

    protected void spawnFluidParticle(Level level, double minX, double maxX, double minZ, double maxZ, double y) {
    }

    public static class CoveringBlockEvent extends Event implements ICancellableEvent {
        public final SpreadingLatexType latexType;
        public final BlockPos blockPos;
        public final BlockState originalState;
        public LatexCoverState plannedCoverState;
        public final LevelAccessor level;
        private BlockState plannedState;
        private BiConsumer<Level, BlockPos> postProcess;

        private static void defaultPostProcess(Level level, BlockPos blockPos) {
        }

        public CoveringBlockEvent(
            SpreadingLatexType latexType, BlockState originalState, BlockState coveredState, LatexCoverState coverState, BlockPos blockPos, LevelAccessor level
        ) {
            this.latexType = latexType;
            this.blockPos = blockPos;
            this.originalState = originalState;
            this.level = level;
            this.plannedState = coveredState;
            this.plannedCoverState = coverState;
            this.postProcess = CoveringBlockEvent::defaultPostProcess;
        }

        public void setPlannedState(BlockState blockState) {
            this.setPlannedState(blockState, CoveringBlockEvent::defaultPostProcess);
        }

        public void setPlannedState(BlockState blockState, BiConsumer<Level, BlockPos> postProcess) {
            this.plannedState = blockState;
            this.postProcess = postProcess;
        }

        public BlockState getPlannedState() {
            return this.plannedState;
        }

        public BiConsumer<Level, BlockPos> getPostProcess() {
            return this.postProcess;
        }
    }

    public static class DarkLatex extends SpreadingLatexType {
        private static final List<Supplier<? extends TransfurVariant<?>>> VARIANTS = Util.make(new ArrayList<>(), list -> {
            list.add(ChangedTransfurVariants.DARK_LATEX_WOLF_MALE);
            list.add(ChangedTransfurVariants.DARK_LATEX_WOLF_FEMALE);
        });

        @Override
        public ResourceLocation getLootTable() {
            return BuiltInLootTables.EMPTY.location();
        }

        @Override
        public void initializeClient(Consumer<IClientLatexTypeExtensions> consumer) {
            consumer.accept(new IClientLatexTypeExtensions() {
                private static final ResourceLocation DARK_LATEX_TEXTURE_TOP = Changed.modResource("block/dark_latex_block_top");
                private static final ResourceLocation DARK_LATEX_TEXTURE_BOTTOM = Changed.modResource("block/dark_latex_block_bottom");
                private static final ResourceLocation DARK_LATEX_TEXTURE_SIDE = Changed.modResource("block/dark_latex_block_side");

                @Override
                public ResourceLocation getTextureForFace(Direction face) {
                    return switch (face) {
                        case NORTH, SOUTH, EAST, WEST -> DARK_LATEX_TEXTURE_SIDE;
                        case UP -> DARK_LATEX_TEXTURE_TOP;
                        case DOWN -> DARK_LATEX_TEXTURE_BOTTOM;
                    };
                }

                @Override
                public Color3 getColor() {
                    return Color3.DARK;
                }
            });
        }

        @Override
        public Item getGooItem() {
            return ChangedItems.DARK_LATEX_GOO.get();
        }

        @Override
        public Item getBucketItem() {
            return ChangedItems.DARK_LATEX_BUCKET.get();
        }

        @Override
        public Block getBlock() {
            return ChangedBlocks.DARK_LATEX_BLOCK.get();
        }

        @Override
        public EntityType<?> getPupEntityType(RandomSource random) {
            return ChangedEntities.DARK_LATEX_WOLF_PUP.get();
        }

        @Override
        public TransfurVariant<?> getTransfurVariant(TransfurCause cause, RandomSource random) {
            return cause == TransfurCause.LATEX_CONTAINER_FELL
                ? ChangedTransfurVariants.DARK_LATEX_WOLF_PARTIAL.get()
                : Util.getRandom(VARIANTS, random).get();
        }

        @Override
        public boolean isHostileTo(@Nullable LatexType otherType) {
            return super.isHostileTo(otherType) || otherType == ChangedLatexTypes.WHITE_LATEX.get();
        }

        @Override
        public boolean isFriendlyTo(@Nullable LatexType otherType) {
            return super.isFriendlyTo(otherType) || otherType == this;
        }

        @Override
        public void defaultCoverBehavior(SpreadingLatexType.CoveringBlockEvent event) {
            super.defaultCoverBehavior(event);
            if (event.originalState.is(Blocks.SHORT_GRASS) || event.originalState.is(BlockTags.SMALL_FLOWERS) || event.originalState.is(Blocks.FERN) || event.originalState.is(BlockTags.SAPLINGS)) {
                event.setPlannedState(Util.getRandom(DarkLatexBlock.SMALL_CRYSTALS, event.level.getRandom()).get().defaultBlockState());
            }

            if (event.originalState.getProperties().contains(BlockStateProperties.DOUBLE_BLOCK_HALF) &&
                    (event.originalState.is(Blocks.TALL_GRASS) || event.originalState.is(Blocks.LARGE_FERN) || event.originalState.is(BlockTags.TALL_FLOWERS))) {
                var crystal = Util.getRandom(DarkLatexBlock.LARGE_CRYSTALS, event.level.getRandom()).get().defaultBlockState();
                switch (event.originalState.getValue(BlockStateProperties.DOUBLE_BLOCK_HALF)) {
                    case UPPER -> {
                        event.setPlannedState(crystal.setValue(BlockStateProperties.DOUBLE_BLOCK_HALF, DoubleBlockHalf.UPPER), (level, where) -> {
                            level.setBlockAndUpdate(where.below(), crystal
                                    .setValue(BlockStateProperties.DOUBLE_BLOCK_HALF, DoubleBlockHalf.LOWER));
                        });
                    }
                    case LOWER -> {
                        event.setPlannedState(crystal.setValue(BlockStateProperties.DOUBLE_BLOCK_HALF, DoubleBlockHalf.LOWER), (level, where) -> {
                            level.setBlockAndUpdate(where.above(), crystal
                                    .setValue(BlockStateProperties.DOUBLE_BLOCK_HALF, DoubleBlockHalf.UPPER));
                        });
                    }
                }
            }
        }

        @Override
        public void randomTick(LatexCoverState state, ServerLevel level, BlockPos blockPos, RandomSource random) {
            super.randomTick(state, level, blockPos, random);

            if (level.getGameRules().getInt(ChangedGameRules.RULE_LATEX_GROWTH_RATE) == 0 ||
                    random.nextInt(5000) > level.getGameRules().getInt(ChangedGameRules.RULE_LATEX_GROWTH_RATE))
                return;

            BlockPos below = blockPos.below();
            BlockPos above = blockPos.above();
            boolean isAir = level.getBlockState(blockPos).isAir();
            boolean isAboveAir = level.getBlockState(above).isAir();
            if (isAir && Block.canSupportRigidBlock(level, below)) {
                long crystalCount = level.getBlockStates(new AABB(blockPos).inflate(3.0))
                        .filter(neighbor -> neighbor.is(ChangedTags.Blocks.LATEX_CRYSTAL))
                        .count();

                if (crystalCount > 6) return;

                if (random.nextFloat() < 0.75f || !isAboveAir) {
                    level.setBlockAndUpdate(blockPos, Util.getRandom(DarkLatexBlock.SMALL_CRYSTALS, random).get().defaultBlockState());
                } else {
                    final var newBlockState = Util.getRandom(DarkLatexBlock.LARGE_CRYSTALS, random).get().defaultBlockState();
                    level.setBlockAndUpdate(blockPos, newBlockState.setValue(AbstractDoubleTransfurCrystal.HALF, DoubleBlockHalf.LOWER));
                    level.setBlockAndUpdate(above, newBlockState.setValue(AbstractDoubleTransfurCrystal.HALF, DoubleBlockHalf.UPPER));
                }
            }
        }

        @Override
        protected void spawnFluidParticle(Level level, double minX, double maxX, double minZ, double maxZ, double y) {
            level.addParticle(
                ChangedParticles.drippingLatex(Color3.DARK),
                Mth.lerp(level.random.nextDouble(), minX, maxX),
                y,
                Mth.lerp(level.random.nextDouble(), minZ, maxZ),
                0.0,
                0.0,
                0.0
            );
        }
    }

    public static class WhiteLatex extends SpreadingLatexType {
        private static final List<Supplier<? extends TransfurVariant<?>>> VARIANTS = Util.make(new ArrayList<>(), list -> {
            list.add(ChangedTransfurVariants.PURE_WHITE_LATEX_WOLF);
            list.add(ChangedTransfurVariants.LATEX_MUTANT_BLOODCELL_WOLF);
        });

        @Override
        public ResourceLocation getLootTable() {
            return BuiltInLootTables.EMPTY.location();
        }

        @Override
        public void initializeClient(Consumer<IClientLatexTypeExtensions> consumer) {
            consumer.accept(new IClientLatexTypeExtensions() {
                private static final ResourceLocation WHITE_LATEX_TEXTURE_TOP = Changed.modResource("block/white_latex_block_top");
                private static final ResourceLocation WHITE_LATEX_TEXTURE_BOTTOM = Changed.modResource("block/white_latex_block_bottom");
                private static final ResourceLocation WHITE_LATEX_TEXTURE_SIDE = Changed.modResource("block/white_latex_block_side");

                @Override
                public ResourceLocation getTextureForFace(Direction face) {
                    return switch (face) {
                        case NORTH, SOUTH, EAST, WEST -> WHITE_LATEX_TEXTURE_SIDE;
                        case UP -> WHITE_LATEX_TEXTURE_TOP;
                        case DOWN -> WHITE_LATEX_TEXTURE_BOTTOM;
                    };
                }

                @Override
                public Color3 getColor() {
                    return Color3.WHITE;
                }
            });
        }

        @Override
        public InteractionResult use(LatexCoverState state, Level level, Player player, InteractionHand hand, BlockHitResult hitVec) {
            if (player.getItemInHand(hand).isEmpty()
                && ProcessTransfur.getPlayerTransfurVariantSafe(player).map(variant -> variant.getLatexType() == ChangedLatexTypes.WHITE_LATEX.get()).orElse(false)) {
                WhiteLatexTransportInterface.entityEnterLatex(player, hitVec.getBlockPos());
                return InteractionResult.sidedSuccess(level.isClientSide);
            }
            return super.use(state, level, player, hand, hitVec);
        }

        @Override
        public Item getGooItem() {
            return ChangedItems.WHITE_LATEX_GOO.get();
        }

        @Override
        public Item getBucketItem() {
            return ChangedItems.WHITE_LATEX_BUCKET.get();
        }

        @Nullable
        @Override
        public Block getBlock() {
            return ChangedBlocks.WHITE_LATEX_BLOCK.get();
        }

        @Nullable
        @Override
        public EntityType<?> getPupEntityType(RandomSource random) {
            return ChangedEntities.PURE_WHITE_LATEX_WOLF_PUP.get();
        }

        @Nullable
        @Override
        public TransfurVariant<?> getTransfurVariant(TransfurCause cause, RandomSource random) {
            return Util.getRandom(VARIANTS, random).get();
        }

        @Override
        public boolean isHostileTo(@Nullable LatexType otherType) {
            return super.isHostileTo(otherType) || otherType == ChangedLatexTypes.DARK_LATEX.get();
        }

        @Override
        public boolean isFriendlyTo(@Nullable LatexType otherType) {
            return super.isFriendlyTo(otherType) || otherType == this;
        }

        @Override
        public void defaultCoverBehavior(SpreadingLatexType.CoveringBlockEvent event) {
            super.defaultCoverBehavior(event);

            if (event.originalState.getProperties().contains(BlockStateProperties.DOUBLE_BLOCK_HALF) &&
                    (event.originalState.is(Blocks.TALL_GRASS) || event.originalState.is(Blocks.LARGE_FERN) || event.originalState.is(BlockTags.TALL_FLOWERS))) {
                var pillar = Util.getRandom(WhiteLatexBlock.PILLAR, event.level.getRandom()).get().defaultBlockState();
                switch (event.originalState.getValue(BlockStateProperties.DOUBLE_BLOCK_HALF)) {
                    case UPPER -> {
                        event.setPlannedState(pillar.setValue(BlockStateProperties.DOUBLE_BLOCK_HALF, DoubleBlockHalf.UPPER), (level, where) -> {
                            level.setBlockAndUpdate(event.blockPos.below(), pillar
                                    .setValue(BlockStateProperties.DOUBLE_BLOCK_HALF, DoubleBlockHalf.LOWER));
                        });
                    }
                    case LOWER -> {
                        event.setPlannedState(pillar.setValue(BlockStateProperties.DOUBLE_BLOCK_HALF, DoubleBlockHalf.LOWER), (level, where) -> {
                            level.setBlockAndUpdate(event.blockPos.above(), pillar
                                    .setValue(BlockStateProperties.DOUBLE_BLOCK_HALF, DoubleBlockHalf.UPPER));
                        });
                    }
                }
            }
        }

        @Override
        public void randomTick(@NotNull LatexCoverState state, @NotNull ServerLevel level, @NotNull BlockPos position, @NotNull RandomSource random) {
            super.randomTick(state, level, position, random);

            if (!level.getGameRules().getBoolean(GameRules.RULE_DOMOBSPAWNING))
                return;
            if (level.getDifficulty() == Difficulty.PEACEFUL)
                return;
            if (level.getGameRules().getInt(ChangedGameRules.RULE_LATEX_GROWTH_RATE) == 0 ||
                    random.nextInt(1000) > level.getGameRules().getInt(ChangedGameRules.RULE_LATEX_GROWTH_RATE))
                return;
            if (!WhiteLatexBlock.targetNearby(level, position))
                return;

            BlockPos above = position.above();
            if (level.getBlockState(above).is(Blocks.AIR) && level.getBlockState(above.above()).is(Blocks.AIR)) {
                if (level.getEntitiesOfClass(WhiteLatexEntity.class, new AABB(above).inflate(8)).size() < 8) {
                    ChangedEntities.PURE_WHITE_LATEX_WOLF.get().spawn(level, above, MobSpawnType.NATURAL);
                }
            }
        }

        @Override
        protected void spawnFluidParticle(Level level, double minX, double maxX, double minZ, double maxZ, double y) {
            level.addParticle(
                ChangedParticles.drippingLatex(Color3.WHITE),
                Mth.lerp(level.random.nextDouble(), minX, maxX),
                y,
                Mth.lerp(level.random.nextDouble(), minZ, maxZ),
                0.0,
                0.0,
                0.0
            );
        }
    }
}

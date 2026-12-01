package net.ltxprogrammer.changed.block;

import net.ltxprogrammer.changed.entity.ChangedEntity;
import net.ltxprogrammer.changed.entity.TransfurCause;
import net.ltxprogrammer.changed.entity.TransfurContext;
import net.ltxprogrammer.changed.entity.ai.LatexAssimilationDecision;
import net.ltxprogrammer.changed.entity.variant.TransfurVariant;
import net.ltxprogrammer.changed.init.ChangedSounds;
import net.ltxprogrammer.changed.process.ProcessTransfur;
import net.ltxprogrammer.changed.util.LevelUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

import javax.annotation.Nullable;
import java.util.function.Supplier;

public class LatexPupCrystal extends TransfurCrystalBlock {
    public static final VoxelShape SHAPE_WHOLE = Block.box(4.0D, 0.0D, 4.0D, 12.0D, 25.0D, 12.0D);
    public static final VoxelShape SHAPE_SMALL = Block.box(4.0D, 0.0D, 4.0D, 12.0D, 4.0D, 12.0D);

    public static final BooleanProperty EXTENDED = BlockStateProperties.EXTENDED;
    private final Supplier<? extends TransfurVariant<?>> variant;
    private final int multiply;
    public static final EnumProperty<DoubleBlockHalf> HALF = BlockStateProperties.DOUBLE_BLOCK_HALF;

    public LatexPupCrystal(Supplier<? extends TransfurVariant<?>> variant, int multiply, Supplier<? extends Item> crystal, Properties properties) {
        super(variant, crystal, properties);
        this.variant = variant;
        this.multiply = multiply;

        this.registerDefaultState(getStateDefinition().any().setValue(EXTENDED, false).setValue(HALF, DoubleBlockHalf.LOWER));
    }

    @Override
    protected VoxelShape getInteractionShape(BlockState state, BlockGetter level, BlockPos pos) {
        if (state.getValue(EXTENDED)) {
            return state.getValue(HALF) == DoubleBlockHalf.LOWER ? SHAPE_WHOLE : SHAPE_WHOLE.move(0, -1, 0);
        } else {
            return state.getValue(HALF) == DoubleBlockHalf.LOWER ? SHAPE_SMALL : SHAPE_SMALL.move(0, -1, 0);
        }
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return getInteractionShape(state, level, pos);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(EXTENDED, HALF);
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        super.tick(state, level, pos, random);
        if (state.getValue(HALF) == DoubleBlockHalf.UPPER) {
            BlockState belowState = level.getBlockState(pos.below());
            if (belowState.is(this)) {
                this.retract(belowState, level, pos.below());
            }
        } else {
            this.retract(state, level, pos);
        }
    }

    public void extend(BlockState state, Level level, BlockPos pos) {
        if (state.getValue(EXTENDED)) {
            if (state.getValue(HALF) == DoubleBlockHalf.LOWER) {
                BlockState upState = level.getBlockState(pos.above());
                if (upState.isAir()) {
                    level.setBlockAndUpdate(pos.above(), state.setValue(HALF, DoubleBlockHalf.UPPER));
                }
            }
        } else {
            level.playSound(null, pos, ChangedSounds.CRYSTAL_EXTEND.get(), SoundSource.BLOCKS, 1.0f, 1.0f);

            level.setBlockAndUpdate(pos, state.setValue(EXTENDED, true));
            BlockState upState = level.getBlockState(pos.above());
            if (upState.isAir()) {
                level.setBlockAndUpdate(pos.above(), state.setValue(HALF, DoubleBlockHalf.UPPER).setValue(EXTENDED, true));
            }

            level.scheduleTick(pos, this, level.getRandom().nextInt(30 * 20, 300 * 20));
        }
    }

    public void retract(BlockState state, Level level, BlockPos pos) {
        if (state.getValue(EXTENDED)) {
            level.setBlockAndUpdate(pos, state.setValue(EXTENDED, false));
        }
        if (state.getValue(HALF) == DoubleBlockHalf.LOWER) {
            BlockState upState = level.getBlockState(pos.above());
            if (upState.is(this)) {
                level.setBlockAndUpdate(pos.above(), Blocks.AIR.defaultBlockState());
            }
        }
    }

    @Override
    protected LatexAssimilationDecision<?> makeAssimilationDecision(LivingEntity target) {
        return LatexAssimilationDecision.fromBlockOrItem(variant.get(), TransfurContext.hazard(TransfurCause.CRYSTAL), 8.3f, newEntity -> {
            for (int i = 1; i < multiply; ++i) {
                variant.get().spawnAtEntity(newEntity.getEntity());
            }
        });
    }

    @Override
    protected void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        entity.makeStuckInBlock(state, new Vec3(0.8F, 0.75D, 0.8F));

        if (variant == null) return;

        if (entity instanceof LivingEntity le && !(entity instanceof ChangedEntity) && !le.isDeadOrDying()) {
            if (!LevelUtil.isTouchingBlockInteraction(level, pos, state, entity)) {
                return;
            }
            if (entity instanceof Player player && (ProcessTransfur.isPlayerTransfurred(player) || player.isCreative())) {
                return;
            }
            this.extend(state, level, pos);
            if (!level.isClientSide) {
                ProcessTransfur.progressTransfur(le, this.makeAssimilationDecision(le));
            }
        }
    }

    @Override
    protected boolean canSurvive(BlockState blockState, LevelReader level, BlockPos blockPos) {
        return blockState.getValue(HALF) == DoubleBlockHalf.LOWER
                ? super.canSurvive(blockState, level, blockPos)
                : level.getBlockState(blockPos.below()).is(this);
    }

    @Override
    public BlockState playerWillDestroy(Level level, BlockPos blockPos, BlockState blockState, Player player) {
        if (!level.isClientSide && blockState.getValue(EXTENDED)) {
            if (player.isCreative()) {
                AbstractDoubleTransfurCrystal.preventCreativeDropFromBottomPart(level, blockPos, blockState, player);
            } else {
                dropResources(blockState, level, blockPos, null, player, player.getMainHandItem());

                if (blockState.getValue(HALF) == DoubleBlockHalf.UPPER) {
                    BlockPos otherPos = blockPos.below();
                    BlockState otherState = level.getBlockState(otherPos);

                    Block.dropResources(otherState, level, otherPos, null, player, player.getMainHandItem());
                    level.setBlock(otherPos, Blocks.AIR.defaultBlockState(), 35);
                    level.levelEvent(player, 2001, otherPos, Block.getId(otherState));
                }
            }
        }

        return super.playerWillDestroy(level, blockPos, blockState, player);
    }

    @Override
    public void playerDestroy(Level level, Player player, BlockPos pos, BlockState state, @Nullable BlockEntity blockEntity, ItemStack tool) {
        if (state.getValue(EXTENDED)) {
            super.playerDestroy(level, player, pos, Blocks.AIR.defaultBlockState(), blockEntity, tool);
        } else {
            super.playerDestroy(level, player, pos, state, blockEntity, tool);
        }
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction direction, BlockState otherState, LevelAccessor level, BlockPos pos, BlockPos otherPos) {
        DoubleBlockHalf doubleblockhalf = state.getValue(HALF);
        if (direction.getAxis() != Direction.Axis.Y || (doubleblockhalf == DoubleBlockHalf.LOWER) != (direction == Direction.UP) || otherState.is(this) && otherState.getValue(HALF) != doubleblockhalf || otherState.isAir() && direction == Direction.UP) {
            return doubleblockhalf == DoubleBlockHalf.LOWER && direction == Direction.DOWN && !state.canSurvive(level, pos) ? Blocks.AIR.defaultBlockState() : super.updateShape(state, direction, otherState, level, pos, otherPos);
        } else {
            return Blocks.AIR.defaultBlockState();
        }
    }

    @Override
    public boolean shouldDrop(BlockState blockState) {
        return !blockState.getValue(EXTENDED) || super.shouldDrop(blockState);
    }
}

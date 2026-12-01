package net.ltxprogrammer.changed.block;

import com.mojang.serialization.MapCodec;
import net.ltxprogrammer.changed.entity.decoration.EmittedLaser;
import net.ltxprogrammer.changed.init.ChangedSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import org.jetbrains.annotations.Nullable;

public class LaserEmitterBlock extends DirectionalBlock {
    public static final MapCodec<LaserEmitterBlock> CODEC = simpleCodec(LaserEmitterBlock::new);
    public static final BooleanProperty POWERED = BlockStateProperties.POWERED;
    public static final int MAX_DISTANCE = 24;

    public LaserEmitterBlock(Properties properties) {
        super(properties);
    }

    public LaserEmitterBlock() {
        this(Properties.of().sound(SoundType.METAL).strength(5.5F, 6.0F).requiresCorrectToolForDrops());
    }

    @Override
    protected MapCodec<? extends DirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    public BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    public BlockState mirror(BlockState state, Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(FACING)));
    }

    @Override
    protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(POWERED, FACING);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return this.defaultBlockState().setValue(FACING, context.getNearestLookingDirection().getOpposite()).setValue(POWERED, false);
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity entity, ItemStack stack) {
        super.setPlacedBy(level, pos, state, entity, stack);
        this.checkIfExtend(level, pos, state);
    }

    private boolean getNeighborSignal(Level level, BlockPos blockPos, Direction originalDirection) {
        for (Direction direction : Direction.values()) {
            if (direction != originalDirection && level.hasSignal(blockPos.relative(direction), direction)) {
                return true;
            }
        }

        if (level.hasSignal(blockPos, Direction.DOWN)) {
            return true;
        } else {
            BlockPos blockpos = blockPos.above();
            for (Direction direction1 : Direction.values()) {
                if (direction1 != Direction.DOWN && level.hasSignal(blockpos.relative(direction1), direction1)) {
                    return true;
                }
            }
            return false;
        }
    }

    private void checkIfExtend(Level level, BlockPos blockPos, BlockState blockState) {
        Direction direction = blockState.getValue(FACING);
        boolean shouldPower = this.getNeighborSignal(level, blockPos, direction);
        if (shouldPower && !blockState.getValue(POWERED)) {
            level.setBlock(blockPos, blockState.setValue(POWERED, true), 3);
            EmittedLaser.create(level, blockPos, direction).ifPresent(level::addFreshEntity);
            if (level instanceof ServerLevel serverLevel) {
                ChangedSounds.broadcastSound(serverLevel, ChangedSounds.LASER_FIRE, blockPos, 1.0F, 1.0F);
            }
        } else if (!shouldPower && blockState.getValue(POWERED)) {
            level.setBlockAndUpdate(blockPos, blockState.setValue(POWERED, false));
        }
    }

    @Override
    public void neighborChanged(BlockState blockState, Level level, BlockPos blockPos, Block block, BlockPos blockPosOther, boolean movedByPiston) {
        if (!level.isClientSide) {
            this.checkIfExtend(level, blockPos, blockState);
        }
    }
}

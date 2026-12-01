package net.ltxprogrammer.changed.block;

import net.ltxprogrammer.changed.entity.robot.AbstractRobot;
import net.ltxprogrammer.changed.entity.robot.ChargerType;
import net.ltxprogrammer.changed.entity.robot.Roomba;
import net.ltxprogrammer.changed.init.ChangedEntities;
import net.ltxprogrammer.changed.init.ChangedItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.ticks.TickPriority;
import org.jetbrains.annotations.Nullable;

public class RoombaCharger extends AbstractCustomShapeBlock implements IRobotCharger {
    public static final BooleanProperty OCCUPIED = BlockStateProperties.OCCUPIED;
    private static final VoxelShape SHAPE = Block.box(2, 0, 2, 14, 4, 14);

    public RoombaCharger(Properties properties) {
        super(properties.randomTicks());
        this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(OCCUPIED, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(OCCUPIED);
    }

    @Override
    public void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        super.randomTick(state, level, pos, random);
        broadcastPosition(level, pos, !state.getValue(OCCUPIED));
    }

    @Override
    public void onPlace(BlockState state, Level level, BlockPos pos, BlockState otherState, boolean moved) {
        super.onPlace(state, level, pos, otherState, moved);
        broadcastPosition(level, pos);
    }

    @Override
    public VoxelShape getInteractionShape(BlockState state, BlockGetter level, BlockPos pos) {
        return SHAPE;
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        return level.getBlockState(pos.below()).isFaceSturdy(level, pos.below(), Direction.UP);
    }

    @Override
    public VoxelShape getOcclusionShape(BlockState state, BlockGetter level, BlockPos pos) {
        return SHAPE;
    }

    @Override
    protected ItemInteractionResult useItemOn(
            ItemStack item, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hitResult
    ) {
        if (!state.getValue(OCCUPIED)) {
            if (item.is(ChangedItems.ROOMBA.get())) {
                level.setBlockAndUpdate(pos, state.setValue(OCCUPIED, true));
                level.scheduleTick(pos, this, 20 * 60, TickPriority.NORMAL);
                if (!player.isCreative()) {
                    item.shrink(1);
                }
                return ItemInteractionResult.sidedSuccess(level.isClientSide);
            }
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        } else {
            level.setBlockAndUpdate(pos, state.setValue(OCCUPIED, false));
            player.addItem(new ItemStack(ChangedItems.ROOMBA.get()));
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }
    }

    @Override
    public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        super.tick(state, level, pos, random);
        if (state.getValue(OCCUPIED)) {
            BlockPos spawnPos = pos.relative(state.getValue(FACING));
            var robot = ChangedEntities.ROOMBA.get().create(level);
            if (robot != null) {
                level.setBlockAndUpdate(pos, state.setValue(OCCUPIED, false));
                robot.moveTo(spawnPos, 0, 0);
                level.addFreshEntity(robot);

                broadcastPosition(level, pos);
            }
        }
    }

    @Override
    public ChargerType getChargerType() {
        return ChargerType.ROOMBA;
    }

    @Override
    public void acceptRobot(BlockState state, Level level, BlockPos pos, AbstractRobot robot) {
        if (state.getValue(OCCUPIED))
            return;

        if (robot instanceof Roomba) {
            level.setBlockAndUpdate(pos, state.setValue(OCCUPIED, true));
            level.scheduleTick(pos, this, 20 * 60, TickPriority.NORMAL);
            robot.discard();

            broadcastPosition(level, pos, false);
        }
    }

    @Override
    public void acceptRobotRemoved(BlockState state, Level level, BlockPos pos, @Nullable AbstractRobot oldRobot) {
        if (!state.getValue(OCCUPIED))
            return;

        level.setBlockAndUpdate(pos, state.setValue(OCCUPIED, false));
        broadcastPosition(level, pos);
    }
}

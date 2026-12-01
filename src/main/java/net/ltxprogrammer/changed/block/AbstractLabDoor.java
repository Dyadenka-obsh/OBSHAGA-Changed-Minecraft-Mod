package net.ltxprogrammer.changed.block;

import com.mojang.datafixers.util.Either;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import net.ltxprogrammer.changed.block.entity.LabDoorOpenerEntity;
import net.ltxprogrammer.changed.block.entity.OpenableDoor;
import net.ltxprogrammer.changed.init.ChangedBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.gameevent.GameEvent.Context;
import net.minecraft.world.level.material.PushReaction;
import com.mojang.serialization.MapCodec;
import java.util.function.Supplier;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.registries.DeferredHolder;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class AbstractLabDoor extends HorizontalDirectionalBlock implements PartialEntityBlock, OpenableDoor {
   public static final EnumProperty<QuarterSection> SECTION = EnumProperty.create("section", QuarterSection.class);
   public static final BooleanProperty POWERED = BlockStateProperties.POWERED;
   public static final BooleanProperty OPEN = BlockStateProperties.OPEN;
   public static final VoxelShape SHAPE_FRAME1 = Block.box(14.0, 0.0, 2.0, 16.0, 32.0, 14.0);
   public static final VoxelShape SHAPE_FRAME2 = Block.box(-16.0, 0.0, 2.0, -14.0, 32.0, 14.0);
   public static final VoxelShape SHAPE_FRAME3 = Block.box(-16.0, 30.0, 2.0, 16.0, 32.0, 14.0);
   public static final VoxelShape SHAPE_FRAME = Shapes.or(SHAPE_FRAME1, new VoxelShape[]{SHAPE_FRAME2, SHAPE_FRAME3});
   public static final VoxelShape SHAPE_DOOR = Block.box(-16.0, 0.0, 4.0, 16.0, 32.0, 12.0);
   public static final VoxelShape SHAPE_DOOR_SLIM = Block.box(-16.0, 0.0, 7.0, 16.0, 32.0, 9.0);
   public static final VoxelShape SHAPE_COLLISION_CLOSED = Shapes.or(SHAPE_FRAME, SHAPE_DOOR);
   public static final VoxelShape SHAPE_COLLISION_CLOSED_SLIM = Shapes.or(SHAPE_FRAME, SHAPE_DOOR_SLIM);
   public static final MapCodec<AbstractLabDoor> CODEC = MapCodec.unit(() -> {
      throw new UnsupportedOperationException("AbstractLabDoor cannot be deserialized directly");
   });
   private final Supplier<SoundEvent> open;
   private final Supplier<SoundEvent> close;
   private final Supplier<SoundEvent> locked;
   private final VoxelShape shapeFrame;
   private final VoxelShape shapeCollisionClosed;

   public AbstractLabDoor(Supplier<SoundEvent> open, Supplier<SoundEvent> close, Supplier<SoundEvent> locked, boolean slim) {
      super(Properties.of().sound(SoundType.METAL).requiresCorrectToolForDrops().strength(6.5F, 9.0F));
      this.registerDefaultState(
         (BlockState)((BlockState)((BlockState)((BlockState)((BlockState)this.stateDefinition.any()).setValue(FACING, Direction.NORTH))
                  .setValue(POWERED, Boolean.FALSE))
               .setValue(SECTION, QuarterSection.BOTTOM_LEFT))
            .setValue(OPEN, Boolean.FALSE)
      );
      this.open = open;
      this.close = close;
      this.locked = locked;
      this.shapeFrame = SHAPE_FRAME;
      this.shapeCollisionClosed = slim ? SHAPE_COLLISION_CLOSED_SLIM : SHAPE_COLLISION_CLOSED;
   }

   @Override
   protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
      return CODEC;
   }

   @Nullable
   public PathType getBlockPathType(BlockState state, BlockGetter level, BlockPos pos, @Nullable Mob entity) {
      if ((Boolean)state.getValue(OPEN)) {
         return PathType.DOOR_OPEN;
      } else {
         return state.getValue(POWERED) && LabDoorOpenerEntity.canOpenDoor(entity) ? PathType.WALKABLE_DOOR : PathType.DOOR_IRON_CLOSED;
      }
   }

   public VoxelShape getOcclusionShape(BlockState state, BlockGetter level, BlockPos pos) {
      return this.getInteractionShape(state, level, pos);
   }

   public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
      return this.getInteractionShape(state, level, pos);
   }

   public VoxelShape getInteractionShape(BlockState state, BlockGetter level, BlockPos pos) {
      VoxelShape shape = SHAPE_FRAME;
      double x = 0.0;
      double z = 0.0;
      if ((Boolean)state.getValue(OPEN)) {
         shape = AbstractCustomShapeBlock.calculateShapes((Direction)state.getValue(FACING), this.shapeFrame);
         switch ((Direction)state.getValue(FACING)) {
            case NORTH:
               x = 1.0;
               break;
            case EAST:
               z = 1.0;
               break;
            case SOUTH:
               x = -1.0;
               break;
            case WEST:
               z = -1.0;
         }
      } else {
         shape = AbstractCustomShapeBlock.calculateShapes((Direction)state.getValue(FACING), this.shapeCollisionClosed);
         switch ((Direction)state.getValue(FACING)) {
            case NORTH:
               x = 1.0;
               break;
            case EAST:
               z = 1.0;
               break;
            case SOUTH:
               x = -1.0;
               break;
            case WEST:
               z = -1.0;
         }
      }

      switch ((QuarterSection)state.getValue(SECTION)) {
         case BOTTOM_LEFT:
            return shape;
         case TOP_LEFT:
            return shape.move(0.0, -1.0, 0.0);
         case TOP_RIGHT:
            return shape.move(x, -1.0, z);
         case BOTTOM_RIGHT:
            return shape.move(x, 0.0, z);
         default:
            return shape;
      }
   }

   public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
      return this.getInteractionShape(state, level, pos);
   }

   public PushReaction getPistonPushReaction(BlockState state) {
      return PushReaction.BLOCK;
   }

   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      super.createBlockStateDefinition(builder);
      builder.add(new Property[]{FACING, POWERED, SECTION, OPEN});
   }

   public BlockState getStateForPlacement(BlockPlaceContext context) {
      BlockPos blockpos = context.getClickedPos();
      Level level = context.getLevel();
      Direction direction = context.getHorizontalDirection();
      if (blockpos.getY() < level.getMaxBuildHeight() - 1 && level.getBlockState(blockpos.above()).canBeReplaced(context)) {
         return !(switch (direction) {
            case NORTH -> level.getBlockState(blockpos.east()).canBeReplaced(context) && level.getBlockState(blockpos.east().above()).canBeReplaced(context);
            case EAST -> level.getBlockState(blockpos.south()).canBeReplaced(context) && level.getBlockState(blockpos.south().above()).canBeReplaced(context);
            case SOUTH -> level.getBlockState(blockpos.west()).canBeReplaced(context) && level.getBlockState(blockpos.west().above()).canBeReplaced(context);
            case WEST -> level.getBlockState(blockpos.north()).canBeReplaced(context) && level.getBlockState(blockpos.north().above()).canBeReplaced(context);
            default -> false;
         }) ? null : (BlockState)((BlockState)this.defaultBlockState().setValue(FACING, direction.getOpposite())).setValue(OPEN, Boolean.FALSE);
      } else {
         return null;
      }
   }

   public void onPlace(BlockState state, Level level, BlockPos pos, BlockState otherState, boolean flag) {
      if (!otherState.is(state.getBlock())) {
         this.checkIfPowered(state, level, pos);
      }
   }

   public List<ItemStack> getDrops(BlockState state, net.minecraft.world.level.storage.loot.LootParams.Builder builder) {
      return (List<ItemStack>)(state.getValue(SECTION) == QuarterSection.BOTTOM_LEFT
         ? new ArrayList<>(Collections.singleton(this.asItem().getDefaultInstance()))
         : List.of());
   }

   public boolean getWeakChanges(BlockState state, LevelReader level, BlockPos pos) {
      return true;
   }

   public boolean wantPowered(BlockState state, Level level, BlockPos pos) {
      if (level.getBestNeighborSignal(pos) > 0) {
         return true;
      } else {
         QuarterSection thisSect = (QuarterSection)state.getValue(SECTION);

         for (QuarterSection sect : thisSect.getOtherValues()) {
            if (level.getBestNeighborSignal(thisSect.getRelative(pos, (Direction)state.getValue(FACING), sect)) > 0) {
               return true;
            }
         }

         return false;
      }
   }

   public void checkIfPowered(BlockState state, Level level, BlockPos pos) {
      boolean wantOn = this.wantPowered(state, level, pos);
      if (wantOn != (Boolean)state.getValue(POWERED)) {
         if (!wantOn && (Boolean)state.getValue(OPEN)) {
            level.setBlockAndUpdate(pos, (BlockState)((BlockState)state.setValue(POWERED, Boolean.FALSE)).setValue(OPEN, Boolean.FALSE));
            if (state.getValue(SECTION) == QuarterSection.BOTTOM_LEFT) {
               level.playSound(null, pos, (SoundEvent)this.close.get(), SoundSource.BLOCKS, 1.0F, 1.0F);
            }

            level.gameEvent(GameEvent.BLOCK_CLOSE, pos, Context.of(state));
         } else {
            level.setBlockAndUpdate(pos, (BlockState)state.setValue(POWERED, wantOn));
         }
      }
   }

   public void neighborChanged(BlockState state, Level level, BlockPos pos, Block source, BlockPos sourcePos, boolean flag) {
      this.checkIfPowered(state, level, pos);
      super.neighborChanged(state, level, pos, source, sourcePos, flag);
   }

   @Override
   protected boolean isPathfindable(BlockState state, PathComputationType type) {
      return switch (type) {
         case LAND, AIR -> state.getValue(POWERED);
         case WATER -> false;
      };
   }

   @Override
   protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
      if (!(Boolean)state.getValue(POWERED)) {
         level.playSound(null, pos, (SoundEvent)this.locked.get(), SoundSource.BLOCKS, 1.0F, 1.0F);
         return InteractionResult.sidedSuccess(level.isClientSide);
      } else {
         return InteractionResult.FAIL;
      }
   }

   public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity entity, ItemStack item) {
      super.setPlacedBy(level, pos, state, entity, item);
      QuarterSection thisSect = (QuarterSection)state.getValue(SECTION);

      for (QuarterSection sect : thisSect.getOtherValues()) {
         level.setBlockAndUpdate(thisSect.getRelative(pos, (Direction)state.getValue(FACING), sect), (BlockState)state.setValue(SECTION, sect));
      }
   }

   protected BlockState getBlockState(BlockState state, LevelReader level, BlockPos pos, QuarterSection otherSect) {
      return state.getValue(SECTION) == otherSect
         ? state
         : level.getBlockState(((QuarterSection)state.getValue(SECTION)).getRelative(pos, (Direction)state.getValue(FACING), otherSect));
   }

   public boolean canSurvive(BlockState state, LevelReader level, BlockPos pos, Either<Boolean, Axis> allCheckOrAxis) {
      if (allCheckOrAxis.left().isPresent() && !(Boolean)allCheckOrAxis.left().get() && state.getValue(SECTION) == QuarterSection.BOTTOM_LEFT) {
         return level.getBlockState(pos.below()).isFaceSturdy(level, pos.below(), Direction.UP);
      } else {
         QuarterSection thisSect = (QuarterSection)state.getValue(SECTION);

         for (QuarterSection sect : allCheckOrAxis.left().isPresent() && allCheckOrAxis.left().get()
            ? Arrays.stream(QuarterSection.values()).toList()
            : thisSect.getOtherValues()) {
            if (!allCheckOrAxis.right().isPresent() || thisSect.isOnAxis(sect, (Direction)state.getValue(FACING), (Axis)allCheckOrAxis.right().get())) {
               BlockState other = level.getBlockState(thisSect.getRelative(pos, (Direction)state.getValue(FACING), sect));
               if (!other.is(this) || other.getValue(SECTION) != sect) {
                  return false;
               }
            }
         }

         return true;
      }
   }

   public boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
      return this.canSurvive(state, level, pos, Either.left(false));
   }

   public BlockState updateShape(BlockState state, Direction direction, BlockState otherState, LevelAccessor level, BlockPos pos, BlockPos otherBlockPos) {
      return !this.canSurvive(state, level, pos, Either.right(direction.getAxis()))
         ? Blocks.AIR.defaultBlockState()
         : super.updateShape(state, direction, otherState, level, pos, otherBlockPos);
   }

   protected void preventCreativeDropFromBottomPart(Level level, BlockPos pos, BlockState state, Player player) {
      QuarterSection section = (QuarterSection)state.getValue(SECTION);
      if (section != QuarterSection.BOTTOM_LEFT) {
         BlockPos blockpos = section.getRelative(pos, (Direction)state.getValue(FACING), QuarterSection.BOTTOM_LEFT);
         BlockState blockstate = level.getBlockState(blockpos);
         if (blockstate.is(state.getBlock()) && blockstate.getValue(SECTION) == QuarterSection.BOTTOM_LEFT) {
            BlockState blockstate1 = blockstate.hasProperty(BlockStateProperties.WATERLOGGED) && blockstate.getValue(BlockStateProperties.WATERLOGGED)
               ? Blocks.WATER.defaultBlockState()
               : Blocks.AIR.defaultBlockState();
            level.setBlock(blockpos, blockstate1, 35);
            level.levelEvent(player, 2001, blockpos, Block.getId(blockstate));
         }
      }
   }

   @Override
   public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
      if (!level.isClientSide) {
         if (player.isCreative()) {
            this.preventCreativeDropFromBottomPart(level, pos, state, player);
         } else if (state.getValue(SECTION) != QuarterSection.BOTTOM_LEFT) {
            dropResources(state, level, pos, null, player, player.getMainHandItem());
         }
      }

      return super.playerWillDestroy(level, pos, state, player);
   }

   public BlockState rotate(BlockState state, Rotation rotation) {
      return super.rotate(state, rotation);
   }

   public BlockState mirror(BlockState state, Mirror mirror) {
      return mirror == Mirror.NONE
         ? super.mirror(state, mirror)
         : (BlockState)super.mirror(state, mirror).setValue(SECTION, ((QuarterSection)state.getValue(SECTION)).getHorizontalNeighbor());
   }

   @Nullable
   public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
      return new LabDoorOpenerEntity(pos, state, this);
   }

   @Override
   public boolean stateHasBlockEntity(BlockState blockState) {
      return blockState.getValue(SECTION) == QuarterSection.BOTTOM_LEFT;
   }

   @Nullable
   public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
      return createTicker(level, type, (BlockEntityType<? extends LabDoorOpenerEntity>)ChangedBlockEntities.LAB_DOOR_OPENER.get());
   }

   @SuppressWarnings("unchecked")
   @Nullable
   protected static <E extends BlockEntity, A extends BlockEntity> BlockEntityTicker<A> createTickerHelper(
      BlockEntityType<A> typeA, BlockEntityType<E> typeE, BlockEntityTicker<? super E> ticker
   ) {
      return typeE == typeA ? (BlockEntityTicker<A>) ticker : null;
   }

   @Nullable
   protected static <T extends BlockEntity> BlockEntityTicker<T> createTicker(
      Level level, BlockEntityType<T> type, BlockEntityType<? extends LabDoorOpenerEntity> newType
   ) {
      return level.isClientSide ? null : createTickerHelper(type, newType, LabDoorOpenerEntity::serverTick);
   }

   @Override
   public boolean openDoor(BlockState state, Level level, BlockPos pos) {
      if ((Boolean)state.getValue(OPEN)) {
         return false;
      } else {
         boolean wantState = true;
         QuarterSection thisSect = (QuarterSection)state.getValue(SECTION);

         for (QuarterSection sect : QuarterSection.values()) {
            BlockPos nPos = thisSect.getRelative(pos, (Direction)state.getValue(FACING), sect);
            BlockState nBlock = level.getBlockState(nPos);
            if (nBlock.getBlock() == this) {
               level.setBlockAndUpdate(nPos, (BlockState)nBlock.setValue(OPEN, wantState));
               level.gameEvent(GameEvent.BLOCK_OPEN, pos, Context.of(state));
            }
         }

         level.playSound(null, pos, (SoundEvent)this.open.get(), SoundSource.BLOCKS, 1.0F, 1.0F);
         return true;
      }
   }

   @Override
   public boolean closeDoor(BlockState state, Level level, BlockPos pos) {
      if (!(Boolean)state.getValue(OPEN)) {
         return false;
      } else {
         boolean wantState = false;
         QuarterSection thisSect = (QuarterSection)state.getValue(SECTION);

         for (QuarterSection sect : QuarterSection.values()) {
            BlockPos nPos = thisSect.getRelative(pos, (Direction)state.getValue(FACING), sect);
            BlockState nBlock = level.getBlockState(nPos);
            if (nBlock.getBlock() == this) {
               level.setBlockAndUpdate(nPos, (BlockState)nBlock.setValue(OPEN, wantState));
               level.gameEvent(GameEvent.BLOCK_CLOSE, pos, Context.of(state));
            }
         }

         level.playSound(null, pos, (SoundEvent)this.close.get(), SoundSource.BLOCKS, 1.0F, 1.0F);
         return true;
      }
   }

   @Override
   public boolean isOpen(BlockState state, Level level, BlockPos pos) {
      return (Boolean)state.getValue(OPEN);
   }

   @Override
   public AABB getDetectionSize(BlockState state, Level level, BlockPos pos) {
      QuarterSection thisSect = (QuarterSection)state.getValue(SECTION);
      Direction facing = (Direction)state.getValue(FACING);
      AABB aabbBottomLeft = new AABB(thisSect.getRelative(pos, facing, QuarterSection.BOTTOM_LEFT));
      AABB aabbTopRight = new AABB(thisSect.getRelative(pos, facing, QuarterSection.TOP_RIGHT));
      AABB aabb = aabbBottomLeft.minmax(aabbTopRight);
      return aabb.inflate(facing.getAxis() == Axis.X ? 1.0 : 0.0, 0.0, facing.getAxis() == Axis.Z ? 1.0 : 0.0);
   }
}

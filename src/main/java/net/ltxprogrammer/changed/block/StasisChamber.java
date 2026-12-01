package net.ltxprogrammer.changed.block;

import com.mojang.datafixers.util.Either;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import net.ltxprogrammer.changed.block.entity.OpenableDoor;
import com.mojang.serialization.MapCodec;
import java.util.function.Supplier;
import net.ltxprogrammer.changed.block.entity.StasisChamberBlockEntity;
import net.ltxprogrammer.changed.entity.SeatEntity;
import net.ltxprogrammer.changed.init.ChangedBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Container;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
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
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import net.neoforged.neoforge.registries.DeferredHolder;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class StasisChamber extends HorizontalDirectionalBlock implements PartialEntityBlock, OpenableDoor, SeatableBlock {
   public static final MapCodec<StasisChamber> CODEC = MapCodec.unit(() -> {
      throw new UnsupportedOperationException("StasisChamber cannot be deserialized directly");
   });

   @Override
   protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
      return CODEC;
   }
   public static final EnumProperty<ThreeXThreeSection> SECTION = EnumProperty.create("section", ThreeXThreeSection.class);
   public static final BooleanProperty OPEN = BlockStateProperties.OPEN;
   public static final BooleanProperty ACTIVE = BooleanProperty.create("active");
   private static final Component CONTAINER_TITLE = Component.translatable("container.changed.stasis_chamber");
   public static final VoxelShape SHAPE_FRAME_LEFT = Block.box(25.0, 2.0, -11.0, 27.0, 46.0, 27.0);
   public static final VoxelShape SHAPE_FRAME_LEFT_OPEN = Block.box(25.0, 2.0, 0.0, 27.0, 46.0, 27.0);
   public static final VoxelShape SHAPE_FRAME_RIGHT = Block.box(-11.0, 2.0, -11.0, -9.0, 46.0, 27.0);
   public static final VoxelShape SHAPE_FRAME_RIGHT_OPEN = Block.box(-11.0, 2.0, 0.0, -9.0, 46.0, 27.0);
   public static final VoxelShape SHAPE_FRAME_BACK = Block.box(-11.0, 2.0, 25.0, 27.0, 46.0, 27.0);
   public static final VoxelShape SHAPE_FRAME_FRONT = Block.box(-11.0, 2.0, -11.0, 27.0, 46.0, -9.0);
   public static final VoxelShape SHAPE_FRAME_BOTTOM = Block.box(-11.0, 0.0, -11.0, 27.0, 2.0, 27.0);
   public static final VoxelShape SHAPE_FRAME_TOP = Block.box(-11.0, 46.0, -11.0, 27.0, 48.0, 27.0);
   public static final VoxelShape INTERACTION_SHAPE = Block.box(-11.0, 0.0, -11.0, 27.0, 48.0, 27.0);
   public static final VoxelShape SHAPE_COLLISION_CLOSED = Shapes.or(
      SHAPE_FRAME_LEFT, new VoxelShape[]{SHAPE_FRAME_RIGHT, SHAPE_FRAME_BACK, SHAPE_FRAME_FRONT, SHAPE_FRAME_BOTTOM, SHAPE_FRAME_TOP}
   );
   public static final VoxelShape SHAPE_COLLISION_OPEN = Shapes.or(
      SHAPE_FRAME_LEFT_OPEN, new VoxelShape[]{SHAPE_FRAME_RIGHT_OPEN, SHAPE_FRAME_BACK, SHAPE_FRAME_BOTTOM, SHAPE_FRAME_TOP}
   );
   private final Supplier<SoundEvent> open;
   private final Supplier<SoundEvent> close;
   private static final Vec3 SIT_OFFSET = new Vec3(0.0, -0.9, 0.0);
   private static final Vec3 SLEEP_OFFSET = new Vec3(0.4, -0.3, 0.0);

   protected static int getLightLevel(BlockState state) {
      return state.getValue(ACTIVE) && ((ThreeXThreeSection)state.getValue(SECTION)).yAxis == ThreeXThreeSection.YAxis.TOP ? 15 : 0;
   }

   public StasisChamber(Supplier<SoundEvent> open, Supplier<SoundEvent> close) {
      super(Properties.of().sound(SoundType.METAL).requiresCorrectToolForDrops().strength(6.5F, 9.0F).lightLevel(StasisChamber::getLightLevel));
      this.registerDefaultState(
         (BlockState)((BlockState)((BlockState)((BlockState)((BlockState)this.stateDefinition.any()).setValue(FACING, Direction.NORTH))
                  .setValue(SECTION, ThreeXThreeSection.MIDDLE_BOTTOM_MIDDLE))
               .setValue(OPEN, Boolean.FALSE))
            .setValue(ACTIVE, Boolean.FALSE)
      );
      this.open = open;
      this.close = close;
   }

   public VoxelShape getOcclusionShape(BlockState state, BlockGetter level, BlockPos pos) {
      VoxelShape shape = SHAPE_COLLISION_OPEN;
      if ((Boolean)state.getValue(OPEN)) {
         shape = AbstractCustomShapeBlock.calculateShapes((Direction)state.getValue(FACING), SHAPE_COLLISION_OPEN);
      } else {
         shape = AbstractCustomShapeBlock.calculateShapes((Direction)state.getValue(FACING), SHAPE_COLLISION_CLOSED);
      }

      Vec3i offset = ((ThreeXThreeSection)state.getValue(SECTION)).getOffset((Direction)state.getValue(FACING), ThreeXThreeSection.MIDDLE_BOTTOM_MIDDLE);
      return shape.move((double)offset.getX(), (double)offset.getY(), (double)offset.getZ());
   }

   public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
      return this.getOcclusionShape(state, level, pos);
   }

   public VoxelShape getVisualShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
      return this.getOcclusionShape((BlockState)state.setValue(OPEN, true), level, pos);
   }

   public VoxelShape getInteractionShape(BlockState state, BlockGetter level, BlockPos pos) {
      Vec3i offset = ((ThreeXThreeSection)state.getValue(SECTION)).getOffset((Direction)state.getValue(FACING), ThreeXThreeSection.MIDDLE_BOTTOM_MIDDLE);
      return INTERACTION_SHAPE.move((double)offset.getX(), (double)offset.getY(), (double)offset.getZ());
   }

   public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
      Vec3i offset = ((ThreeXThreeSection)state.getValue(SECTION)).getOffset((Direction)state.getValue(FACING), ThreeXThreeSection.MIDDLE_BOTTOM_MIDDLE);
      return INTERACTION_SHAPE.move((double)offset.getX(), (double)offset.getY(), (double)offset.getZ());
   }

   public PushReaction getPistonPushReaction(BlockState state) {
      return PushReaction.BLOCK;
   }

   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      super.createBlockStateDefinition(builder);
      builder.add(new Property[]{FACING, SECTION, OPEN, ACTIVE});
   }

   public BlockState getStateForPlacement(BlockPlaceContext context) {
      BlockPos blockpos = context.getClickedPos();
      Level level = context.getLevel();
      Direction direction = context.getHorizontalDirection();
      if (blockpos.getY() < level.getMaxBuildHeight() - 2) {
         for (ThreeXThreeSection sect : ThreeXThreeSection.MIDDLE_BOTTOM_MIDDLE.getOtherValues()) {
            if (!level.getBlockState(ThreeXThreeSection.MIDDLE_BOTTOM_MIDDLE.getRelative(blockpos, direction.getOpposite(), sect)).canBeReplaced(context)) {
               return null;
            }
         }

         return (BlockState)((BlockState)((BlockState)this.defaultBlockState().setValue(FACING, direction.getOpposite())).setValue(OPEN, Boolean.FALSE))
            .setValue(SECTION, ThreeXThreeSection.MIDDLE_BOTTOM_MIDDLE);
      } else {
         return null;
      }
   }

   public List<ItemStack> getDrops(BlockState state, net.minecraft.world.level.storage.loot.LootParams.Builder builder) {
      return (List<ItemStack>)(state.getValue(SECTION) == ThreeXThreeSection.MIDDLE_BOTTOM_MIDDLE
         ? new ArrayList<>(Collections.singleton(this.asItem().getDefaultInstance()))
         : List.of());
   }

   protected void spawnDestroyParticles(Level level, Player player, BlockPos blockpos, BlockState blockState) {
      if (blockState.getValue(SECTION) == ThreeXThreeSection.MIDDLE_BOTTOM_MIDDLE) {
         super.spawnDestroyParticles(level, player, blockpos, blockState);
      }
   }

   public void onRemove(BlockState blockState, Level level, BlockPos blockPos, BlockState next, boolean noUpdate) {
      if (!blockState.is(next.getBlock())) {
         BlockEntity blockentity = level.getBlockEntity(blockPos);
         if (blockentity instanceof Container) {
            Containers.dropContents(level, blockPos, (Container)blockentity);
            level.updateNeighbourForOutputSignal(blockPos, this);
         }

         super.onRemove(blockState, level, blockPos, next, noUpdate);
      }
   }

   public boolean getWeakChanges(BlockState state, LevelReader level, BlockPos pos) {
      return true;
   }

   public BlockPos getBlockEntityPos(BlockState state, BlockPos pos) {
      return ((ThreeXThreeSection)state.getValue(SECTION)).getRelative(pos, (Direction)state.getValue(FACING), ThreeXThreeSection.CENTER);
   }

   @Override
   protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
      BlockPos bePos = this.getBlockEntityPos(state, pos);
      BlockState beState = level.getBlockState(bePos);
      StasisChamberBlockEntity blockEntity = (StasisChamberBlockEntity)level.getBlockEntity(pos, (BlockEntityType)ChangedBlockEntities.STASIS_CHAMBER.get())
         .orElse(null);
      if (blockEntity != null && blockEntity.getChamberedEntity().map(chambered -> chambered == player).orElse(false)) {
         return InteractionResult.FAIL;
      } else {
         if (player instanceof ServerPlayer serverPlayer) {
            serverPlayer.openMenu(this.getMenuProvider(beState, level, bePos), extra -> {
               extra.writeBlockPos(bePos);
               extra.writeBoolean(false);
            });
         }

         return InteractionResult.sidedSuccess(level.isClientSide);
      }
   }

   public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity entity, ItemStack item) {
      super.setPlacedBy(level, pos, state, entity, item);
      ThreeXThreeSection thisSect = (ThreeXThreeSection)state.getValue(SECTION);

      for (ThreeXThreeSection sect : thisSect.getOtherValues()) {
         level.setBlock(thisSect.getRelative(pos, (Direction)state.getValue(FACING), sect), (BlockState)state.setValue(SECTION, sect), 18);
      }
   }

   protected BlockState getBlockState(BlockState state, LevelReader level, BlockPos pos, ThreeXThreeSection otherSect) {
      return state.getValue(SECTION) == otherSect
         ? state
         : level.getBlockState(((ThreeXThreeSection)state.getValue(SECTION)).getRelative(pos, (Direction)state.getValue(FACING), otherSect));
   }

   public boolean canSurvive(BlockState state, LevelReader level, BlockPos pos, Either<Boolean, Direction> allCheckOrDir) {
      if (allCheckOrDir.left().isPresent() && !(Boolean)allCheckOrDir.left().get() && state.getValue(SECTION) == ThreeXThreeSection.MIDDLE_BOTTOM_MIDDLE) {
         return level.getBlockState(pos.below()).isFaceSturdy(level, pos.below(), Direction.UP);
      } else {
         ThreeXThreeSection thisSect = (ThreeXThreeSection)state.getValue(SECTION);

         for (ThreeXThreeSection sect : allCheckOrDir.left().isPresent() && allCheckOrDir.left().get()
            ? Arrays.stream(ThreeXThreeSection.values()).toList()
            : thisSect.getOtherValues()) {
            if (!allCheckOrDir.right().isPresent() || thisSect.isRelative(sect, (Direction)state.getValue(FACING), (Direction)allCheckOrDir.right().get())) {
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
      return !this.canSurvive(state, level, pos, Either.right(direction))
         ? Blocks.AIR.defaultBlockState()
         : super.updateShape(state, direction, otherState, level, pos, otherBlockPos);
   }

   protected void preventCreativeDropFromBottomPart(Level level, BlockPos pos, BlockState state, Player player) {
      ThreeXThreeSection section = (ThreeXThreeSection)state.getValue(SECTION);
      if (section != ThreeXThreeSection.MIDDLE_BOTTOM_MIDDLE) {
         BlockPos blockpos = section.getRelative(pos, (Direction)state.getValue(FACING), ThreeXThreeSection.MIDDLE_BOTTOM_MIDDLE);
         BlockState blockstate = level.getBlockState(blockpos);
         if (blockstate.is(state.getBlock()) && blockstate.getValue(SECTION) == ThreeXThreeSection.MIDDLE_BOTTOM_MIDDLE) {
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
         } else if (state.getValue(SECTION) != ThreeXThreeSection.MIDDLE_BOTTOM_MIDDLE) {
            dropResources(state, level, pos, null, player, player.getMainHandItem());
         }
      }

      return super.playerWillDestroy(level, pos, state, player);
   }

   public BlockState rotate(BlockState state, Rotation rotation) {
      return super.rotate(state, rotation);
   }

   @Nullable
   public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
      return new StasisChamberBlockEntity(pos, state);
   }

   @Override
   public boolean stateHasBlockEntity(BlockState blockState) {
      return blockState.getValue(SECTION) == ThreeXThreeSection.CENTER;
   }

   @Nullable
   public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
      return createTicker(level, type, (BlockEntityType<? extends StasisChamberBlockEntity>)ChangedBlockEntities.STASIS_CHAMBER.get());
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
      Level level, BlockEntityType<T> type, BlockEntityType<? extends StasisChamberBlockEntity> newType
   ) {
      return level.isClientSide ? null : createTickerHelper(type, newType, StasisChamberBlockEntity::serverTick);
   }

   @Override
   public boolean openDoor(BlockState state, Level level, BlockPos pos) {
      if ((Boolean)state.getValue(OPEN)) {
         return false;
      } else {
         boolean wantState = true;
         ThreeXThreeSection thisSect = (ThreeXThreeSection)state.getValue(SECTION);

         for (ThreeXThreeSection sect : ThreeXThreeSection.values()) {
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
         ThreeXThreeSection thisSect = (ThreeXThreeSection)state.getValue(SECTION);

         for (ThreeXThreeSection sect : ThreeXThreeSection.values()) {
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

   public boolean markAsActive(BlockState state, Level level, BlockPos pos) {
      if ((Boolean)state.getValue(ACTIVE)) {
         return false;
      } else {
         boolean wantState = true;
         ThreeXThreeSection thisSect = (ThreeXThreeSection)state.getValue(SECTION);

         for (ThreeXThreeSection sect : ThreeXThreeSection.values()) {
            BlockPos nPos = thisSect.getRelative(pos, (Direction)state.getValue(FACING), sect);
            BlockState nBlock = level.getBlockState(nPos);
            if (nBlock.getBlock() == this) {
               level.setBlockAndUpdate(nPos, (BlockState)nBlock.setValue(ACTIVE, wantState));
            }
         }

         return true;
      }
   }

   public boolean markAsInactive(BlockState state, Level level, BlockPos pos) {
      if (!(Boolean)state.getValue(ACTIVE)) {
         return false;
      } else {
         boolean wantState = false;
         ThreeXThreeSection thisSect = (ThreeXThreeSection)state.getValue(SECTION);

         for (ThreeXThreeSection sect : ThreeXThreeSection.values()) {
            BlockPos nPos = thisSect.getRelative(pos, (Direction)state.getValue(FACING), sect);
            BlockState nBlock = level.getBlockState(nPos);
            if (nBlock.getBlock() == this) {
               level.setBlockAndUpdate(nPos, (BlockState)nBlock.setValue(ACTIVE, wantState));
            }
         }

         return true;
      }
   }

   public boolean isActive(BlockState state, Level level, BlockPos pos) {
      return (Boolean)state.getValue(ACTIVE);
   }

   @Override
   public AABB getDetectionSize(BlockState state, Level level, BlockPos pos) {
      return new AABB(((ThreeXThreeSection)state.getValue(SECTION)).getRelative(pos, (Direction)state.getValue(FACING), ThreeXThreeSection.CENTER))
         .inflate(0.5625, 0.875, 0.5625);
   }

   public MenuProvider getMenuProvider(@NotNull BlockState state, @NotNull Level level, @NotNull BlockPos pos) {
      return this.stateHasBlockEntity(state)
         ? (MenuProvider)level.getBlockEntity(pos, (BlockEntityType)ChangedBlockEntities.STASIS_CHAMBER.get()).orElse(null)
         : null;
   }

   public boolean isBed(BlockState state, BlockGetter level, BlockPos pos, @Nullable Entity player) {
      return true;
   }

   public Direction getBedDirection(BlockState state, LevelReader level, BlockPos pos) {
      return ((Direction)state.getValue(FACING)).getOpposite();
   }

   public void setBedOccupied(BlockState state, Level level, BlockPos pos, LivingEntity sleeper, boolean occupied) {
   }

   @Override
   public Vec3 getSitOffset(BlockGetter level, BlockState state, BlockPos pos) {
      return SIT_OFFSET;
   }

   @Override
   public Vec3 getSleepOffset(BlockGetter level, BlockState state, BlockPos pos) {
      return SLEEP_OFFSET;
   }

   public static boolean isEntityStabilized(LivingEntity livingEntity) {
      return livingEntity.getVehicle() instanceof SeatEntity seatEntity
         ? livingEntity.level()
            .getBlockEntity(seatEntity.getAttachedBlockPos(), ChangedBlockEntities.STASIS_CHAMBER.get())
            .map(StasisChamberBlockEntity::isStabilized)
            .orElse(false)
         : false;
   }

   public static boolean isEntityCaptured(LivingEntity livingEntity) {
      return livingEntity.getVehicle() instanceof SeatEntity seatEntity
         ? livingEntity.level().getBlockEntity(seatEntity.getAttachedBlockPos(), (BlockEntityType)ChangedBlockEntities.STASIS_CHAMBER.get()).isPresent()
         : false;
   }
}

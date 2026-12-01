package net.ltxprogrammer.changed.block;

import com.mojang.serialization.MapCodec;
import java.util.List;
import java.util.Optional;
import net.ltxprogrammer.changed.block.entity.PillowBlockEntity;
import net.ltxprogrammer.changed.entity.ChangedEntity;
import net.ltxprogrammer.changed.entity.variant.TransfurVariant;
import net.ltxprogrammer.changed.init.ChangedBlockEntities;
import net.ltxprogrammer.changed.init.ChangedTags;
import net.ltxprogrammer.changed.process.ProcessTransfur;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.Level.ExplosionInteraction;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.event.EventHooks;
import org.jetbrains.annotations.Nullable;

public class Pillow extends BaseEntityBlock implements SeatableBlock, SimpleWaterloggedBlock {
   public static final MapCodec<Pillow> CODEC = MapCodec.unit(() -> {
      throw new UnsupportedOperationException("Pillow cannot be deserialized directly");
   });

   @Override
   protected MapCodec<? extends BaseEntityBlock> codec() {
      return CODEC;
   }
   public static final IntegerProperty ROTATION = IntegerProperty.create("rotation", 0, 3);
   public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
   public static final BooleanProperty OCCUPIED = BlockStateProperties.OCCUPIED;
   public static final DirectionProperty FACING = HorizontalDirectionalBlock.FACING;
   private static final VoxelShape AABB = Block.box(1.5, 0.0, 1.5, 14.5, 5.0, 14.5);
   private final DyeColor color;
   private static final Vec3 SIT_OFFSET = new Vec3(0.0, -0.46875, 0.0);

   public Pillow(DyeColor color) {
      super(Properties.of().sound(SoundType.WOOL));
      this.color = color;
      this.registerDefaultState(
         (BlockState)((BlockState)((BlockState)((BlockState)this.stateDefinition.any()).setValue(ROTATION, 0)).setValue(WATERLOGGED, false))
            .setValue(OCCUPIED, false)
      );
   }

   public DyeColor getColor() {
      return this.color;
   }

   public static BlockState getStateForRot16(BlockState existing, int rot16) {
      return switch (rot16) {
         case 0 -> (BlockState)((BlockState)existing.setValue(ROTATION, 0)).setValue(FACING, Direction.NORTH);
         case 1 -> (BlockState)((BlockState)existing.setValue(ROTATION, 1)).setValue(FACING, Direction.NORTH);
         case 2 -> (BlockState)((BlockState)existing.setValue(ROTATION, 2)).setValue(FACING, Direction.NORTH);
         case 3 -> (BlockState)((BlockState)existing.setValue(ROTATION, 3)).setValue(FACING, Direction.NORTH);
         case 4 -> (BlockState)((BlockState)existing.setValue(ROTATION, 0)).setValue(FACING, Direction.EAST);
         case 5 -> (BlockState)((BlockState)existing.setValue(ROTATION, 1)).setValue(FACING, Direction.EAST);
         case 6 -> (BlockState)((BlockState)existing.setValue(ROTATION, 2)).setValue(FACING, Direction.EAST);
         case 7 -> (BlockState)((BlockState)existing.setValue(ROTATION, 3)).setValue(FACING, Direction.EAST);
         case 8 -> (BlockState)((BlockState)existing.setValue(ROTATION, 0)).setValue(FACING, Direction.SOUTH);
         case 9 -> (BlockState)((BlockState)existing.setValue(ROTATION, 1)).setValue(FACING, Direction.SOUTH);
         case 10 -> (BlockState)((BlockState)existing.setValue(ROTATION, 2)).setValue(FACING, Direction.SOUTH);
         case 11 -> (BlockState)((BlockState)existing.setValue(ROTATION, 3)).setValue(FACING, Direction.SOUTH);
         case 12 -> (BlockState)((BlockState)existing.setValue(ROTATION, 0)).setValue(FACING, Direction.WEST);
         case 13 -> (BlockState)((BlockState)existing.setValue(ROTATION, 1)).setValue(FACING, Direction.WEST);
         case 14 -> (BlockState)((BlockState)existing.setValue(ROTATION, 2)).setValue(FACING, Direction.WEST);
         case 15 -> (BlockState)((BlockState)existing.setValue(ROTATION, 3)).setValue(FACING, Direction.WEST);
         default -> throw new IllegalStateException("Unexpected value: " + rot16);
      };
   }

   public static int getRot16ForState(BlockState state) {
      return switch ((Direction)state.getValue(FACING)) {
         case NORTH -> state.getValue(ROTATION);
         case EAST -> state.getValue(ROTATION) + 4;
         case SOUTH -> state.getValue(ROTATION) + 8;
         case WEST -> state.getValue(ROTATION) + 12;
         default -> throw new IllegalStateException("Unexpected value: " + state.getValue(FACING));
      };
   }

   public static Pillow forColor(DyeColor color) {
      return new Pillow(color);
   }

   public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
      Vec3 vec3 = state.getOffset(level, pos);
      return AABB.move(vec3.x, vec3.y, vec3.z);
   }

   public VoxelShape getOcclusionShape(BlockState state, BlockGetter level, BlockPos pos) {
      return Shapes.empty();
   }

   public PushReaction getPistonPushReaction(BlockState state) {
      return PushReaction.DESTROY;
   }

   @Nullable
   public BlockState getStateForPlacement(BlockPlaceContext context) {
      return getStateForRot16(this.defaultBlockState(), Mth.floor((double)(context.getRotation() * 16.0F / 360.0F) + 0.5) & 15);
   }

   public boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
      return Block.canSupportCenter(level, pos.below(), Direction.UP);
   }

   public BlockState rotate(BlockState state, Rotation rotation) {
      return (BlockState)state.setValue(FACING, rotation.rotate((Direction)state.getValue(FACING)));
   }

   public BlockState mirror(BlockState state, Mirror mirror) {
      return getStateForRot16(state, mirror.mirror(getRot16ForState(state), 16));
   }

   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      builder.add(new Property[]{ROTATION, WATERLOGGED, OCCUPIED, FACING});
   }

   @Override
   public Vec3 getSitOffset(BlockGetter level, BlockState state, BlockPos pos) {
      return SIT_OFFSET;
   }

   @Nullable
   public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
      return new PillowBlockEntity(pos, state);
   }

   @Nullable
   public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
      return createTickerHelper(type, (BlockEntityType)ChangedBlockEntities.PILLOW.get(), PillowBlockEntity::tick);
   }

   private boolean kickLatexOutOfBed(Level level, BlockPos pos) {
      List<ChangedEntity> list = level.getEntitiesOfClass(ChangedEntity.class, new AABB(pos), LivingEntity::isSleeping);
      if (list.isEmpty()) {
         return false;
      } else {
         list.get(0).stopSleeping();
         return true;
      }
   }

   @Override
   protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult result) {
      boolean capableOfSleeping = ProcessTransfur.ifPlayerTransfurred(
         player, variant -> variant.getParent().is(ChangedTags.TransfurVariants.CAN_SLEEP_ON_PILLOWS), () -> false
      );
      if (level.isClientSide) {
         return InteractionResult.CONSUME;
      } else if (!BedBlock.canSetSpawn(level)) {
         level.removeBlock(pos, false);
         level.explode(
            null,
            level.damageSources().badRespawnPointExplosion(pos.getCenter()),
            null,
            (double)pos.getX() + 0.5,
            (double)pos.getY() + 0.5,
            (double)pos.getZ() + 0.5,
            5.0F,
            true,
            ExplosionInteraction.BLOCK
         );
         return InteractionResult.SUCCESS;
      } else if ((Boolean)state.getValue(OCCUPIED)) {
         if (!this.kickLatexOutOfBed(level, pos)) {
            player.displayClientMessage(Component.translatable("block.minecraft.bed.occupied"), true);
         }

         return InteractionResult.SUCCESS;
      } else if (capableOfSleeping) {
         player.startSleepInBed(pos).ifLeft(problem -> {
            if (problem != null) {
               player.displayClientMessage(problem.getMessage(), true);
            }
         });
         return InteractionResult.SUCCESS;
      } else if (level.getBlockEntity(pos) instanceof PillowBlockEntity blockEntity) {
         return blockEntity.sitEntity(player) ? InteractionResult.sidedSuccess(level.isClientSide) : InteractionResult.FAIL;
      } else {
         return InteractionResult.FAIL;
      }
   }

   @Override
   public boolean isBed(BlockState state, BlockGetter level, BlockPos pos, LivingEntity player) {
      TransfurVariant<?> variant = TransfurVariant.getEntityVariant(player);
      return variant == null
         ? super.isBed(state, level, pos, player)
         : variant.is(ChangedTags.TransfurVariants.CAN_SLEEP_ON_PILLOWS) || super.isBed(state, level, pos, player);
   }
}

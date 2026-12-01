package net.ltxprogrammer.changed.block;

import com.mojang.datafixers.util.Either;
import com.mojang.serialization.MapCodec;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import net.ltxprogrammer.changed.init.ChangedBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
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
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

public class BoxPile extends HorizontalDirectionalBlock {
   public static final MapCodec<BoxPile> CODEC = MapCodec.unit(BoxPile::new);
   public static final EnumProperty<QuarterSection> SECTION = EnumProperty.create("section", QuarterSection.class);

   @Override
   protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
      return CODEC;
   }
   public static final VoxelShape BOX1 = Block.box(1.0, 0.0, 2.0, 13.0, 10.0, 14.0);
   public static final VoxelShape BOX2 = Block.box(-13.0, 0.0, 2.0, -1.0, 10.0, 14.0);
   public static final VoxelShape BOX3 = Block.box(-6.0, 10.0, 2.0, 6.0, 20.0, 14.0);
   public static final VoxelShape ALL_BOXES = Shapes.or(BOX1, new VoxelShape[]{BOX2, BOX3});

   public BoxPile() {
      super(Properties.of().strength(1.0F).isSuffocating(ChangedBlocks::never).isViewBlocking(ChangedBlocks::never).sound(SoundType.SCAFFOLDING));
      this.registerDefaultState(
         (BlockState)((BlockState)((BlockState)this.stateDefinition.any()).setValue(FACING, Direction.NORTH)).setValue(SECTION, QuarterSection.BOTTOM_LEFT)
      );
   }

   public BlockState rotate(BlockState state, Rotation rotation) {
      return super.rotate(state, rotation);
   }

   public BlockState mirror(BlockState state, Mirror mirror) {
      return mirror == Mirror.NONE
         ? super.mirror(state, mirror)
         : (BlockState)super.mirror(state, mirror).setValue(SECTION, ((QuarterSection)state.getValue(SECTION)).getHorizontalNeighbor());
   }

   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      super.createBlockStateDefinition(builder);
      builder.add(new Property[]{FACING, SECTION});
   }

   public VoxelShape getOcclusionShape(BlockState state, BlockGetter level, BlockPos pos) {
      return this.getInteractionShape(state, level, pos);
   }

   public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
      return this.getInteractionShape(state, level, pos);
   }

   public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
      return this.getInteractionShape(state, level, pos);
   }

   public VoxelShape getInteractionShape(BlockState state, BlockGetter level, BlockPos pos) {
      VoxelShape shape = AbstractCustomShapeBlock.calculateShapes((Direction)state.getValue(FACING), ALL_BOXES);
      double x = 0.0;
      double z = 0.0;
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
         }) ? null : (BlockState)this.defaultBlockState().setValue(FACING, direction.getOpposite());
      } else {
         return null;
      }
   }

   public PushReaction getPistonPushReaction(BlockState state) {
      return PushReaction.BLOCK;
   }

   public List<ItemStack> getDrops(BlockState state, net.minecraft.world.level.storage.loot.LootParams.Builder builder) {
      return (List<ItemStack>)(state.getValue(SECTION) == QuarterSection.BOTTOM_LEFT
         ? new ArrayList<>(Collections.singleton(this.asItem().getDefaultInstance()))
         : List.of());
   }

   public boolean getWeakChanges(BlockState state, LevelReader level, BlockPos pos) {
      return true;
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
}

package net.ltxprogrammer.changed.block;

import com.mojang.datafixers.util.Either;
import com.mojang.serialization.MapCodec;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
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
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

public class AbstractLargePanel extends HorizontalDirectionalBlock {
   public static final EnumProperty<NineSection> SECTION = EnumProperty.create("section", NineSection.class);
   public static final VoxelShape SHAPE_FRAME = Block.box(-8.0, 0.0, 12.0, 24.0, 40.0, 16.0);

   public static final MapCodec<AbstractLargePanel> CODEC = simpleCodec(AbstractLargePanel::new);

   @Override
   protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
      return CODEC;
   }

   public AbstractLargePanel(Properties properties) {
      super(properties);
      this.registerDefaultState((BlockState)((BlockState)((BlockState)this.stateDefinition.any()).setValue(FACING, Direction.NORTH)).setValue(SECTION, NineSection.CENTER));
   }

   public VoxelShape getOcclusionShape(BlockState state, BlockGetter level, BlockPos pos) {
      return this.getInteractionShape(state, level, pos);
   }

   public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
      return this.getInteractionShape(state, level, pos);
   }

   public VoxelShape getInteractionShape(BlockState state, BlockGetter level, BlockPos pos) {
      VoxelShape shape = AbstractCustomShapeBlock.calculateShapes((Direction)state.getValue(FACING), SHAPE_FRAME);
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

      switch ((NineSection)state.getValue(SECTION)) {
         case BOTTOM_LEFT:
            return shape.move(-x, 0.0, -z);
         case MIDDLE_LEFT:
            return shape.move(-x, -1.0, -z);
         case TOP_LEFT:
            return shape.move(-x, -2.0, -z);
         case BOTTOM_MIDDLE:
            return shape.move(0.0, 0.0, 0.0);
         case CENTER:
            return shape.move(0.0, -1.0, 0.0);
         case TOP_MIDDLE:
            return shape.move(0.0, -2.0, 0.0);
         case BOTTOM_RIGHT:
            return shape.move(x, 0.0, z);
         case MIDDLE_RIGHT:
            return shape.move(x, -1.0, z);
         case TOP_RIGHT:
            return shape.move(x, -2.0, z);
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
      builder.add(new Property[]{FACING, SECTION});
   }

   public BlockState getStateForPlacement(BlockPlaceContext context) {
      BlockPos blockpos = context.getClickedPos();
      Level level = context.getLevel();
      Direction direction = context.getHorizontalDirection();
      if (blockpos.getY() < level.getMaxBuildHeight() - 1) {
         for (NineSection sect : NineSection.CENTER.getOtherValues()) {
            if (!level.getBlockState(NineSection.CENTER.getRelative(blockpos, direction.getOpposite(), sect)).canBeReplaced(context)) {
               return null;
            }
         }

         return (BlockState)((BlockState)this.defaultBlockState().setValue(FACING, direction.getOpposite())).setValue(SECTION, NineSection.CENTER);
      } else {
         return null;
      }
   }

   public List<ItemStack> getDrops(BlockState state, net.minecraft.world.level.storage.loot.LootParams.Builder builder) {
      return (List<ItemStack>)(state.getValue(SECTION) == NineSection.CENTER ? new ArrayList<>(Collections.singleton(this.asItem().getDefaultInstance())) : List.of());
   }

   public boolean getWeakChanges(BlockState state, LevelReader level, BlockPos pos) {
      return true;
   }

   public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity entity, ItemStack item) {
      super.setPlacedBy(level, pos, state, entity, item);
      NineSection thisSect = (NineSection)state.getValue(SECTION);

      for (NineSection sect : thisSect.getOtherValues()) {
         level.setBlockAndUpdate(thisSect.getRelative(pos, (Direction)state.getValue(FACING), sect), (BlockState)state.setValue(SECTION, sect));
      }
   }

   protected BlockState getBlockState(BlockState state, LevelReader level, BlockPos pos, NineSection otherSect) {
      return state.getValue(SECTION) == otherSect
         ? state
         : level.getBlockState(((NineSection)state.getValue(SECTION)).getRelative(pos, (Direction)state.getValue(FACING), otherSect));
   }

   public boolean canSurvive(BlockState state, LevelReader level, BlockPos pos, Either<Boolean, Direction> allCheckOrDir) {
      Direction facing = (Direction)state.getValue(FACING);
      if (allCheckOrDir.left().isPresent() && !(Boolean)allCheckOrDir.left().get() && state.getValue(SECTION) == NineSection.CENTER) {
         return level.getBlockState(pos.relative(facing.getOpposite())).isFaceSturdy(level, pos.relative(facing.getOpposite()), facing);
      } else {
         NineSection thisSect = (NineSection)state.getValue(SECTION);

         for (NineSection sect : allCheckOrDir.left().isPresent() && allCheckOrDir.left().get()
            ? Arrays.stream(NineSection.values()).toList()
            : thisSect.getOtherValues()) {
            if (!allCheckOrDir.right().isPresent() || thisSect.isRelative(sect, facing, (Direction)allCheckOrDir.right().get())) {
               BlockState other = level.getBlockState(thisSect.getRelative(pos, facing, sect));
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
      NineSection section = (NineSection)state.getValue(SECTION);
      if (section != NineSection.CENTER) {
         BlockPos blockpos = section.getRelative(pos, (Direction)state.getValue(FACING), NineSection.CENTER);
         BlockState blockstate = level.getBlockState(blockpos);
         if (blockstate.is(state.getBlock()) && blockstate.getValue(SECTION) == NineSection.CENTER) {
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
         } else if (state.getValue(SECTION) != NineSection.CENTER) {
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
         : (BlockState)super.mirror(state, mirror).setValue(SECTION, ((NineSection)state.getValue(SECTION)).getHorizontalNeighbor());
   }
}

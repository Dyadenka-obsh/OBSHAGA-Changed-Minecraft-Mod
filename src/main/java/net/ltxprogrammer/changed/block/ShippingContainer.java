package net.ltxprogrammer.changed.block;

import com.mojang.datafixers.util.Either;
import com.mojang.serialization.MapCodec;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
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
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

public class ShippingContainer extends HorizontalDirectionalBlock {
   public static final MapCodec<ShippingContainer> CODEC = MapCodec.unit(ShippingContainer::new);
   public static final EnumProperty<TwoXFourXTwoSection> SECTION = EnumProperty.create("section", TwoXFourXTwoSection.class);

   @Override
   protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
      return CODEC;
   }
   public static final VoxelShape SHAPE_FRAME = Shapes.or(
      Block.box(-31.0, 0.0, 0.0, 31.0, 2.0, 32.0),
      new VoxelShape[]{
         Block.box(-31.0, 30.0, 0.0, 31.0, 32.0, 32.0),
         Block.box(-31.0, 0.0, 0.0, 31.0, 32.0, 2.0),
         Block.box(-31.0, 0.0, 30.0, 31.0, 32.0, 32.0)
      }
   );
   public static final VoxelShape SHAPE_DOORS = Shapes.or(
      Block.box(-31.0, 2.0, 2.0, -29.0, 30.0, 30.0), Block.box(29.0, 2.0, 2.0, 31.0, 30.0, 30.0)
   );
   public static final VoxelShape INTERACTION_SHAPE = Block.box(-31.0, 0.0, 0.0, 31.0, 32.0, 32.0);
   public static final VoxelShape SHAPE_COLLISION_CLOSED = Shapes.or(SHAPE_FRAME, SHAPE_DOORS);
   private final VoxelShape shapeFrame;
   private final VoxelShape shapeCollisionClosed;

   public ShippingContainer() {
      super(Properties.of().sound(SoundType.METAL).requiresCorrectToolForDrops().strength(6.5F, 9.0F));
      this.registerDefaultState(
         (BlockState)((BlockState)((BlockState)this.stateDefinition.any()).setValue(FACING, Direction.NORTH))
            .setValue(SECTION, TwoXFourXTwoSection.FRONT_BOTTOM_MIDDLE_LEFT)
      );
      this.shapeFrame = SHAPE_FRAME;
      this.shapeCollisionClosed = SHAPE_COLLISION_CLOSED;
   }

   public VoxelShape getOcclusionShape(BlockState state, BlockGetter level, BlockPos pos) {
      VoxelShape shape = AbstractCustomShapeBlock.calculateShapes((Direction)state.getValue(FACING), this.shapeCollisionClosed);
      Vec3i offset = ((TwoXFourXTwoSection)state.getValue(SECTION))
         .getOffset((Direction)state.getValue(FACING), TwoXFourXTwoSection.FRONT_BOTTOM_MIDDLE_LEFT);
      return shape.move((double)offset.getX(), (double)offset.getY(), (double)offset.getZ());
   }

   public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
      return this.getOcclusionShape(state, level, pos);
   }

   public VoxelShape getVisualShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
      return this.getOcclusionShape(state, level, pos);
   }

   public VoxelShape getInteractionShape(BlockState state, BlockGetter level, BlockPos pos) {
      VoxelShape shape = AbstractCustomShapeBlock.calculateShapes((Direction)state.getValue(FACING), INTERACTION_SHAPE);
      Vec3i offset = ((TwoXFourXTwoSection)state.getValue(SECTION))
         .getOffset((Direction)state.getValue(FACING), TwoXFourXTwoSection.FRONT_BOTTOM_MIDDLE_LEFT);
      return shape.move((double)offset.getX(), (double)offset.getY(), (double)offset.getZ());
   }

   public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
      return this.getInteractionShape(state, level, pos);
   }

   public VoxelShape getBlockSupportShape(BlockState p_60581_, BlockGetter p_60582_, BlockPos p_60583_) {
      return Shapes.block();
   }

   @Nullable
   @Override
   public PathType getBlockPathType(BlockState state, BlockGetter level, BlockPos pos, @Nullable Mob mob) {
      return PathType.BLOCKED;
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
      if (blockpos.getY() < level.getMaxBuildHeight() - 2) {
         for (TwoXFourXTwoSection sect : TwoXFourXTwoSection.FRONT_BOTTOM_MIDDLE_LEFT.getOtherValues()) {
            if (!level.getBlockState(TwoXFourXTwoSection.FRONT_BOTTOM_MIDDLE_LEFT.getRelative(blockpos, direction.getOpposite(), sect)).canBeReplaced(context)) {
               return null;
            }
         }

         return (BlockState)((BlockState)this.defaultBlockState().setValue(FACING, direction.getOpposite()))
            .setValue(SECTION, TwoXFourXTwoSection.FRONT_BOTTOM_MIDDLE_LEFT);
      } else {
         return null;
      }
   }

   public List<ItemStack> getDrops(BlockState state, net.minecraft.world.level.storage.loot.LootParams.Builder builder) {
      return (List<ItemStack>)(state.getValue(SECTION) == TwoXFourXTwoSection.FRONT_BOTTOM_MIDDLE_LEFT
         ? new ArrayList<>(Collections.singleton(this.asItem().getDefaultInstance()))
         : List.of());
   }

   protected void spawnDestroyParticles(Level level, Player player, BlockPos blockpos, BlockState blockState) {
      if (blockState.getValue(SECTION) == TwoXFourXTwoSection.FRONT_BOTTOM_MIDDLE_LEFT) {
         super.spawnDestroyParticles(level, player, blockpos, blockState);
      }
   }

   public boolean getWeakChanges(BlockState state, LevelReader level, BlockPos pos) {
      return true;
   }

   public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity entity, ItemStack item) {
      super.setPlacedBy(level, pos, state, entity, item);
      TwoXFourXTwoSection thisSect = (TwoXFourXTwoSection)state.getValue(SECTION);

      for (TwoXFourXTwoSection sect : thisSect.getOtherValues()) {
         level.setBlock(thisSect.getRelative(pos, (Direction)state.getValue(FACING), sect), (BlockState)state.setValue(SECTION, sect), 18);
      }
   }

   protected BlockState getBlockState(BlockState state, LevelReader level, BlockPos pos, TwoXFourXTwoSection otherSect) {
      return state.getValue(SECTION) == otherSect
         ? state
         : level.getBlockState(((TwoXFourXTwoSection)state.getValue(SECTION)).getRelative(pos, (Direction)state.getValue(FACING), otherSect));
   }

   public boolean canSurvive(BlockState state, LevelReader level, BlockPos pos, Either<Boolean, Direction> allCheckOrDir) {
      if (allCheckOrDir.left().isPresent() && !(Boolean)allCheckOrDir.left().get() && state.getValue(SECTION) == TwoXFourXTwoSection.FRONT_BOTTOM_MIDDLE_LEFT) {
         return level.getBlockState(pos.below()).isFaceSturdy(level, pos.below(), Direction.UP);
      } else {
         TwoXFourXTwoSection thisSect = (TwoXFourXTwoSection)state.getValue(SECTION);

         for (TwoXFourXTwoSection sect : allCheckOrDir.left().isPresent() && allCheckOrDir.left().get()
            ? Arrays.stream(TwoXFourXTwoSection.values()).toList()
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
      TwoXFourXTwoSection section = (TwoXFourXTwoSection)state.getValue(SECTION);
      if (section != TwoXFourXTwoSection.FRONT_BOTTOM_MIDDLE_LEFT) {
         BlockPos blockpos = section.getRelative(pos, (Direction)state.getValue(FACING), TwoXFourXTwoSection.FRONT_BOTTOM_MIDDLE_LEFT);
         BlockState blockstate = level.getBlockState(blockpos);
         if (blockstate.is(state.getBlock()) && blockstate.getValue(SECTION) == TwoXFourXTwoSection.FRONT_BOTTOM_MIDDLE_LEFT) {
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
         } else if (state.getValue(SECTION) != TwoXFourXTwoSection.FRONT_BOTTOM_MIDDLE_LEFT) {
            dropResources(state, level, pos, null, player, player.getMainHandItem());
         }
      }

      return super.playerWillDestroy(level, pos, state, player);
   }

   public BlockState rotate(BlockState state, Rotation rotation) {
      return super.rotate(state, rotation);
   }
}

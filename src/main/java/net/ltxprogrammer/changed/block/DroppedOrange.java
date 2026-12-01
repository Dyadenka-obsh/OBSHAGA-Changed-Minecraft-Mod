package net.ltxprogrammer.changed.block;

import java.util.List;
import net.ltxprogrammer.changed.init.ChangedItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.OffsetType;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class DroppedOrange extends Block implements SimpleWaterloggedBlock {
   public static final IntegerProperty ORANGES = IntegerProperty.create("oranges", 1, 8);
   public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
   protected static final VoxelShape ONE_AABB = Block.box(6.5, 0.0, 6.5, 9.5, 2.0, 9.5);
   protected static final VoxelShape TWO_AABB = Block.box(4.5, 0.0, 4.5, 11.5, 2.0, 11.5);
   protected static final VoxelShape THREE_FOUR_AABB = Block.box(4.0, 0.0, 4.0, 12.0, 2.0, 12.0);
   protected static final VoxelShape FIVE_AABB = Block.box(3.5, 0.0, 3.5, 12.5, 2.0, 12.5);
   protected static final VoxelShape SIXPLUS_AABB = Block.box(3.5, 0.0, 3.5, 12.5, 4.0, 12.5);

   public DroppedOrange() {
      super(Properties.of().offsetType(OffsetType.XZ).sound(SoundType.WART_BLOCK).dynamicShape().instabreak());
      this.registerDefaultState((BlockState)((BlockState)((BlockState)this.stateDefinition.any()).setValue(ORANGES, 1)).setValue(WATERLOGGED, false));
   }

   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      super.createBlockStateDefinition(builder);
      builder.add(new Property[]{ORANGES, WATERLOGGED});
   }

   public List<ItemStack> getDrops(BlockState state, net.minecraft.world.level.storage.loot.LootParams.Builder builder) {
      return List.of(new ItemStack((ItemLike)ChangedItems.ORANGE.get(), (Integer)state.getValue(ORANGES)));
   }

   public void neighborChanged(BlockState blockState, Level level, BlockPos blockPos, Block source, BlockPos sourcePos, boolean simulate) {
      super.neighborChanged(blockState, level, blockPos, source, sourcePos, simulate);
      if (!blockState.canSurvive(level, blockPos)) {
         BlockEntity blockentity = blockState.hasBlockEntity() ? level.getBlockEntity(blockPos) : null;
         dropResources(blockState, level, blockPos, blockentity);
         level.removeBlock(blockPos, false);
      }
   }

   public VoxelShape getInteractionShape(BlockState state, BlockGetter level, BlockPos pos) {
      Vec3 vec3 = state.getOffset(level, pos);
      switch (state.getValue(ORANGES)) {
         case 1:
         default:
            return ONE_AABB.move(vec3.x, vec3.y, vec3.z);
         case 2:
            return TWO_AABB.move(vec3.x, vec3.y, vec3.z);
         case 3:
         case 4:
            return THREE_FOUR_AABB.move(vec3.x, vec3.y, vec3.z);
         case 5:
            return FIVE_AABB.move(vec3.x, vec3.y, vec3.z);
         case 6:
         case 7:
         case 8:
            return SIXPLUS_AABB.move(vec3.x, vec3.y, vec3.z);
      }
   }

   public VoxelShape getShape(BlockState blockState, BlockGetter blockGetter, BlockPos pos, CollisionContext context) {
      Vec3 vec3 = blockState.getOffset(blockGetter, pos);
      switch (blockState.getValue(ORANGES)) {
         case 1:
         default:
            return ONE_AABB.move(vec3.x, vec3.y, vec3.z);
         case 2:
            return TWO_AABB.move(vec3.x, vec3.y, vec3.z);
         case 3:
         case 4:
            return THREE_FOUR_AABB.move(vec3.x, vec3.y, vec3.z);
         case 5:
            return FIVE_AABB.move(vec3.x, vec3.y, vec3.z);
         case 6:
         case 7:
         case 8:
            return SIXPLUS_AABB.move(vec3.x, vec3.y, vec3.z);
      }
   }

   public boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
      return Block.canSupportCenter(level, pos.below(), Direction.UP);
   }

   public boolean canBeReplaced(BlockState state, BlockPlaceContext context) {
      return !context.isSecondaryUseActive() && context.getItemInHand().getItem() == this.asItem() && (Integer)state.getValue(ORANGES) < 8 || super.canBeReplaced(state, context);
   }

   public BlockState getStateForPlacement(BlockPlaceContext context) {
      BlockState blockstate = context.getLevel().getBlockState(context.getClickedPos());
      if (blockstate.is(this)) {
         return (BlockState)blockstate.cycle(ORANGES);
      } else {
         FluidState fluidstate = context.getLevel().getFluidState(context.getClickedPos());
         boolean flag = fluidstate.getType() == Fluids.WATER;
         return (BlockState)super.getStateForPlacement(context).setValue(WATERLOGGED, flag);
      }
   }

   public FluidState getFluidState(BlockState state) {
      return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
   }

   public BlockState updateShape(BlockState state, Direction direction, BlockState otherState, LevelAccessor level, BlockPos pos, BlockPos otherPos) {
      if ((Boolean)state.getValue(WATERLOGGED)) {
         level.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
      }

      return super.updateShape(state, direction, otherState, level, pos, otherPos);
   }
}

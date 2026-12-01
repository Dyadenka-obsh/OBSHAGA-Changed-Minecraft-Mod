package net.ltxprogrammer.changed.block;

import java.util.List;
import net.ltxprogrammer.changed.init.ChangedBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.SoundType;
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

public class CannedSoup extends Block implements SimpleWaterloggedBlock {
   public static final IntegerProperty CANS = IntegerProperty.create("cans", 1, 4);
   public static final VoxelShape ONE_AABB = Block.box(6.0, 0.0, 6.0, 10.0, 7.0, 10.0);
   public static final VoxelShape TWO_AABB = Block.box(3.0, 0.0, 3.0, 13.0, 7.0, 13.0);
   public static final VoxelShape THREE_AABB = Block.box(3.0, 0.0, 3.0, 13.0, 7.0, 13.0);
   public static final VoxelShape FOUR_AABB = Block.box(3.0, 0.0, 3.0, 13.0, 14.0, 13.0);
   public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;

   public CannedSoup() {
      super(Properties.of().offsetType(OffsetType.XZ).sound(SoundType.COPPER).strength(0.5F).dynamicShape());
      this.registerDefaultState((BlockState)((BlockState)((BlockState)this.stateDefinition.any()).setValue(CANS, 1)).setValue(WATERLOGGED, false));
   }

   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      super.createBlockStateDefinition(builder);
      builder.add(new Property[]{CANS, WATERLOGGED});
   }

   public List<ItemStack> getDrops(BlockState state, net.minecraft.world.level.storage.loot.LootParams.Builder builder) {
      return List.of(new ItemStack((ItemLike)ChangedBlocks.CANNED_SOUP.get(), (Integer)state.getValue(CANS)));
   }

   public VoxelShape shapeForState(BlockState state) {
      return switch (state.getValue(CANS)) {
         case 1 -> ONE_AABB;
         case 2 -> TWO_AABB;
         case 3 -> THREE_AABB;
         case 4 -> FOUR_AABB;
         default -> throw new IllegalStateException("Illegal BlockState");
      };
   }

   public VoxelShape getInteractionShape(BlockState state, BlockGetter level, BlockPos pos) {
      Vec3 vec3 = state.getOffset(level, pos);
      return this.shapeForState(state).move(vec3.x, vec3.y, vec3.z);
   }

   public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
      Vec3 vec3 = state.getOffset(level, pos);
      return this.shapeForState(state).move(vec3.x, vec3.y, vec3.z);
   }

   public boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
      return Block.canSupportCenter(level, pos.below(), Direction.UP);
   }

   public boolean canBeReplaced(BlockState state, BlockPlaceContext context) {
      return !context.isSecondaryUseActive() && context.getItemInHand().getItem() == this.asItem() && (Integer)state.getValue(CANS) < 4 || super.canBeReplaced(state, context);
   }

   public BlockState getStateForPlacement(BlockPlaceContext context) {
      BlockState blockstate = context.getLevel().getBlockState(context.getClickedPos());
      if (blockstate.is(this)) {
         return (BlockState)blockstate.cycle(CANS);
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

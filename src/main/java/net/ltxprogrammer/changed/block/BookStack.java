package net.ltxprogrammer.changed.block;

import java.util.List;
import net.ltxprogrammer.changed.init.ChangedItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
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
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class BookStack extends Block implements SimpleWaterloggedBlock {
   public static final IntegerProperty BOOKS = IntegerProperty.create("books", 1, 8);
   public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
   public static final VoxelShape ONE_AABB = Block.box(3.5, 0.0, 3.5, 12.5, 2.0, 12.5);
   public static final VoxelShape TWO_AABB = Block.box(3.5, 0.0, 3.5, 12.5, 4.0, 12.5);
   public static final VoxelShape THREE_AABB = Block.box(3.5, 0.0, 3.5, 12.5, 6.0, 12.5);
   public static final VoxelShape FOUR_AABB = Block.box(3.5, 0.0, 3.5, 12.5, 8.0, 12.5);
   public static final VoxelShape FIVE_AABB = Block.box(3.5, 0.0, 3.5, 12.5, 10.0, 12.5);
   public static final VoxelShape SIX_AABB = Block.box(3.5, 0.0, 3.5, 12.5, 12.0, 12.5);
   public static final VoxelShape SEVEN_AABB = Block.box(3.5, 0.0, 3.5, 12.5, 14.0, 12.5);
   public static final VoxelShape EIGHT_AABB = Block.box(3.5, 0.0, 3.5, 12.5, 16.0, 12.5);

   public BookStack(Properties properties) {
      super(properties.offsetType(OffsetType.XZ).dynamicShape());
      this.registerDefaultState((BlockState)((BlockState)((BlockState)this.stateDefinition.any()).setValue(BOOKS, 1)).setValue(WATERLOGGED, false));
   }

   public List<ItemStack> getDrops(BlockState state, net.minecraft.world.level.storage.loot.LootParams.Builder builder) {
      return List.of(new ItemStack((ItemLike)ChangedItems.LAB_BOOK.get(), (Integer)state.getValue(BOOKS)));
   }

   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      super.createBlockStateDefinition(builder);
      builder.add(new Property[]{BOOKS, WATERLOGGED});
   }

   public PushReaction getPistonPushReaction(BlockState p_52814_) {
      return PushReaction.DESTROY;
   }

   public void setPlacedBy(Level p_52749_, BlockPos p_52750_, BlockState p_52751_, LivingEntity p_52752_, ItemStack p_52753_) {
      super.setPlacedBy(p_52749_, p_52750_, p_52751_, p_52752_, p_52753_);
   }

   public RenderShape getRenderShape(BlockState p_54559_) {
      return super.getRenderShape(p_54559_);
   }

   public VoxelShape getOcclusionShape(BlockState p_54584_, BlockGetter p_54585_, BlockPos p_54586_) {
      return this.getInteractionShape(p_54584_, p_54585_, p_54586_);
   }

   public VoxelShape getCollisionShape(BlockState p_54577_, BlockGetter p_54578_, BlockPos p_54579_, CollisionContext p_54580_) {
      return this.getInteractionShape(p_54577_, p_54578_, p_54579_);
   }

   public VoxelShape getInteractionShape(BlockState state, BlockGetter level, BlockPos pos) {
      Vec3 vec3 = state.getOffset(level, pos);

      return (switch (state.getValue(BOOKS)) {
         case 1 -> ONE_AABB;
         case 2 -> TWO_AABB;
         case 3 -> THREE_AABB;
         case 4 -> FOUR_AABB;
         case 5 -> FIVE_AABB;
         case 6 -> SIX_AABB;
         case 7 -> SEVEN_AABB;
         case 8 -> EIGHT_AABB;
         default -> throw new IllegalStateException("Unexpected value: " + state.getValue(BOOKS));
      }).move(vec3.x, vec3.y, vec3.z);
   }

   public VoxelShape getShape(BlockState p_54561_, BlockGetter p_54562_, BlockPos p_54563_, CollisionContext p_54564_) {
      return this.getInteractionShape(p_54561_, p_54562_, p_54563_);
   }

   public boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
      BlockState belowState = level.getBlockState(pos.below());
      return belowState.is(this) && belowState.getValue(BOOKS) == 8 ? true : Block.canSupportCenter(level, pos.below(), Direction.UP);
   }

   public boolean canBeReplaced(BlockState state, BlockPlaceContext context) {
      return !context.isSecondaryUseActive() && context.getItemInHand().getItem() == this.asItem() && (Integer)state.getValue(BOOKS) < 8 || super.canBeReplaced(state, context);
   }

   public BlockState getStateForPlacement(BlockPlaceContext context) {
      BlockState blockstate = context.getLevel().getBlockState(context.getClickedPos());
      if (blockstate.is(this)) {
         return (BlockState)blockstate.cycle(BOOKS);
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

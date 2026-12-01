package net.ltxprogrammer.changed.block;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import net.ltxprogrammer.changed.entity.LatexTypeOld;
import net.ltxprogrammer.changed.init.ChangedBlocks;
import net.ltxprogrammer.changed.item.AbstractLatexItem;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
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
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class ErlenmeyerFlask extends Block implements SimpleWaterloggedBlock {
   public static final EnumProperty<LatexTypeOld> FILLED = EnumProperty.create("filled", LatexTypeOld.class);
   public static final VoxelShape AABB = Block.box(4.0, 0.0, 4.0, 12.0, 11.0, 12.0);
   public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;

   public ErlenmeyerFlask() {
      super(Properties.of().offsetType(OffsetType.XZ).sound(SoundType.GLASS).instabreak().dynamicShape());
      this.registerDefaultState((BlockState)((BlockState)((BlockState)this.stateDefinition.any()).setValue(FILLED, LatexTypeOld.NEUTRAL)).setValue(WATERLOGGED, false));
   }

   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      super.createBlockStateDefinition(builder);
      builder.add(new Property[]{FILLED, WATERLOGGED});
   }

   public List<ItemStack> getDrops(BlockState state, net.minecraft.world.level.storage.loot.LootParams.Builder builder) {
      List<ItemStack> items = new ArrayList<>();
      items.add(new ItemStack(this.asItem()));
      LatexTypeOld type = (LatexTypeOld)state.getValue(FILLED);
      if (type == LatexTypeOld.NEUTRAL) {
         return items;
      } else {
         items.add(new ItemStack((ItemLike)type.goo.get()));
         return items;
      }
   }

   protected static LatexTypeOld findTypeFromGooItem(AbstractLatexItem goo) {
      return Arrays.stream(LatexTypeOld.values()).filter(type -> type.goo.get() == goo).findFirst().orElse(null);
   }

   @Override
   protected net.minecraft.world.ItemInteractionResult useItemOn(
      ItemStack itemInHand, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hitResult
   ) {
      if (state.getValue(FILLED) == LatexTypeOld.NEUTRAL && itemInHand.getItem() instanceof AbstractLatexItem goo && findTypeFromGooItem(goo) != null) {
         if (!player.isCreative()) {
            itemInHand.shrink(1);
         }

         level.setBlockAndUpdate(pos, state.setValue(FILLED, findTypeFromGooItem(goo)));
         return net.minecraft.world.ItemInteractionResult.sidedSuccess(level.isClientSide);
      } else if (state.getValue(FILLED) != LatexTypeOld.NEUTRAL) {
         if (!player.isCreative()) {
            player.addItem(new ItemStack(state.getValue(FILLED).goo.get()));
         }

         level.setBlockAndUpdate(pos, state.setValue(FILLED, LatexTypeOld.NEUTRAL));
         return net.minecraft.world.ItemInteractionResult.sidedSuccess(level.isClientSide);
      } else {
         return super.useItemOn(itemInHand, state, level, pos, player, hand, hitResult);
      }
   }

   public VoxelShape getInteractionShape(BlockState state, BlockGetter level, BlockPos pos) {
      Vec3 vec3 = state.getOffset(level, pos);
      return AABB.move(vec3.x, vec3.y, vec3.z);
   }

   public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
      Vec3 vec3 = state.getOffset(level, pos);
      return AABB.move(vec3.x, vec3.y, vec3.z);
   }

   public boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
      return Block.canSupportCenter(level, pos.below(), Direction.UP);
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

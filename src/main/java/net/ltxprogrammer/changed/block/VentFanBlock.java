package net.ltxprogrammer.changed.block;

import com.mojang.serialization.MapCodec;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.ltxprogrammer.changed.init.ChangedDamageSources;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.Property;

public class VentFanBlock extends DirectionalBlock {
   public static final MapCodec<VentFanBlock> CODEC = MapCodec.unit(VentFanBlock::new);
   public static final BooleanProperty POWERED = BlockStateProperties.POWERED;

   @Override
   protected MapCodec<? extends DirectionalBlock> codec() {
      return CODEC;
   }

   public VentFanBlock() {
      super(Properties.of().requiresCorrectToolForDrops().sound(SoundType.COPPER).strength(3.0F, 5.0F));
      this.registerDefaultState((BlockState)((BlockState)((BlockState)this.stateDefinition.any()).setValue(FACING, Direction.SOUTH)).setValue(POWERED, Boolean.FALSE));
   }

   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      builder.add(new Property[]{FACING, POWERED});
   }

   public BlockState getStateForPlacement(BlockPlaceContext context) {
      return (BlockState)this.defaultBlockState().setValue(FACING, context.getNearestLookingDirection().getOpposite());
   }

   public void onPlace(BlockState state, Level level, BlockPos pos, BlockState otherState, boolean flag) {
      if (!otherState.is(state.getBlock())) {
         boolean wantOn = level.getBestNeighborSignal(pos) > 0;
         if (wantOn != (Boolean)state.getValue(POWERED)) {
            level.setBlockAndUpdate(pos, (BlockState)state.setValue(POWERED, wantOn));
         }
      }
   }

   public void stepOn(Level level, BlockPos blockPos, BlockState state, Entity entity) {
      super.stepOn(level, blockPos, state, entity);
      if (state.getValue(FACING) == Direction.UP && (Boolean)state.getValue(POWERED)) {
         entity.hurt(ChangedDamageSources.FAN.source(entity.level().registryAccess()), 1.0F);
      }
   }

   public List<ItemStack> getDrops(BlockState state, net.minecraft.world.level.storage.loot.LootParams.Builder builder) {
      return new ArrayList<>(Collections.singleton(this.asItem().getDefaultInstance()));
   }

   public boolean getWeakChanges(BlockState state, LevelReader level, BlockPos pos) {
      return true;
   }

   public void neighborChanged(BlockState state, Level level, BlockPos pos, Block source, BlockPos sourcePos, boolean flag) {
      boolean wantOn = level.getBestNeighborSignal(pos) > 0;
      if (wantOn != (Boolean)state.getValue(POWERED)) {
         level.setBlockAndUpdate(pos, (BlockState)state.setValue(POWERED, wantOn));
      }

      super.neighborChanged(state, level, pos, source, sourcePos, flag);
   }

   public BlockState rotate(BlockState state, Rotation rotation) {
      return (BlockState)state.setValue(FACING, rotation.rotate((Direction)state.getValue(FACING)));
   }

   public BlockState mirror(BlockState state, Mirror mirror) {
      return state.rotate(mirror.getRotation((Direction)state.getValue(FACING)));
   }
}

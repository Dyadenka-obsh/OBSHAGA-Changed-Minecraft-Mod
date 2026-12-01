package net.ltxprogrammer.changed.block;

import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import net.ltxprogrammer.changed.block.entity.GasCanisterBlockEntity;
import net.ltxprogrammer.changed.fluid.Gas;
import net.ltxprogrammer.changed.init.ChangedBlockEntities;
import net.ltxprogrammer.changed.item.GasCanister;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

public class FluidCanisterBlock extends AbstractCustomShapeTallEntityBlock implements SimpleWaterloggedBlock {
   public static final BooleanProperty OPEN = BlockStateProperties.OPEN;
   public static final VoxelShape SHAPE_WHOLE = Block.box(4.0, 0.0, 4.0, 12.0, 28.0, 12.0);
   @Nullable
   private final Supplier<? extends Gas> gas;
   private FluidState stateOpen;
   private FluidState stateClosed;
   public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;

   private void maybeInitializeFluidStates() {
      if (this.stateOpen == null) {
         this.stateOpen = this.gas != null ? this.gas.get().getSource(false) : Fluids.EMPTY.defaultFluidState();
      }

      if (this.stateClosed == null) {
         this.stateClosed = Fluids.EMPTY.defaultFluidState();
      }
   }

   public FluidCanisterBlock(@Nullable Supplier<? extends Gas> gas) {
      super(Properties.of().sound(SoundType.METAL).strength(0.7F));
      this.registerDefaultState(
         this.stateDefinition.any().setValue(HALF, DoubleBlockHalf.LOWER).setValue(OPEN, false).setValue(WATERLOGGED, false)
      );
      this.gas = gas;
   }

   @Override
   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      super.createBlockStateDefinition(builder);
      builder.add(OPEN, WATERLOGGED);
   }

   @Override
   public void setPlacedBy(Level level, BlockPos pos, BlockState state, LivingEntity entity, ItemStack stack) {
      BlockPos abovePos = pos.above();
      level.setBlockAndUpdate(
         abovePos,
         this.defaultBlockState().setValue(HALF, DoubleBlockHalf.UPPER).setValue(FACING, state.getValue(FACING))
            .setValue(WATERLOGGED, AbstractCustomShapeTallBlock.shouldWaterlog(level, abovePos))
      );
      if (stack.getItem() instanceof GasCanister) {
         if (level.getBlockEntity(state.getValue(HALF) == DoubleBlockHalf.LOWER ? pos : pos.below()) instanceof GasCanisterBlockEntity lBlockEntity) {
            if (level.getBlockEntity(state.getValue(HALF) == DoubleBlockHalf.LOWER ? pos.above() : pos) instanceof GasCanisterBlockEntity uBlockEntity) {
               lBlockEntity.setUsage(stack.getDamageValue());
               uBlockEntity.setUsage(stack.getDamageValue());
            }
         }
      }
   }

   @Nullable
   @Override
   public BlockState getStateForPlacement(BlockPlaceContext context) {
      BlockState state = super.getStateForPlacement(context);
      return state != null && state.is(this)
         ? state.setValue(WATERLOGGED, AbstractCustomShapeTallBlock.shouldWaterlog(context.getLevel(), context.getClickedPos()))
         : state;
   }

   @Override
   public List<ItemStack> getDrops(BlockState state, LootParams.Builder builder) {
      BlockEntity blockEntity = builder.getOptionalParameter(LootContextParams.BLOCK_ENTITY);
      GasCanisterBlockEntity canisterEntity = blockEntity instanceof GasCanisterBlockEntity ? (GasCanisterBlockEntity)blockEntity : null;
      return super.getDrops(state, builder).stream().peek(itemStack -> {
         if (canisterEntity != null && itemStack.getItem() instanceof GasCanister) {
            itemStack.setDamageValue(canisterEntity.getUsage());
         }
      }).collect(Collectors.toList());
   }

   @Override
   public RenderShape getRenderShape(BlockState state) {
      return RenderShape.MODEL;
   }

   @Override
   public VoxelShape getInteractionShape(BlockState state, BlockGetter level, BlockPos pos) {
      return state.getValue(HALF) == DoubleBlockHalf.UPPER ? SHAPE_WHOLE.move(0.0, -1.0, 0.0) : SHAPE_WHOLE;
   }

   @Nullable
   @Override
   public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
      return new GasCanisterBlockEntity(pos, state);
   }

   @Override
   public boolean stateHasBlockEntity(BlockState blockState) {
      return true;
   }

   @Override
   protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
      if (state.getValue(HALF) != DoubleBlockHalf.LOWER && !state.getValue(WATERLOGGED)) {
         Optional<GasCanisterBlockEntity> beBottom = level.getBlockEntity(
            state.getValue(HALF) == DoubleBlockHalf.LOWER ? pos : pos.below(), (BlockEntityType<GasCanisterBlockEntity>)ChangedBlockEntities.GAS_CANISTER.get()
         );
         Optional<GasCanisterBlockEntity> beTop = level.getBlockEntity(
            state.getValue(HALF) == DoubleBlockHalf.LOWER ? pos.above() : pos, (BlockEntityType<GasCanisterBlockEntity>)ChangedBlockEntities.GAS_CANISTER.get()
         );
         if (!beBottom.isEmpty() && !beTop.isEmpty()) {
            if (beTop.get().getUsage() < 800 && !state.getValue(OPEN)) {
               AbstractCustomShapeTallBlock.getLowerHalf(
                  state,
                  pos,
                  lowerPos -> level.setBlockAndUpdate(
                        lowerPos,
                        state.setValue(HALF, DoubleBlockHalf.LOWER).setValue(OPEN, true)
                           .setValue(WATERLOGGED, AbstractCustomShapeTallBlock.shouldWaterlog(level, lowerPos))
                     )
               );
               AbstractCustomShapeTallBlock.getUpperHalf(
                  state,
                  pos,
                  upperPos -> level.setBlockAndUpdate(
                        upperPos,
                        state.setValue(HALF, DoubleBlockHalf.UPPER).setValue(OPEN, true)
                           .setValue(WATERLOGGED, AbstractCustomShapeTallBlock.shouldWaterlog(level, upperPos))
                     )
               );
               level.scheduleTick(state.getValue(HALF) == DoubleBlockHalf.LOWER ? pos.above() : pos, this, 1);
               return InteractionResult.sidedSuccess(level.isClientSide);
            } else if (state.getValue(OPEN)) {
               AbstractCustomShapeTallBlock.getLowerHalf(
                  state,
                  pos,
                  lowerPos -> level.setBlockAndUpdate(
                        lowerPos,
                        state.setValue(HALF, DoubleBlockHalf.LOWER).setValue(OPEN, false)
                           .setValue(WATERLOGGED, AbstractCustomShapeTallBlock.shouldWaterlog(level, lowerPos))
                     )
               );
               AbstractCustomShapeTallBlock.getUpperHalf(
                  state,
                  pos,
                  upperPos -> level.setBlockAndUpdate(
                        upperPos,
                        state.setValue(HALF, DoubleBlockHalf.UPPER).setValue(OPEN, false)
                           .setValue(WATERLOGGED, AbstractCustomShapeTallBlock.shouldWaterlog(level, upperPos))
                     )
               );
               return InteractionResult.sidedSuccess(level.isClientSide);
            } else {
               return super.useWithoutItem(state, level, pos, player, hitResult);
            }
         } else {
            return super.useWithoutItem(state, level, pos, player, hitResult);
         }
      } else {
         return super.useWithoutItem(state, level, pos, player, hitResult);
      }
   }

   @Override
   public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
      super.tick(state, level, pos, random);
      if (state.getValue(HALF) != DoubleBlockHalf.LOWER && !state.getValue(WATERLOGGED)) {
         Optional<GasCanisterBlockEntity> beBottom = level.getBlockEntity(
            state.getValue(HALF) == DoubleBlockHalf.LOWER ? pos : pos.below(), (BlockEntityType<GasCanisterBlockEntity>)ChangedBlockEntities.GAS_CANISTER.get()
         );
         Optional<GasCanisterBlockEntity> beTop = level.getBlockEntity(
            state.getValue(HALF) == DoubleBlockHalf.LOWER ? pos.above() : pos, (BlockEntityType<GasCanisterBlockEntity>)ChangedBlockEntities.GAS_CANISTER.get()
         );
         if (!beBottom.isEmpty() && !beTop.isEmpty()) {
            if (beTop.get().getUsage() >= 800 && state.getValue(OPEN)) {
               AbstractCustomShapeTallBlock.getLowerHalf(
                  state,
                  pos,
                  lowerPos -> level.setBlockAndUpdate(
                        lowerPos,
                        state.setValue(HALF, DoubleBlockHalf.LOWER).setValue(OPEN, false)
                           .setValue(WATERLOGGED, AbstractCustomShapeTallBlock.shouldWaterlog(level, lowerPos))
                     )
               );
               AbstractCustomShapeTallBlock.getUpperHalf(
                  state,
                  pos,
                  upperPos -> level.setBlockAndUpdate(
                        upperPos,
                        state.setValue(HALF, DoubleBlockHalf.UPPER).setValue(OPEN, false)
                           .setValue(WATERLOGGED, AbstractCustomShapeTallBlock.shouldWaterlog(level, upperPos))
                     )
               );
            } else if (beTop.get().getUsage() < 800 && state.getValue(OPEN)) {
               int usage = beTop.get().getUsage() + 1;
               beTop.get().setUsage(usage);
               beBottom.get().setUsage(usage);
               level.scheduleTick(state.getValue(HALF) == DoubleBlockHalf.LOWER ? pos.above() : pos, this, 1);
            }
         }
      }
   }

   @Override
   public FluidState getFluidState(BlockState blockState) {
      this.maybeInitializeFluidStates();
      if (blockState.getValue(WATERLOGGED)) {
         return Fluids.WATER.getSource(false);
      } else {
         return blockState.getValue(OPEN) ? this.stateOpen : this.stateClosed;
      }
   }

   @Override
   public boolean onDestroyedByPlayer(BlockState state, Level level, BlockPos pos, Player player, boolean willHarvest, FluidState fluid) {
      this.maybeInitializeFluidStates();
      return super.onDestroyedByPlayer(state, level, pos, player, willHarvest, state.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : this.stateClosed);
   }

   @Override
   public BlockState updateShape(BlockState state, Direction direction, BlockState otherState, LevelAccessor level, BlockPos pos, BlockPos otherPos) {
      if (state.getValue(OPEN) && this.gas != null) {
         level.scheduleTick(pos, this.gas.get(), this.gas.get().getTickDelay(level));
         level.scheduleTick(state.getValue(HALF) == DoubleBlockHalf.LOWER ? pos.above() : pos.below(), this.gas.get(), this.gas.get().getTickDelay(level));
      }

      if (state.getValue(WATERLOGGED)) {
         level.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
      }

      return super.updateShape(state, direction, otherState, level, pos, otherPos);
   }
}

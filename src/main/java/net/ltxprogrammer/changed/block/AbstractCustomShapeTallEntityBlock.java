package net.ltxprogrammer.changed.block;

import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public abstract class AbstractCustomShapeTallEntityBlock extends AbstractCustomShapeEntityBlock implements PartialEntityBlock {
   public static final EnumProperty<DoubleBlockHalf> HALF = BlockStateProperties.DOUBLE_BLOCK_HALF;

   public AbstractCustomShapeTallEntityBlock(Properties properties) {
      super(properties);
      this.registerDefaultState((BlockState)((BlockState)this.stateDefinition.any()).setValue(HALF, DoubleBlockHalf.LOWER));
   }

   public RenderShape getRenderShape(BlockState p_54559_) {
      return p_54559_.getValue(HALF) == DoubleBlockHalf.LOWER ? RenderShape.MODEL : RenderShape.INVISIBLE;
   }

   public void setPlacedBy(Level p_52872_, BlockPos p_52873_, BlockState p_52874_, LivingEntity p_52875_, ItemStack p_52876_) {
      BlockPos blockpos = p_52873_.above();
      p_52872_.setBlock(
         blockpos, (BlockState)((BlockState)this.defaultBlockState().setValue(HALF, DoubleBlockHalf.UPPER)).setValue(FACING, (Direction)p_52874_.getValue(FACING)), 3
      );
   }

   @Nullable
   @Override
   public BlockState getStateForPlacement(BlockPlaceContext p_52863_) {
      BlockPos blockpos = p_52863_.getClickedPos();
      Level level = p_52863_.getLevel();
      return blockpos.getY() < level.getMaxBuildHeight() - 1 && level.getBlockState(blockpos.above()).canBeReplaced(p_52863_) ? super.getStateForPlacement(p_52863_) : null;
   }

   @Override
   protected void createBlockStateDefinition(Builder<Block, BlockState> p_52901_) {
      super.createBlockStateDefinition(p_52901_);
      p_52901_.add(new Property[]{HALF});
   }

   public boolean canSurvive(BlockState p_52887_, LevelReader p_52888_, BlockPos p_52889_) {
      if (p_52887_.getValue(HALF) != DoubleBlockHalf.UPPER) {
         return super.canSurvive(p_52887_, p_52888_, p_52889_);
      } else {
         BlockState blockstate = p_52888_.getBlockState(p_52889_.below());
         return p_52887_.getBlock() != this
            ? super.canSurvive(p_52887_, p_52888_, p_52889_)
            : blockstate.is(this) && blockstate.getValue(HALF) == DoubleBlockHalf.LOWER;
      }
   }

   public static void placeAt(LevelAccessor p_153174_, BlockState p_153175_, BlockPos p_153176_, int p_153177_) {
      BlockPos blockpos = p_153176_.above();
      p_153174_.setBlock(p_153176_, (BlockState)p_153175_.setValue(HALF, DoubleBlockHalf.LOWER), p_153177_);
      p_153174_.setBlock(blockpos, (BlockState)p_153175_.setValue(HALF, DoubleBlockHalf.UPPER), p_153177_);
   }

   public boolean canDropFromExplosion(BlockState state, BlockGetter level, BlockPos pos, Explosion explosion) {
      return state.getValue(HALF) != DoubleBlockHalf.UPPER && super.canDropFromExplosion(state, level, pos, explosion);
   }

   @Override
   public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState blockState, Player player) {
      BlockPos otherPos = blockState.getValue(HALF) == DoubleBlockHalf.LOWER ? pos.above() : pos.below();
      BlockState otherState = level.getBlockState(otherPos);
      if (!level.isClientSide && player.isCreative()) {
         AbstractCustomShapeTallBlock.preventCreativeDropFromBottomPart(level, pos, blockState, player);
      }

      level.setBlockAndUpdate(
         otherPos,
         otherState.hasProperty(BlockStateProperties.WATERLOGGED) && otherState.getValue(BlockStateProperties.WATERLOGGED)
            ? Blocks.WATER.defaultBlockState()
            : Blocks.AIR.defaultBlockState()
      );
      return super.playerWillDestroy(level, pos, blockState, player);
   }

   public VoxelShape getOcclusionShape(BlockState p_60578_, BlockGetter p_60579_, BlockPos p_60580_) {
      return Shapes.empty();
   }

   public VoxelShape getCollisionShape(BlockState p_54577_, BlockGetter p_54578_, BlockPos p_54579_, CollisionContext p_54580_) {
      return this.getInteractionShape(p_54577_, p_54578_, p_54579_);
   }

   public VoxelShape getInteractionShape(BlockState p_60547_, BlockGetter p_60548_, BlockPos p_60549_) {
      return p_60547_.getValue(HALF) == DoubleBlockHalf.LOWER
         ? Block.box(0.0, 0.0, 0.0, 16.0, 32.0, 16.0)
         : Block.box(0.0, -16.0, 0.0, 16.0, 16.0, 16.0);
   }

   public VoxelShape getShape(BlockState p_54561_, BlockGetter p_54562_, BlockPos p_54563_, CollisionContext p_54564_) {
      return this.getInteractionShape(p_54561_, p_54562_, p_54563_);
   }
}

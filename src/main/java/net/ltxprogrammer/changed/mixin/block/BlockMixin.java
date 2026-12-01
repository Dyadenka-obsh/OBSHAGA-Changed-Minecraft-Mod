package net.ltxprogrammer.changed.mixin.block;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import java.util.Optional;
import net.ltxprogrammer.changed.client.LatexCoveredBlocksRenderer;
import net.ltxprogrammer.changed.init.ChangedTags;
import net.ltxprogrammer.changed.world.LatexCoverGetter;
import net.ltxprogrammer.changed.world.LatexCoverState;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.neoforged.neoforge.common.extensions.IBlockExtension;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({Block.class})
public abstract class BlockMixin extends BlockBehaviour implements ItemLike, IBlockExtension {
   private BlockMixin(Properties p_60452_) {
      super(p_60452_);
   }

   @Inject(
      method = {"fallOn"},
      at = {@At("HEAD")},
      cancellable = true
   )
   public void fallOn(Level level, BlockState state, BlockPos blockPos, Entity entity, float distance, CallbackInfo callbackInfo) {
      if (state.getFluidState().is(ChangedTags.Fluids.LATEX)) {
         callbackInfo.cancel();
      }
   }

   @WrapMethod(
      method = {"shouldRenderFace"}
   )
   private static boolean shouldRenderLatexFace(
      BlockState blockState, BlockGetter level, BlockPos blockPos, Direction normal, BlockPos neighborBlockPos, Operation<Boolean> original
   ) {
      Optional<LatexCoverGetter> coverGetterOpt = LatexCoveredBlocksRenderer.getLatexCoverStateGetter();
      if (coverGetterOpt.isEmpty()) {
         return (Boolean)original.call(new Object[]{blockState, level, blockPos, normal, neighborBlockPos});
      } else {
         LatexCoverGetter coverGetter = coverGetterOpt.get();
         LatexCoverState localCoverState = coverGetter.getLatexCover(blockPos);
         Block occlusionBlock = localCoverState.getType().getBlock();
         if (occlusionBlock == null) {
            return (Boolean)original.call(new Object[]{blockState, level, blockPos, normal, neighborBlockPos});
         } else {
            LatexCoverState neighborCoverState = coverGetter.getLatexCover(neighborBlockPos);
            BlockState neighborBlockState = coverGetter.getBlockState(neighborBlockPos);
            if (neighborCoverState.canOcclude(level, neighborBlockPos, localCoverState, blockPos) && neighborBlockState.isAir() && blockState.isAir()) {
               return false;
            } else {
               BlockState occlusionReference = occlusionBlock.defaultBlockState();
               return (Boolean)original.call(new Object[]{occlusionReference, level, blockPos, normal, neighborBlockPos});
            }
         }
      }
   }
}

package net.ltxprogrammer.changed.entity.ai;

import net.ltxprogrammer.changed.entity.beast.AbstractDarkLatexEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.MoveToBlockGoal;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.gameevent.GameEvent.Context;
import net.neoforged.neoforge.common.Tags.Blocks;

public class DarkLatexCaveTorchingGoal extends MoveToBlockGoal {
   private static final int TIME_LIMIT_TO_PATHFIND = 100;
   public final AbstractDarkLatexEntity entity;
   public final Level level;
   protected boolean placed = false;

   public DarkLatexCaveTorchingGoal(AbstractDarkLatexEntity entity, double speedModifier, int searchRange, int verticalSearchRange) {
      super(entity, speedModifier, searchRange, verticalSearchRange);
      this.entity = entity;
      this.level = entity.level();
   }

   protected int nextStartTick(PathfinderMob mob) {
      return 30;
   }

   public double acceptedDistance() {
      return 2.0;
   }

   public boolean canUse() {
      if (this.entity.getTarget() != null) {
         return false;
      } else {
         DarkLatexInventory inventory = this.entity.getInventory();
         if (inventory == null) {
            return false;
         } else if (this.entity.getCurrentFavor() != DarkLatexFavor.CAVING) {
            return false;
         } else {
            return !this.entity.getOffhandItem().is(Items.TORCH) ? false : super.canUse();
         }
      }
   }

   public boolean canContinueToUse() {
      if (this.entity.getTarget() != null) {
         return false;
      } else if (this.entity.getCurrentFavor() != DarkLatexFavor.CAVING) {
         return false;
      } else {
         return !this.entity.getOffhandItem().is(Items.TORCH) ? false : this.tryTicks <= 100 && super.canContinueToUse();
      }
   }

   protected boolean isValidTarget(LevelReader level, BlockPos blockPos) {
      if (!level.isEmptyBlock(blockPos.above())) {
         return false;
      } else {
         return !level.getBlockState(blockPos).is(Blocks.STONES) && !level.getBlockState(blockPos).is(BlockTags.DIRT)
            ? false
            : level.getRawBrightness(blockPos.above(), level.getSkyDarken() + 2) < 3;
      }
   }

   public void start() {
      super.start();
      this.placed = false;
   }

   public void tick() {
      super.tick();
      if (this.isReachedTarget() && !this.placed) {
         BlockPos torchPos = this.blockPos.above();
         this.entity.swing(InteractionHand.OFF_HAND);
         this.level.setBlockAndUpdate(torchPos, net.minecraft.world.level.block.Blocks.TORCH.defaultBlockState());
         this.entity.getOffhandItem().shrink(1);
         SoundType soundtype = net.minecraft.world.level.block.Blocks.TORCH.defaultBlockState().getSoundType(this.level, torchPos, this.entity);
         this.level
            .playSound(this.entity, torchPos, soundtype.getPlaceSound(), SoundSource.BLOCKS, (soundtype.getVolume() + 1.0F) / 2.0F, soundtype.getPitch() * 0.8F);
         this.level.gameEvent(GameEvent.BLOCK_PLACE, torchPos, Context.of(this.entity, net.minecraft.world.level.block.Blocks.TORCH.defaultBlockState()));
         this.placed = true;
         this.nextStartTick = 10;
      }
   }
}

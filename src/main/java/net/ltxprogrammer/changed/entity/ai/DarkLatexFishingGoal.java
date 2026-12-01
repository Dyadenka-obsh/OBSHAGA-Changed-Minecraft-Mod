package net.ltxprogrammer.changed.entity.ai;

import java.util.stream.Stream;
import net.ltxprogrammer.changed.entity.beast.AbstractDarkLatexEntity;
import net.ltxprogrammer.changed.util.LevelUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.core.Direction.Plane;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.MoveToBlockGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.LootParams.Builder;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.Tags.Items;

public class DarkLatexFishingGoal extends MoveToBlockGoal {
   private static final int WATER_CHECK_SEARCH_HORIZONTAL = 8;
   private static final int WATER_CHECK_SEARCH_VERTICAL = 4;
   private static final int TIME_LIMIT_TO_PATHFIND = 100;
   public final AbstractDarkLatexEntity entity;
   public final Level level;
   private BlockPos targetWaterSurface = BlockPos.ZERO;
   protected int hookOutDuration = 0;
   protected int idleDuration = 0;

   public DarkLatexFishingGoal(AbstractDarkLatexEntity entity, double speedModifier, int searchRange, int verticalSearchRange) {
      super(entity, speedModifier, searchRange, verticalSearchRange);
      this.entity = entity;
      this.level = entity.level();
   }

   protected int nextStartTick(PathfinderMob mob) {
      return 40;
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
         } else if (this.entity.getCurrentFavor() != DarkLatexFavor.FISHING) {
            return false;
         } else {
            return !this.entity.getMainHandItem().is(Items.TOOLS_FISHING_ROD) ? false : super.canUse();
         }
      }
   }

   public boolean canContinueToUse() {
      if (this.entity.getTarget() != null) {
         return false;
      } else if (this.entity.getCurrentFavor() != DarkLatexFavor.FISHING) {
         return false;
      } else if (!this.entity.getMainHandItem().is(Items.TOOLS_FISHING_ROD)) {
         return false;
      } else {
         return !this.isValidWaterSurface(this.level, this.targetWaterSurface) ? false : this.tryTicks <= 100 && super.canContinueToUse();
      }
   }

   protected boolean findNearestBlock() {
      if (!super.findNearestBlock()) {
         return false;
      } else {
         BlockPos blockpos = this.blockPos;
         MutableBlockPos blockpos$mutableblockpos = new MutableBlockPos();

         for (int y = 0; y <= 4; y = y > 0 ? -y : 1 - y) {
            for (int r = 0; r < 8; r++) {
               for (int x = 0; x <= r; x = x > 0 ? -x : 1 - x) {
                  for (int z = x < r && x > -r ? r : 0; z <= r; z = z > 0 ? -z : 1 - z) {
                     blockpos$mutableblockpos.setWithOffset(blockpos, x, y - 1, z);
                     if (this.mob.isWithinRestriction(blockpos$mutableblockpos) && this.isValidWaterSurface(this.mob.level(), blockpos$mutableblockpos)) {
                        this.targetWaterSurface = blockpos$mutableblockpos;
                        return true;
                     }
                  }
               }
            }
         }

         return false;
      }
   }

   protected boolean isValidWaterSurface(LevelReader level, BlockPos blockPos) {
      if (blockPos.getX() == this.blockPos.getX() && blockPos.getZ() == this.blockPos.getZ()) {
         return false;
      } else {
         BlockState blockState = level.getBlockState(blockPos);
         if (!blockState.is(Blocks.WATER)) {
            return false;
         } else if (!level.isEmptyBlock(blockPos.above())) {
            return false;
         } else {
            return !level.isEmptyBlock(blockPos.above().above())
               ? false
               : Stream.concat(
                     LevelUtil.getBlocksInLine(this.blockPos.above(), blockPos.above(), 0.25F),
                     LevelUtil.getBlocksInLine(this.blockPos.above().above(), blockPos.above().above(), 0.25F)
                  )
                  .allMatch(
                     tracePos -> tracePos.getX() == this.blockPos.getX() && tracePos.getZ() == this.blockPos.getZ() ? true : level.isEmptyBlock(tracePos)
                  );
         }
      }
   }

   protected boolean isValidTarget(LevelReader level, BlockPos blockPos) {
      if (!level.isEmptyBlock(blockPos.above())) {
         return false;
      } else if (!level.isEmptyBlock(blockPos.above().above())) {
         return false;
      } else {
         return !level.getBlockState(blockPos).isFaceSturdy(level, blockPos, Direction.UP) ? false : Plane.HORIZONTAL.stream().anyMatch(direction -> {
            BlockPos neighborPos = blockPos.relative(direction);
            BlockState neighbor = level.getBlockState(neighborPos);
            return neighbor.isAir() || neighbor.is(Blocks.WATER);
         });
      }
   }

   public void start() {
      super.start();
      this.hookOutDuration = 0;
      this.idleDuration = 0;
   }

   public void tick() {
      super.tick();
      if (this.isReachedTarget()) {
         this.tryTicks = 0;
         if (this.idleDuration <= 0 && this.hookOutDuration <= 0) {
            this.startFishing();
         }

         if (this.hookOutDuration >= 160) {
            this.retrieveCast();
         }

         if (this.idleDuration > 0) {
            this.idleDuration--;
         }

         if (this.hookOutDuration > 0) {
            this.hookOutDuration++;
         }
      }
   }

   public void stop() {
      super.stop();
      if (this.hookOutDuration > 0) {
         this.cancelCast();
      }
   }

   protected void startFishing() {
      this.entity.swing(InteractionHand.MAIN_HAND);
      this.level
         .playSound(
            (Player)null,
            this.entity.getX(),
            this.entity.getY(),
            this.entity.getZ(),
            SoundEvents.FISHING_BOBBER_THROW,
            SoundSource.NEUTRAL,
            0.5F,
            0.4F / (this.level.getRandom().nextFloat() * 0.4F + 0.8F)
         );
      this.idleDuration = 0;
      this.hookOutDuration = 1;
   }

   protected void retrieveCast() {
      this.entity.swing(InteractionHand.MAIN_HAND);
      ItemStack itemstack = this.entity.getItemInHand(InteractionHand.MAIN_HAND);
      this.level
         .playSound(
            (Player)null,
            this.entity.getX(),
            this.entity.getY(),
            this.entity.getZ(),
            SoundEvents.FISHING_BOBBER_RETRIEVE,
            SoundSource.NEUTRAL,
            1.0F,
            0.4F / (this.level.getRandom().nextFloat() * 0.4F + 0.8F)
         );
      this.idleDuration = 60;
      this.hookOutDuration = 0;
      int luck = 0;
      LootParams lootparams = new Builder((ServerLevel)this.level)
         .withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(this.targetWaterSurface))
         .withParameter(LootContextParams.TOOL, itemstack)
         .withParameter(LootContextParams.ATTACKING_ENTITY, this.entity)
         .withLuck((float)luck)
         .create(LootContextParamSets.FISHING);
      LootTable loottable = this.level.getServer().reloadableRegistries().getLootTable(BuiltInLootTables.FISHING);
      loottable.getRandomItems(lootparams).forEach(caughtItem -> this.entity.getInventory().placeItemBackInInventory(caughtItem));
      itemstack.hurtAndBreak(1, this.entity, EquipmentSlot.MAINHAND);
   }

   protected void cancelCast() {
      this.entity.swing(InteractionHand.MAIN_HAND);
      ItemStack itemstack = this.entity.getItemInHand(InteractionHand.MAIN_HAND);
      this.level
         .playSound(
            (Player)null,
            this.entity.getX(),
            this.entity.getY(),
            this.entity.getZ(),
            SoundEvents.FISHING_BOBBER_RETRIEVE,
            SoundSource.NEUTRAL,
            1.0F,
            0.4F / (this.level.getRandom().nextFloat() * 0.4F + 0.8F)
         );
      itemstack.hurtAndBreak(1, this.entity, EquipmentSlot.MAINHAND);
   }
}

package net.ltxprogrammer.changed.entity.ai;

import java.util.Arrays;
import javax.annotation.Nullable;
import net.ltxprogrammer.changed.entity.beast.AbstractDarkLatexEntity;
import net.ltxprogrammer.changed.util.LevelUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectUtil;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.MoveToBlockGoal;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.common.NeoForgeMod;
import net.neoforged.neoforge.common.Tags.Blocks;
import net.neoforged.neoforge.fluids.FluidType;

public class DarkLatexCaveHarvestGoal extends MoveToBlockGoal {
   private static final int TIME_LIMIT_TO_PATHFIND = 100;
   private static final int ORE_CHECK_SEARCH_HORIZONTAL = 6;
   private static final int ORE_CHECK_SEARCH_VERTICAL = 4;
   public final AbstractDarkLatexEntity entity;
   public final Level level;
   private DarkLatexInventory inventory = null;
   private BlockPos targetOrePosition = BlockPos.ZERO;
   protected boolean isDestroying = false;
   protected float destroyProgress = 0.0F;
   protected float destroyTicks = 0.0F;

   public DarkLatexCaveHarvestGoal(AbstractDarkLatexEntity entity, double speedModifier, int searchRange, int verticalSearchRange) {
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

   public boolean wantToMine(BlockPos orePos) {
      ItemStack pickaxe = this.entity.getMainHandItem();
      BlockState oreBlock = this.level.getBlockState(orePos);
      return !oreBlock.is(Blocks.ORES) ? false : pickaxe.isCorrectToolForDrops(oreBlock);
   }

   public boolean canUse() {
      if (this.entity.getTarget() != null) {
         return false;
      } else {
         DarkLatexInventory inventory = this.entity.getInventory();
         if (inventory == null) {
            return false;
         } else {
            this.inventory = inventory;
            if (this.entity.getCurrentFavor() != DarkLatexFavor.CAVING) {
               return false;
            } else {
               return !this.entity.getMainHandItem().is(ItemTags.PICKAXES) ? false : super.canUse();
            }
         }
      }
   }

   public boolean canContinueToUse() {
      if (this.entity.getTarget() != null) {
         return false;
      } else if (this.entity.getCurrentFavor() != DarkLatexFavor.CAVING) {
         return false;
      } else if (!this.entity.getMainHandItem().is(ItemTags.PICKAXES)) {
         return false;
      } else {
         return !this.wantToMine(this.targetOrePosition) ? false : this.tryTicks <= 100 && super.canContinueToUse();
      }
   }

   protected boolean findNearestBlock() {
      if (!super.findNearestBlock()) {
         return false;
      } else {
         BlockPos blockpos = this.blockPos;
         MutableBlockPos blockpos$mutableblockpos = new MutableBlockPos();

         for (int y = 0; y <= 4; y = y > 0 ? -y : 1 - y) {
            for (int r = 0; r < 6; r++) {
               for (int x = 0; x <= r; x = x > 0 ? -x : 1 - x) {
                  for (int z = x < r && x > -r ? r : 0; z <= r; z = z > 0 ? -z : 1 - z) {
                     blockpos$mutableblockpos.setWithOffset(blockpos, x, y - 1, z);
                     if (this.mob.isWithinRestriction(blockpos$mutableblockpos) && this.isValidOre(this.mob.level(), blockpos$mutableblockpos)) {
                        this.targetOrePosition = blockpos$mutableblockpos;
                        return true;
                     }
                  }
               }
            }
         }

         return false;
      }
   }

   protected boolean isValidOre(LevelReader level, BlockPos orePos) {
      if (!this.wantToMine(orePos)) {
         return false;
      } else {
         return orePos.equals(this.blockPos)
            ? false
            : Arrays.stream(Direction.values())
               .filter(surface -> level.isEmptyBlock(orePos.relative(surface)))
               .anyMatch(
                  surface -> LevelUtil.getBlocksInLine(this.blockPos.above().above(), orePos.relative(surface), 0.125F)
                        .allMatch(tracePos -> tracePos.equals(orePos) ? true : level.isEmptyBlock(tracePos))
               );
      }
   }

   protected boolean isValidTarget(LevelReader level, BlockPos blockPos) {
      if (!level.isEmptyBlock(blockPos.above())) {
         return false;
      } else {
         return !level.isEmptyBlock(blockPos.above().above()) ? false : level.getBlockState(blockPos).isFaceSturdy(level, blockPos, Direction.UP);
      }
   }

   public void start() {
      super.start();
      this.isDestroying = false;
      this.destroyProgress = 0.0F;
      this.destroyTicks = 0.0F;
   }

   public void stop() {
      super.stop();
      this.cancelMining();
   }

   public void tick() {
      super.tick();
      if (this.isReachedTarget()) {
         ItemStack pickaxe = this.entity.getMainHandItem();
         if (!this.isDestroying) {
            this.startMining(pickaxe);
         } else if (this.destroyProgress >= 1.0F) {
            this.finishMining(pickaxe);
         } else {
            this.tickMining(pickaxe);
         }
      }
   }

   public int getDestroyStage() {
      return this.destroyProgress > 0.0F ? (int)(this.destroyProgress * 10.0F) : -1;
   }

   public float getDigSpeed(BlockState blockState, @Nullable BlockPos pos) {
      float f = this.inventory.getDestroySpeed(blockState);
      if (f > 1.0F) {
         double efficiency = this.entity.getAttributeValue(Attributes.MINING_EFFICIENCY);
         ItemStack itemstack = this.entity.getMainHandItem();
         if (efficiency > 0.0 && !itemstack.isEmpty()) {
            f += (float)efficiency;
         }
      }

      if (MobEffectUtil.hasDigSpeed(this.entity)) {
         f *= 1.0F + (float)(MobEffectUtil.getDigSpeedAmplification(this.entity) + 1) * 0.2F;
      }

      if (this.entity.hasEffect(MobEffects.DIG_SLOWDOWN)) {
         f *= switch (this.entity.getEffect(MobEffects.DIG_SLOWDOWN).getAmplifier()) {
            case 0 -> 0.3F;
            case 1 -> 0.09F;
            case 2 -> 0.0027F;
            default -> 8.1E-4F;
         };
      }

      if (this.entity.isEyeInFluidType((FluidType)NeoForgeMod.WATER_TYPE.value()) && this.entity.getAttributeValue(Attributes.SUBMERGED_MINING_SPEED) <= 0.2) {
         f /= 5.0F;
      }

      if (!this.entity.onGround()) {
         f /= 5.0F;
      }

      return f;
   }

   public float getDestroyProgress(BlockState blockState, BlockGetter p_60468_, BlockPos p_60469_) {
      float f = blockState.getDestroySpeed(p_60468_, p_60469_);
      return f == -1.0F ? 0.0F : this.getDigSpeed(blockState, p_60469_) / f / 30.0F;
   }

   public void startMining(ItemStack pickaxe) {
      this.isDestroying = true;
      this.destroyProgress = 0.0F;
      this.destroyTicks = 0.0F;
   }

   public void tickMining(ItemStack pickaxe) {
      this.isDestroying = true;
      BlockState blockState = this.level.getBlockState(this.targetOrePosition);
      this.destroyProgress = this.destroyProgress + this.getDestroyProgress(blockState, this.level, this.targetOrePosition);
      if (this.destroyTicks % 4.0F == 0.0F) {
         SoundType soundtype = blockState.getSoundType(this.level, this.targetOrePosition, this.entity);
         this.level
            .playSound(
               null, this.targetOrePosition, soundtype.getHitSound(), SoundSource.BLOCKS, (soundtype.getVolume() + 1.0F) / 8.0F, soundtype.getPitch() * 0.5F
            );
      }

      this.entity.swing(InteractionHand.MAIN_HAND);
      this.destroyTicks++;
      this.level.destroyBlockProgress(this.entity.getId(), this.targetOrePosition, this.getDestroyStage());
   }

   public void finishMining(ItemStack pickaxe) {
      this.isDestroying = false;
      this.destroyProgress = 0.0F;
      this.destroyTicks = 0.0F;
      BlockState blockState = this.level.getBlockState(this.targetOrePosition);
      Block.getDrops(blockState, (ServerLevel)this.level, this.targetOrePosition, this.level.getBlockEntity(this.targetOrePosition), this.entity, pickaxe)
         .forEach(itemStack -> {
            this.inventory.add(itemStack);
            Block.popResource(this.level, this.targetOrePosition, itemStack);
         });
      blockState.spawnAfterBreak((ServerLevel)this.level, this.targetOrePosition, pickaxe, false);
      this.level.setBlockAndUpdate(this.targetOrePosition, blockState.getFluidState().createLegacyBlock());
      this.level.levelEvent(2001, this.targetOrePosition, Block.getId(blockState));
      this.level.destroyBlockProgress(this.entity.getId(), this.targetOrePosition, -1);
      if (!blockState.isAir()) {
         pickaxe.hurtAndBreak(1, this.entity, EquipmentSlot.MAINHAND);
      }

      this.nextStartTick = 10;
   }

   public void cancelMining() {
      this.isDestroying = false;
      this.destroyProgress = 0.0F;
      this.destroyTicks = 0.0F;
      this.level.destroyBlockProgress(this.entity.getId(), this.targetOrePosition, -1);
   }
}

package net.ltxprogrammer.changed.block.entity;

import net.ltxprogrammer.changed.block.CardboardBoxTall;
import net.ltxprogrammer.changed.entity.SeatEntity;
import net.ltxprogrammer.changed.init.ChangedBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public class CardboardBoxTallBlockEntity extends BlockEntity implements SeatableBlockEntity {
   public SeatEntity entityHolder;
   public int ticksSinceChange = 20;
   public static final int OPEN_THRESHOLD = 15;

   public CardboardBoxTallBlockEntity(BlockPos p_155229_, BlockState p_155230_) {
      super((BlockEntityType)ChangedBlockEntities.CARDBOARD_BOX_TALL.get(), p_155229_, p_155230_);
   }

   @Override
   public SeatEntity getEntityHolder() {
      return this.entityHolder;
   }

   @Override
   public void setEntityHolder(SeatEntity entityHolder) {
      this.entityHolder = entityHolder;
   }

   public boolean hideEntity(LivingEntity entity) {
      if (this.entityHolder == null || this.entityHolder.isRemoved()) {
         this.entityHolder = SeatEntity.createFor(entity.level(), this.getBlockState(), this.getBlockPos(), true);
      }

      if (this.getSeatedEntity() != null) {
         return false;
      } else if (this.entityHolder != null) {
         if (!this.level.isClientSide) {
            entity.startRiding(this.entityHolder);
         }

         this.ticksSinceChange = 0;
         return true;
      } else {
         return false;
      }
   }

   public static void tick(Level level, BlockPos pos, BlockState state, CardboardBoxTallBlockEntity blockEntity) {
      blockEntity.ticksSinceChange++;
      LivingEntity entity = blockEntity.getSeatedEntity();
      if (entity != null
         && blockEntity.entityHolder != null
         && entity.getVehicle() != blockEntity.entityHolder
         && (entity.getVehicle() == null || !entity.getVehicle().blockPosition().equals(blockEntity.entityHolder.blockPosition()))) {
         blockEntity.ticksSinceChange = 0;
      }

      if (blockEntity.ticksSinceChange < 15) {
         if (!(Boolean)state.getValue(CardboardBoxTall.OPEN)) {
            BlockState belowState = level.getBlockState(pos.below());
            level.setBlock(pos, (BlockState)state.setValue(CardboardBoxTall.OPEN, true), 3);
            if (belowState.is(state.getBlock())) {
               level.setBlock(pos.below(), (BlockState)belowState.setValue(CardboardBoxTall.OPEN, true), 3);
            }
         }
      } else if ((Boolean)state.getValue(CardboardBoxTall.OPEN)) {
         BlockState belowState = level.getBlockState(pos.below());
         level.setBlock(pos, (BlockState)state.setValue(CardboardBoxTall.OPEN, false), 3);
         if (belowState.is(state.getBlock())) {
            level.setBlock(pos.below(), (BlockState)belowState.setValue(CardboardBoxTall.OPEN, false), 3);
         }
      }
   }
}

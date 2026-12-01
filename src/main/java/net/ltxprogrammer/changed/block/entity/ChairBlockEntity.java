package net.ltxprogrammer.changed.block.entity;

import net.ltxprogrammer.changed.entity.SeatEntity;
import net.ltxprogrammer.changed.init.ChangedBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public class ChairBlockEntity extends BlockEntity implements SeatableBlockEntity {
   public SeatEntity entityHolder;

   public ChairBlockEntity(BlockPos pos, BlockState state) {
      super((BlockEntityType)ChangedBlockEntities.CHAIR.get(), pos, state);
   }

   @Override
   public SeatEntity getEntityHolder() {
      return this.entityHolder;
   }

   @Override
   public void setEntityHolder(SeatEntity entityHolder) {
      this.entityHolder = entityHolder;
   }

   public boolean sitEntity(LivingEntity entity) {
      if (this.entityHolder == null || this.entityHolder.isRemoved()) {
         this.entityHolder = SeatEntity.createFor(entity.level(), this.getBlockState(), this.getBlockPos(), false);
      }

      if (this.getSeatedEntity() != null) {
         return false;
      } else if (this.entityHolder != null) {
         if (!this.level.isClientSide) {
            entity.startRiding(this.entityHolder);
         }

         return true;
      } else {
         return false;
      }
   }

   public static void tick(Level level, BlockPos pos, BlockState state, ChairBlockEntity blockEntity) {
   }
}

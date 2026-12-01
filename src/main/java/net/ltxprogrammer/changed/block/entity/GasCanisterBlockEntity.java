package net.ltxprogrammer.changed.block.entity;

import net.ltxprogrammer.changed.init.ChangedBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public class GasCanisterBlockEntity extends BlockEntity {
   private int usage = 0;
   private boolean infinite = false;

   public GasCanisterBlockEntity(BlockPos blockPos, BlockState blockState) {
      super((BlockEntityType)ChangedBlockEntities.GAS_CANISTER.get(), blockPos, blockState);
   }

   @Override
   protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
      super.saveAdditional(tag, registries);
      tag.putInt("Usage", this.usage);
      tag.putBoolean("Infinite", this.infinite);
   }

   @Override
   protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
      super.loadAdditional(tag, registries);
      if (tag.contains("Usage")) {
         this.usage = tag.getInt("Usage");
      }

      if (tag.contains("Infinite")) {
         this.infinite = tag.getBoolean("Infinite");
      }
   }

   @Override
   public ClientboundBlockEntityDataPacket getUpdatePacket() {
      return ClientboundBlockEntityDataPacket.create(this);
   }

   @Override
   public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
      CompoundTag tag = super.getUpdateTag(registries);
      tag.putInt("Usage", this.usage);
      tag.putBoolean("Infinite", this.infinite);
      return tag;
   }

   public int getUsage() {
      return this.infinite ? 0 : this.usage;
   }

   public void setUsage(int usage) {
      this.usage = usage;
   }
}

package net.ltxprogrammer.changed.block.entity;

import net.ltxprogrammer.changed.entity.variant.TransfurVariant;
import net.ltxprogrammer.changed.init.ChangedBlockEntities;
import net.ltxprogrammer.changed.init.ChangedItems;
import net.ltxprogrammer.changed.init.ChangedRegistry;
import net.ltxprogrammer.changed.init.ChangedTransfurVariants;
import net.ltxprogrammer.changed.item.Syringe;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;

public class DroppedSyringeBlockEntity extends BlockEntity {
   private TransfurVariant<?> variant = (TransfurVariant<?>)ChangedTransfurVariants.FALLBACK_VARIANT.get();

   public DroppedSyringeBlockEntity(BlockPos pos, BlockState state) {
      super((BlockEntityType)ChangedBlockEntities.DROPPED_SYRINGE.get(), pos, state);
   }

   public ItemStack getSyringe() {
      return Syringe.setUnpureVariant(new ItemStack((ItemLike)ChangedItems.LATEX_SYRINGE.get()), this.getVariant().getFormId());
   }

   @NotNull
   public TransfurVariant<?> getVariant() {
      return this.variant != null ? this.variant : ChangedTransfurVariants.FALLBACK_VARIANT.get();
   }

   public void setVariant(TransfurVariant<?> variant) {
      if (this.variant != variant) {
         this.variant = variant;
         this.setChanged();
      }
   }

   public ClientboundBlockEntityDataPacket getUpdatePacket() {
      return ClientboundBlockEntityDataPacket.create(this);
   }

   @Override
   public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
      return this.saveWithoutMetadata(registries);
   }

   @Override
   protected void saveAdditional(@NotNull CompoundTag tag, HolderLookup.Provider registries) {
      super.saveAdditional(tag, registries);
      tag.putInt("variant", ChangedRegistry.TRANSFUR_VARIANT.getID(this.getVariant()));
   }

   @Override
   protected void loadAdditional(@NotNull CompoundTag tag, HolderLookup.Provider registries) {
      super.loadAdditional(tag, registries);
      this.setVariant(ChangedRegistry.TRANSFUR_VARIANT.getValue(tag.getInt("variant")));
   }
}

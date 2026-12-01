package net.ltxprogrammer.changed.block.entity;

import java.util.Objects;
import javax.annotation.Nullable;
import net.ltxprogrammer.changed.entity.TransfurCause;
import net.ltxprogrammer.changed.entity.TransfurContext;
import net.ltxprogrammer.changed.entity.ai.LatexAssimilationDecision;
import net.ltxprogrammer.changed.entity.latex.LatexType;
import net.ltxprogrammer.changed.entity.variant.TransfurVariant;
import net.ltxprogrammer.changed.fluid.AbstractLatexFluid;
import net.ltxprogrammer.changed.init.ChangedBlockEntities;
import net.ltxprogrammer.changed.init.ChangedLatexTypes;
import net.ltxprogrammer.changed.init.ChangedRegistry;
import net.ltxprogrammer.changed.item.AbstractLatexItem;
import net.ltxprogrammer.changed.util.TagUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public class LatexContainerBlockEntity extends BlockEntity {
   private LatexType currentType = (LatexType)ChangedLatexTypes.NONE.get();
   private byte fillLevel = 0;

   public LatexContainerBlockEntity(BlockPos blockPos, BlockState blockState) {
      super((BlockEntityType)ChangedBlockEntities.LATEX_CONTAINER.get(), blockPos, blockState);
   }

   @Override
   protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
      super.saveAdditional(tag, registries);
      TagUtil.putResourceLocation(tag, "LatexType", ChangedRegistry.LATEX_TYPE.getKey(this.currentType));
      tag.putByte("FillLevel", this.fillLevel);
   }

   @Override
   protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
      super.loadAdditional(tag, registries);
      if (tag.contains("LatexType")) {
         this.currentType = ChangedRegistry.LATEX_TYPE.getValue(TagUtil.getResourceLocation(tag, "LatexType", old -> {
            if ("NEUTRAL".equals(old)) {
               return ChangedLatexTypes.NONE.getId().toString();
            } else if ("DARK_LATEX".equals(old)) {
               return ChangedLatexTypes.DARK_LATEX.getId().toString();
            } else {
               return "WHITE_LATEX".equals(old) ? ChangedLatexTypes.WHITE_LATEX.getId().toString() : old;
            }
         }));
      }

      if (tag.contains("FillLevel")) {
         this.fillLevel = tag.getByte("FillLevel");
      }
   }

   private void markUpdated() {
      this.setChanged();
      this.getLevel().sendBlockUpdated(this.getBlockPos(), this.getBlockState(), this.getBlockState(), 3);
   }

   public ClientboundBlockEntityDataPacket getUpdatePacket() {
      return ClientboundBlockEntityDataPacket.create(this);
   }

   @Override
   public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
      CompoundTag tag = new CompoundTag();
      TagUtil.putResourceLocation(tag, "LatexType", ChangedRegistry.LATEX_TYPE.getKey(this.currentType));
      tag.putByte("FillLevel", this.fillLevel);
      return tag;
   }

   @Nullable
   public ItemStack tryUse(ItemStack itemStack) {
      if (itemStack.isEmpty()) {
         if (!this.currentType.isAir() && this.fillLevel != 0) {
            this.fillLevel--;
            this.markUpdated();
            return new ItemStack(Objects.requireNonNull(this.currentType.getGooItem()));
         } else {
            return null;
         }
      } else if (itemStack.is(Items.BUCKET)) {
         if (!this.currentType.isAir() && this.fillLevel >= 4) {
            this.fillLevel = (byte)(this.fillLevel - 4);
            this.markUpdated();
            itemStack.shrink(1);
            return new ItemStack(Objects.requireNonNull(this.currentType.getBucketItem()));
         } else {
            return null;
         }
      } else {
         if (itemStack.getItem() instanceof AbstractLatexItem goo) {
            LatexType type = goo.getLatexType();
            if (type.isAir() || this.fillLevel >= 16) {
               return null;
            }

            if (this.currentType.isAir() || this.currentType == type || this.fillLevel == 0) {
               this.currentType = type;
               this.fillLevel++;
               this.markUpdated();
               itemStack.shrink(1);
               return ItemStack.EMPTY;
            }
         } else if (itemStack.getItem() instanceof BucketItem latexBucket && latexBucket.content instanceof AbstractLatexFluid latexFluid) {
            LatexType typex = latexFluid.getLatexType();
            if (typex == null || typex.isAir() || this.fillLevel > 12) {
               return null;
            }

            if (this.currentType.isAir() || this.currentType == typex || this.fillLevel == 0) {
               this.currentType = typex;
               this.fillLevel = (byte)(this.fillLevel + 4);
               this.markUpdated();
               itemStack.shrink(1);
               return new ItemStack(Items.BUCKET);
            }
         }

         return null;
      }
   }

   public int getFillLevel() {
      return this.fillLevel;
   }

   public LatexType getFillType() {
      return this.currentType;
   }

   @Nullable
   public LatexAssimilationDecision<?> makeAssimilationDecision(LivingEntity target) {
      TransfurVariant<?> variant = this.getFillType().getTransfurVariant(TransfurCause.LATEX_CONTAINER_FELL, target.getRandom());
      return variant == null ? null : LatexAssimilationDecision.fromBlockOrItem(variant, TransfurContext.hazard(TransfurCause.LATEX_CONTAINER_FELL), 15.0F);
   }
}

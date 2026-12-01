package net.ltxprogrammer.changed.block.entity;

import net.ltxprogrammer.changed.Changed;
import net.ltxprogrammer.changed.init.ChangedBlockEntities;
import net.ltxprogrammer.changed.init.ChangedDataComponents;
import net.ltxprogrammer.changed.init.ChangedItems;
import net.ltxprogrammer.changed.init.ChangedRecipeTypes;
import net.ltxprogrammer.changed.world.inventory.PurifierMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.StackedContents;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.StackedContentsCompatible;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;

public class PurifierBlockEntity extends BaseContainerBlockEntity implements StackedContentsCompatible {
   public NonNullList<ItemStack> items = NonNullList.withSize(1, ItemStack.EMPTY);
   int purifyProgress;
   public static final int PURIFY_GOO_PROGRESS_TOTAL_MIN = 400;
   public static final int PURIFY_GOO_PROGRESS_TOTAL_MAX = 4800;
   public static final int PURIFY_SYRINGE_PROGRESS_TOTAL = 2400;
   public static final int PURIFY_UNIVERSAL_SYRINGE_PROGRESS_TOTAL = 4800;
   protected final ContainerData dataAccess = new ContainerData() {
      public int get(int p_58431_) {
         return PurifierBlockEntity.this.purifyProgress;
      }

      public void set(int p_58433_, int p_58434_) {
         PurifierBlockEntity.this.purifyProgress = p_58434_;
      }

      public int getCount() {
         return 1;
      }
   };

   public PurifierBlockEntity(BlockPos p_155545_, BlockState p_155546_) {
      super((BlockEntityType)ChangedBlockEntities.PURIFIER.get(), p_155545_, p_155546_);
   }

   @NotNull
   protected Component getDefaultName() {
      return Component.translatable("container.changed.purifier");
   }

   @NotNull
   protected AbstractContainerMenu createMenu(int p_59293_, @NotNull Inventory p_59294_) {
      return new PurifierMenu(p_59293_, p_59294_, this, this.dataAccess);
   }

   public boolean isEmpty() {
      for (ItemStack itemstack : this.items) {
         if (!itemstack.isEmpty()) {
            return false;
         }
      }

      return true;
   }

   public ItemStack getItem(int p_58328_) {
      return (ItemStack)this.items.get(p_58328_);
   }

   public ItemStack removeItem(int p_58330_, int p_58331_) {
      return ContainerHelper.removeItem(this.items, p_58330_, p_58331_);
   }

   public ItemStack removeItemNoUpdate(int p_58387_) {
      return ContainerHelper.takeItem(this.items, p_58387_);
   }

   public void setItem(int p_58333_, ItemStack stack) {
      ItemStack itemstack = (ItemStack)this.items.get(p_58333_);
      boolean flag = !stack.isEmpty() && ItemStack.isSameItemSameComponents(stack, itemstack);
      this.items.set(p_58333_, stack);
      if (stack.getCount() > this.getMaxStackSize()) {
         stack.setCount(this.getMaxStackSize());
      }

      if (p_58333_ == 0 && !flag) {
         this.purifyProgress = 0;
         this.setChanged();
      }
   }

   public int getContainerSize() {
      return this.items.size();
   }

   @Override
   protected NonNullList<ItemStack> getItems() {
      return this.items;
   }

   @Override
   protected void setItems(NonNullList<ItemStack> items) {
      this.items = items;
   }

   @Override
   protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
      super.loadAdditional(tag, registries);
      this.purifyProgress = tag.getInt("PurifyTime");
      this.items = NonNullList.withSize(this.getContainerSize(), ItemStack.EMPTY);
      ContainerHelper.loadAllItems(tag, this.items, registries);
   }

   @Override
   protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
      super.saveAdditional(tag, registries);
      tag.putInt("PurifyTime", this.purifyProgress);
      ContainerHelper.saveAllItems(tag, this.items, registries);
   }

   public static boolean isConversionRecipe(RecipeManager recipeManager, ItemStack stack) {
      return recipeManager.getAllRecipesFor(ChangedRecipeTypes.PURIFIER_RECIPE.get()).stream().anyMatch(holder -> holder.value().getIngredient().test(stack));
   }

   public ItemLike getConversionFor(RecipeManager recipeManager, ItemStack stack) {
      try {
         return recipeManager.getAllRecipesFor(ChangedRecipeTypes.PURIFIER_RECIPE.get())
            .stream()
            .filter(holder -> holder.value().getIngredient().test(stack))
            .toList()
            .get(0)
            .value()
            .getResult();
      } catch (Exception var4) {
         Changed.LOGGER.error("Error retrieving recipe that should exist");
         throw var4;
      }
   }

   public static float getTotalProgress(RecipeManager recipeManager, ItemStack stack) {
      Boolean safe = stack.get(ChangedDataComponents.SAFE);
      if (!stack.isEmpty() && stack.is(ChangedItems.LATEX_SYRINGE.get()) && safe != null && !safe) {
         return stack.has(ChangedDataComponents.OWNER) ? 2400.0F : 4800.0F;
      } else if (!stack.isEmpty() && isConversionRecipe(recipeManager, stack)) {
         float count = (float)stack.getCount();
         return Mth.lerp(count / (float)stack.getMaxStackSize(), 400.0F, 4800.0F);
      } else {
         return Float.MAX_VALUE;
      }
   }

   public static void serverTick(Level level, BlockPos pos, BlockState state, PurifierBlockEntity blockEntity) {
      ItemStack itemstack = blockEntity.items.get(0);
      Boolean safe = itemstack.get(ChangedDataComponents.SAFE);
      float progressRelative = getTotalProgress(level.getRecipeManager(), itemstack);
      if (!itemstack.isEmpty() && itemstack.is(ChangedItems.LATEX_SYRINGE.get()) && safe != null) {
         if (!safe) {
            blockEntity.purifyProgress++;
            if ((float)blockEntity.purifyProgress >= progressRelative) {
               blockEntity.purifyProgress = 0;
               itemstack.set(ChangedDataComponents.SAFE, true);
            }

            blockEntity.setChanged();
         } else {
            blockEntity.purifyProgress = 0;
         }
      } else if (!itemstack.isEmpty() && isConversionRecipe(level.getRecipeManager(), itemstack)) {
         blockEntity.purifyProgress++;
         if ((float)blockEntity.purifyProgress >= progressRelative) {
            blockEntity.purifyProgress = 0;
            blockEntity.items.set(0, new ItemStack(blockEntity.getConversionFor(level.getRecipeManager(), itemstack), itemstack.getCount()));
         }

         blockEntity.setChanged();
      } else {
         blockEntity.purifyProgress = 0;
      }
   }

   public boolean stillValid(Player p_58340_) {
      return this.level.getBlockEntity(this.worldPosition) != this
         ? false
         : p_58340_.distanceToSqr((double)this.worldPosition.getX() + 0.5, (double)this.worldPosition.getY() + 0.5, (double)this.worldPosition.getZ() + 0.5) <= 64.0;
   }

   public boolean canPlaceItem(int p_58389_, ItemStack p_58390_) {
      return p_58389_ == 0 ? p_58390_.is((Item)ChangedItems.LATEX_SYRINGE.get()) : false;
   }

   public void clearContent() {
      this.items.clear();
   }

   public void fillStackedContents(StackedContents p_58342_) {
      for (ItemStack itemstack : this.items) {
         p_58342_.accountStack(itemstack);
      }
   }
}

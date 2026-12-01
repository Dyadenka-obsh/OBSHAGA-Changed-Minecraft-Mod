package net.ltxprogrammer.changed.world.inventory;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Supplier;
import net.ltxprogrammer.changed.Changed;
import net.ltxprogrammer.changed.block.ErlenmeyerFlask;
import net.ltxprogrammer.changed.entity.Gender;
import net.ltxprogrammer.changed.init.ChangedBlocks;
import net.ltxprogrammer.changed.init.ChangedDataComponents;
import net.ltxprogrammer.changed.init.ChangedItems;
import net.ltxprogrammer.changed.init.ChangedMenus;
import net.ltxprogrammer.changed.init.ChangedRecipeTypes;
import net.ltxprogrammer.changed.item.GasCanister;
import net.ltxprogrammer.changed.recipe.InfuserRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.StackedContents;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;
import net.neoforged.neoforge.items.SlotItemHandler;
import org.jetbrains.annotations.NotNull;

public class InfuserMenu extends AbstractContainerMenu implements Supplier<Map<Integer, Slot>>, GuiStateProvider {
   public final HashMap<String, Object> guiState = new HashMap<>();
   public final Level world;
   public final Player entity;
   public int x;
   public int y;
   public int z;
   private final SimpleContainer copyContainer = new SimpleContainer(9);
   private IItemHandler internal;
   private IItemHandler craftingGrid;
   private final Map<Integer, Slot> customSlots = new HashMap<>();
   private boolean bound = false;
   private static final int SLOT_INPUT = 10;
   private Gender lastAssembledGender = Gender.MALE;

   public void fillCraftSlotsStackedContents(StackedContents p_40117_) {
      for (int i = 0; i < this.craftingGrid.getSlots(); i++) {
         p_40117_.accountSimpleStack(this.craftingGrid.getStackInSlot(i));
      }
   }

   public void clearCraftingContent() {
      for (int i = 0; i < this.craftingGrid.getSlots(); i++) {
         this.craftingGrid.insertItem(i, ItemStack.EMPTY, false);
      }
   }

   public boolean recipeMatches(Recipe<RecipeInput> p_40118_) {
      this.syncCopyContainer();
      return p_40118_.matches(new RecipeInput() {
         @Override
         public ItemStack getItem(int index) {
            return InfuserMenu.this.copyContainer.getItem(index);
         }

         @Override
         public int size() {
            return InfuserMenu.this.copyContainer.getContainerSize();
         }
      }, this.entity.level());
   }

   public int getResultSlotIndex() {
      return 0;
   }

   public int getGridWidth() {
      return 3;
   }

   public int getGridHeight() {
      return 3;
   }

   public int getSize() {
      return 9;
   }

   // TODO(stage-6-recipes): restore RecipeBookMenu<CraftingInput, InfuserRecipe> once INFUSER_BOOK is registered
   public boolean shouldMoveToInventory(int p_150635_) {
      return p_150635_ != this.getResultSlotIndex();
   }

   @Override
   public HashMap<String, Object> getState() {
      return this.guiState;
   }

   public InfuserMenu(int id, Inventory inv, FriendlyByteBuf extraData) {
      super((MenuType)ChangedMenus.INFUSER.get(), id);
      this.entity = inv.player;
      this.world = inv.player.level();
      this.internal = new ItemStackHandler(2);
      this.craftingGrid = new ItemStackHandler(9);
      BlockPos pos = null;
      if (extraData != null) {
         pos = extraData.readBlockPos();
         this.x = pos.getX();
         this.y = pos.getY();
         this.z = pos.getZ();
      }

      if (pos != null) {
         if (extraData.readableBytes() == 1) {
            byte hand = extraData.readByte();
            ItemStack itemstack;
            if (hand == 0) {
               itemstack = this.entity.getMainHandItem();
            } else {
               itemstack = this.entity.getOffhandItem();
            }

            IItemHandler cap = itemstack.getCapability(Capabilities.ItemHandler.ITEM);
            if (cap != null) {
               this.internal = cap;
               this.bound = true;
            }
         } else if (extraData.readableBytes() > 1) {
            extraData.readByte();
            Entity entity = this.world.getEntity(extraData.readVarInt());
            if (entity != null) {
               IItemHandler cap = entity.getCapability(Capabilities.ItemHandler.ENTITY);
               if (cap != null) {
                  this.internal = cap;
                  this.bound = true;
               }
            }
         } else {
            IItemHandler cap = this.world.getCapability(Capabilities.ItemHandler.BLOCK, pos, null);
            if (cap != null) {
               this.internal = cap;
               this.bound = true;
            }
         }
      }

      this.customSlots.put(0, this.addSlot(new SlotItemHandler(this.internal, 0, 137, 33) {
         public boolean mayPlace(ItemStack stack) {
            return false;
         }

         public void onTake(Player player, ItemStack stack) {
            super.onTake(player, stack);
            InfuserMenu.this.internal.getStackInSlot(1).shrink(stack.getCount());

            for (int j = 0; j < InfuserMenu.this.craftingGrid.getSlots(); j++) {
               ItemStack item = InfuserMenu.this.craftingGrid.getStackInSlot(j);
               if (item.getItem() instanceof BucketItem) {
                  player.getInventory().placeItemBackInInventory(new ItemStack(Items.BUCKET));
               } else if (item.getItem() instanceof GasCanister) {
                  player.getInventory().placeItemBackInInventory(new ItemStack((ItemLike)ChangedBlocks.EMPTY_CANISTER.get()));
               } else if (item.getCraftingRemainingItem().is(Items.BOWL)) {
                  player.getInventory().placeItemBackInInventory(new ItemStack(Items.BOWL));
               }

               InfuserMenu.this.craftingGrid.getStackInSlot(j).shrink(1);
            }
         }
      }));
      this.customSlots.put(1, this.addSlot(new InfuserMenu.InfuserSlotItemHandler(this, this.craftingGrid, 0, 43, 15)));
      this.customSlots.put(2, this.addSlot(new InfuserMenu.InfuserSlotItemHandler(this, this.craftingGrid, 1, 43, 33)));
      this.customSlots.put(3, this.addSlot(new InfuserMenu.InfuserSlotItemHandler(this, this.craftingGrid, 2, 43, 51)));
      this.customSlots.put(4, this.addSlot(new InfuserMenu.InfuserSlotItemHandler(this, this.craftingGrid, 3, 61, 15)));
      this.customSlots.put(5, this.addSlot(new InfuserMenu.InfuserSlotItemHandler(this, this.craftingGrid, 4, 61, 33)));
      this.customSlots.put(6, this.addSlot(new InfuserMenu.InfuserSlotItemHandler(this, this.craftingGrid, 5, 61, 51)));
      this.customSlots.put(7, this.addSlot(new InfuserMenu.InfuserSlotItemHandler(this, this.craftingGrid, 6, 79, 15)));
      this.customSlots.put(8, this.addSlot(new InfuserMenu.InfuserSlotItemHandler(this, this.craftingGrid, 7, 79, 33)));
      this.customSlots.put(9, this.addSlot(new InfuserMenu.InfuserSlotItemHandler(this, this.craftingGrid, 8, 79, 51)));
      this.customSlots
         .put(
            10,
            this.addSlot(
               new InfuserMenu.InfuserSlotItemHandler(this, this.internal, 1, 18, 33) {
                  public boolean mayPlace(ItemStack stack) {
                     return stack.is((Item)ChangedItems.BLOOD_SYRINGE.get())
                        || stack.is(Items.ARROW)
                        || stack.is(((ErlenmeyerFlask)ChangedBlocks.ERLENMEYER_FLASK.get()).asItem());
                  }
               }
            )
         );

      for (int si = 0; si < 3; si++) {
         for (int sj = 0; sj < 9; sj++) {
            this.addSlot(new Slot(inv, sj + (si + 1) * 9, 8 + sj * 18, 84 + si * 18));
         }
      }

      for (int si = 0; si < 9; si++) {
         this.addSlot(new Slot(inv, si, 8 + si * 18, 142));
      }
   }

   private Gender getSelectedGender() {
      String name = Changed.modResource("male_female_switch").toString();
      return Boolean.TRUE.equals(this.guiState.get(name)) ? Gender.FEMALE : Gender.MALE;
   }

   public boolean stillValid(@NotNull Player player) {
      if (this.lastAssembledGender != this.getSelectedGender()) {
         this.slotsChanged(null);
      }

      return true;
   }

   @NotNull
   public ItemStack quickMoveStack(@NotNull Player playerIn, int index) {
      ItemStack itemstack = ItemStack.EMPTY;
      Slot slot = (Slot)this.slots.get(index);
      if (slot.hasItem()) {
         ItemStack itemstack1 = slot.getItem();
         itemstack = itemstack1.copy();
         if (index < 11) {
            if (!this.moveItemStackTo(itemstack1, 11, this.slots.size(), true)) {
               return ItemStack.EMPTY;
            }

            slot.onQuickCraft(itemstack1, itemstack);
         } else if (!this.moveItemStackTo(itemstack1, 0, 11, false)) {
            if (index < 38) {
               if (!this.moveItemStackTo(itemstack1, 38, this.slots.size(), true)) {
                  return ItemStack.EMPTY;
               }
            } else if (!this.moveItemStackTo(itemstack1, 11, 38, false)) {
               return ItemStack.EMPTY;
            }

            return ItemStack.EMPTY;
         }

         if (itemstack1.getCount() == 0) {
            slot.set(ItemStack.EMPTY);
         } else {
            slot.setChanged();
         }

         if (itemstack1.getCount() == itemstack.getCount()) {
            return ItemStack.EMPTY;
         }

         if (index == 0) {
            slot.onTake(playerIn, itemstack);
         } else {
            slot.onTake(playerIn, itemstack1);
         }
      }

      return itemstack;
   }

   public void syncCopyContainer() {
      for (int i = 0; i < this.craftingGrid.getSlots(); i++) {
         this.copyContainer.setItem(i, this.craftingGrid.getStackInSlot(i));
      }
   }

   public Slot getResultSlot() {
      return this.getSlot(0);
   }

   public void slotsChanged(@NotNull Container container) {
      if (!this.world.isClientSide) {
         this.syncCopyContainer();
         ServerPlayer serverplayer = (ServerPlayer)this.entity;
         RecipeInput recipeInput = new RecipeInput() {
            @Override
            public ItemStack getItem(int index) {
               return InfuserMenu.this.copyContainer.getItem(index);
            }

            @Override
            public int size() {
               return InfuserMenu.this.copyContainer.getContainerSize();
            }
         };
         Optional<RecipeHolder<InfuserRecipe>> recipeOptional = serverplayer.level()
            .getServer()
            .getRecipeManager()
            .getRecipeFor(ChangedRecipeTypes.INFUSER_RECIPE.get(), recipeInput, serverplayer.level());
         ItemStack input = this.internal.getStackInSlot(1);
         recipeOptional.ifPresentOrElse(recipeHolder -> {
            InfuserRecipe recipe = recipeHolder.value();
            if (input.isEmpty()) {
               this.getResultSlot().set(ItemStack.EMPTY);
            } else {
               Gender gender = this.getSelectedGender();
               ItemStack newStack = recipe.processItem(InfuserRecipe.getBaseFor(input), gender);
               this.lastAssembledGender = gender;
               UUID owner = input.get(ChangedDataComponents.OWNER);
               if (owner != null) {
                  newStack.set(ChangedDataComponents.OWNER, owner);
               }

               this.getResultSlot().set(newStack);
            }
         }, () -> this.getResultSlot().set(ItemStack.EMPTY));
      }

      super.slotsChanged(container);
   }

   protected boolean moveItemStackTo(@NotNull ItemStack p_38904_, int p_38905_, int p_38906_, boolean p_38907_) {
      boolean flag = false;
      int i = p_38905_;
      if (p_38907_) {
         i = p_38906_ - 1;
      }

      if (p_38904_.isStackable()) {
         while (!p_38904_.isEmpty() && (p_38907_ ? i >= p_38905_ : i < p_38906_)) {
            Slot slot = (Slot)this.slots.get(i);
            ItemStack itemstack = slot.getItem();
            if (slot.mayPlace(itemstack) && !itemstack.isEmpty() && ItemStack.isSameItemSameComponents(p_38904_, itemstack)) {
               int j = itemstack.getCount() + p_38904_.getCount();
               int maxSize = Math.min(slot.getMaxStackSize(), p_38904_.getMaxStackSize());
               if (j <= maxSize) {
                  p_38904_.setCount(0);
                  itemstack.setCount(j);
                  slot.set(itemstack);
                  flag = true;
               } else if (itemstack.getCount() < maxSize) {
                  p_38904_.shrink(maxSize - itemstack.getCount());
                  itemstack.setCount(maxSize);
                  slot.set(itemstack);
                  flag = true;
               }
            }

            if (p_38907_) {
               i--;
            } else {
               i++;
            }
         }
      }

      if (!p_38904_.isEmpty()) {
         if (p_38907_) {
            i = p_38906_ - 1;
         } else {
            i = p_38905_;
         }

         while (p_38907_ ? i >= p_38905_ : i < p_38906_) {
            Slot slot1 = (Slot)this.slots.get(i);
            ItemStack itemstack1 = slot1.getItem();
            if (itemstack1.isEmpty() && slot1.mayPlace(p_38904_)) {
               if (p_38904_.getCount() > slot1.getMaxStackSize()) {
                  slot1.set(p_38904_.split(slot1.getMaxStackSize()));
               } else {
                  slot1.set(p_38904_.split(p_38904_.getCount()));
               }

               slot1.setChanged();
               flag = true;
               break;
            }

            if (p_38907_) {
               i--;
            } else {
               i++;
            }
         }
      }

      return flag;
   }

   public void removed(@NotNull Player playerIn) {
      super.removed(playerIn);
      if (!this.bound && playerIn instanceof ServerPlayer serverPlayer) {
         if (serverPlayer.isAlive() && !serverPlayer.hasDisconnected()) {
            playerIn.getInventory().placeItemBackInInventory(this.internal.extractItem(1, this.internal.getStackInSlot(1).getCount(), false));

            for (int j = 0; j < this.craftingGrid.getSlots(); j++) {
               playerIn.getInventory().placeItemBackInInventory(this.craftingGrid.extractItem(j, this.craftingGrid.getStackInSlot(j).getCount(), false));
            }
         } else {
            playerIn.drop(this.internal.extractItem(1, this.internal.getStackInSlot(1).getCount(), false), false);

            for (int j = 0; j < this.craftingGrid.getSlots(); j++) {
               playerIn.drop(this.craftingGrid.extractItem(j, this.craftingGrid.getStackInSlot(j).getCount(), false), false);
            }
         }
      }
   }

   public Map<Integer, Slot> get() {
      return this.customSlots;
   }

   public static class InfuserSlotItemHandler extends SlotItemHandler {
      final InfuserMenu menu;

      public InfuserSlotItemHandler(InfuserMenu menu, IItemHandler itemHandler, int index, int xPosition, int yPosition) {
         super(itemHandler, index, xPosition, yPosition);
         this.menu = menu;
      }

      public void setChanged() {
         super.setChanged();
         this.menu.slotsChanged(this.container);
      }
   }
}

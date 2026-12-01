package net.ltxprogrammer.changed.world.inventory;

import com.google.common.collect.ImmutableList;
import com.mojang.datafixers.util.Pair;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Supplier;
import javax.annotation.Nullable;
import net.ltxprogrammer.changed.Changed;
import net.ltxprogrammer.changed.ability.IAbstractChangedEntity;
import net.ltxprogrammer.changed.block.StasisChamber;
import net.ltxprogrammer.changed.block.entity.StasisChamberBlockEntity;
import net.ltxprogrammer.changed.entity.variant.TransfurVariant;
import net.ltxprogrammer.changed.init.ChangedBlockEntities;
import net.ltxprogrammer.changed.init.ChangedItems;
import net.ltxprogrammer.changed.init.ChangedMenus;
import net.ltxprogrammer.changed.item.FluidCanister;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.fml.LogicalSide;
import org.jetbrains.annotations.NotNull;

public class StasisChamberMenu extends AbstractContainerMenu implements UpdateableMenu {
   public static final int MAX_WAIT_DURATION = 2400;
   public final StasisChamberBlockEntity blockEntity;
   public final boolean startOnModificationsScreen;
   public final Container container;
   public final ContainerData data;
   @NotNull
   private Player accessor;
   private final Map<Integer, Slot> customSlots = new HashMap<>();
   public boolean hideSlots = false;
   private static final ResourceLocation EMPTY_SYRINGE_SLOT = Changed.modResource("item/empty_slot_syringe");

   public StasisChamberMenu(int id, Inventory inventory, FriendlyByteBuf extra) {
      super((MenuType)ChangedMenus.STASIS_CHAMBER.get(), id);
      this.accessor = inventory.player;
      this.data = new SimpleContainerData(2);
      if (extra == null) {
         this.blockEntity = null;
         this.startOnModificationsScreen = false;
         this.container = new SimpleContainer(2);
         this.container.startOpen(inventory.player);
         this.createSlots(inventory);
      } else {
         this.blockEntity = (StasisChamberBlockEntity)inventory.player
            .level()
            .getBlockEntity(extra.readBlockPos(), (BlockEntityType)ChangedBlockEntities.STASIS_CHAMBER.get())
            .orElse(null);
         this.startOnModificationsScreen = extra.readBoolean();
         this.container = this.blockEntity;
         this.container.startOpen(inventory.player);
         this.createSlots(inventory);
      }
   }

   public StasisChamberMenu(int id, Inventory inventory, @Nullable StasisChamberBlockEntity blockEntity, ContainerData dataAccess) {
      super((MenuType)ChangedMenus.STASIS_CHAMBER.get(), id);
      this.accessor = inventory.player;
      this.data = dataAccess;
      this.blockEntity = blockEntity;
      this.startOnModificationsScreen = false;
      this.container = (Container)(blockEntity != null ? blockEntity : new SimpleContainer(2));
      this.container.startOpen(inventory.player);
      this.createSlots(inventory);
   }

   public void removed(Player player) {
      super.removed(player);
      this.container.stopOpen(player);
   }

   protected void createSlots(Inventory inv) {
      this.customSlots.put(0, this.addSlot(new Slot(this.container, 0, 174, 142) {
         public boolean mayPlace(ItemStack stack) {
            return ChangedItems.LATEX_SYRINGE.get() == stack.getItem();
         }

         public boolean mayPickup(Player player) {
            return true;
         }

         public Pair<ResourceLocation, ResourceLocation> getNoItemIcon() {
            return Pair.of(InventoryMenu.BLOCK_ATLAS, StasisChamberMenu.EMPTY_SYRINGE_SLOT);
         }
      }));
      this.customSlots.put(1, this.addSlot(new Slot(this.container, 1, 196, 142) {
         public boolean mayPlace(ItemStack stack) {
            if (stack.getItem() instanceof FluidCanister fluidCanister && fluidCanister.getFluid() != null) {
               return true;
            }

            return false;
         }

         public boolean mayPickup(Player player) {
            return StasisChamberMenu.this.blockEntity == null || StasisChamberMenu.this.blockEntity.isDrained();
         }
      }));

      for (int slotY = 0; slotY < 3; slotY++) {
         for (int slotX = 0; slotX < 9; slotX++) {
            this.addSlot(new StasisChamberMenu.HideableSlot(inv, slotX + (slotY + 1) * 9, 8 + slotX * 18, 84 + slotY * 18, () -> this.hideSlots));
         }
      }

      for (int slotY = 0; slotY < 9; slotY++) {
         this.addSlot(new StasisChamberMenu.HideableSlot(inv, slotY, 8 + slotY * 18, 142, () -> this.hideSlots));
      }
   }

   public Slot getCustomSlot(int customSlotIndex) {
      return this.customSlots.get(customSlotIndex);
   }

   public boolean stillValid(Player player) {
      return this.blockEntity != null;
   }

   public ItemStack quickMoveStack(Player playerIn, int index) {
      ItemStack itemstack = ItemStack.EMPTY;
      Slot slot = (Slot)this.slots.get(index);
      if (slot != null && slot.hasItem()) {
         ItemStack itemstack1 = slot.getItem();
         itemstack = itemstack1.copy();
         if (index < 1) {
            if (!this.moveItemStackTo(itemstack1, 1, this.slots.size(), true)) {
               return ItemStack.EMPTY;
            }

            slot.onQuickCraft(itemstack1, itemstack);
         } else if (!this.moveItemStackTo(itemstack1, 0, 1, false)) {
            if (index < 28) {
               if (!this.moveItemStackTo(itemstack1, 28, this.slots.size(), true)) {
                  return ItemStack.EMPTY;
               }
            } else if (!this.moveItemStackTo(itemstack1, 1, 28, false)) {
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

         slot.onTake(playerIn, itemstack1);
      }

      return itemstack;
   }

   protected boolean moveItemStackTo(ItemStack p_38904_, int p_38905_, int p_38906_, boolean p_38907_) {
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

   public double getWaitDurationPercent() {
      return this.blockEntity == null ? 0.0 : (double)this.blockEntity.getWaitDuration() / 2400.0;
   }

   public String getWaitDurationSeconds(double percent) {
      return String.format("%.2f", (double)Math.max(Math.round(percent * 2400.0), 0L) * 0.05);
   }

   public float getFluidLevel(float partialTick) {
      return this.blockEntity == null ? 0.0F : this.blockEntity.getFluidLevel(partialTick);
   }

   public Optional<LivingEntity> getChamberedEntity() {
      return this.blockEntity == null ? Optional.empty() : this.blockEntity.getChamberedEntity();
   }

   public Optional<IAbstractChangedEntity> getChamberedLatex() {
      return this.blockEntity == null ? Optional.empty() : this.blockEntity.getChamberedLatex();
   }

   public Optional<StasisChamberBlockEntity.ScheduledCommand> getCurrentCommand() {
      return this.blockEntity == null ? Optional.empty() : this.blockEntity.getCurrentCommand();
   }

   public ImmutableList<StasisChamberBlockEntity.ScheduledCommand> getScheduledCommands() {
      return this.blockEntity == null ? ImmutableList.of() : this.blockEntity.getScheduledCommands();
   }

   public Optional<TransfurVariant<?>> getConfiguredTransfurVariant() {
      return this.blockEntity == null ? Optional.empty() : this.blockEntity.getConfiguredTransfurVariant();
   }

   public boolean isChamberOpen() {
      return this.blockEntity == null ? false : (Boolean)this.blockEntity.getBlockState().getValue(StasisChamber.OPEN);
   }

   public float getChamberFillLevel(float partialTick) {
      return this.blockEntity == null ? 0.0F : this.blockEntity.getFluidLevel(partialTick);
   }

   public Optional<Fluid> getChamberFillFluid() {
      return this.blockEntity == null ? Optional.empty() : this.blockEntity.getFluidType();
   }

   public boolean openChamber() {
      if (this.blockEntity == null) {
         return false;
      } else {
         if (this.blockEntity.getBlockState().getBlock() instanceof StasisChamber chamber) {
            chamber.openDoor(this.blockEntity.getBlockState(), this.blockEntity.getLevel(), this.blockEntity.getBlockPos());
         }

         return (Boolean)this.blockEntity.getBlockState().getValue(StasisChamber.OPEN);
      }
   }

   public boolean closeChamber() {
      if (this.blockEntity == null) {
         return false;
      } else {
         if (this.blockEntity.getBlockState().getBlock() instanceof StasisChamber chamber) {
            chamber.closeDoor(this.blockEntity.getBlockState(), this.blockEntity.getLevel(), this.blockEntity.getBlockPos());
         }

         return !(Boolean)this.blockEntity.getBlockState().getValue(StasisChamber.OPEN);
      }
   }

   @Override
   public int getId() {
      return this.containerId;
   }

   @Override
   public Player getPlayer() {
      return this.accessor;
   }

   public void sendSimpleCommand(StasisChamberMenu.Command command) {
      CompoundTag tag = new CompoundTag();
      tag.putString("control", "command");
      tag.putInt("command", command.ordinal());
      this.setDirty(tag);
   }

   public void requestUpdate() {
      CompoundTag tag = new CompoundTag();
      tag.putString("control", "update");
      this.setDirty(tag);
   }

   public void inputProgram(String program) {
      CompoundTag tag = new CompoundTag();
      tag.putString("control", "program");
      tag.putString("program", program);
      this.setDirty(tag);
   }

   public void inputModification(String key, Tag value) {
      CompoundTag tag = new CompoundTag();
      tag.putString("control", "modify");
      CompoundTag modify = new CompoundTag();
      modify.put(key, value);
      tag.put("modify", modify);
      this.setDirty(tag);
   }

   public void inputWaitDuration(double percent) {
      CompoundTag tag = new CompoundTag();
      tag.putString("control", "waitDuration");
      tag.putInt("waitDuration", (int)(percent * 2400.0));
      this.setDirty(tag);
   }

   @Override
   public void update(CompoundTag payload, LogicalSide receiver, @Nullable ServerPlayer controller) {
      if (receiver.isServer() && this.blockEntity != null) {
         String control = payload.getString("control");
         if ("command".equals(control)) {
            int commandId = payload.getInt("command");
            if (commandId < 0 || commandId >= StasisChamberMenu.Command.values().length) {
               return;
            }

            StasisChamberMenu.Command.values()[commandId].handle(this);
         } else if ("program".equals(control)) {
            String program = payload.getString("program");
            this.blockEntity.inputProgram(program, controller);
         } else if ("modify".equals(control)) {
            if (payload.contains("modify")) {
               this.blockEntity.applyModifications(payload.getCompound("modify"));
            }
         } else if ("waitDuration".equals(control) && payload.contains("waitDuration")) {
            this.blockEntity.setWaitDuration(payload.getInt("waitDuration"), controller);
         }
      }
   }

   public static enum Command {
      NOOP(menu -> {
      }),
      OPEN_DOOR(StasisChamberMenu::openChamber),
      CLOSE_DOOR(StasisChamberMenu::closeChamber);

      private final Consumer<StasisChamberMenu> handler;

      private Command(Consumer<StasisChamberMenu> handler) {
         this.handler = handler;
      }

      public void handle(StasisChamberMenu menu) {
         this.handler.accept(menu);
      }
   }

   private static class HideableSlot extends Slot {
      private final Supplier<Boolean> shouldHide;

      public HideableSlot(Container container, int index, int x, int y, Supplier<Boolean> shouldHide) {
         super(container, index, x, y);
         this.shouldHide = shouldHide;
      }

      public boolean isActive() {
         return super.isActive() && !this.shouldHide.get();
      }
   }
}

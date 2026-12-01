package net.ltxprogrammer.changed.world.inventory;

import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import net.ltxprogrammer.changed.block.TextEnterable;
import net.ltxprogrammer.changed.computers.DiscData;
import net.ltxprogrammer.changed.init.ChangedDataComponents;
import net.ltxprogrammer.changed.init.ChangedMenus;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.fml.LogicalSide;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class ComputerMenu extends TextMenu {
   private DiscData data;
   private Path workingDir = Path.of("");
   private ItemStack serverDisk;
   private final Map<Integer, Slot> customSlots = new HashMap<>();

   public ComputerMenu(int id, Inventory inventory, BlockPos pos, BlockState state, TextEnterable textMenuBlockEntity) {
      super((MenuType<?>)ChangedMenus.COMPUTER.get(), id, inventory, pos, state, textMenuBlockEntity);
   }

   public ComputerMenu(int id, Inventory inventory, ItemStack disk) {
      super((MenuType<?>)ChangedMenus.COMPUTER.get(), id, inventory, null);
      this.serverDisk = disk;
      this.data = new DiscData(disk.getOrDefault(ChangedDataComponents.DISC_DATA, new CompoundTag()));
      inventory.removeItem(this.serverDisk);
      this.textCopy = disk.getOrDefault(ChangedDataComponents.DISC_TEXT, "");
   }

   public ComputerMenu(int id, Inventory inventory, FriendlyByteBuf extraData) {
      super((MenuType<?>)ChangedMenus.COMPUTER.get(), id, inventory, extraData);
      if (extraData != null) {
         this.serverDisk = null;
         this.data = null;
      }
   }

   @Override
   public boolean stillValid(@NotNull Player player) {
      return true;
   }

   @Override
   public boolean canEditExisting() {
      return true;
   }

   public void removed(Player player) {
      super.removed(player);
      player.addItem(this.serverDisk);
   }

   @Override
   public void update(CompoundTag payload, LogicalSide receiver, @Nullable ServerPlayer origin) {
      if (receiver.isServer() && this.serverDisk != null && this.data != null) {
         if (payload.contains("Text")) {
            this.textCopy = payload.getString("Text");
            this.textCopyLastReceived = this.textCopy;
            this.serverDisk.set(ChangedDataComponents.DISC_TEXT, this.textCopy);
         }

         this.setDirty(payload);
      } else if (receiver.isClient()) {
         this.textCopy = payload.getString("Text");
         this.textCopyLastReceived = this.textCopy;
         this.serverDisk.set(ChangedDataComponents.DISC_TEXT, this.textCopy);
      }
   }

   public CompoundTag requestRecipe(Path fullPath) {
      CompoundTag tag = new CompoundTag();
      tag.putString("op", ComputerMenu.Operation.GET_RECIPE.name());
      tag.putString("path", fullPath.toString());
      return tag;
   }

   public DiscData getData() {
      return this.data;
   }

   public Path getWorkingDir() {
      return this.workingDir;
   }

   public void setWorkingDir(Path workingDir) {
      this.workingDir = workingDir;
   }

   public static enum Operation {
      GET_RECIPE;
   }
}

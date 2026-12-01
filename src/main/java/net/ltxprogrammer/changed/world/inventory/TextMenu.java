package net.ltxprogrammer.changed.world.inventory;

import javax.annotation.Nullable;
import net.ltxprogrammer.changed.block.TextEnterable;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.fml.LogicalSide;
import org.jetbrains.annotations.NotNull;

public abstract class TextMenu extends AbstractContainerMenu implements UpdateableMenu {
   @Nullable
   protected final BlockPos blockPos;
   @NotNull
   protected final BlockState blockState;
   @Nullable
   protected final TextEnterable textMenuBlockEntity;
   protected final Level level;
   protected final Player player;
   public String textCopy = "";
   public String textCopyLastReceived = "";

   public TextMenu(MenuType<?> type, int id, Inventory inventory, BlockPos pos, BlockState state, TextEnterable textMenuBlockEntity) {
      super(type, id);
      this.level = inventory.player.level();
      this.player = inventory.player;
      this.blockPos = pos;
      this.blockState = state;
      this.textMenuBlockEntity = textMenuBlockEntity;
      this.textCopy = textMenuBlockEntity.getText();
   }

   public TextMenu(MenuType<?> type, int id, Inventory inventory, FriendlyByteBuf extraData) {
      super(type, id);
      this.level = inventory.player.level();
      this.player = inventory.player;
      this.blockPos = null;
      this.blockState = Blocks.AIR.defaultBlockState();
      this.textMenuBlockEntity = null;
      if (extraData != null) {
         this.textCopy = extraData.readUtf();
         this.textCopyLastReceived = this.textCopy;
      }
   }

   public ItemStack quickMoveStack(Player p_38941_, int p_38942_) {
      return ItemStack.EMPTY;
   }

   public boolean canEditExisting() {
      return false;
   }

   public boolean stillValid(Player player) {
      return this.textMenuBlockEntity != null && !this.textMenuBlockEntity.getSelf().isRemoved() && !player.isSpectator();
   }

   @Override
   public int getId() {
      return this.containerId;
   }

   @Override
   public Player getPlayer() {
      return this.player;
   }

   @Override
   public void update(CompoundTag payload, LogicalSide receiver, @Nullable ServerPlayer origin) {
      if (receiver.isServer() && this.textMenuBlockEntity != null) {
         if (payload.contains("Text")) {
            this.textCopy = payload.getString("Text");
            this.textCopyLastReceived = this.textCopy;
            this.textMenuBlockEntity.setText(this.textCopy);
         } else {
            CompoundTag data = new CompoundTag();
            data.putString("Text", this.textCopy);
            this.setDirty(data);
         }
      } else if (receiver.isClient()) {
         this.textCopy = payload.getString("Text");
         this.textCopyLastReceived = this.textCopy;
      }
   }

   public void setText(String text) {
      if (!this.level.isClientSide && this.textMenuBlockEntity != null) {
         this.textMenuBlockEntity.setText(text);
      } else {
         this.textCopy = text;
         CompoundTag tag = new CompoundTag();
         tag.putString("Text", text);
         this.setDirty(tag);
      }
   }
}

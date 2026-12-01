package net.ltxprogrammer.changed.world.inventory;

import java.util.ArrayList;
import java.util.List;
import net.ltxprogrammer.changed.block.entity.KeypadBlockEntity;
import net.ltxprogrammer.changed.init.ChangedMenus;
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
import org.jetbrains.annotations.Nullable;

public class KeypadMenu extends AbstractContainerMenu implements UpdateableMenu {
   private final BlockPos blockPos;
   private final BlockState blockState;
   private final KeypadBlockEntity blockEntity;
   private final Level level;
   private final Player player;

   public KeypadMenu(int id, Inventory inventory, BlockPos pos, BlockState state, KeypadBlockEntity blockEntity) {
      super((MenuType)ChangedMenus.KEYPAD.get(), id);
      this.level = inventory.player.level();
      this.player = inventory.player;
      this.blockPos = pos;
      this.blockState = state;
      this.blockEntity = blockEntity;
   }

   public KeypadMenu(int id, Inventory inventory, FriendlyByteBuf extraData) {
      super((MenuType)ChangedMenus.KEYPAD.get(), id);
      this.level = inventory.player.level();
      this.player = inventory.player;
      this.blockPos = null;
      this.blockState = Blocks.AIR.defaultBlockState();
      this.blockEntity = null;
   }

   public ItemStack quickMoveStack(Player p_38941_, int p_38942_) {
      return ItemStack.EMPTY;
   }

   public boolean stillValid(Player player) {
      return this.blockEntity != null && !this.blockEntity.isRemoved() && !player.isSpectator();
   }

   public void useCode(List<Byte> attemptedCode) {
      if (this.level.isClientSide) {
         CompoundTag tag = new CompoundTag();
         tag.putByteArray("Code", attemptedCode);
         this.setDirty(tag);
      } else {
         if (this.blockEntity == null) {
            return;
         }

         this.blockEntity.useCode(attemptedCode);
      }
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
      if (receiver.isServer()) {
         try {
            byte[] code = payload.getByteArray("Code");
            List<Byte> codeList = new ArrayList<>();

            for (byte b : code) {
               codeList.add(b);
            }

            this.useCode(codeList);
         } catch (Exception var10) {
            var10.printStackTrace();
         }
      }
   }
}

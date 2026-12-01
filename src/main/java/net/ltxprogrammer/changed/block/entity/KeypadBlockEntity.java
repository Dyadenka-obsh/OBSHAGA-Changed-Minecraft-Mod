package net.ltxprogrammer.changed.block.entity;

import java.util.List;
import net.ltxprogrammer.changed.block.KeypadBlock;
import net.ltxprogrammer.changed.init.ChangedBlockEntities;
import net.ltxprogrammer.changed.init.ChangedBlocks;
import net.ltxprogrammer.changed.init.ChangedSounds;
import net.ltxprogrammer.changed.world.inventory.KeypadMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.registries.DeferredHolder;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class KeypadBlockEntity extends BlockEntity implements MenuProvider {
   public byte[] code = null;
   private static final Component SET_PASSWORD = Component.translatable("container.changed.keypad_first");
   private static final Component ENTER_PASSWORD = Component.translatable("container.changed.keypad");

   public KeypadBlockEntity(BlockPos blockPos, BlockState blockState) {
      super((BlockEntityType)ChangedBlockEntities.KEYPAD.get(), blockPos, blockState);
   }

   @Override
   protected void saveAdditional(@NotNull CompoundTag tag, net.minecraft.core.HolderLookup.Provider registries) {
      super.saveAdditional(tag, registries);
      if (this.code != null) {
         tag.putByteArray("Code", this.code);
      }
   }

   @Override
   protected void loadAdditional(@NotNull CompoundTag tag, net.minecraft.core.HolderLookup.Provider registries) {
      super.loadAdditional(tag, registries);
      if (tag.contains("Code")) {
         this.code = tag.getByteArray("Code");
      }
   }

   public Component getDisplayName() {
      return this.code == null ? SET_PASSWORD : ENTER_PASSWORD;
   }

   @Nullable
   public AbstractContainerMenu createMenu(int id, Inventory inv, Player player) {
      return new KeypadMenu(id, inv, this.worldPosition, this.getBlockState(), this);
   }

   private void playSound(DeferredHolder<SoundEvent, SoundEvent> event, float volume, float pitch) {
      if (this.level instanceof ServerLevel serverLevel) {
         ChangedSounds.broadcastSound(serverLevel, event, this.worldPosition, volume, pitch);
      }
   }

   private void playUnlockSuccess() {
      this.playSound(ChangedSounds.KEYPAD_UNLOCK_SUCCESS, 1.0F, 1.0F);
   }

   private void playUnlockFail() {
      this.playSound(ChangedSounds.KEYPAD_UNLOCK_FAIL, 1.0F, 1.0F);
   }

   private void playLock() {
      this.playSound(ChangedSounds.KEYPAD_LOCK, 1.0F, 1.0F);
   }

   private void setCode(List<Byte> newCode) {
      if (this.code == null) {
         this.code = new byte[newCode.size()];

         for (int i = 0; i < this.code.length; i++) {
            this.code[i] = newCode.get(i);
         }
      }
   }

   public void useCode(List<Byte> attemptedCode) {
      if (this.level != null) {
         if (this.code == null) {
            this.setCode(attemptedCode);
            this.level.setBlockAndUpdate(this.worldPosition, (BlockState)this.getBlockState().setValue(KeypadBlock.POWERED, Boolean.FALSE));
            this.setBlockState((BlockState)this.getBlockState().setValue(KeypadBlock.POWERED, Boolean.FALSE));
            this.playLock();
         } else {
            if (!(Boolean)this.getBlockState().getValue(KeypadBlock.POWERED)) {
               if (attemptedCode.size() != this.code.length) {
                  this.playUnlockFail();
                  return;
               }

               for (int idx = 0; idx < this.code.length; idx++) {
                  if (attemptedCode.get(idx) != this.code[idx]) {
                     this.playUnlockFail();
                     return;
                  }
               }

               BlockState nState = this.getBlockState().setValue(KeypadBlock.POWERED, Boolean.TRUE);
               this.level.setBlockAndUpdate(this.worldPosition, nState);
               if (this.getBlockState().getBlock() instanceof KeypadBlock keypadBlock) {
                  keypadBlock.updateNeighbours(nState, this.level, this.worldPosition);
               }
               this.level.scheduleTick(this.worldPosition, this.getBlockState().getBlock(), 20);
               this.playLock();
            }
         }
      }
   }
}

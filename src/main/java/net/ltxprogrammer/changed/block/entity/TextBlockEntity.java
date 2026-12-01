package net.ltxprogrammer.changed.block.entity;

import net.ltxprogrammer.changed.block.TextEnterable;
import net.ltxprogrammer.changed.block.TextMenuProvider;
import net.ltxprogrammer.changed.init.ChangedBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class TextBlockEntity extends BlockEntity implements MenuProvider, TextEnterable {
   public String text = "";
   private static final Component NOTE = Component.translatable("container.changed.note");

   public TextBlockEntity(BlockPos pos, BlockState state) {
      super((BlockEntityType)ChangedBlockEntities.TEXT_BLOCK_ENTITY.get(), pos, state);
   }

   @Override
   protected void saveAdditional(@NotNull CompoundTag tag, net.minecraft.core.HolderLookup.Provider registries) {
      super.saveAdditional(tag, registries);
      tag.putString("Text", this.text);
   }

   @Override
   protected void loadAdditional(@NotNull CompoundTag tag, net.minecraft.core.HolderLookup.Provider registries) {
      super.loadAdditional(tag, registries);
      if (tag.contains("Text")) {
         this.text = tag.getString("Text");
      }
   }

   public Component getDisplayName() {
      return NOTE;
   }

   @Nullable
   public AbstractContainerMenu createMenu(int id, Inventory inv, Player player) {
      return this.getBlockState().getBlock() instanceof TextMenuProvider provider
         ? provider.createMenu(this.getBlockState(), player.level(), this.worldPosition, id, inv, player)
         : null;
   }

   @Override
   public void setText(String text) {
      if (this.text.isEmpty()) {
         this.text = text;
      }
   }

   @Override
   public String getText() {
      return this.text;
   }

   @Override
   public BlockEntity getSelf() {
      return this;
   }
}

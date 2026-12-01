package net.ltxprogrammer.changed.block;

import net.ltxprogrammer.changed.init.ChangedBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

import org.jetbrains.annotations.Nullable;

public interface TextMenuProvider {
   @Nullable
   AbstractContainerMenu createMenu(BlockState var1, BlockGetter var2, BlockPos var3, int var4, Inventory var5, Player var6);

   default void openMenu(Player player, MenuProvider provider, BlockPos blockPos) {
      if (player instanceof ServerPlayer serverPlayer) {
         this.openMenu(serverPlayer, provider, blockPos);
      }
   }

   default void openMenu(ServerPlayer player, MenuProvider provider, BlockPos blockPos) {
      player.openMenu(
         provider,
         extra -> player.level()
               .getBlockEntity(blockPos, ChangedBlockEntities.TEXT_BLOCK_ENTITY.get())
               .ifPresent(blockEntity -> extra.writeUtf(blockEntity.text))
      );
   }
}

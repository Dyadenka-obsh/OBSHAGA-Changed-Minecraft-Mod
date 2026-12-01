package net.ltxprogrammer.changed.world.inventory;

import net.ltxprogrammer.changed.network.ChangedPackets;
import net.ltxprogrammer.changed.network.packet.MenuUpdatePacket;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.neoforged.fml.LogicalSide;

import org.jetbrains.annotations.Nullable;

public interface UpdateableMenu {
   default void setDirty(CompoundTag tag) {
      Player player = this.getPlayer();
      if (player.level().isClientSide) {
         ChangedPackets.sendToServer(new MenuUpdatePacket(this.getId(), tag));
      } else {
         ChangedPackets.sendToPlayer((ServerPlayer)player, new MenuUpdatePacket(this.getId(), tag));
      }
   }

   int getId();

   Player getPlayer();

   void update(CompoundTag var1, LogicalSide var2, @Nullable ServerPlayer var3);
}

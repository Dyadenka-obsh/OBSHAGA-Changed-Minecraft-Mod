package net.ltxprogrammer.changed.network.packet;

import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import net.ltxprogrammer.changed.Changed;
import net.ltxprogrammer.changed.util.UniversalDist;
import net.ltxprogrammer.changed.world.inventory.GuiStateProvider;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.jetbrains.annotations.NotNull;

public class SyncSwitchPacket implements ChangedPacket {
   public static final CustomPacketPayload.Type<SyncSwitchPacket> TYPE = new CustomPacketPayload.Type<>(Changed.modResource("sync_switch"));
   private final int containerId;
   private final boolean state;
   private final ResourceLocation name;

   public SyncSwitchPacket(int containerId, boolean state, ResourceLocation name) {
      this.containerId = containerId;
      this.state = state;
      this.name = name;
   }

   public SyncSwitchPacket(net.ltxprogrammer.changed.client.gui.InfuserScreen.Switch switchWidget) {
      this(switchWidget.containerScreen.getMenu().containerId, switchWidget.selected(), switchWidget.getName());
   }

   public static SyncSwitchPacket of(net.ltxprogrammer.changed.client.gui.InfuserScreen.Switch switchWidget) {
      return new SyncSwitchPacket(switchWidget);
   }

   public SyncSwitchPacket(RegistryFriendlyByteBuf buffer) {
      this.containerId = buffer.readInt();
      this.state = buffer.readBoolean();
      this.name = buffer.readResourceLocation();
   }

   @NotNull
   @Override
   public CustomPacketPayload.Type<SyncSwitchPacket> type() {
      return TYPE;
   }

   @Override
   public void write(RegistryFriendlyByteBuf buffer) {
      buffer.writeInt(this.containerId);
      buffer.writeBoolean(this.state);
      buffer.writeResourceLocation(this.name);
   }

   @Override
   public CompletableFuture<Void> handle(IPayloadContext context, CompletableFuture<Level> levelFuture, Executor sidedExecutor) {
      Player player = Objects.requireNonNullElseGet(context.player(), UniversalDist::getLocalPlayer);
      if (player != null && player.containerMenu.containerId == this.containerId && player.containerMenu instanceof GuiStateProvider menu) {
         menu.getState().put(this.name.toString(), this.state);
         return CompletableFuture.completedFuture(null);
      } else {
         return CompletableFuture.failedFuture(new IllegalStateException());
      }
   }
}

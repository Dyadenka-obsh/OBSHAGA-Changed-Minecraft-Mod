package net.ltxprogrammer.changed.network;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import net.ltxprogrammer.changed.Changed;
import net.ltxprogrammer.changed.ability.AbstractAbility;
import net.ltxprogrammer.changed.ability.GrabEntityAbility;
import net.ltxprogrammer.changed.ability.GrabEntityAbilityInstance;
import net.ltxprogrammer.changed.init.ChangedAbilities;
import net.ltxprogrammer.changed.init.ChangedRegistry;
import net.ltxprogrammer.changed.network.packet.ChangedPacket;
import net.ltxprogrammer.changed.process.ProcessTransfur;
import net.ltxprogrammer.changed.util.EntityUtil;
import net.ltxprogrammer.changed.world.inventory.AbilityRadialMenu;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.neoforged.fml.LogicalSide;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.jetbrains.annotations.NotNull;

public class VariantAbilityActivate implements ChangedPacket {
   public static final CustomPacketPayload.Type<VariantAbilityActivate> TYPE = new CustomPacketPayload.Type<>(Changed.modResource("variant_ability_activate"));
   final int id;
   final boolean keyDown;
   final AbstractAbility<?> ability;

   public static VariantAbilityActivate openRadial(Player player) {
      return new VariantAbilityActivate(player, false);
   }

   public VariantAbilityActivate(Player player, boolean keyDown, AbstractAbility<?> ability) {
      this.id = player.getId();
      this.keyDown = keyDown;
      this.ability = ability;
   }

   public VariantAbilityActivate(Player player, boolean keyDown) {
      this.id = player.getId();
      this.keyDown = keyDown;
      this.ability = null;
   }

   public VariantAbilityActivate(RegistryFriendlyByteBuf buffer) {
      this.id = buffer.readVarInt();
      this.keyDown = buffer.readBoolean();
      this.ability = ChangedRegistry.ABILITY.readRegistryObject(buffer);
   }

   @NotNull
   @Override
   public CustomPacketPayload.Type<VariantAbilityActivate> type() {
      return TYPE;
   }

   @Override
   public void write(RegistryFriendlyByteBuf buffer) {
      buffer.writeVarInt(this.id);
      buffer.writeBoolean(this.keyDown);
      ChangedRegistry.ABILITY.writeRegistryObject(buffer, this.ability);
   }

   @Override
   public CompletableFuture<Void> handle(IPayloadContext context, CompletableFuture<Level> levelFuture, Executor sidedExecutor) {
      if (context.flow().getReceptionSide() == LogicalSide.CLIENT) {
         return levelFuture.thenAccept(level -> ProcessTransfur.ifPlayerTransfurred(EntityUtil.playerOrNull(level.getEntity(this.id)), (player, variant) -> {
               if (!variant.isTemporaryFromSuit()) {
                  if (this.ability != null) {
                     variant.setSelectedAbility(this.ability);
                  }

                  if ((this.keyDown || this.ability != null) && variant.abilityKey.getFlipCount() < 6) {
                     variant.abilityKey.queueKeyState(this.keyDown);
                  }
               }
            }));
      } else {
         if (!(context.player() instanceof ServerPlayer sender) || sender.getId() != this.id) {
            return CompletableFuture.failedFuture(new IllegalArgumentException("Incorrect UUID for sending player"));
         }
         return levelFuture.thenAccept(
            level -> ProcessTransfur.ifPlayerTransfurred(
                  sender,
                  variant -> {
                     GrabEntityAbility.getGrabberSafe(sender)
                        .ifPresent(
                           entity -> {
                              if (entity.<GrabEntityAbilityInstance>getAbilityInstanceSafe(
                                    (AbstractAbility<GrabEntityAbilityInstance>)ChangedAbilities.GRAB_ENTITY_ABILITY.get()
                                 )
                                 .map(ability -> ability.grabbedHasControl)
                                 .orElse(false)) {
                                 entity.getEntity().interact(sender, InteractionHand.MAIN_HAND);
                              }
                           }
                        );
                     if (!variant.isTemporaryFromSuit()) {
                        if (this.ability != null) {
                           variant.setSelectedAbility(this.ability);
                        }

                        if (this.keyDown || this.ability != null) {
                           if (variant.abilityKey.getFlipCount() < 6) {
                              variant.abilityKey.queueKeyState(this.keyDown);
                           }
                        } else if (!sender.isUsingItem()) {
                           sender.openMenu(
                              new SimpleMenuProvider((id, inventory, givenPlayer) -> new AbilityRadialMenu(id, inventory), AbilityRadialMenu.CONTAINER_TITLE)
                           );
                        }

                        ChangedPackets.sendToPlayersTrackingEntity(sender, this);
                     }
                  }
               )
         );
      }
   }
}

package net.ltxprogrammer.changed.init;
import net.ltxprogrammer.changed.network.ChangedPackets;

import com.mojang.blaze3d.platform.InputConstants.Type;
import net.ltxprogrammer.changed.Changed;
import net.ltxprogrammer.changed.ability.AbstractAbility;
import net.ltxprogrammer.changed.ability.GrabEntityAbility;
import net.ltxprogrammer.changed.ability.GrabEntityAbilityInstance;
import net.ltxprogrammer.changed.network.ExtraJumpKeybind;
import net.ltxprogrammer.changed.network.VariantAbilityActivate;
import net.ltxprogrammer.changed.process.ProcessTransfur;
import net.ltxprogrammer.changed.tutorial.ChangedTutorial;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.player.LocalPlayer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.InputEvent.Key;
import net.neoforged.neoforge.client.settings.KeyConflictContext;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.EventBusSubscriber.Bus;

@EventBusSubscriber(
   bus = Bus.MOD,
   value = {Dist.CLIENT}
)
public class ChangedKeyMappings {
   public static final KeyMapping SELECT_ABILITY = new KeyMapping(
      "key.changed.variant_ability", KeyConflictContext.IN_GAME, Type.KEYSYM, 82, "key.categories.ui"
   ) {
      public void setDown(boolean newState) {
         super.setDown(newState);
         if (newState) {
            LocalPlayer local = Minecraft.getInstance().player;
            GrabEntityAbility.getGrabberSafe(local)
               .ifPresent(
                  entity -> {
                     if (entity.<GrabEntityAbilityInstance>getAbilityInstanceSafe(
                           (AbstractAbility<GrabEntityAbilityInstance>)ChangedAbilities.GRAB_ENTITY_ABILITY.get()
                        )
                        .map(ability -> ability.grabbedHasControl)
                        .orElse(false)) {
                        ChangedPackets.sendToServer(VariantAbilityActivate.openRadial(local));
                     }
                  }
               );
            ProcessTransfur.ifPlayerTransfurred(local, variant -> {
               if (!variant.isTemporaryFromSuit()) {
                  ChangedPackets.sendToServer(VariantAbilityActivate.openRadial(local));
                  ChangedTutorial.triggerOnOpenRadial();
               }
            });
         }
      }
   };
   public static final KeyMapping USE_ABILITY = new KeyMapping(
      "key.changed.use_ability", KeyConflictContext.IN_GAME, Type.KEYSYM, 90, "key.categories.movement"
   ) {
      public void setDown(boolean newState) {
         super.setDown(newState);
         LocalPlayer local = Minecraft.getInstance().player;
         ProcessTransfur.ifPlayerTransfurred(local, variant -> {
            assert local != null;

            if (!variant.isTemporaryFromSuit()) {
               if (variant.abilityKey.queueKeyState(newState)) {
                  ChangedTutorial.triggerOnUseAbility(variant.getSelectedAbility());
                  ChangedPackets.sendToServer(new VariantAbilityActivate(local, newState, variant.selectedAbility));
               }
            }
         });
      }
   };

   @SubscribeEvent
   public static void registerKeyBindings(RegisterKeyMappingsEvent event) {
      event.register(SELECT_ABILITY);
      event.register(USE_ABILITY);
   }

   @EventBusSubscriber({Dist.CLIENT})
   public static class KeyEventListener {
      @SubscribeEvent
      public static void onKeyInput(Key event) {
         LocalPlayer local = Minecraft.getInstance().player;
         Options options = Minecraft.getInstance().options;
         if (local != null) {
            if (Minecraft.getInstance().screen == null && event.getKey() == options.keyJump.getKey().getValue() && event.getAction() == 1 && !local.onGround()) {
               ProcessTransfur.ifPlayerTransfurred(local, variant -> {
                  if (variant.getParent().canDoubleJump()) {
                     if (variant.getJumpCharges() > 0) {
                        variant.decJumpCharges();
                        local.jumpFromGround();
                        ChangedPackets.sendToServer(new ExtraJumpKeybind());
                     }
                  }
               });
            }
         }
      }
   }
}

package net.ltxprogrammer.changed.world;

import net.ltxprogrammer.changed.Changed;
import net.ltxprogrammer.changed.data.AccessorySlots;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.LeftClickEmpty;

@EventBusSubscriber(modid = Changed.MODID)
public abstract class EventHandler {
   @SubscribeEvent
   public static void onEmptySwingEvent(LeftClickEmpty event) {
      AccessorySlots.getForEntity(event.getEntity()).ifPresent(slots -> slots.onEntitySwing(event.getHand()));
   }

   @SubscribeEvent
   public static void onEntityAttackedEvent(LivingIncomingDamageEvent event) {
      AccessorySlots.getForEntity(event.getEntity()).map(slots -> slots.onEntityDamage(event.getSource(), event.getAmount())).ifPresent(event::setAmount);
   }
}

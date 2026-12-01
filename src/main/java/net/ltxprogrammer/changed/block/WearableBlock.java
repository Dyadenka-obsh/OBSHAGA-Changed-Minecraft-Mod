package net.ltxprogrammer.changed.block;

import net.ltxprogrammer.changed.Changed;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.EntityTickEvent;

public interface WearableBlock {
    EquipmentSlot getEquipmentSlot();

    void wearTick(LivingEntity entity, ItemStack stack);

    @EventBusSubscriber(modid = Changed.MODID)
    class Event {
        @SubscribeEvent
        public static void onEntityTick(EntityTickEvent.Post event) {
            if (event.getEntity() instanceof LivingEntity living) {
                for (ItemStack itemStack : living.getArmorSlots()) {
                    if (itemStack.getItem() instanceof BlockItem blockItem && blockItem.getBlock() instanceof WearableBlock wearableBlock) {
                        wearableBlock.wearTick(living, itemStack);
                    }
                }
            }
        }
    }
}

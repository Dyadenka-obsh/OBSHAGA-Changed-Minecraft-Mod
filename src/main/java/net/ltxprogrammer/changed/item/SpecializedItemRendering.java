package net.ltxprogrammer.changed.item;

import java.util.function.Consumer;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ModelEvent.RegisterAdditional;
import org.jetbrains.annotations.Nullable;

public interface SpecializedItemRendering {
    static boolean isGUI(ItemDisplayContext type) {
        return type == ItemDisplayContext.GUI || type == ItemDisplayContext.GROUND || type == ItemDisplayContext.FIXED;
    }

    @Nullable
    ModelResourceLocation getModelLocation(ItemStack itemStack, ItemDisplayContext type);

    void loadSpecialModels(Consumer<ModelResourceLocation> loader);

    @EventBusSubscriber(modid = "changed", bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
    class Event {
        @SubscribeEvent
        public static void onModelRegistryEvent(RegisterAdditional event) {
            BuiltInRegistries.ITEM.forEach(item -> {
                if (item instanceof SpecializedItemRendering specialized) {
                    specialized.loadSpecialModels(event::register);
                }
            });
        }
    }
}

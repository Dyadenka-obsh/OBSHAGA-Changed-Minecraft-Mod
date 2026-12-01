package net.ltxprogrammer.changed.item;

import java.util.function.Supplier;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.DeferredSpawnEggItem;
import net.neoforged.neoforge.registries.DeferredHolder;

public class SimpleSpawnEggItem extends DeferredSpawnEggItem {
    private static final String baseText = "item.changed.simple_spawn_egg";
    private static final Component AWAITING = Component.translatable("item.changed.simple_spawn_egg.loading");
    private final Supplier<? extends EntityType<? extends Mob>> type;
    private Component name = AWAITING;

    public SimpleSpawnEggItem(Supplier<? extends EntityType<? extends Mob>> type, int backgroundColor, int highlightColor, Properties props) {
        super(type, backgroundColor, highlightColor, props);
        this.type = type;
    }

    @Override
    public Component getName(ItemStack stack) {
        if (name == AWAITING && (!(type instanceof DeferredHolder<?, ?> holder) || holder.isBound()))
            name = Component.translatable(baseText, type.get().getDescription());
        return name;
    }
}

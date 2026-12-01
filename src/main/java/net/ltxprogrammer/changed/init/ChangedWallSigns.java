package net.ltxprogrammer.changed.init;

import net.ltxprogrammer.changed.Changed;
import net.ltxprogrammer.changed.entity.decoration.WallSignVariant;
import net.ltxprogrammer.changed.item.WallSignItem;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ChangedWallSigns {
    public static final DeferredRegister<WallSignVariant> REGISTRY = ChangedRegistry.WALL_SIGN_VARIANT.createDeferred(Changed.MODID);
    public static final DeferredHolder<WallSignVariant, WallSignVariant> DO_NOT_TOUCH = register(32, 24, "do_not_touch");
    public static final DeferredHolder<WallSignVariant, WallSignVariant> SQUID = register(32, 24, "squid");
    public static final DeferredHolder<WallSignVariant, WallSignVariant> PROTOTYPE = register(32, 24, "prototype");
    public static final DeferredHolder<WallSignVariant, WallSignVariant> CAT = register(32, 24, "cat");
    public static final DeferredHolder<WallSignVariant, WallSignVariant> DO_NOT_TOUCH_LATEXES = register(20, 40, "do_not_touch_latexes");
    public static final DeferredHolder<WallSignVariant, WallSignVariant> DO_NOT_SPEAK_WITH_DARK_LATEXES = register(20, 40, "do_not_speak_with_dark_latexes");

    private static DeferredHolder<WallSignVariant, WallSignVariant> register(int width, int height, String name) {
        DeferredHolder<Item, Item> item = ChangedItems.REGISTRY.register("wall_sign_" + name, () -> new WallSignItem(new Item.Properties()));
        return REGISTRY.register(name, () -> new WallSignVariant(width, height, item));
    }
}

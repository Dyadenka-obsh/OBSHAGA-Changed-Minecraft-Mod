package net.ltxprogrammer.changed.item;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;
import java.util.function.Supplier;
import net.ltxprogrammer.changed.Changed;
import net.ltxprogrammer.changed.init.ChangedBlocks;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.furnace.FurnaceFuelBurnTimeEvent;

@EventBusSubscriber(modid = Changed.MODID)
public class FurnaceFuel {
    private static final Map<Supplier<? extends Item>, Function<ItemStack, Integer>> BURN_TIMES = new HashMap<>();

    public static void addItemBurnTime(Supplier<? extends Item> item, Function<ItemStack, Integer> fn) {
        BURN_TIMES.put(item, fn);
    }

    public static void addBlockBurnTime(Supplier<? extends Block> block, Function<ItemStack, Integer> fn) {
        BURN_TIMES.put(() -> block.get().asItem(), fn);
    }

    public static void addItemBurnTime(Supplier<? extends Item> item, int fixedTime) {
        addItemBurnTime(item, stack -> fixedTime);
    }

    public static void addBlockBurnTime(Supplier<? extends Block> block, int fixedTime) {
        addBlockBurnTime(block, stack -> fixedTime);
    }

    @SubscribeEvent
    public static void onBurnItem(FurnaceFuelBurnTimeEvent event) {
        BURN_TIMES.forEach((item, fn) -> {
            if (event.getItemStack().is(item.get())) {
                event.setBurnTime(fn.apply(event.getItemStack()));
            }
        });
    }

    static {
        addBlockBurnTime(ChangedBlocks.BEEHIVE_WALL, 200);
        addBlockBurnTime(ChangedBlocks.BOOK_STACK, 150);
        addBlockBurnTime(ChangedBlocks.BOX_PILE, 300);
        addBlockBurnTime(ChangedBlocks.CARDBOARD_BOX_TALL, 200);
        addBlockBurnTime(ChangedBlocks.CARDBOARD_BOX, 100);
        addBlockBurnTime(ChangedBlocks.ORANGE_LAB_CARPETING, 100);
        addBlockBurnTime(ChangedBlocks.ORANGE_TREE_SAPLING, 100);
        addBlockBurnTime(ChangedBlocks.TILES_GREENHOUSE, 300);
        addBlockBurnTime(ChangedBlocks.WALL_GREENHOUSE, 300);
    }
}

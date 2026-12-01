package net.ltxprogrammer.changed.item;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.JukeboxSong;

public class LatexRecordItem extends LoopedRecordItem {
    private static final Component NAME = Component.translatable("item.changed.latex_music_disc");

    public LatexRecordItem(ResourceKey<JukeboxSong> song, Properties properties) {
        super(song, properties);
    }

    @Override
    public Component getName(ItemStack stack) {
        return NAME;
    }
}

package net.ltxprogrammer.changed.item;

import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.JukeboxSong;

public class LoopedRecordItem extends Item {
    public LoopedRecordItem(ResourceKey<JukeboxSong> song, Properties properties) {
        super(properties.jukeboxPlayable(song));
    }
}

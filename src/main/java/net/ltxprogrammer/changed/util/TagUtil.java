package net.ltxprogrammer.changed.util;

import com.mojang.logging.LogUtils;
import java.util.HashSet;
import java.util.Map;
import java.util.Objects;
import java.util.function.BiConsumer;
import java.util.function.Function;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.IntTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import org.apache.logging.log4j.util.TriConsumer;
import org.slf4j.Logger;

public class TagUtil {
    public static final Logger LOGGER = LogUtils.getLogger();

    public static void replace(CompoundTag from, CompoundTag target) {
        HashSet<String> oldKeys = new HashSet<>(target.getAllKeys());
        oldKeys.forEach(target::remove);
        from.getAllKeys().forEach(key -> target.put(key, Objects.requireNonNull(from.get(key))));
    }

    public static String getStringOrDefault(@Nullable CompoundTag tag, String name, String _default) {
        return tag != null && tag.contains(name) ? tag.getString(name) : _default;
    }

    public static String getStringOrDefault(@Nullable ItemStack item, String name, String _default) {
        if (item == null || item.isEmpty()) return _default;
        CustomData customData = item.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY);
        return customData.isEmpty() ? _default : getStringOrDefault(customData.copyTag(), name, _default);
    }

    public static boolean getBooleanOrDefault(@Nullable CompoundTag tag, String name, boolean _default) {
        return tag != null && tag.contains(name) ? tag.getBoolean(name) : _default;
    }

    public static boolean getBooleanOrDefault(@Nullable ItemStack item, String name, boolean _default) {
        if (item == null || item.isEmpty()) return _default;
        CustomData customData = item.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY);
        return customData.isEmpty() ? _default : getBooleanOrDefault(customData.copyTag(), name, _default);
    }

    public static BlockPos getBlockPos(CompoundTag cTag, String name) {
        ListTag tag = (ListTag) cTag.get(name);
        return new BlockPos(tag.getInt(0), tag.getInt(1), tag.getInt(2));
    }

    public static ResourceLocation getResourceLocation(CompoundTag cTag, String name) {
        return ResourceLocation.tryParse(cTag.getString(name));
    }

    public static ResourceLocation getResourceLocation(CompoundTag cTag, String name, Function<String, String> fixer) {
        return cTag.getString(name).isEmpty() ? null : ResourceLocation.tryParse(fixer.apply(cTag.getString(name)));
    }

    public static void putBlockPos(CompoundTag cTag, String name, BlockPos pos) {
        ListTag tag = new ListTag();
        tag.add(IntTag.valueOf(pos.getX()));
        tag.add(IntTag.valueOf(pos.getY()));
        tag.add(IntTag.valueOf(pos.getZ()));
        cTag.put(name, tag);
    }

    public static void putResourceLocation(CompoundTag cTag, String name, ResourceLocation location) {
        if (location != null) {
            cTag.putString(name, location.toString());
        }
    }

    public static <T, V> CompoundTag createMap(Map<T, V> map, TriConsumer<T, V, CompoundTag> consumer) {
        CompoundTag tag = new CompoundTag();
        map.forEach((key, value) -> {
            if (key == null) {
                LOGGER.warn("Encountered null attribute, skipping");
            } else {
                consumer.accept(key, value, tag);
            }
        });
        return tag;
    }

    public static void readMap(CompoundTag mapTag, BiConsumer<String, CompoundTag> consumer) {
        mapTag.getAllKeys().forEach(key -> consumer.accept(key, mapTag));
    }
}

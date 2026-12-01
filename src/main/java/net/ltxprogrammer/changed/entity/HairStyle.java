package net.ltxprogrammer.changed.entity;

import com.google.common.collect.ImmutableList;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import net.ltxprogrammer.changed.Changed;
import net.ltxprogrammer.changed.init.ChangedRegistry;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.fml.common.asm.enumextension.IExtensibleEnum;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.jetbrains.annotations.Nullable;

public class HairStyle {
    public static final DeferredRegister<HairStyle> REGISTRY = ChangedRegistry.HAIR_STYLE.createDeferred(Changed.MODID);

    @Nullable
    public final HairStyle.Collection collection;
    public final List<ResourceLocation> textureLayers;

    public static final DeferredHolder<HairStyle, HairStyle> BALD = REGISTRY.register("bald", with(HairStyle.Collection.MALE));
    public static final DeferredHolder<HairStyle, HairStyle> LONG_MESSY = REGISTRY.register(
        "long_messy", with(HairStyle.Collection.FEMALE, Changed.modResource("textures/hair/long_messy.png"))
    );
    public static final DeferredHolder<HairStyle, HairStyle> SHORT_MESSY = REGISTRY.register(
        "short_messy", with(HairStyle.Collection.MALE, Changed.modResource("textures/hair/short_messy.png"))
    );
    public static final DeferredHolder<HairStyle, HairStyle> LONG_KEPT = REGISTRY.register(
        "long_kept", with(HairStyle.Collection.FEMALE, Changed.modResource("textures/hair/long_kept.png"))
    );

    public HairStyle(ResourceLocation texture) {
        this.collection = null;
        this.textureLayers = ImmutableList.of(texture);
    }

    public HairStyle(ResourceLocation... textures) {
        this.collection = null;
        this.textureLayers = ImmutableList.copyOf(textures);
    }

    public HairStyle(List<ResourceLocation> textureLayers) {
        this.collection = null;
        this.textureLayers = ImmutableList.copyOf(textureLayers);
    }

    public HairStyle(HairStyle.Collection collection, ResourceLocation texture) {
        this.collection = collection;
        this.textureLayers = ImmutableList.of(texture);
    }

    public HairStyle(HairStyle.Collection collection, ResourceLocation... textures) {
        this.collection = collection;
        this.textureLayers = ImmutableList.copyOf(textures);
    }

    public HairStyle(HairStyle.Collection collection, List<ResourceLocation> textureLayers) {
        this.collection = collection;
        this.textureLayers = ImmutableList.copyOf(textureLayers);
    }

    public static Supplier<HairStyle> with(ResourceLocation... textures) {
        return () -> new HairStyle(textures);
    }

    public static Supplier<HairStyle> with(HairStyle.Collection collection, ResourceLocation... textures) {
        return () -> new HairStyle(collection, textures);
    }

    public enum Collection implements IExtensibleEnum {
        MALE("male"),
        FEMALE("female");

        public static final List<HairStyle> EMPTY = List.of();
        public final String id;

        Collection(String id) {
            this.id = id;
        }

        public static HairStyle.Collection byName(String string) {
            for (HairStyle.Collection c : values()) {
                if (c.id.equals(string)) {
                    return c;
                }
            }
            return null;
        }

        public static List<HairStyle> getAll() {
            return ChangedRegistry.HAIR_STYLE.get().stream().collect(Collectors.toCollection(ArrayList::new));
        }

        public List<HairStyle> getStyles() {
            return ChangedRegistry.HAIR_STYLE.get().stream().filter(hairStyle -> hairStyle.collection == this).collect(Collectors.toList());
        }
    }
}

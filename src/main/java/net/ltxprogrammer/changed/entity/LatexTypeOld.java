package net.ltxprogrammer.changed.entity;

import java.util.function.Supplier;
import net.ltxprogrammer.changed.init.ChangedBlocks;
import net.ltxprogrammer.changed.init.ChangedEntities;
import net.ltxprogrammer.changed.init.ChangedItems;
import net.ltxprogrammer.changed.item.AbstractLatexBucket;
import net.ltxprogrammer.changed.item.AbstractLatexItem;
import net.ltxprogrammer.changed.util.Color3;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.material.MapColor;

@Deprecated
public enum LatexTypeOld implements StringRepresentable {
    NEUTRAL("neutral"),
    DARK_LATEX(
        "dark_latex",
        ChangedItems.DARK_LATEX_GOO,
        ChangedItems.DARK_LATEX_BUCKET,
        ChangedBlocks.DARK_LATEX_BLOCK,
        ChangedEntities.DARK_LATEX_WOLF_PUP,
        Color3.DARK,
        MapColor.TERRACOTTA_BLACK
    ),
    WHITE_LATEX(
        "white_latex",
        ChangedItems.WHITE_LATEX_GOO,
        ChangedItems.WHITE_LATEX_BUCKET,
        ChangedBlocks.WHITE_LATEX_BLOCK,
        () -> null,
        Color3.WHITE,
        MapColor.TERRACOTTA_WHITE
    );

    private final String serialName;
    public final Supplier<? extends AbstractLatexItem> goo;
    public final Supplier<? extends Item> gooBucket;
    public final Supplier<? extends Block> block;
    public final Supplier<? extends EntityType<?>> pup;
    public final Color3 color;
    public final MapColor mapColor;

    private LatexTypeOld(String serialName) {
        this.serialName = serialName;
        this.goo = () -> null;
        this.gooBucket = () -> null;
        this.block = () -> null;
        this.pup = () -> null;
        this.color = Color3.WHITE;
        this.mapColor = MapColor.NONE;
    }

    private LatexTypeOld(
        String serialName,
        Supplier<? extends AbstractLatexItem> goo,
        Supplier<? extends Item> gooBucket,
        Supplier<? extends Block> block,
        Supplier<? extends EntityType<?>> pup,
        Color3 color,
        MapColor mapColor
    ) {
        this.serialName = serialName;
        this.goo = goo;
        this.gooBucket = gooBucket;
        this.block = block;
        this.pup = pup;
        this.color = color;
        this.mapColor = mapColor;
    }

    @Override
    public String getSerializedName() {
        return this.serialName;
    }
}

package net.ltxprogrammer.changed.item;

import net.ltxprogrammer.changed.entity.latex.LatexType;
import net.ltxprogrammer.changed.fluid.AbstractLatexFluid;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Rarity;

import java.util.function.Supplier;

public class AbstractLatexBucket extends BucketItem {
    public final Supplier<? extends AbstractLatexFluid> fluid;
    public final Supplier<? extends LatexType> latexType;

    public AbstractLatexBucket(Supplier<? extends AbstractLatexFluid> supplier, Supplier<? extends LatexType> latexType) {
        super(supplier.get(), new Item.Properties().craftRemainder(Items.BUCKET).stacksTo(1).rarity(Rarity.COMMON));
        this.fluid = supplier;
        this.latexType = latexType;
    }

    public static Supplier<AbstractLatexBucket> from(Supplier<? extends AbstractLatexFluid> fluid, Supplier<? extends LatexType> latexType) {
        return () -> new AbstractLatexBucket(fluid, latexType);
    }

    public LatexType getLatexType() {
        return latexType.get();
    }
}

package net.ltxprogrammer.changed.entity.variant;

import java.util.function.Supplier;
import net.ltxprogrammer.changed.entity.ChangedEntity;
import net.minecraft.util.RandomSource;

public class GenderedPair<M extends ChangedEntity, F extends ChangedEntity> {
    private final Supplier<? extends TransfurVariant<M>> maleVariant;
    private final Supplier<? extends TransfurVariant<F>> femaleVariant;

    public GenderedPair(Supplier<? extends TransfurVariant<M>> maleVariant, Supplier<? extends TransfurVariant<F>> femaleVariant) {
        this.maleVariant = maleVariant;
        this.femaleVariant = femaleVariant;
    }

    public TransfurVariant<M> getMaleVariant() {
        return this.maleVariant.get();
    }

    public TransfurVariant<F> getFemaleVariant() {
        return this.femaleVariant.get();
    }

    public TransfurVariant<?> getRandomVariant(RandomSource random) {
        return random.nextBoolean() ? this.getFemaleVariant() : this.getMaleVariant();
    }

    public boolean contains(TransfurVariant<?> variant) {
        return this.maleVariant.get() == variant || this.femaleVariant.get() == variant;
    }
}

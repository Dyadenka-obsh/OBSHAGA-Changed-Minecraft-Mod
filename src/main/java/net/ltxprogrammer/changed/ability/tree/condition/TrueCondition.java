package net.ltxprogrammer.changed.ability.tree.condition;

import com.mojang.serialization.MapCodec;
import net.ltxprogrammer.changed.ability.IAbstractChangedEntity;

public class TrueCondition extends AbstractCondition {
    public static final TrueCondition INSTANCE = new TrueCondition();
    public static final MapCodec<TrueCondition> CODEC = MapCodec.unit(INSTANCE);

    private TrueCondition() {
    }

    @Override
    public boolean test(IAbstractChangedEntity entity) {
        return true;
    }

    @Override
    public MapCodec<? extends AbstractCondition> getCodec() {
        return CODEC;
    }
}

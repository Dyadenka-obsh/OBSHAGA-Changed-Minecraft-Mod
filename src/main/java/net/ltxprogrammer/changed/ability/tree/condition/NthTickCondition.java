package net.ltxprogrammer.changed.ability.tree.condition;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.ltxprogrammer.changed.ability.IAbstractChangedEntity;

public class NthTickCondition extends AbstractCondition {
    public final int tickRate;
    public static final MapCodec<NthTickCondition> CODEC = RecordCodecBuilder.mapCodec(
        instance -> instance.group(Codec.INT.fieldOf("tickRate").forGetter(condition -> condition.tickRate))
            .apply(instance, NthTickCondition::new)
    );

    public NthTickCondition(int tickRate) {
        this.tickRate = tickRate;
    }

    @Override
    public boolean test(IAbstractChangedEntity entity) {
        return entity.getEntity().tickCount % this.tickRate == 0;
    }

    @Override
    public MapCodec<? extends AbstractCondition> getCodec() {
        return CODEC;
    }
}

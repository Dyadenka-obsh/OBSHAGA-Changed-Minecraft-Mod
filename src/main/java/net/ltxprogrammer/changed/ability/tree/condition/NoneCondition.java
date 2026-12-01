package net.ltxprogrammer.changed.ability.tree.condition;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import net.ltxprogrammer.changed.ability.IAbstractChangedEntity;

public class NoneCondition extends AbstractCondition {
    public final List<AbstractCondition> components;
    public static final MapCodec<NoneCondition> CODEC = RecordCodecBuilder.mapCodec(
        instance -> instance.group(Codec.list(AbstractCondition.CONDITION_CODEC).fieldOf("components").forGetter(condition -> condition.components))
            .apply(instance, NoneCondition::new)
    );

    public NoneCondition(List<AbstractCondition> components) {
        this.components = components;
    }

    @Override
    public boolean test(IAbstractChangedEntity entity) {
        return this.components.stream().noneMatch(condition -> condition.test(entity));
    }

    @Override
    public MapCodec<? extends AbstractCondition> getCodec() {
        return CODEC;
    }
}

package net.ltxprogrammer.changed.ability.tree.condition;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import java.util.function.Function;
import java.util.function.Predicate;
import net.ltxprogrammer.changed.ability.IAbstractChangedEntity;
import net.ltxprogrammer.changed.init.ChangedRegistry;

public abstract class AbstractCondition implements Predicate<IAbstractChangedEntity> {
    public static final Codec<AbstractCondition> CONDITION_CODEC = ChangedRegistry.ABILITY_EFFECT_CONDITIONS
        .get()
        .byNameCodec()
        .dispatch("type", AbstractCondition::getCodec, Function.identity());

    public abstract MapCodec<? extends AbstractCondition> getCodec();
}

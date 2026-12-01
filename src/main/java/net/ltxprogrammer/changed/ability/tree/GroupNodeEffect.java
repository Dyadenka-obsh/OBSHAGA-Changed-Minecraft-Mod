package net.ltxprogrammer.changed.ability.tree;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import net.ltxprogrammer.changed.ability.tree.condition.AbstractCondition;
import net.ltxprogrammer.changed.ability.tree.condition.TrueCondition;

public class GroupNodeEffect extends AbilityTree.NodeEffect {
    public static final MapCodec<GroupNodeEffect> CODEC = RecordCodecBuilder.mapCodec(
        builder -> builder.group(
                AbstractCondition.CONDITION_CODEC.fieldOf("condition").orElse(TrueCondition.INSTANCE).forGetter(node -> node.condition),
                Codec.list(AbilityTree.NodeEffect.EFFECT_CODEC).fieldOf("effects").forGetter(node -> node.effects)
            )
            .apply(builder, GroupNodeEffect::new)
    );
    public final AbstractCondition condition;
    public final List<AbilityTree.NodeEffect> effects;

    public GroupNodeEffect(AbstractCondition condition, List<AbilityTree.NodeEffect> effects) {
        this.condition = condition;
        this.effects = effects;
    }

    @Override
    public void applyEffect(AbilityCounter counter) {
        if (this.condition.test(counter.entity)) {
            this.effects.forEach(effect -> effect.applyEffect(counter));
        }
    }

    @Override
    public MapCodec<? extends AbilityTree.NodeEffect> getCodec() {
        return CODEC;
    }
}

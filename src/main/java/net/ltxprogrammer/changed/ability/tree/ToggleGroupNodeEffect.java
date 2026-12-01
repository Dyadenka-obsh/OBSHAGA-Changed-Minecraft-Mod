package net.ltxprogrammer.changed.ability.tree;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import net.ltxprogrammer.changed.ability.tree.condition.AbstractCondition;
import net.ltxprogrammer.changed.ability.tree.condition.TrueCondition;

public class ToggleGroupNodeEffect extends AbilityTree.NodeEffect {
    public static final MapCodec<ToggleGroupNodeEffect> CODEC = RecordCodecBuilder.mapCodec(
        builder -> builder.group(
                AbstractCondition.CONDITION_CODEC.fieldOf("condition").orElse(TrueCondition.INSTANCE).forGetter(node -> node.condition),
                Codec.list(AbilityTree.NodeEffect.EFFECT_CODEC).fieldOf("effects").forGetter(node -> node.effects),
                Codec.INT.fieldOf("chargeDuration").orElse(0).forGetter(node -> node.chargeDuration),
                Codec.INT.fieldOf("activeDuration").orElse(Integer.MAX_VALUE).forGetter(node -> node.activeDuration),
                Codec.INT.fieldOf("cooldownDuration").orElse(0).forGetter(node -> node.cooldownDuration),
                Codec.BOOL.fieldOf("canCancel").orElse(true).forGetter(node -> node.canCancel)
            )
            .apply(builder, ToggleGroupNodeEffect::new)
    );
    public final AbstractCondition condition;
    public final List<AbilityTree.NodeEffect> effects;
    public final int chargeDuration;
    public final int activeDuration;
    public final int cooldownDuration;
    public final boolean canCancel;

    public ToggleGroupNodeEffect(
        AbstractCondition condition, List<AbilityTree.NodeEffect> effects, int chargeDuration, int activeDuration, int cooldownDuration, boolean canCancel
    ) {
        this.condition = condition;
        this.effects = effects;
        this.chargeDuration = chargeDuration;
        this.activeDuration = activeDuration;
        this.cooldownDuration = cooldownDuration;
        this.canCancel = canCancel;
    }

    @Override
    public void applyEffect(AbilityCounter counter) {
    }

    @Override
    public MapCodec<? extends AbilityTree.NodeEffect> getCodec() {
        return CODEC;
    }
}

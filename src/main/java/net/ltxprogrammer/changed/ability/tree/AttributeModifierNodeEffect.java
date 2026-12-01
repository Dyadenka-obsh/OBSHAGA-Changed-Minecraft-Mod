package net.ltxprogrammer.changed.ability.tree;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Arrays;
import net.ltxprogrammer.changed.ability.tree.condition.AbstractCondition;
import net.ltxprogrammer.changed.ability.tree.condition.TrueCondition;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.entity.ai.attributes.Attribute;

public class AttributeModifierNodeEffect extends AbilityTree.NodeEffect {
    public static final MapCodec<AttributeModifierNodeEffect> CODEC = RecordCodecBuilder.mapCodec(
        builder -> builder.group(
                AbstractCondition.CONDITION_CODEC.fieldOf("condition").orElse(TrueCondition.INSTANCE).forGetter(node -> node.condition),
                BuiltInRegistries.ATTRIBUTE.holderByNameCodec().fieldOf("attribute").forGetter(node -> node.attribute),
                AttributeModifierNodeEffect.Method.CODEC
                    .fieldOf("method")
                    .orElse(AttributeModifierNodeEffect.Method.MULTIPLY_BASE)
                    .forGetter(effect -> effect.method),
                Codec.DOUBLE.fieldOf("factor").forGetter(node -> node.factor)
            )
            .apply(builder, AttributeModifierNodeEffect::new)
    );
    public final AbstractCondition condition;
    public final Holder<Attribute> attribute;
    public final AttributeModifierNodeEffect.Method method;
    public final double factor;

    public AttributeModifierNodeEffect(AbstractCondition condition, Holder<Attribute> attribute, AttributeModifierNodeEffect.Method method, double factor) {
        this.condition = condition;
        this.attribute = attribute;
        this.method = method;
        this.factor = factor;
    }

    @Override
    public void applyEffect(AbilityCounter counter) {
        if (this.condition.test(counter.entity)) {
            switch (this.method) {
                case MULTIPLY_BASE -> counter.addAttributeMultiplier(this.attribute, this.factor);
                case ADD -> counter.addAttributeAdder(this.attribute, this.factor);
            }
        }
    }

    @Override
    public MapCodec<? extends AbilityTree.NodeEffect> getCodec() {
        return CODEC;
    }

    public enum Method implements StringRepresentable {
        MULTIPLY_BASE("multiply_base"),
        ADD("add");

        public static final Codec<AttributeModifierNodeEffect.Method> CODEC = Codec.STRING
            .comapFlatMap(AttributeModifierNodeEffect.Method::fromSerial, AttributeModifierNodeEffect.Method::getSerializedName);
        public final String serialName;

        Method(String serialName) {
            this.serialName = serialName;
        }

        @Override
        public String getSerializedName() {
            return this.serialName;
        }

        public static DataResult<AttributeModifierNodeEffect.Method> fromSerial(String name) {
            return Arrays.stream(values())
                .filter(type -> type.serialName.equals(name))
                .findFirst()
                .map(DataResult::success)
                .orElseGet(() -> DataResult.error(() -> name + " is not a valid Method"));
        }
    }
}

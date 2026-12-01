package net.ltxprogrammer.changed.ability.tree.condition;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import net.ltxprogrammer.changed.ability.IAbstractChangedEntity;
import net.ltxprogrammer.changed.data.RegistryElementPredicate;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.Block;

public class StandingOnCondition extends AbstractCondition {
    public final List<RegistryElementPredicate<Block>> blocks;
    public static final MapCodec<StandingOnCondition> CODEC = RecordCodecBuilder.mapCodec(
        instance -> instance.group(Codec.list(RegistryElementPredicate.codec(BuiltInRegistries.BLOCK)).fieldOf("blocks").forGetter(condition -> condition.blocks))
            .apply(instance, StandingOnCondition::new)
    );

    public StandingOnCondition(List<RegistryElementPredicate<Block>> blocks) {
        this.blocks = blocks;
    }

    @Override
    public boolean test(IAbstractChangedEntity entity) {
        Block standingOn = entity.getEntity().getBlockStateOn().getBlock();
        return this.blocks.stream().anyMatch(predicate -> predicate.test(standingOn));
    }

    @Override
    public MapCodec<? extends AbstractCondition> getCodec() {
        return CODEC;
    }
}

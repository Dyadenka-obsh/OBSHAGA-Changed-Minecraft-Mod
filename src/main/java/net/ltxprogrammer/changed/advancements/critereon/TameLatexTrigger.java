package net.ltxprogrammer.changed.advancements.critereon;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import net.ltxprogrammer.changed.entity.ChangedEntity;
import net.minecraft.advancements.critereon.ContextAwarePredicate;
import net.minecraft.advancements.critereon.EntityPredicate;
import net.minecraft.advancements.critereon.SimpleCriterionTrigger;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.storage.loot.LootContext;

public class TameLatexTrigger extends SimpleCriterionTrigger<TameLatexTrigger.TriggerInstance> {
    @Override
    public Codec<TameLatexTrigger.TriggerInstance> codec() {
        return TameLatexTrigger.TriggerInstance.CODEC;
    }

    public void trigger(ServerPlayer player, ChangedEntity entity) {
        LootContext lootcontext = EntityPredicate.createContext(player, entity);
        this.trigger(player, instance -> instance.matches(lootcontext));
    }

    public record TriggerInstance(Optional<ContextAwarePredicate> player, Optional<ContextAwarePredicate> entity)
        implements SimpleCriterionTrigger.SimpleInstance {
        public static final Codec<TameLatexTrigger.TriggerInstance> CODEC = RecordCodecBuilder.create(
            instance -> instance.group(
                EntityPredicate.ADVANCEMENT_CODEC.optionalFieldOf("player").forGetter(TriggerInstance::player),
                EntityPredicate.ADVANCEMENT_CODEC.optionalFieldOf("entity").forGetter(TriggerInstance::entity)
            ).apply(instance, TriggerInstance::new)
        );

        public static TameLatexTrigger.TriggerInstance tamedAnimal() {
            return new TameLatexTrigger.TriggerInstance(Optional.empty(), Optional.empty());
        }

        public static TameLatexTrigger.TriggerInstance tamedAnimal(EntityPredicate entityPredicate) {
            return new TameLatexTrigger.TriggerInstance(Optional.empty(), Optional.of(EntityPredicate.wrap(entityPredicate)));
        }

        public boolean matches(LootContext context) {
            return this.entity.isEmpty() || this.entity.get().matches(context);
        }
    }
}

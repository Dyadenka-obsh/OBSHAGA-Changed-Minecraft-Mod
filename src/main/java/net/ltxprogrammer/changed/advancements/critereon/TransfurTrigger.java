package net.ltxprogrammer.changed.advancements.critereon;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import net.ltxprogrammer.changed.entity.variant.TransfurVariantInstance;
import net.minecraft.advancements.critereon.ContextAwarePredicate;
import net.minecraft.advancements.critereon.EntityPredicate;
import net.minecraft.advancements.critereon.SimpleCriterionTrigger;
import net.minecraft.server.level.ServerPlayer;

public class TransfurTrigger extends SimpleCriterionTrigger<TransfurTrigger.TriggerInstance> {
    @Override
    public Codec<TransfurTrigger.TriggerInstance> codec() {
        return TransfurTrigger.TriggerInstance.CODEC;
    }

    public void trigger(ServerPlayer player, TransfurVariantInstance<?> form) {
        this.trigger(player, predicate -> predicate.matches(form));
    }

    public record TriggerInstance(Optional<ContextAwarePredicate> player, TransfurPredicate form)
        implements SimpleCriterionTrigger.SimpleInstance {
        public static final Codec<TransfurTrigger.TriggerInstance> CODEC = RecordCodecBuilder.create(
            instance -> instance.group(
                EntityPredicate.ADVANCEMENT_CODEC.optionalFieldOf("player").forGetter(TriggerInstance::player),
                TransfurPredicate.CODEC.optionalFieldOf("form", TransfurPredicate.ANY).forGetter(TriggerInstance::form)
            ).apply(instance, TriggerInstance::new)
        );

        public static TransfurTrigger.TriggerInstance transfurred() {
            return new TransfurTrigger.TriggerInstance(Optional.empty(), TransfurPredicate.ANY);
        }

        public static TransfurTrigger.TriggerInstance transfurred(TransfurPredicate predicate) {
            return new TransfurTrigger.TriggerInstance(Optional.empty(), predicate);
        }

        public boolean matches(TransfurVariantInstance<?> form) {
            return this.form.matches(form);
        }
    }
}

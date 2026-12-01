package net.ltxprogrammer.changed.ability;

import net.ltxprogrammer.changed.entity.ChangedEntity;
import net.ltxprogrammer.changed.entity.TransfurCause;
import net.ltxprogrammer.changed.entity.TransfurContext;
import net.ltxprogrammer.changed.entity.ai.EntityAssimilationBehavior;
import net.ltxprogrammer.changed.entity.ai.TransfurDecider;
import net.ltxprogrammer.changed.process.ProcessTransfur;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public interface ILatexAssimilatedEntity {
    @NotNull
    LivingEntity getEntity();

    @NotNull
    Level getLevel();

    int getId();

    boolean isDeadOrDying();

    @NotNull
    default TransfurContext replicate() {
        return TransfurContext.latexHazard(this, TransfurCause.GRAB_REPLICATE);
    }

    @NotNull
    default TransfurContext absorb() {
        return TransfurContext.latexHazard(this, TransfurCause.GRAB_ABSORB);
    }

    static ILatexAssimilatedEntity forEntity(LivingEntity entity) {
        return ProcessTransfur.getEntityAssimilationBehavior(entity) instanceof EntityAssimilationBehavior.InjectEntityWithTransfurGoals<?> transfurGoalsBehavior
            ? forEntity(entity, transfurGoalsBehavior.decider)
            : null;
    }

    static ILatexAssimilatedEntity forEntity(final LivingEntity entity, @Nullable TransfurDecider<?> decider) {
        if (decider == null || entity instanceof Player || entity instanceof ChangedEntity) {
            return null;
        }
        return new ILatexAssimilatedEntity() {
            @NotNull
            @Override
            public LivingEntity getEntity() {
                return entity;
            }

            @NotNull
            @Override
            public Level getLevel() {
                return entity.level();
            }

            @Override
            public int getId() {
                return entity.getId();
            }

            @Override
            public boolean isDeadOrDying() {
                return entity.isDeadOrDying();
            }
        };
    }
}

package net.ltxprogrammer.changed.ability;

import java.util.Collection;
import java.util.Collections;
import net.ltxprogrammer.changed.entity.beast.DarkLatexWolfPup;
import net.ltxprogrammer.changed.entity.latex.LatexType;
import net.ltxprogrammer.changed.init.ChangedLatexTypes;
import net.ltxprogrammer.changed.init.ChangedSounds;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;

public class PuddleAbility extends SimpleAbility {
    private static final Collection<Component> DESCRIPTION = Collections.singleton(Component.translatable("ability.changed.puddle.desc"));

    @Override
    public void startUsing(IAbstractChangedEntity entity) {
        if (entity.getChangedEntity() instanceof DarkLatexWolfPup pup) {
            entity.getEntity().playSound(ChangedSounds.DARK_LATEX_PUP_FORM_PUDDLE.get(), 1.0F, 1.0F);
            pup.setPuddle(true);
        }
    }

    @Override
    public void tick(IAbstractChangedEntity entity) {
        entity.getEntity().setDeltaMovement(0.0, Math.min(entity.getEntity().getDeltaMovement().y, 0.0), 0.0);
        entity.getEntity().addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 5, 5, false, false, false));
        entity.getLevel().getEntitiesOfClass(LivingEntity.class, entity.getChangedEntity().getBoundingBox().inflate(0.25, 0.0, 0.25)).forEach(caught -> {
            if (caught != entity.getEntity() && LatexType.getEntityLatexType(caught) != ChangedLatexTypes.DARK_LATEX.get()) {
                caught.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 100, 2, false, false, false));
            }
        });
    }

    @Override
    public void stopUsing(IAbstractChangedEntity entity) {
        if (entity.getChangedEntity() instanceof DarkLatexWolfPup pup) {
            pup.setPuddle(false);
        }
    }

    @Override
    public AbstractAbility.UseType getUseType(IAbstractChangedEntity entity) {
        return AbstractAbility.UseType.HOLD;
    }

    @Override
    public boolean canUse(IAbstractChangedEntity entity) {
        return true;
    }

    @Override
    public Collection<Component> getAbilityDescription(IAbstractChangedEntity entity) {
        return DESCRIPTION;
    }
}

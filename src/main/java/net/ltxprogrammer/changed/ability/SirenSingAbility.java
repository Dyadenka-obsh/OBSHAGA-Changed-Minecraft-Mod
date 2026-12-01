package net.ltxprogrammer.changed.ability;

import java.util.Collection;
import java.util.Collections;
import net.minecraft.network.chat.Component;

public class SirenSingAbility extends AbstractAbility<SirenSingAbilityInstance> {
    private static final Collection<Component> DESCRIPTION = Collections.singleton(Component.translatable("ability.changed.siren_sing.desc"));

    public SirenSingAbility() {
        super(SirenSingAbilityInstance::new);
    }

    @Override
    public AbstractAbility.UseType getUseType(IAbstractChangedEntity entity) {
        return AbstractAbility.UseType.HOLD;
    }

    @Override
    public int getCoolDown(IAbstractChangedEntity entity) {
        return 600;
    }

    @Override
    public Collection<Component> getAbilityDescription(IAbstractChangedEntity entity) {
        return DESCRIPTION;
    }
}

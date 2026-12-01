package net.ltxprogrammer.changed.ability;

import java.util.Collection;
import java.util.Collections;
import net.minecraft.network.chat.Component;

public class SwitchHandsAbility extends AbstractAbility<SwitchHandsAbilityInstance> {
    private static final Collection<Component> DESCRIPTION = Collections.singleton(Component.translatable("ability.changed.switch_hands.desc"));

    public SwitchHandsAbility() {
        super(SwitchHandsAbilityInstance::new);
    }

    @Override
    public Collection<Component> getAbilityDescription(IAbstractChangedEntity entity) {
        return DESCRIPTION;
    }
}

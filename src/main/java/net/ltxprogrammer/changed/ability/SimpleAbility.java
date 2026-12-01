package net.ltxprogrammer.changed.ability;

public abstract class SimpleAbility extends AbstractAbility<SimpleAbilityInstance> {
    public SimpleAbility() {
        super(SimpleAbilityInstance::new);
    }
}

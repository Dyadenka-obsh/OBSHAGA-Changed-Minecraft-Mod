package net.ltxprogrammer.changed.ability;

import net.minecraft.nbt.CompoundTag;

public class SimpleAbilityInstance extends AbstractAbilityInstance {
    public SimpleAbilityInstance(AbstractAbility<SimpleAbilityInstance> ability, IAbstractChangedEntity entity) {
        super(ability, entity);
    }

    @Override
    public boolean canUse() {
        return this.ability.canUse(this.entity);
    }

    @Override
    public boolean canKeepUsing() {
        return this.ability.canKeepUsing(this.entity);
    }

    @Override
    public void startUsing() {
        this.ability.startUsing(this.entity);
    }

    @Override
    public void tick() {
        this.ability.tick(this.entity);
    }

    @Override
    public void stopUsing() {
        this.ability.stopUsing(this.entity);
    }

    @Override
    public void onRemove() {
        this.ability.onRemove(this.entity);
    }

    @Override
    public void saveData(CompoundTag tag) {
        this.ability.saveData(tag, this.entity);
    }

    @Override
    public void readData(CompoundTag tag) {
        this.ability.readData(tag, this.entity);
    }
}

package net.ltxprogrammer.changed.ability;

import java.util.function.Supplier;
import net.minecraft.world.item.ItemStack;

public class SimpleCreateItemAbility extends SimpleAbility {
    private final Supplier<ItemStack> itemSupplier;
    private final float exhaustion;
    private final float minimumHunger;

    public SimpleCreateItemAbility(Supplier<ItemStack> itemSupplier, float exhaustion, float minimumHunger) {
        this.itemSupplier = itemSupplier;
        this.exhaustion = exhaustion;
        this.minimumHunger = minimumHunger;
    }

    @Override
    public boolean canUse(IAbstractChangedEntity entity) {
        return entity.getFoodLevel() > this.minimumHunger || entity.isCreative();
    }

    @Override
    public boolean canKeepUsing(IAbstractChangedEntity entity) {
        return false;
    }

    @Override
    public void startUsing(IAbstractChangedEntity entity) {
        ItemStack item = this.itemSupplier.get();
        if (!entity.addItem(item)) {
            entity.drop(item, false, false);
        }
        if (!entity.isCreative()) {
            entity.causeFoodExhaustion(this.exhaustion);
        }
    }

    @Override
    public AbstractAbility.UseType getUseType(IAbstractChangedEntity entity) {
        return AbstractAbility.UseType.CHARGE_TIME;
    }

    @Override
    public int getChargeTime(IAbstractChangedEntity entity) {
        return 20;
    }

    @Override
    public int getCoolDown(IAbstractChangedEntity entity) {
        return 20;
    }
}

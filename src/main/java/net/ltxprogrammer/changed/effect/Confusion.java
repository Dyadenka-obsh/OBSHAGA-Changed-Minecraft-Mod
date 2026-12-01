package net.ltxprogrammer.changed.effect;

import net.ltxprogrammer.changed.util.EntityUtil;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import org.jetbrains.annotations.NotNull;

public class Confusion extends MobEffect {
    public Confusion() {
        super(MobEffectCategory.HARMFUL, 11962623);
    }

    @Override
    public String getDescriptionId() {
        return "effect.changed.confusion";
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        return true;
    }

    @Override
    public boolean applyEffectTick(@NotNull LivingEntity livingEntity, int amplifier) {
        super.applyEffectTick(livingEntity, amplifier);
        EntityUtil.setInvertControlTicks(livingEntity, 2);
        return true;
    }
}

package net.ltxprogrammer.changed.effect;

import net.ltxprogrammer.changed.util.EntityUtil;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import org.jetbrains.annotations.NotNull;

public class Shock extends MobEffect {
    public Shock() {
        super(MobEffectCategory.HARMFUL, 8970239);
    }

    @Override
    public String getDescriptionId() {
        return "effect.changed.shock";
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        return true;
    }

    @Override
    public boolean applyEffectTick(@NotNull LivingEntity livingEntity, int amplifier) {
        super.applyEffectTick(livingEntity, amplifier);
        EntityUtil.setNoControlTicks(livingEntity, 2);
        return true;
    }
}

package net.ltxprogrammer.changed.effect;

import java.util.Optional;
import net.ltxprogrammer.changed.init.ChangedDamageSources;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.ServerStatsCounter;
import net.minecraft.stats.Stat;
import net.minecraft.stats.Stats;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;

public class Caffeinated extends MobEffect {
    public Caffeinated() {
        super(MobEffectCategory.NEUTRAL, 7294519);
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        return true;
    }

    @Override
    public boolean applyEffectTick(LivingEntity entity, int amplifier) {
        Holder<MobEffect> selfHolder = BuiltInRegistries.MOB_EFFECT.wrapAsHolder(this);
        int duration = Optional.ofNullable(entity.getEffect(selfHolder)).map(MobEffectInstance::getDuration).orElse(0);
        int benefitAmplifier = Mth.clamp(amplifier, 0, 2);
        if (entity instanceof ServerPlayer serverPlayer) {
            Stat<ResourceLocation> statRef = Stats.CUSTOM.get(Stats.TIME_SINCE_REST);
            ServerStatsCounter stats = serverPlayer.getStats();
            int timeSinceRest = stats.getValue(statRef);
            if (timeSinceRest % (3 - benefitAmplifier) == 0) {
                stats.setValue(serverPlayer, statRef, timeSinceRest - 1);
            }
        }

        int downsideAmplifier = Mth.clamp(amplifier, 3, 5) - 3;
        if (amplifier > 2 && duration % ((3 - downsideAmplifier) * 40) == 0) {
            entity.hurt(ChangedDamageSources.HEART_ATTACK.source(entity.level().registryAccess()), 1.0F);
        }
        return true;
    }

    public void stackEffect(LivingEntity user, int tickDuration, int upgradeTickThreshold) {
        Holder<MobEffect> selfHolder = BuiltInRegistries.MOB_EFFECT.wrapAsHolder(this);
        MobEffectInstance existing = user.getEffect(selfHolder);
        if (existing != null) {
            if (existing.getDuration() > upgradeTickThreshold) {
                user.addEffect(new MobEffectInstance(selfHolder, tickDuration, existing.getAmplifier() + 1));
            } else {
                user.addEffect(new MobEffectInstance(selfHolder, tickDuration, existing.getAmplifier()));
            }
            return;
        }

        user.addEffect(new MobEffectInstance(selfHolder, tickDuration));
    }
}

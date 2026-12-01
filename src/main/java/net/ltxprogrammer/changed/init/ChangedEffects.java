package net.ltxprogrammer.changed.init;

import net.ltxprogrammer.changed.Changed;
import net.ltxprogrammer.changed.effect.Caffeinated;
import net.ltxprogrammer.changed.effect.Confusion;
import net.ltxprogrammer.changed.effect.Hypercoagulation;
import net.ltxprogrammer.changed.effect.Shock;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.effect.MobEffect;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ChangedEffects {
    public static final DeferredRegister<MobEffect> REGISTRY = DeferredRegister.create(Registries.MOB_EFFECT, Changed.MODID);

    public static final DeferredHolder<MobEffect, Caffeinated> CAFFEINATED = REGISTRY.register("caffeinated", Caffeinated::new);
    public static final DeferredHolder<MobEffect, Hypercoagulation> HYPERCOAGULATION = REGISTRY.register("hypercoagulation", Hypercoagulation::new);
    public static final DeferredHolder<MobEffect, Shock> SHOCK = REGISTRY.register("shock", Shock::new);
    public static final DeferredHolder<MobEffect, Confusion> CONFUSION = REGISTRY.register("confusion", Confusion::new);
}

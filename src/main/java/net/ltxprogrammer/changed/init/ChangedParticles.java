package net.ltxprogrammer.changed.init;

import com.mojang.serialization.MapCodec;
import java.util.function.Function;
import net.ltxprogrammer.changed.Changed;
import net.ltxprogrammer.changed.effect.particle.ColoredParticleOption;
import net.ltxprogrammer.changed.effect.particle.EmoteParticleOption;
import net.ltxprogrammer.changed.entity.Emote;
import net.ltxprogrammer.changed.util.Color3;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.entity.Entity;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ChangedParticles {
    public static final DeferredRegister<ParticleType<?>> REGISTRY = DeferredRegister.create(Registries.PARTICLE_TYPE, Changed.MODID);

    public static final DeferredHolder<ParticleType<?>, ParticleType<ColoredParticleOption>> DRIPPING_LATEX = register(
        "dripping_latex", ColoredParticleOption::codec, ColoredParticleOption::streamCodec
    );
    public static final DeferredHolder<ParticleType<?>, ParticleType<ColoredParticleOption>> GAS = register(
        "gas", ColoredParticleOption::codec, ColoredParticleOption::streamCodec
    );
    public static final DeferredHolder<ParticleType<?>, ParticleType<EmoteParticleOption>> EMOTE = register(
        "emote", EmoteParticleOption::codec, EmoteParticleOption::streamCodec
    );
    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> TSC_SWEEP_ATTACK = REGISTRY.register(
        "tsc_sweep_attack", () -> new SimpleParticleType(false)
    );

    public static ColoredParticleOption drippingLatex(Color3 color) {
        return new ColoredParticleOption(DRIPPING_LATEX.get(), color);
    }

    public static ColoredParticleOption gas(Color3 color) {
        return new ColoredParticleOption(GAS.get(), color);
    }

    public static EmoteParticleOption emote(Entity entity, Emote emote) {
        return new EmoteParticleOption(EMOTE.get(), emote, entity);
    }

    private static <T extends ParticleOptions> DeferredHolder<ParticleType<?>, ParticleType<T>> register(
        String name,
        Function<ParticleType<T>, MapCodec<T>> codecFn,
        Function<ParticleType<T>, StreamCodec<? super RegistryFriendlyByteBuf, T>> streamCodecFn
    ) {
        return REGISTRY.register(name, () -> new ParticleType<T>(false) {
            @Override
            public MapCodec<T> codec() {
                return codecFn.apply(this);
            }

            @Override
            public StreamCodec<? super RegistryFriendlyByteBuf, T> streamCodec() {
                return streamCodecFn.apply(this);
            }
        });
    }
}

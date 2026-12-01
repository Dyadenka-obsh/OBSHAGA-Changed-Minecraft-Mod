package net.ltxprogrammer.changed.effect.particle;

import com.mojang.serialization.MapCodec;
import net.ltxprogrammer.changed.util.Color3;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

public class ColoredParticleOption implements ParticleOptions {
    private final ParticleType<ColoredParticleOption> type;
    private final Color3 color;

    public static MapCodec<ColoredParticleOption> codec(ParticleType<ColoredParticleOption> type) {
        return Color3.CODEC.xmap(color -> new ColoredParticleOption(type, color), ColoredParticleOption::getColor).fieldOf("color");
    }

    public static StreamCodec<? super RegistryFriendlyByteBuf, ColoredParticleOption> streamCodec(ParticleType<ColoredParticleOption> type) {
        return ByteBufCodecs.INT.map(i -> new ColoredParticleOption(type, Color3.fromInt(i)), opt -> opt.getColor().toInt());
    }

    public ColoredParticleOption(ParticleType<ColoredParticleOption> type, Color3 color) {
        this.type = type;
        this.color = color;
    }

    @Override
    public ParticleType<?> getType() {
        return this.type;
    }

    public Color3 getColor() {
        return this.color;
    }
}

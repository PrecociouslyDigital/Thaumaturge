package com.leclowndu93150.thaumaturge.platform.particles;

import com.leclowndu93150.thaumaturge.platform.codec.ByteBufCodecs;
import com.leclowndu93150.thaumaturge.platform.codec.RegistryFriendlyByteBuf;
import com.leclowndu93150.thaumaturge.platform.codec.StreamCodec;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.util.FastColor;

/** ColorParticleOption from 1.21: a particle type with an ARGB color. */
public final class ColorParticleOption implements PortParticleOptions {
    private final ParticleType<ColorParticleOption> type;
    private final int color;

    private ColorParticleOption(ParticleType<ColorParticleOption> type, int color) {
        this.type = type;
        this.color = color;
    }

    public static ColorParticleOption create(ParticleType<ColorParticleOption> type, int color) {
        return new ColorParticleOption(type, color);
    }

    public static ColorParticleOption create(
            ParticleType<ColorParticleOption> type, float red, float green, float blue) {
        return create(type, FastColor.ARGB32.color(255, channel(red), channel(green), channel(blue)));
    }

    public static MapCodec<ColorParticleOption> codec(ParticleType<ColorParticleOption> type) {
        return Codec.INT
                .xmap(color -> create(type, color), option -> option.color)
                .fieldOf("color");
    }

    public static StreamCodec<? super RegistryFriendlyByteBuf, ColorParticleOption> streamCodec(
            ParticleType<ColorParticleOption> type) {
        return ByteBufCodecs.INT.map(color -> create(type, color), option -> option.color);
    }

    @Override
    public ParticleType<ColorParticleOption> getType() {
        return type;
    }

    public float getRed() {
        return FastColor.ARGB32.red(color) / 255.0F;
    }

    public float getGreen() {
        return FastColor.ARGB32.green(color) / 255.0F;
    }

    public float getBlue() {
        return FastColor.ARGB32.blue(color) / 255.0F;
    }

    public float getAlpha() {
        return FastColor.ARGB32.alpha(color) / 255.0F;
    }

    private static int channel(float value) {
        return (int) (value * 255.0F);
    }
}

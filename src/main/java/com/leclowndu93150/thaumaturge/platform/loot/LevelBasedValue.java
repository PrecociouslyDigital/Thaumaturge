package com.leclowndu93150.thaumaturge.platform.loot;

import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import net.minecraft.util.ExtraCodecs;

/** LevelBasedValue from 1.21: a number that depends on an enchantment level. Only the forms the mod uses exist. */
public sealed interface LevelBasedValue {
    Codec<LevelBasedValue> CODEC = ExtraCodecs.lazyInitializedCodec(() -> Codec.either(
                    Codec.FLOAT.<Constant>xmap(Constant::new, Constant::value),
                    Codec.STRING.<LevelBasedValue>dispatch("type", LevelBasedValue::type, LevelBasedValue::codecOf))
            .xmap(LevelBasedValue::unwrap, LevelBasedValue::wrap));

    float calculate(int level);

    String type();

    static LevelBasedValue constant(float value) {
        return new Constant(value);
    }

    static LevelBasedValue perLevel(float base, float perLevelAboveFirst) {
        return new Linear(base, perLevelAboveFirst);
    }

    static LevelBasedValue lookup(List<Float> values, LevelBasedValue fallback) {
        return new Lookup(values, fallback);
    }

    private static LevelBasedValue unwrap(Either<Constant, LevelBasedValue> either) {
        return either.map(constant -> constant, value -> value);
    }

    private static Either<Constant, LevelBasedValue> wrap(LevelBasedValue value) {
        return value instanceof Constant constant ? Either.left(constant) : Either.right(value);
    }

    private static Codec<? extends LevelBasedValue> codecOf(String type) {
        return switch (type) {
            case "minecraft:linear" -> Linear.CODEC;
            case "minecraft:lookup" -> Lookup.CODEC;
            default -> throw new IllegalArgumentException("Unknown level based value " + type);
        };
    }

    record Constant(float value) implements LevelBasedValue {
        @Override
        public float calculate(int level) {
            return value;
        }

        @Override
        public String type() {
            return "minecraft:constant";
        }
    }

    record Linear(float base, float perLevelAboveFirst) implements LevelBasedValue {
        static final Codec<Linear> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                        Codec.FLOAT.fieldOf("base").forGetter(Linear::base),
                        Codec.FLOAT.fieldOf("per_level_above_first").forGetter(Linear::perLevelAboveFirst))
                .apply(instance, Linear::new));

        @Override
        public float calculate(int level) {
            return base + perLevelAboveFirst * (level - 1);
        }

        @Override
        public String type() {
            return "minecraft:linear";
        }
    }

    record Lookup(List<Float> values, LevelBasedValue fallback) implements LevelBasedValue {
        static final Codec<Lookup> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                        Codec.FLOAT.listOf().fieldOf("values").forGetter(Lookup::values),
                        LevelBasedValue.CODEC.fieldOf("fallback").forGetter(Lookup::fallback))
                .apply(instance, Lookup::new));

        @Override
        public float calculate(int level) {
            return level <= values.size() ? values.get(level - 1) : fallback.calculate(level);
        }

        @Override
        public String type() {
            return "minecraft:lookup";
        }
    }
}

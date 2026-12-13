package com.leclowndu93150.thaumaturge.platform.component;

import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraft.world.item.alchemy.Potions;
import org.jetbrains.annotations.Nullable;

/** PotionContents from 1.21: a potion, a custom color and custom effects, kept in the tag keys PotionUtils uses. */
public record PotionContents(
        Optional<Potion> potion, Optional<Integer> customColor, List<MobEffectInstance> customEffects) {
    public static final PotionContents EMPTY = new PotionContents(Optional.empty(), Optional.empty(), List.of());
    private static final Codec<MobEffectInstance> EFFECT_CODEC =
            CompoundTag.CODEC.xmap(MobEffectInstance::load, effect -> effect.save(new CompoundTag()));
    private static final Codec<PotionContents> FULL_CODEC = RecordCodecBuilder.create(instance -> instance.group(
                    BuiltInRegistries.POTION
                            .byNameCodec()
                            .optionalFieldOf("potion")
                            .forGetter(PotionContents::potion),
                    Codec.INT.optionalFieldOf("custom_color").forGetter(PotionContents::customColor),
                    EFFECT_CODEC
                            .listOf()
                            .optionalFieldOf("custom_effects", List.of())
                            .forGetter(PotionContents::customEffects))
            .apply(instance, PotionContents::new));
    public static final Codec<PotionContents> CODEC = Codec.either(BuiltInRegistries.POTION.byNameCodec(), FULL_CODEC)
            .xmap(either -> either.map(PotionContents::new, contents -> contents), Either::right);

    public PotionContents(Potion potion) {
        this(Optional.of(potion), Optional.empty(), List.of());
    }

    public List<MobEffectInstance> getAllEffects() {
        List<MobEffectInstance> effects = new ArrayList<>();
        potion.ifPresent(value -> effects.addAll(value.getEffects()));
        effects.addAll(customEffects);
        return effects;
    }

    public void forEachEffect(Consumer<MobEffectInstance> action) {
        getAllEffects().forEach(effect -> action.accept(new MobEffectInstance(effect)));
    }

    public boolean hasEffects() {
        return !getAllEffects().isEmpty();
    }

    public boolean is(Potion other) {
        return potion.isPresent() && potion.get() == other;
    }

    public int getColor() {
        return customColor.orElseGet(() -> PotionUtils.getColor(getAllEffects()));
    }

    public PotionContents withPotion(Potion other) {
        return new PotionContents(Optional.of(other), customColor, customEffects);
    }

    public PotionContents withEffectAdded(MobEffectInstance effect) {
        List<MobEffectInstance> effects = new ArrayList<>(customEffects);
        effects.add(effect);
        return new PotionContents(potion, customColor, List.copyOf(effects));
    }

    static @Nullable PotionContents read(ItemStack stack) {
        CompoundTag tag = stack.getTag();
        if (tag == null
                || !(tag.contains(PotionUtils.TAG_POTION)
                        || tag.contains(PotionUtils.TAG_CUSTOM_POTION_COLOR)
                        || tag.contains(PotionUtils.TAG_CUSTOM_POTION_EFFECTS))) {
            return null;
        }
        Potion stored = PotionUtils.getPotion(tag);
        Optional<Integer> color = tag.contains(PotionUtils.TAG_CUSTOM_POTION_COLOR)
                ? Optional.of(tag.getInt(PotionUtils.TAG_CUSTOM_POTION_COLOR))
                : Optional.empty();
        return new PotionContents(
                stored == Potions.EMPTY ? Optional.empty() : Optional.of(stored),
                color,
                List.copyOf(PotionUtils.getCustomEffects(tag)));
    }

    static void write(ItemStack stack, PotionContents contents) {
        clear(stack);
        contents.potion.ifPresent(value -> PotionUtils.setPotion(stack, value));
        contents.customColor.ifPresent(
                color -> stack.getOrCreateTag().putInt(PotionUtils.TAG_CUSTOM_POTION_COLOR, color));
        if (!contents.customEffects.isEmpty()) {
            PotionUtils.setCustomEffects(stack, contents.customEffects);
        }
    }

    static void clear(ItemStack stack) {
        stack.removeTagKey(PotionUtils.TAG_POTION);
        stack.removeTagKey(PotionUtils.TAG_CUSTOM_POTION_COLOR);
        stack.removeTagKey(PotionUtils.TAG_CUSTOM_POTION_EFFECTS);
    }
}

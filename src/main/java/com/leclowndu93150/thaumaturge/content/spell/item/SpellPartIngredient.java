package com.leclowndu93150.thaumaturge.content.spell.item;

import com.leclowndu93150.thaumaturge.api.spell.FocusTier;
import com.leclowndu93150.thaumaturge.api.spell.Spell;
import com.leclowndu93150.thaumaturge.api.spell.SpellNode;
import com.leclowndu93150.thaumaturge.api.spell.Spells;
import com.leclowndu93150.thaumaturge.api.spell.part.SpellPart;
import com.leclowndu93150.thaumaturge.platform.registries.datamaps.DataMaps;
import com.leclowndu93150.thaumaturge.platform.util.Codecs;
import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.JsonOps;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Stream;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraftforge.common.crafting.IIngredientSerializer;

public final class SpellPartIngredient extends Ingredient {
    public static final Codec<SpellPartIngredient> CODEC = RecordCodecBuilder.create(i -> i.group(Codecs.validate(
                            Codec.either(
                                            Codec.list(ResourceKey.codec(SpellPart.REGISTRY_KEY)),
                                            ResourceKey.codec(SpellPart.REGISTRY_KEY))
                                    .xmap(
                                            either -> either.map(list -> list, List::of),
                                            list -> Either.left(list)),
                            list -> list.isEmpty()
                                    ? DataResult.error(() -> "Spell part ingredient needs at least one part")
                                    : DataResult.success(list))
                    .fieldOf("parts")
                    .forGetter(ingredient -> List.copyOf(ingredient.parts())))
            .apply(i, list -> new SpellPartIngredient(Set.copyOf(list))));

    public static final IIngredientSerializer<SpellPartIngredient> SERIALIZER =
            new IIngredientSerializer<SpellPartIngredient>() {
                @Override
                public SpellPartIngredient parse(FriendlyByteBuf buffer) {
                    int size = buffer.readVarInt();
                    Set<ResourceKey<SpellPart>> parsed = new HashSet<>();
                    for (int index = 0; index < size; index++) {
                        parsed.add(ResourceKey.create(SpellPart.REGISTRY_KEY, buffer.readResourceLocation()));
                    }
                    return new SpellPartIngredient(parsed);
                }

                @Override
                public SpellPartIngredient parse(JsonObject json) {
                    return CODEC.parse(JsonOps.INSTANCE, json).result().orElseThrow();
                }

                @Override
                public void write(FriendlyByteBuf buffer, SpellPartIngredient ingredient) {
                    List<ResourceKey<SpellPart>> ordered = new ArrayList<>(ingredient.parts);
                    ordered.sort((a, b) -> a.location().compareTo(b.location()));
                    buffer.writeVarInt(ordered.size());
                    for (ResourceKey<SpellPart> part : ordered) {
                        buffer.writeResourceLocation(part.location());
                    }
                }
            };

    private final Set<ResourceKey<SpellPart>> parts;

    public SpellPartIngredient(Set<ResourceKey<SpellPart>> parts) {
        super(Stream.empty());
        this.parts = Set.copyOf(parts);
    }

    public Set<ResourceKey<SpellPart>> parts() {
        return parts;
    }

    public static Ingredient of(List<ResourceKey<SpellPart>> parts) {
        return new SpellPartIngredient(Set.copyOf(parts));
    }

    @Override
    public boolean test(ItemStack stack) {
        Spell spell = Spells.spellOf(stack);
        if (spell == null) {
            return false;
        }
        Set<ResourceKey<SpellPart>> present = new HashSet<>();
        spell.root().forEach(node -> present.add(node.part()));
        return present.containsAll(parts);
    }

    private Stream<ItemStack> itemStacks() {
        return BuiltInRegistries.ITEM
                .holders()
                .filter(holder -> DataMaps.getData(holder, FocusTier.DATA_MAP) != null)
                .map(holder -> new ItemStack(holder.value()));
    }

    @Override
    public ItemStack[] getItems() {
        return itemStacks().toArray(ItemStack[]::new);
    }

    @Override
    public boolean isSimple() {
        return false;
    }

    @Override
    public IIngredientSerializer<? extends Ingredient> getSerializer() {
        return SERIALIZER;
    }

    public List<ItemStack> displayStacks() {
        List<ResourceKey<SpellPart>> ordered = new ArrayList<>(parts);
        ordered.sort((a, b) -> a.location().compareTo(b.location()));
        SpellNode chain = null;
        for (int index = ordered.size() - 1; index >= 0; index--) {
            SpellNode node = SpellNode.of(ordered.get(index));
            chain = chain == null ? node : node.then(chain);
        }
        Spell sample = Spell.empty().withRoot(SpellNode.of(Spell.ORIGIN).then(chain));
        return itemStacks()
                .map(stack -> {
                    Spells.setSpell(stack, sample);
                    return stack;
                })
                .toList();
    }
}

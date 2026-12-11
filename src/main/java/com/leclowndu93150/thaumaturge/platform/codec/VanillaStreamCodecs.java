package com.leclowndu93150.thaumaturge.platform.codec;

import static com.leclowndu93150.thaumaturge.platform.codec.ByteBufCodecs.friendly;

import io.netty.buffer.ByteBuf;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.Registry;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;

/** Stream codecs that 1.21 keeps as static fields on vanilla classes, such as {@code BlockPos.STREAM_CODEC}. */
public final class VanillaStreamCodecs {
    public static final StreamCodec<ByteBuf, BlockPos> BLOCK_POS =
            StreamCodec.of((buf, pos) -> buf.writeLong(pos.asLong()), buf -> BlockPos.of(buf.readLong()));
    public static final StreamCodec<ByteBuf, ResourceLocation> RESOURCE_LOCATION =
            ByteBufCodecs.STRING_UTF8.map(ResourceLocation::parse, ResourceLocation::toString);
    public static final StreamCodec<ByteBuf, UUID> UUID_CODEC = StreamCodec.of(
            (buf, id) -> {
                buf.writeLong(id.getMostSignificantBits());
                buf.writeLong(id.getLeastSignificantBits());
            },
            buf -> new UUID(buf.readLong(), buf.readLong()));
    public static final StreamCodec<ByteBuf, GlobalPos> GLOBAL_POS = StreamCodec.of(
            (buf, pos) -> friendly(buf).writeGlobalPos(pos),
            buf -> friendly(buf).readGlobalPos());
    public static final StreamCodec<ByteBuf, Direction> DIRECTION =
            ByteBufCodecs.idMapper(Direction::from3DDataValue, Direction::get3DDataValue);
    public static final StreamCodec<RegistryFriendlyByteBuf, ItemStack> ITEM_STACK =
            StreamCodec.of(FriendlyByteBuf::writeItem, FriendlyByteBuf::readItem);
    public static final StreamCodec<RegistryFriendlyByteBuf, ItemStack> OPTIONAL_ITEM_STACK = ITEM_STACK;
    public static final StreamCodec<RegistryFriendlyByteBuf, Ingredient> INGREDIENT =
            StreamCodec.of((buf, ingredient) -> ingredient.toNetwork(buf), Ingredient::fromNetwork);
    public static final StreamCodec<RegistryFriendlyByteBuf, ParticleOptions> PARTICLE =
            StreamCodec.of(VanillaStreamCodecs::writeParticle, VanillaStreamCodecs::readParticle);

    private VanillaStreamCodecs() {}

    /** Replaces {@code ResourceKey.streamCodec}. */
    public static <T> StreamCodec<ByteBuf, ResourceKey<T>> resourceKey(ResourceKey<? extends Registry<T>> registry) {
        return RESOURCE_LOCATION.map(id -> ResourceKey.create(registry, id), ResourceKey::location);
    }

    private static void writeParticle(RegistryFriendlyByteBuf buf, ParticleOptions options) {
        ByteBufCodecs.writeVarInt(buf, BuiltInRegistries.PARTICLE_TYPE.getId(options.getType()));
        options.writeToNetwork(buf);
    }

    private static ParticleOptions readParticle(RegistryFriendlyByteBuf buf) {
        return readParticle(BuiltInRegistries.PARTICLE_TYPE.byIdOrThrow(ByteBufCodecs.readVarInt(buf)), buf);
    }

    @SuppressWarnings("deprecation")
    private static <T extends ParticleOptions> T readParticle(ParticleType<T> type, FriendlyByteBuf buf) {
        return type.getDeserializer().fromNetwork(type, buf);
    }
}

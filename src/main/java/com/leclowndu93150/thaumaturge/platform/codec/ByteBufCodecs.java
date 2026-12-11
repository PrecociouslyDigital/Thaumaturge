package com.leclowndu93150.thaumaturge.platform.codec;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DynamicOps;
import io.netty.buffer.ByteBuf;
import io.netty.handler.codec.DecoderException;
import io.netty.handler.codec.EncoderException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.IntFunction;
import java.util.function.ToIntFunction;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.RegistryOps;
import net.minecraft.resources.ResourceKey;

/** Stream codecs for primitives, containers, DFU codecs and registry entries. */
public final class ByteBufCodecs {
    public static final int MAX_STRING_LENGTH = 32767;

    public static final StreamCodec<ByteBuf, Boolean> BOOL =
            StreamCodec.of(ByteBuf::writeBoolean, ByteBuf::readBoolean);
    public static final StreamCodec<ByteBuf, Byte> BYTE =
            StreamCodec.of((buf, value) -> buf.writeByte(value), ByteBuf::readByte);
    public static final StreamCodec<ByteBuf, Short> SHORT =
            StreamCodec.of((buf, value) -> buf.writeShort(value), ByteBuf::readShort);
    public static final StreamCodec<ByteBuf, Integer> INT = StreamCodec.of(ByteBuf::writeInt, ByteBuf::readInt);
    public static final StreamCodec<ByteBuf, Long> LONG = StreamCodec.of(ByteBuf::writeLong, ByteBuf::readLong);
    public static final StreamCodec<ByteBuf, Float> FLOAT = StreamCodec.of(ByteBuf::writeFloat, ByteBuf::readFloat);
    public static final StreamCodec<ByteBuf, Double> DOUBLE = StreamCodec.of(ByteBuf::writeDouble, ByteBuf::readDouble);
    public static final StreamCodec<ByteBuf, Integer> VAR_INT =
            StreamCodec.of(ByteBufCodecs::writeVarInt, ByteBufCodecs::readVarInt);
    public static final StreamCodec<ByteBuf, Long> VAR_LONG =
            StreamCodec.of(ByteBufCodecs::writeVarLong, ByteBufCodecs::readVarLong);
    public static final StreamCodec<ByteBuf, String> STRING_UTF8 = stringUtf8(MAX_STRING_LENGTH);
    public static final StreamCodec<ByteBuf, byte[]> BYTE_ARRAY = StreamCodec.of(
            (buf, bytes) -> {
                writeVarInt(buf, bytes.length);
                buf.writeBytes(bytes);
            },
            buf -> {
                byte[] bytes = new byte[readCount(buf, buf.readableBytes())];
                buf.readBytes(bytes);
                return bytes;
            });
    public static final StreamCodec<ByteBuf, CompoundTag> COMPOUND_TAG = StreamCodec.of(
            (buf, tag) -> friendly(buf).writeNbt(tag), buf -> friendly(buf).readAnySizeNbt());

    private ByteBufCodecs() {}

    public static StreamCodec<ByteBuf, String> stringUtf8(int maxLength) {
        return StreamCodec.of(
                (buf, value) -> {
                    if (value.length() > maxLength) {
                        throw new EncoderException("String is " + value.length() + " chars, limit is " + maxLength);
                    }
                    byte[] bytes = value.getBytes(StandardCharsets.UTF_8);
                    writeVarInt(buf, bytes.length);
                    buf.writeBytes(bytes);
                },
                buf -> {
                    int length = readCount(buf, maxLength * 3);
                    String value = buf.toString(buf.readerIndex(), length, StandardCharsets.UTF_8);
                    buf.skipBytes(length);
                    if (value.length() > maxLength) {
                        throw new DecoderException("String is " + value.length() + " chars, limit is " + maxLength);
                    }
                    return value;
                });
    }

    public static <B extends ByteBuf, V> StreamCodec<B, Optional<V>> optional(StreamCodec<? super B, V> codec) {
        return StreamCodec.of(
                (buf, value) -> {
                    buf.writeBoolean(value.isPresent());
                    value.ifPresent(present -> codec.encode(buf, present));
                },
                buf -> buf.readBoolean() ? Optional.of(codec.decode(buf)) : Optional.empty());
    }

    public static <B extends ByteBuf, V, C extends Collection<V>> StreamCodec<B, C> collection(
            IntFunction<C> factory, StreamCodec<? super B, V> element, int maxSize) {
        return StreamCodec.of(
                (buf, values) -> {
                    writeCount(buf, values.size(), maxSize);
                    for (V value : values) {
                        element.encode(buf, value);
                    }
                },
                buf -> {
                    int size = readCount(buf, maxSize);
                    C values = factory.apply(Math.min(size, 65536));
                    for (int i = 0; i < size; i++) {
                        values.add(element.decode(buf));
                    }
                    return values;
                });
    }

    public static <B extends ByteBuf, V, C extends Collection<V>> StreamCodec<B, C> collection(
            IntFunction<C> factory, StreamCodec<? super B, V> element) {
        return collection(factory, element, Integer.MAX_VALUE);
    }

    public static <B extends ByteBuf, V> StreamCodec.CodecOperation<B, V, List<V>> list() {
        return list(Integer.MAX_VALUE);
    }

    public static <B extends ByteBuf, V> StreamCodec.CodecOperation<B, V, List<V>> list(int maxSize) {
        return element -> collection(ArrayList::new, element, maxSize);
    }

    public static <B extends ByteBuf, K, V, M extends Map<K, V>> StreamCodec<B, M> map(
            IntFunction<? extends M> factory,
            StreamCodec<? super B, K> keys,
            StreamCodec<? super B, V> values,
            int maxSize) {
        return StreamCodec.of(
                (buf, map) -> {
                    writeCount(buf, map.size(), maxSize);
                    map.forEach((key, value) -> {
                        keys.encode(buf, key);
                        values.encode(buf, value);
                    });
                },
                buf -> {
                    int size = readCount(buf, maxSize);
                    M map = factory.apply(Math.min(size, 65536));
                    for (int i = 0; i < size; i++) {
                        K key = keys.decode(buf);
                        map.put(key, values.decode(buf));
                    }
                    return map;
                });
    }

    public static <B extends ByteBuf, K, V, M extends Map<K, V>> StreamCodec<B, M> map(
            IntFunction<? extends M> factory, StreamCodec<? super B, K> keys, StreamCodec<? super B, V> values) {
        return map(factory, keys, values, Integer.MAX_VALUE);
    }

    /** Sends a value as the int that {@code toId} gives it. */
    public static <T> StreamCodec<ByteBuf, T> idMapper(IntFunction<T> fromId, ToIntFunction<T> toId) {
        return VAR_INT.map(fromId::apply, toId::applyAsInt);
    }

    public static <T> StreamCodec<ByteBuf, T> fromCodec(Codec<T> codec) {
        return tagCodec(codec, buf -> NbtOps.INSTANCE);
    }

    public static <T> StreamCodec<RegistryFriendlyByteBuf, T> fromCodecWithRegistries(Codec<T> codec) {
        return tagCodec(codec, buf -> RegistryOps.create(NbtOps.INSTANCE, buf.registryAccess()));
    }

    public static <T> StreamCodec<RegistryFriendlyByteBuf, T> registry(ResourceKey<? extends Registry<T>> key) {
        return StreamCodec.of(
                (buf, value) -> writeVarInt(
                        buf, buf.registryAccess().registryOrThrow(key).getId(value)),
                buf -> buf.registryAccess().registryOrThrow(key).byIdOrThrow(readVarInt(buf)));
    }

    public static <T> StreamCodec<RegistryFriendlyByteBuf, Holder<T>> holderRegistry(
            ResourceKey<? extends Registry<T>> key) {
        return StreamCodec.of(
                (buf, holder) -> writeVarInt(
                        buf, buf.registryAccess().registryOrThrow(key).getId(holder.value())),
                buf -> {
                    int id = readVarInt(buf);
                    return buf.registryAccess()
                            .registryOrThrow(key)
                            .getHolder(id)
                            .orElseThrow(() -> new DecoderException("No entry " + id + " in " + key.location()));
                });
    }

    public static void writeCount(ByteBuf buf, int count, int max) {
        if (count > max) {
            throw new EncoderException(count + " elements exceed the limit of " + max);
        }
        writeVarInt(buf, count);
    }

    public static int readCount(ByteBuf buf, int max) {
        int count = readVarInt(buf);
        if (count < 0 || count > max) {
            throw new DecoderException(count + " elements exceed the limit of " + max);
        }
        return count;
    }

    public static void writeVarInt(ByteBuf buf, int value) {
        while ((value & ~0x7F) != 0) {
            buf.writeByte((value & 0x7F) | 0x80);
            value >>>= 7;
        }
        buf.writeByte(value);
    }

    public static int readVarInt(ByteBuf buf) {
        int value = 0;
        for (int shift = 0; shift < 35; shift += 7) {
            byte b = buf.readByte();
            value |= (b & 0x7F) << shift;
            if ((b & 0x80) == 0) {
                return value;
            }
        }
        throw new DecoderException("VarInt is longer than 5 bytes");
    }

    public static void writeVarLong(ByteBuf buf, long value) {
        while ((value & ~0x7FL) != 0) {
            buf.writeByte((int) (value & 0x7F) | 0x80);
            value >>>= 7;
        }
        buf.writeByte((int) value);
    }

    public static long readVarLong(ByteBuf buf) {
        long value = 0;
        for (int shift = 0; shift < 70; shift += 7) {
            byte b = buf.readByte();
            value |= (long) (b & 0x7F) << shift;
            if ((b & 0x80) == 0) {
                return value;
            }
        }
        throw new DecoderException("VarLong is longer than 10 bytes");
    }

    static FriendlyByteBuf friendly(ByteBuf buf) {
        return buf instanceof FriendlyByteBuf friendly ? friendly : new FriendlyByteBuf(buf);
    }

    /** Encodes through a DFU codec to NBT. The tag sits under one key so that any tag type fits in a compound. */
    private static <B extends ByteBuf, T> StreamCodec<B, T> tagCodec(
            Codec<T> codec, java.util.function.Function<B, DynamicOps<Tag>> opsFor) {
        return StreamCodec.of(
                (buf, value) -> {
                    Tag tag = codec.encodeStart(opsFor.apply(buf), value).getOrThrow(false, message -> {
                        throw new EncoderException("Failed to encode " + value + ": " + message);
                    });
                    CompoundTag wrapper = new CompoundTag();
                    wrapper.put("v", tag);
                    friendly(buf).writeNbt(wrapper);
                },
                buf -> {
                    CompoundTag wrapper = friendly(buf).readAnySizeNbt();
                    return codec.parse(opsFor.apply(buf), wrapper.get("v")).getOrThrow(false, message -> {
                        throw new DecoderException("Failed to decode: " + message);
                    });
                });
    }
}

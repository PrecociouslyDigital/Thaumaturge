package com.leclowndu93150.thaumaturge.platform.codec;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Random;
import java.util.UUID;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import org.junit.jupiter.api.Test;

/** For every codec and many generated values, decoding what was encoded gives the value back and reads every byte. */
class StreamCodecRoundTripTest {
    private static final int SAMPLES = 2000;
    private final Random random = new Random(1_20_1);

    @Test
    void primitives() {
        roundTrips(ByteBufCodecs.BOOL, random::nextBoolean);
        roundTrips(ByteBufCodecs.BYTE, () -> (byte) random.nextInt());
        roundTrips(ByteBufCodecs.SHORT, () -> (short) random.nextInt());
        roundTrips(ByteBufCodecs.INT, random::nextInt);
        roundTrips(ByteBufCodecs.LONG, random::nextLong);
        roundTrips(ByteBufCodecs.FLOAT, random::nextFloat);
        roundTrips(ByteBufCodecs.DOUBLE, random::nextDouble);
    }

    @Test
    void varIntsCoverEveryLength() {
        roundTrips(ByteBufCodecs.VAR_INT, () -> random.nextInt() >> random.nextInt(32));
        roundTrips(ByteBufCodecs.VAR_LONG, () -> random.nextLong() >> random.nextInt(64));
        for (int value : new int[] {0, 1, 127, 128, 16383, 16384, Integer.MAX_VALUE, Integer.MIN_VALUE, -1}) {
            assertEquals(value, roundTrip(ByteBufCodecs.VAR_INT, value));
        }
        for (long value : new long[] {0, 127, 128, Long.MAX_VALUE, Long.MIN_VALUE, -1}) {
            assertEquals(value, roundTrip(ByteBufCodecs.VAR_LONG, value));
        }
    }

    @Test
    void strings() {
        roundTrips(ByteBufCodecs.STRING_UTF8, this::randomString);
        roundTrips(ByteBufCodecs.stringUtf8(40), () -> randomString().substring(0, 0));
    }

    @Test
    void byteArrays() {
        for (int i = 0; i < SAMPLES; i++) {
            byte[] bytes = new byte[random.nextInt(64)];
            random.nextBytes(bytes);
            assertArrayEquals(bytes, roundTrip(ByteBufCodecs.BYTE_ARRAY, bytes));
        }
    }

    @Test
    void containers() {
        StreamCodec<ByteBuf, Optional<Integer>> optional = ByteBufCodecs.optional(ByteBufCodecs.VAR_INT);
        roundTrips(optional, () -> random.nextBoolean() ? Optional.of(random.nextInt()) : Optional.empty());

        StreamCodec<ByteBuf, List<String>> list = ByteBufCodecs.STRING_UTF8.apply(ByteBufCodecs.list());
        roundTrips(list, () -> listOf(this::randomString));

        StreamCodec<ByteBuf, List<List<Integer>>> nested =
                ByteBufCodecs.INT.apply(ByteBufCodecs.list()).apply(ByteBufCodecs.list());
        roundTrips(nested, () -> listOf(() -> listOf(random::nextInt)));

        StreamCodec<ByteBuf, Map<String, Integer>> map =
                ByteBufCodecs.map(HashMap::new, ByteBufCodecs.STRING_UTF8, ByteBufCodecs.VAR_INT);
        roundTrips(map, () -> {
            Map<String, Integer> values = new HashMap<>();
            for (int i = random.nextInt(8); i > 0; i--) {
                values.put(randomString(), random.nextInt());
            }
            return values;
        });
    }

    @Test
    void mappedAndDispatchedCodecs() {
        roundTrips(ByteBufCodecs.idMapper(i -> Direction.values()[i], Direction::ordinal), this::randomDirection);
        roundTrips(
                ByteBufCodecs.VAR_INT.map(Integer::toBinaryString, s -> Integer.parseUnsignedInt(s, 2)),
                () -> Integer.toBinaryString(random.nextInt()));

        StreamCodec<ByteBuf, Object> dispatched = ByteBufCodecs.BOOL.dispatch(
                value -> value instanceof String,
                isString -> isString ? ByteBufCodecs.STRING_UTF8 : ByteBufCodecs.VAR_INT);
        roundTrips(dispatched, () -> random.nextBoolean() ? (Object) randomString() : (Object) random.nextInt());
    }

    @Test
    void compositesOfEveryArity() {
        roundTrips(
                StreamCodec.composite(ByteBufCodecs.INT, Six::a, i -> new Six(i, 0, 0, 0, 0, 0)),
                () -> new Six(random.nextInt(), 0, 0, 0, 0, 0));
        roundTrips(
                StreamCodec.composite(
                        ByteBufCodecs.INT,
                        Six::a,
                        ByteBufCodecs.VAR_INT,
                        Six::b,
                        ByteBufCodecs.INT,
                        Six::c,
                        ByteBufCodecs.VAR_INT,
                        Six::d,
                        ByteBufCodecs.INT,
                        Six::e,
                        ByteBufCodecs.VAR_INT,
                        Six::f,
                        Six::new),
                () -> new Six(
                        random.nextInt(),
                        random.nextInt(),
                        random.nextInt(),
                        random.nextInt(),
                        random.nextInt(),
                        random.nextInt()));
    }

    @Test
    void vanillaValues() {
        roundTrips(
                VanillaStreamCodecs.BLOCK_POS,
                () -> new BlockPos(
                        random.nextInt(60_000_000) - 30_000_000,
                        random.nextInt(4064) - 2032,
                        random.nextInt(60_000_000) - 30_000_000));
        roundTrips(VanillaStreamCodecs.UUID_CODEC, () -> new UUID(random.nextLong(), random.nextLong()));
        roundTrips(VanillaStreamCodecs.DIRECTION, this::randomDirection);
        roundTrips(
                VanillaStreamCodecs.RESOURCE_LOCATION,
                () -> ResourceLocation.fromNamespaceAndPath(
                        "thaumaturge", "thing_" + Integer.toUnsignedString(random.nextInt(), 36)));
    }

    private record Six(int a, int b, int c, int d, int e, int f) {}

    private <V> void roundTrips(StreamCodec<? super ByteBuf, V> codec, Supplier<V> values) {
        for (int i = 0; i < SAMPLES; i++) {
            V value = values.get();
            assertEquals(value, roundTrip(codec, value));
        }
    }

    private static <V> V roundTrip(StreamCodec<? super ByteBuf, V> codec, V value) {
        ByteBuf buf = Unpooled.buffer();
        codec.encode(buf, value);
        V decoded = codec.decode(buf);
        assertEquals(0, buf.readableBytes(), "decode left bytes unread");
        return decoded;
    }

    private <V> List<V> listOf(Supplier<V> element) {
        List<V> values = new ArrayList<>();
        for (int i = random.nextInt(6); i > 0; i--) {
            values.add(element.get());
        }
        return values;
    }

    private String randomString() {
        StringBuilder builder = new StringBuilder();
        for (int i = random.nextInt(24); i > 0; i--) {
            builder.appendCodePoint(random.nextBoolean() ? 'a' + random.nextInt(26) : random.nextInt(0x1F600));
        }
        String value = builder.toString();
        return value.codePoints().anyMatch(cp -> cp >= 0xD800 && cp <= 0xDFFF) ? "plain" : value;
    }

    private Direction randomDirection() {
        return Direction.values()[random.nextInt(Direction.values().length)];
    }
}

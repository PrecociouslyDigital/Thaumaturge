package com.leclowndu93150.thaumaturge.porting;

/** Just enough of the 1.21.1 classes for the recipes to see types. */
final class Stubs {
    static final String[] EVENT_BUS_21_1 = {
        "package net.neoforged.bus.api; public @interface SubscribeEvent {}",
        "package net.neoforged.bus.api; public abstract class Event {}",
        "package net.neoforged.fml.event; public interface IModBusEvent {}",
        """
        package net.neoforged.fml.common;
        public @interface EventBusSubscriber {
            String modid() default "";
            Bus bus() default Bus.GAME;
            enum Bus { GAME, MOD }
        }
        """,
        "public class RegisterThings extends net.neoforged.bus.api.Event implements net.neoforged.fml.event.IModBusEvent {}",
        "public class GameTick extends net.neoforged.bus.api.Event {}"
    };

    static final String[] TICK_EVENTS_21_1 = {
        "package net.neoforged.bus.api; public @interface SubscribeEvent {}",
        "package net.neoforged.bus.api; public abstract class Event {}",
        """
        package net.neoforged.neoforge.event.tick;
        public abstract class LevelTickEvent extends net.neoforged.bus.api.Event {
            public Object getLevel() { return null; }
            public static class Pre extends LevelTickEvent {}
            public static class Post extends LevelTickEvent {}
        }
        """,
        """
        package net.neoforged.neoforge.event.tick;
        public abstract class PlayerTickEvent extends net.neoforged.bus.api.Event {
            public Object getEntity() { return null; }
            public static class Pre extends PlayerTickEvent {}
            public static class Post extends PlayerTickEvent {}
        }
        """
    };

    static final String[] BLOCK_1_21 = {
        "package com.mojang.serialization; public interface MapCodec<A> {}",
        """
        package net.minecraft.world.level.block.state;
        public abstract class BlockBehaviour {
            protected abstract com.mojang.serialization.MapCodec<? extends net.minecraft.world.level.block.Block> codec();
            protected boolean isRandomlyTicking(Object state) { return false; }
            public float getFriction() { return 0; }
        }
        """,
        """
        package net.minecraft.world.level.block;
        public class Block extends net.minecraft.world.level.block.state.BlockBehaviour {
            protected static <B extends Block> com.mojang.serialization.MapCodec<B> simpleCodec(java.util.function.Function<Object, B> f) { return null; }
            protected com.mojang.serialization.MapCodec<? extends Block> codec() { return null; }
            protected void createBlockStateDefinition(Object builder) {}
        }
        """
    };

    static final String[] COMPONENTS_1_21 = {
        "package net.minecraft.core.component; public final class DataComponentType<T> {}",
        """
        package net.minecraft.core.component;
        public final class DataComponents {
            public static final DataComponentType<Integer> DAMAGE = null;
        }
        """,
        """
        package net.minecraft.world.item;
        import java.util.function.Supplier;
        import net.minecraft.core.component.DataComponentType;
        public final class ItemStack {
            public <T> T get(DataComponentType<T> type) { return null; }
            public <T> T get(Supplier<? extends DataComponentType<T>> type) { return null; }
            public <T> T getOrDefault(Supplier<? extends DataComponentType<T>> type, T fallback) { return null; }
            public <T> T set(DataComponentType<T> type, T value) { return null; }
        }
        """,
        """
        import java.util.function.Supplier;
        import net.minecraft.core.component.DataComponentType;
        public final class Mod {
            public static final DataComponentType<Integer> CHARGE = null;
            public static final Supplier<DataComponentType<Integer>> CHARGE_HOLDER = null;
        }
        """
    };

    static final String[] ENTITY_1_21 = {
        """
        package net.minecraft.network.syncher;
        public class SynchedEntityData {
            public static class Builder {
                public Builder define(int id, Object value) { return this; }
            }
            public void define(int id, Object value) {}
        }
        """,
        """
        package net.minecraft.world.entity;
        import net.minecraft.network.syncher.SynchedEntityData;
        public abstract class Entity {
            protected SynchedEntityData entityData;
            protected void defineSynchedData(SynchedEntityData.Builder builder) {}
        }
        """
    };

    private Stubs() {}
}

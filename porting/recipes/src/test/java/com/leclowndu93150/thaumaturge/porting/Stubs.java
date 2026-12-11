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

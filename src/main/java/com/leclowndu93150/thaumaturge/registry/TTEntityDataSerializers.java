package com.leclowndu93150.thaumaturge.registry;

import com.leclowndu93150.thaumaturge.TTIds;
import com.leclowndu93150.thaumaturge.content.golem.GolemProperties;
import com.leclowndu93150.thaumaturge.content.golem.accessory.GolemAccessoryStates;
import com.leclowndu93150.thaumaturge.platform.registries.DeferredHolder;
import com.leclowndu93150.thaumaturge.platform.registries.DeferredRegister;
import com.leclowndu93150.thaumaturge.platform.codec.RegistryFriendlyByteBuf;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.syncher.EntityDataSerializer;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.ForgeRegistries;

public final class TTEntityDataSerializers {
    public static final DeferredRegister<EntityDataSerializer<?>> SERIALIZERS =
            DeferredRegister.create(ForgeRegistries.Keys.ENTITY_DATA_SERIALIZERS, TTIds.MODID);

    public static final DeferredHolder<EntityDataSerializer<?>, EntityDataSerializer<GolemProperties>>
            GOLEM_PROPERTIES = SERIALIZERS.register(
                    "golem_properties",
                    () -> EntityDataSerializer.simple(
                            (buf, value) -> GolemProperties.STREAM_CODEC.encode(buf, value),
                            buf -> GolemProperties.STREAM_CODEC.decode(buf)));

    public static final DeferredHolder<EntityDataSerializer<?>, EntityDataSerializer<GolemAccessoryStates>>
            GOLEM_ACCESSORY_STATES = SERIALIZERS.register(
                    "golem_accessory_states",
                    () -> EntityDataSerializer.simple(
                            (buf, value) ->
                                    GolemAccessoryStates.STREAM_CODEC.encode(RegistryFriendlyByteBuf.of(buf), value),
                            buf -> GolemAccessoryStates.STREAM_CODEC.decode(RegistryFriendlyByteBuf.of(buf))));

    private TTEntityDataSerializers() {}

    public static void register(IEventBus modBus) {
        SERIALIZERS.register(modBus);
    }
}

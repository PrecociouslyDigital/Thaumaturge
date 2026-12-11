package com.leclowndu93150.thaumaturge.network;

import com.leclowndu93150.thaumaturge.TTIds;
import com.leclowndu93150.thaumaturge.content.golem.logistics.MenuGolemLogistics;
import com.leclowndu93150.thaumaturge.platform.codec.ByteBufCodecs;
import com.leclowndu93150.thaumaturge.platform.codec.RegistryFriendlyByteBuf;
import com.leclowndu93150.thaumaturge.platform.codec.StreamCodec;
import com.leclowndu93150.thaumaturge.platform.network.CustomPacketPayload;
import com.leclowndu93150.thaumaturge.platform.network.IPayloadContext;
import net.minecraft.server.level.ServerPlayer;

public record ServerboundLogisticsSearchPayload(String text) implements CustomPacketPayload {
    public static final Type<ServerboundLogisticsSearchPayload> TYPE = new Type<>(TTIds.rl("logistics_search"));

    public static final StreamCodec<RegistryFriendlyByteBuf, ServerboundLogisticsSearchPayload> STREAM_CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.stringUtf8(MenuGolemLogistics.SEARCH_MAX_LENGTH),
                    ServerboundLogisticsSearchPayload::text,
                    ServerboundLogisticsSearchPayload::new);

    public static void handle(ServerboundLogisticsSearchPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer player
                    && player.containerMenu instanceof MenuGolemLogistics menu) {
                menu.setSearchText(payload.text());
            }
        });
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}

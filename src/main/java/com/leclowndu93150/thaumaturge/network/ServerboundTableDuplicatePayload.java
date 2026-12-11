package com.leclowndu93150.thaumaturge.network;

import com.leclowndu93150.thaumaturge.TTIds;
import com.leclowndu93150.thaumaturge.content.research.table.BlockEntityResearchTable;
import com.leclowndu93150.thaumaturge.content.research.table.MenuResearchTable;
import com.leclowndu93150.thaumaturge.platform.codec.RegistryFriendlyByteBuf;
import com.leclowndu93150.thaumaturge.platform.codec.StreamCodec;
import com.leclowndu93150.thaumaturge.platform.codec.VanillaStreamCodecs;
import com.leclowndu93150.thaumaturge.platform.network.CustomPacketPayload;
import com.leclowndu93150.thaumaturge.platform.network.IPayloadContext;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;

public record ServerboundTableDuplicatePayload(BlockPos pos) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<ServerboundTableDuplicatePayload> TYPE =
            new CustomPacketPayload.Type<>(TTIds.rl("table_duplicate"));

    public static final StreamCodec<RegistryFriendlyByteBuf, ServerboundTableDuplicatePayload> STREAM_CODEC =
            StreamCodec.composite(
                    VanillaStreamCodecs.BLOCK_POS,
                    ServerboundTableDuplicatePayload::pos,
                    ServerboundTableDuplicatePayload::new);

    public static void handle(ServerboundTableDuplicatePayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            BlockEntityResearchTable table = BlockMenuGuard.target(context, payload.pos(), MenuResearchTable.class);
            if (table != null) {
                table.duplicateNote((ServerPlayer) context.player());
            }
        });
    }

    @Override
    public CustomPacketPayload.Type<ServerboundTableDuplicatePayload> type() {
        return TYPE;
    }
}

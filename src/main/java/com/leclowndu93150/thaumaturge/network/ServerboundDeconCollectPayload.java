package com.leclowndu93150.thaumaturge.network;

import com.leclowndu93150.thaumaturge.TTIds;
import com.leclowndu93150.thaumaturge.content.research.decon.BlockEntityDeconstructionTable;
import com.leclowndu93150.thaumaturge.content.research.decon.MenuDeconstructionTable;
import com.leclowndu93150.thaumaturge.platform.codec.RegistryFriendlyByteBuf;
import com.leclowndu93150.thaumaturge.platform.codec.StreamCodec;
import com.leclowndu93150.thaumaturge.platform.codec.VanillaStreamCodecs;
import com.leclowndu93150.thaumaturge.platform.network.CustomPacketPayload;
import com.leclowndu93150.thaumaturge.platform.network.IPayloadContext;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;

public record ServerboundDeconCollectPayload(BlockPos pos) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<ServerboundDeconCollectPayload> TYPE =
            new CustomPacketPayload.Type<>(TTIds.rl("decon_collect"));

    public static final StreamCodec<RegistryFriendlyByteBuf, ServerboundDeconCollectPayload> STREAM_CODEC =
            StreamCodec.composite(
                    VanillaStreamCodecs.BLOCK_POS,
                    ServerboundDeconCollectPayload::pos,
                    ServerboundDeconCollectPayload::new);

    public static void handle(ServerboundDeconCollectPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            BlockEntityDeconstructionTable table =
                    BlockMenuGuard.target(context, payload.pos(), MenuDeconstructionTable.class);
            if (table != null) {
                table.collect((ServerPlayer) context.player());
            }
        });
    }

    @Override
    public CustomPacketPayload.Type<ServerboundDeconCollectPayload> type() {
        return TYPE;
    }
}

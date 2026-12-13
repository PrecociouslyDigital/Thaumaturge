package com.leclowndu93150.thaumaturge.network;

import com.leclowndu93150.thaumaturge.TTIds;
import com.leclowndu93150.thaumaturge.api.aspect.IAspect;
import com.leclowndu93150.thaumaturge.content.research.table.BlockEntityResearchTable;
import com.leclowndu93150.thaumaturge.content.research.table.MenuResearchTable;
import com.leclowndu93150.thaumaturge.platform.codec.ByteBufCodecs;
import com.leclowndu93150.thaumaturge.platform.codec.RegistryFriendlyByteBuf;
import com.leclowndu93150.thaumaturge.platform.codec.StreamCodec;
import com.leclowndu93150.thaumaturge.platform.codec.VanillaStreamCodecs;
import com.leclowndu93150.thaumaturge.platform.network.CustomPacketPayload;
import com.leclowndu93150.thaumaturge.platform.network.IPayloadContext;
import com.leclowndu93150.thaumaturge.platform.world.Entities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import org.jspecify.annotations.Nullable;

public record ServerboundTableCombinePayload(
        BlockPos pos, ResourceLocation first, ResourceLocation second, boolean bonusFirst, boolean bonusSecond)
        implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<ServerboundTableCombinePayload> TYPE =
            new CustomPacketPayload.Type<>(TTIds.rl("table_combine"));

    public static final StreamCodec<RegistryFriendlyByteBuf, ServerboundTableCombinePayload> STREAM_CODEC =
            StreamCodec.composite(
                    VanillaStreamCodecs.BLOCK_POS,
                    ServerboundTableCombinePayload::pos,
                    VanillaStreamCodecs.RESOURCE_LOCATION,
                    ServerboundTableCombinePayload::first,
                    VanillaStreamCodecs.RESOURCE_LOCATION,
                    ServerboundTableCombinePayload::second,
                    ByteBufCodecs.BOOL,
                    ServerboundTableCombinePayload::bonusFirst,
                    ByteBufCodecs.BOOL,
                    ServerboundTableCombinePayload::bonusSecond,
                    ServerboundTableCombinePayload::new);

    public static void handle(ServerboundTableCombinePayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            BlockEntityResearchTable table = BlockMenuGuard.target(context, payload.pos(), MenuResearchTable.class);
            if (table == null) {
                return;
            }
            ServerPlayer player = (ServerPlayer) context.player();
            Holder<IAspect> first = resolve(player, payload.first());
            Holder<IAspect> second = resolve(player, payload.second());
            if (first != null && second != null) {
                table.combineAspects(player, first, second, payload.bonusFirst(), payload.bonusSecond());
            }
        });
    }

    private static @Nullable Holder<IAspect> resolve(ServerPlayer player, ResourceLocation id) {
        return Entities.registryAccess(player)
                .lookupOrThrow(IAspect.REGISTRY_KEY)
                .get(ResourceKey.create(IAspect.REGISTRY_KEY, id))
                .map(reference -> (Holder<IAspect>) reference)
                .orElse(null);
    }

    @Override
    public CustomPacketPayload.Type<ServerboundTableCombinePayload> type() {
        return TYPE;
    }
}

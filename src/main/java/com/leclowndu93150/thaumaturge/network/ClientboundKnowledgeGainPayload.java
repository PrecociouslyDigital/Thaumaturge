package com.leclowndu93150.thaumaturge.network;

import com.leclowndu93150.thaumaturge.TTIds;
import com.leclowndu93150.thaumaturge.api.capability.KnowledgeType;
import com.leclowndu93150.thaumaturge.api.research.IResearchCategory;
import com.leclowndu93150.thaumaturge.platform.codec.ByteBufCodecs;
import com.leclowndu93150.thaumaturge.platform.codec.RegistryFriendlyByteBuf;
import com.leclowndu93150.thaumaturge.platform.codec.StreamCodec;
import com.leclowndu93150.thaumaturge.platform.codec.VanillaStreamCodecs;
import com.leclowndu93150.thaumaturge.platform.network.CustomPacketPayload;
import java.util.Optional;
import net.minecraft.resources.ResourceKey;

public record ClientboundKnowledgeGainPayload(
        KnowledgeType knowledgeType, Optional<ResourceKey<IResearchCategory>> category, int count)
        implements CustomPacketPayload {
    public static final Type<ClientboundKnowledgeGainPayload> TYPE = new Type<>(TTIds.rl("knowledge_gain"));

    public static final StreamCodec<RegistryFriendlyByteBuf, ClientboundKnowledgeGainPayload> STREAM_CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.idMapper(index -> KnowledgeType.values()[index], KnowledgeType::ordinal),
                    ClientboundKnowledgeGainPayload::knowledgeType,
                    ByteBufCodecs.optional(VanillaStreamCodecs.resourceKey(IResearchCategory.REGISTRY_KEY)),
                    ClientboundKnowledgeGainPayload::category,
                    ByteBufCodecs.VAR_INT,
                    ClientboundKnowledgeGainPayload::count,
                    ClientboundKnowledgeGainPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}

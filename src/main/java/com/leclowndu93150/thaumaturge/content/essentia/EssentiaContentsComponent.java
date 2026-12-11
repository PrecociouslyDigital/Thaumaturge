package com.leclowndu93150.thaumaturge.content.essentia;

import com.leclowndu93150.thaumaturge.api.essentia.EssentiaList;
import com.leclowndu93150.thaumaturge.platform.codec.RegistryFriendlyByteBuf;
import com.leclowndu93150.thaumaturge.platform.codec.StreamCodec;
import com.mojang.serialization.Codec;

public final class EssentiaContentsComponent {
    public static final Codec<EssentiaList> CODEC = EssentiaList.CODEC;
    public static final StreamCodec<RegistryFriendlyByteBuf, EssentiaList> STREAM_CODEC = EssentiaList.STREAM_CODEC;

    private EssentiaContentsComponent() {}
}

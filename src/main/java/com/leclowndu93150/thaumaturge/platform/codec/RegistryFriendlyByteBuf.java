package com.leclowndu93150.thaumaturge.platform.codec;

import com.leclowndu93150.thaumaturge.platform.CurrentRegistries;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.FriendlyByteBuf;

/** A buffer that knows the registries of the connection it travels over. */
public class RegistryFriendlyByteBuf extends FriendlyByteBuf {
    private final RegistryAccess registryAccess;

    public RegistryFriendlyByteBuf(ByteBuf source, RegistryAccess registryAccess) {
        super(source);
        this.registryAccess = registryAccess;
    }

    public RegistryAccess registryAccess() {
        return registryAccess;
    }

    /** The buffer itself if it already carries registries, otherwise a view of it with the current registries. */
    public static RegistryFriendlyByteBuf of(FriendlyByteBuf buffer) {
        return buffer instanceof RegistryFriendlyByteBuf registryBuffer
                ? registryBuffer
                : new RegistryFriendlyByteBuf(buffer, CurrentRegistries.get());
    }
}

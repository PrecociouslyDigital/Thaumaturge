package com.leclowndu93150.thaumaturge.platform.attachment;

import com.leclowndu93150.thaumaturge.platform.registries.DeferredHolder;
import java.util.Optional;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraftforge.common.capabilities.ICapabilityProvider;
import org.jetbrains.annotations.Nullable;

/**
 * Reads and writes attachments on entities, chunks, levels and block entities. Each method mirrors the NeoForge
 * {@code IAttachmentHolder} method of the same name, with the holder as the first argument.
 */
public final class Attachments {
    private Attachments() {}

    /** Returns the value, creating and storing the default first if the holder has none. */
    public static <T> T getData(ICapabilityProvider holder, AttachmentType<T> type) {
        return storage(holder).get(type);
    }

    public static <T> T getData(ICapabilityProvider holder, DeferredHolder<AttachmentType<?>, AttachmentType<T>> type) {
        return getData(holder, type.get());
    }

    public static <T> Optional<T> getExistingData(ICapabilityProvider holder, AttachmentType<T> type) {
        return storage(holder).existing(type);
    }

    public static <T> Optional<T> getExistingData(
            ICapabilityProvider holder, DeferredHolder<AttachmentType<?>, AttachmentType<T>> type) {
        return getExistingData(holder, type.get());
    }

    public static <T> @Nullable T getExistingDataOrNull(ICapabilityProvider holder, AttachmentType<T> type) {
        return getExistingData(holder, type).orElse(null);
    }

    public static <T> @Nullable T getExistingDataOrNull(
            ICapabilityProvider holder, DeferredHolder<AttachmentType<?>, AttachmentType<T>> type) {
        return getExistingDataOrNull(holder, type.get());
    }

    public static boolean hasData(ICapabilityProvider holder, AttachmentType<?> type) {
        return storage(holder).has(type);
    }

    public static boolean hasData(
            ICapabilityProvider holder, DeferredHolder<AttachmentType<?>, ? extends AttachmentType<?>> type) {
        return hasData(holder, type.get());
    }

    /** Stores the value and returns the previous one. Marks a chunk holder as needing a save. */
    public static <T> @Nullable T setData(ICapabilityProvider holder, AttachmentType<T> type, T value) {
        T previous = storage(holder).set(type, value);
        markUnsaved(holder);
        return previous;
    }

    public static <T> @Nullable T setData(
            ICapabilityProvider holder, DeferredHolder<AttachmentType<?>, AttachmentType<T>> type, T value) {
        return setData(holder, type.get(), value);
    }

    public static <T> @Nullable T removeData(ICapabilityProvider holder, AttachmentType<T> type) {
        T previous = storage(holder).set(type, null);
        markUnsaved(holder);
        return previous;
    }

    public static <T> @Nullable T removeData(
            ICapabilityProvider holder, DeferredHolder<AttachmentType<?>, AttachmentType<T>> type) {
        return removeData(holder, type.get());
    }

    /** Sends the holder's current value to the players that the type's sync predicate allows. */
    public static void syncData(ICapabilityProvider holder, AttachmentType<?> type) {
        AttachmentSync.send(holder, type);
    }

    public static void syncData(
            ICapabilityProvider holder, DeferredHolder<AttachmentType<?>, ? extends AttachmentType<?>> type) {
        syncData(holder, type.get());
    }

    /**
     * False while an entity is being constructed. NeoForge holders take attachments from the start, but Forge attaches
     * capabilities after the constructor's first size event.
     */
    public static boolean canHold(ICapabilityProvider holder) {
        return holder.getCapability(AttachmentStorage.CAPABILITY).isPresent();
    }

    static AttachmentStorage storage(ICapabilityProvider holder) {
        return holder.getCapability(AttachmentStorage.CAPABILITY)
                .orElseThrow(() -> new IllegalStateException(holder + " cannot hold attachments"));
    }

    private static void markUnsaved(ICapabilityProvider holder) {
        if (holder instanceof LevelChunk chunk) {
            chunk.setUnsaved(true);
        }
    }
}

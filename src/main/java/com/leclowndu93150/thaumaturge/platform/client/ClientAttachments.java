package com.leclowndu93150.thaumaturge.platform.client;

import com.leclowndu93150.thaumaturge.platform.attachment.AttachmentSync;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.Entity;

/** Stores synced attachment values on the client's copy of their holder. */
public final class ClientAttachments {
    private ClientAttachments() {}

    public static void apply(AttachmentSync.Payload payload) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) {
            return;
        }
        switch (payload.target()) {
            case ENTITY -> {
                Entity entity = level.getEntity((int) payload.targetId());
                if (entity != null) {
                    payload.applyTo(entity);
                    // A synced attachment can set an entity's size, as LegacySpiderlings does.
                    entity.refreshDimensions();
                }
            }
            case CHUNK -> payload.applyTo(level.getChunk(payload.chunk().x, payload.chunk().z));
            case LEVEL -> payload.applyTo(level);
        }
    }
}

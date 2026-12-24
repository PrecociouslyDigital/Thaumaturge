package com.leclowndu93150.thaumaturge.platform.mixin;

import com.leclowndu93150.thaumaturge.platform.attachment.AttachmentHolder;
import com.leclowndu93150.thaumaturge.platform.attachment.AttachmentStorage;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraftforge.common.capabilities.ICapabilityProvider;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin({Entity.class, Level.class, LevelChunk.class})
public class AttachmentHolderMixin implements AttachmentHolder {
    @Unique
    private final AttachmentStorage thaumaturge$attachments = new AttachmentStorage((ICapabilityProvider) this);

    @Override
    public AttachmentStorage thaumaturge$attachments() {
        return thaumaturge$attachments;
    }
}

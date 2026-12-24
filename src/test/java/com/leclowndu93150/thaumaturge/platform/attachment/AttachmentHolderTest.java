package com.leclowndu93150.thaumaturge.platform.attachment;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.leclowndu93150.thaumaturge.registry.TTAttachments;
import com.mojang.authlib.GameProfile;
import java.util.List;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraftforge.common.capabilities.ICapabilityProviderImpl;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.event.ForgeEventFactory;
import net.minecraftforge.server.ServerLifecycleHooks;
import org.junit.jupiter.api.Test;

/** Attachments last as long as their holder, whatever Forge does to its capabilities. */
class AttachmentHolderTest {
    private static ServerLevel level() {
        return ServerLifecycleHooks.getCurrentServer().overworld();
    }

    private static FakePlayer player() {
        return new FakePlayer(level(), new GameProfile(UUID.randomUUID(), "holder"));
    }

    @Test
    void everyHolderKeepsItsAttachmentsWhenItsCapabilitiesAreInvalid() {
        LevelChunk chunk =
                new LevelChunk(level(), level().getChunkAt(BlockPos.ZERO).getPos());
        for (ICapabilityProviderImpl<?> holder : List.of(player(), chunk)) {
            AttachmentStorage before = Attachments.storage(holder);
            holder.invalidateCaps();
            assertSame(before, Attachments.storage(holder));
        }
    }

    /** A dead player keeps ticking after the server removes it. */
    @Test
    void aRemovedPlayerCanTick() {
        FakePlayer player = player();
        player.remove(Entity.RemovalReason.KILLED);
        assertDoesNotThrow(() -> ForgeEventFactory.onPlayerPostTick(player));
    }

    @Test
    void attachmentsSaveAndLoadWithTheirEntity() {
        Entity spider = EntityType.SPIDER.create(level());
        Attachments.setData(spider, TTAttachments.LEGACY_TAINT_SPIDERLING, true);
        CompoundTag saved = spider.saveWithoutId(new CompoundTag());
        assertTrue(saved.getCompound("ForgeCaps").contains("thaumaturge:attachments"));
        Entity loaded = EntityType.SPIDER.create(level());
        loaded.load(saved);
        assertTrue(Attachments.getData(loaded, TTAttachments.LEGACY_TAINT_SPIDERLING));
    }
}

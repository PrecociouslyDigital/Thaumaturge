package com.leclowndu93150.thaumaturge.platform.attachment;

/** Mixed into entities, chunks and levels, so their attachments last as long as they do. */
public interface AttachmentHolder {
    AttachmentStorage thaumaturge$attachments();
}

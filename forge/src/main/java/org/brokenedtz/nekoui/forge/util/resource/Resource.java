package org.brokenedtz.nekoui.forge.util.resource;

import org.jetbrains.annotations.Nullable;

import java.io.Closeable;
import java.io.IOException;
import java.io.InputStream;

public interface Resource extends Closeable {
    @Nullable
    InputStream open() throws IOException;

    boolean isReady();

    boolean isLoadingCompleted();

    boolean isLoadingFailed();

    @SuppressWarnings("all")
    default void waitForReady(long timeoutMs) {
        long start = System.currentTimeMillis();
        while(!this.isReady() && ((start + timeoutMs) > System.currentTimeMillis()));
    }

    @SuppressWarnings("all")
    default void waitForLoadingCompletedOrFailed(long timeoutMs) {
        long start = System.currentTimeMillis();
        while(!this.isLoadingCompleted() && !this.isLoadingFailed() && ((start + timeoutMs) > System.currentTimeMillis()));
    }

    boolean isClosed();
}

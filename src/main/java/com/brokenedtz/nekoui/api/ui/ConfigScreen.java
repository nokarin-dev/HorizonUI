package com.brokenedtz.nekoui.api.ui;

import java.util.function.Consumer;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.ApiStatus.Internal;

@Internal
public interface ConfigScreen {
    void setSavingRunnable(@Nullable Runnable var1);

    void setClosingRunnable(@Nullable Runnable var1);

    void setAfterInitConsumer(@Nullable Consumer<Screen> var1);

    ResourceLocation getBackgroundLocation();

    boolean isRequiresRestart();

    boolean isEdited();

    void saveAll(boolean var1);
}

package org.brokenedtz.nekoui.forge.background;

import net.minecraft.client.gui.screens.Screen;
import org.brokenedtz.nekoui.forge.NekoUIForge;
import org.brokenedtz.nekoui.forge.util.rendering.ui.widget.NavigatableWidget;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nullable;
import java.util.function.Consumer;

@SuppressWarnings("all")
public abstract class MenuBackgroundBuilder<T extends MenuBackground> {
    private final String identifier;

    public MenuBackgroundBuilder(String uniqueIdentifier) {
        this.identifier = uniqueIdentifier;
    }

    public abstract void buildNewOrEditInstance(@Nullable Screen currentScreen, @Nullable T backgroundToEdit, @NotNull Consumer<T> backgroundConsumer);

    public void buildNewOrEditInstanceInternal(@Nullable Screen currentScreen, @Nullable MenuBackground backgroundToEdit, Consumer<MenuBackground> backgroundConsumer) {
        try {
            this.buildNewOrEditInstance(currentScreen, (T) backgroundToEdit, (Consumer<T>) backgroundConsumer);
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    @NotNull
    public String getIdentifier() {
        return this.identifier;
    }
}

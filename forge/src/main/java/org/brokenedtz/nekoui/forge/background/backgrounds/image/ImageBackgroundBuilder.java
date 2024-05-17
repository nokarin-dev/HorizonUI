package org.brokenedtz.nekoui.forge.background.backgrounds.image;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import org.brokenedtz.nekoui.forge.background.MenuBackgroundBuilder;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.function.Consumer;

public class ImageBackgroundBuilder extends MenuBackgroundBuilder<ImageBackground> {
    public ImageBackgroundBuilder() {
        super("image");
    }

    @Override
    public void buildNewOrEditInstance(Screen currentScreen, @Nullable ImageBackground backgroundToEdit, @NotNull Consumer<ImageBackground> backgroundConsumer) {
        ImageBackground back = (backgroundToEdit != null) ? (ImageBackground) backgroundToEdit.copy() : null;
        if (back == null) {
            back = new ImageBackground(this);
        }
        Minecraft.getInstance().setScreen(currentScreen);
    }
}

package org.brokenedtz.nekoui.forge.background.backgrounds;

import org.brokenedtz.nekoui.forge.background.MenuBackgroundRegister;
import org.brokenedtz.nekoui.forge.background.backgrounds.image.ImageBackground;
import org.brokenedtz.nekoui.forge.background.backgrounds.image.ImageBackgroundBuilder;

public class MenuBackgrounds {
    public static final ImageBackgroundBuilder IMAGE = new ImageBackgroundBuilder();

    public static void registerAll() {
        MenuBackgroundRegister.register(IMAGE);
    }
}

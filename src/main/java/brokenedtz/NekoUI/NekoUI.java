package brokenedtz.NekoUI;

import brokenedtz.NekoUI.config.NekoUIConfig;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;

@Mod("nekoui_id")
public class NekoUI {
    public static final String neko = "nekoui_id";

    public NekoUI() {
        MinecraftForge.EVENT_BUS.register(this);

        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, NekoUIConfig.SPEC);
    }
}
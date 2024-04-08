package brokenedtz.NekoUI.config;

import brokenedtz.NekoUI.NekoUI;
import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = NekoUI.neko, bus = Mod.EventBusSubscriber.Bus.MOD)
public class NekoUIConfig {
    private static final ForgeConfigSpec.Builder BUILDER = new ForgeConfigSpec.Builder();

    public static final ForgeConfigSpec SPEC;

    static {
        BUILDER.push("Configuration");

        BUILDER.pop();
        SPEC = BUILDER.build();
    }
}

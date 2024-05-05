package com.brokenedtz.nekoui.forge;

import arc.Core;
import arc.Events;
import arc.util.Log;
import mindustry.game.EventType;
import mindustry.mod.Mod;
import mindustry.ui.dialogs.BaseDialog;

import static mindustry.Vars.tree;

public class FirstLoadForge extends Mod {
    public static void load() {
        Events.on(EventType.ClientLoadEvent.class, event -> {
            Log.info("NekoUI > 1.0-alpha sucessfully loaded");
            if (Core.settings.getBool("firstTime")) {
                BaseDialog dialog = new BaseDialog(Core.bundle.get("firstTimeDialog.title"));
                dialog.show();
            }
            tree.loadSound("miyu").loop();
        });
    }
}

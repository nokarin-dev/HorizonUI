package org.brokenedtz.nekoui.forge.mods;

import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.loading.moddiscovery.ModInfo;
import org.brokenedtz.nekoui.impl.IModProvider;

import java.util.List;
import java.util.stream.Collectors;

public class ForgeModProvider implements IModProvider {
    @Override
    public List<String> getModNames() {
        return ModList.get().getMods().stream()
                .map(mod -> ((ModInfo) mod).getDisplayName())
                .collect(Collectors.toList());
    }
}

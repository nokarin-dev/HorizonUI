/**
 * Copyright © 2026 nokarin. All Rights Reserved.
 * <p>
 * HorizonUI Source Available License. The terms are in the LICENSE file.
 * You may read this file and submit a contribution to the official repository.
 * You may not redistribute, rebrand, or publish a copy of this code.
 */
package org.nokarin.horizonui.update;

import java.io.File;
import java.io.IOException;

import org.nokarin.horizonui.utils.JavaRuntime;

public class UpdateLauncher {
    public static void launch(
            File updaterJar,
            String currentVersion,
            String mcVersion,
            String loader,
            String versionState,
            String instancePath
    ) throws IOException {
        new ProcessBuilder(
                JavaRuntime.binary(),
                "-jar",
                updaterJar.getAbsolutePath(),
                currentVersion,
                mcVersion,
                loader,
                versionState,
                instancePath
        ).directory(updaterJar.getParentFile()).inheritIO().start();
    }
}

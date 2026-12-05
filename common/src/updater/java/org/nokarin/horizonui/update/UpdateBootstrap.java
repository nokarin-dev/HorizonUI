/**
 * Copyright © 2026 nokarin. All Rights Reserved.
 * <p>
 * HorizonUI Source Available License. The terms are in the LICENSE file.
 * You may read this file and submit a contribution to the official repository.
 * You may not redistribute, rebrand, or publish a copy of this code.
 */
package org.nokarin.horizonui.update;

import java.io.File;

public final class UpdateBootstrap {
    private static final UpdateService SERVICE = new UpdateService();

    private UpdateBootstrap() {}

    public static void checkAsync(String currentVersion, String mcVersion, File instancePath) {
        SERVICE.checkAsync(currentVersion, mcVersion, instancePath);
    }
}

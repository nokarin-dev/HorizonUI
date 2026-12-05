/**
 * Copyright © 2026 nokarin. All Rights Reserved.
 * <p>
 * HorizonUI Source Available License. The terms are in the LICENSE file.
 * You may read this file and submit a contribution to the official repository.
 * You may not redistribute, rebrand, or publish a copy of this code.
 */
package org.nokarin.horizonui;

import org.nokarin.horizonui.core.Constants;
import org.nokarin.horizonui.updater.ModVersionChecker;

public final class LegacyUpdateBootstrap {
    private static final ModVersionChecker UPDATER = new ModVersionChecker(
            Constants.MOD_ID,
            LegacyUpdateConstants.UPDATE_JSON,
            Constants.VERSION_ID,
            Constants.VERSION_TYPE,
            Constants.MCVersion
    );

    private LegacyUpdateBootstrap() {}

    public static void checkForUpdates() {
        UPDATER.checkForUpdates(() -> Constants.UPDATE_LOG.info("Update check completed."));
    }
}

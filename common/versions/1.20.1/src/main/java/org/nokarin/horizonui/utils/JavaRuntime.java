/**
 * Copyright © 2026 nokarin. All Rights Reserved.
 * <p>
 * HorizonUI Source Available License. The terms are in the LICENSE file.
 * You may read this file and submit a contribution to the official repository.
 * You may not redistribute, rebrand, or publish a copy of this code.
 */
package org.nokarin.horizonui.utils;

import java.io.File;

public final class JavaRuntime {
    private JavaRuntime() {}

    public static String binary() {
        String home = System.getProperty("java.home");
        if (home != null) {
            File candidate = new File(home, "bin/java");
            if (candidate.isFile()) {
                return candidate.getAbsolutePath();
            }
        }
        return "java";
    }
}

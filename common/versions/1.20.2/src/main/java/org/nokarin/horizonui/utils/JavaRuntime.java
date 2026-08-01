/**
 * All Rights Reserved
 * <p>
 * Copyright © 2026 by nokarin. All Rights Reserved.
 */
package org.nokarin.horizonui.utils;

import java.io.File;

/** Resolves the JVM binary (works in Flatpak/sandboxed launchers without java on PATH). */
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

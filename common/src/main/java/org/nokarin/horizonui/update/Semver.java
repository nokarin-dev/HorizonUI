/**
 * Copyright © 2026 nokarin. All Rights Reserved.
 * <p>
 * HorizonUI Source Available License. The terms are in the LICENSE file.
 * You may read this file and submit a contribution to the official repository.
 * You may not redistribute, rebrand, or publish a copy of this code.
 */
package org.nokarin.horizonui.update;

public final class Semver implements Comparable<Semver> {
    private final int major;
    private final int minor;
    private final int patch;
    private final String preRelease;

    public Semver(String version) {
        String[] mainAndPre = version.split("-", 2);
        String[] nums = mainAndPre[0].split("\\.");

        this.major = parse(nums, 0);
        this.minor = parse(nums, 1);
        this.patch = parse(nums, 2);
        this.preRelease = mainAndPre.length > 1 ? mainAndPre[1] : null;
    }

    private int parse(String[] arr, int index) {
        return arr.length > index ? Integer.parseInt(arr[index]) : 0;
    }

    @Override
    public int compareTo(Semver other) {
        if (major != other.major) return Integer.compare(major, other.major);
        if (minor != other.minor) return Integer.compare(minor, other.minor);
        if (patch != other.patch) return Integer.compare(patch, other.patch);

        if (preRelease == null && other.preRelease != null) return 1;
        if (preRelease != null && other.preRelease == null) return -1;
        if (preRelease == null) return 0;

        return preRelease.compareTo(other.preRelease);
    }
}

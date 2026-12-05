/**
 * Copyright © 2026 nokarin. All Rights Reserved.
 * <p>
 * HorizonUI Source Available License. The terms are in the LICENSE file.
 * You may read this file and submit a contribution to the official repository.
 * You may not redistribute, rebrand, or publish a copy of this code.
 */
package org.nokarin.horizonui.updater;

import java.util.Comparator;

public class VersionComparator implements Comparator<String> {
	@Override
	public int compare(String v1, String v2) {
		v1 = normalizeVersion(v1);
		v2 = normalizeVersion(v2);

		String[] v1Parts = v1.split("-");
		String[] v2Parts = v2.split("-");

		int coreCompare = compareVersionNumbers(v1Parts[0], v2Parts[0]);
		if (coreCompare != 0) return coreCompare;

		String suffix1 = v1Parts.length > 1 ? v1Parts[1] : "";
		String suffix2 = v2Parts.length > 1 ? v2Parts[1] : "";

		return compareSuffixes(suffix1, suffix2);
	}

	private String normalizeVersion(String version) {
		// Drop a leading v and anything after +
		version = version.trim().toLowerCase();

		if (version.startsWith("v")) {
			version = version.substring(1);
		}

		int plusIndex = version.indexOf('+');
		if (plusIndex != -1) {
			version = version.substring(0, plusIndex);
		}

		return version;
	}

	private int compareVersionNumbers(String v1, String v2) {
		String[] parts1 = v1.split("\\.");
		String[] parts2 = v2.split("\\.");

		int length = Math.max(parts1.length, parts2.length);
		for (int i = 0; i < length; i++) {
			int num1 = i < parts1.length ? parseIntSafe(parts1[i]) : 0;
			int num2 = i < parts2.length ? parseIntSafe(parts2[i]) : 0;
			if (num1 != num2) return Integer.compare(num1, num2);
		}
		return 0;
	}

	private int compareSuffixes(String s1, String s2) {
		int rank1 = getSuffixRank(s1);
		int rank2 = getSuffixRank(s2);
		return Integer.compare(rank1, rank2);
	}

	private int getSuffixRank(String suffix) {
		return switch (suffix) {
			case "alpha" -> 1;
			case "beta" -> 2;
			case "rc", "release-candidate" -> 3;
			case "release" -> 4;
			case "" -> 5; // Full or stable version
			default -> 6; // Unknown suffix (treated as higher than stable)
		};
	}

	private int parseIntSafe(String str) {
		try {
			return Integer.parseInt(str);
		} catch (NumberFormatException e) {
			return 0;
		}
	}
}

/**
 * Copyright © 2026 nokarin. All Rights Reserved.
 * <p>
 * HorizonUI Source Available License. The terms are in the LICENSE file.
 * You may read this file and submit a contribution to the official repository.
 * You may not redistribute, rebrand, or publish a copy of this code.
 */
package org.nokarin.horizonui.utils;

import java.util.Map;
import java.util.Set;
import java.util.function.BiPredicate;

public class MappingUtils {
	private static Map<String, String> classMap = null;
	private static String filePath = "/mappings.srg";

	public static boolean areMappingsLoaded() {
		return classMap != null;
	}

	public static void setFilePath(String filePath) {
		MappingUtils.filePath = filePath;
	}

	public static Set<String> getUnmappedClassesMatching(String start, BiPredicate<String, String> matchCondition) {
		final Set<String> matches = StringUtils.newHashSet();
		if (areMappingsLoaded()) {
			for (Map.Entry<String, String> entry : classMap.entrySet()) {
				if (matchCondition.test(entry.getValue(), start)) {
					matches.add(entry.getKey());
				}
			}
		}
		return matches;
	}

	public static Set<String> getUnmappedClassesMatching(String start, boolean exact) {
		return getUnmappedClassesMatching(start, exact ? String::equals : String::startsWith);
	}

	public static Set<String> getUnmappedClassesMatching(String start) {
		return getUnmappedClassesMatching(start, false);
	}
}

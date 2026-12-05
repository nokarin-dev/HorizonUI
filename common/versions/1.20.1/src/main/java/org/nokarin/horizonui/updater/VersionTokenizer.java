/**
 * Copyright © 2026 nokarin. All Rights Reserved.
 * <p>
 * HorizonUI Source Available License. The terms are in the LICENSE file.
 * You may read this file and submit a contribution to the official repository.
 * You may not redistribute, rebrand, or publish a copy of this code.
 */
package org.nokarin.horizonui.updater;

public class VersionTokenizer {
	private final String versionString;
	private final int length;
	private int position;
	private int number;
	private String suffix;

	public VersionTokenizer(String versionString) {
		if (versionString == null)
			throw new IllegalArgumentException("versionString is null");

		this.versionString = versionString;
		length = versionString.length();
	}

	public int getNumber() {
		return number;
	}

	public String getSuffix() {
		return suffix;
	}

	public boolean next() {
		number = 0;
		suffix = "";
		boolean hasValue = false;

		if (position >= length)
			return false;

		hasValue = true;

		while (position < length) {
			char c = versionString.charAt(position);
			if (c < '0' || c > '9') break;
			number = number * 10 + (c - '0');
			position++;
		}

		int suffixStart = position;

		while (position < length) {
			char c = versionString.charAt(position);
			if (c == '.') break;
			position++;
		}

		suffix = versionString.substring(suffixStart, position);

		if (position < length) position++;

		return true;
	}
}

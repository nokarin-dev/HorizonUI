/**
 * Copyright © 2026 nokarin. All Rights Reserved.
 * <p>
 * HorizonUI Source Available License. The terms are in the LICENSE file.
 * You may read this file and submit a contribution to the official repository.
 * You may not redistribute, rebrand, or publish a copy of this code.
 */
package org.nokarin.horizonui.utils;

public class MathUtils {
	public static boolean isWithinValue(final double value, double min, double max, final boolean contains_min, final boolean contains_max, final boolean check_sanity) {
		if (check_sanity) {
			if (min > max) {
				final double temp = min;
				min = max;
				max = temp;
			}
		}
		if (contains_min && contains_max) {
			return value >= min && value <= max;
		} else if (contains_min) {
			return value >= min && value < max;
		} else if (contains_max) {
			return value > min && value <= max;
		} else {
			return value > min && value < max;
		}
	}

	public static boolean isWithinValue(final double value, double min, double max, final boolean contains_min, final boolean contains_max) {
		return isWithinValue(value, min, max, contains_min, contains_max, true);
	}

	public static boolean isWithinValue(final double value, double min, double max) {
		return isWithinValue(value, min, max, false, false);
	}

	public static double roundDouble(final double value, final int places) {
		if (places < 0) {
			return value;
		}

		final double x = Math.pow(10, places);
		return Math.round(value * x) / x;
	}

	public static int clamp(final int num, final int min, final int max) {
		return Math.min(Math.max(num, min), max);
	}

	public static long clamp(final long num, final long min, final long max) {
		return Math.min(Math.max(num, min), max);
	}

	public static float clamp(final float num, final float min, final float max) {
		return Math.min(Math.max(num, min), max);
	}

	public static double clamp(final double num, final double min, final double max) {
		return Math.min(Math.max(num, min), max);
	}

	public static float lerp(final float percentage, final float min, final float max) {
		return min + percentage * (max - min);
	}

	public static double lerp(final double percentage, final double min, final double max) {
		return min + percentage * (max - min);
	}

	public static float normalizeValue(final float num, final float valueStep, final float min, final float max) {
		return clamp((snapToStepClamp(num, valueStep, min, max) - min) / (max - min), 0.0F, 1.0F);
	}

	public static float denormalizeValue(final float num, final float valueStep, final float min, final float max) {
		return snapToStepClamp(
				min + (max - min) * clamp(num, 0.0F, 1.0F),
				valueStep, min, max
		);
	}

	public static float snapToStepClamp(final float num, final float valueStep, final float min, final float max) {
		float value = snapToStep(num, valueStep);
		return clamp(value, min, max);
	}

	public static float snapToStep(final float num, final float valueStep) {
		float value = num;
		if (valueStep > 0.0F) {
			value = valueStep * (float) Math.round(value / valueStep);
		}

		return value;
	}
}

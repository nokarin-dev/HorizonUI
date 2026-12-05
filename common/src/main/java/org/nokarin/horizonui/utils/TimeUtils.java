/**
 * Copyright © 2026 nokarin. All Rights Reserved.
 * <p>
 * HorizonUI Source Available License. The terms are in the LICENSE file.
 * You may read this file and submit a contribution to the official repository.
 * You may not redistribute, rebrand, or publish a copy of this code.
 */
package org.nokarin.horizonui.utils;

import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.temporal.Temporal;
import java.time.temporal.TemporalAccessor;
import java.time.temporal.TemporalQuery;
import java.util.concurrent.TimeUnit;

public class TimeUtils {
	public static final String DEFAULT_ZONE = "UTC";

	public static TimeUnit getTimeUnitFrom(final String name) {
		return TimeUnit.valueOf(name.toUpperCase());
	}

	public static DateTimeFormatter getFormatter(final String pattern, final String timeZone) {
		return DateTimeFormatter.ofPattern(pattern).withZone(ZoneId.of(timeZone));
	}

	public static <T> T toInstance(final String dateString, final String pattern, final String timeZone, final TemporalQuery<T> query) {
		return getFormatter(pattern, timeZone).parse(dateString, query);
	}

	public static Instant toInstant(final String dateString, final String pattern, final String timeZone) {
		return toInstance(dateString, pattern, timeZone, Instant::from);
	}

	public static String toString(final TemporalAccessor date, final String pattern, final String timeZone) {
		if (date == null) return "";
		return getFormatter(pattern, timeZone).format(date);
	}

	public static String toString(final TemporalAccessor date, final String timeZone) {
		return toString(date, timeZone, DEFAULT_ZONE);
	}

	public static Instant getCurrentTime() {
		return Instant.now();
	}

	public static Duration getDuration(final Temporal start, final Temporal end) {
		return Duration.between(start, end);
	}

	public static String epochSecondToString(final long epochSecond, final String pattern, final String timeZone) {
		return toString(fromEpochSecond(epochSecond), pattern, timeZone);
	}

	public static String epochSecondToString(final long epochSecond, final String pattern) {
		return epochSecondToString(epochSecond, pattern, DEFAULT_ZONE);
	}

	public static long stringToEpochSecond(final String dateString, final String pattern, final String timeZone) {
		return toEpochSecond(toInstant(dateString, pattern, timeZone));
	}

	public static String epochMilliToString(final long epochMilli, final String pattern, final String timeZone) {
		return toString(fromEpochMilli(epochMilli), pattern, timeZone);
	}

	public static long stringToEpochMilli(final String dateString, final String pattern, final String timeZone) {
		return toEpochMilli(toInstant(dateString, pattern, timeZone));
	}

	public static long getElapsedNanos() {
		return System.nanoTime();
	}

	public static long getElapsedMillis() {
		return getElapsedNanos() / 1000000L;
	}

	public static long getElapsedSeconds() {
		return getElapsedMillis() / 1000L;
	}

	public static Instant fromEpochSecond(final long epochSecond) {
		return Instant.ofEpochSecond(epochSecond);
	}

	public static Instant fromEpochMilli(final long epochMilli) {
		return Instant.ofEpochMilli(epochMilli);
	}

	public static long toEpochSecond(final Instant data) {
		return data != null ? data.getEpochSecond() : 0L;
	}

	public static long toEpochMilli(final Instant data) {
		return data != null ? data.toEpochMilli() : 0L;
	}

	public static long toEpochMilli() {
		return toEpochMilli(getCurrentTime());
	}

	public static String convertTime(final String dateString, final String fromFormat, final String fromTimeZone, final String toFormat, final String toTimeZone) {
		return toString(toInstant(dateString, fromFormat, fromTimeZone), toFormat, toTimeZone);
	}

	public static String convertFormat(final String dateString, final String fromFormat, final String toFormat) {
		return convertTime(dateString, fromFormat, DEFAULT_ZONE, toFormat, DEFAULT_ZONE);
	}

	public static String convertZone(final String dateString, final String fromFormat, final String fromTimeZone, final String toTimeZone) {
		return convertTime(dateString, fromFormat, fromTimeZone, fromFormat, toTimeZone);
	}
}

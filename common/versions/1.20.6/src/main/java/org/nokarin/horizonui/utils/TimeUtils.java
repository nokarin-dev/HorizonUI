/**
 * All Rights Reserved
 * <p>
 * Copyright © 2025 by nokarin. All Rights Reserved.
 * <p>
 * TERMS AND CONDITIONS FOR USE, REPRODUCTION, AND DISTRIBUTION
 * <p>
 * 1. Definitions:
 *    - "Author" refers to nokarin.
 *    - "Project" refers to the HorizonUI project, including all associated source code, assets, and documentation.
 *    - "You" or "Your" refers to any individual or legal entity exercising permissions granted by this license.
 *    - "Background Assets" refers to visual background files (static or animated) used by the Project, whether bundled or provided separately via external resource packs.
 * <p>
 * 2. Grant of License:
 *    The Author grants You a personal, non-transferable, non-exclusive, revocable, limited license to use the Project strictly in accordance with the terms of this Agreement. You may use the Project for personal, non-commercial purposes only.
 * <p>
 * 3. Restrictions:
 *    You are explicitly restricted from all of the following:
 *    a. Selling, leasing, renting, licensing, sublicensing, distributing, or otherwise commercializing the Project or any derivative works thereof;
 *    b. Modifying, merging, adapting, translating, making derivative works of, or reverse engineering the Project, excluding Background Assets;
 *    c. Removing, altering, or obscuring any proprietary notices (including copyright or trademark notices) of the Author;
 *    d. Using the Project in any manner that could damage, disable, overburden, or impair the Project or interfere with any other party's use and enjoyment of the Project;
 *    e. Storing, archiving, or keeping copies of the Project, in part or in whole, beyond personal, non-commercial use as outlined above;
 *    f. Re-publishing, uploading, or making the Project available to the public in any form without following the Attribution and Sharing Guidelines (see Section 13).
 * <p>
 * 4. Non-Commercial Use:
 *    The Project is provided for non-commercial use only. You are not allowed to use the Project, or any part thereof, for any commercial purpose or for any financial gain, except as permitted in Section 13.
 * <p>
 * 5. No Affiliation Disclaimer:
 *    The Project is an independent creation and is not affiliated with, endorsed by, or associated with any third-party game, company, or brand. Any external assets (including custom backgrounds) created or used by users are the sole responsibility of their respective creators.
 * <p>
 * 6. Ownership:
 *    The Author retains all rights, title, and interest in and to the Project, including all intellectual property rights therein. This Agreement does not convey to You any rights of ownership in or related to the Project, but only a limited right of use as expressly set forth herein.
 * <p>
 * 7. Termination:
 *    This License remains in effect as long as You follow all terms stated herein. If You violate any part of this License — including but not limited to modifying or redistributing the Project without permission — Your right to use the Project will be considered terminated. You must then immediately stop using the Project and delete all copies in your possession. Continued use or public distribution of the Project after your rights have been terminated will be considered a violation of copyright law and may result in reporting or legal action. The Author reserves the right to take appropriate action if the License is violated.
 * <p>
 * 8. Disclaimer of Warranties:
 *    The Project is provided "AS IS" and "AS AVAILABLE" without warranty of any kind, either express or implied, including but not limited to the implied warranties of merchantability, fitness for a particular purpose, or non-infringement. The Author does not warrant that the Project will meet Your requirements, operate without interruption, or be free of errors.
 * <p>
 * 9. Limitation of Liability:
 *    In no event shall the Author be liable for any damages whatsoever (including, without limitation, direct, indirect, incidental, consequential, special, or exemplary damages, or damages for loss of profits, revenue, data, or use) arising out of or in connection with the Project or this Agreement, whether in an action of contract, tort (including negligence), strict liability, or otherwise, even if advised of the possibility of such damages.
 * <p>
 * 10. Governing Law:
 *    This Agreement shall be governed by and construed in accordance with the laws of Indonesia, without regard to its conflict of laws principles. Any legal action or proceeding arising under this Agreement will be brought exclusively in the federal or state courts located in Indonesia.
 * <p>
 * 11. Entire Agreement:
 *    This Agreement constitutes the entire agreement between You and the Author regarding the use of the Project and supersedes all prior and contemporaneous written or oral agreements between You and the Author.
 * <p>
 * 12. Changes to this Agreement:
 *    The Author reserves the right, at its sole discretion, to modify or replace this Agreement at any time. If a revision is material, the Author will provide at least 30 days' notice prior to any new terms taking effect. What constitutes a material change will be determined at the Author’s sole discretion.
 * <p>
 * 13. Attribution and Sharing Guidelines:
 *    a. You are allowed to use and display the Project (including in screenshots, videos, and livestreams) for content creation purposes such as YouTube videos, Twitch streams, or similar, as long as the content is not monetizing the Project directly (e.g., charging access to the mod or using the mod as the main revenue driver).
 *    b. Sharing the Project is permitted only if You share the original and official links to the Project (such as the official GitHub, Modrinth, CurseForge, or the official HorizonUI website).
 *    c. You are not allowed to share the Project using monetized links (such as ad shorteners or paid download mirrors).
 *    d. Any re-upload or redistribution must include clear attribution to the Author and must not misrepresent the source or author of the Project.
 * <p>
 * By using the Project, You acknowledge that You have read this Agreement, understand it, and agree to be bound by its terms and conditions.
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

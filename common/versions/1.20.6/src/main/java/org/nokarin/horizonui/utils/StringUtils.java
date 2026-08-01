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

import org.nokarin.horizonui.impl.Pair;

import net.lenni0451.reflect.stream.RStream;
import net.lenni0451.reflect.stream.field.FieldStream;
import net.lenni0451.reflect.stream.field.FieldWrapper;
import net.lenni0451.reflect.stream.method.MethodStream;
import net.lenni0451.reflect.stream.method.MethodWrapper;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.lang.reflect.Array;
import java.nio.charset.Charset;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.function.Predicate;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

public class StringUtils {
	public static final char COLOR_CHAR = '§';
	public static final Charset DEFAULT_CHARSET = Charset.defaultCharset();
	public static final Pattern NEW_LINE_PATTERN = Pattern.compile("(\\r\\n|\\r|\\n|\\\\n)");
	public static final Pattern STRIP_ALL_FORMATTING_PATTERN = Pattern.compile("(?i)" + COLOR_CHAR + "[0-9A-FK-OR]");
	public static final Pattern STRIP_COLOR_PATTERN = Pattern.compile("(?i)" + COLOR_CHAR + "[0-9A-F]");
	public static final Pattern STRIP_FORMATTING_PATTERN = Pattern.compile("(?i)" + COLOR_CHAR + "[K-O]");
	public static final String TAB_SPACE = "    ";
	public static final Predicate<String> NULL_OR_EMPTY = StringUtils::isNullOrEmpty;
	private static final Pattern COLOR_PATTERN = Pattern.compile("^(?:0x([\\dA-Fa-f]{1,8})|#?([\\dA-Fa-f]{6}([\\dA-Fa-f]{2})?))$");
	private static final Pattern CURLY_BRACES_PATTERN = Pattern.compile("[{}]");
	private static final Map<Class<?>, RStream> CLASS_R_STREAM_MAP = newHashMap();
	private static final Pattern NON_ALPHANUMERIC_PATTERN = Pattern.compile("[^a-zA-Z0-9_-]");
	private static final Pattern TRIMMED_UUID_PATTERN = Pattern.compile("(\\w{8})(\\w{4})(\\w{4})(\\w{4})(\\w{12})");
	private static final Pattern FULL_UUID_PATTERN = Pattern.compile("(\\w{8})-(\\w{4})-(\\w{4})-(\\w{4})-(\\w{12})");
	private static final Map<RStream, FieldStream> FIELD_R_STREAM_MAP = newHashMap();
	private static final Pattern BRACKET_PATTERN = Pattern.compile("\\([^0-9]*\\d+[^0-9]*\\)");
	private static final Map<RStream, MethodStream> METHOD_R_STREAM_MAP = newHashMap();
	private static final Pattern WHITESPACE_PATTERN = Pattern.compile("\\s+");

	public static boolean isNullOrEmpty(String entry, final boolean allowWhitespace) {
		if (entry != null) {
			entry = allowWhitespace ? entry : entry.trim();
		}
		return entry == null || entry.isEmpty() || entry.equalsIgnoreCase("null");
	}

	public static boolean isNullOrEmpty(final String entry) {
		return isNullOrEmpty(entry, false);
	}

	public static Pair<Boolean, Boolean> getValidBoolean(final String entry) {
		final Pair<Boolean, Boolean> finalSet = new Pair<>();

		if (!isNullOrEmpty(entry)) {
			try {
				finalSet.setSecond(Boolean.parseBoolean(entry));
				finalSet.setFirst(true);
			} catch (Exception ex) {
				finalSet.setFirst(false);
			}
		} else {
			finalSet.setFirst(false);
		}

		return finalSet;
	}

	public static String getStackTrace(final Throwable ex) {
		if (ex == null) {
			return "";
		}
		final StringWriter sw = new StringWriter();
		final PrintWriter pw = new PrintWriter(sw);
		ex.printStackTrace(pw);
		return sw.toString();
	}

	public static String replaceMatches(final Pattern pattern, final String input, final String replacement) {
		return isNullOrEmpty(input) ? input : pattern.matcher(input).replaceAll(replacement);
	}

	@SafeVarargs
	public static <T> List<T> newArrayList(final T... elements) {
		final List<T> data = newArrayList();
		Collections.addAll(data, elements);
		return data;
	}

	public static <T> List<T> newArrayList() {
		return new ArrayList<>();
	}

	public static <T> List<T> newArrayList(final Iterator<T> iterator) {
		final List<T> list = newArrayList();
		while (iterator.hasNext()) {
			list.add(iterator.next());
		}
		return list;
	}

	public static <T> List<T> newArrayList(final Iterable<T> iterable) {
		return newArrayList(iterable.iterator());
	}

	public static <T> LinkedList<T> newLinkedList() {
		return new LinkedList<>();
	}

	public static <K, V> Map<K, V> newConcurrentHashMap() {
		return new ConcurrentHashMap<>();
	}

	public static <K, V> Map<K, V> newConcurrentHashMap(final Map<? extends K, ? extends V> map) {
		return new ConcurrentHashMap<>(map);
	}

	public static <K extends Comparable<? super K>, V> ConcurrentSkipListMap<K, V> newConcurrentMap() {
		return new ConcurrentSkipListMap<>();
	}

	public static <K, V> ConcurrentSkipListMap<K, V> newConcurrentMap(final Comparator<? super K> comparator) {
		return new ConcurrentSkipListMap<>(comparator);
	}

	public static <K extends Comparable<? super K>, V> ConcurrentSkipListMap<K, V> newConcurrentMap(final Map<? extends K, ? extends V> map) {
		return new ConcurrentSkipListMap<>(map);
	}

	public static <K extends Comparable<? super K>, V> TreeMap<K, V> newTreeMap() {
		return new TreeMap<>();
	}

	public static <K, V> TreeMap<K, V> newTreeMap(final Comparator<? super K> comparator) {
		return new TreeMap<>(comparator);
	}

	public static <K extends Comparable<? super K>, V> TreeMap<K, V> newTreeMap(final Map<? extends K, ? extends V> map) {
		return new TreeMap<>(map);
	}

	public static <T> boolean elementExists(final T[] data, final int index) {
		return elementExists(Arrays.asList(data), index);
	}

	public static <T> boolean elementExists(final List<T> data, final int index) {
		boolean result;
		try {
			result = data.size() >= index && data.get(index) != null;
		} catch (Exception ex) {
			result = false;
		}
		return result;
	}

	public static String stripColors(final String input) {
		return stripMatches(STRIP_COLOR_PATTERN, input);
	}

	public static List<String> splitTextByNewLine(final String original, final boolean allowWhitespace) {
		if (!isNullOrEmpty(original, allowWhitespace)) {
			return newArrayList(NEW_LINE_PATTERN.split(original));
		} else {
			return newArrayList();
		}
	}

	public static <T> List<T> addEntriesNotPresent(final List<T> original, List<T> newList) {
		for (T entry : newList) {
			if (!original.contains(entry)) {
				original.add(entry);
			}
		}
		return original;
	}

	public static String capitalizeWord(final String str, final int timesToCheck) {
		final StringBuilder s = new StringBuilder();
		char charIndex = ' ';
		int timesLeft = timesToCheck;
		for (int index = 0; index < str.length(); index++) {
			if (charIndex == ' ' && str.charAt(index) != ' ' && (timesLeft > 0 || timesLeft == -1)) {
				s.append(Character.toUpperCase(str.charAt(index)));
				if (timesLeft > 0) {
					timesLeft--;
				}
			} else {
				s.append(str.charAt(index));
			}

			charIndex = str.charAt(index);
		}
		return s.toString().trim();
	}

	public static String capitalizeWord(final String str) {
		return capitalizeWord(str, -1);
	}

	public static Optional<MethodWrapper> getValidMethod(final Class<?> classToAccess, final Class<?>[] parameterTypes, final String... methodNames) {
		if (classToAccess == null || methodNames == null || methodNames.length == 0) return Optional.empty();
		return getMethods(classToAccess).copy()
				.filter(methodNames).filter(parameterTypes)
				.jstream()
				.findFirst();
	}

	public static Object executeMethod(final Class<?> classToAccess, final Object instance, final Class<?>[] parameterTypes, final Object[] parameters, final String... methodNames) {
		return getValidMethod(classToAccess, parameterTypes, methodNames)
				.map(methodWrapper -> methodWrapper.invokeInstance(instance, parameters))
				.orElse(null);
	}

	@SafeVarargs
	public static <T> Set<T> newHashSet(final T... elements) {
		final Set<T> data = newHashSet();
		Collections.addAll(data, elements);
		return data;
	}

	public static <T> Set<T> newHashSet() {
		return new HashSet<>();
	}

	public static <T> Set<T> newHashSet(final Iterator<T> iterator) {
		final Set<T> set = newHashSet();
		while (iterator.hasNext()) {
			set.add(iterator.next());
		}
		return set;
	}

	public static Pair<Boolean, Integer> getValidInteger(final Object entry) {
		return entry != null ? getValidInteger(entry.toString()) : new Pair<>(false, 0);
	}

	public static Pair<Boolean, Long> getValidLong(final Object entry) {
		return entry != null ? getValidLong(entry.toString()) : new Pair<>(false, 0L);
	}

	public static Pair<Boolean, Long> getValidLong(final String entry) {
		final Pair<Boolean, Long> finalSet = new Pair<>();

		if (!isNullOrEmpty(entry)) {
			try {
				finalSet.setSecond(Long.parseLong(entry));
				finalSet.setFirst(true);
			} catch (Exception ex) {
				finalSet.setFirst(false);
			}
		} else {
			finalSet.setFirst(false);
		}

		return finalSet;
	}

	public static Pair<Boolean, Integer> getValidInteger(final String entry) {
		final Pair<Boolean, Integer> finalSet = new Pair<>();

		if (!isNullOrEmpty(entry)) {
			try {
				finalSet.setSecond(Integer.parseInt(entry));
				finalSet.setFirst(true);
			} catch (Exception ex) {
				finalSet.setFirst(false);
			}
		} else {
			finalSet.setFirst(false);
		}

		return finalSet;
	}

	public static byte[] getBytes(final String original, final String encoding) {
		try {
			if (!isNullOrEmpty(encoding)) {
				return original.getBytes(encoding);
			} else {
				return getBytes(original, DEFAULT_CHARSET.name());
			}
		} catch (Exception ex) {
			return getBytes(original, DEFAULT_CHARSET.name());
		}
	}

	public static byte[] getBytes(final String original) {
		return getBytes(original, null);
	}

	public static <T> Set<T> newHashSet(final Iterable<T> iterable) {
		return newHashSet(iterable.iterator());
	}

	public static <T> List<T> addEntriesNotPresent(final List<T> original, final Predicate<? super T> filter, List<T> newList) {
		newList = newList.stream().filter(filter).collect(Collectors.toList());
		return addEntriesNotPresent(original, newList);
	}

	public static <T> List<T> addEntriesNotPresent(final List<T> original, Set<T> newList) {
		return addEntriesNotPresent(original, newArrayList(newList));
	}

	public static <T> List<T> addEntriesNotPresent(final List<T> original, final Predicate<? super T> filter, Set<T> newList) {
		newList = newList.stream().filter(filter).collect(Collectors.toSet());
		return addEntriesNotPresent(original, newList);
	}

	public static <T> List<T> addEntriesNotPresent(List<T> original, T[] newList) {
		return addEntriesNotPresent(original, Arrays.asList(newList));
	}

	public static <K, V> Map<K, V> newHashMap() {
		return new HashMap<>();
	}

	public static <K, V> Map<K, V> newHashMap(final Map<? extends K, ? extends V> map) {
		return new HashMap<>(map);
	}

	public static List<String> splitTextByNewLine(final String original) {
		return splitTextByNewLine(original, false);
	}

	public static String stripMatches(final Pattern pattern, final String input) {
		return replaceMatches(pattern, input, "");
	}

	public static String stripFormatting(final String input) {
		return stripMatches(STRIP_FORMATTING_PATTERN, input);
	}

	public static String stripAllFormatting(final String input) {
		return stripMatches(STRIP_ALL_FORMATTING_PATTERN, input);

	}

	public static String normalizeWhitespace(final String input) {
		return replaceMatches(WHITESPACE_PATTERN, input, " ");
	}

	@SuppressWarnings("StringOperationCanBeSimplified")
	public static String convertString(final String original, final String encoding, final boolean decode) {
		try {
			if (decode) {
				return new String(getBytes(original), encoding);
			} else {
				final byte[] bytes = getBytes(original, encoding);
				return new String(bytes, 0, bytes.length, DEFAULT_CHARSET);
			}
		} catch (Exception ex) {
			return original;
		}
	}

	public static Object[] getDynamicArray(final Object original) {
		if (!(original instanceof Object[])) {
			try {
				final int len = Array.getLength(original);
				final Object[] objects = new Object[len];
				for (int i = 0; i < len; i++)
					objects[i] = Array.get(original, i);
				return objects;
			} catch (Throwable ex) {
				return null;
			}
		} else {
			return (Object[]) original;
		}
	}

	public static String minifyString(final String source, final int length) {
		if (!isNullOrEmpty(source)) {
			return MathUtils.isWithinValue(length, 0, source.length(), true, true) ? source.substring(0, length) : source;
		} else {
			return "";
		}
	}

	public static String formatIdentifier(final String originalId, final boolean formatToId) {
		return formatIdentifier(originalId, formatToId, false);
	}

	public static String formatIdentifier(final String originalId, final boolean formatToId, final boolean avoid) {
		if (isNullOrEmpty(originalId)) {
			return originalId;
		}

		String formattedKey = originalId;

		if (formattedKey.equals("WorldProvider")) {
			formattedKey = "overworld";
		} else {
			formattedKey = formattedKey.replace("WorldProvider", "")
					.replace("BiomeGen", "")
					.replace("MobSpawner", "");
			formattedKey = normalizeWhitespace(formattedKey);
			formattedKey = stripMatches(CURLY_BRACES_PATTERN, formattedKey);

			if (formattedKey.contains(":")) {
				formattedKey = formattedKey.split(":", 2)[1];
			}
		}

		formattedKey = switch (formattedKey.toLowerCase()) {
			case "surface" -> "overworld";
			case "hell", "nether" -> "the_nether";
			case "end", "sky" -> "the_end";
			default -> formattedKey;
		};

		return formatToId ? formatAsIcon(formattedKey, "_") : formatWord(formattedKey, avoid);
	}

	public static String formatToCamel(final String original) {
		if (isNullOrEmpty(original)) {
			return original;
		} else {
			final String[] words = original.split("[\\W_]+");
			final StringBuilder builder = new StringBuilder();
			for (int i = 0; i < words.length; i++) {
				String word = words[i];
				if (i == 0) {
					word = word.isEmpty() ? word : word.toLowerCase();
				} else {
					word = word.isEmpty() ? word : Character.toUpperCase(word.charAt(0)) + word.substring(1).toLowerCase();
				}
				builder.append(word);
			}
			return builder.toString();
		}
	}

	public static String formatAddress(final String input, final boolean returnPort) {
		if (!isNullOrEmpty(input)) {
			final String[] formatted = input.split(":", 2);
			return !returnPort ? (elementExists(formatted, 0) ? formatted[0].trim() : "127.0.0.1") : (elementExists(formatted, 1) ? formatted[1].trim() : "25565");
		} else {
			return !returnPort ? "127.0.0.1" : "25565";
		}
	}

	public static RStream getClassStream(final Class<?> classToAccess) {
		if (!CLASS_R_STREAM_MAP.containsKey(classToAccess)) {
			CLASS_R_STREAM_MAP.put(classToAccess, RStream.of(classToAccess));
		}
		return CLASS_R_STREAM_MAP.get(classToAccess);
	}

	public static FieldStream getFields(final Class<?> classToAccess) {
		final RStream stream = getClassStream(classToAccess);
		if (!FIELD_R_STREAM_MAP.containsKey(stream)) {
			FIELD_R_STREAM_MAP.put(stream, stream.fields());
		}
		return FIELD_R_STREAM_MAP.get(stream);
	}

	public static String getFieldList(final Class<?> classToAccess) {
		final StringBuilder sb = new StringBuilder();
		if (classToAccess != null) {
			sb.append(classToAccess).append(": [\n");
			getFields(classToAccess).forEach(e ->
					sb.append(TAB_SPACE)
							.append(e.type())
							.append(" ")
							.append(e.name())
							.append("\n")
			);
			sb.append("]");
		}
		return sb.toString();
	}

	public static Optional<FieldWrapper> getValidField(final Class<?> classToAccess, final String... fieldNames) {
		if (classToAccess == null || fieldNames == null || fieldNames.length == 0) return Optional.empty();
		return getFields(classToAccess).copy()
				.filter(fieldNames)
				.jstream()
				.findFirst();
	}

	public static Object getField(final Class<?> classToAccess, final Object instance, final String... fieldNames) {
		return getValidField(classToAccess, fieldNames).map(f -> f.get(instance)).orElse(null);
	}

	public static void updateField(final Class<?> classToAccess, final Object instance, final Object value, final String... fieldNames) {
		getValidField(classToAccess, fieldNames).ifPresent(fieldWrapper -> fieldWrapper.set(instance, value));
	}

	public static MethodStream getMethods(final Class<?> classToAccess) {
		final RStream stream = getClassStream(classToAccess);
		if (!METHOD_R_STREAM_MAP.containsKey(stream)) {
			METHOD_R_STREAM_MAP.put(stream, stream.methods());
		}
		return METHOD_R_STREAM_MAP.get(stream);
	}

	public static String getMethodList(final Class<?> classToAccess) {
		final StringBuilder sb = new StringBuilder();
		if (classToAccess != null) {
			sb.append(classToAccess).append(": [\n");
			getMethods(classToAccess).forEach(e ->
					sb.append(TAB_SPACE)
							.append(e.returnType())
							.append(" ")
							.append(e.name())
							.append("(")
							.append(Arrays.stream(e.parameterTypes())
									.map(Class::toString)
									.collect(Collectors.joining(", "))
							)
							.append(")\n")
			);
			sb.append("]");
		}
		return sb.toString();
	}

	public static String formatWord(final String original) {
		return formatWord(original, false);
	}

	public static String formatWord(final String original, final boolean avoid) {
		return formatWord(original, avoid, false);
	}

	public static String formatWord(final String original, final boolean avoid, final boolean skipSymbolReplacement) {
		return formatWord(original, avoid, skipSymbolReplacement, -1);
	}

	public static String formatWord(final String original, final boolean avoid, final boolean skipSymbolReplacement, final int caseCheckTimes) {
		if (isNullOrEmpty(original) || avoid) {
			return original;
		}

		String formattedKey = original.trim();

		formattedKey = normalizeWhitespace(formattedKey);

		if (!skipSymbolReplacement) {
			formattedKey = formattedKey.replace("_", " ")
					.replace("-", " ");
			formattedKey = stripMatches(BRACKET_PATTERN, formattedKey);
			formattedKey = stripMatches(STRIP_ALL_FORMATTING_PATTERN, formattedKey);
		}

		return removeRepeatWords(capitalizeWord(formattedKey, caseCheckTimes)).trim();
	}

	public static String formatAsIcon(final String original, final String whitespaceIndex) {
		if (isNullOrEmpty(original)) {
			return original;
		}

		String formattedKey = original.trim();

		formattedKey = replaceMatches(WHITESPACE_PATTERN, formattedKey, whitespaceIndex);

		formattedKey = replaceMatches(NON_ALPHANUMERIC_PATTERN, formattedKey, "_").toLowerCase();
		return formattedKey;
	}

	public static String formatAsIcon(final String original) {
		return formatAsIcon(original, "");
	}

	public static Pair<Boolean, Matcher> isValidColor(final String entry) {
		final Matcher m = COLOR_PATTERN.matcher(entry);
		return new Pair<>(m.find(), m);
	}

	public static boolean isValidColorCode(final String entry) {
		return !isNullOrEmpty(entry) && (isValidColor(entry).getFirst() || getValidInteger(entry).getFirst());
	}

	public static <T> T getOrDefault(final T primary, final T secondary, final Predicate<T> condition) {
		return condition.test(primary) ? primary : secondary;
	}

	public static <T> T getOrDefault(final T primary, final T secondary) {
		return getOrDefault(primary, secondary, Objects::nonNull);
	}

	public static <T> T getOrDefault(final T primary) {
		return getOrDefault(primary, null);
	}

	public static String getOrDefault(final String primary, final String secondary) {
		return getOrDefault(primary, secondary, NULL_OR_EMPTY.negate());
	}

	public static String getOrDefault(final String primary) {
		return getOrDefault(primary, "");
	}

	public static boolean isValidUuid(final String input) {
		return !isNullOrEmpty(input) &&
				(input.contains("-") ? FULL_UUID_PATTERN : TRIMMED_UUID_PATTERN).matcher(input).find();
	}

	public static String removeRepeatWords(final String original) {
		if (isNullOrEmpty(original)) {
			return original;
		} else {
			String lastWord = "";
			StringBuilder finalString = new StringBuilder();
			String[] wordList = original.split(" ");

			for (String word : wordList) {
				if (isNullOrEmpty(lastWord) || !word.equalsIgnoreCase(lastWord)) {
					finalString.append(word).append(" ");
					lastWord = word;
				}
			}

			return finalString.toString().trim();
		}
	}

	public static <K, V> Map<K, V> newLinkedHashMap() {
		return new LinkedHashMap<>();
	}

	public static <K, V> Map<K, V> newLinkedHashMap(final Map<? extends K, ? extends V> map) {
		return new LinkedHashMap<>(map);
	}

	public static String normalizeLines(final String input) {
		return replaceMatches(NEW_LINE_PATTERN, input, "\n");
	}

	public static String normalize(final String input) {
		return stripAllFormatting(normalizeLines(input));
	}
}

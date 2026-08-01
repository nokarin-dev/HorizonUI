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

import org.nokarin.horizonui.core.Constants;
import org.nokarin.horizonui.impl.Pair;

import java.io.*;
import java.lang.reflect.Type;
import java.net.URI;
import java.nio.charset.Charset;
import java.nio.file.Files;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ThreadFactory;

import com.google.gson.GsonBuilder;

public class FileUtils {
	private static final GsonBuilder GSON_BUILDER = new GsonBuilder();
	private static final Map<String, Class<?>> CLASS_CACHE = StringUtils.newHashMap();
	private static final Map<String, Pair<ScheduledExecutorService, ThreadFactory>> THREAD_FACTORY_MAP = StringUtils.newHashMap();
	public static final ClassLoader CLASS_LOADER = Thread.currentThread().getContextClassLoader();

	public static Pair<ScheduledExecutorService, ThreadFactory> getOrCreateScheduler(final String name) {
		if (!THREAD_FACTORY_MAP.containsKey(name)) {
			final ThreadFactory threadFactory = r -> {
				final Thread t = new Thread(r, name);
				t.setDaemon(true);
				return t;
			};
			final ScheduledExecutorService exec = Executors.newSingleThreadScheduledExecutor(threadFactory);
			THREAD_FACTORY_MAP.put(name, new Pair<>(exec, threadFactory));
		}
		return THREAD_FACTORY_MAP.get(name);
	}

	public static ScheduledExecutorService getThreadPool(final String name) {
		return getOrCreateScheduler(name).getFirst();
	}

	public static String getFileExtension(final File file) {
		return getFileExtension(file.getName());
	}

	public static String getFileExtension(final String name) {
		int lastIndexOf = name.lastIndexOf(".");
		if (lastIndexOf == -1) {
			return "";
		}
		return name.substring(lastIndexOf);
	}

	public static Class<?> getValidClass(final ClassLoader loader, final boolean init, final boolean forceCache, final String... paths) {
		final List<String> classList = StringUtils.newArrayList(paths);
		for (String path : paths) {
			StringUtils.addEntriesNotPresent(classList, MappingUtils.getUnmappedClassesMatching(path, true));
		}

		for (String path : classList) {
			switch (path) {
				case "boolean":
					return boolean.class;
				case "byte":
					return byte.class;
				case "short":
					return short.class;
				case "int":
					return int.class;
				case "long":
					return long.class;
				case "float":
					return float.class;
				case "double":
					return double.class;
				case "char":
					return char.class;
				case "void":
					return void.class;
				default: {
					if (!CLASS_CACHE.containsKey(path) || forceCache) {
						Class<?> result = null;
						try {
							result = Class.forName(path, init, loader);
						} catch (Throwable ignored) {
						}
						CLASS_CACHE.put(path, result);
					}
					final Class<?> result = CLASS_CACHE.get(path);
					if (result != null) {
						return result;
					}
				}
			}
		}
		return null;
	}

	public static String fileToString(final File file, final String encoding) throws Exception {
		return fileToString(Files.newInputStream(file.toPath()), encoding);
	}

	public static String fileToString(final InputStream stream, final String encoding) throws Exception {
		return UrlUtils.readerToString(
				new BufferedReader(
						new InputStreamReader(
								stream, Charset.forName(encoding)
						)
				)
		);
	}

	public static <T> T getJsonFromURL(final String url, final String encoding, final Class<T> targetClass, final Modifiers... args) throws Exception {
		return getJsonData(new URI(url), encoding, targetClass, args);
	}

	public static <T> T getJsonFromURL(final String url, final Class<T> targetClass, final Modifiers... args) throws Exception {
		return getJsonFromURL(url, "UTF-8", targetClass, args);
	}

	public static <T> T getJsonData(final URI url, final String encoding, final Class<T> targetClass, final Modifiers... args) throws Exception {
		return getJsonData(UrlUtils.getURLText(url, encoding), targetClass, args);
	}

	public static <T> T getJsonData(final URI url, final Class<T> targetClass, final Modifiers... args) throws Exception {
		return getJsonData(url, "UTF-8", targetClass, args);
	}

	public static <T> T getJsonData(final File data, final String encoding, final Class<T> classObj, final Modifiers... args) throws Exception {
		return getJsonData(fileToString(data, encoding), classObj, args);
	}

	public static <T> T getJsonData(final File data, final Class<T> classObj, final Modifiers... args) throws Exception {
		return getJsonData(data, "UTF-8", classObj, args);
	}

	public static <T> T getJsonData(final String data, final Class<T> classObj, final Modifiers... args) {
		final GsonBuilder builder = applyModifiers(GSON_BUILDER, args);
		return builder.create().fromJson(data, classObj);
	}

	public static <T> T getJsonData(final File data, final String encoding, final Type typeObj, final Modifiers... args) throws Exception {
		return getJsonData(fileToString(data, encoding), typeObj, args);
	}

	public static <T> T getJsonData(final File data, final Type typeObj, final Modifiers... args) throws Exception {
		return getJsonData(data, "UTF-8", typeObj, args);
	}

	public static <T> T getJsonData(final String data, final Type typeObj, final Modifiers... args) {
		final GsonBuilder builder = applyModifiers(GSON_BUILDER, args);
		return builder.create().fromJson(data, typeObj);
	}

	public static <T> T getJsonData(final T data, final Class<T> classObj, final Modifiers... args) {
		return getJsonData(data.toString(), classObj, args);
	}


	public static ThreadFactory getThreadFactory(final String name) {
		return getOrCreateScheduler(name).getSecond();
	}

	public static Class<?> getValidClass(final ClassLoader loader, final boolean init, final String... paths) {
		return getValidClass(loader, init, false, paths);
	}

	public static InputStream getResourceAsStream(final Class<?> fallbackClass, final String pathToSearch) {
		InputStream in = null;
		boolean useFallback = false;

		try {
			in = CLASS_LOADER.getResourceAsStream(pathToSearch);
		} catch (Exception ex) {
			useFallback = true;
		}

		if (useFallback || in == null) {
			in = fallbackClass.getResourceAsStream(pathToSearch);
		}
		return in;
	}

	public static <T> T castOrConvert(final Object obj, final Class<T> targetClass) {
		if (targetClass.isAssignableFrom(obj.getClass())) {
			return targetClass.cast(obj);
		} else if (obj instanceof String) {
			return convertStringToType((String) obj, targetClass);
		} else {
			Constants.LOG.debugError("Conversion or casting not supported between " + obj.getClass().getSimpleName() + " and " + targetClass.getSimpleName());
			return null;
		}
	}

	@SuppressWarnings("unchecked")
	private static <T> T convertStringToType(final String value, final Class<T> targetType) {
		Object obj;
		if (targetType.equals(Boolean.class) || targetType.equals(boolean.class)) {
			obj = Boolean.valueOf(value);
		} else if (targetType.equals(Byte.class) || targetType.equals(byte.class)) {
			obj = Byte.valueOf(value);
		} else if (targetType.equals(Short.class) || targetType.equals(short.class)) {
			obj = Short.valueOf(value);
		} else if (targetType.equals(Integer.class) || targetType.equals(int.class)) {
			obj = Integer.valueOf(value);
		} else if (targetType.equals(Long.class) || targetType.equals(long.class)) {
			obj = Long.valueOf(value);
		} else if (targetType.equals(Float.class) || targetType.equals(float.class)) {
			obj = Float.valueOf(value);
		} else if (targetType.equals(Double.class) || targetType.equals(double.class)) {
			obj = Double.valueOf(value);
		} else {
			Constants.LOG.debugError("Conversion not supported for: " + targetType.getSimpleName());
			return null;
		}
		return (T) obj;
	}

	public static Class<?> loadClass(final ClassLoader loader, final String... paths) {
		return getValidClass(loader, true, paths);
	}

	public static Class<?> loadClass(final boolean useClassLoader, final String... paths) {
		return loadClass(useClassLoader ? CLASS_LOADER : null, paths);
	}

	public static Class<?> loadClass(final String... paths) {
		return loadClass(OSUtils.JAVA_SPEC < 16, paths);
	}

	public static GsonBuilder applyModifiers(final GsonBuilder instance, final Modifiers... args) {
		for (Modifiers param : args) {
			switch (param) {
				case DISABLE_ESCAPES:
					instance.disableHtmlEscaping();
					break;
				case PRETTY_PRINT:
					instance.setPrettyPrinting();
					break;
				default:
					break;
			}
		}
		return instance;
	}

	public enum Modifiers {
		DISABLE_ESCAPES,
		PRETTY_PRINT
	}
}

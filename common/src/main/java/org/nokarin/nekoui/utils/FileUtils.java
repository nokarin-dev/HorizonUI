/**
 * All Rights Reserved
 * <p>
 * Copyright © 2025 by nokarin. All Rights Reserved.
 * <p>
 * Note: This license is based on common principles of “All Rights Reserved” and designed to be clear and understandable for community modding use. While not written by a legal professional, it outlines specific usage terms intended to protect the integrity of the NekoUI project.
 * <p>
 * ---
 * <p>
 * TERMS AND CONDITIONS FOR USE, REPRODUCTION, AND DISTRIBUTION
 * <p>
 * 1. Definitions:
 *    - "Author" refers to nokarin.
 *    - "Project" refers to the NekoUI project, including all associated source code, assets, and documentation.
 *    - "You" or "Your" refers to any individual or entity using the Project under this License.
 *    - "Background Assets" refers to visual background files (static or animated) supported by the Project via external resource packs.
 * <p>
 * 2. Grant of License:
 *    You are granted a personal, non-exclusive, non-transferable, and revocable license to use the Project strictly for **non-commercial** and **personal** purposes only, subject to the terms of this License.
 * <p>
 * 3. Restrictions:
 *    You May NOT:
 *    a. Sell, license, rent, or otherwise commercialize the Project or any modifications of it;
 *    b. Modify, decompile, reverse engineer, adapt, or create derivative works based on the Project (excluding Background Assets);
 *    c. Remove or alter any copyright notices;
 *    d. Redistribute the Project in any form except through official links as stated in Section 13;
 *    e. Use monetized links (e.g., ad shorteners, paid mirrors) to distribute the Project;
 *    f. Use the Project in any way that is unlawful, misleading, or harmful to the community or the Author.
 * <p>
 * 4. Non-Commercial Use:
 *    The Project is intended for free, non-commercial use. Monetization (such as ads, subscriptions, or paid access) that relies directly on the Project is not allowed unless explicitly permitted in writing.
 * <p>
 * 5. No Affiliation Disclaimer:
 *    NekoUI is an independent project and is not affiliated with, endorsed by, or associated with any third-party company, game, or brand. Any external background assets used or created by users remain their own responsibility.
 * <p>
 * 6. Ownership:
 *    All rights, title, and interest in the Project remain with the Author. This License grants usage rights only—it does not transfer ownership of the Project or any part thereof.
 * <p>
 * 7. Termination:
 *    This License remains valid only while You comply with its terms. If You violate any part of it (such as by redistributing or modifying the Project without permission), Your license will be considered **revoked immediately**. You must cease all use and delete all copies of the Project. Continued use or distribution after termination may result in takedown requests or legal action via platforms or applicable law. The Author may take appropriate action to enforce this.
 * <p>
 * 8. Disclaimer of Warranties:
 *    The Project is provided "AS IS" without warranty of any kind. The Author makes no guarantees of performance, stability, or fitness for any purpose.
 * <p>
 * 9. Limitation of Liability:
 *    The Author shall not be held liable for any damages (including data loss, system failure, or other consequences) resulting from the use of the Project.
 * <p>
 * 10. Governing Law:
 *    This Agreement is governed by the applicable laws of the Author's country (Indonesia) or the user’s local jurisdiction where appropriate.
 *    Legal disputes may be addressed through the terms of service of the hosting platform (e.g., Modrinth, CurseForge).
 * <p>
 * 11. Entire Agreement:
 *    This document constitutes the entire License agreement between You and the Author regarding the use of the Project.
 * <p>
 * 12. Changes to this Agreement:
 *    The Author reserves the right to update this License. Material changes will be announced at least 30 days in advance on official channels.
 * <p>
 * 13. Attribution and Sharing Guidelines:
 *    a. You may show the Project in videos, livestreams, or screenshots, as long as the Project is not the main monetized content.
 *    b. You may share the Project only by linking to the official pages (GitHub, Modrinth, CurseForge, etc.).
 *    c. Re-uploading the mod is prohibited unless authorized.
 *    d. Clear attribution to the Author ("nokarin") is required in any redistributable or public-facing content involving the Project.
 * <p>
 * 14. Contributor Exception
 *    This section applies only to the repository "NekoUI-Resources".
 * <p>
 *    a. You may contribute original assets to the `assets/` folder, such as translation files or UI variants.
 *    b. All contributions must be:
 *       - Free of third-party rights
 *       - Non-commercial
 *       - Compatible with the format and structure of the repository
 *    c. By submitting content, You agree that:
 *       - The Author has the right to use, modify, and publish your work as part of the Project
 *       - No compensation is owed beyond optional credit
 *    d. This section does **not** apply to the main NekoUI codebase or other repositories.
 * <p>
 * By using the Project, You acknowledge that You have read this Agreement, understand it, and agree to be bound by its terms and conditions.
 */
package org.nokarin.nekoui.utils;

import org.nokarin.nekoui.core.Constants;
import org.nokarin.nekoui.impl.Pair;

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

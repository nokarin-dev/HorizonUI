/**
 * Copyright © 2026 nokarin. All Rights Reserved.
 * <p>
 * HorizonUI Source Available License. The terms are in the LICENSE file.
 * You may read this file and submit a contribution to the official repository.
 * You may not redistribute, rebrand, or publish a copy of this code.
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

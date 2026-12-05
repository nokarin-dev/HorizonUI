/**
 * Copyright © 2026 nokarin. All Rights Reserved.
 * <p>
 * HorizonUI Source Available License. The terms are in the LICENSE file.
 * You may read this file and submit a contribution to the official repository.
 * You may not redistribute, rebrand, or publish a copy of this code.
 */
package org.nokarin.horizonui.utils;

import org.nokarin.horizonui.core.Constants;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.Charset;
import java.util.List;
import java.util.Map;
import java.util.function.BiFunction;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.regex.Pattern;

public class TranslationUtils {
	private String defaultLanguageId = "en_us";
	private boolean usingJson = false;
	private String modId;
	private String encoding;
	private boolean needsSync;
	private boolean usingAssetsPath = true;
	private boolean stripColors = false;
	private boolean stripFormatting = false;
	private String languageId = defaultLanguageId;
	private Consumer<Map<String, String>> onLanguageSync = null;
	private Function<String, String> languageSupplier = (fallback) -> fallback;
	private final Map<String, Map<String, String>> requestMap = StringUtils.newHashMap();
	private static final Pattern JSON_PATTERN = Pattern.compile("(?s)\\\\(.)");
	private final BiFunction<TranslationUtils, String, List<InputStream>> resourceSupplier = (instance, langPath) -> StringUtils.newArrayList();

	public TranslationUtils() {
		this(false);
	}

	public TranslationUtils(final boolean useJson) {
		this("", useJson);
	}

	public TranslationUtils(final String modId, final boolean useJson) {
		this(modId, useJson, "UTF-8");
	}

	public TranslationUtils(final String modId, final boolean useJson, final String encoding) {
		setUsingJson(useJson);
		setModId(modId);
		setEncoding(encoding);
	}

	public TranslationUtils build() {
		syncTranslations(getDefaultLanguage());

		needsSync = true;
		return this;
	}

	public void onTick() {
		final String currentLanguageId = getCurrentLanguage();
		final boolean hasLanguageChanged = (!languageId.equals(currentLanguageId) &&
				(!hasTranslationsFrom(currentLanguageId) || !requestMap.get(currentLanguageId).isEmpty()));
		if (needsSync) {
			final List<String> requestedKeys = StringUtils.newArrayList(requestMap.keySet());
			for (String key : requestedKeys) {
				syncTranslations(key, false);
			}
			needsSync = false;
		} else if (hasLanguageChanged) {
			syncTranslations(currentLanguageId);
		}
	}

	public void setUsingJson(final boolean usingJson) {
		this.usingJson = usingJson;
	}

	public void setModId(final String modId) {
		this.modId = StringUtils.getOrDefault(modId);
	}

	public void setEncoding(final String encoding) {
		this.encoding = StringUtils.getOrDefault(encoding, "UTF-8");
	}

	public void setLanguage(final String languageId) {
		String result = StringUtils.getOrDefault(languageId, defaultLanguageId);
		if (result != null) {
			result = result.toLowerCase();
		} else {
			result = "en_us";
		}
		this.languageId = usingJson ? result.toLowerCase() : result;
	}

	public TranslationUtils setUsingAssetsPath(final boolean usingAssetsPath) {
		this.usingAssetsPath = usingAssetsPath;
		return this;
	}

	public TranslationUtils setStripColors(final boolean stripColors) {
		this.stripColors = stripColors;
		return this;
	}

	public TranslationUtils setStripFormatting(final boolean stripFormatting) {
		this.stripFormatting = stripFormatting;
		return this;
	}

	public String getDefaultLanguage() {
		return usingJson ? (defaultLanguageId != null ? defaultLanguageId.toLowerCase() : "en_us") : "en_us";
	}

	public String getModId() {
		return modId;
	}

	private String getCurrentLanguage() {
		final String result = languageSupplier.apply(defaultLanguageId);
		return usingJson ? result.toLowerCase() : result;
	}

	public TranslationUtils setDefaultLanguage(final String languageId) {
		this.defaultLanguageId = languageId;
		return this;
	}

	public boolean hasTranslationsFrom(final String languageId) {
		return requestMap.containsKey(languageId);
	}

	public boolean hasTranslationFrom(final String languageId, final String translationKey) {
		if (hasTranslationsFrom(languageId)) {
			return requestMap.get(languageId).containsKey(translationKey);
		} else {
			return getTranslationMapFrom(languageId).containsKey(translationKey);
		}
	}

	public String getAssetsPath() {
		return usingAssetsPath ? String.format("/assets/%s/", getModId()) : "/";
	}

	private List<InputStream> getLocaleStreamsFrom(final String languageId, final String ext) {
		final String assetsPath = getAssetsPath();
		final String langPath = String.format("lang/%s.%s", languageId, ext);
		final List<InputStream> results = StringUtils.newArrayList();

		final InputStream local = FileUtils.getResourceAsStream(TranslationUtils.class, assetsPath + langPath);
		if (local != null) {
			results.add(local);
		}
		results.addAll(resourceSupplier.apply(this, langPath));
		return results;
	}

	private List<InputStream> getLocaleStreamsFrom(final String languageId) {
		return getLocaleStreamsFrom(languageId, (usingJson ? "json" : "lang"));
	}

	private Map<String, String> getTranslationMapFrom(final String languageId, final String encoding, final List<InputStream> data) {
		boolean hasError = false, hadBefore = hasTranslationsFrom(languageId);
		requestMap.remove(languageId);
		final Map<String, String> translationMap = StringUtils.newHashMap();

		if (data != null && !data.isEmpty()) {
			for (InputStream in : data) {
				if (in != null) {
					try (BufferedReader reader = new BufferedReader(new InputStreamReader(in, Charset.forName(encoding)))) {
						String currentString;
						while ((currentString = reader.readLine()) != null) {
							currentString = currentString.trim();
							if (!currentString.startsWith("#") && !currentString.startsWith("[{}]") && (usingJson ? currentString.contains(":") : currentString.contains("="))) {
								final String[] splitTranslation = usingJson ? currentString.split(":", 2) : currentString.split("=", 2);
								if (usingJson) {
									String str1 = splitTranslation[0].substring(1, splitTranslation[0].length() - 1).trim();
									String str2 = splitTranslation[1].substring(2, splitTranslation[1].length() - (splitTranslation[1].endsWith(",") ? 2 : 1)).trim();
									translationMap.put(
											StringUtils.replaceMatches(JSON_PATTERN, str1, "$1"),
											StringUtils.replaceMatches(JSON_PATTERN, str2, "$1")
									);
								} else {
									translationMap.put(splitTranslation[0].trim(), splitTranslation[1].trim());
								}
							}
						}

						in.close();
					} catch (Exception ex) {
						Constants.LOG.error("An exception has occurred while loading Translation Mappings, aborting scan to prevent issues...");
						Constants.LOG.debugError(ex);
						hasError = true;
						break;
					}
				} else {
					hasError = true;
					break;
				}
			}
		} else {
			hasError = true;
		}

		if (hasError) {
			Constants.LOG.error("Translations for " + getModId() + " do not exist for " + languageId);
			translationMap.clear();
			requestMap.put(languageId, translationMap);
			setLanguage(defaultLanguageId);
		} else {
			Constants.LOG.debugInfo((hadBefore ? "Refreshed" : "Added") + " translations for " + getModId() + " for " + languageId);
			requestMap.put(languageId, translationMap);
		}
		return translationMap;
	}

	private Map<String, String> getTranslationMapFrom(final String languageId, final String encoding) {
		return getTranslationMapFrom(languageId, encoding, getLocaleStreamsFrom(languageId));
	}

	private Map<String, String> getTranslationMapFrom(final String languageId) {
		return getTranslationMapFrom(languageId, "UTF-8");
	}

	public void syncTranslations(final String languageId, final boolean setLanguage) {
		if (setLanguage) {
			setLanguage(languageId);
		}
		final Map<String, String> results = getTranslationMapFrom(languageId, encoding);
		if (onLanguageSync != null) {
			onLanguageSync.accept(results);
		}
	}

	public TranslationUtils setOnLanguageSync(final Consumer<Map<String, String>> onLanguageSync) {
		this.onLanguageSync = onLanguageSync;
		return this;
	}

	public void syncTranslations(final String languageId) {
		syncTranslations(languageId, true);
	}

	public void syncTranslations() {
		needsSync = true;
	}

	public String getTranslationFrom(final String languageId, final String translationKey) {
		if (hasTranslationFrom(languageId, translationKey)) {
			return requestMap.get(languageId).get(translationKey);
		}
		return null;
	}

	public String translateFrom(final String languageId, final boolean stripColors, final boolean stripFormatting, final String translationKey, final Object... parameters) {
		boolean hasError = false;
		String translatedString = translationKey;
		try {
			if (hasTranslationFrom(languageId, translationKey)) {
				String rawString = getTranslationFrom(languageId, translationKey);
				translatedString = parameters.length > 0 ? String.format(rawString, parameters) : rawString;
			} else {
				hasError = true;
			}
		} catch (Exception ex) {
			Constants.LOG.error("Exception parsing " + translationKey + " from " + languageId);
			Constants.LOG.debugError(ex);
			return translationKey;
		}

		if (hasError) {
			Constants.LOG.debugError("Unable to retrieve a translation for " + translationKey + " from " + languageId);
			if (!languageId.equals(getDefaultLanguage())) {
				Constants.LOG.debugError("Attempting to retrieve default translation for " + translationKey);
				return translateFrom(getDefaultLanguage(), stripColors, stripFormatting, translationKey, parameters);
			}
		}
		String result = translatedString;
		if (stripFormatting && stripColors) {
			result = StringUtils.stripAllFormatting(result);
		} else {
			if (stripColors) {
				result = StringUtils.stripColors(result);
			}
			if (stripFormatting) {
				result = StringUtils.stripFormatting(result);
			}
		}
		return result;
	}

	public String translateFrom(final boolean stripColors, final boolean stripFormatting, final String translationKey, final Object... parameters) {
		return translateFrom(getDefaultLanguage(), stripColors, stripFormatting, translationKey, parameters);
	}

	public String translateFrom(final String languageId, final String translationKey, final Object... parameters) {
		return translateFrom(languageId, stripColors, stripFormatting, translationKey, parameters);
	}

	public String translateFrom(final String translationKey, final Object... parameters) {
		return translateFrom(getDefaultLanguage(), translationKey, parameters);
	}

	public String translate(final String translationKey, final Object... parameters) {
		return translateFrom(languageId, translationKey, parameters);
	}
}

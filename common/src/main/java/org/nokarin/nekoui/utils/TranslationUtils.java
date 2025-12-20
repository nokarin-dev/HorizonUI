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

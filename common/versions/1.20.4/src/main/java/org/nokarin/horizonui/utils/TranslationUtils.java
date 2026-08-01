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

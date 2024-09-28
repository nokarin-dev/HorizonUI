/**
 * All Rights Reserved
 * <p>
 * Copyright © 2024 by SIT Community. All Rights Reserved.
 * <p>
 * TERMS AND CONDITIONS FOR USE, REPRODUCTION, AND DISTRIBUTION
 * <p>
 * 1. Definitions:
 *    - "Author" refers to brokenedtz.
 *    - "Project" refers to the NekoUI project, including all associated source code, assets, and documentation.
 *    - "You" or "Your" refers to any individual or legal entity exercising permissions granted by this license.
 * <p>
 * 2. Grant of License:
 *    The Author grants You a personal, non-transferable, non-exclusive, revocable, limited license to use the Project strictly in accordance with the terms of this Agreement. You may use the Project for personal, non-commercial purposes only.
 * <p>
 * 3. Restrictions:
 *    You are explicitly restricted from all of the following:
 *    a. Selling, leasing, renting, licensing, sublicensing, distributing, or otherwise commercializing the Project or any derivative works thereof;
 *    b. Publicly displaying, performing, or broadcasting the Project;
 *    c. Modifying, merging, adapting, translating, making derivative works of, or reverse engineering the Project;
 *    d. Removing, altering, or obscuring any proprietary notices (including copyright or trademark notices) of the Author;
 *    e. Using the Project in any manner that could damage, disable, overburden, or impair the Project or interfere with any other party's use and enjoyment of the Project;
 *    f. Storing, archiving, or keeping copies of the Project, in part or in whole, beyond personal, non-commercial use as outlined above;
 *    g. Re-publishing, uploading, or making the Project available to the public in any form without the express written permission of the Author.
 * <p>
 * 4. Non-Commercial Use:
 *    The Project is provided for non-commercial use only. You are not allowed to use the Project, or any part thereof, for any commercial purpose or for any financial gain.
 * <p>
 * 5. No Affiliation:
 *    The Project is not affiliated, associated, authorized, endorsed by, or in any way officially connected with Nexon, NAT GAMES, Yostar, or any of their subsidiaries or affiliates. The names Nexon, NAT GAMES, Yostar, as well as related names, marks, emblems, and images, are registered trademarks of their respective owners.
 * <p>
 * 6. Ownership:
 *    The Author retains all rights, title, and interest in and to the Project, including all intellectual property rights therein. This Agreement does not convey to You any rights of ownership in or related to the Project, but only a limited right of use as expressly set forth herein.
 * <p>
 * 7. Termination:
 *    This Agreement is effective until terminated. Your rights under this Agreement will terminate automatically without notice from the Author if You fail to comply with any term(s) of this Agreement. Upon termination, You must cease all use of the Project and destroy all copies, full or partial, of the Project.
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
 * By using the Project, You acknowledge that You have read this Agreement, understand it, and agree to be bound by its terms and conditions.
 */
package org.brokenedtz.nekoui.core.rpc.assets;

import org.brokenedtz.nekoui.core.Constants;
import org.brokenedtz.nekoui.utils.FileUtils;
import org.brokenedtz.nekoui.utils.OSUtils;
import org.brokenedtz.nekoui.utils.StringUtils;

import java.util.Map;
import java.util.function.Function;

public class DiscordAssetsUtils {
	public static final Map<String, DiscordAssets> ASSET_LIST = StringUtils.newHashMap();
	public static final Map<String, DiscordAssets> CUSTOM_ASSET_LIST = StringUtils.newHashMap();
	private static final String applicationEndpoint = "https://discord.com/api/oauth2/applications/";
	private static final String assetsEndpoint = "https://cdn.discordapp.com/app-assets/";

	public static boolean isValidId(final String clientId) {
		return !StringUtils.isNullOrEmpty(clientId) &&
				clientId.length() >= 18 &&
				StringUtils.getValidLong(clientId).getFirst();
	}

	public static boolean contains(final Map<String, DiscordAssets> list, final String key) {
		return !StringUtils.isNullOrEmpty(key) && list.containsKey(key);
	}

	public static boolean contains(final String key) {
		return contains(ASSET_LIST, key);
	}

	public static boolean isCustom(final String key) {
		return contains(CUSTOM_ASSET_LIST, key);
	}

	public static DiscordAssets get(final Map<String, DiscordAssets> list, final String key) {
		String formattedKey = key;
		if (!StringUtils.isNullOrEmpty(formattedKey)) {
			if (!list.equals(CUSTOM_ASSET_LIST) && !isCustom(formattedKey)) {
				formattedKey = StringUtils.formatAsIcon(formattedKey, "_");
			}

			if (contains(list, formattedKey)) {
				return list.get(formattedKey);
			}
		}
		return null;
	}

	public static DiscordAssets get(final String key) {
		return get(ASSET_LIST, key);
	}

	public static String getKey(final Map<String, DiscordAssets> list, final String key) {
		final DiscordAssets asset = get(list, key);
		return asset != null ? asset.getName() : "";
	}

	public static String getKey(final String key) {
		return getKey(ASSET_LIST, key);
	}

	public static String getId(final Map<String, DiscordAssets> list, final String key) {
		final DiscordAssets asset = get(list, key);
		return asset != null ? asset.getId() : "";
	}

	public static String getId(final String key) {
		return getId(ASSET_LIST, key);
	}

	public static DiscordAssets.AssetType getType(final Map<String, DiscordAssets> list, final String key) {
		final DiscordAssets asset = get(list, key);
		return asset != null ? asset.getType() : DiscordAssets.AssetType.LARGE;
	}

	public static DiscordAssets.AssetType getType(final String key) {
		return getType(ASSET_LIST, key);
	}

	public static String getUrl(final Map<String, DiscordAssets> list, final String key, final Function<String, String> urlFactory) {
		final DiscordAssets asset = get(list, key);
		if (asset != null) {
			if (!StringUtils.isNullOrEmpty(asset.getId())) {
				return asset.getUrl();
			} else {
				return urlFactory.apply(asset.getUrl());
			}
		}
		return "";
	}

	public static String getUrl(final Map<String, DiscordAssets> list, final String key) {
		return getUrl(list, key, (url) -> url);
	}

	public static String getUrl(final String key, final Function<String, String> urlFactory) {
		return getUrl(ASSET_LIST, key, urlFactory);
	}

	public static String getUrl(final String key) {
		return getUrl(key, (url) -> url);
	}

	public static void emptyData() {
		ASSET_LIST.clear();
		CUSTOM_ASSET_LIST.clear();
	}

	public static DiscordAssets getRandomAsset() {
		try {
			DiscordAssets[] values = ASSET_LIST.values().toArray(new DiscordAssets[0]);
			return values[OSUtils.RANDOM.nextInt(values.length)];
		} catch (Throwable ex) {
			Constants.LOG.error(Constants.TRANSLATOR.translate("nekoui.error.invalid.icon.empty"));
			Constants.LOG.debugError(ex);
			return null;
		}
	}

	public static String getRandomAssetName() {
		final DiscordAssets randAsset = getRandomAsset();
		return randAsset != null ? randAsset.getName() : "";
	}

	public static String getDiscordAssetUrl(final String clientId, final String keyId) {
		return !StringUtils.isNullOrEmpty(keyId) ? assetsEndpoint
				+ clientId + "/" + keyId + ".png" : "";
	}

	public static DiscordAssets[] loadAssets(final String clientId, final boolean filterToMain, final Map<String, String> dynamicIcons) {
		Constants.LOG.info(Constants.TRANSLATOR.translate("nekoui.info.discord.assets.load", clientId));
		Constants.LOG.info(Constants.TRANSLATOR.translate("nekoui.info.discord.assets.load.credits"));

		try {
			final String url = applicationEndpoint + clientId + "/assets";
			final DiscordAssets[] assets = FileUtils.getJsonFromURL(url, DiscordAssets[].class);

			if (filterToMain) {
				ASSET_LIST.clear();
				if (assets != null) {
					for (DiscordAssets asset : assets) {
						if (asset.getType() != DiscordAssets.AssetType.CUSTOM) {
							asset.setUrl(getDiscordAssetUrl(clientId, asset.getId()));
						}
						if (!ASSET_LIST.containsKey(asset.getName())) {
							ASSET_LIST.put(asset.getName(), asset);
						}
					}
				}
				if (dynamicIcons != null && !dynamicIcons.isEmpty()) {
					syncCustomAssets(dynamicIcons);
				}
			}
			return assets;
		} catch (Throwable ex) {
			Constants.LOG.error(Constants.TRANSLATOR.translate("nekoui.error.discord.assets.load"));
			Constants.LOG.debugError(ex);
			return null;
		} finally {
			Constants.LOG.info(Constants.TRANSLATOR.translate("nekoui.info.discord.assets.detected", String.valueOf(ASSET_LIST.size())));
		}
	}

	public static DiscordAssets[] loadAssets(final String clientId, final boolean filterToMain) {
		return loadAssets(clientId, filterToMain, null);
	}

	public static void syncCustomAssets(final Map<String, String> dynamicIcons) {
		CUSTOM_ASSET_LIST.clear();
		for (Map.Entry<String, String> iconData : dynamicIcons.entrySet()) {
			if (!StringUtils.isNullOrEmpty(iconData.getKey()) && !StringUtils.isNullOrEmpty(iconData.getValue())) {
				final DiscordAssets asset = new DiscordAssets()
						.setName(iconData.getKey())
						.setUrl(iconData.getValue())
						.setType(DiscordAssets.AssetType.CUSTOM);
				if (!CUSTOM_ASSET_LIST.containsKey(asset.getName())) {
					CUSTOM_ASSET_LIST.put(asset.getName(), asset);
				}
				if (!asset.getName().equalsIgnoreCase("default")) {
					ASSET_LIST.put(asset.getName(), asset);
				}
			}
		}
	}
}

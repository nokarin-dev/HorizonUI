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
package org.brokenedtz.nekoui.client.core.update;

import org.brokenedtz.nekoui.client.core.Constants;
import org.brokenedtz.nekoui.client.core.version.VersionComparator;
import org.brokenedtz.nekoui.utils.FileUtils;
import org.brokenedtz.nekoui.utils.StringUtils;
import org.brokenedtz.nekoui.utils.UrlUtils;

import java.util.Collections;
import java.util.List;
import java.util.Map;

public class ModVersionChecker {
	private final String modID;
	private final String updateUrl;
	private final String currentVersion;
	private final String currentGameVersion;
	private String targetLatestVersion;
	private String targetRecommendedVersion;
	private String targetAlphaVersion;
	private final Map<String, String> changelogData = StringUtils.newLinkedHashMap();

	public static UpdateState currentState = UpdateState.PENDING;
	public static String targetVersion;
	public String downloadUrl;

	public ModVersionChecker(final String modID, final String updateUrl, final String currentVersion, final String versionLabel, final String currentGameVersion) {
		this.modID = modID;
		this.updateUrl = updateUrl;
		this.currentGameVersion = currentGameVersion;
		this.currentVersion = currentVersion + "-" + versionLabel;
	}

	public void flushData() {
		currentState = UpdateState.PENDING;
		targetRecommendedVersion = "";
		targetLatestVersion = "";
		targetAlphaVersion = "";
		targetVersion = "";
		downloadUrl = "";
		changelogData.clear();
	}

	public void checkForUpdates() {
		checkForUpdates(null);
	}

	public void checkForUpdates(final Runnable callback) {
		Constants.getThreadFactory().newThread(() -> process(callback)).start();
	}

	private void process(final Runnable callback) {
		try {
			flushData();

			if (StringUtils.isNullOrEmpty(updateUrl)) return;
			Constants.LOG.info(
					"NekoUI > Starting version check for \"%s\" (MC %s) at \"%s\"",
					modID, currentGameVersion, updateUrl
			);

			final String data = UrlUtils.getURLText(updateUrl, "UTF-8");
			Constants.LOG.debugInfo("NekoUI > Received update data:\n%s", data);

			@SuppressWarnings("unchecked")
			final Map<String, Object> json = FileUtils.getJsonData(data, Map.class);

			@SuppressWarnings("unchecked")
			final Map<String, String> promos = (Map<String, String>) json.get("promos");
			downloadUrl = (String) json.get("homepage");

			targetRecommendedVersion = promos.get(currentGameVersion + "-recommended");
			targetLatestVersion = promos.get(currentGameVersion + "-latest");
			targetAlphaVersion = promos.get(currentGameVersion + "-alpha");

			VersionComparator comparator = new VersionComparator();
			boolean hasRecommended = !StringUtils.isNullOrEmpty(targetRecommendedVersion);
			boolean hasLatest = !StringUtils.isNullOrEmpty(targetLatestVersion);
			boolean hasAlpha = !StringUtils.isNullOrEmpty(targetAlphaVersion);

			if (hasRecommended) {
				handleUpdateState(comparator, targetRecommendedVersion, targetLatestVersion, hasLatest);
			} else if (hasLatest) {
				handleBetaState(comparator, targetLatestVersion);
			} else if (hasAlpha) {
				handleAlphaState(comparator, targetAlphaVersion);
			} else {
				currentState = UpdateState.BETA;
			}

			logUpdateStatus();

			loadChangelog(json, comparator);

		} catch (Throwable ex) {
			Constants.LOG.error("NekoUI > Failed to check for updates, enable debug mode to see errors...");
			Constants.LOG.debugError(ex);
			currentState = UpdateState.FAILED;
		} finally {
			if (callback != null) {
				callback.run();
			}
		}
	}

	private void handleUpdateState(VersionComparator comparator, String targetRecommendedVersion, String targetLatestVersion, boolean hasLatest) {
		int diff = comparator.compare(targetRecommendedVersion, currentVersion);

		if (diff == 0) {
			currentState = UpdateState.UP_TO_DATE;
		} else if (diff < 0) {
			currentState = UpdateState.AHEAD;
			if (hasLatest && comparator.compare(currentVersion, targetLatestVersion) < 0) {
				currentState = UpdateState.OUTDATED;
				targetVersion = targetLatestVersion;
			}
		} else {
			currentState = UpdateState.OUTDATED;
			targetVersion = targetRecommendedVersion;
		}
	}

	private void handleBetaState(VersionComparator comparator, String targetLatestVersion) {
		if (comparator.compare(currentVersion, targetLatestVersion) < 0) {
			currentState = UpdateState.BETA_OUTDATED;
		} else {
			currentState = UpdateState.BETA;
		}
		targetVersion = targetLatestVersion;
	}

	private void handleAlphaState(VersionComparator comparator, String targetAlphaVersion) {
		if (comparator.compare(currentVersion, targetAlphaVersion) < 0) {
			currentState = UpdateState.ALPHA_OUTDATED;
		} else {
			currentState = UpdateState.ALPHA;
		}
		targetVersion = targetAlphaVersion;
	}

	private void logUpdateStatus() {
		if (currentState == UpdateState.OUTDATED) {
			Constants.LOG.warn(
					"NekoUI > Current version: \"%s\" is \"%s\" | Latest version: \"%s\"",
					currentVersion, currentState.getDisplayName(), targetVersion
			);
		} else {
			Constants.LOG.info(
					"NekoUI > Current version: \"%s\" is \"%s\"",
					currentVersion, currentState.getDisplayName()
			);
		}
	}

	private void loadChangelog(Map<String, Object> json, VersionComparator comparator) {
		changelogData.clear();

		@SuppressWarnings("unchecked")
		Map<String, String> versionData = (Map<String, String>) json.get(currentGameVersion);

		if (versionData != null) {
			List<String> ordered = StringUtils.newArrayList();
			for (String version : versionData.keySet()) {
				if (comparator.compare(version, currentVersion) > 0 && (StringUtils.isNullOrEmpty(targetVersion) || comparator.compare(version, targetVersion) <= 0)) {
					ordered.add(version);
				}
			}
			Collections.sort(ordered);

			for (String version : ordered) {
				changelogData.put(version, versionData.get(version));
			}
		}
	}

	public enum UpdateState {
		FAILED,
		UP_TO_DATE("Latest"),
		AHEAD,
		OUTDATED,
		ALPHA_OUTDATED("Alpha (Outdated)"),
		ALPHA,
		BETA_OUTDATED("Beta (Outdated)"),
		BETA,
		PENDING;

		private final String displayName;

		UpdateState() {
			displayName = StringUtils.formatWord(name().toLowerCase());
		}

		UpdateState(final String displayName) {
			this.displayName = displayName;
		}

		public String getDisplayName() {
			return displayName;
		}
	}
}

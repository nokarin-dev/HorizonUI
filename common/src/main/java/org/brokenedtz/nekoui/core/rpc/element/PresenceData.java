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
package org.brokenedtz.nekoui.core.rpc.element;

import org.brokenedtz.nekoui.core.Constants;
import org.brokenedtz.nekoui.core.rpc.Module;
import org.brokenedtz.nekoui.core.rpc.ipc.entites.ActivityType;
import org.brokenedtz.nekoui.core.rpc.ipc.entites.PartyPrivacy;
import org.brokenedtz.nekoui.impl.HashMapBuilder;

import java.io.Serial;
import java.io.Serializable;
import java.util.Map;
import java.util.Objects;

public class PresenceData extends Module implements Serializable {
	@Serial
	private static final long serialVersionUID = -330505497942L;
	private static final PresenceData DEFAULT = new PresenceData();

	public boolean enabled = true;
	public boolean useAsMain = false;
	public boolean isInstance = false;
	public int activityType = ActivityType.Playing.ordinal();
	public int partyPrivacy = PartyPrivacy.Public.ordinal();
	public String details = "";
	public String gameState = "";
	public String largeImageKey = "";
	public String largeImageText = "";
	public String smallImageKey = "";
	public String smallImageText = "";
	public String startTimestamp = "";
	public String endTimestamp = "";
	public Map<String, Button> buttons = new HashMapBuilder<String, Button>()
			.put("default", new Button(
					Constants.TRANSLATOR.translate("nekoui.defaults.button.label"),
					Constants.TRANSLATOR.translate("nekoui.defaults.button.url")
			))
			.build();

	public PresenceData(final PresenceData other) {
		transferFrom(other);
	}

	public PresenceData() {
	}

	@Override
	public PresenceData getDefaults() {
		return new PresenceData(DEFAULT);
	}

	@Override
	public void transferFrom(Module target) {
		if (target instanceof PresenceData data && !equals(target)) {
			enabled = data.enabled;
			useAsMain = data.useAsMain;
			isInstance = data.isInstance;
			activityType = data.activityType;
			partyPrivacy = data.partyPrivacy;
			setDetails(data.details);
			setGameState(data.gameState);
			setLargeImage(data.largeImageKey, data.largeImageText);
			setSmallImage(data.smallImageKey, data.smallImageText);
			setTimes(data.startTimestamp, data.endTimestamp);
			buttons.clear();
			for (Map.Entry<String, Button> entry : data.buttons.entrySet()) {
				addButton(entry.getKey(), entry.getValue());
			}
		}
	}

	@Override
	public Object getProperty(String name) {
		return switch (name) {
			case "enabled" -> enabled;
			case "useAsMain" -> useAsMain;
			case "isInstance" -> isInstance;
			case "activityType" -> activityType;
			case "partyPrivacy" -> partyPrivacy;
			case "details" -> details;
			case "gameState" -> gameState;
			case "largeImageKey" -> largeImageKey;
			case "largeImageText" -> largeImageText;
			case "smallImageKey" -> smallImageKey;
			case "smallImageText" -> smallImageText;
			case "startTimestamp" -> startTimestamp;
			case "endTimestamp" -> endTimestamp;
			case "buttons" -> buttons;
			default -> null;
		};
	}

	@Override
	public void setProperty(String name, Object value) {
		try {
			switch (name) {
				case "enabled":
					enabled = (Boolean) value;
					break;
				case "useAsMain":
					useAsMain = (Boolean) value;
					break;
				case "isInstance":
					isInstance = (Boolean) value;
					break;
				case "activityType":
					activityType = (Integer) value;
					break;
				case "partyPrivacy":
					partyPrivacy = (Integer) value;
					break;
				case "details":
					details = (String) value;
					break;
				case "gameState":
					gameState = (String) value;
					break;
				case "largeImageKey":
					largeImageKey = (String) value;
					break;
				case "largeImageText":
					largeImageText = (String) value;
					break;
				case "smallImageKey":
					smallImageKey = (String) value;
					break;
				case "smallImageText":
					smallImageText = (String) value;
					break;
				case "startTimestamp":
					startTimestamp = (String) value;
					break;
				case "endTimestamp":
					endTimestamp = (String) value;
					break;
				case "buttons":
					buttons = (Map<String, Button>) value;
					break;
				default:
					break;
			}
		} catch (Throwable ex) {
			printException(ex);
		}
	}

	@Override
	public PresenceData copy() {
		return new PresenceData(this);
	}

	public PresenceData setDetails(final String details) {
		this.details = details;
		return this;
	}

	public PresenceData setGameState(final String gameState) {
		this.gameState = gameState;
		return this;
	}

	public PresenceData setLargeImage(final String imageKey, final String imageText) {
		this.largeImageKey = imageKey;
		this.largeImageText = imageText;
		return this;
	}

	public PresenceData setSmallImage(final String imageKey, final String imageText) {
		this.smallImageKey = imageKey;
		this.smallImageText = imageText;
		return this;
	}

	public PresenceData setTimes(final String startTimestamp, final String endTimestamp) {
		this.startTimestamp = startTimestamp;
		this.endTimestamp = endTimestamp;
		return this;
	}

	public PresenceData setStartTime(final String timestamp) {
		return setTimes(timestamp, this.endTimestamp);
	}

	public PresenceData setEndTime(final String timestamp) {
		return setTimes(this.startTimestamp, timestamp);
	}

	public PresenceData addButton(final String name, final Button button) {
		this.buttons.put(name, new Button(button));
		return this;
	}

	public PresenceData removeButton(final String name) {
		this.buttons.remove(name);
		return this;
	}

	@Override
	public boolean equals(Object obj) {
		if (obj == this) {
			return true;
		}

		if (!(obj instanceof PresenceData other)) {
			return false;
		}

		return Objects.equals(other.enabled, enabled) &&
				Objects.equals(other.useAsMain, useAsMain) &&
				Objects.equals(other.isInstance, isInstance) &&
				Objects.equals(other.activityType, activityType) &&
				Objects.equals(other.partyPrivacy, partyPrivacy) &&
				Objects.equals(other.details, details) &&
				Objects.equals(other.gameState, gameState) &&
				Objects.equals(other.largeImageKey, largeImageKey) &&
				Objects.equals(other.largeImageText, largeImageText) &&
				Objects.equals(other.smallImageKey, smallImageKey) &&
				Objects.equals(other.startTimestamp, startTimestamp) &&
				Objects.equals(other.endTimestamp, endTimestamp) &&
				Objects.equals(other.buttons, buttons);
	}

	@Override
	public int hashCode() {
		return Objects.hash(
				enabled, useAsMain,
				isInstance,
				activityType, partyPrivacy,
				details, gameState,
				largeImageKey, largeImageText,
				smallImageKey, smallImageText,
				startTimestamp, endTimestamp,
				buttons
		);
	}
}

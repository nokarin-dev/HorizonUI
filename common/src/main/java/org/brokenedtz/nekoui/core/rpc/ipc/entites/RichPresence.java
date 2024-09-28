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
package org.brokenedtz.nekoui.core.rpc.ipc.entites;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;

import java.util.Objects;

public class RichPresence {
	private static final int MIN_ALLOWED_BUTTONS = 1;
	private static final int MAX_ALLOWED_BUTTONS = 2;
	private final ActivityType activityType;
	private final String state;
	private final String details;
	private final long startTimestamp;
	private final long endTimestamp;
	private final String largeImageKey;
	private final String largeImageText;
	private final String smallImageKey;
	private final String smallImageText;
	private final String partyId;
	private final int partySize;
	private final int partyMax;
	private final PartyPrivacy partyPrivacy;
	private final String matchSecret;
	private final String joinSecret;
	private final String spectateSecret;
	private final JsonArray buttons;
	private final boolean instance;

	public RichPresence(ActivityType activityType, String state, String details, long startTimestamp, long endTimestamp,
						String largeImageKey, String largeImageText, String smallImageKey, String smallImageText,
						String partyId, int partySize, int partyMax, PartyPrivacy partyPrivacy, String matchSecret, String joinSecret,
						String spectateSecret, JsonArray buttons, boolean instance) {
		this.activityType = activityType;
		this.state = state;
		this.details = details;
		this.startTimestamp = startTimestamp;
		this.endTimestamp = endTimestamp;
		this.largeImageKey = largeImageKey;
		this.largeImageText = largeImageText;
		this.smallImageKey = smallImageKey;
		this.smallImageText = smallImageText;
		this.partyId = partyId;
		this.partySize = partySize;
		this.partyMax = partyMax;
		this.partyPrivacy = partyPrivacy;
		this.matchSecret = matchSecret;
		this.joinSecret = joinSecret;
		this.spectateSecret = spectateSecret;
		this.buttons = buttons;
		this.instance = instance;
	}

	public JsonObject toJson() {
		JsonObject timestamps = new JsonObject(),
				assets = new JsonObject(),
				party = new JsonObject(),
				secrets = new JsonObject(),
				finalObject = new JsonObject();

		if (startTimestamp > 0) {
			timestamps.addProperty("start", startTimestamp);

			if (endTimestamp > startTimestamp) {
				timestamps.addProperty("end", endTimestamp);
			}
		}

		if (largeImageKey != null && !largeImageKey.isEmpty()) {
			assets.addProperty("large_image", largeImageKey);

			if (largeImageText != null && !largeImageText.isEmpty()) {
				assets.addProperty("large_text", largeImageText);
			}
		}

		if (smallImageKey != null && !smallImageKey.isEmpty()) {
			assets.addProperty("small_image", smallImageKey);

			if (smallImageText != null && !smallImageText.isEmpty()) {
				assets.addProperty("small_text", smallImageText);
			}
		}

		if ((partyId != null && !partyId.isEmpty()) ||
				(partySize > 0 && partyMax > 0)) {
			if (partyId != null && !partyId.isEmpty()) {
				party.addProperty("id", partyId);
			}

			JsonArray partyData = new JsonArray();

			if (partySize > 0) {
				partyData.add(new JsonPrimitive(partySize));

				if (partyMax >= partySize) {
					partyData.add(new JsonPrimitive(partyMax));
				}
			}
			party.add("size", partyData);
			party.add("privacy", new JsonPrimitive(partyPrivacy.ordinal()));
		}

		if (joinSecret != null && !joinSecret.isEmpty()) {
			secrets.addProperty("join", joinSecret);
		}
		if (spectateSecret != null && !spectateSecret.isEmpty()) {
			secrets.addProperty("spectate", spectateSecret);
		}
		if (matchSecret != null && !matchSecret.isEmpty()) {
			secrets.addProperty("match", matchSecret);
		}

		finalObject.addProperty("type", activityType.ordinal());

		if (state != null && !state.isEmpty()) {
			finalObject.addProperty("state", state);
		}
		if (details != null && !details.isEmpty()) {
			finalObject.addProperty("details", details);
		}
		if (timestamps.has("start")) {
			finalObject.add("timestamps", timestamps);
		}
		if (assets.has("large_image")) {
			finalObject.add("assets", assets);
		}
		if (party.has("id")) {
			finalObject.add("party", party);
		}
		if (secrets.has("join") || secrets.has("spectate") || secrets.has("match")) {
			finalObject.add("secrets", secrets);
		}
		if (buttons != null && !buttons.isJsonNull() && !buttons.isEmpty() && buttons.size() <= MAX_ALLOWED_BUTTONS) {
			finalObject.add("buttons", buttons);
		}
		finalObject.addProperty("instance", instance);

		return finalObject;
	}

	public String toDecodedJson(String encoding) {
		try {
			return new String(toJson().toString().getBytes(encoding));
		} catch (Exception ex) {
			return toJson().toString();
		}
	}

	@Override
	public boolean equals(Object o) {
		if (!(o instanceof RichPresence oPresence))
			return false;
		return this == oPresence || (
				Objects.equals(activityType, oPresence.activityType) &&
						Objects.equals(state, oPresence.state) &&
						Objects.equals(details, oPresence.details) &&
						Objects.equals(startTimestamp, oPresence.startTimestamp) &&
						Objects.equals(endTimestamp, oPresence.endTimestamp) &&
						Objects.equals(largeImageKey, oPresence.largeImageKey) &&
						Objects.equals(largeImageText, oPresence.largeImageText) &&
						Objects.equals(smallImageKey, oPresence.smallImageKey) &&
						Objects.equals(smallImageText, oPresence.smallImageText) &&
						Objects.equals(partyId, oPresence.partyId) &&
						Objects.equals(partySize, oPresence.partySize) &&
						Objects.equals(partyMax, oPresence.partyMax) &&
						Objects.equals(partyPrivacy, oPresence.partyPrivacy) &&
						Objects.equals(matchSecret, oPresence.matchSecret) &&
						Objects.equals(joinSecret, oPresence.joinSecret) &&
						Objects.equals(spectateSecret, oPresence.spectateSecret) &&
						Objects.equals(buttons, oPresence.buttons) &&
						Objects.equals(instance, oPresence.instance)
		);
	}

	@Override
	public int hashCode() {
		return Objects.hash(
				activityType,
				state, details,
				startTimestamp, endTimestamp,
				largeImageKey, largeImageText,
				smallImageKey, smallImageText,
				partyId, partySize, partyMax, partyPrivacy,
				matchSecret, joinSecret, spectateSecret,
				buttons, instance
		);
	}

	public static class Builder {
		private ActivityType activityType;
		private String state;
		private String details;
		private long startTimestamp;
		private long endTimestamp;
		private String largeImageKey;
		private String largeImageText;
		private String smallImageKey;
		private String smallImageText;
		private String partyId;
		private int partySize;
		private int partyMax;
		private PartyPrivacy partyPrivacy;
		private String matchSecret;
		private String joinSecret;
		private String spectateSecret;
		private JsonArray buttons;
		private boolean instance;

		public RichPresence build() {
			return new RichPresence(activityType, state, details, startTimestamp, endTimestamp,
					largeImageKey, largeImageText, smallImageKey, smallImageText,
					partyId, partySize, partyMax, partyPrivacy, matchSecret, joinSecret,
					spectateSecret, buttons, instance);
		}

		public Builder setActivityType(ActivityType activityType) {
			this.activityType = activityType;
			return this;
		}

		public Builder setState(String state) {
			this.state = state;
			return this;
		}

		public Builder setDetails(String details) {
			this.details = details;
			return this;
		}

		public Builder setStartTimestamp(long startTimestamp) {
			this.startTimestamp = startTimestamp;
			return this;
		}

		public Builder setEndTimestamp(long endTimestamp) {
			this.endTimestamp = endTimestamp;
			return this;
		}

		public Builder setLargeImage(String largeImageKey, String largeImageText) {
			this.largeImageKey = largeImageKey;
			this.largeImageText = largeImageText;
			return this;
		}

		public Builder setLargeImage(String largeImageKey) {
			return setLargeImage(largeImageKey, null);
		}

		public Builder setSmallImage(String smallImageKey, String smallImageText) {
			this.smallImageKey = smallImageKey;
			this.smallImageText = smallImageText;
			return this;
		}

		public Builder setSmallImage(String smallImageKey) {
			return setSmallImage(smallImageKey, null);
		}

		public Builder setParty(String partyId, int partySize, int partyMax, PartyPrivacy partyPrivacy) {
			this.partyId = partyId;
			this.partySize = partySize;
			this.partyMax = partyMax;
			this.partyPrivacy = partyPrivacy;
			return this;
		}

		public Builder setMatchSecret(String matchSecret) {
			this.matchSecret = matchSecret;
			return this;
		}

		public Builder setJoinSecret(String joinSecret) {
			this.joinSecret = joinSecret;
			return this;
		}

		public Builder setSpectateSecret(String spectateSecret) {
			this.spectateSecret = spectateSecret;
			return this;
		}

		public Builder setButtons(JsonArray buttons) {
			this.buttons = buttons;
			return this;
		}

		public Builder setInstance(boolean instance) {
			this.instance = instance;
			return this;
		}
	}
}

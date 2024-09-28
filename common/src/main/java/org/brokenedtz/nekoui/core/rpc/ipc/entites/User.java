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

public class User {
	private final String username;
	private final String nickname;
	private final String discriminator;
	private final long id;
	private final String avatar;

	public User(String username, String nickname, String discriminator, long id, String avatar) {
		this.username = username;
		this.nickname = nickname;
		this.discriminator = discriminator;
		this.id = id;
		this.avatar = avatar;
	}

	public String getName() {
		return username;
	}

	public String getNickname() {
		return nickname;
	}

	public String getEffectiveName() {
		return nickname == null ? username : nickname;
	}

	public String getDiscriminator() {
		return discriminator;
	}

	public long getIdLong() {
		return id;
	}

	public String getId() {
		return Long.toString(id);
	}

	public String getAvatarId() {
		return avatar;
	}

	public String getAvatarUrl() {
		return getAvatarId() == null ? null : "https://cdn.discordapp.com/avatars/" + getId() + "/" + getAvatarId()
				+ (getAvatarId().startsWith("a_") ? ".gif" : ".png");
	}

	public String getDefaultAvatarId() {
		int index;
		if (getDiscriminator().equals("0")) {
			index = ((int) getIdLong() >> 22) % 6;
		} else {
			index = Integer.parseInt(getDiscriminator()) % 5;
		}
		return DefaultAvatar.values()[index].toString();
	}

	public String getDefaultAvatarUrl() {
		return "https://discord.com/assets/" + getDefaultAvatarId() + ".png";
	}

	public String getEffectiveAvatarUrl() {
		return getAvatarUrl() == null ? getDefaultAvatarUrl() : getAvatarUrl();
	}

	public boolean isBot() {
		return false; //bots cannot use RPC
	}

	public String getAsMention() {
		return "<@" + id + '>';
	}

	@Override
	public boolean equals(Object o) {
		if (!(o instanceof User oUser))
			return false;
		return this == oUser || this.id == oUser.id;
	}

	@Override
	public int hashCode() {
		return Long.hashCode(id);
	}

	@Override
	public String toString() {
		return "U:" + getName() + '(' + id + ')';
	}

	public enum DefaultAvatar {
		BLURPLE("6debd47ed13483642cf09e832ed0bc1b"),
		GREY("322c936a8c8be1b803cd94861bdfa868"),
		GREEN("dd4dbc0016779df1378e7812eabaa04d"),
		ORANGE("0e291f67c9274a1abdddeb3fd919cbaa"),
		RED("1cbd08c76f8af6dddce02c5138971129"),
		PINK("1b3106e166c99cc64682");

		private final String text;

		DefaultAvatar(String text) {
			this.text = text;
		}

		@Override
		public String toString() {
			return text;
		}
	}
}

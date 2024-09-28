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
package org.brokenedtz.nekoui.core.rpc.ipc.entites.pipe;

import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import org.brokenedtz.nekoui.core.rpc.ipc.IPCClient;
import org.brokenedtz.nekoui.core.rpc.ipc.IPCListener;
import org.brokenedtz.nekoui.core.rpc.ipc.entites.Callback;
import org.brokenedtz.nekoui.core.rpc.ipc.entites.DiscordBuilder;
import org.brokenedtz.nekoui.core.rpc.ipc.entites.Packet;
import org.brokenedtz.nekoui.core.rpc.ipc.entites.User;
import org.brokenedtz.nekoui.core.rpc.ipc.exceptions.NoDiscordClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.UUID;

public abstract class Pipe {
	private static final Logger LOGGER = LoggerFactory.getLogger(Pipe.class);
	private static final int VERSION = 1;
	private final static String[] unixPaths = {"XDG_RUNTIME_DIR", "TMPDIR", "TMP", "TEMP"};
	private final static String[] unixFolderPaths = {"/snap.discord", "/app/com.discordapp.Discord"};
	final IPCClient ipcClient;
	private final HashMap<String, Callback> callbacks;
	PipeStatus status = PipeStatus.CONNECTING;
	IPCListener listener;
	private DiscordBuilder build;
	private User currentUser;

	Pipe(IPCClient ipcClient, HashMap<String, Callback> callbacks) {
		this.ipcClient = ipcClient;
		this.callbacks = callbacks;
	}

	public static Pipe openPipe(IPCClient ipcClient, long clientId, HashMap<String, Callback> callbacks,
								DiscordBuilder... preferredOrder) throws NoDiscordClient {

		if (preferredOrder == null || preferredOrder.length == 0)
			preferredOrder = new DiscordBuilder[]{DiscordBuilder.ANY};

		Pipe pipe = null;

		Pipe[] open = new Pipe[DiscordBuilder.values().length];
		for (int i = 0; i < 10; i++) {
			String location = getPipeLocation(i);
			if (ipcClient.isDebugMode()) {
				ipcClient.getCurrentLogger(LOGGER).info(String.format("[DEBUG] Searching for IPC Pipe: \"%s\"", location));
			}

			try {
				File fileLocation = new File(location.replace("\\", "\\\\"));
				if (fileLocation.exists()) {
					if (ipcClient.isDebugMode()) {
						ipcClient.getCurrentLogger(LOGGER).info(String.format("[DEBUG] Found valid file, attempting connection to IPC: \"%s\"", location));
					}
					pipe = createPipe(ipcClient, callbacks, fileLocation);

					JsonObject finalObject = new JsonObject();

					finalObject.addProperty("v", VERSION);
					finalObject.addProperty("client_id", Long.toString(clientId));

					pipe.send(Packet.OpCode.HANDSHAKE, finalObject);

					Packet p = pipe.read();

					final JsonObject parsedData = p.getJson();
					final JsonObject data = parsedData.getAsJsonObject("data");
					final JsonObject userData = data.getAsJsonObject("user");

					pipe.build = DiscordBuilder.from(data
							.getAsJsonObject("config")
							.get("api_endpoint").getAsString());

					pipe.currentUser = new User(
							userData.getAsJsonPrimitive("username").getAsString(),
							userData.has("global_name") && userData.get("global_name").isJsonPrimitive() ? userData.getAsJsonPrimitive("global_name").getAsString() : null,
							userData.has("discriminator") && userData.get("discriminator").isJsonPrimitive() ? userData.getAsJsonPrimitive("discriminator").getAsString() : "0",
							Long.parseLong(userData.getAsJsonPrimitive("id").getAsString()),
							userData.has("avatar") && userData.get("avatar").isJsonPrimitive() ? userData.getAsJsonPrimitive("avatar").getAsString() : null
					);

					if (ipcClient.isDebugMode()) {
						ipcClient.getCurrentLogger(LOGGER).info(String.format("[DEBUG] Found a valid client (%s) with packet: %s", pipe.build.name(), p));
						ipcClient.getCurrentLogger(LOGGER).info(String.format("[DEBUG] Found a valid user (%s) with id: %s", pipe.currentUser.getName(), pipe.currentUser.getId()));
					}

					if (pipe.build == preferredOrder[0] || DiscordBuilder.ANY == preferredOrder[0]) {
						if (ipcClient.isDebugMode()) {
							ipcClient.getCurrentLogger(LOGGER).info(String.format("[DEBUG] Found preferred client: %s", pipe.build.name()));
						}
						break;
					}

					open[pipe.build.ordinal()] = pipe;
					open[DiscordBuilder.ANY.ordinal()] = pipe;

					pipe.build = null;
					pipe = null;
				} else {
					if (ipcClient.isDebugMode()) {
						ipcClient.getCurrentLogger(LOGGER).info(String.format("[DEBUG] Unable to locate IPC Pipe: \"%s\"", location));
					}
				}
			} catch (IOException | JsonParseException ex) {
				pipe = null;
			}
		}

		if (pipe == null) {
			for (int i = 1; i < preferredOrder.length; i++) {
				DiscordBuilder cb = preferredOrder[i];
				if (ipcClient.isDebugMode()) {
					ipcClient.getCurrentLogger(LOGGER).info(String.format("[DEBUG] Looking for client build: %s", cb.name()));
				}

				if (open[cb.ordinal()] != null) {
					pipe = open[cb.ordinal()];
					open[cb.ordinal()] = null;
					if (cb == DiscordBuilder.ANY)
					{
						for (int k = 0; k < open.length; k++) {
							if (open[k] == pipe) {
								pipe.build = DiscordBuilder.values()[k];
								open[k] = null;
							}
						}
					} else pipe.build = cb;

					if (ipcClient.isDebugMode()) {
						ipcClient.getCurrentLogger(LOGGER).info(String.format("[DEBUG] Found preferred client: %s", pipe.build.name()));
					}
					break;
				}
			}
			if (pipe == null) {
				throw new NoDiscordClient();
			}
		}
		for (int i = 0; i < open.length; i++) {
			if (i == DiscordBuilder.ANY.ordinal())
				continue;
			if (open[i] != null) {
				try {
					open[i].close();
				} catch (IOException ex) {
					if (ipcClient.isDebugMode()) {
						ipcClient.getCurrentLogger(LOGGER).info(String.format("[DEBUG] Failed to close an open IPC pipe: %s", ex));
					}
				}
			}
		}

		pipe.status = PipeStatus.CONNECTED;

		return pipe;
	}

	private static Pipe createPipe(IPCClient ipcClient, HashMap<String, Callback> callbacks, File location) {
		String osName = System.getProperty("os.name").toLowerCase();

		if (osName.contains("win")) {
			return new WindowsPipe(ipcClient, callbacks, location);
		} else if (osName.contains("linux") || osName.contains("mac")) {
			try {
				return osName.contains("mac") ? new MacPipe(ipcClient, callbacks, location) : new UnixPipe(ipcClient, callbacks, location);
			} catch (IOException e) {
				throw new RuntimeException("NekoUI > Unable to create MacOS/Unix Pipe", e);
			}
		} else {
			throw new RuntimeException("NekoUI > Unsupported OS: " + osName);
		}
	}

	private static String generateNonce() {
		return UUID.randomUUID().toString();
	}

	@SuppressWarnings("ConstantConditions")
	private static String getPipeLocation(int index) {
		String tmpPath = null, pipePath = "discord-ipc-" + index;
		if (System.getProperty("os.name").contains("Win"))
			return "\\\\?\\pipe\\" + pipePath;
		for (String str : unixPaths) {
			tmpPath = System.getenv(str);
			if (tmpPath != null)
				break;
		}
		if (tmpPath == null) {
			tmpPath = "/tmp";
		}
		for (String str : unixFolderPaths) {
			String folderPath = tmpPath + str;
			File folderFile = new File(folderPath);
			if (folderFile.exists() && folderFile.isDirectory() && folderFile.list().length > 0) {
				tmpPath = folderPath;
				break;
			}
		}
		return tmpPath + "/" + pipePath;
	}

	public void send(Packet.OpCode op, JsonObject data, Callback callback) {
		try {
			String nonce = generateNonce();
			data.addProperty("nonce", nonce);
			Packet p = new Packet(op, data, ipcClient.getEncoding());
			if (callback != null && !callback.isEmpty())
				callbacks.put(nonce, callback);
			write(p.toBytes());
			if (ipcClient.isDebugMode()) {
				ipcClient.getCurrentLogger(LOGGER).info(String.format("[DEBUG] Sent packet: %s", p.toDecodedString()));
			}

			if (listener != null)
				listener.onPacketSent(ipcClient, p);
		} catch (IOException ex) {
			ipcClient.getCurrentLogger(LOGGER).error("NekoUI > Encountered an IOException while sending a packet and disconnected!");
			status = PipeStatus.DISCONNECTED;
		}
	}

	public void send(Packet.OpCode op, JsonObject data) {
		send(op, data, null);
	}

	@SuppressWarnings("deprecation")
	public Packet receive(Packet.OpCode op, byte[] data) {
		JsonObject packetData = new JsonParser().parse(new String(data)).getAsJsonObject();
		Packet p = new Packet(op, packetData, ipcClient.getEncoding());

		if (ipcClient.isDebugMode()) {
			ipcClient.getCurrentLogger(LOGGER).info(String.format("[DEBUG] Received packet: %s", p));
		}

		if (listener != null)
			listener.onPacketReceived(ipcClient, p);
		return p;
	}

	public abstract Packet read() throws IOException, JsonParseException;

	public abstract void write(byte[] b) throws IOException;

	public abstract void registerApp(String applicationId, String command);

	public abstract void registerSteamGame(String applicationId, String steamId);

	public PipeStatus getStatus() {
		return status;
	}

	public void setStatus(PipeStatus status) {
		this.status = status;
	}

	public void setListener(IPCListener listener) {
		this.listener = listener;
	}

	public abstract void close() throws IOException;

	public DiscordBuilder getDiscordBuild() {
		return build;
	}

	public User getCurrentUser() {
		return currentUser;
	}
}

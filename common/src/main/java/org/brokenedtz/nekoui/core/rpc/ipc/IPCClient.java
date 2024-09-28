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
package org.brokenedtz.nekoui.core.rpc.ipc;

import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import org.brokenedtz.nekoui.core.rpc.ipc.entites.*;
import org.brokenedtz.nekoui.core.rpc.ipc.entites.Packet.OpCode;
import org.brokenedtz.nekoui.core.rpc.ipc.entites.pipe.PipeStatus;
import org.brokenedtz.nekoui.core.rpc.ipc.exceptions.NoDiscordClient;
import org.brokenedtz.nekoui.impl.Backoff;
import org.brokenedtz.nekoui.core.rpc.ipc.entites.pipe.Pipe;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.Closeable;
import java.io.IOException;
import java.lang.management.ManagementFactory;
import java.util.HashMap;
import java.util.Map;

public final class IPCClient implements Closeable {
	private static final Logger LOGGER = LoggerFactory.getLogger(IPCClient.class);
	private final Backoff RECONNECT_TIME_MS = new Backoff(500, 60 * 1000);
	private final long clientId;
	private final boolean autoRegister;
	private final HashMap<String, Callback> callbacks = new HashMap<>();
	private final String applicationId, optionalSteamId;
	private volatile Pipe pipe;
	private Logger forcedLogger = null;
	private IPCListener listener = null;
	private String encoding = "UTF-8";
	private long nextDelay = 0L;
	private boolean debugMode;
	private boolean verboseLogging;

	public IPCClient(long clientId, boolean debugMode, boolean verboseLogging, boolean autoRegister, String applicationId, String optionalSteamId) {
		this.clientId = clientId;
		this.debugMode = debugMode;
		this.verboseLogging = verboseLogging;
		this.applicationId = applicationId;
		this.autoRegister = autoRegister;
		this.optionalSteamId = optionalSteamId;
	}

	public IPCClient(long clientId, boolean debugMode, boolean verboseLogging, boolean autoRegister, String applicationId) {
		this(clientId, debugMode, verboseLogging, autoRegister, applicationId, null);
	}

	public IPCClient(long clientId, boolean debugMode, boolean verboseLogging) {
		this(clientId, debugMode, verboseLogging, false, null);
	}

	public IPCClient(long clientId, boolean debugMode, boolean autoRegister, String applicationId, String optionalSteamId) {
		this(clientId, debugMode, false, autoRegister, applicationId, optionalSteamId);
	}

	public IPCClient(long clientId, boolean debugMode, boolean autoRegister, String applicationId) {
		this(clientId, debugMode, autoRegister, applicationId, null);
	}

	public IPCClient(long clientId, boolean debugMode) {
		this(clientId, debugMode, false, null);
	}

	public IPCClient(long clientId, boolean autoRegister, String applicationId, String optionalSteamId) {
		this(clientId, false, autoRegister, applicationId, optionalSteamId);
	}

	public IPCClient(long clientId, boolean autoRegister, String applicationId) {
		this(clientId, autoRegister, applicationId, null);
	}

	public IPCClient(long clientId) {
		this(clientId, false, null);
	}

	private static int getPID() {
		String pr = ManagementFactory.getRuntimeMXBean().getName();
		return Integer.parseInt(pr.substring(0, pr.indexOf('@')));
	}

	public Logger getCurrentLogger(final Logger instance) {
		return forcedLogger != null ? forcedLogger : instance;
	}

	public void setForcedLogger(Logger forcedLogger) {
		this.forcedLogger = forcedLogger;
	}

	public void setListener(IPCListener listener) {
		this.listener = listener;
		if (pipe != null)
			pipe.setListener(listener);
	}

	public String getApplicationId() {
		return applicationId;
	}

	public String getOptionalSteamId() {
		return optionalSteamId;
	}

	public boolean isAutoRegister() {
		return autoRegister;
	}

	public String getEncoding() {
		return this.encoding;
	}

	public void setEncoding(final String encoding) {
		this.encoding = encoding;
	}

	public long getClientID() {
		return this.clientId;
	}

	public boolean isDebugMode() {
		return debugMode;
	}

	public void setDebugMode(boolean debugMode) {
		this.debugMode = debugMode;
	}

	public boolean isVerboseLogging() {
		return verboseLogging;
	}

	public void setVerboseLogging(boolean verboseLogging) {
		this.verboseLogging = verboseLogging;
	}

	@SuppressWarnings("BusyWait")
	public void connect(DiscordBuilder... preferredOrder) throws NoDiscordClient {
		checkConnected(false);
		long timeToConnect;
		while ((timeToConnect = nextDelay - System.currentTimeMillis()) > 0) {
			if (debugMode) {
				getCurrentLogger(LOGGER).info("[DEBUG] Attempting connection in: " + timeToConnect + "ms");
			}
			try {
				Thread.sleep(timeToConnect);
			} catch (InterruptedException ignored) {
			}
		}
		callbacks.clear();
		pipe = null;

		try {
			pipe = Pipe.openPipe(this, clientId, callbacks, preferredOrder);
		} catch (Exception ex) {
			updateReconnectTime();
			throw ex;
		}

		if (isAutoRegister()) {
			try {
				if (optionalSteamId != null && !optionalSteamId.isEmpty())
					this.registerSteamGame(getApplicationId(), optionalSteamId);
				else
					this.registerApp(getApplicationId(), null);
			} catch (Throwable ex) {
				if (debugMode) {
					getCurrentLogger(LOGGER).error("Unable to register application", ex);
				} else {
					getCurrentLogger(LOGGER).error("Unable to register application, enable debug mode for trace...");
				}
			}
		}

		if (debugMode) {
			getCurrentLogger(LOGGER).info("[DEBUG] Client is now connected and ready!");
		}

		if (listener != null) {
			listener.onReady(this);
			pipe.setListener(listener);
		}
		startReading();
	}

	public void sendRichPresence(RichPresence presence) {
		sendRichPresence(presence, null);
	}

	public void sendRichPresence(RichPresence presence, Callback callback) {
		checkConnected(true);

		if (debugMode) {
			getCurrentLogger(LOGGER).info("[DEBUG] Sending RichPresence to discord: " + presence.toDecodedJson(encoding));
		}

		// Setup and Send JsonObject Data Representing an RPC Update
		JsonObject finalObject = new JsonObject(),
				args = new JsonObject();

		finalObject.addProperty("cmd", "SET_ACTIVITY");

		args.addProperty("pid", getPID());
		args.add("activity", presence.toJson());

		finalObject.add("args", args);
		pipe.send(OpCode.FRAME, finalObject, callback);
	}

	public void registerSteamGame(String applicationId, String optionalSteamId) {
		if (this.pipe != null)
			this.pipe.registerSteamGame(applicationId, optionalSteamId);
	}

	public void registerApp(String applicationId, String command) {
		if (this.pipe != null)
			this.pipe.registerApp(applicationId, command);
	}

	public void subscribe(Event sub) {
		subscribe(sub, null);
	}

	public void subscribe(Event sub, Callback callback) {
		checkConnected(true);
		if (!sub.isSubscribable())
			throw new IllegalStateException("Cannot subscribe to " + sub + " event!");

		if (debugMode) {
			getCurrentLogger(LOGGER).info(String.format("[DEBUG] Subscribing to Event: %s", sub.name()));
		}

		JsonObject pipeData = new JsonObject();
		pipeData.addProperty("cmd", "SUBSCRIBE");
		pipeData.addProperty("evt", sub.name());

		pipe.send(OpCode.FRAME, pipeData, callback);
	}

	public void respondToJoinRequest(User user, ApprovalMode approvalMode, Callback callback) {
		checkConnected(true);

		if (user != null) {
			if (debugMode) {
				getCurrentLogger(LOGGER).info(String.format("[DEBUG] Sending response to %s as %s", user.getName(), approvalMode.name()));
			}

			JsonObject pipeData = new JsonObject();
			pipeData.addProperty("cmd", approvalMode == ApprovalMode.ACCEPT ? "SEND_ACTIVITY_JOIN_INVITE" : "CLOSE_ACTIVITY_JOIN_REQUEST");

			JsonObject args = new JsonObject();
			args.addProperty("user_id", user.getId());

			pipeData.add("args", args);

			pipe.send(OpCode.FRAME, pipeData, callback);
		}
	}

	public void respondToJoinRequest(User user, ApprovalMode approvalMode) {
		respondToJoinRequest(user, approvalMode, null);
	}

	public PipeStatus getStatus() {
		if (pipe == null) return PipeStatus.UNINITIALIZED;

		return pipe.getStatus();
	}

	@Override
	public void close() {
		checkConnected(true);

		try {
			pipe.close();
		} catch (IOException e) {
			if (debugMode) {
				getCurrentLogger(LOGGER).info(String.format("[DEBUG] Failed to close pipe: %s", e));
			}
		}
	}

	public DiscordBuilder getDiscordBuild() {
		if (pipe == null) return null;

		return pipe.getDiscordBuild();
	}

	public User getCurrentUser() {
		if (pipe == null) return null;

		return pipe.getCurrentUser();
	}

	private void checkConnected(boolean connected) {
		if (connected && getStatus() != PipeStatus.CONNECTED)
			throw new IllegalStateException(String.format("IPCClient (ID: %d) is not connected!", clientId));
		if (!connected && getStatus() == PipeStatus.CONNECTED)
			throw new IllegalStateException(String.format("IPCClient (ID: %d) is already connected!", clientId));
	}

	private void startReading() {
		final IPCClient localInstance = this;

		Thread readThread = new Thread(() -> IPCClient.this.readPipe(localInstance), "IPCClient-Reader");
		readThread.setDaemon(true);

		if (debugMode) {
			getCurrentLogger(LOGGER).info("[DEBUG] Starting IPCClient reading thread!");
		}
		readThread.start();
	}

	private void readPipe(final IPCClient instance) {
		try {
			Packet p;
			while ((p = pipe.read()).getOp() != OpCode.CLOSE) {
				JsonObject json = p.getJson();

				if (json != null) {
					Event event = Event.of(json.has("evt") && !json.get("evt").isJsonNull() ? json.getAsJsonPrimitive("evt").getAsString() : null);
					String nonce = json.has("nonce") && !json.get("nonce").isJsonNull() ? json.getAsJsonPrimitive("nonce").getAsString() : null;

					switch (event) {
						case NULL:
							if (nonce != null && callbacks.containsKey(nonce))
								callbacks.remove(nonce).succeed(p);
							break;

						case ERROR:
							if (nonce != null && callbacks.containsKey(nonce))
								callbacks.remove(nonce).fail(json.has("data") && json.getAsJsonObject("data").has("message") ? json.getAsJsonObject("data").getAsJsonObject("message").getAsString() : null);
							break;

						case ACTIVITY_JOIN:
							if (debugMode) {
								getCurrentLogger(LOGGER).info("[DEBUG] Reading thread received a 'join' event.");
							}
							break;

						case ACTIVITY_SPECTATE:
							if (debugMode) {
								getCurrentLogger(LOGGER).info("[DEBUG] Reading thread received a 'spectate' event.");
							}
							break;

						case ACTIVITY_JOIN_REQUEST:
							if (debugMode) {
								getCurrentLogger(LOGGER).info("[DEBUG] Reading thread received a 'join request' event.");
							}
							break;

						case UNKNOWN:
							if (debugMode) {
								getCurrentLogger(LOGGER).info("[DEBUG] Reading thread encountered an event with an unknown type: " +
										json.getAsJsonPrimitive("evt").getAsString());
							}
							break;
						default:
							break;
					}

					if (listener != null && json.has("cmd") && json.getAsJsonPrimitive("cmd").getAsString().equals("DISPATCH")) {
						try {
							JsonObject data = json.getAsJsonObject("data");
							switch (Event.of(json.getAsJsonPrimitive("evt").getAsString())) {
								case ACTIVITY_JOIN:
									listener.onActivityJoin(instance, data.getAsJsonPrimitive("secret").getAsString());
									break;

								case ACTIVITY_SPECTATE:
									listener.onActivitySpectate(instance, data.getAsJsonPrimitive("secret").getAsString());
									break;

								case ACTIVITY_JOIN_REQUEST:
									final JsonObject u = data.getAsJsonObject("user");
									final User user = new User(
											u.getAsJsonPrimitive("username").getAsString(),
											u.has("global_name") && u.get("global_name").isJsonPrimitive() ? u.getAsJsonPrimitive("global_name").getAsString() : null,
											u.has("discriminator") && u.get("discriminator").isJsonPrimitive() ? u.getAsJsonPrimitive("discriminator").getAsString() : "0",
											Long.parseLong(u.getAsJsonPrimitive("id").getAsString()),
											u.has("avatar") && u.get("avatar").isJsonPrimitive() ? u.getAsJsonPrimitive("avatar").getAsString() : null
									);
									listener.onActivityJoinRequest(instance, data.has("secret") ? data.getAsJsonObject("secret").getAsString() : null, user);
									break;
								default:
									break;
							}
						} catch (Exception e) {
							getCurrentLogger(LOGGER).error(String.format("Exception when handling event: %s", e));
						}
					}
				}
			}
			pipe.setStatus(PipeStatus.DISCONNECTED);
			if (listener != null)
				listener.onClose(instance, p.getJson());
		} catch (IOException | JsonParseException ex) {
			getCurrentLogger(LOGGER).error(String.format("Reading thread encountered an Exception: %s", ex));

			pipe.setStatus(PipeStatus.DISCONNECTED);
			if (listener != null) {
				RECONNECT_TIME_MS.reset();
				updateReconnectTime();
				listener.onDisconnect(instance, ex);
			}
		}
	}

	private void updateReconnectTime() {
		nextDelay = System.currentTimeMillis() + RECONNECT_TIME_MS.nextDelay();
	}

	public enum ApprovalMode {
		ACCEPT, DENY
	}

	public enum Event {
		NULL(false), // used for confirmation
		READY(false),
		ERROR(false),
		ACTIVITY_JOIN(true),
		ACTIVITY_SPECTATE(true),
		ACTIVITY_JOIN_REQUEST(true),
		UNKNOWN(false);

		private final boolean subscribable;

		Event(boolean subscribable) {
			this.subscribable = subscribable;
		}

		static Event of(String str) {
			if (str == null)
				return NULL;
			for (Event s : Event.values()) {
				if (s != UNKNOWN && s.name().equalsIgnoreCase(str))
					return s;
			}
			return UNKNOWN;
		}

		public boolean isSubscribable() {
			return subscribable;
		}
	}
}

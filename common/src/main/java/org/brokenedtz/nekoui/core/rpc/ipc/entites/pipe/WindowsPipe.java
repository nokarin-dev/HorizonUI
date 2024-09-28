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
import org.brokenedtz.nekoui.core.rpc.ipc.IPCClient;
import org.brokenedtz.nekoui.core.rpc.ipc.entites.Callback;
import org.brokenedtz.nekoui.core.rpc.ipc.entites.Packet;
import org.brokenedtz.nekoui.impl.WinRegistry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.util.HashMap;
import java.util.Objects;

public class WindowsPipe extends Pipe {
	private static final Logger LOGGER = LoggerFactory.getLogger(WindowsPipe.class);
	private static final Float javaSpec = Float.parseFloat(System.getProperty("java.specification.version"));
	private final int targetKey = WinRegistry.HKEY_CURRENT_USER;
	private final long targetLongKey = targetKey;
	public RandomAccessFile file;

	WindowsPipe(IPCClient ipcClient, HashMap<String, Callback> callbacks, File location) {
		super(ipcClient, callbacks);
		try {
			this.file = new RandomAccessFile(location, "rw");
		} catch (FileNotFoundException e) {
			throw new RuntimeException("NekoUI > Unable to access '" + location + "', check file permissions", e);
		}
	}

	@Override
	public void write(byte[] b) throws IOException {
		file.write(b);
	}

	@Override
	@SuppressWarnings("BusyWait")
	public Packet read() throws IOException, JsonParseException {
		while ((status == PipeStatus.CONNECTED || status == PipeStatus.CLOSING) && file.length() == 0) {
			try {
				Thread.sleep(50);
			} catch (InterruptedException ignored) {
			}
		}

		if (status == PipeStatus.DISCONNECTED)
			throw new IOException("Disconnected!");

		if (status == PipeStatus.CLOSED)
			return new Packet(Packet.OpCode.CLOSE, null, ipcClient.getEncoding());

		Packet.OpCode op = Packet.OpCode.values()[Integer.reverseBytes(file.readInt())];
		int len = Integer.reverseBytes(file.readInt());
		byte[] d = new byte[len];

		file.readFully(d);

		return receive(op, d);
	}

	@Override
	public void close() throws IOException {
		if (ipcClient.isDebugMode()) {
			ipcClient.getCurrentLogger(LOGGER).info("[DEBUG] Closing IPC pipe...");
		}

		status = PipeStatus.CLOSING;
		send(Packet.OpCode.CLOSE, new JsonObject());
		status = PipeStatus.CLOSED;
		file.close();
	}

	@SuppressWarnings("DuplicatedCode")
	@Override
	public void registerApp(String applicationId, String command) {
		String javaLibraryPath = System.getProperty("java.home");
		File javaExeFile = new File(javaLibraryPath.split(";")[0] + "/bin/java.exe");
		File javawExeFile = new File(javaLibraryPath.split(";")[0] + "/bin/javaw.exe");
		String javaExePath = javaExeFile.exists() ? javaExeFile.getAbsolutePath() : javawExeFile.exists() ? javawExeFile.getAbsolutePath() : null;

		if (javaExePath == null)
			throw new RuntimeException("NekoUI > Unable to find java path");

		String openCommand;

		openCommand = Objects.requireNonNullElse(command, javaExePath);

		String protocolName = "discord-" + applicationId;
		String protocolDescription = "URL:Run game " + applicationId + " protocol";
		String keyName = "Software\\Classes\\" + protocolName;
		String iconKeyName = keyName + "\\DefaultIcon";
		String commandKeyName = keyName + "\\shell\\open\\command";

		try {
			if (javaSpec >= 11) {
				WinRegistry.createKey(targetLongKey, keyName);
				WinRegistry.writeStringValue(targetLongKey, keyName, "", protocolDescription);
				WinRegistry.writeStringValue(targetLongKey, keyName, "URL Protocol", "\0");

				WinRegistry.createKey(targetLongKey, iconKeyName);
				WinRegistry.writeStringValue(targetLongKey, iconKeyName, "", javaExePath);

				WinRegistry.createKey(targetLongKey, commandKeyName);
				WinRegistry.writeStringValue(targetLongKey, commandKeyName, "", openCommand);
			} else {
				WinRegistry.createKey(targetKey, keyName);
				WinRegistry.writeStringValue(targetKey, keyName, "", protocolDescription);
				WinRegistry.writeStringValue(targetKey, keyName, "URL Protocol", "\0");

				WinRegistry.createKey(targetKey, iconKeyName);
				WinRegistry.writeStringValue(targetKey, iconKeyName, "", javaExePath);

				WinRegistry.createKey(targetKey, commandKeyName);
				WinRegistry.writeStringValue(targetKey, commandKeyName, "", openCommand);
			}
		} catch (Throwable ex) {
			throw new RuntimeException("NekoUI > Unable to modify Discord registry keys", ex);
		}
	}

	@Override
	public void registerSteamGame(String applicationId, String steamId) {
		try {
			String steamPath;
			if (javaSpec >= 11) {
				steamPath = WinRegistry.readString(targetLongKey, "Software\\\\Valve\\\\Steam", "SteamExe");
			} else {
				steamPath = WinRegistry.readString(targetKey, "Software\\\\Valve\\\\Steam", "SteamExe");
			}
			if (steamPath == null)
				throw new RuntimeException("NekoUI > Steam exe path not found");

			steamPath = steamPath.replaceAll("/", "\\");

			String command = "\"" + steamPath + "\" steam://rungameid/" + steamId;

			this.registerApp(applicationId, command);
		} catch (Exception ex) {
			throw new RuntimeException("NekoUI > Unable to register Steam game", ex);
		}
	}
}

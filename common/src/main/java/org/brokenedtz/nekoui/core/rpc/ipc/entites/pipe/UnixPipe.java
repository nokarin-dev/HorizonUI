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
import org.newsclub.net.unix.AFUNIXSocket;
import org.newsclub.net.unix.AFUNIXSocketAddress;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.HashMap;

public class UnixPipe extends Pipe {
	private static final Logger LOGGER = LoggerFactory.getLogger(UnixPipe.class);
	private final AFUNIXSocket socket;

	UnixPipe(IPCClient ipcClient, HashMap<String, Callback> callbacks, File location) throws IOException {
		super(ipcClient, callbacks);

		socket = AFUNIXSocket.newInstance();
		socket.connect(AFUNIXSocketAddress.of(location));
	}

	@Override
	@SuppressWarnings("BusyWait")
	public Packet read() throws IOException, JsonParseException {
		InputStream is = socket.getInputStream();

		while ((status == PipeStatus.CONNECTED || status == PipeStatus.CLOSING) && is.available() == 0) {
			try {
				Thread.sleep(50);
			} catch (InterruptedException ignored) {
			}
		}

		if (status == PipeStatus.DISCONNECTED)
			throw new IOException("Disconnected!");

		if (status == PipeStatus.CLOSED)
			return new Packet(Packet.OpCode.CLOSE, null, ipcClient.getEncoding());

		byte[] d = new byte[8];
		int readResult = is.read(d);
		ByteBuffer bb = ByteBuffer.wrap(d);

		if (ipcClient.isDebugMode() && ipcClient.isVerboseLogging()) {
			ipcClient.getCurrentLogger(LOGGER).info(String.format("[DEBUG] Read Byte Data: %s with result %s", new String(d), readResult));
		}

		Packet.OpCode op = Packet.OpCode.values()[Integer.reverseBytes(bb.getInt())];
		d = new byte[Integer.reverseBytes(bb.getInt())];

		int reversedResult = is.read(d);

		if (ipcClient.isDebugMode() && ipcClient.isVerboseLogging()) {
			ipcClient.getCurrentLogger(LOGGER).info(String.format("[DEBUG] Read Reversed Byte Data: %s with result %s", new String(d), reversedResult));
		}

		return receive(op, d);
	}

	@Override
	public void write(byte[] b) throws IOException {
		socket.getOutputStream().write(b);
	}

	@Override
	public void close() throws IOException {
		if (ipcClient.isDebugMode()) {
			ipcClient.getCurrentLogger(LOGGER).info("[DEBUG] Closing IPC pipe...");
		}

		status = PipeStatus.CLOSING;
		send(Packet.OpCode.CLOSE, new JsonObject());
		status = PipeStatus.CLOSED;
		socket.close();
	}

	public boolean mkdir(String path) {
		File file = new File(path);

		return file.exists() && file.isDirectory() || file.mkdir();
	}

	@Override
	public void registerApp(String applicationId, String command) {
		String home = System.getenv("HOME");

		if (home == null)
			throw new RuntimeException("NekoUI > Unable to find user HOME directory");

		if (command == null) {
			try {
				command = Files.readSymbolicLink(Paths.get("/proc/self/exe")).toString();
			} catch (Exception ex) {
				throw new RuntimeException("NekoUI > Unable to get current exe path from /proc/self/exe", ex);
			}
		}

		String desktopFile =
				"[Desktop Entry]\n" +
						"Name=Game " + applicationId + "\n" +
						"Exec=" + command + " %%u\n" +
						"Type=Application\n" +
						"NoDisplay=true\n" +
						"Categories=Discord;Games;\n" +
						"MimeType=x-scheme-handler/discord-" + applicationId + ";\n";

		String desktopFileName = "/discord-" + applicationId + ".desktop";
		String desktopFilePath = home + "/.local";

		if (this.mkdir(desktopFilePath))
			ipcClient.getCurrentLogger(LOGGER).warn("[DEBUG] Failed to create directory '" + desktopFilePath + "', may already exist");

		desktopFilePath += "/share";

		if (this.mkdir(desktopFilePath))
			ipcClient.getCurrentLogger(LOGGER).warn("[DEBUG] Failed to create directory '" + desktopFilePath + "', may already exist");

		desktopFilePath += "/applications";

		if (this.mkdir(desktopFilePath))
			ipcClient.getCurrentLogger(LOGGER).warn("[DEBUG] Failed to create directory '" + desktopFilePath + "', may already exist");

		desktopFilePath += desktopFileName;

		try (FileWriter fileWriter = new FileWriter(desktopFilePath)) {
			fileWriter.write(desktopFile);
		} catch (Exception ex) {
			throw new RuntimeException("NekoUI > Failed to write desktop info into '" + desktopFilePath + "'");
		}

		String xdgMimeCommand = "xdg-mime default discord-" + applicationId + ".desktop x-scheme-handler/discord-" + applicationId;

		try {
			ProcessBuilder processBuilder = new ProcessBuilder(xdgMimeCommand.split(" "));
			processBuilder.environment();
			int result = processBuilder.start().waitFor();
			if (result < 0)
				throw new Exception("xdg-mime returned " + result);
		} catch (Exception ex) {
			throw new RuntimeException("NekoUI > Failed to register mime handler", ex);
		}
	}

	@Override
	public void registerSteamGame(String applicationId, String steamId) {
		this.registerApp(applicationId, "xdg-open steam://rungameid/" + steamId);
	}
}

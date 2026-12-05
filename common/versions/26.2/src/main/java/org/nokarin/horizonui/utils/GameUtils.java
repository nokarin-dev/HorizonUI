/**
 * Copyright © 2026 nokarin. All Rights Reserved.
 * <p>
 * HorizonUI Source Available License. The terms are in the LICENSE file.
 * You may read this file and submit a contribution to the official repository.
 * You may not redistribute, rebrand, or publish a copy of this code.
 */
package org.nokarin.horizonui.utils;

import net.minecraft.client.Minecraft;
import net.minecraft.client.User;
import net.minecraft.client.gui.screens.LoadingOverlay;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.world.entity.player.Player;

public class GameUtils {
	public static Minecraft getMinecraft() {
		return ModUtils.getMinecraft();
	}

	public static Player getPlayer() {
		return WorldUtils.getPlayer(getMinecraft());
	}

	public static User getSession(final Minecraft client) {
		return client != null ? client.getUser() : null;
	}

	public static User getSession() {
		return getSession(getMinecraft());
	}

	public static String getUsername(final Minecraft client) {
		return getSession(client).getName();
	}

	public static String getUsername() {
		return getUsername(getMinecraft());
	}

	public static String getUuid(final Minecraft client) {
		return getSession(client).getProfileId().toString();
	}

	public static String getUuid() {
		return getUuid(getMinecraft());
	}

	public static Screen getCurrentScreen(final Minecraft client) {
		return client != null ? client.gui.screen() : null;
	}

	public static Screen getCurrentScreen() {
		return getCurrentScreen(getMinecraft());
	}

	public static boolean isFocused(final Minecraft client) {
		final Screen screen = getCurrentScreen(client);
		return screen != null && (screen.getFocused() != null || WorldUtils.getPlayer(client) != null);
	}

	public static boolean isFocused() {
		return isFocused(getMinecraft());
	}

	public static boolean isLoaded(final Minecraft client) {
		return (getCurrentScreen(client) != null && !(client.gui.overlay() instanceof LoadingOverlay)) || WorldUtils.getPlayer(client) != null;
	}

	public static boolean isLoaded() {
		return isLoaded(getMinecraft());
	}
}

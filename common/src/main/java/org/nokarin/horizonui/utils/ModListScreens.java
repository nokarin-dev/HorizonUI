/**
 * Copyright © 2026 nokarin. All Rights Reserved.
 * <p>
 * HorizonUI Source Available License. The terms are in the LICENSE file.
 * You may read this file and submit a contribution to the official repository.
 * You may not redistribute, rebrand, or publish a copy of this code.
 */
package org.nokarin.horizonui.utils;

import net.minecraft.client.gui.screens.Screen;

import java.util.logging.Logger;

public final class ModListScreens {
	private static final Logger LOG = Logger.getLogger("HorizonUI");
	private static final String[] BETTER_MOD_LIST = {
			"com.terraformersmc.modmenu.gui.ModsScreen",
			"com.terraformersmc.mod_menu.gui.ModsScreen"
	};
	private static boolean loggedBetterModListFailure;

	private ModListScreens() {
	}

	public static Screen betterModList(Screen parent) {
		for (String className : BETTER_MOD_LIST) {
			Screen screen = construct(className, parent);
			if (screen != null) {
				return screen;
			}
		}
		return null;
	}

	// 26.2 moved ModListScreen; older NeoForge still uses the previous package
	public static Screen neoForge(Screen parent) {
		Screen modern = open("net.neoforged.neoforge.client.gui.modlist.ModListScreen", parent);
		if (modern != null) {
			return modern;
		}
		Screen legacy = open("net.neoforged.neoforge.client.gui.ModListScreen", parent);
		if (legacy != null) {
			return legacy;
		}
		throw new IllegalStateException("NeoForge mod list unavailable");
	}

	private static Screen open(String className, Screen parent) {
		try {
			Class<?> type = Class.forName(className, false, ModListScreens.class.getClassLoader());
			try {
				Object created = type.getMethod("create", Screen.class).invoke(null, parent);
				if (created instanceof Screen screen) {
					return screen;
				}
			} catch (NoSuchMethodException ignored) {
				Object created = type.getConstructor(Screen.class).newInstance(parent);
				if (created instanceof Screen screen) {
					return screen;
				}
			}
		} catch (ClassNotFoundException ignored) {
			return null;
		} catch (ReflectiveOperationException | LinkageError e) {
			throw new IllegalStateException("NeoForge mod list unavailable", e);
		}
		throw new IllegalStateException("NeoForge mod list unavailable");
	}

	private static Screen construct(String className, Screen parent) {
		try {
			Class<?> type = Class.forName(className, false, ModListScreens.class.getClassLoader());
			Object created = type.getConstructor(Screen.class).newInstance(parent);
			if (created instanceof Screen screen) {
				return screen;
			}
		} catch (ClassNotFoundException ignored) {
			return null;
		} catch (ReflectiveOperationException | LinkageError e) {
			if (!loggedBetterModListFailure) {
				loggedBetterModListFailure = true;
				LOG.warning("Better ModList screen skipped: " + e);
			}
		}
		return null;
	}
}

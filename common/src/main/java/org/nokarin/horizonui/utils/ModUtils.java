/**
 * Copyright © 2026 nokarin. All Rights Reserved.
 * <p>
 * HorizonUI Source Available License. The terms are in the LICENSE file.
 * You may read this file and submit a contribution to the official repository.
 * You may not redistribute, rebrand, or publish a copy of this code.
 */
package org.nokarin.horizonui.utils;

import net.minecraft.client.Minecraft;

import java.util.function.Supplier;

public class ModUtils {
	private static final Supplier<Minecraft> INSTANCE_GETTER = Minecraft::getInstance;

	public static Supplier<Minecraft> getMinecraftSupplier() {
		return INSTANCE_GETTER;
	}

	public static Minecraft getMinecraft() {
		return getMinecraftSupplier().get();
	}

	public static boolean isModLoaded(String modId) {
		try {
			Class<?> fabricLoader = Class.forName("net.fabricmc.loader.api.FabricLoader");
			Object instance = fabricLoader.getMethod("getInstance").invoke(null);
			return (boolean) fabricLoader.getMethod("isModLoaded", String.class).invoke(instance, modId);
		} catch (ClassNotFoundException ignored) {
		} catch (ReflectiveOperationException ignored) {
		}

		// Forge (26.x uses static ModList.isLoaded; older versions use ModList.get().isLoaded)
		Boolean forgeLoaded = invokeModListIsLoaded("net.minecraftforge.fml.ModList", modId);
		if (forgeLoaded != null) {
			return forgeLoaded;
		}

		Boolean neoForgeLoaded = invokeModListIsLoaded("net.neoforged.fml.ModList", modId);
		if (neoForgeLoaded != null) {
			return neoForgeLoaded;
		}

		return false;
	}

	private static Boolean invokeModListIsLoaded(String className, String modId) {
		try {
			Class<?> modList = Class.forName(className);
			try {
				modList.getMethod("get");
				Object instance = modList.getMethod("get").invoke(null);
				return (boolean) modList.getMethod("isLoaded", String.class).invoke(instance, modId);
			} catch (NoSuchMethodException ignored) {
				return (boolean) modList.getMethod("isLoaded", String.class).invoke(null, modId);
			}
		} catch (ClassNotFoundException ignored) {
			return null;
		} catch (ReflectiveOperationException ignored) {
			return null;
		}
	}
}

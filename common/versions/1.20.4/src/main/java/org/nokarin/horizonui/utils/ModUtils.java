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
}

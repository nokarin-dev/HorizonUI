/**
 * Copyright © 2026 nokarin. All Rights Reserved.
 * <p>
 * HorizonUI Source Available License. The terms are in the LICENSE file.
 * You may read this file and submit a contribution to the official repository.
 * You may not redistribute, rebrand, or publish a copy of this code.
 */
package org.nokarin.horizonui.utils;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

public class WorldUtils {
	public static Player getPlayer(final Minecraft client) {
		return client != null ? client.player : null;
	}

	public static Level getWorld(final Minecraft client) {
		return client != null ? client.level : null;
	}
}

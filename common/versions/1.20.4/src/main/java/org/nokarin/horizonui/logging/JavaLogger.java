/**
 * Copyright © 2026 nokarin. All Rights Reserved.
 * <p>
 * HorizonUI Source Available License. The terms are in the LICENSE file.
 * You may read this file and submit a contribution to the official repository.
 * You may not redistribute, rebrand, or publish a copy of this code.
 */
package org.nokarin.horizonui.logging;

import org.nokarin.horizonui.utils.FileUtils;

import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;

import java.util.logging.Logger;

@SuppressFBWarnings("EI_EXPOSE_REP")
public class JavaLogger extends LoggingImpl {
	private final Logger logInstance;

	public JavaLogger(final String loggerName, final boolean debug) {
		super(loggerName, debug);

		Logger logger = null;
		try {
			logger = (Logger) FileUtils.loadClass("net.minecraft.src.ModLoader", "ModLoader")
					.getDeclaredMethod("getLogger").invoke(null);
			if (logger != null) {
				this.appendName = true;
			}
		} catch (Throwable ignored) {
		}
		this.logInstance = logger != null ? logger : Logger.getLogger(loggerName);
	}

	public JavaLogger(final String loggerName) {
		this(loggerName, false);
	}

	public Logger getLogInstance() {
		return logInstance;
	}

	@Override
	public void error(final String logMessage, Object... logArguments) {
		getLogInstance().severe(
				parse(logMessage, logArguments)
		);
	}

	@Override
	public void warn(final String logMessage, Object... logArguments) {
		getLogInstance().warning(
				parse(logMessage, logArguments)
		);
	}

	@Override
	public void info(final String logMessage, Object... logArguments) {
		getLogInstance().info(
				parse(logMessage, logArguments)
		);
	}
}

/**
 * Copyright © 2026 nokarin. All Rights Reserved.
 * <p>
 * HorizonUI Source Available License. The terms are in the LICENSE file.
 * You may read this file and submit a contribution to the official repository.
 * You may not redistribute, rebrand, or publish a copy of this code.
 */
package org.nokarin.horizonui.logging;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class ApacheLogger extends LoggingImpl {
	private final Logger logInstance;

	public ApacheLogger(final String loggerName, final boolean debug) {
		super(loggerName, debug);
		this.logInstance = LogManager.getLogger(loggerName);
	}

	public ApacheLogger(final String loggerName) {
		this(loggerName, false);
	}

	public Logger getLogInstance() {
		return logInstance;
	}

	@Override
	public void error(final String logMessage, Object... logArguments) {
		getLogInstance().error(
				parse(logMessage, logArguments)
		);
	}

	@Override
	public void warn(final String logMessage, Object... logArguments) {
		getLogInstance().warn(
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

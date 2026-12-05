/**
 * Copyright © 2026 nokarin. All Rights Reserved.
 * <p>
 * HorizonUI Source Available License. The terms are in the LICENSE file.
 * You may read this file and submit a contribution to the official repository.
 * You may not redistribute, rebrand, or publish a copy of this code.
 */
package org.nokarin.horizonui.logging;

import org.nokarin.horizonui.utils.StringUtils;

import java.util.List;

public abstract class LoggingImpl {
	private final String loggerName;
	boolean appendName;
	private boolean debugMode;

	public LoggingImpl(final String loggerName, final boolean debug, final boolean appendName) {
		this.loggerName = loggerName;
		this.debugMode = debug;
		this.appendName = appendName;
	}

	public LoggingImpl(final String loggerName, final boolean debug) {
		this(loggerName, debug, false);
	}

	public LoggingImpl(final String loggerName) {
		this(loggerName, false);
	}

	public boolean isDebugMode() {
		return debugMode;
	}

	public void setDebugMode(final boolean debugMode) {
		this.debugMode = debugMode;
	}

	public void error(final String logMessage, Object... logArguments) {
		throw new UnsupportedOperationException();
	}

	public void error(final String logMessage, Throwable ex) {
		error(logMessage + "\n" + StringUtils.getStackTrace(ex));
	}

	public void error(Throwable ex) {
		error(StringUtils.getStackTrace(ex));
	}

	public void warn(final String logMessage, Object... logArguments) {
		throw new UnsupportedOperationException();
	}

	public void warn(final String logMessage, Throwable ex) {
		warn(logMessage + "\n" + StringUtils.getStackTrace(ex));
	}

	public void warn(Throwable ex) {
		warn(StringUtils.getStackTrace(ex));
	}

	public void info(final String logMessage, Object... logArguments) {
		throw new UnsupportedOperationException();
	}

	public void info(final String logMessage, Throwable ex) {
		info(logMessage + "\n" + StringUtils.getStackTrace(ex));
	}

	public void info(Throwable ex) {
		info(StringUtils.getStackTrace(ex));
	}

	public void debugInfo(final String logMessage, Object... logArguments) {
		if (isDebugMode()) {
			info("[ HorizonUI ] - [DEBUG] " + logMessage, logArguments);
		}
	}

	public void debugInfo(final String logMessage, Throwable ex) {
		debugInfo(logMessage + "\n" + StringUtils.getStackTrace(ex));
	}

	public void debugInfo(Throwable ex) {
		debugInfo(StringUtils.getStackTrace(ex));
	}

	public void debugWarn(final String logMessage, Object... logArguments) {
		if (isDebugMode()) {
			warn("[ HorizonUI ] - [DEBUG] " + logMessage, logArguments);
		}
	}

	public void debugWarn(final String logMessage, Throwable ex) {
		debugWarn(logMessage + "\n" + StringUtils.getStackTrace(ex));
	}

	public void debugWarn(Throwable ex) {
		debugWarn(StringUtils.getStackTrace(ex));
	}

	public void debugError(final String logMessage, Object... logArguments) {
		if (isDebugMode()) {
			error("[ HorizonUI ] - [DEBUG] " + logMessage, logArguments);
		}
	}

	public void debugError(final String logMessage, Throwable ex) {
		debugError(logMessage + "\n" + StringUtils.getStackTrace(ex));
	}

	public void debugError(Throwable ex) {
		debugError(StringUtils.getStackTrace(ex));
	}

	public String parse(final String message, Object... args) {
		final String prefix = appendName ? (loggerName + ": ") : "";
		if (args == null || args.length == 0) {
			return prefix + StringUtils.normalize(message);
		}

		try {
			return prefix + StringUtils.normalize(String.format(message, args));
		} catch (Exception e) {
			return prefix + "[Log Format Error] " + message;
		}
	}

	public void printStackTrace(final Throwable ex, final boolean showLogging, final String prefix, final String verbosePrefix, final Appendable... outputs) {
		final List<String> splitEx = StringUtils.splitTextByNewLine(
				StringUtils.getStackTrace(ex)
		);

		if (outputs != null) {
			for (Appendable output : outputs) {
				if (output != null) {
					try {
						if (showLogging) {
							for (String line : splitEx) {
								line = line.replace("\t", StringUtils.TAB_SPACE);
								output.append(line).append('\n');
							}
						} else {
							output.append(splitEx.getFirst()).append('\n');
							if (splitEx.size() > 1) {
								output.append('\n').append(verbosePrefix).append('\n');
							}
						}
					} catch (Exception ignored) {
					}
				}
			}
		}

		if (showLogging) {
			error(prefix);
			error(ex);
		} else {
			error("%1$s \"%2$s\"", prefix, splitEx.getFirst());
			if (splitEx.size() > 1) {
				error(verbosePrefix);
			}
		}
	}

	public void printStackTrace(final Throwable ex, final String prefix, final String verbosePrefix, final Appendable... outputs) {
		printStackTrace(ex, isDebugMode(), prefix, verbosePrefix, outputs);
	}
}

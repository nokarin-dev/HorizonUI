/**
 * All Rights Reserved
 * <p>
 * Copyright © 2025 by nokarin. All Rights Reserved.
 * <p>
 * Note: This license is based on common principles of “All Rights Reserved” and designed to be clear and understandable for community modding use. While not written by a legal professional, it outlines specific usage terms intended to protect the integrity of the NekoUI project.
 * <p>
 * ---
 * <p>
 * TERMS AND CONDITIONS FOR USE, REPRODUCTION, AND DISTRIBUTION
 * <p>
 * 1. Definitions:
 *    - "Author" refers to nokarin.
 *    - "Project" refers to the NekoUI project, including all associated source code, assets, and documentation.
 *    - "You" or "Your" refers to any individual or entity using the Project under this License.
 *    - "Background Assets" refers to visual background files (static or animated) supported by the Project via external resource packs.
 * <p>
 * 2. Grant of License:
 *    You are granted a personal, non-exclusive, non-transferable, and revocable license to use the Project strictly for **non-commercial** and **personal** purposes only, subject to the terms of this License.
 * <p>
 * 3. Restrictions:
 *    You May NOT:
 *    a. Sell, license, rent, or otherwise commercialize the Project or any modifications of it;
 *    b. Modify, decompile, reverse engineer, adapt, or create derivative works based on the Project (excluding Background Assets);
 *    c. Remove or alter any copyright notices;
 *    d. Redistribute the Project in any form except through official links as stated in Section 13;
 *    e. Use monetized links (e.g., ad shorteners, paid mirrors) to distribute the Project;
 *    f. Use the Project in any way that is unlawful, misleading, or harmful to the community or the Author.
 * <p>
 * 4. Non-Commercial Use:
 *    The Project is intended for free, non-commercial use. Monetization (such as ads, subscriptions, or paid access) that relies directly on the Project is not allowed unless explicitly permitted in writing.
 * <p>
 * 5. No Affiliation Disclaimer:
 *    NekoUI is an independent project and is not affiliated with, endorsed by, or associated with any third-party company, game, or brand. Any external background assets used or created by users remain their own responsibility.
 * <p>
 * 6. Ownership:
 *    All rights, title, and interest in the Project remain with the Author. This License grants usage rights only—it does not transfer ownership of the Project or any part thereof.
 * <p>
 * 7. Termination:
 *    This License remains valid only while You comply with its terms. If You violate any part of it (such as by redistributing or modifying the Project without permission), Your license will be considered **revoked immediately**. You must cease all use and delete all copies of the Project. Continued use or distribution after termination may result in takedown requests or legal action via platforms or applicable law. The Author may take appropriate action to enforce this.
 * <p>
 * 8. Disclaimer of Warranties:
 *    The Project is provided "AS IS" without warranty of any kind. The Author makes no guarantees of performance, stability, or fitness for any purpose.
 * <p>
 * 9. Limitation of Liability:
 *    The Author shall not be held liable for any damages (including data loss, system failure, or other consequences) resulting from the use of the Project.
 * <p>
 * 10. Governing Law:
 *    This Agreement is governed by the applicable laws of the Author's country (Indonesia) or the user’s local jurisdiction where appropriate.
 *    Legal disputes may be addressed through the terms of service of the hosting platform (e.g., Modrinth, CurseForge).
 * <p>
 * 11. Entire Agreement:
 *    This document constitutes the entire License agreement between You and the Author regarding the use of the Project.
 * <p>
 * 12. Changes to this Agreement:
 *    The Author reserves the right to update this License. Material changes will be announced at least 30 days in advance on official channels.
 * <p>
 * 13. Attribution and Sharing Guidelines:
 *    a. You may show the Project in videos, livestreams, or screenshots, as long as the Project is not the main monetized content.
 *    b. You may share the Project only by linking to the official pages (GitHub, Modrinth, CurseForge, etc.).
 *    c. Re-uploading the mod is prohibited unless authorized.
 *    d. Clear attribution to the Author ("nokarin") is required in any redistributable or public-facing content involving the Project.
 * <p>
 * 14. Contributor Exception
 *    This section applies only to the repository "NekoUI-Resources".
 * <p>
 *    a. You may contribute original assets to the `assets/` folder, such as translation files or UI variants.
 *    b. All contributions must be:
 *       - Free of third-party rights
 *       - Non-commercial
 *       - Compatible with the format and structure of the repository
 *    c. By submitting content, You agree that:
 *       - The Author has the right to use, modify, and publish your work as part of the Project
 *       - No compensation is owed beyond optional credit
 *    d. This section does **not** apply to the main NekoUI codebase or other repositories.
 * <p>
 * By using the Project, You acknowledge that You have read this Agreement, understand it, and agree to be bound by its terms and conditions.
 */
package org.nokarin.nekoui.logging;

import org.nokarin.nekoui.utils.StringUtils;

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
			info("[ NEKOUI ] - [DEBUG] " + logMessage, logArguments);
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
			warn("[ NEKOUI ] - [DEBUG] " + logMessage, logArguments);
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
			error("[ NEKOUI ] - [DEBUG] " + logMessage, logArguments);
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

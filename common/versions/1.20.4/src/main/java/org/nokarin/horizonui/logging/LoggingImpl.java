/**
 * All Rights Reserved
 * <p>
 * Copyright © 2025 by nokarin. All Rights Reserved.
 * <p>
 * TERMS AND CONDITIONS FOR USE, REPRODUCTION, AND DISTRIBUTION
 * <p>
 * 1. Definitions:
 *    - "Author" refers to nokarin.
 *    - "Project" refers to the HorizonUI project, including all associated source code, assets, and documentation.
 *    - "You" or "Your" refers to any individual or legal entity exercising permissions granted by this license.
 *    - "Background Assets" refers to visual background files (static or animated) used by the Project, whether bundled or provided separately via external resource packs.
 * <p>
 * 2. Grant of License:
 *    The Author grants You a personal, non-transferable, non-exclusive, revocable, limited license to use the Project strictly in accordance with the terms of this Agreement. You may use the Project for personal, non-commercial purposes only.
 * <p>
 * 3. Restrictions:
 *    You are explicitly restricted from all of the following:
 *    a. Selling, leasing, renting, licensing, sublicensing, distributing, or otherwise commercializing the Project or any derivative works thereof;
 *    b. Modifying, merging, adapting, translating, making derivative works of, or reverse engineering the Project, excluding Background Assets;
 *    c. Removing, altering, or obscuring any proprietary notices (including copyright or trademark notices) of the Author;
 *    d. Using the Project in any manner that could damage, disable, overburden, or impair the Project or interfere with any other party's use and enjoyment of the Project;
 *    e. Storing, archiving, or keeping copies of the Project, in part or in whole, beyond personal, non-commercial use as outlined above;
 *    f. Re-publishing, uploading, or making the Project available to the public in any form without following the Attribution and Sharing Guidelines (see Section 13).
 * <p>
 * 4. Non-Commercial Use:
 *    The Project is provided for non-commercial use only. You are not allowed to use the Project, or any part thereof, for any commercial purpose or for any financial gain, except as permitted in Section 13.
 * <p>
 * 5. No Affiliation Disclaimer:
 *    The Project is an independent creation and is not affiliated with, endorsed by, or associated with any third-party game, company, or brand. Any external assets (including custom backgrounds) created or used by users are the sole responsibility of their respective creators.
 * <p>
 * 6. Ownership:
 *    The Author retains all rights, title, and interest in and to the Project, including all intellectual property rights therein. This Agreement does not convey to You any rights of ownership in or related to the Project, but only a limited right of use as expressly set forth herein.
 * <p>
 * 7. Termination:
 *    This License remains in effect as long as You follow all terms stated herein. If You violate any part of this License — including but not limited to modifying or redistributing the Project without permission — Your right to use the Project will be considered terminated. You must then immediately stop using the Project and delete all copies in your possession. Continued use or public distribution of the Project after your rights have been terminated will be considered a violation of copyright law and may result in reporting or legal action. The Author reserves the right to take appropriate action if the License is violated.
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
 * 13. Attribution and Sharing Guidelines:
 *    a. You are allowed to use and display the Project (including in screenshots, videos, and livestreams) for content creation purposes such as YouTube videos, Twitch streams, or similar, as long as the content is not monetizing the Project directly (e.g., charging access to the mod or using the mod as the main revenue driver).
 *    b. Sharing the Project is permitted only if You share the original and official links to the Project (such as the official GitHub, Modrinth, CurseForge, or the official HorizonUI website).
 *    c. You are not allowed to share the Project using monetized links (such as ad shorteners or paid download mirrors).
 *    d. Any re-upload or redistribution must include clear attribution to the Author and must not misrepresent the source or author of the Project.
 * <p>
 * By using the Project, You acknowledge that You have read this Agreement, understand it, and agree to be bound by its terms and conditions.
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
			info("[  NEKOUI ] - [DEBUG] " + logMessage, logArguments);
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

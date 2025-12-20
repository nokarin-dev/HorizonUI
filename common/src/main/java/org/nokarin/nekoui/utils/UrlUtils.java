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
package org.nokarin.nekoui.utils;

import org.nokarin.nekoui.core.Constants;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URLConnection;
import java.nio.charset.Charset;
import java.util.stream.Collectors;
import java.util.zip.GZIPInputStream;

public class UrlUtils {
	private static final String USER_AGENT = Constants.APP_ID + "/" + Constants.VERSION_ID;
	private static final int MAX_HTTP_REDIRECTS = Integer.getInteger("http.maxRedirects", 20);
	private static final int HTTP_TIMEOUT_SECS = Integer.getInteger("http.timeoutSecs", 15);

	public static InputStream getURLStream(final URI url) throws Exception {
		if (OSUtils.JAVA_SPEC < 1.8f) {
			System.setProperty("https.protocols", "TLSv1.2");
		}

		URI currentUrl = url;
		for (int redirects = 0; redirects < MAX_HTTP_REDIRECTS; redirects++) {
			final URLConnection connection = url.toURL().openConnection();
			connection.addRequestProperty("Accept-Encoding", "gzip");
			connection.addRequestProperty("User-Agent", USER_AGENT);
			connection.setConnectTimeout(HTTP_TIMEOUT_SECS * 1000);
			if (connection instanceof HttpURLConnection huc) {
                huc.setInstanceFollowRedirects(false);
				final int responseCode = huc.getResponseCode();
				if (responseCode >= 300 && responseCode <= 399) {
					final String loc = huc.getHeaderField("Location");
					if (StringUtils.isNullOrEmpty(loc)) {
						throw new IOException("Got a 3xx response code but Location header was null while trying to fetch " + url);
					}
					currentUrl = new URI(currentUrl.toString());
					currentUrl.resolve(loc);
					continue;
				}
			}

			final String encoding = connection.getContentEncoding();
			final boolean isGzipEncoded = !StringUtils.isNullOrEmpty(encoding) && encoding.equals("gzip");
			if (isGzipEncoded) {
				return new GZIPInputStream(connection.getInputStream());
			} else {
				return connection.getInputStream();
			}
		}
		throw new IOException("Too many redirects while trying to fetch " + url);
	}

	public static String readerToString(final BufferedReader reader) throws Exception {
		final String response = reader.lines().collect(Collectors.joining("\n"));
		reader.close();
		return response;
	}

	public static String getURLText(final URI url, final String encoding) throws Exception {
		return readerToString(getURLReader(url, encoding));
	}
	public static String getURLText(final String url, final String encoding) throws Exception {
		return readerToString(getURLReader(url, encoding));
	}

	public static BufferedReader getURLReader(final String url, final String encoding) throws Exception {
		return getURLReader(new URI(url), encoding);
	}

	public static BufferedReader getURLReader(final URI url, final String encoding) throws Exception {
		return new BufferedReader(getURLStreamReader(url, encoding));
	}

	public static InputStreamReader getURLStreamReader(final URI url, final String encoding) throws Exception {
		return new InputStreamReader(getURLStream(url), Charset.forName(encoding));
	}
}

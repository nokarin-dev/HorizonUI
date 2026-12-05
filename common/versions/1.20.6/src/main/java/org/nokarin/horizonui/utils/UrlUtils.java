/**
 * Copyright © 2026 nokarin. All Rights Reserved.
 * <p>
 * HorizonUI Source Available License. The terms are in the LICENSE file.
 * You may read this file and submit a contribution to the official repository.
 * You may not redistribute, rebrand, or publish a copy of this code.
 */
package org.nokarin.horizonui.utils;

import org.nokarin.horizonui.core.Constants;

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

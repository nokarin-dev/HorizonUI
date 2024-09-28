/**
 * All Rights Reserved
 * <p>
 * Copyright © 2024 by SIT Community. All Rights Reserved.
 * <p>
 * TERMS AND CONDITIONS FOR USE, REPRODUCTION, AND DISTRIBUTION
 * <p>
 * 1. Definitions:
 *    - "Author" refers to brokenedtz.
 *    - "Project" refers to the NekoUI project, including all associated source code, assets, and documentation.
 *    - "You" or "Your" refers to any individual or legal entity exercising permissions granted by this license.
 * <p>
 * 2. Grant of License:
 *    The Author grants You a personal, non-transferable, non-exclusive, revocable, limited license to use the Project strictly in accordance with the terms of this Agreement. You may use the Project for personal, non-commercial purposes only.
 * <p>
 * 3. Restrictions:
 *    You are explicitly restricted from all of the following:
 *    a. Selling, leasing, renting, licensing, sublicensing, distributing, or otherwise commercializing the Project or any derivative works thereof;
 *    b. Publicly displaying, performing, or broadcasting the Project;
 *    c. Modifying, merging, adapting, translating, making derivative works of, or reverse engineering the Project;
 *    d. Removing, altering, or obscuring any proprietary notices (including copyright or trademark notices) of the Author;
 *    e. Using the Project in any manner that could damage, disable, overburden, or impair the Project or interfere with any other party's use and enjoyment of the Project;
 *    f. Storing, archiving, or keeping copies of the Project, in part or in whole, beyond personal, non-commercial use as outlined above;
 *    g. Re-publishing, uploading, or making the Project available to the public in any form without the express written permission of the Author.
 * <p>
 * 4. Non-Commercial Use:
 *    The Project is provided for non-commercial use only. You are not allowed to use the Project, or any part thereof, for any commercial purpose or for any financial gain.
 * <p>
 * 5. No Affiliation:
 *    The Project is not affiliated, associated, authorized, endorsed by, or in any way officially connected with Nexon, NAT GAMES, Yostar, or any of their subsidiaries or affiliates. The names Nexon, NAT GAMES, Yostar, as well as related names, marks, emblems, and images, are registered trademarks of their respective owners.
 * <p>
 * 6. Ownership:
 *    The Author retains all rights, title, and interest in and to the Project, including all intellectual property rights therein. This Agreement does not convey to You any rights of ownership in or related to the Project, but only a limited right of use as expressly set forth herein.
 * <p>
 * 7. Termination:
 *    This Agreement is effective until terminated. Your rights under this Agreement will terminate automatically without notice from the Author if You fail to comply with any term(s) of this Agreement. Upon termination, You must cease all use of the Project and destroy all copies, full or partial, of the Project.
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
 * By using the Project, You acknowledge that You have read this Agreement, understand it, and agree to be bound by its terms and conditions.
 */
package org.brokenedtz.nekoui.impl;

import net.lenni0451.reflect.Methods;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.prefs.Preferences;

public class WinRegistry {
	public static final int HKEY_CURRENT_USER = 0x80000001;
	public static final int HKEY_LOCAL_MACHINE = 0x80000002;
	public static final int REG_SUCCESS = 0;

	private static final int KEY_ALL_ACCESS = 0xf003f;
	private static final int KEY_READ = 0x20019;
	private static final Preferences userRoot = Preferences.userRoot();
	private static final Preferences systemRoot = Preferences.systemRoot();
	private static final Class<? extends Preferences> userClass = userRoot.getClass();
	private static final Method regOpenKey;
	private static final Method regCloseKey;
	private static final Method regQueryValueEx;
	private static final Method regEnumValue;
	private static final Method regQueryInfoKey;
	private static final Method regEnumKeyEx;
	private static final Method regCreateKeyEx;
	private static final Method regSetValueEx;
	private static final Method regDeleteKey;
	private static final Method regDeleteValue;

	private static final float javaSpec;

	static {
		try {
			javaSpec = Float.parseFloat(System.getProperty("java.specification.version"));

			regOpenKey = Methods.getDeclaredMethod(userClass, "WindowsRegOpenKey",
					(javaSpec >= 11 ? long.class : int.class), byte[].class, int.class);
			regCloseKey = Methods.getDeclaredMethod(userClass, "WindowsRegCloseKey",
					(javaSpec >= 11 ? long.class : int.class));
			regQueryValueEx = Methods.getDeclaredMethod(userClass, "WindowsRegQueryValueEx",
					(javaSpec >= 11 ? long.class : int.class), byte[].class);
			regEnumValue = Methods.getDeclaredMethod(userClass, "WindowsRegEnumValue",
					(javaSpec >= 11 ? long.class : int.class), int.class, int.class);
			regQueryInfoKey = Methods.getDeclaredMethod(userClass, "WindowsRegQueryInfoKey1",
					(javaSpec >= 11 ? long.class : int.class));
			regEnumKeyEx = Methods.getDeclaredMethod(userClass,
					"WindowsRegEnumKeyEx", (javaSpec >= 11 ? long.class : int.class), int.class,
					int.class);
			regCreateKeyEx = Methods.getDeclaredMethod(userClass,
					"WindowsRegCreateKeyEx", (javaSpec >= 11 ? long.class : int.class),
					byte[].class);
			regSetValueEx = Methods.getDeclaredMethod(userClass,
					"WindowsRegSetValueEx", (javaSpec >= 11 ? long.class : int.class),
					byte[].class, byte[].class);
			regDeleteValue = Methods.getDeclaredMethod(userClass,
					"WindowsRegDeleteValue", (javaSpec >= 11 ? long.class : int.class),
					byte[].class);
			regDeleteKey = Methods.getDeclaredMethod(userClass,
					"WindowsRegDeleteKey", (javaSpec >= 11 ? long.class : int.class),
					byte[].class);
		} catch (Exception e) {
			throw new RuntimeException("Unable to setup registry data", e);
		}
	}

	private WinRegistry() {
	}

	public static String readString(int hkey, String key, String valueName)
			throws IllegalArgumentException, IllegalAccessException,
			InvocationTargetException {
		if (hkey == HKEY_LOCAL_MACHINE) {
			return readString(systemRoot, hkey, key, valueName);
		} else if (hkey == HKEY_CURRENT_USER) {
			return readString(userRoot, hkey, key, valueName);
		} else {
			throw new IllegalArgumentException("hkey=" + hkey);
		}
	}

	public static String readString(long hkey, String key, String valueName)
			throws IllegalArgumentException, IllegalAccessException,
			InvocationTargetException {
		if (hkey == HKEY_LOCAL_MACHINE) {
			return readString(systemRoot, hkey, key, valueName);
		} else if (hkey == HKEY_CURRENT_USER) {
			return readString(userRoot, hkey, key, valueName);
		} else {
			throw new IllegalArgumentException("hkey=" + hkey);
		}
	}

	public static Map<String, String> readStringValues(int hkey, String key)
			throws IllegalArgumentException, IllegalAccessException,
			InvocationTargetException {
		if (hkey == HKEY_LOCAL_MACHINE) {
			return readStringValues(systemRoot, hkey, key);
		} else if (hkey == HKEY_CURRENT_USER) {
			return readStringValues(userRoot, hkey, key);
		} else {
			throw new IllegalArgumentException("hkey=" + hkey);
		}
	}

	public static List<String> readStringSubKeys(int hkey, String key)
			throws IllegalArgumentException, IllegalAccessException,
			InvocationTargetException {
		if (hkey == HKEY_LOCAL_MACHINE) {
			return readStringSubKeys(systemRoot, hkey, key);
		} else if (hkey == HKEY_CURRENT_USER) {
			return readStringSubKeys(userRoot, hkey, key);
		} else {
			throw new IllegalArgumentException("hkey=" + hkey);
		}
	}

	public static void createKey(int hkey, String key)
			throws IllegalArgumentException, IllegalAccessException,
			InvocationTargetException {
		int[] ret;
		if (hkey == HKEY_LOCAL_MACHINE) {
			ret = createKey(systemRoot, hkey, key);
			Methods.invoke(systemRoot, regCloseKey, ret[0]);
		} else if (hkey == HKEY_CURRENT_USER) {
			ret = createKey(userRoot, hkey, key);
			Methods.invoke(userRoot, regCloseKey, ret[0]);
		} else {
			throw new IllegalArgumentException("hkey=" + hkey);
		}
		if (ret[1] != REG_SUCCESS) {
			throw new IllegalArgumentException("rc=" + ret[1] + "  key=" + key);
		}
	}

	public static void createKey(long hkey, String key)
			throws IllegalArgumentException, IllegalAccessException,
			InvocationTargetException {
		long[] ret;
		if (hkey == HKEY_LOCAL_MACHINE) {
			ret = createKey(systemRoot, hkey, key);
			Methods.invoke(systemRoot, regCloseKey, ret[0]);
		} else if (hkey == HKEY_CURRENT_USER) {
			ret = createKey(userRoot, hkey, key);
			Methods.invoke(userRoot, regCloseKey, ret[0]);
		} else {
			throw new IllegalArgumentException("hkey=" + hkey);
		}
		if (ret[1] != REG_SUCCESS) {
			throw new IllegalArgumentException("rc=" + ret[1] + "  key=" + key);
		}
	}

	public static void writeStringValue
	(int hkey, String key, String valueName, String value)
			throws IllegalArgumentException, IllegalAccessException,
			InvocationTargetException {
		if (hkey == HKEY_LOCAL_MACHINE) {
			writeStringValue(systemRoot, hkey, key, valueName, value);
		} else if (hkey == HKEY_CURRENT_USER) {
			writeStringValue(userRoot, hkey, key, valueName, value);
		} else {
			throw new IllegalArgumentException("hkey=" + hkey);
		}
	}

	public static void writeStringValue
	(long hkey, String key, String valueName, String value)
			throws IllegalArgumentException, IllegalAccessException,
			InvocationTargetException {
		if (hkey == HKEY_LOCAL_MACHINE) {
			writeStringValue(systemRoot, hkey, key, valueName, value);
		} else if (hkey == HKEY_CURRENT_USER) {
			writeStringValue(userRoot, hkey, key, valueName, value);
		} else {
			throw new IllegalArgumentException("hkey=" + hkey);
		}
	}

	public static void deleteKey(int hkey, String key)
			throws IllegalArgumentException, IllegalAccessException,
			InvocationTargetException {
		int rc = -1;
		if (hkey == HKEY_LOCAL_MACHINE) {
			rc = deleteKey(systemRoot, hkey, key);
		} else if (hkey == HKEY_CURRENT_USER) {
			rc = deleteKey(userRoot, hkey, key);
		}
		if (rc != REG_SUCCESS) {
			throw new IllegalArgumentException("rc=" + rc + "  key=" + key);
		}
	}

	public static void deleteValue(int hkey, String key, String value)
			throws IllegalArgumentException, IllegalAccessException,
			InvocationTargetException {
		int rc = -1;
		if (hkey == HKEY_LOCAL_MACHINE) {
			rc = deleteValue(systemRoot, hkey, key, value);
		} else if (hkey == HKEY_CURRENT_USER) {
			rc = deleteValue(userRoot, hkey, key, value);
		}
		if (rc != REG_SUCCESS) {
			throw new IllegalArgumentException("rc=" + rc + "  key=" + key + "  value=" + value);
		}
	}

	private static int deleteValue
			(Preferences root, int hkey, String key, String value)
			throws IllegalArgumentException, IllegalAccessException,
			InvocationTargetException {
		int[] handles = Methods.invoke(root, regOpenKey, new Object[]{
				hkey, toCstr(key), KEY_ALL_ACCESS});
		if (handles[1] != REG_SUCCESS) {
			return handles[1];
		}
		int rc = Methods.invoke(root, regDeleteValue,
				new Object[]{
						handles[0], toCstr(value)
				});
		Methods.invoke(root, regCloseKey, handles[0]);
		return rc;
	}

	private static int deleteKey(Preferences root, int hkey, String key)
			throws IllegalArgumentException, IllegalAccessException,
			InvocationTargetException {
		return Methods.invoke(root, regDeleteKey,
				new Object[]{hkey, toCstr(key)});
	}

	private static String readString(Preferences root, int hkey, String key, String value)
			throws IllegalArgumentException, IllegalAccessException,
			InvocationTargetException {
		int[] handles = Methods.invoke(root, regOpenKey, new Object[]{
				hkey, toCstr(key), KEY_READ});
		if (handles[1] != REG_SUCCESS) {
			return null;
		}
		byte[] valb = Methods.invoke(root, regQueryValueEx, new Object[]{
				handles[0], toCstr(value)});
		Methods.invoke(root, regCloseKey, handles[0]);
		return (valb != null ? new String(valb).trim() : null);
	}

	private static String readString(Preferences root, long hkey, String key, String value)
			throws IllegalArgumentException, IllegalAccessException,
			InvocationTargetException {
		long[] handles = Methods.invoke(root, regOpenKey, new Object[]{
				hkey, toCstr(key), KEY_READ});
		if (handles[1] != REG_SUCCESS) {
			return null;
		}
		byte[] valb = Methods.invoke(root, regQueryValueEx, new Object[]{
				handles[0], toCstr(value)});
		Methods.invoke(root, regCloseKey, handles[0]);
		return (valb != null ? new String(valb).trim() : null);
	}

	@SuppressWarnings("DuplicatedCode")
	private static Map<String, String> readStringValues
			(Preferences root, int hkey, String key)
			throws IllegalArgumentException, IllegalAccessException,
			InvocationTargetException {
		HashMap<String, String> results = new HashMap<>();
		int[] handles = Methods.invoke(root, regOpenKey, new Object[]{
				hkey, toCstr(key), KEY_READ});
		if (handles[1] != REG_SUCCESS) {
			return null;
		}
		int[] info = Methods.invoke(root, regQueryInfoKey,
				new Object[]{handles[0]});

		int count = info[0]; // count
		int maxlen = info[3]; // value length max
		for (int index = 0; index < count; index++) {
			byte[] name = Methods.invoke(root, regEnumValue, new Object[]{
					handles[0], index, maxlen + 1});
			String value = readString(hkey, key, new String(name));
			results.put(new String(name).trim(), value);
		}
		Methods.invoke(root, regCloseKey, handles[0]);
		return results;
	}

	@SuppressWarnings("DuplicatedCode")
	private static List<String> readStringSubKeys
			(Preferences root, int hkey, String key)
			throws IllegalArgumentException, IllegalAccessException,
			InvocationTargetException {
		List<String> results = new ArrayList<>();
		int[] handles = Methods.invoke(root, regOpenKey, new Object[]{
				hkey, toCstr(key), KEY_READ
		});
		if (handles[1] != REG_SUCCESS) {
			return null;
		}
		int[] info = Methods.invoke(root, regQueryInfoKey,
				new Object[]{handles[0]});

		int count = info[0];
		int maxlen = info[3];
		for (int index = 0; index < count; index++) {
			byte[] name = Methods.invoke(root, regEnumKeyEx, new Object[]{
					handles[0], index, maxlen + 1
			});
			results.add(new String(name).trim());
		}
		Methods.invoke(root, regCloseKey, handles[0]);
		return results;
	}

	private static int[] createKey(Preferences root, int hkey, String key)
			throws IllegalArgumentException, IllegalAccessException,
			InvocationTargetException {
		return Methods.invoke(root, regCreateKeyEx,
				new Object[]{hkey, toCstr(key)});
	}

	private static long[] createKey(Preferences root, long hkey, String key)
			throws IllegalArgumentException, IllegalAccessException,
			InvocationTargetException {
		return Methods.invoke(root, regCreateKeyEx,
				new Object[]{hkey, toCstr(key)});
	}

	private static void writeStringValue
			(Preferences root, int hkey, String key, String valueName, String value)
			throws IllegalArgumentException, IllegalAccessException,
			InvocationTargetException {
		int[] handles = Methods.invoke(root, regOpenKey, new Object[]{
				hkey, toCstr(key), KEY_ALL_ACCESS});

		Methods.invoke(root, regSetValueEx,
				handles[0], toCstr(valueName), toCstr(value));
		Methods.invoke(root, regCloseKey, handles[0]);
	}

	private static void writeStringValue
			(Preferences root, long hkey, String key, String valueName, String value)
			throws IllegalArgumentException, IllegalAccessException,
			InvocationTargetException {
		long[] handles = Methods.invoke(root, regOpenKey, new Object[]{
				hkey, toCstr(key), KEY_ALL_ACCESS});

		Methods.invoke(root, regSetValueEx,
				handles[0], toCstr(valueName), toCstr(value));
		Methods.invoke(root, regCloseKey, handles[0]);
	}

	private static byte[] toCstr(String str) {
		byte[] result = new byte[str.length() + 1];

		for (int i = 0; i < str.length(); i++) {
			result[i] = (byte) str.charAt(i);
		}
		result[str.length()] = 0;
		return result;
	}
}

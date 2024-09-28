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
package org.brokenedtz.nekoui.core.rpc;

import org.brokenedtz.nekoui.core.Constants;
import org.brokenedtz.nekoui.core.rpc.assets.DiscordAssets;
import org.brokenedtz.nekoui.core.rpc.assets.DiscordAssetsUtils;
import org.brokenedtz.nekoui.core.rpc.assets.FunctionLib;
import org.brokenedtz.nekoui.core.rpc.element.Button;
import org.brokenedtz.nekoui.core.rpc.element.PresenceData;
import org.brokenedtz.nekoui.core.rpc.ipc.IPCClient;
import org.brokenedtz.nekoui.core.rpc.ipc.IPCListener;
import org.brokenedtz.nekoui.core.rpc.ipc.entites.*;
import org.brokenedtz.nekoui.core.rpc.ipc.entites.pipe.PipeStatus;
import org.brokenedtz.nekoui.core.rpc.ipc.exceptions.NoDiscordClient;
import org.brokenedtz.nekoui.impl.CompiledPresence;
import org.brokenedtz.nekoui.impl.DiscordStatus;
import org.brokenedtz.nekoui.impl.Pair;
import org.brokenedtz.nekoui.utils.ScheduleUtils;
import org.brokenedtz.nekoui.utils.StringUtils;
import org.brokenedtz.nekoui.utils.TimeUtils;

import org.meteordev.starscript.Script;
import org.meteordev.starscript.Section;
import org.meteordev.starscript.compiler.Compiler;
import org.meteordev.starscript.compiler.Expr;
import org.meteordev.starscript.compiler.Parser;
import org.meteordev.starscript.utils.Error;
import org.meteordev.starscript.Starscript;
import org.meteordev.starscript.utils.SFunction;
import org.meteordev.starscript.value.Value;
import org.meteordev.starscript.value.ValueMap;
import org.meteordev.starscript.utils.VariableReplacementTransformer;

import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.function.Supplier;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

public class DiscordUtils {
	public int PARTY_MAX;
	public IPCClient ipc;
	public int PARTY_SIZE;
	public String PARTY_ID;
	public String CLIENT_ID;
	public User CURRENT_USER;
	public String JOIN_SECRET;
	private long lastStartTime;
	public User REQUESTER_USER;
	public String MATCH_SECRET;
	public boolean AUTO_REGISTER;
	public String SPECTATE_SECRET;
	public ScheduleUtils SCHEDULER;
	public boolean UPDATE_TIMESTAMP;
	public CompiledPresence PRESENCE;
	public String CURRENT_TITLE = "";
	private int attemptsRemaining = 0;
	private String overrideTarget = "";
	public int MAX_CONNECTION_ATTEMPTS;
	private RichPresence currentPresence;
	public boolean ALLOW_DUPLICATE_PACKETS;
	private boolean connectThreadActive = false;
	public Supplier<String> defaultIconSupplier;
	public Supplier<PresenceData> defaultPresence;
	public Starscript scriptEngine = new Starscript();
	public DiscordStatus STATUS = DiscordStatus.Closed;
	public Supplier<Boolean> canFormatWords = () -> false;
	public Supplier<Boolean> canShowPreviews = () -> false;
	public DiscordBuilder PREFERRED_CLIENT = DiscordBuilder.ANY;
	private final Map<String, String> cachedImageData = StringUtils.newHashMap();
	private final Map<String, Supplier<PresenceData>> forcedData = StringUtils.newConcurrentMap();
	private final Map<String, Supplier<Value>> placeholderData = StringUtils.newConcurrentHashMap();

	public void setup() {
		Runtime.getRuntime().addShutdownHook(
				Constants.getThreadFactory().newThread(this::shutDown)
		);

		syncPlaceholders();
	}

	public void init(final boolean debugMode, final boolean verboseMode, final IPCListener listener, final Map<String, String> dynamicIcons) {
		ipc = new IPCClient(Long.parseLong(CLIENT_ID), debugMode, verboseMode, AUTO_REGISTER, CLIENT_ID);
		if (listener != null) {
			ipc.setListener(listener);
		}
		DiscordAssetsUtils.loadAssets(CLIENT_ID, true, dynamicIcons);
		STATUS = DiscordStatus.Disconnected;
	}

	public void init(final boolean debugMode, final boolean verboseMode, final IPCListener listener) {
		init(debugMode, verboseMode, listener, null);
	}

	public void init(final boolean debugMode, final boolean verboseMode) {
		init(debugMode, verboseMode, null);
	}

	public void postInit() {
	}

	private void attemptConnection() {
		try {
			final int attemptCount = (MAX_CONNECTION_ATTEMPTS - attemptsRemaining) + 1;
			Constants.LOG.info(Constants.TRANSLATOR.translate("nekoui.info.connect", attemptCount, MAX_CONNECTION_ATTEMPTS));
			if (PREFERRED_CLIENT != DiscordBuilder.ANY) {
				ipc.connect(PREFERRED_CLIENT, DiscordBuilder.ANY);
			} else {
				ipc.connect();
			}

			ipc.subscribe(IPCClient.Event.ACTIVITY_JOIN);
			ipc.subscribe(IPCClient.Event.ACTIVITY_JOIN_REQUEST);
			ipc.subscribe(IPCClient.Event.ACTIVITY_SPECTATE);

			postInit();
			connectThreadActive = false;
		} catch (Exception ex) {
			if (ex.getClass() != NoDiscordClient.class) {
				final String messagePrefix = Constants.TRANSLATOR.translate("nekoui.log.info");
				final String verbosePrefix = Constants.TRANSLATOR.translate("nekoui.error.verbose");

				Constants.LOG.error(Constants.TRANSLATOR.translate("nekoui.error.connect"));
				Constants.LOG.printStackTrace(ex, messagePrefix, verbosePrefix);

				STATUS = DiscordStatus.Closed;
				connectThreadActive = false;
			}
		}
	}

	public String sanitizePlaceholders(final String input, int length, final String fallback) {
		return StringUtils.getOrDefault(
				input, fallback,
				StringUtils.NULL_OR_EMPTY.negate()
						.and(e -> input.length() >= 2)
						.and(e -> StringUtils.getBytes(e, "UTF-8").length < length)
		).trim();
	}

	public String sanitizePlaceholders(final String input, int length) {
		return sanitizePlaceholders(input, length, "");
	}

	@SafeVarargs
	public final Supplier<Value> compileData(final String input, final String overrideId, final boolean plain, final Pair<String, Supplier<String>>... replacements) {
		final String data = StringUtils.getOrDefault(input);

		if (!plain) {
			final Pair<String, VariableReplacementTransformer> resultData = generateTransformer(
					data, overrideId, replacements
			);
			return getCompileResult(resultData != null ? resultData.getFirst() : data, null, resultData != null ? resultData.getSecond() : null);
		} else {
			return () -> Value.string(data);
		}
	}

	@SafeVarargs
	public final Pair<String, VariableReplacementTransformer> generateTransformer(final String input, final String overrideId, final Pair<String, Supplier<String>>... replacements) {
		overrideTarget = overrideId;
		if (replacements == null || replacements.length == 0) {
			return null;
		}

		final VariableReplacementTransformer transformer = new VariableReplacementTransformer();
		String data = StringUtils.getOrDefault(input);

		for (Pair<String, Supplier<String>> replacement : replacements) {
			if (replacement != null) {
				final Supplier<String> info = replacement.getSecond();
				if (info != null) {
					final String value = info.get();
					if (placeholderData.containsKey(value)) {
						transformer.addReplacer(replacement.getFirst(), info);
					} else {
						data = data.replace(
								replacement.getFirst(),
								!StringUtils.isNullOrEmpty(value) ? "'" + value + "'" : "null"
						);
					}
				}
			}
		}
		return new Pair<>(data, transformer);
	}

	public Supplier<Value> getCompileResult(final String data, final boolean showLogging, final String verbosePrefix, final Appendable output, Expr.Visitor... transforms) {
		Parser.Result result = null;
		try {
			result = Parser.parse(data);
		} catch (Throwable ignored) {
		}

		final String originalPrefix = Constants.TRANSLATOR.translate("nekoui.log.original");
		final String messagePrefix = Constants.TRANSLATOR.translate("nekoui.log.message");
		if (result == null || result.hasErrors()) {
			if (result != null) {
				Constants.LOG.error(Constants.TRANSLATOR.translate("nekoui.error.parser"));
				Constants.LOG.error("%1$s \"%2$s\"", originalPrefix, data);
				Constants.LOG.error(messagePrefix);
				for (Error error : result.errors) {
					if (output != null) {
						try {
							output.append(error.toString()).append('\n');
						} catch (Exception ignored) {
						}
					}
					Constants.LOG.error("\t" + error.toString());
				}
			}
			return Value::null_;
		}

		if (transforms != null) {
			for (Expr.Visitor transformer : transforms) {
				if (transformer != null) {
					result.accept(transformer);
				}
			}
		}

		final Script script = Compiler.compile(result);
		return () -> {
			Section sect;
			try {
				sect = new Starscript(scriptEngine).run(script);
				if (output != null) {
					script.decompile(output);
				}
			} catch (Throwable ex) {
				Constants.LOG.error(Constants.TRANSLATOR.translate("nekoui.error.compiler"));
				Constants.LOG.error("%1$s \"%2$s\"", originalPrefix, data);

				Constants.LOG.printStackTrace(ex, showLogging, messagePrefix, verbosePrefix, output);
				return Value.null_();
			}
			return !StringUtils.isNullOrEmpty(sect.toString()) ? Value.string(sect.toString()) : Value.null_();
		};
	}

	public Supplier<Value> getCompileResult(final String data, final Appendable output, Expr.Visitor... transforms) {
		return getCompileResult(data, Constants.LOG.isDebugMode(), Constants.TRANSLATOR.translate("nekoui.error.verbose"), output, transforms);
	}

	@SafeVarargs
	public final String getResult(final String input, final String overrideId, final boolean plain, final Pair<String, Supplier<String>>... replacements) {
		final Value data = compileData(input, overrideId, plain, replacements).get();
		return !data.isNull() ? data.toString() : "";
	}

	@SafeVarargs
	public final Supplier<Value> compileData(final String input, final String overrideId, final Pair<String, Supplier<String>>... replacements) {
		return compileData(input, overrideId, false, replacements);
	}

	public String getResult(final String input, final String overrideId, final Pair<String, Supplier<String>>... replacements) {
		return getResult(input, overrideId, false, replacements);
	}

	@SafeVarargs
	public final Supplier<Value> compileData(final String input, final boolean plain, final Pair<String, Supplier<String>>... replacements) {
		return compileData(input, null, plain, replacements);
	}

	public String getResult(final String input, final boolean plain, final Pair<String, Supplier<String>>... replacements) {
		return getResult(input, null, plain, replacements);
	}

	@SafeVarargs
	public final Supplier<Value> compileData(final String input, final Pair<String, Supplier<String>>... replacements) {
		return compileData(input, false, replacements);
	}

	public String getResult(final String input, final Pair<String, Supplier<String>>... replacements) {
		return getResult(input, false, replacements);
	}

	public Supplier<Value> compileData(final String input) {
		return compileData(input, (Pair<String, Supplier<String>>) null);
	}

	public String getResult(final String input) {
		return getResult(input, (Pair<String, Supplier<String>>) null);
	}

	public void syncTimestamp(final Supplier<Long> newTimestamp, final String... args) {
		for (String argumentName : args) {
			syncArgument(argumentName, () -> Long.toString(newTimestamp.get()), true);
		}
	}

	public void syncTimestamp(final String... args) {
		final long newTimestamp = TimeUtils.toEpochMilli();
		syncTimestamp(() -> newTimestamp, args);
	}

	public String getOverrideText(final PresenceData presenceData) {
		if (presenceData != null && presenceData.enabled && !presenceData.useAsMain) {
			final String field = getOverrideTarget();
			final boolean isButton = field.startsWith("button_");
			Object result;
			if (isButton) {
				final String[] buttonInfo = field.split("\\.");
				result = presenceData.buttons.get(buttonInfo[0]).getProperty(buttonInfo[1]);
			} else {
				result = presenceData.getProperty(field);
			}
			return StringUtils.getOrDefault(result.toString());
		}
		return null;
	}

	public String getOverrideTarget() {
		return overrideTarget;
	}

	public void addForcedData(final String key, final Supplier<PresenceData> newData) {
		forcedData.put(key, newData);
	}

	public void removeForcedData(final String... args) {
		for (String argumentName : args) {
			forcedData.remove(argumentName);
		}
	}

	private ValueMap setArgument(final ValueMap source, final String parent, final String name, final Supplier<Value> supplier) {
		final int dotI = name.indexOf('.');

		if (dotI >= 0) {
			final String name1 = name.substring(0, dotI);
			final String name2 = name.substring(dotI + 1);

			ValueMap map;
			final Supplier<Value> valueSupplier = source.getRaw(name1);

			if (valueSupplier == null) {
				map = new ValueMap();
				final Supplier<Value> newSupplier = () -> Value.map(map);
				source.setRaw(name1, newSupplier);
				placeholderData.put(parent + name1, newSupplier);
			} else {
				final Value value = valueSupplier.get();

				if (value.isMap()) map = value.getMap();
				else {
					map = new ValueMap();
					final Supplier<Value> newSupplier = () -> Value.map(map);
					source.setRaw(name1, newSupplier);
					placeholderData.put(parent + name1, newSupplier);
				}
			}

			setArgument(map, parent + name1 + ".", name2, supplier);
		} else {
			source.setRaw(name, supplier);
			placeholderData.put(parent + name, supplier);
		}
		return source;
	}

	private ValueMap setArgument(final ValueMap source, final String name, final Supplier<Value> supplier) {
		return setArgument(source, "", name, supplier);
	}

	public ValueMap setArgument(final String argumentName, final Supplier<Value> data) {
		final ValueMap globals = scriptEngine.getGlobals();
		if (!StringUtils.isNullOrEmpty(argumentName)) {
			return setArgument(globals, argumentName, data);
		}
		return globals;
	}

	private Supplier<Value> removeArgument(final ValueMap source, final String parent, final String name) {
		final int dotI = name.indexOf('.');

		if (dotI >= 0) {
			final String name1 = name.substring(0, dotI);
			final String name2 = name.substring(dotI + 1);

			final Supplier<Value> valueSupplier = source.getRaw(name1);
			if (valueSupplier == null) return null;
			else {
				final Value value = valueSupplier.get();
				if (!value.isMap()) {
					placeholderData.remove(parent + name1);
					return source.removeRaw(name1);
				} else {
					return removeArgument(value.getMap(), parent + name1 + ".", name2);
				}
			}
		} else {
			placeholderData.remove(parent + name);
			return source.removeRaw(name);
		}
	}

	private Map<String, Supplier<Value>> removeArguments(final ValueMap source, final String parent, final Set<String> args) {
		if (args == null || args.isEmpty()) {
			return null;
		}

		final boolean hasParent = !StringUtils.isNullOrEmpty(parent);
		final String prefix = parent + (hasParent ? "." : "");

		final Map<String, Supplier<Value>> results = StringUtils.newHashMap();
		for (String arg : args) {
			final String path = prefix + arg;
			final Supplier<Value> supplier = getArgument(path);
			if (supplier != null) {
				final Value value = supplier.get();
				if (value.isMap()) {
					final ValueMap newMap = value.getMap();
					final Set<String> keys = newMap.keys();
					if (!keys.isEmpty()) {
						results.putAll(
								removeArguments(newMap, path, keys)
						);
					}
				}
				results.put(path, removeArgument(source, prefix, arg));
			}
		}
		return results;
	}

	private Map<String, Supplier<Value>> removeArguments(final ValueMap source, final String parent, final String... args) {
		if (args == null || args.length == 0) {
			return null;
		}
		return removeArguments(source, parent, StringUtils.newHashSet(args));
	}

	private Map<String, Supplier<Value>> removeArguments(final ValueMap source, final String... args) {
		return removeArguments(source, "", args);
	}

	public Map<String, Supplier<Value>> removeArguments(final String... args) {
		return removeArguments(scriptEngine.getGlobals(), args);
	}

	public ValueMap syncArgument(final String argumentName, final Supplier<Object> data, final boolean plain) {
		return setArgument(argumentName, () -> toValue(data.get(), plain));
	}

	public ValueMap syncArgument(final String argumentName, final Object data, final boolean plain) {
		return syncArgument(argumentName, () -> data, plain);
	}

	public ValueMap syncArgument(final String argumentName, final Supplier<Object> data) {
		return syncArgument(argumentName, data, false);
	}

	public ValueMap syncArgument(final String argumentName, final Object data) {
		return syncArgument(argumentName, data, false);
	}

	public ValueMap syncFunction(final String argumentName, final SFunction data) {
		return syncArgument(argumentName, data);
	}

	public void syncDynamicVariables(final Map<String, String> oldData, final Map<String, String> newData, final Function<String, Supplier<Object>> newRetriever) {
		final boolean hasOldData = oldData != null && !oldData.isEmpty();
		if (hasOldData) {
			for (String entry : oldData.keySet()) {
				if (!entry.equals("default") && !newData.containsKey(entry)) {
					removeArguments("custom." + entry);
				}
			}
		}

		for (String entry : newData.keySet()) {
			if (!entry.equals("default") && (!hasOldData || !oldData.containsKey(entry))) {
				syncArgument(
						"custom." + entry,
						newRetriever.apply(entry)
				);
			}
		}
	}

	public Object fromValue(final Value data) {
		if (data.isNumber()) {
			return data.getNumber();
		} else if (data.isBool()) {
			return data.getBool();
		} else if (data.isMap()) {
			return data.getMap();
		} else if (data.isFunction()) {
			return data.getFunction();
		} else if (data.isString()) {
			return data.getString();
		} else {
			return data.isObject() ? data.getObject() : null;
		}
	}

	public Value toValue(final Object data, final boolean plain) {
		return switch (data) {
			case Number number -> Value.number(number.doubleValue());
			case Boolean b -> Value.bool(b);
			case ValueMap valueMap -> Value.map(valueMap);
			case SFunction sFunction -> Value.function(sFunction);
			case String s -> compileData(s, plain).get();
			case null, default -> data != null ? Value.object(data) : Value.null_();
		};
	}

	public Map<String, Supplier<Value>> getArguments(final String... args) {
		final Map<String, Supplier<Value>> list = StringUtils.newTreeMap();

		for (Map.Entry<String, Supplier<Value>> entry : placeholderData.entrySet()) {
			final String item = entry.getKey();
			final Supplier<Value> data = entry.getValue();
			boolean addToList = args == null || args.length < 1 || args[0] == null;
			if (!addToList) {
				for (String name : args) {
					if (!StringUtils.isNullOrEmpty(name)) {
						addToList = item.startsWith(name) ||
								(name.equalsIgnoreCase("type:all") || name.equalsIgnoreCase("all")) ||
								(name.startsWith("type:") && matchesType(
										name.replaceFirst("type:", "").toLowerCase(),
										data.get()
								));
					}

					if (addToList) {
						break;
					}
				}
			}
			if (addToList) {
				list.put(item, data);
			}
		}
		return list;
	}

	public boolean matchesType(final String type, final Value data) {
		return switch (type) {
			case "function" -> data.isFunction();
			case "object" -> data.isObject();
			case "bool", "boolean" -> data.isBool();
			case "map" -> data.isMap();
			case "int", "integer", "float", "double", "number" -> data.isNumber();
			case "text", "string" -> data.isString();
			case "empty", "null" -> data.isNull();
			case "any", "all" -> true;
			default -> false;
		};
	}

	public Supplier<Value> getArgument(final String key) {
		return placeholderData.get(key);
	}

	public boolean isDefaultPlaceholder(final String name) {
		return !name.startsWith("custom.") &&
				!name.endsWith(".message") && !name.endsWith(".icon");
	}

	public void syncPlaceholders() {
		FunctionLib.init(this);
		syncArgument("general.mods", Constants::getModCount);
		syncArgument("data.general.version", () -> Constants.MCBuildVersion, true);
		syncArgument("data.general.protocol", () -> Constants.MCBuildProtocol);
		syncTimestamp(() -> {
			final long currentStartTime = !UPDATE_TIMESTAMP && lastStartTime > 0 ?
					lastStartTime : TimeUtils.toEpochMilli();
			lastStartTime = currentStartTime;
			return currentStartTime;
		}, "data.general.time");
	}

	public void updatePresence(final RichPresence presence) {
		if (!isConnected() && !isClosed() && !connectThreadActive) {
			Constants.getThreadFactory().newThread(
					() -> {
						attemptsRemaining = MAX_CONNECTION_ATTEMPTS;
						while (!isConnected() && attemptsRemaining > 0) {
							attemptConnection();
							attemptsRemaining--;
						}

						if (attemptsRemaining <= 0) {
							Constants.LOG.error(Constants.TRANSLATOR.translate("nekoui.error.connect"));
							STATUS = DiscordStatus.Closed;
						}
					}
			).start();
			connectThreadActive = true;
		}

		if (isConnected() && (ALLOW_DUPLICATE_PACKETS || !Objects.equals(presence, currentPresence))) {
			ipc.sendRichPresence(presence);
			currentPresence = presence;
		}
	}

	public void updatePresence() {
		updatePresence(buildRichPresence());
	}

	public String imageOf(final boolean allowNull, final boolean showLogging, final String... evalStrings) {
		String result;
		if (!DiscordAssetsUtils.ASSET_LIST.isEmpty() && !StringUtils.isNullOrEmpty(evalStrings[0])) {
			final String primaryKey = evalStrings[0];
			if (!cachedImageData.containsKey(primaryKey)) {
				String defaultIcon = "";
				if (!allowNull) {
					if (defaultIconSupplier != null) {
						defaultIcon = DiscordAssetsUtils.getKey(defaultIconSupplier.get());
					}
					defaultIcon = StringUtils.getOrDefault(defaultIcon, DiscordAssetsUtils.getRandomAssetName());
				}
				String finalKey = defaultIcon;
				for (int i = 0; i < evalStrings.length; ) {
					final String currentString = evalStrings[i];
					final boolean isPrimaryEntry = currentString.equals(primaryKey);
					final DiscordAssets foundAsset = DiscordAssetsUtils.get(currentString);
					if (foundAsset != null) {
						finalKey = foundAsset.getName();
						if (showLogging && !isPrimaryEntry) {
							Constants.LOG.info(Constants.TRANSLATOR.translate("nekoui.info.discord.assets.fallback", primaryKey, finalKey));
						}
						break;
					} else {
						i++;
						if (i < evalStrings.length) {
							if (showLogging) {
								Constants.LOG.error(Constants.TRANSLATOR.translate("nekoui.error.discord.assets.fallback", currentString, evalStrings[i]));
								if (isPrimaryEntry) {
									Constants.LOG.info(Constants.TRANSLATOR.translate("nekoui.info.discord.assets.request", currentString));
								}
							}
						} else {
							if (showLogging) {
								Constants.LOG.info(Constants.TRANSLATOR.translate("nekoui.error.discord.assets.default", primaryKey, defaultIcon));
							}
							finalKey = defaultIcon;
						}
					}
				}

				cachedImageData.put(primaryKey, finalKey);
				result = finalKey;
			} else {
				result = cachedImageData.get(primaryKey);
			}
		} else {
			result = "";
		}
		return result;
	}

	public String imageOf(final boolean allowNull, final String... evalStrings) {
		return imageOf(allowNull, true, evalStrings);
	}

	public void acceptJoinRequest() {
		respondToJoinRequest(IPCClient.ApprovalMode.ACCEPT);
	}

	public void denyJoinRequest() {
		respondToJoinRequest(IPCClient.ApprovalMode.DENY);
	}

	public void clearPartyData() {
		denyJoinRequest();

		JOIN_SECRET = null;
		PARTY_ID = null;
		PARTY_SIZE = 0;
		PARTY_MAX = 0;
	}

	public void clearPresenceData() {
		PRESENCE = null;
		clearPartyData();
	}

	public Pair<CompiledPresence, RichPresence> compilePresence(final PresenceData configData, final boolean useAsMain) {
		if (useAsMain) {
			if (!isAvailable() || !isConnected() || connectThreadActive || configData == null) {
				return null;
			}
		}

		final boolean formatWords = canFormatWords.get();

		final ActivityType activityType = ActivityType.from(configData.activityType % ActivityType.values().length);
		final PartyPrivacy partyPrivacy = PartyPrivacy.from(configData.partyPrivacy % PartyPrivacy.values().length);
		final boolean isInstance = configData.isInstance;

		String details = StringUtils.formatWord(getResult(configData.details, "details"), !formatWords, true, 1);
		String state = StringUtils.formatWord(getResult(configData.gameState, "gameState"), !formatWords, true, 1);

		final String rawLargeImage = getResult(configData.largeImageKey, "largeImageKey");
		final String rawSmallImage = getResult(configData.smallImageKey, "smallImageKey");

		final DiscordAssets largeAsset = DiscordAssetsUtils.get(rawLargeImage);
		final DiscordAssets smallAsset = DiscordAssetsUtils.get(rawSmallImage);

		String largeImageKey = largeAsset != null ? (largeAsset.getType().equals(DiscordAssets.AssetType.CUSTOM) ?
				getResult(largeAsset.getUrl()) : largeAsset.getName()) : rawLargeImage;
		String smallImageKey = smallAsset != null ? (smallAsset.getType().equals(DiscordAssets.AssetType.CUSTOM) ?
				getResult(smallAsset.getUrl()) : smallAsset.getName()) : rawSmallImage;

		String largeImageText = StringUtils.formatWord(getResult(configData.largeImageText, "largeImageText"), !formatWords, true, 1);
		String smallImageText = StringUtils.formatWord(getResult(configData.smallImageText, "smallImageText"), !formatWords, true, 1);

		final Pair<Boolean, Long> startData = StringUtils.getValidLong(
				getResult(configData.startTimestamp, "startTimestamp")
		);
		long startTimestamp, endTimestamp;
		if (startData.getFirst()) {
			startTimestamp = startData.getSecond();
			final Pair<Boolean, Long> endData = StringUtils.getValidLong(
					getResult(configData.endTimestamp, "endTimestamp")
			);
			endTimestamp = endData.getFirst() ? endData.getSecond() : 0;
		} else {
			startTimestamp = 0;
			endTimestamp = 0;
		}

		final JsonArray buttons = new JsonArray();
		if (!useAsMain || (StringUtils.isNullOrEmpty(JOIN_SECRET) &&
				StringUtils.isNullOrEmpty(MATCH_SECRET) &&
				StringUtils.isNullOrEmpty(SPECTATE_SECRET)
		)) {
			for (Map.Entry<String, Button> buttonElement : configData.buttons.entrySet()) {
				if (buttons.size() >= 2) {
					break;
				}

				final JsonObject buttonObj = new JsonObject();
				final String overrideId = buttonElement.getKey();
				final Button button = buttonElement.getValue();
				if (!StringUtils.isNullOrEmpty(overrideId) &&
						!overrideId.equalsIgnoreCase("default") &&
						!StringUtils.isNullOrEmpty(button.label)) {
					String label = StringUtils.formatWord(
							getResult(button.label, overrideId + ".label"),
							!formatWords, true, 1
					);
					String url = !StringUtils.isNullOrEmpty(button.url) ? getResult(
							button.url, overrideId + ".url"
					) : "";

					label = sanitizePlaceholders(label, 32);
					url = sanitizePlaceholders(url, 512);
					if (!StringUtils.isNullOrEmpty(label) && !StringUtils.isNullOrEmpty(url)) {
						buttonObj.addProperty("label", label);
						buttonObj.addProperty("url", url);
						buttons.add(buttonObj);
					}
				}
			}
		}

		final RichPresence.Builder newRPCData = new RichPresence.Builder()
				.setActivityType(activityType)
				.setState(state = sanitizePlaceholders(state, 128))
				.setDetails(details = sanitizePlaceholders(details, 128))
				.setStartTimestamp(startTimestamp)
				.setEndTimestamp(endTimestamp)
				.setLargeImage(largeImageKey = sanitizePlaceholders(largeImageKey, 256),
						largeImageText = sanitizePlaceholders(largeImageText, 128))
				.setSmallImage(smallImageKey = sanitizePlaceholders(smallImageKey, 256),
						smallImageText = sanitizePlaceholders(smallImageText, 128))
				.setButtons(buttons)
				.setInstance(isInstance);

		state = StringUtils.convertString(state, "UTF-8", false);
		details = StringUtils.convertString(details, "UTF-8", false);

		largeImageKey = StringUtils.convertString(largeImageKey, "UTF-8", false);
		smallImageKey = StringUtils.convertString(smallImageKey, "UTF-8", false);

		largeImageText = StringUtils.convertString(largeImageText, "UTF-8", false);
		smallImageText = StringUtils.convertString(smallImageText, "UTF-8", false);

		final CompiledPresence data = new CompiledPresence(
				activityType, partyPrivacy,
				details, state,
				rawLargeImage, rawSmallImage,
				largeAsset, smallAsset,
				largeImageKey, smallImageKey,
				largeImageText, smallImageText,
				startTimestamp, endTimestamp,
				buttons, isInstance,
				useAsMain
		);

		if (useAsMain) {
			PRESENCE = data;

			newRPCData
					.setParty(
							PARTY_ID = sanitizePlaceholders(PARTY_ID, 128),
							PARTY_SIZE, PARTY_MAX,
							partyPrivacy
					)
					.setMatchSecret(MATCH_SECRET = sanitizePlaceholders(MATCH_SECRET, 128))
					.setJoinSecret(JOIN_SECRET = sanitizePlaceholders(JOIN_SECRET, 128))
					.setSpectateSecret(SPECTATE_SECRET = sanitizePlaceholders(SPECTATE_SECRET, 128));
		}

		return new Pair<>(data, newRPCData.build());
	}

	public CompiledPresence compilePresence(final PresenceData configData) {
		final Pair<CompiledPresence, RichPresence> data = compilePresence(configData, false);
		return data == null ? null : data.getFirst();
	}

	public CompiledPresence compilePresence() {
		return compilePresence(getPresenceData());
	}

	public RichPresence buildRichPresence(final PresenceData configData) {
		final Pair<CompiledPresence, RichPresence> data = compilePresence(configData, true);
		return data == null ? null : data.getSecond();
	}

	public RichPresence buildRichPresence() {
		return buildRichPresence(getPresenceData());
	}

	public PresenceData getPresenceData() {
		if (!forcedData.isEmpty()) {
			for (Supplier<PresenceData> data : forcedData.values()) {
				final PresenceData presenceInfo = data.get();
				if (presenceInfo != null && presenceInfo.enabled && presenceInfo.useAsMain) {
					return presenceInfo;
				}
			}
		}
		return defaultPresence != null ? defaultPresence.get() : null;
	}

	public void onTick() {
		if (isAvailable()) {
			if (REQUESTER_USER != null && SCHEDULER.TIMER <= 0) {
				denyJoinRequest();
			}
		}
	}

	public boolean isAvailable() {
		return STATUS != DiscordStatus.Disconnected && !isClosed() && STATUS != DiscordStatus.Invalid;
	}

	public boolean isClosed() {
		return STATUS == DiscordStatus.Closed;
	}

	public void respondToJoinRequest(final IPCClient.ApprovalMode mode) {
		if (REQUESTER_USER != null) {
			if (STATUS == DiscordStatus.JoinRequest) {
				if (isConnected()) {
					ipc.respondToJoinRequest(REQUESTER_USER, mode);
				}
				STATUS = DiscordStatus.Ready;
			}
			if (SCHEDULER != null) {
				SCHEDULER.TIMER = 0;
			}
			REQUESTER_USER = null;
		}
	}

	public boolean isConnected() {
		return ipc.getStatus() == PipeStatus.CONNECTED;
	}

	public void shutDown(final boolean allowReconnects) {
		if (isAvailable()) {
			try {
				ipc.close();
			} catch (Throwable ex) {
				Constants.LOG.debugError(ex);
			}

			currentPresence = null;
			clearPresenceData();
			STATUS = allowReconnects ? DiscordStatus.Disconnected : DiscordStatus.Closed;

			CURRENT_USER = null;
			CURRENT_TITLE = "";
			cachedImageData.clear();

			Constants.LOG.info(Constants.TRANSLATOR.translate("nekoui.info.shutdown"));
		}
	}

	public void shutDown() {
		shutDown(false);
	}
}

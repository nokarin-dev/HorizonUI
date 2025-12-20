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
package org.nokarin.nekoui.core.commands;

import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import net.minecraft.network.chat.Style;
import org.nokarin.nekoui.core.Constants;
import org.nokarin.nekoui.core.background.BackgroundBuilder;
import org.nokarin.nekoui.core.config.Config;
import org.nokarin.nekoui.core.config.screen.ConfigScreen;

public class NekoUICommand {

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        LiteralArgumentBuilder<CommandSourceStack> command = Commands.literal("nekoui")
                // Main help
                .executes(context -> {
                    showMainHelp(context);
                    return 1;
                })

                // RPC commands
                .then(Commands.literal("rpc")
                        .executes(context -> {
                            RpcCommand.execute(new String[0]);
                            return 1;
                        })
                        .then(Commands.argument("subcommand", StringArgumentType.greedyString())
                                .suggests(RPC_SUGGESTIONS)
                                .executes(context -> {
                                    String args = StringArgumentType.getString(context, "subcommand");
                                    RpcCommand.execute(args.split(" "));
                                    return 1;
                                })
                        )
                )

                // Background commands
                .then(Commands.literal("background")
                        .executes(context -> {
                            showBackgroundInfo(context);
                            return 1;
                        })
                        .then(Commands.literal("set")
                                .then(Commands.argument("name", StringArgumentType.word())
                                        .suggests(BACKGROUND_SUGGESTIONS)
                                        .executes(context -> {
                                            String bgName = StringArgumentType.getString(context, "name");
                                            setBackground(context, bgName);
                                            return 1;
                                        })
                                )
                        )
                        .then(Commands.literal("list")
                                .executes(context -> {
                                    listBackgrounds(context);
                                    return 1;
                                })
                        )
                        .then(Commands.literal("info")
                                .executes(context -> {
                                    showBackgroundInfo(context);
                                    return 1;
                                })
                        )
                        .then(Commands.literal("fps")
                                .then(Commands.argument("fps", StringArgumentType.word())
                                        .executes(context -> {
                                            String fpsStr = StringArgumentType.getString(context, "fps");
                                            setBackgroundFPS(context, fpsStr);
                                            return 1;
                                        })
                                )
                        )
                        .then(Commands.literal("config")
                                .executes(context -> {
                                    openBackgroundConfig(context);
                                    return 1;
                                })
                        )
                )

                // Config commands
                .then(Commands.literal("config")
                        .executes(context -> {
                            openBackgroundConfig(context);
                            return 1;
                        })
                        .then(Commands.literal("reload")
                                .executes(context -> {
                                    reloadConfig(context);
                                    return 1;
                                })
                        )
                        .then(Commands.literal("reset")
                                .executes(context -> {
                                    resetConfig(context);
                                    return 1;
                                })
                        )
                )

                // Reload command (shorthand)
                .then(Commands.literal("reload")
                        .executes(context -> {
                            reloadConfig(context);
                            return 1;
                        })
                )

                // Version/Info commands
                .then(Commands.literal("version")
                        .executes(context -> {
                            showVersion(context);
                            return 1;
                        })
                )

                .then(Commands.literal("info")
                        .executes(context -> {
                            showInfo(context);
                            return 1;
                        })
                )

                // Help command
                .then(Commands.literal("help")
                        .executes(context -> {
                            showMainHelp(context);
                            return 1;
                        })
                        .then(Commands.argument("topic", StringArgumentType.word())
                                .suggests(HELP_TOPIC_SUGGESTIONS)
                                .executes(context -> {
                                    String topic = StringArgumentType.getString(context, "topic");
                                    showTopicHelp(context, topic);
                                    return 1;
                                })
                        )
                );

        dispatcher.register(command);
    }

    // Suggestion providers
    private static final SuggestionProvider<CommandSourceStack> RPC_SUGGESTIONS = (context, builder) -> {
        String input = builder.getRemaining().toLowerCase();
        String[] args = input.isEmpty() ? new String[0] : input.split(" ");

        for (String suggestion : RpcCommand.getTabCompletions(args)) {
            if (suggestion.toLowerCase().startsWith(args.length > 0 ? args[args.length - 1] : "")) {
                builder.suggest(suggestion);
            }
        }

        return builder.buildFuture();
    };

    private static final SuggestionProvider<CommandSourceStack> BACKGROUND_SUGGESTIONS = (context, builder) -> {
        String[] backgrounds = org.nokarin.nekoui.core.background.Background.getAvailableBackgrounds();
        for (String bg : backgrounds) {
            builder.suggest(bg);
        }
        return builder.buildFuture();
    };

    private static final SuggestionProvider<CommandSourceStack> HELP_TOPIC_SUGGESTIONS = (context, builder) -> {
        String[] topics = {"background", "rpc", "config", "commands"};
        for (String topic : topics) {
            builder.suggest(topic);
        }
        return builder.buildFuture();
    };

    // Command implementations
    private static void showMainHelp(CommandContext<CommandSourceStack> context) {
        sendHeader(context, "NekoUI Commands");
        sendMessage(context, "§b/nekoui help [topic] §7- Show detailed help");
        sendMessage(context, "§b/nekoui version §7- Show NekoUI version");
        sendMessage(context, "§b/nekoui info §7- Show system information");
        sendMessage(context, "");
        sendMessage(context, "§b/nekoui background §7- Background management");
        sendMessage(context, "§b/nekoui rpc §7- Discord RPC settings");
        sendMessage(context, "§b/nekoui config §7- Configuration management");
        sendMessage(context, "");
        sendMessage(context, "§7Use §f/nekoui help <topic> §7for detailed information");
    }

    private static void showTopicHelp(CommandContext<CommandSourceStack> context, String topic) {
        switch (topic.toLowerCase()) {
            case "background" -> showBackgroundHelp(context);
            case "rpc" -> RpcCommand.execute(new String[0]);
            case "config" -> showConfigHelp(context);
            case "commands" -> showMainHelp(context);
            default -> {
                sendMessage(context, "§cUnknown help topic: " + topic, true);
                sendMessage(context, "§7Available topics: background, rpc, config, commands");
            }
        }
    }

    private static void showBackgroundHelp(CommandContext<CommandSourceStack> context) {
        sendHeader(context, "Background Commands");
        sendMessage(context, "§b/nekoui background §7- Show current background info");
        sendMessage(context, "§b/nekoui background list §7- List available backgrounds");
        sendMessage(context, "§b/nekoui background set <name> §7- Change background");
        sendMessage(context, "§b/nekoui background fps <value> §7- Set animation FPS (1-60)");
        sendMessage(context, "§b/nekoui background config §7- Open background config GUI");
        sendMessage(context, "§b/nekoui background info §7- Show detailed background info");
    }

    private static void showConfigHelp(CommandContext<CommandSourceStack> context) {
        sendHeader(context, "Config Commands");
        sendMessage(context, "§b/nekoui config §7- Open configuration GUI");
        sendMessage(context, "§b/nekoui config reload §7- Reload configuration from disk");
        sendMessage(context, "§b/nekoui config reset §7- Reset all settings to default");
    }

    private static void showBackgroundInfo(CommandContext<CommandSourceStack> context) {
        String currentBg = BackgroundBuilder.getBackgroundName();
        int frameCount = BackgroundBuilder.getFrameCount();
        int currentFrame = BackgroundBuilder.getCurrentFrameIndex();
        boolean isAnimated = BackgroundBuilder.isAnimated();
        int fps = Config.getInstance().getBackgroundFrame();

        sendHeader(context, "Current Background");
        sendMessage(context, "§6Name: §b" + currentBg);
        sendMessage(context, "§6Type: §b" + (isAnimated ? "Animated" : "Static"));

        if (isAnimated) {
            sendMessage(context, "§6Frames: §b" + frameCount);
            sendMessage(context, "§6Current Frame: §b" + (currentFrame + 1) + "/" + frameCount);
            sendMessage(context, "§6FPS: §b" + fps);
        }

        sendMessage(context, "§6Path: §7" + BackgroundBuilder.getBackgroundPath());
    }

    private static void listBackgrounds(CommandContext<CommandSourceStack> context) {
        String[] backgrounds = org.nokarin.nekoui.core.background.Background.getAvailableBackgrounds();
        String currentBg = BackgroundBuilder.getBackgroundName();

        sendHeader(context, "Available Backgrounds");

        if (backgrounds.length == 0) {
            sendMessage(context, "§cNo backgrounds found!");
            return;
        }

        for (String bg : backgrounds) {
            boolean isCurrent = bg.equalsIgnoreCase(currentBg);
            String marker = isCurrent ? " §a✓ §7(current)" : "";
            sendMessage(context, "§b" + bg + marker);
        }

        sendMessage(context, "");
        sendMessage(context, "§7Use §f/nekoui background set <name> §7to change");
    }

    private static void setBackground(CommandContext<CommandSourceStack> context, String name) {
        try {
            Config.getInstance().setBackground(name);
            BackgroundBuilder.selectBackground(name);
            sendMessage(context, "§6Background set to: §b" + name);
        } catch (Exception e) {
            sendMessage(context, "§cFailed to set background: " + e.getMessage(), true);
        }
    }

    private static void setBackgroundFPS(CommandContext<CommandSourceStack> context, String fpsStr) {
        try {
            int fps = Integer.parseInt(fpsStr);

            if (fps < 1 || fps > 60) {
                sendMessage(context, "§cFPS must be between 1 and 60", true);
                return;
            }

            Config.getInstance().setBackgroundFrame(fps);
            sendMessage(context, "§6Background FPS set to: §b" + fps);
        } catch (NumberFormatException e) {
            sendMessage(context, "§cInvalid FPS value: " + fpsStr, true);
        }
    }

    private static void openBackgroundConfig(CommandContext<CommandSourceStack> context) {
        Minecraft.getInstance().tell(() -> {
            Minecraft mc = Minecraft.getInstance();
            mc.setScreen(new ConfigScreen(mc.screen));
        });
        sendMessage(context, "§6Opening background configuration...");
    }

    private static void reloadConfig(CommandContext<CommandSourceStack> context) {
        try {
            Config.getInstance().load();
            BackgroundBuilder.selectBackground(Config.getInstance().getBackground());
            sendMessage(context, "§aConfiguration reloaded successfully!");
        } catch (Exception e) {
            sendMessage(context, "§cFailed to reload config: " + e.getMessage(), true);
        }
    }

    private static void resetConfig(CommandContext<CommandSourceStack> context) {
        try {
            Config.getInstance().setBackground("default");
            Config.getInstance().setBackgroundFrame(20);
            BackgroundBuilder.selectBackground("default");
            sendMessage(context, "§aConfiguration reset to defaults!");
        } catch (Exception e) {
            sendMessage(context, "§cFailed to reset config: " + e.getMessage(), true);
        }
    }

    private static void showVersion(CommandContext<CommandSourceStack> context) {
        sendHeader(context, "NekoUI Version");
        sendMessage(context, "§6Version: §b" + Constants.VERSION_ID);
        sendMessage(context, "§6Minecraft: §b" + Constants.MCVersion);
        sendMessage(context, "§6Mod ID: §7" + Constants.MOD_NAMESPACE);
    }

    private static void showInfo(CommandContext<CommandSourceStack> context) {
        Minecraft mc = Minecraft.getInstance();

        sendHeader(context, "NekoUI System Info");
        sendMessage(context, "§6Version: §b" + Constants.VERSION_ID);
        sendMessage(context, "§6Minecraft: §b" + Constants.MCVersion);

        // Screen info
        int width = mc.getWindow().getGuiScaledWidth();
        int height = mc.getWindow().getGuiScaledHeight();
        sendMessage(context, "§6Screen: §b" + width + "x" + height);

        // Background info
        String bg = BackgroundBuilder.getBackgroundName();
        boolean animated = BackgroundBuilder.isAnimated();
        sendMessage(context, "§6Background: §b" + bg + " §7(" + (animated ? "animated" : "static") + ")");

        // RPC status
        boolean rpcEnabled = Config.getInstance().isDiscordRpcEnabled();
        sendMessage(context, "§6Discord RPC: " + (rpcEnabled ? "§aEnabled" : "§cDisabled"));
    }

    // Utility methods
    private static void sendHeader(CommandContext<CommandSourceStack> context, String title) {
        sendMessage(context, "§6========== §b" + title + " §6==========");
    }

    private static void sendMessage(CommandContext<CommandSourceStack> context, String message) {
        sendMessage(context, message, false);
    }

    private static void sendMessage(CommandContext<CommandSourceStack> context, String message, boolean isError) {
        Component text = Component.literal(message);
        if (isError) {
            text = text.copy().withStyle(Style.EMPTY.withColor(ChatFormatting.RED));
        }
        context.getSource().sendSystemMessage(text);
    }
}

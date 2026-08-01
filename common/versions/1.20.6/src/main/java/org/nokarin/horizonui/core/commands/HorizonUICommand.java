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
package org.nokarin.horizonui.core.commands;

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
import org.nokarin.horizonui.core.Constants;
import org.nokarin.horizonui.core.background.BackgroundBuilder;
import org.nokarin.horizonui.core.config.Config;
import org.nokarin.horizonui.core.config.screen.ConfigScreen;

public class HorizonUICommand {

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        LiteralArgumentBuilder<CommandSourceStack> command = Commands.literal("horizonui")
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
        String[] backgrounds = org.nokarin.horizonui.core.background.Background.getAvailableBackgrounds();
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
        sendHeader(context, "HorizonUI Commands");
        sendMessage(context, "§b/nekoui help [topic] §7- Show detailed help");
        sendMessage(context, "§b/nekoui version §7- Show HorizonUI version");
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
        String[] backgrounds = org.nokarin.horizonui.core.background.Background.getAvailableBackgrounds();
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
        sendHeader(context, "HorizonUI Version");
        sendMessage(context, "§6Version: §b" + Constants.VERSION_ID);
        sendMessage(context, "§6Minecraft: §b" + Constants.MCVersion);
        sendMessage(context, "§6Mod ID: §7" + Constants.MOD_NAMESPACE);
    }

    private static void showInfo(CommandContext<CommandSourceStack> context) {
        Minecraft mc = Minecraft.getInstance();

        sendHeader(context, "HorizonUI System Info");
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

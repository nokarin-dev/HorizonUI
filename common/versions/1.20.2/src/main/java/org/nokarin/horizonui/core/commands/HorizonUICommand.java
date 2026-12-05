/**
 * Copyright © 2026 nokarin. All Rights Reserved.
 * <p>
 * HorizonUI Source Available License. The terms are in the LICENSE file.
 * You may read this file and submit a contribution to the official repository.
 * You may not redistribute, rebrand, or publish a copy of this code.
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
                .executes(context -> {
                    showMainHelp(context);
                    return 1;
                })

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

                .then(Commands.literal("reload")
                        .executes(context -> {
                            reloadConfig(context);
                            return 1;
                        })
                )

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

        int width = mc.getWindow().getGuiScaledWidth();
        int height = mc.getWindow().getGuiScaledHeight();
        sendMessage(context, "§6Screen: §b" + width + "x" + height);

        String bg = BackgroundBuilder.getBackgroundName();
        boolean animated = BackgroundBuilder.isAnimated();
        sendMessage(context, "§6Background: §b" + bg + " §7(" + (animated ? "animated" : "static") + ")");

        boolean rpcEnabled = Config.getInstance().isDiscordRpcEnabled();
        sendMessage(context, "§6Discord RPC: " + (rpcEnabled ? "§aEnabled" : "§cDisabled"));
    }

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

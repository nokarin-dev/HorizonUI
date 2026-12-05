/**
 * Copyright © 2026 nokarin. All Rights Reserved.
 * <p>
 * HorizonUI Source Available License. The terms are in the LICENSE file.
 * You may read this file and submit a contribution to the official repository.
 * You may not redistribute, rebrand, or publish a copy of this code.
 */
package org.nokarin.horizonui.core.commands;

import org.nokarin.horizonui.core.Constants;
import org.nokarin.horizonui.core.background.BackgroundBuilder;
import org.nokarin.horizonui.core.config.Config;
import org.nokarin.horizonui.utils.McCompat;

import net.minecraft.network.chat.Style;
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

public class HorizonUICommand {

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        LiteralArgumentBuilder<CommandSourceStack> command = Commands.literal("HorizonUI")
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

                .then(Commands.literal("config")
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

    private static final SuggestionProvider<CommandSourceStack> HELP_TOPIC_SUGGESTIONS = (context, builder) -> {
        String[] topics = {"rpc", "config", "commands"};
        for (String topic : topics) {
            builder.suggest(topic);
        }
        return builder.buildFuture();
    };

    private static void showMainHelp(CommandContext<CommandSourceStack> context) {
        sendHeader(context, "HorizonUI Commands");
        sendMessage(context, "§b/horizonui help [topic] §7- Show detailed help");
        sendMessage(context, "§b/horizonui version §7- Show HorizonUI version");
        sendMessage(context, "§b/horizonui info §7- Show system information");
        sendMessage(context, "");
        sendMessage(context, "§b/9HorizonUI rpc §7- Discord RPC settings");
        sendMessage(context, "§b/horizonui config §7- Configuration management");
        sendMessage(context, "");
        sendMessage(context, "§7Use §f/horizonui help <topic> §7for detailed information");
    }

    private static void showTopicHelp(CommandContext<CommandSourceStack> context, String topic) {
        switch (topic.toLowerCase()) {
            case "rpc" -> RpcCommand.execute(new String[0]);
            case "config" -> showConfigHelp(context);
            case "commands" -> showMainHelp(context);
            default -> {
                sendMessage(context, "§cUnknown help topic: " + topic, true);
                sendMessage(context, "§7Available topics: rpc, config, commands");
            }
        }
    }

    private static void showConfigHelp(CommandContext<CommandSourceStack> context) {
        sendHeader(context, "Config Commands");
        sendMessage(context, "§b/horizonui config reload §7- Reload configuration from disk");
        sendMessage(context, "§b/horizonui config reset §7- Reset all settings to default");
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
        McCompat.sendSourceMessage(context.getSource(), text);
    }
}

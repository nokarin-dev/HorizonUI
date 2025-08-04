package org.nokarin.nekoui.core.commands;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.SuggestionProvider;

public class NekoUICommand {

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        LiteralArgumentBuilder<CommandSourceStack> command = Commands.literal("nekoui")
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
//                .then(Commands.literal("background")
//                        .executes(context -> {
//                            sendMessage(context, "§6Current background: §b" + org.nokarin.nekoui.core.config.Config.getInstance().getBackground());
//                            return 1;
//                        })
//                        .then(Commands.argument("name", StringArgumentType.word())
//                                .executes(context -> {
//                                    String bg = StringArgumentType.getString(context, "name");
//                                    org.nokarin.nekoui.core.config.Config.getInstance().setBackground(bg);
//                                    sendMessage(context, "§6Background set to: §b" + bg);
//                                    return 1;
//                                })
//                        )
//                )
//                .then(Commands.literal("performance")
//                        .executes(context -> {
//                            boolean lowQuality = org.nokarin.nekoui.core.config.Config.getInstance().isLowQualityMode();
//                            sendMessage(context, "§6Low quality mode: " + (lowQuality ? "§aEnabled" : "§cDisabled"));
//                            return 1;
//                        })
//                        .then(Commands.argument("mode", StringArgumentType.word())
//                                .suggests((context, builder) -> {
//                                    builder.suggest("true");
//                                    builder.suggest("false");
//                                    builder.suggest("auto");
//                                    return builder.buildFuture();
//                                })
//                                .executes(context -> {
//                                    String mode = StringArgumentType.getString(context, "mode");
//                                    if (mode.equals("auto")) {
//                                        // Toggle auto detection
//                                        sendMessage(context, "§6Auto performance detection enabled");
//                                    } else {
//                                        boolean enable = parseBoolean(mode);
//                                        org.nokarin.nekoui.core.config.Config.getInstance().setLowQualityMode(enable);
//                                        sendMessage(context, "§6Low quality mode " + (enable ? "§aenabled" : "§cdisabled"));
//                                    }
//                                    return 1;
//                                })
//                        )
//                )
                .then(Commands.literal("reload")
                        .executes(context -> {
                            org.nokarin.nekoui.core.config.Config.getInstance().load();
                            sendMessage(context, "§6NekoUI configuration reloaded!");
                            return 1;
                        })
                )
                .then(Commands.literal("help")
                        .executes(context -> {
                            showHelp(context);
                            return 1;
                        })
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

    private static void sendMessage(CommandContext<CommandSourceStack> context, String message) {
        context.getSource().sendSystemMessage(Component.literal(message));
    }

    private static void showHelp(CommandContext<CommandSourceStack> context) {
        sendMessage(context, "§6=== NekoUI Commands ===");
        sendMessage(context, "§b/nekoui rpc §7- Manage Discord RPC settings");
        sendMessage(context, "§b/nekoui reload §7- Reload configuration");
        sendMessage(context, "§b/nekoui help §7- Show this help");
        sendMessage(context, "");
        sendMessage(context, "§7Use §f/nekoui rpc §7for detailed RPC commands");
    }

    private static boolean parseBoolean(String value) {
        return value.equalsIgnoreCase("true") ||
                value.equalsIgnoreCase("yes") ||
                value.equalsIgnoreCase("on") ||
                value.equalsIgnoreCase("1");
    }
}

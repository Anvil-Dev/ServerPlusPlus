package dev.anvilcraft.rg.server.commands;

import com.mojang.brigadier.CommandDispatcher;
import dev.anvilcraft.rg.api.RGValidator;
import dev.anvilcraft.rg.api.server.TranslationUtil;
import dev.anvilcraft.rg.server.ServerPlusPlusServerRules;
import dev.anvilcraft.rg.tools.ModCommands;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.server.level.ServerPlayer;
import org.jetbrains.annotations.NotNull;

import java.util.Comparator;
import java.util.List;

/**
 * {@code /ping [player]} and {@code /pings} commands.
 */
public final class PingCommand {
    private PingCommand() {
    }

    public static void register(@NotNull CommandDispatcher<CommandSourceStack> dispatcher) {
        var perm = RGValidator.CommandRuleValidator.requirePermission(() -> ServerPlusPlusServerRules.commandPing);

        dispatcher.register(ModCommands.root(dispatcher, "ping")
            .requires(perm)
            .executes(ctx -> {
                ServerPlayer player = ctx.getSource().getPlayerOrException();
                return sendPing(ctx.getSource(), player);
            })
            .then(Commands.argument("player", EntityArgument.player())
                .executes(ctx -> sendPing(ctx.getSource(), EntityArgument.getPlayer(ctx, "player")))));

        dispatcher.register(ModCommands.root(dispatcher, "pings")
            .requires(perm)
            .executes(ctx -> {
                List<ServerPlayer> players = ctx.getSource().getServer().getPlayerList().getPlayers().stream()
                    .sorted(Comparator.comparingInt(p -> p.connection.latency()))
                    .toList();
                ctx.getSource().sendSuccess(() -> TranslationUtil.trans("server_plus_plus.commands.ping.list.header", String.valueOf(players.size()))
                    .withStyle(ChatFormatting.GOLD), false);
                for (ServerPlayer p : players) {
                    int ms = p.connection.latency();
                    ctx.getSource().sendSuccess(() -> TranslationUtil.trans("server_plus_plus.commands.ping.list.row", p.getScoreboardName(), String.valueOf(ms))
                        .withStyle(pingColor(ms)), false);
                }
                return players.size();
            }));
    }

    private static int sendPing(CommandSourceStack src, ServerPlayer target) {
        int ms = target.connection.latency();
        src.sendSuccess(() -> TranslationUtil.trans("server_plus_plus.commands.ping.single", target.getScoreboardName(), String.valueOf(ms))
            .withStyle(pingColor(ms)), false);
        return ms;
    }

    private static ChatFormatting pingColor(int ms) {
        if (ms < 80) return ChatFormatting.GREEN;
        if (ms < 180) return ChatFormatting.YELLOW;
        return ChatFormatting.RED;
    }
}

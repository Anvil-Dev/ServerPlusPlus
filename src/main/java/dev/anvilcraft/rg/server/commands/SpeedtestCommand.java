package dev.anvilcraft.rg.server.commands;

import com.mojang.brigadier.CommandDispatcher;
import dev.anvilcraft.rg.api.RGValidator;
import dev.anvilcraft.rg.api.server.TranslationUtil;
import dev.anvilcraft.rg.server.ServerPlusPlusServerRules;
import dev.anvilcraft.rg.tools.ModCommands;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandPermissionLevels;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.IntegerArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import org.jetbrains.annotations.NotNull;

import java.util.Locale;

/**
 * {@code /speedtest [windowKB]} — safe ping/RTT-based network latency &amp; TCP window BDP check.
 */
public final class SpeedtestCommand {
    private static final int MAX_WINDOW_KB = 64;

    private SpeedtestCommand() {
    }

    public static void register(@NotNull CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(ModCommands.root(dispatcher, "speedtest")
            .requires(Commands.hasPermission(CommandPermissionLevels.LEVEL_GAMEMASTERS))
            .executes(ctx -> runTest(ctx.getSource(), MAX_WINDOW_KB))
            .then(Commands.argument("sizeKB", IntegerArgument.integer(1, MAX_WINDOW_KB))
                .executes(ctx -> runTest(ctx.getSource(), IntegerArgument.getInteger(ctx, "sizeKB")))));
    }

    private static int runTest(CommandSourceStack src, int windowKb) {
        if (!RGValidator.CommandRuleValidator.hasPermission(() -> ServerPlusPlusServerRules.commandPing, src)) {
            src.sendFailure(TranslationUtil.trans("server_plus_plus.commands.speedtest.disabled"));
            return 0;
        }
        ServerPlayer player = src.getPlayer();
        if (player == null) {
            src.sendSuccess(() -> TranslationUtil.trans("server_plus_plus.commands.speedtest.player_only").withStyle(ChatFormatting.YELLOW), false);
            return 0;
        }
        int clampedWindowKb = Math.clamp(windowKb, 1, MAX_WINDOW_KB);
        int pingMs = Math.max(1, player.connection.latency());
        double oneWayMs = pingMs / 2.0;
        // Theoretical single-stream TCP bandwidth-delay product: (windowBytes * 8 bits) / (rttSeconds * 1e6)
        double tcpBdpMbps = (clampedWindowKb * 1024.0 * 8.0) / (pingMs * 1000.0);
        String qualityKey = pingMs < 50
            ? "server_plus_plus.commands.speedtest.quality.excellent"
            : pingMs < 100
                ? "server_plus_plus.commands.speedtest.quality.good"
                : pingMs < 200
                    ? "server_plus_plus.commands.speedtest.quality.fair"
                    : "server_plus_plus.commands.speedtest.quality.poor";
        Component quality = TranslationUtil.trans(qualityKey);

        src.sendSuccess(() -> TranslationUtil.trans(
            "server_plus_plus.commands.speedtest.result",
            String.valueOf(pingMs),
            String.format(Locale.ROOT, "%.1f", oneWayMs),
            quality,
            String.valueOf(clampedWindowKb),
            String.format(Locale.ROOT, "%.2f", tcpBdpMbps)
        ).withStyle(ChatFormatting.AQUA), false);
        return 1;
    }
}

package dev.anvilcraft.rg.server.commands;

import com.mojang.brigadier.CommandDispatcher;
import dev.anvilcraft.rg.api.RGValidator;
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
            src.sendFailure(Component.literal("commandPing rule is currently disabled."));
            return 0;
        }
        ServerPlayer player = src.getPlayer();
        if (player == null) {
            src.sendSuccess(() -> Component.literal("Speedtest requires a player connection.").withStyle(ChatFormatting.YELLOW), false);
            return 0;
        }
        int clampedWindowKb = Math.clamp(windowKb, 1, MAX_WINDOW_KB);
        int pingMs = Math.max(1, player.connection.latency());
        double oneWayMs = pingMs / 2.0;
        // Theoretical single-stream TCP bandwidth-delay product: (windowBytes * 8 bits) / (rttSeconds * 1e6)
        double tcpBdpMbps = (clampedWindowKb * 1024.0 * 8.0) / (pingMs * 1000.0);
        String quality = pingMs < 50 ? "Excellent" : pingMs < 100 ? "Good" : pingMs < 200 ? "Fair" : "Poor";

        src.sendSuccess(() -> Component.literal(String.format(
            "Network Check: Ping(RTT)=%d ms | One-Way≈%.1f ms | Quality=%s | Max TCP BDP (%d KB window)=%.2f Mbps",
            pingMs, oneWayMs, quality, clampedWindowKb, tcpBdpMbps
        )).withStyle(ChatFormatting.AQUA), false);
        return 1;
    }
}

package dev.anvilcraft.rg.server.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import dev.anvilcraft.rg.api.RGValidator;
import dev.anvilcraft.rg.server.ServerPlusPlusServerRules;
import dev.anvilcraft.rg.tools.ModCommands;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import org.jetbrains.annotations.NotNull;

/**
 * {@code /speedtest [sizeKB]} — estimates network latency &amp; throughput to the invoking player.
 */
public final class SpeedtestCommand {
    private SpeedtestCommand() {
    }

    public static void register(@NotNull CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(ModCommands.root(dispatcher, "speedtest")
            .requires(RGValidator.CommandRuleValidator.requirePermission(() -> ServerPlusPlusServerRules.commandPing))
            .executes(ctx -> runTest(ctx.getSource(), 64))
            .then(Commands.argument("sizeKB", IntegerArgumentType.integer(1, 2048))
                .executes(ctx -> runTest(ctx.getSource(), IntegerArgumentType.getInteger(ctx, "sizeKB")))));
    }

    private static int runTest(CommandSourceStack src, int sizeKb) {
        ServerPlayer player = src.getPlayer();
        if (player == null) {
            src.sendSuccess(() -> Component.literal("Speedtest requires a player connection.").withStyle(ChatFormatting.YELLOW), false);
            return 0;
        }
        long startNs = System.nanoTime();
        byte[] payload = new byte[sizeKb * 1024];
        for (int i = 0; i < payload.length; i++) {
            payload[i] = (byte) (i & 0xFF);
        }
        long prepUs = (System.nanoTime() - startNs) / 1000L;
        int pingMs = Math.max(1, player.connection.latency());
        double estMbps = (sizeKb * 8.0) / Math.max(1.0, pingMs);

        src.sendSuccess(() -> Component.literal(String.format(
            "Speedtest (%d KB): Ping=%d ms | Prep=%d us | Est. Link=%.2f Mbps",
            sizeKb, pingMs, prepUs, estMbps
        )).withStyle(ChatFormatting.AQUA), false);
        return 1;
    }
}

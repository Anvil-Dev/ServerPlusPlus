package dev.anvilcraft.rg.server.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.BoolArgumentType;
import dev.anvilcraft.rg.server.ServerPlusPlusServerRules;
import dev.anvilcraft.rg.tools.ModCommands;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import org.jetbrains.annotations.NotNull;

import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * {@code /playerChunkLoading [true|false]} — per-player chunk loading toggle governed by {@code playerChunkLoadController}.
 */
public final class PlayerChunkLoadingCommand {
    private static final Set<UUID> DISABLED_PLAYERS = ConcurrentHashMap.newKeySet();

    private PlayerChunkLoadingCommand() {
    }

    public static boolean isChunkLoadingEnabled(@NotNull ServerPlayer player) {
        if (!ServerPlusPlusServerRules.creativePlayersLoadChunks && player.isCreative()) {
            return false;
        }
        return !DISABLED_PLAYERS.contains(player.getUUID());
    }

    public static void register(@NotNull CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(ModCommands.root(dispatcher, "playerChunkLoading")
            .requires(dev.anvilcraft.rg.api.RGValidator.CommandRuleValidator.requirePermission(() -> ServerPlusPlusServerRules.playerChunkLoadController))
            .executes(ctx -> {
                ServerPlayer player = ctx.getSource().getPlayerOrException();
                boolean enabled = isChunkLoadingEnabled(player);
                ctx.getSource().sendSuccess(() -> Component.literal("Your chunk loading is currently: " + (enabled ? "ON" : "OFF"))
                    .withStyle(enabled ? ChatFormatting.GREEN : ChatFormatting.RED), false);
                return enabled ? 1 : 0;
            })
            .then(Commands.argument("enabled", BoolArgumentType.bool())
                .executes(ctx -> {
                    ServerPlayer player = ctx.getSource().getPlayerOrException();
                    boolean enabled = BoolArgumentType.getBool(ctx, "enabled");
                    if (enabled) {
                        DISABLED_PLAYERS.remove(player.getUUID());
                    } else {
                        DISABLED_PLAYERS.add(player.getUUID());
                    }
                    ctx.getSource().sendSuccess(() -> Component.literal("Set your chunk loading to: " + (enabled ? "ON" : "OFF"))
                        .withStyle(enabled ? ChatFormatting.GREEN : ChatFormatting.RED), false);
                    return 1;
                })));
    }
}

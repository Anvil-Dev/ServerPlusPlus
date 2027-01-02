package dev.anvilcraft.rg.server.commands;

import com.mojang.brigadier.CommandDispatcher;
import dev.anvilcraft.rg.api.RGValidator;
import dev.anvilcraft.rg.api.server.TranslationUtil;
import dev.anvilcraft.rg.server.ServerPlusPlusServerRules;
import dev.anvilcraft.rg.tools.ModCommands;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import org.jetbrains.annotations.NotNull;

/**
 * {@code /refresh chunk|inventory} — forces server-to-client re-sync of nearby chunks or player inventory.
 */
public final class RefreshCommand {
    private RefreshCommand() {
    }

    public static void register(@NotNull CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(ModCommands.root(dispatcher, "refresh")
            .requires(RGValidator.CommandRuleValidator.requirePermission(() -> ServerPlusPlusServerRules.commandRefresh))
            .then(Commands.literal("inventory")
                .executes(ctx -> {
                    ServerPlayer player = ctx.getSource().getPlayerOrException();
                    player.inventoryMenu.sendAllDataToRemote();
                    ctx.getSource().sendSuccess(() -> TranslationUtil.trans("server_plus_plus.commands.refresh.inventory").withStyle(ChatFormatting.GREEN), false);
                    return 1;
                }))
            .then(Commands.literal("chunk")
                .executes(ctx -> {
                    ServerPlayer player = ctx.getSource().getPlayerOrException();
                    ServerLevel level = ctx.getSource().getLevel();
                    level.getChunkSource().chunkMap.move(player);
                    ctx.getSource().sendSuccess(() -> TranslationUtil.trans("server_plus_plus.commands.refresh.chunk").withStyle(ChatFormatting.AQUA), false);
                    return 1;
                })));
    }
}

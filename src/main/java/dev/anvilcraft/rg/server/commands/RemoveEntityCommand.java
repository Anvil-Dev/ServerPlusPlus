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
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.NotNull;

import java.util.Collection;

/**
 * {@code /removeentity <targets>} — safely discards non-player entities without triggering death drops.
 */
public final class RemoveEntityCommand {
    private RemoveEntityCommand() {
    }

    public static void register(@NotNull CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(ModCommands.root(dispatcher, "removeentity")
            .requires(RGValidator.CommandRuleValidator.requirePermission(() -> ServerPlusPlusServerRules.commandRemoveEntity))
            .then(Commands.argument("targets", EntityArgument.entities())
                .executes(ctx -> {
                    Collection<? extends Entity> targets = EntityArgument.getEntities(ctx, "targets");
                    int removed = 0;
                    for (Entity e : targets) {
                        if (e instanceof Player) continue;
                        e.discard();
                        removed++;
                    }
                    final int count = removed;
                    ctx.getSource().sendSuccess(() -> TranslationUtil.trans("server_plus_plus.commands.remove_entity.success", String.valueOf(count))
                        .withStyle(ChatFormatting.GREEN), true);
                    return count;
                })));
    }
}

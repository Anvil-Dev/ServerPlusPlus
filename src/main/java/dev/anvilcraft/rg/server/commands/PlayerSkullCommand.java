package dev.anvilcraft.rg.server.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import dev.anvilcraft.rg.api.RGValidator;
import dev.anvilcraft.rg.api.server.TranslationUtil;
import dev.anvilcraft.rg.server.ServerPlusPlusServerRules;
import dev.anvilcraft.rg.tools.ModCommands;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.StringArgument;
import net.minecraft.commands.arguments.selector.EntitySelectorParser;
import net.minecraft.commands.suggestions.SuggestionContext;
import net.minecraft.commands.suggestions.SuggestionProviders;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ResolvableProfile;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;

/**
 * {@code /getPlayerSkull [name|selector]} — gives a player head item for the requested player (defaults to self).
 */
public final class PlayerSkullCommand {
    private PlayerSkullCommand() {
    }

    public static void register(@NotNull CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(ModCommands.root(dispatcher, "getPlayerSkull")
            .requires(RGValidator.CommandRuleValidator.requirePermission(() -> ServerPlusPlusServerRules.commandGetPlayerSkull))
            .executes(ctx -> {
                ServerPlayer player = ctx.getSource().getPlayerOrException();
                return giveSkull(ctx.getSource(), player, player.getGameProfile().name());
            })
            .then(Commands.argument("name", StringArgument.greedyString())
                .suggests(SuggestionProviders.serverOnly((server, ctx, builder) -> {
                    List<String> suggestions = new ArrayList<>();
                    suggestions.add("@s");
                    suggestions.addAll(List.of(server.getPlayerNames()));
                    return SuggestionContext.suggest(suggestions, builder);
                }))
                .executes(ctx -> {
                    ServerPlayer player = ctx.getSource().getPlayerOrException();
                    String raw = StringArgument.getString(ctx, "name").trim();
                    String targetName = resolveTargetName(ctx.getSource(), raw);
                    return giveSkull(ctx.getSource(), player, targetName);
                })));
    }

    private static @NotNull String resolveTargetName(@NotNull CommandSourceStack source, @NotNull String raw)
        throws CommandSyntaxException {
        if (raw.startsWith("@")) {
            return new EntitySelectorParser(new StringReader(raw), true).parse().findSinglePlayer(source).getGameProfile().name();
        }
        return raw;
    }

    private static int giveSkull(@NotNull CommandSourceStack source, @NotNull ServerPlayer receiver, @NotNull String name) {
        if (name.isEmpty()) {
            source.sendFailure(TranslationUtil.trans("server_plus_plus.commands.player_skull.empty"));
            return 0;
        }
        ItemStack head = new ItemStack(Items.PLAYER_HEAD);
        head.set(DataComponents.PROFILE, ResolvableProfile.createUnresolved(name));
        if (!receiver.getInventory().add(head)) {
            receiver.spawnAtLocation(source.getLevel(), head);
        }
        source.sendSuccess(() -> TranslationUtil.trans("server_plus_plus.commands.player_skull.success", name)
            .withStyle(ChatFormatting.GREEN), false);
        return 1;
    }
}

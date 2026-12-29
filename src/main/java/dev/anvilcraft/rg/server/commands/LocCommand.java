package dev.anvilcraft.rg.server.commands;

import com.google.gson.annotations.SerializedName;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import dev.anvilcraft.rg.api.RGValidator;
import dev.anvilcraft.rg.api.server.TranslationUtil;
import dev.anvilcraft.rg.server.ServerPlusPlusServerRules;
import dev.anvilcraft.rg.tools.FilesUtil;
import dev.anvilcraft.rg.tools.IdGenerator;
import dev.anvilcraft.rg.tools.ModCommands;
import dev.anvilcraft.rg.tools.PosUtils;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.IntegerArgument;
import net.minecraft.commands.arguments.LongArgument;
import net.minecraft.commands.arguments.StringArgument;
import net.minecraft.commands.suggestions.SuggestionContext;
import net.minecraft.commands.suggestions.SuggestionProviders;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

public class LocCommand {
    public static final FilesUtil.MapFile<Long, LocPoint> LOC_POINT = new FilesUtil.MapFile<>("loc", Long::decode, LocPoint.class);

    public static void register(@NotNull CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(
            ModCommands.root(dispatcher, "loc")
                .requires(RGValidator.CommandRuleValidator.requirePermission(() -> ServerPlusPlusServerRules.commandLoc))
                .executes(LocCommand::list)
                .then(
                    Commands.literal("add")
                        .then(
                            Commands.argument("desc", StringArgument.greedyString())
                                .executes(LocCommand::add)
                        )
                )
                .then(
                    Commands.literal("remove")
                        .then(
                            Commands.argument("id", LongArgument.longArg())
                                .suggests(SuggestionProviders.serverOnly(LocCommand::suggestId))
                                .executes(LocCommand::remove)
                        )
                )
                .then(
                    Commands.literal("info")
                        .then(
                            Commands.argument("id", LongArgument.longArg())
                                .suggests(SuggestionProviders.serverOnly(LocCommand::suggestId))
                                .executes(LocCommand::info)
                        )
                )
                .then(
                    Commands.literal("list")
                        .executes(LocCommand::list)
                        .then(
                            Commands.argument("page", IntegerArgument.integer(1))
                                .executes(LocCommand::list)
                        )
                )
        );
    }

    private static @NotNull CompletableFuture<Suggestions> suggestId(
        final MinecraftServer server,
        final CommandContext<? extends SuggestionContext> context,
        final SuggestionsBuilder builder
    ) {
        return SuggestionContext.suggest(LOC_POINT.map.keySet().stream().map(Object::toString), builder);
    }

    public static int add(CommandContext<CommandSourceStack> context) {
        LOC_POINT.init(context);
        CommandSourceStack source = context.getSource();
        long id = IdGenerator.nextId();
        String desc = StringArgument.getString(context, "desc");
        Vec3 pos = source.getPosition();
        ResourceKey<Level> dim = source.getLevel().dimension();
        LOC_POINT.map.put(id, new LocPoint(id, desc, pos.x, pos.y, pos.z, dim));
        LOC_POINT.save();
        source.sendSuccess(() -> TranslationUtil.trans("command_loc.message.added", desc), false);
        return 1;
    }

    public static int remove(CommandContext<CommandSourceStack> context) {
        LOC_POINT.init(context);
        Long id = LongArgument.getLong(context, "id");
        LocPoint remove = LOC_POINT.map.remove(id);
        if (remove == null) {
            context.getSource().sendFailure(TranslationUtil.trans("command_loc.message.no_such_id", id));
            return 0;
        }
        LOC_POINT.save();
        context.getSource().sendSuccess(() -> TranslationUtil.trans("command_loc.message.removed", remove.desc), false);
        return 1;
    }

    public static int list(CommandContext<CommandSourceStack> context) {
        LOC_POINT.init(context);
        int page;
        try {
            page = IntegerArgument.getInteger(context, "page");
        } catch (IllegalArgumentException ignored) {
            page = 1;
        }
        final int pageSize = 8;
        int size = LOC_POINT.map.size();
        int maxPage = Math.max(1, (size + pageSize - 1) / pageSize);
        if (page > maxPage) {
            context.getSource().sendFailure(TranslationUtil.trans("command_loc.message.no_such_page", page));
            return 0;
        }
        LocPoint[] locPoints = LOC_POINT.map.values().toArray(new LocPoint[0]);
        context.getSource().sendSystemMessage(
            TranslationUtil.trans("command_loc.message.page_title", page, maxPage)
                .withStyle(ChatFormatting.YELLOW)
        );
        for (int i = (page - 1) * pageSize; i < size && i < page * pageSize; i++) {
            context.getSource().sendSystemMessage(locToComponent(locPoints[i]));
        }
        Component prevPage = page <= 1 ?
            Component.literal("<<<").withStyle(ChatFormatting.GRAY) :
            Component.literal("<<<").withStyle(
                Style.EMPTY
                    .applyFormat(ChatFormatting.GREEN)
                    .withClickEvent(new ClickEvent.RunCommand("/loc list " + (page - 1)))
            );
        Component nextPage = page >= maxPage ?
            Component.literal(">>>").withStyle(ChatFormatting.GRAY) :
            Component.literal(">>>").withStyle(
                Style.EMPTY
                    .applyFormat(ChatFormatting.GREEN)
                    .withClickEvent(new ClickEvent.RunCommand("/loc list " + (page + 1)))
            );
        context.getSource().sendSystemMessage(
            Component.literal("=======")
                .withStyle(ChatFormatting.YELLOW)
                .append(" ")
                .append(prevPage)
                .append(" ")
                .append(TranslationUtil.trans("command_loc.message.page_footer", page, maxPage).withStyle(ChatFormatting.YELLOW))
                .append(" ")
                .append(nextPage)
                .append(" ")
                .append(Component.literal("=======").withStyle(ChatFormatting.YELLOW))
        );
        return 1;
    }

    private static @NotNull MutableComponent locToComponent(@NotNull LocPoint locPoint) {
        MutableComponent component = Component.literal(locPoint.desc).withStyle(
            Style.EMPTY
                .applyFormat(ChatFormatting.GRAY)
                .withHoverEvent(new HoverEvent.ShowText(Component.literal(Long.toString(locPoint.id))))
        );
        List<MutableComponent> pos = PosUtils.pos(locPoint.desc, locPoint.x, locPoint.y, locPoint.z, locPoint.dimType);
        MutableComponent info = Component.literal("[i]").withStyle(
            Style.EMPTY
                .applyFormat(ChatFormatting.YELLOW)
                .withHoverEvent(new HoverEvent.ShowText(TranslationUtil.trans("command_loc.message.info")))
                .withClickEvent(new ClickEvent.RunCommand("/loc info %s".formatted(locPoint.id)))
        );
        MutableComponent remove = Component.literal("[\uD83D\uDDD1]").withStyle(
            Style.EMPTY
                .applyFormat(ChatFormatting.RED)
                .withHoverEvent(new HoverEvent.ShowText(TranslationUtil.trans("command_loc.message.remove")))
                .withClickEvent(new ClickEvent.SuggestCommand("/loc remove %s".formatted(locPoint.id)))
        );
        return Component.literal("▶ ").append(component)
            .append(" ").append(pos.getFirst())
            .append(" ").append(info)
            .append(" ").append(remove);
    }

    public static int info(CommandContext<CommandSourceStack> context) {
        LOC_POINT.init(context);
        Long id = LongArgument.getLong(context, "id");
        LocPoint point = LOC_POINT.map.getOrDefault(id, null);
        if (point == null) {
            context.getSource().sendFailure(TranslationUtil.trans("command_loc.message.no_such_id", id));
            return 0;
        }
        for (Component component : LocCommand.info(point)) {
            context.getSource().sendSuccess(() -> component, false);
        }
        return 1;
    }

    public static @NotNull List<Component> info(@NotNull LocPoint point) {
        MutableComponent desc = Component.literal(point.desc);
        MutableComponent dimType;
        if (point.dimType == Level.NETHER) {
            dimType = Component.translatableWithFallback("advancements.nether.root.title", point.dimType.identifier().toString());
        } else if (point.dimType == Level.END) {
            dimType = Component.translatableWithFallback("advancements.end.root.title", point.dimType.identifier().toString());
        } else if (point.dimType == Level.OVERWORLD) {
            dimType = Component.translatableWithFallback("flat_world_preset.minecraft.overworld", point.dimType.identifier().toString());
        } else {
            dimType = Component.literal(point.dimType.identifier().toString());
        }
        List<MutableComponent> pos = PosUtils.pos(point.desc, point.x, point.y, point.z, point.dimType);
        List<Component> result = new ArrayList<>();
        result.add(Component.literal("==================").withStyle(ChatFormatting.YELLOW));
        result.add(TranslationUtil.trans("command_loc.message.loc_point").append(desc));
        result.add(TranslationUtil.trans("command_loc.message.dimension").append(dimType));
        if (!pos.isEmpty()) result.add(TranslationUtil.trans("command_loc.message.position").append(pos.get(0)));
        if (pos.size() > 1) result.add(pos.get(1));
        if (pos.size() > 2) {
            result.add(TranslationUtil.trans("command_loc.message.transform_position").append(pos.get(2)));
        }
        if (pos.size() > 3) result.add(pos.get(3));
        result.add(Component.literal("==================").withStyle(ChatFormatting.YELLOW));
        return result;
    }

    public record LocPoint(
        long id,
        String desc,
        double x,
        double y,
        double z,
        @SerializedName("dim_type") ResourceKey<Level> dimType
    ) {
    }
}

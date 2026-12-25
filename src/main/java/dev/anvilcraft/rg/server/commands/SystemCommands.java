package dev.anvilcraft.rg.server.commands;

import com.mojang.brigadier.CommandDispatcher;
import dev.anvilcraft.rg.api.RGValidator;
import dev.anvilcraft.rg.server.ServerPlusPlusServerRules;
import dev.anvilcraft.rg.tools.ModCommands;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.LevelResource;
import org.jetbrains.annotations.NotNull;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Stream;

/**
 * {@code /getSaveSize}, {@code /getSystemInfo}, and {@code /getHeldItemID}.
 */
public final class SystemCommands {
    private SystemCommands() {
    }

    public static void register(@NotNull CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(ModCommands.root(dispatcher, "getSaveSize")
            .requires(RGValidator.CommandRuleValidator.requirePermission(() -> ServerPlusPlusServerRules.commandGetSaveSize))
            .executes(ctx -> {
                CommandSourceStack src = ctx.getSource();
                Path worldDir = src.getServer().getWorldPath(LevelResource.ROOT);
                src.sendSuccess(() -> Component.literal("Calculating world save size...").withStyle(ChatFormatting.GRAY), false);
                CompletableFuture.supplyAsync(() -> computeDirSize(worldDir)).thenAccept(bytes ->
                    src.getServer().execute(() -> src.sendSuccess(() -> Component.literal(
                        "World save size: " + formatBytes(bytes)
                    ).withStyle(ChatFormatting.GREEN), false))
                );
                return 1;
            }));

        dispatcher.register(ModCommands.root(dispatcher, "getSystemInfo")
            .requires(RGValidator.CommandRuleValidator.requirePermission(() -> ServerPlusPlusServerRules.commandGetSystemInfo))
            .executes(ctx -> {
                Runtime rt = Runtime.getRuntime();
                long usedMb = (rt.totalMemory() - rt.freeMemory()) / (1024L * 1024L);
                long totalMb = rt.totalMemory() / (1024L * 1024L);
                long maxMb = rt.maxMemory() / (1024L * 1024L);
                String os = System.getProperty("os.name") + " " + System.getProperty("os.version") + " (" + System.getProperty("os.arch") + ")";
                String java = System.getProperty("java.version") + " (" + System.getProperty("java.vendor") + ")";
                int cores = rt.availableProcessors();

                ctx.getSource().sendSuccess(() -> Component.literal("=== System Info ===").withStyle(ChatFormatting.GOLD), false);
                ctx.getSource().sendSuccess(() -> Component.literal("  OS: " + os).withStyle(ChatFormatting.AQUA), false);
                ctx.getSource().sendSuccess(() -> Component.literal("  CPU Cores: " + cores + " | Java: " + java).withStyle(ChatFormatting.WHITE), false);
                ctx.getSource().sendSuccess(() -> Component.literal(String.format("  JVM Heap: %d MB used / %d MB alloc / %d MB max",
                    usedMb, totalMb, maxMb)).withStyle(ChatFormatting.GREEN), false);
                return 1;
            }));

        dispatcher.register(ModCommands.root(dispatcher, "getHeldItemID")
            .requires(RGValidator.CommandRuleValidator.requirePermission(() -> ServerPlusPlusServerRules.commandGetHeldItemID))
            .executes(ctx -> {
                ServerPlayer player = ctx.getSource().getPlayerOrException();
                ItemStack stack = player.getMainHandItem();
                if (stack.isEmpty()) {
                    ctx.getSource().sendSuccess(() -> Component.literal("Main hand is empty.").withStyle(ChatFormatting.YELLOW), false);
                    return 0;
                }
                String id = BuiltInRegistries.ITEM.getKey(stack.getItem()).toString();
                String components = stack.getComponentsPatch().toString();
                ctx.getSource().sendSuccess(() -> Component.literal("Held Item ID: " + id + " x" + stack.getCount())
                    .withStyle(ChatFormatting.AQUA), false);
                if (!components.equals("{}")) {
                    String clipped = components.length() > 260 ? components.substring(0, 260) + "..." : components;
                    ctx.getSource().sendSuccess(() -> Component.literal("Components: " + clipped).withStyle(ChatFormatting.GRAY), false);
                }
                return 1;
            }));
    }

    private static long computeDirSize(Path root) {
        try (Stream<Path> walk = Files.walk(root)) {
            return walk.filter(Files::isRegularFile).mapToLong(p -> {
                try {
                    return Files.size(p);
                } catch (IOException e) {
                    return 0L;
                }
            }).sum();
        } catch (IOException e) {
            return 0L;
        }
    }

    private static String formatBytes(long bytes) {
        if (bytes < 1024L) return bytes + " B";
        double kb = bytes / 1024.0;
        if (kb < 1024.0) return String.format("%.2f KB", kb);
        double mb = kb / 1024.0;
        if (mb < 1024.0) return String.format("%.2f MB", mb);
        return String.format("%.2f GB", mb / 1024.0);
    }
}

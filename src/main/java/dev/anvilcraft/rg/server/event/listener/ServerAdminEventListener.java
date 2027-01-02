package dev.anvilcraft.rg.server.event.listener;

import dev.anvilcraft.rg.api.event.RGRuleChangeEvent;
import dev.anvilcraft.rg.api.server.TranslationUtil;
import dev.anvilcraft.rg.server.ServerPlusPlus;
import dev.anvilcraft.rg.server.ServerPlusPlusServerRules;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.CommandEvent;
import net.neoforged.neoforge.event.server.ServerStartingEvent;
import org.jetbrains.annotations.NotNull;

import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Pure-NeoForge event listener enforcing {@code customMOTD}, {@code stopCommandDoubleConfirmation},
 * {@code opPlayerNoCheat}, and {@code forceloadLimit}.
 */
@EventBusSubscriber(modid = ServerPlusPlus.MOD_ID)
public final class ServerAdminEventListener {
    private static final long STOP_CONFIRM_WINDOW_MS = 15_000L;
    private static final Map<String, Long> LAST_STOP_ATTEMPT = new ConcurrentHashMap<>();
    private static final Set<String> CHEAT_COMMANDS = Set.of(
        "gamemode", "give", "tp", "teleport", "fill", "setblock", "summon", "kill", "effect", "enchant", "xp", "experience"
    );

    private ServerAdminEventListener() {
    }

    @SubscribeEvent
    public static void onServerStarting(@NotNull ServerStartingEvent event) {
        applyCustomMotd(event.getServer());
    }

    @SubscribeEvent
    public static void onStringRuleChange(@NotNull RGRuleChangeEvent.Server<String> event) {
        if ("customMOTD".equals(event.getRule().name()) && event.getServer() != null) {
            String value = event.getNewValue();
            if (value != null && !value.isBlank()) {
                event.getServer().setMotd(value);
            }
        }
    }

    @SubscribeEvent
    public static void onCommand(@NotNull CommandEvent event) {
        String raw = event.getParseResults().commandString().trim();
        if (raw.startsWith("/")) {
            raw = raw.substring(1).trim();
        }
        if (raw.isEmpty()) return;
        String[] parts = raw.split("\\s+");
        String root = parts[0].toLowerCase(Locale.ROOT);
        CommandSourceStack source = event.getExecutionContext();

        // /stop double confirmation
        if ("stop".equals(root) && ServerPlusPlusServerRules.stopCommandDoubleConfirmation) {
            String key = source.getTextName();
            long now = System.currentTimeMillis();
            Long prev = LAST_STOP_ATTEMPT.get(key);
            if (prev == null || (now - prev) > STOP_CONFIRM_WINDOW_MS) {
                LAST_STOP_ATTEMPT.put(key, now);
                source.sendSuccess(() -> TranslationUtil.trans("server_plus_plus.commands.stop_confirm")
                    .withStyle(ChatFormatting.YELLOW), false);
                event.setCanceled(true);
                return;
            }
            LAST_STOP_ATTEMPT.remove(key);
        }

        // opPlayerNoCheat: block cheat commands for survival OPs
        if (ServerPlusPlusServerRules.opPlayerNoCheat && CHEAT_COMMANDS.contains(root)) {
            ServerPlayer player = source.getPlayer();
            if (player != null && !player.isCreative() && !player.isSpectator()) {
                source.sendFailure(TranslationUtil.trans("server_plus_plus.commands.op_no_cheat_blocked", root));
                event.setCanceled(true);
                return;
            }
        }

        // forceloadLimit enforcement on /forceload add
        if ("forceload".equals(root) && parts.length >= 2 && "add".equalsIgnoreCase(parts[1])) {
            int current = source.getLevel().getForceLoadedChunks().size();
            if (current >= ServerPlusPlusServerRules.forceloadLimit) {
                source.sendFailure(TranslationUtil.trans(
                    "server_plus_plus.commands.forceload_limit_reached",
                    String.valueOf(current),
                    String.valueOf(ServerPlusPlusServerRules.forceloadLimit)
                ));
                event.setCanceled(true);
            }
        }
    }

    private static void applyCustomMotd(MinecraftServer server) {
        if (ServerPlusPlusServerRules.customMOTD != null && !ServerPlusPlusServerRules.customMOTD.isBlank()) {
            server.setMotd(ServerPlusPlusServerRules.customMOTD);
        }
    }
}

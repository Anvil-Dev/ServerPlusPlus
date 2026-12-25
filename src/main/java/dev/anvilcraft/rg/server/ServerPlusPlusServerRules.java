package dev.anvilcraft.rg.server;

import dev.anvilcraft.rg.RollingGateCategories;
import dev.anvilcraft.rg.api.RGValidator;
import dev.anvilcraft.rg.api.Rule;
import dev.anvilcraft.rg.api.server.RGServerRules;
import org.jetbrains.annotations.NotNull;

import java.util.Map;

@RGServerRules(value = "server_plus_plus", languages = {"zh_cn", "en_us"})
public class ServerPlusPlusServerRules {
    public static class ViewDistanceValidator extends RGValidator.IntegerValidator {
        @Override
        public @NotNull Map.Entry<Integer, Integer> getRange() {
            return Map.entry(0, 32);
        }
    }

    // 服务器视距
    @Rule(
        allowed = {"0", "12", "16", "32"},
        categories = {
            ServerPlusPlus.MOD_ID,
            RollingGateCategories.CREATIVE
        },
        validator = ViewDistanceValidator.class
    )
    @SuppressWarnings("unused")
    public static int viewDistance = 0;
    // 服务器模拟距离
    @Rule(
        allowed = {"0", "12", "16", "32"},
        categories = {
            ServerPlusPlus.MOD_ID,
            RollingGateCategories.CREATIVE
        },
        validator = ViewDistanceValidator.class
    )
    @SuppressWarnings("unused")
    public static int simulationDistance = 0;
    // 快速发送坐标
    @Rule(
        allowed = {"ops", "true", "false", "1", "2", "3", "4"},
        categories = {ServerPlusPlus.MOD_ID, RollingGateCategories.COMMAND},
        validator = RGValidator.CommandRuleValidator.class
    )
    public static String commandHere = "ops";
    // 快速定位玩家
    @Rule(
        allowed = {"ops", "true", "false", "1", "2", "3", "4"},
        categories = {ServerPlusPlus.MOD_ID, RollingGateCategories.COMMAND},
        validator = RGValidator.CommandRuleValidator.class
    )
    public static String commandWhereis = "ops";
    // 待办事项清单
    @Rule(
        allowed = {"ops", "true", "false", "1", "2", "3", "4"},
        categories = {ServerPlusPlus.MOD_ID, RollingGateCategories.COMMAND},
        validator = RGValidator.CommandRuleValidator.class
    )
    public static String commandTodo = "ops";
    // 地标管理菜单
    @Rule(
        allowed = {"ops", "true", "false", "1", "2", "3", "4"},
        categories = {ServerPlusPlus.MOD_ID, RollingGateCategories.COMMAND},
        validator = RGValidator.CommandRuleValidator.class
    )
    public static String commandLoc = "ops";
    // 白名单管理
    @Rule(categories = {ServerPlusPlus.MOD_ID, RollingGateCategories.COMMAND})
    public static boolean commandWlist = false;
    // 封禁名单管理
    @Rule(categories = {ServerPlusPlus.MOD_ID, RollingGateCategories.COMMAND})
    public static boolean commandBlist = false;
    // 简单获取op
    @Rule(categories = {ServerPlusPlus.MOD_ID, RollingGateCategories.COMMAND})
    public static boolean commandSop = false;
    // 服务器玩家转移命令
    @Rule(categories = {ServerPlusPlus.MOD_ID, RollingGateCategories.COMMAND})
    public static boolean commandTransfer = false;
    // 快速ping好友
    @Rule(categories = ServerPlusPlus.MOD_ID)
    public static boolean fastPingFriend = false;
    // 欢迎玩家
    @Rule(categories = ServerPlusPlus.MOD_ID)
    public static boolean welcomePlayer = false;

    // /ping & /pings
    @Rule(
        allowed = {"ops", "true", "false", "1", "2", "3", "4"},
        categories = {ServerPlusPlus.MOD_ID, RollingGateCategories.COMMAND},
        validator = RGValidator.CommandRuleValidator.class
    )
    public static String commandPing = "true";

    // /getSaveSize
    @Rule(
        allowed = {"ops", "true", "false", "1", "2", "3", "4"},
        categories = {ServerPlusPlus.MOD_ID, RollingGateCategories.COMMAND},
        validator = RGValidator.CommandRuleValidator.class
    )
    public static String commandGetSaveSize = "ops";

    // /getSystemInfo
    @Rule(
        allowed = {"ops", "true", "false", "1", "2", "3", "4"},
        categories = {ServerPlusPlus.MOD_ID, RollingGateCategories.COMMAND},
        validator = RGValidator.CommandRuleValidator.class
    )
    public static String commandGetSystemInfo = "ops";

    // /getHeldItemID
    @Rule(
        allowed = {"ops", "true", "false", "1", "2", "3", "4"},
        categories = {ServerPlusPlus.MOD_ID, RollingGateCategories.COMMAND},
        validator = RGValidator.CommandRuleValidator.class
    )
    public static String commandGetHeldItemID = "true";

    // /getPlayerSkull
    @Rule(
        allowed = {"ops", "true", "false", "1", "2", "3", "4"},
        categories = {ServerPlusPlus.MOD_ID, RollingGateCategories.COMMAND},
        validator = RGValidator.CommandRuleValidator.class
    )
    public static String commandGetPlayerSkull = "ops";

    // /removeentity
    @Rule(
        allowed = {"ops", "true", "false", "1", "2", "3", "4"},
        categories = {ServerPlusPlus.MOD_ID, RollingGateCategories.COMMAND},
        validator = RGValidator.CommandRuleValidator.class
    )
    public static String commandRemoveEntity = "ops";

    // /refresh
    @Rule(
        allowed = {"ops", "true", "false", "1", "2", "3", "4"},
        categories = {ServerPlusPlus.MOD_ID, RollingGateCategories.COMMAND},
        validator = RGValidator.CommandRuleValidator.class
    )
    public static String commandRefresh = "true";

    // /stop double confirmation
    @Rule(categories = {ServerPlusPlus.MOD_ID, RollingGateCategories.COMMAND})
    public static boolean stopCommandDoubleConfirmation = false;

    // Custom server MOTD
    @Rule(categories = {ServerPlusPlus.MOD_ID})
    public static String customMOTD = "";

    // Anti-cheat disabled flag
    @Rule(categories = {ServerPlusPlus.MOD_ID})
    public static boolean antiCheatDisabled = false;

    // Forceload chunk limit
    @Rule(categories = {ServerPlusPlus.MOD_ID}, min = "1", max = "100000")
    public static int forceloadLimit = 256;

    // Creative players load chunks
    @Rule(categories = {ServerPlusPlus.MOD_ID, RollingGateCategories.CREATIVE})
    public static boolean creativePlayersLoadChunks = true;

    // Prevent OP players from using cheat commands in survival
    @Rule(categories = {ServerPlusPlus.MOD_ID})
    public static boolean opPlayerNoCheat = false;

    // Per-player chunk loading controller (/playerChunkLoading)
    @Rule(categories = {ServerPlusPlus.MOD_ID, RollingGateCategories.COMMAND})
    public static boolean playerChunkLoadController = false;
}

package biz.princeps.lib.debug;

import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.plugin.Plugin;

public final class DebugInfo {

    private DebugInfo() {
    }

    // getDescription() instead of getPluginMeta(): the latter only exists on Paper, not Spigot
    @SuppressWarnings("deprecation")
    public static void dispatch(CommandSender sender, Plugin plugin) {
        sender.sendMessage("§6--- " + plugin.getName() + " Debug ---");
        sender.sendMessage("§7Plugin-Version: §f" + plugin.getDescription().getVersion());
        sender.sendMessage("§7Server: §f" + Bukkit.getName() + " " + Bukkit.getVersion());
        sender.sendMessage("§7Bukkit-API: §f" + Bukkit.getBukkitVersion());
        sender.sendMessage("§7Java: §f" + System.getProperty("java.version"));
        sender.sendMessage("§7Installed plugins:");
        for (Plugin p : Bukkit.getPluginManager().getPlugins()) {
            sender.sendMessage("§8 - §f" + p.getName() + " §7" + p.getDescription().getVersion());
        }
    }
}

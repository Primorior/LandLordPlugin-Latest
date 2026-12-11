package biz.princeps.lib.util;

import net.kyori.adventure.platform.bukkit.BukkitAudiences;
import org.bukkit.plugin.Plugin;

/**
 * Bridges Adventure components to the running server platform. The plain Spigot API has no
 * component based chat, action bar or title methods; adventure-platform provides them there,
 * while on Paper it wraps the native implementation.
 */
public final class PlatformAudiences {

    private static BukkitAudiences audiences;

    private PlatformAudiences() {
    }

    public static void init(Plugin plugin) {
        if (audiences == null) {
            audiences = BukkitAudiences.create(plugin);
        }
    }

    public static BukkitAudiences get() {
        if (audiences == null) {
            throw new IllegalStateException("PlatformAudiences not initialized, call init() during onEnable first");
        }
        return audiences;
    }
}

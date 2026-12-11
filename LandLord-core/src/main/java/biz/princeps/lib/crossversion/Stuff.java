package biz.princeps.lib.crossversion;

import biz.princeps.lib.util.LegacyText;
import biz.princeps.lib.util.PlatformAudiences;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;

public class Stuff {

    private final JavaPlugin plugin;

    public Stuff(JavaPlugin plugin) {
        this.plugin = plugin;
    }

    public void sendActionBar(Player p, String text) {
        PlatformAudiences.get().player(p).sendActionBar(LegacyText.toComponent(text));
    }

    public void spawnPublicParticle(Location loc, Particle particle, int amount) {
        new BukkitRunnable() {
            @Override
            public void run() {
                loc.getWorld().spawnParticle(particle, loc, amount);
            }
        }.runTaskAsynchronously(plugin);
    }

    public void spawnPlayerParticle(Player p, Location loc, Particle particle, int amount) {
        new BukkitRunnable() {
            @Override
            public void run() {
                p.spawnParticle(particle, loc, amount);
            }
        }.runTaskAsynchronously(plugin);
    }

}
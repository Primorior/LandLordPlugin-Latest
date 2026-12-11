package biz.princeps.landlord.persistent;

import biz.princeps.landlord.api.IPlayer;
import biz.princeps.landlord.api.IStorage;
import biz.princeps.lib.util.SpigotUtil;
import biz.princeps.lib.util.TimeUtil;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitRunnable;

import java.io.File;
import java.io.IOException;
import java.util.UUID;
import java.util.logging.Level;
import java.util.function.Consumer;

public class FlatFileStorage implements IStorage {

    private final Plugin plugin;

    private File customConfigFile;
    private FileConfiguration customConfig;

    public FlatFileStorage(Plugin plugin) {
        this.plugin = plugin;
    }

    public void init() {
        customConfigFile = new File(plugin.getDataFolder(), "storage.yml");
        if (!customConfigFile.exists()) {
            customConfigFile.getParentFile().mkdirs();
            try {
                customConfigFile.createNewFile();
            } catch (IOException e) {
                plugin.getLogger().log(Level.SEVERE, "Failed to create storage file " + customConfigFile, e);
            }
        }

        customConfig = new YamlConfiguration();
        try {
            customConfig.load(customConfigFile);
        } catch (IOException | InvalidConfigurationException e) {
            plugin.getLogger().log(Level.SEVERE, "Failed to load storage file " + customConfigFile, e);
        }
    }

    public void getPlayer(UUID id, Consumer<IPlayer> consumer) {
        consumer.accept(getPlayer(id));
    }

    // synchronized as well: the async autosave writes while main thread code reads (e.g. claim cost checks),
    // and YamlConfiguration is not thread safe
    @Override
    public synchronized IPlayer getPlayer(UUID id) {
        ConfigurationSection sec = customConfig.getConfigurationSection(id.toString());

        if (sec == null) {
            return null;
        }

        return new LPlayer(id, plugin.getServer().getOfflinePlayer(id).getName(),
                sec.getInt("claims"),
                SpigotUtil.exactlocationFromString(sec.getString("home")),
                TimeUtil.stringToTime(sec.getString("lastlogin")));
    }

    // synchronized, since the async autosave and main thread saves (e.g. on quit) mutate the same
    // YamlConfiguration concurrently
    @Override
    public synchronized void savePlayer(IPlayer p, boolean async) {
        ConfigurationSection sec = customConfig.createSection(p.getUuid().toString());
        sec.set("claims", p.getClaims());
        sec.set("home", SpigotUtil.exactlocationToString(p.getHome()));
        sec.set("lastlogin", TimeUtil.timeToString(p.getLastSeen()));

        if (async) {
            new BukkitRunnable() {
                @Override
                public void run() {
                    save();
                }
            }.runTaskAsynchronously(plugin);
        }
    }

    public synchronized void save() {
        try {
            customConfig.save(customConfigFile);
        } catch (IOException e) {
            plugin.getLogger().log(Level.SEVERE, "Failed to save storage file " + customConfigFile, e);
        }
    }
}

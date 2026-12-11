package biz.princeps.landlord.manager;

import biz.princeps.landlord.api.IConfigurationManager;
import biz.princeps.landlord.api.ILandLord;
import org.bukkit.World;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.logging.Level;

public class ConfigurationManager implements IConfigurationManager {

    private static final String WORLDS_SECTION = "worlds";

    private final ILandLord plugin;
    private final FileConfiguration configuration;

    public ConfigurationManager(ILandLord plugin) {
        this.plugin = plugin;
        this.configuration = plugin.getConfig();
    }

    /**
     * In case you upgraded the config version (adding a field...) you have to increment the variable "version" in the
     * config.yml. The existing file is then backed up as "&lt;name&gt;.v&lt;newVersion&gt;" and every key that only
     * exists in the shipped file is merged into it, while values the user has set are kept untouched. Afterwards the
     * version is bumped, so the update only runs once per version.
     */
    public void handleConfigUpdate(String pathToExisting, String pathInJar) {
        if (pathInJar == null || pathToExisting == null)
            return;

        File existing = new File(pathToExisting);
        // saveDefaultConfig()/saveResource() create the file on first run, nothing to update then
        if (!existing.isFile())
            return;

        try (InputStream resourceAsStream = plugin.getClass().getResourceAsStream(pathInJar)) {
            if (resourceAsStream == null) {
                plugin.getLogger().warning("You are using an unknown translation. " +
                        "Please be aware, that LandLord will not add any new strings to your translation. " +
                        "If you would like to see your translation inside the plugin, please contact the author!");
                return;
            }

            FileConfiguration config = new YamlConfiguration();
            config.load(existing);

            FileConfiguration jarConfig = new YamlConfiguration();
            jarConfig.load(new BufferedReader(new InputStreamReader(resourceAsStream)));

            int version = config.getInt("version");
            int jarVersion = jarConfig.getInt("version");
            if (jarVersion <= version)
                return;

            try (InputStream a = plugin.getClass().getResourceAsStream(pathInJar)) {
                Files.copy(a, Paths.get(pathToExisting + ".v" + jarVersion), StandardCopyOption.REPLACE_EXISTING);
            }

            mergeMissing(config, jarConfig);
            config.set("version", jarVersion);
            config.save(existing);

            plugin.getLogger().info(pathToExisting + " was on version " + version
                    + " and has been updated to version " + jarVersion
                    + ": missing keys were added, your existing values were kept. The old file was backed up as "
                    + pathToExisting + ".v" + jarVersion + ".");
        } catch (IOException | InvalidConfigurationException e) {
            plugin.getLogger().log(Level.SEVERE, "Failed to update config " + pathToExisting, e);
        }
    }

    /**
     * Adds every key that only exists in the source (the shipped file) to the target, keeping all values the
     * target already has. Existing keys are never overwritten.
     */
    static void mergeMissing(FileConfiguration target, FileConfiguration source) {
        mergeSection(target, source, "");
    }

    private static void mergeSection(FileConfiguration target, ConfigurationSection source, String prefix) {
        for (String key : source.getKeys(false)) {
            String path = prefix.isEmpty() ? key : prefix + "." + key;
            Object value = source.get(key);
            if (value instanceof ConfigurationSection) {
                mergeSection(target, (ConfigurationSection) value, path);
            } else if (!target.isSet(path)) {
                target.set(path, value);
            }
        }
    }

    @Override
    public String getCustomizableString(World world, String defaultPath, String defaultValue) {
        return configuration.getString(WORLDS_SECTION + "." + world.getName() + "." + defaultPath,
                configuration.getString(defaultPath, defaultValue));
    }

    @Override
    public int getCustomizableInt(World world, String defaultPath, int defaultValue) {
        return configuration.getInt(WORLDS_SECTION + "." + world.getName() + "." + defaultPath,
                configuration.getInt(defaultPath, defaultValue));
    }

    @Override
    public boolean getCustomizableBoolean(World world, String defaultPath, boolean defaultValue) {
        return configuration.getBoolean(WORLDS_SECTION + "." + world.getName() + "." + defaultPath,
                configuration.getBoolean(defaultPath, defaultValue));
    }
}

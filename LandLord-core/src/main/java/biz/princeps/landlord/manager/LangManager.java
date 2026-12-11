package biz.princeps.landlord.manager;

import biz.princeps.lib.util.LegacyText;
import biz.princeps.lib.util.PlatformAudiences;
import biz.princeps.landlord.api.ILandLord;
import biz.princeps.landlord.api.ILangManager;
import com.google.common.collect.Lists;
import me.clip.placeholderapi.PlaceholderAPI;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;

/**
 * Project: LandLord
 * Created by Alex D. (SpatiumPrinceps)
 * Date: 17/7/17
 */
public class LangManager implements ILangManager {

    private final ILandLord plugin;
    private final String filename;
    private final boolean parsePlaceholders;
    private FileConfiguration msg;

    public LangManager(ILandLord plugin, String lang) {
        this.plugin = plugin;
        filename = "messages/" + lang + ".yml";
        reload();
        plugin.getConfigurationManager().handleConfigUpdate(plugin.getDataFolder() + "/" + filename, "/" + filename);
        reload();
        parsePlaceholders = plugin.getServer().getPluginManager().isPluginEnabled("PlaceholderAPI");
    }

    @Override
    public void reload() {
        File f = new File(plugin.getDataFolder(), filename);
        this.msg = new YamlConfiguration();
        try {
            File folder = new File(plugin.getDataFolder(), "messages");
            if (!folder.exists())
                folder.mkdir();

            if (!f.exists())
                plugin.saveResource(filename, false);

            this.msg.load(f);
        } catch (IOException | InvalidConfigurationException e) {
            plugin.getLogger().log(Level.SEVERE, "Failed to load language file " + filename, e);
        }
    }

    @Override
    public String getString(String path) {
        return getString(null, path);
    }

    @Override
    public String getString(Player player, String path) {
        String message = msg.getString(path);
        if (message == null) {
            plugin.getLogger().warning("Your language file " + filename + " seems to miss string '" + path + "'");
            return "MISSING STRING";
        } else {
            return LegacyText.normalize(getTag() + " " + (parsePlaceholders ? PlaceholderAPI.setPlaceholders(player, message) : message));
        }
    }

    @Override
    public String getTag() {
        return LegacyText.normalize(msg.getString("Tag"));
    }

    @Override
    public List<String> getStringList(String path) {
        List<String> message = msg.getStringList(path);

        if (message == null) {
            plugin.getLogger().warning("Your language file " + filename + " seems to miss string '" + path + "'");
            return Lists.newArrayList();
        }

        List<String> finishedFormatting = new ArrayList<>();
        for (String s : message) {
            finishedFormatting.add(LegacyText.normalize(s));
        }
        return finishedFormatting;
    }

    @Override
    public String getRawString(String path) {
        String message = msg.getString(path);
        if (message == null) {
            plugin.getLogger().warning("Your language file " + filename + " seems to miss string '" + path + "'");
            return "MISSING STRING";
        } else {
            return LegacyText.normalize(message);
        }
    }

    @Override
    public void sendMessage(CommandSender player, String msg) {
        if (msg.isEmpty() || msg.contains("%null%"))
            return;
        if (msg.equals("MISSING STRING") && plugin.getConfig().getBoolean("CommandSettings.Main.enableMissingStringWarning")) {
            player.sendMessage("§cThe string you are looking for does not exist. Please check the log for further information!");
        } else {
            PlatformAudiences.get().sender(player).sendMessage(LegacyText.toComponent(msg));
        }
    }
}

package biz.princeps.landlord;

import biz.princeps.landlord.api.IConfigurationManager;
import biz.princeps.landlord.api.ICostManager;
import biz.princeps.landlord.api.IDelimitationManager;
import biz.princeps.landlord.api.ILandLord;
import biz.princeps.landlord.api.ILangManager;
import biz.princeps.landlord.api.IMapManager;
import biz.princeps.landlord.api.IMaterialsManager;
import biz.princeps.landlord.api.IMobManager;
import biz.princeps.landlord.api.IMultiTaskManager;
import biz.princeps.landlord.api.IPlayerManager;
import biz.princeps.landlord.api.IRegenerationManager;
import biz.princeps.landlord.api.IUtilsManager;
import biz.princeps.landlord.api.IVaultManager;
import biz.princeps.landlord.api.IWorldGuardManager;
import biz.princeps.landlord.api.Options;
import biz.princeps.landlord.commands.Landlordbase;
import biz.princeps.landlord.integrations.Towny;
import biz.princeps.landlord.listener.JoinListener;
import biz.princeps.landlord.listener.LandChangeListener;
import biz.princeps.landlord.listener.MapListener;
import biz.princeps.landlord.listener.SecureWorldListener;
import biz.princeps.landlord.manager.ConfigurationManager;
import biz.princeps.landlord.manager.DelimitationManager;
import biz.princeps.landlord.manager.LPlayerManager;
import biz.princeps.landlord.manager.LangManager;
import biz.princeps.landlord.manager.VaultManager;
import biz.princeps.landlord.manager.cost.LandCostManager;
import biz.princeps.landlord.manager.map.MapManager;
import biz.princeps.landlord.multi.MultiTaskManager;
import biz.princeps.landlord.persistent.LPlayer;
import biz.princeps.landlord.placeholderapi.LLExpansion;
import biz.princeps.landlord.util.Skulls;
import biz.princeps.lib.PrincepsLib;
import biz.princeps.lib.manager.ConfirmationManager;
import biz.princeps.lib.util.PlatformAudiences;
import net.milkbowl.vault.economy.Economy;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.event.Listener;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.RegisteredServiceProvider;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.regex.Pattern;

/**
 * Project: LandLord
 * Created by Alex D. (SpatiumPrinceps)
 * Date: 06-05-19
 */
public abstract class ALandLord extends JavaPlugin implements ILandLord, Listener {

    /**
     * Id of the periodically scheduled autosave task, -1 if no autosave is scheduled.
     */
    private int autosaveTaskId = -1;

    protected IWorldGuardManager worldGuardManager;
    protected IUtilsManager utilsManager;
    protected IMaterialsManager materialsManager;
    protected IVaultManager vaultManager;
    protected ILangManager langManager;
    protected IPlayerManager lPlayerManager;
    protected IMapManager mapManager;
    protected ICostManager costManager;
    protected IDelimitationManager delimitationManager;
    protected IMobManager mobManager;
    protected IRegenerationManager regenerationManager;
    protected IMultiTaskManager multiTaskManager;
    protected IConfigurationManager configurationManager;


    @Override
    public void onEnable() {
        Options.setConfig(this.getConfig(), getVault() != null);
        setupPrincepsLib();

        checkWorldNames();

        setupConfig();
        setupIntegrations();
        setupItems();
        setupManagers();
        setupListeners();
        setupPlayers();
        setupMultiTaskManager();
        setupAutosave();
        postloadPrincepsLib();
        // surface the skull texture support of this server once at startup instead of at first use
        Skulls.checkTextureSupport(this);
    }

    @Override
    public void onDisable() {
        if (autosaveTaskId != -1) {
            getServer().getScheduler().cancelTask(autosaveTaskId);
        }
        if (multiTaskManager != null) {
            getLogger().info("Cancelling remaining tasks...");
            int clearedTasks = multiTaskManager.clear();
            getLogger().info(clearedTasks + " tasks have been cancelled!");
        }

        if (lPlayerManager != null) {
            getLogger().info("Saving player data...");
            lPlayerManager.saveAllOnlineSync();
            getLogger().info("Player data has been saved!");
            // close the SQL connection pool, otherwise it leaks on every reload
            lPlayerManager.close();
        }

        if (mapManager != null) {
            getLogger().info("Clearing all maps...");
            mapManager.removeAllMaps();
            getLogger().info("All maps have been cleared!");
        }
    }



    /**
     * Checks if shared dependencies (vault) are available
     *
     * @return if the dependencies are available
     */
    protected boolean checkDependencies() {
        // shared deps
        if (getVault() == null) {
            getLogger().info("Vault or an economy provider could no be found. Not all features of landlord are working.");
        }
        return true;
    }

    /**
     * Halts the plugin and display a warning message in the log
     *
     * @param warning the warning to be displayed in the log
     */
    protected void haltPlugin(String warning) {
        getLogger().warning(warning);
        getServer().getPluginManager().disablePlugin(this);
    }

    @Deprecated
    @Override
    public JavaPlugin getPlugin() {
        return this;
    }

    /**
     * In case there was a version change in the config (increment the tiny version variable) this will handle the
     * update by backing up the old config and copying the new config to the right place
     */
    private void setupConfig() {
        this.configurationManager = new ConfigurationManager(this);
        this.saveDefaultConfig();
        this.configurationManager.handleConfigUpdate(this.getDataFolder() + "/config.yml", "/config.yml");
        this.saveDefaultConfig();
    }

    /**
     * Sets up princeps lib. PrincepsLib is a dumb library I introduced some time, because I thought I would program
     * more spigot plugins.
     * <p>
     * Here we are :shrug:
     */
    @Override
    public void setupPrincepsLib() {
        PrincepsLib.setPluginInstance(this);
        PlatformAudiences.init(this);
        PrincepsLib.getConfirmationManager().setState(ConfirmationManager.STATE.valueOf(getConfig().getString(
                "ConfirmationDialog.mode")));
        PrincepsLib.getConfirmationManager().setTimout(getConfig().getInt("ConfirmationDialog.timeout"));
    }

    /**
     * Since there is a cyclic dependency on startup I had to pull this one out.
     * Some strings in Princepslib are translatable. set those here.
     */
    @Override
    public void postloadPrincepsLib() {
        PrincepsLib.getTranslateableStrings().setString("Confirmation.accept", langManager.getRawString(
                "Confirmation.accept"));
        PrincepsLib.getTranslateableStrings().setString("Confirmation.decline", langManager.getRawString(
                "Confirmation.decline"));
        PrincepsLib.getTranslateableStrings().setString("noPermissionsCmd", langManager.getRawString(
                "noPermissionsCmd"));

        PrincepsLib.getCommandManager().registerCommand(new Landlordbase(this));
    }

    /**
     * Retrieve the LPlayer objects for all online players (in case of reload) and insert them into the PlayerManager
     */
    private void setupPlayers() {
        for (Player onlinePlayer : getServer().getOnlinePlayers()) {
            getPlayerManager().getOffline(onlinePlayer.getUniqueId(), (offline) -> {
                if (offline == null) {
                    this.getPlayerManager().add(new LPlayer(onlinePlayer.getUniqueId()));
                } else {
                    this.getPlayerManager().add(offline);
                }
            });
        }
    }

    /**
     * Sets up a bunch of different manager:
     * a) LangManger: handle the translation files. access messages via this object
     * b) LPlayerManager: handles player related stuff, like claims, last login ...
     * c) OfferManager: handles advertised lands
     * d) MapManager: handles the displaying of the land map
     * e) CostManager: handles the cost calculations
     * f) VaultManager: handles the bridge between landlord and vault
     * g) DelimitationManager: handles the delimitation of single regions
     */
    private void setupManagers() {
        this.langManager = new LangManager(this, getConfig().getString("language", "en"));
        this.lPlayerManager = new LPlayerManager(this);
        this.mapManager = new MapManager(this);
        this.costManager = new LandCostManager(this);
        this.vaultManager = new VaultManager(this, getVault());
        this.delimitationManager = new DelimitationManager(this);
    }

    /**
     * I didnt planned to handle world names containing spaces in the first place, thats why this check exists.
     * Also worldguard doesnt like worldnames with special characters
     */
    private void checkWorldNames() {
        if (!getConfig().getBoolean("DisableStartupWorldWarning")) {
            Pattern pattern = Pattern.compile("[^A-Za-z0-9_-]+");

            for (World world : getServer().getWorlds()) {
                if (!pattern.matcher(world.getName()).find())
                    continue;

                getLogger().warning(
                        "Found an invalid world name (" + world.getName() + ")! LandLord will not work in this " +
                                "world!");
            }
        }
    }

    /**
     * Registers special items (left/right click action; nbt data...) with the princepslib protection
     */
    private void setupItems() {
        //PrincepsLib.getItemManager().registerItem(Maitem.NAME, Maitem.class);
    }

    /**
     * Registers placeholders with different plugins
     */
    private void setupIntegrations() {
        if (getServer().getPluginManager().isPluginEnabled("PlaceholderAPI")) {
            new LLExpansion(this).register();
        }
        if (getServer().getPluginManager().isPluginEnabled("Towny")) {
            new Towny(this);
        }

    }

    /**
     * Registers listeners with spigot.
     * The LandAlerter is a special listener, since it listens on packets.
     */
    private void setupListeners() {
        new JoinListener(this);
        new MapListener(this);
        new LandChangeListener(this);

        if (getConfig().getBoolean("SecureWorld.enable")) {
            new SecureWorldListener(this);
        }
    }

    /**
     * Setup and schedule the MultiTaskManager.
     */
    private void setupMultiTaskManager() {
        this.multiTaskManager = new MultiTaskManager(this);
        multiTaskManager.initTask();
    }

    /**
     * Periodically saves the data of all online players to the storage backend, so a server crash does not wipe
     * everything since the last quit. Runs async, since saving does blocking IO (file access / sql queries).
     * Can be configured via the "Autosave" section in the config.
     */
    private void setupAutosave() {
        if (!getConfig().getBoolean("Autosave.enabled", true)) {
            return;
        }

        // interval is configured in minutes; clamp to at least 1 so a bad value does not save every tick
        long intervalTicks = Math.max(1, getConfig().getInt("Autosave.interval", 15)) * 60L * 20L;
        autosaveTaskId = getServer().getScheduler().runTaskTimerAsynchronously(this,
                () -> lPlayerManager.saveAllOnlineSync(), intervalTicks, intervalTicks).getTaskId();
    }

    private Economy getVault() {
        Plugin plugin = getServer().getPluginManager().getPlugin("Vault");
        if (plugin == null) {
            return null;
        }
        RegisteredServiceProvider<Economy> rsp = getServer().getServicesManager().getRegistration(Economy.class);
        return (rsp == null ? null : rsp.getProvider());
    }

    @Override
    public IWorldGuardManager getWGManager() {
        return worldGuardManager;
    }

    @Override
    public IMaterialsManager getMaterialsManager() {
        return materialsManager;
    }

    @Override
    public IUtilsManager getUtilsManager() {
        return utilsManager;
    }

    @Override
    public IPlayerManager getPlayerManager() {
        return lPlayerManager;
    }

    @Override
    public ICostManager getCostManager() {
        return costManager;
    }

    @Override
    public IMapManager getMapManager() {
        return mapManager;
    }

    @Override
    public ILangManager getLangManager() {
        return langManager;
    }

    @Override
    public IVaultManager getVaultManager() {
        return vaultManager;
    }

    @Override
    public IDelimitationManager getDelimitationManager() {
        return delimitationManager;
    }

    @Override
    public IMobManager getMobManager() {
        return mobManager;
    }

    @Override
    public IRegenerationManager getRegenerationManager() {
        return regenerationManager;
    }

    @Override
    public IMultiTaskManager getMultiTaskManager() {
        return multiTaskManager;
    }

    @Override
    public IConfigurationManager getConfigurationManager() {
        return configurationManager;
    }
}

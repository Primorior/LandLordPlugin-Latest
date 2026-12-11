package biz.princeps.landlord;

import biz.princeps.landlord.listener.PistonOverwriter;
import biz.princeps.landlord.listener.WGRegenListener;
import biz.princeps.landlord.manager.MaterialsManager;
import biz.princeps.landlord.manager.MobsManager;
import biz.princeps.landlord.manager.UtilsManager;
import biz.princeps.landlord.manager.WorldGuardManager;
import biz.princeps.landlord.regenerators.RegenerationManager;
import biz.princeps.landlord.regenerators.WGRegenerator;
import com.sk89q.worldguard.WorldGuard;
import com.sk89q.worldguard.bukkit.WorldGuardPlugin;
import com.sk89q.worldguard.session.SessionManager;
import com.sk89q.worldguard.session.handler.FarewellFlag;
import com.sk89q.worldguard.session.handler.GreetingFlag;
import org.bukkit.plugin.Plugin;

import java.io.File;

/**
 * Project: LandLord
 * Created by Alex D. (SpatiumPrinceps)
 * Date: 06-05-19
 */
public class LandLord extends ALandLord {

    @Override
    public void onLoad() {
        WorldGuardManager.initFlags();
        super.onLoad();
    }

    @Override
    public void onEnable() {
        if (!checkDependencies()) {
            return;
        }

        this.worldGuardManager = new WorldGuardManager(this, getWorldGuard());
        this.utilsManager = new UtilsManager();
        this.materialsManager = new MaterialsManager(this);
        this.mobManager = new MobsManager(this);

        if (getConfig().getString("Regeneration.provider", "default").equalsIgnoreCase("wg")) {
            File folder = new File(getDataFolder(), "chunksaves");
            folder.mkdir();
            this.regenerationManager = new WGRegenerator(this);
            new WGRegenListener(this);
        } else {
            this.regenerationManager = new RegenerationManager();
        }

        SessionManager sessionManager = WorldGuard.getInstance().getPlatform().getSessionManager();
        sessionManager.registerHandler(new LandSessionHandler.Factory(this, (WorldGuardManager) worldGuardManager), null);
        sessionManager.unregisterHandler(GreetingFlag.FACTORY);
        sessionManager.unregisterHandler(FarewellFlag.FACTORY);
        ((WorldGuardManager) worldGuardManager).initCache();

        super.onEnable();

        new PistonOverwriter(this);

        // Handle 1.18 auto-migration.
        // Only relevant for worlds imported from pre-1.18 LandLord installs, where claims were created with
        // the old world height. Off by default, since every claim created on a modern server is fine.
        // https://minecraft.fandom.com/wiki/Data_version
        // Server.getUnsafe is deprecated, but it is the only API exposing the world data version
        @SuppressWarnings("deprecation") int currentDataVersion = getServer().getUnsafe().getDataVersion();
        if (currentDataVersion > 2858 && getConfig().getBoolean("check-1-18-world-heights", false)) {
            getLogger().warning("It appears that Landlord is not fully ready to run Minecraft 1.18+. " +
                    "Due to world height changes, Landlord lands must be converted. Check and adjust your " +
                    "configuration and convert your lands if necessary. " +
                    "This operation could be unsuccessful, so don't hesitate to BACKUP configuration/regions, " +
                    "contact us and use the command '/ll update -c'!");
            getLogger().info("To disable this warning once all notes considered, set 'check-1-18-world-heights' to false.");
        }
    }

    @Override
    public void onDisable() {
        super.onDisable();
    }

    /**
     * Checks versions+availability for
     * a) spigot
     * c) worldguard
     * d) worldedit
     * e) vault
     * <p>
     * Historically during the 1.13.2 development there was a lot of chanage in worldguard/edit. People constantly
     * complained about stuff not working because of some dumb updates that require variable renaming.
     * <p>
     * These checks should not be here in the first place in my opinion. So to my future me/anybody else: might wanna
     * get rid of this!!
     *
     * @return returns if all dependencies are satisfied
     */
    @Override
    protected boolean checkDependencies() {
        if (!super.checkDependencies())
            return false;

        // Dependency stuff
        String version = getServer().getVersion();
        if (!version.contains("1.13.2") && !version.contains("1.14") && !version.contains("1.15")
                && !version.contains("1.16") && !version.contains("1.17") && !version.contains("1.18")
                && !version.contains("1.19") && !version.contains("1.20") && !version.contains("1.21")
                && !version.contains("26.")) {
            getLogger().warning("Untested Spigot version: " + version + " – LandLord may not work correctly.");
        }

        if (getWorldGuard() == null) {
            haltPlugin("WorldGuard not found! Please ensure you have the correct version of WorldGuard in order to " +
                    "use LandLord. Maybe adequate WorldEdit plugin missing?");
            return false;
        } else {
            // getDescription() instead of getPluginMeta(): the latter only exists on Paper, not Spigot
            @SuppressWarnings("deprecation")
            String worldGuardVersion = getWorldGuard().getDescription().getVersion();
            if (worldGuardVersion.charAt(0) < '7') {
                haltPlugin("Invalid WorldGuard Version found. LandLord requires WG 7.0.0+ ! You have WG " + worldGuardVersion);
                return false;
            }
        }
        return true;
    }

    private WorldGuardPlugin getWorldGuard() {
        Plugin plugin = getServer().getPluginManager().getPlugin("WorldGuard");
        if (!(plugin instanceof WorldGuardPlugin)) {
            return null;
        }
        return (WorldGuardPlugin) plugin;
    }
}

package biz.princeps.landlord.commands.management.borders;

import net.kyori.adventure.text.event.ClickEvent;
import biz.princeps.lib.util.LegacyText;
import biz.princeps.landlord.api.ILandLord;
import biz.princeps.landlord.api.Options;
import biz.princeps.landlord.commands.LandlordCommand;
import biz.princeps.landlord.commands.Landlordbase;
import biz.princeps.lib.PrincepsLib;
import biz.princeps.lib.command.Arguments;
import biz.princeps.lib.command.Properties;
import com.google.common.collect.Sets;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Project: LandLord
 * Created by Alex D. (SpatiumPrinceps)
 * Date: Unknown
 */
public class Borders extends LandlordCommand implements Listener {

    private final Map<UUID, BordersTask> tasks;

    public Borders(ILandLord plugin) {
        super(plugin, plugin.getConfig().getString("CommandSettings.Borders.name"),
                plugin.getConfig().getString("CommandSettings.Borders.usage"),
                Sets.newHashSet(plugin.getConfig().getStringList("CommandSettings.Borders.permissions")),
                Sets.newHashSet(plugin.getConfig().getStringList("CommandSettings.Borders.aliases")));
        this.tasks = new HashMap<>();

        this.plugin.getServer().getPluginManager().registerEvents(this, plugin);
    }

    @Override
    public void onCommand(Properties properties, Arguments arguments) {
        if (properties.isConsole()) {
            return;
        }

        if (!Options.enabled_borders()) {
            return;
        }

        Player p = properties.getPlayer();

        if (!tasks.containsKey(p.getUniqueId())) {
            plugin.getUtilsManager().sendComponent(p, LegacyText.toComponent(lm.getString(p, "Commands.Borders.activated"))
                    .clickEvent(ClickEvent.runCommand(PrincepsLib.getCommandManager()
                            .getCommand(Landlordbase.class).getCommandString(Borders.class))));

            BordersTask bordersTask = new BordersTask(plugin, p);
            tasks.put(p.getUniqueId(), bordersTask);
            bordersTask.start();
        } else {
            lm.sendMessage(p, lm.getString(p, "Commands.Borders.deactivated"));
            tasks.remove(p.getUniqueId()).cancel();
        }
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onDisconnect(PlayerQuitEvent e) {
        BordersTask bordersTask = tasks.remove(e.getPlayer().getUniqueId());
        if (bordersTask != null) {
            bordersTask.cancel();
        }
    }
}

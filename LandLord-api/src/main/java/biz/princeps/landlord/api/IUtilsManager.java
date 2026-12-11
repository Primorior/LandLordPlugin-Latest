package biz.princeps.landlord.api;

import net.kyori.adventure.text.Component;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Player;

/**
 * Project: LandLord
 * Created by Alex D. (SpatiumPrinceps)
 * Date: 06-05-19
 */
public interface IUtilsManager {

    void sendComponent(Player player, Component message);

    void sendFakeBlockPacket(Player p, Location loc, Material mat);
}

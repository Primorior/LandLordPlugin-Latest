package biz.princeps.landlord.manager;

import biz.princeps.landlord.api.ILandLord;
import biz.princeps.landlord.api.IVaultManager;
import biz.princeps.landlord.api.Options;
import net.milkbowl.vault.economy.Economy;
import net.milkbowl.vault.economy.EconomyResponse;
import org.bukkit.World;
import org.bukkit.entity.Player;

import java.util.UUID;

/**
 * Project: LandLord
 * Created by Alex D. (SpatiumPrinceps)
 * Date: 17/7/17
 */
public class VaultManager implements IVaultManager {

    private final ILandLord plugin;
    private final Economy economy;

    private final boolean defaultBalance;
    private final boolean playerWorldBased;
    private final String worldBalance;

    public VaultManager(ILandLord plugin, Economy economy) {
        this.plugin = plugin;
        this.economy = economy;

        String worldBalance = plugin.getConfig().getString("Economy.worldBalance");
        this.defaultBalance = worldBalance.equals("default");
        this.playerWorldBased = plugin.getConfig().getBoolean("Economy.playerWorldBased");
        this.worldBalance = worldBalance;
    }

    @Override
    public double getBalance(Player player) {
        return playerWorldBased ? economy.getBalance(player, player.getWorld().getName()) :
                defaultBalance ? economy.getBalance(player) : economy.getBalance(player, worldBalance);
    }

    @Override
    public boolean hasBalance(Player player, double amount) {
        return playerWorldBased ? economy.has(player, player.getWorld().getName(), amount) :
                defaultBalance ? economy.has(player, amount) : economy.has(player, worldBalance, amount);
    }

    @Override
    public boolean take(Player player, double amount) {
        EconomyResponse response;
        if (playerWorldBased) {
            response = economy.withdrawPlayer(player, player.getWorld().getName(), amount);
        } else {
            if (defaultBalance) {
                response = economy.withdrawPlayer(player, amount);
            } else {
                response = economy.withdrawPlayer(player, worldBalance, amount);
            }
        }
        return check(response, "withdraw", player.getName(), amount);
    }

    @Override
    public void give(UUID id, double amount, World world) {
        if (playerWorldBased) {
            check(economy.depositPlayer(plugin.getServer().getOfflinePlayer(id), world.getName(), amount), "deposit", id.toString(), amount);
        } else {
            if (defaultBalance) {
                check(economy.depositPlayer(plugin.getServer().getOfflinePlayer(id), amount), "deposit", id.toString(), amount);
            } else {
                check(economy.depositPlayer(plugin.getServer().getOfflinePlayer(id), worldBalance, amount), "deposit", id.toString(), amount);
            }
        }
    }

    @Override
    public void give(Player player, double amount) {
        if (playerWorldBased) {
            check(economy.depositPlayer(player, player.getWorld().getName(), amount), "deposit", player.getName(), amount);
        } else {
            if (defaultBalance) {
                check(economy.depositPlayer(player, amount), "deposit", player.getName(), amount);
            } else {
                check(economy.depositPlayer(player, worldBalance, amount), "deposit", player.getName(), amount);
            }
        }
    }

    private boolean check(EconomyResponse response, String operation, String target, double amount) {
        if (response != null && !response.transactionSuccess()) {
            plugin.getLogger().warning(() -> "Economy " + operation + " of " + amount + " for " + target
                    + " failed: " + response.errorMessage);
            return false;
        }
        return true;
    }

    /**
     * Formats a given money double to the vault style with the currency e.g. 100 Dollars
     *
     * @param money the amount which should be formatted
     * @return a formatted string
     */
    @Override
    public String format(double money) {
        return Options.isVaultEnabled() ? economy.format(money) : "-1";
    }

}

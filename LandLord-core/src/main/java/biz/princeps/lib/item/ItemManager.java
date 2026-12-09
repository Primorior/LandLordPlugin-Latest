package biz.princeps.lib.item;

import biz.princeps.lib.PrincepsLib;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

import java.lang.reflect.InvocationTargetException;
import java.util.HashMap;
import java.util.Map;
import java.util.logging.Level;

/**
 * Project: PrincepsLib
 * Original Author: Alex D. (SpatiumPrinceps)
 */
public class ItemManager {

    private final Map<String, Class<? extends AbstractItem>> items;

    public ItemManager() {
        items = new HashMap<>();
        new ItemActionListener(this);
    }

    public static ItemStack stack(String string) {
        try {
            Material material = Material.valueOf(string.toUpperCase());
            return new ItemStack(material);
        } catch (IllegalArgumentException ex) {
            return null;
        }
    }

    public void registerItem(String name, Class<? extends AbstractItem> item) {
        items.put(name, item);
    }

    public AbstractItem getAbstractItem(ItemStack stack) {
        String customItemName = (String) PrincepsLib.crossVersion().getValueFromNBT(stack, "customItemName");

        try {
            Class<? extends AbstractItem> aClass = items.get(customItemName);

            return (AbstractItem) aClass.getConstructors()[0].newInstance();
        } catch (InstantiationException | InvocationTargetException | IllegalAccessException e) {
            Bukkit.getLogger().log(Level.WARNING, "Custom item must implement empty constructor: " + e);
        }
        return null;
    }
}

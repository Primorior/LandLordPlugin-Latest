package biz.princeps.lib.crossversion;

import org.bukkit.Bukkit;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.Plugin;

public class Item implements IItem {

    private static NamespacedKey key(String key) {
        Plugin pl = Bukkit.getPluginManager().getPlugin("Landlord");
        return new NamespacedKey(pl, key.toLowerCase());
    }

    @Override
    public ItemStack addNBTTag(ItemStack stack, String key, Object value) {
        ItemMeta meta = stack.getItemMeta();
        if (value instanceof String s) {
            meta.getPersistentDataContainer().set(key(key), PersistentDataType.STRING, s);
        } else if (value instanceof Integer i) {
            meta.getPersistentDataContainer().set(key(key), PersistentDataType.INTEGER, i);
        } else if (value instanceof Double d) {
            meta.getPersistentDataContainer().set(key(key), PersistentDataType.DOUBLE, d);
        } else if (value instanceof Long l) {
            meta.getPersistentDataContainer().set(key(key), PersistentDataType.LONG, l);
        } else if (value instanceof Byte b) {
            meta.getPersistentDataContainer().set(key(key), PersistentDataType.BYTE, b);
        } else {
            meta.getPersistentDataContainer().set(key(key), PersistentDataType.STRING, String.valueOf(value));
        }
        stack.setItemMeta(meta);
        return stack;
    }

    @Override
    public Object getValueFromNBT(ItemStack stack, String key) {
        ItemMeta meta = stack.getItemMeta();
        if (meta == null) return null;
        return meta.getPersistentDataContainer().get(key(key), PersistentDataType.STRING);
    }

    @Override
    public boolean hasNBTTag(ItemStack stack, String key) {
        ItemMeta meta = stack.getItemMeta();
        return meta != null && meta.getPersistentDataContainer().has(key(key), PersistentDataType.STRING);
    }
}
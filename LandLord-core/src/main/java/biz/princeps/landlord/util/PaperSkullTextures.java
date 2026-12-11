package biz.princeps.landlord.util;

import com.destroystokyo.paper.profile.PlayerProfile;
import com.destroystokyo.paper.profile.ProfileProperty;
import org.bukkit.Bukkit;
import org.bukkit.inventory.meta.SkullMeta;

import java.util.UUID;

/**
 * Applies custom skull textures through the Paper profile API. This class must only be
 * class-loaded on Paper: on Spigot neither Bukkit#createProfile nor the Paper PlayerProfile
 * type exist, so referencing this class there would fail with a NoClassDefFoundError. Skulls
 * therefore only calls into this class after checking that the Paper profile API is present.
 */
final class PaperSkullTextures {

    private PaperSkullTextures() {
    }

    /**
     * @return always true; any failure surfaces as an exception
     */
    static boolean apply(SkullMeta meta, UUID uuid, String texture) {
        PlayerProfile profile = Bukkit.createProfile(uuid, uuid.toString().substring(0, 16));
        profile.setProperty(new ProfileProperty("textures", texture));
        meta.setPlayerProfile(profile);
        return true;
    }
}

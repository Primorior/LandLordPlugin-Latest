package biz.princeps.landlord.protection;

import biz.princeps.landlord.api.IOwnedLand;
import com.google.common.collect.Sets;
import org.bukkit.World;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public class LandCache {

    private final Map<String, IOwnedLand> indexLandname = new HashMap<>();
    private final Map<UUID, Set<IOwnedLand>> indexPlayer = new HashMap<>();
    private final Map<World, Set<IOwnedLand>> indexWorld = new HashMap<>();

    public void add(IOwnedLand land) {
        if (land == null) {
            throw new RuntimeException("Can't insert a null land!");
        }

        indexLandname.put(land.getName(), land);
        indexPlayer.computeIfAbsent(land.getOwner(), uuid -> Sets.newHashSet())
                .add(land);
        indexWorld.computeIfAbsent(land.getWorld(), uuid -> Sets.newHashSet())
                .add(land);
    }

    public IOwnedLand getLand(String name) {
        return indexLandname.get(name);
    }

    public Set<IOwnedLand> getLands(UUID uuid) {
        return indexPlayer.getOrDefault(uuid, Collections.emptySet());
    }

    public Set<IOwnedLand> getLands(World world) {
        return indexWorld.getOrDefault(world, Collections.emptySet());
    }

    public boolean contains(String name) {
        return indexLandname.containsKey(name);
    }

    public void remove(String name) {
        IOwnedLand toRemove = indexLandname.get(name);

        if (toRemove.getOwner() != null) {
            Set<IOwnedLand> lands = indexPlayer.get(toRemove.getOwner());
            if (lands != null) {
                lands.remove(toRemove);
            }
        }
        indexWorld.get(toRemove.getWorld()).remove(toRemove);
        indexLandname.remove(name);
    }

    /**
     * Moves a land from the old owner's index to the current owner's one. Call this whenever the owner of a
     * cached land changed (e.g. buyup), otherwise claim limit checks served by this cache stay stale.
     *
     * @param land     the cached land whose owner changed
     * @param oldOwner the owner the land had before the change
     */
    public void updateOwner(IOwnedLand land, UUID oldOwner) {
        if (oldOwner != null) {
            Set<IOwnedLand> oldLands = indexPlayer.get(oldOwner);
            if (oldLands != null) {
                oldLands.remove(land);
            }
        }
        indexPlayer.computeIfAbsent(land.getOwner(), uuid -> Sets.newHashSet())
                .add(land);
    }
}

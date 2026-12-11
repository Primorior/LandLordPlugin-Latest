package biz.princeps.landlord.listener;

import biz.princeps.landlord.api.ClaimType;
import biz.princeps.landlord.api.ILandLord;
import biz.princeps.landlord.api.IOwnedLand;
import biz.princeps.landlord.api.events.LandPostClaimEvent;
import com.sk89q.worldedit.EditSession;
import com.sk89q.worldedit.WorldEdit;
import com.sk89q.worldedit.WorldEditException;
import com.sk89q.worldedit.bukkit.BukkitAdapter;
import com.sk89q.worldedit.extent.clipboard.BlockArrayClipboard;
import com.sk89q.worldedit.extent.clipboard.io.BuiltInClipboardFormat;
import com.sk89q.worldedit.extent.clipboard.io.ClipboardWriter;
import com.sk89q.worldedit.function.operation.ForwardExtentCopy;
import com.sk89q.worldedit.function.operation.Operations;
import com.sk89q.worldedit.math.BlockVector3;
import com.sk89q.worldedit.regions.CuboidRegion;
import com.sk89q.worldedit.regions.Region;
import org.bukkit.World;
import org.bukkit.event.EventHandler;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.logging.Level;

/**
 * This listener creates a snapshot of a chunk after the claim process was done successfully.
 */
public class WGRegenListener extends BasicListener {

    public WGRegenListener(ILandLord plugin) {
        super(plugin);
    }

    @EventHandler
    public void onClaim(LandPostClaimEvent e) {
        // We want to regenerate it to the state where it was claimed initially.
        if (e.getClaimType() != ClaimType.FREE_LAND) {
            return;
        }

        IOwnedLand ownedLand = e.getLand();
        World world = ownedLand.getWorld();
        int x = ownedLand.getChunkX();
        int z = ownedLand.getChunkZ();

        Region region = new CuboidRegion(BlockVector3.at(x << 4, ownedLand.getMinY(), z << 4),
                BlockVector3.at((x << 4) + 15, ownedLand.getMaxY(), (z << 4) + 15));

        WorldEdit worldEdit = WorldEdit.getInstance();
        com.sk89q.worldedit.world.World weWorld = BukkitAdapter.adapt(world);
        EditSession editSession = worldEdit.newEditSession(weWorld);

        BlockArrayClipboard clipboard = new BlockArrayClipboard(region);
        clipboard.setOrigin(region.getMinimumPoint());
        ForwardExtentCopy forwardExtentCopy = new ForwardExtentCopy(editSession, region, clipboard, region.getMinimumPoint());
        forwardExtentCopy.setCopyingEntities(true);
        try {
            Operations.complete(forwardExtentCopy);
        } catch (WorldEditException worldEditException) {
            plugin.getLogger().log(Level.SEVERE, "WorldEdit failed to snapshot land " + e.getLand().getName(),
                    worldEditException);
        } catch (RuntimeException | LinkageError weError) {
            // e.g. NoSuchMethodError when the installed WorldEdit build does not match the running Paper
            // version. The claim itself already succeeded, only the snapshot is missing.
            plugin.getLogger().warning("WorldEdit failed to snapshot land " + e.getLand().getName()
                    + " (" + weError + "). If this keeps happening, your WorldEdit/FAWE build likely does not "
                    + "support this server version - please update it.");
        }

        File file = new File(new File(plugin.getDataFolder(), "chunksaves"), e.getLand().getName());

        try (ClipboardWriter writer = BuiltInClipboardFormat.SPONGE_SCHEMATIC.getWriter(new FileOutputStream(file))) {
            writer.write(clipboard);
        } catch (IOException ioException) {
            plugin.getLogger().log(Level.SEVERE, "Failed to save the snapshot of land " + e.getLand().getName(),
                    ioException);
        } catch (RuntimeException | LinkageError weError) {
            plugin.getLogger().warning("WorldEdit failed to save the snapshot of land " + e.getLand().getName()
                    + " (" + weError + "). Regeneration of this land will not work.");
        }

        editSession.close();
    }
}

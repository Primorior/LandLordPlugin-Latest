package biz.princeps.landlord.regenerators;

import biz.princeps.landlord.api.ILandLord;
import biz.princeps.landlord.api.IOwnedLand;
import biz.princeps.landlord.api.IRegenerationManager;
import com.sk89q.worldedit.EditSession;
import com.sk89q.worldedit.WorldEdit;
import com.sk89q.worldedit.WorldEditException;
import com.sk89q.worldedit.bukkit.BukkitAdapter;
import com.sk89q.worldedit.extent.clipboard.Clipboard;
import com.sk89q.worldedit.extent.clipboard.io.BuiltInClipboardFormat;
import com.sk89q.worldedit.extent.clipboard.io.ClipboardFormat;
import com.sk89q.worldedit.extent.clipboard.io.ClipboardReader;
import com.sk89q.worldedit.function.operation.Operation;
import com.sk89q.worldedit.function.operation.Operations;
import com.sk89q.worldedit.math.BlockVector3;
import com.sk89q.worldedit.session.ClipboardHolder;
import io.papermc.lib.PaperLib;
import org.bukkit.World;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.logging.Level;

public class WGRegenerator implements IRegenerationManager {

    private final ILandLord plugin;

    public WGRegenerator(ILandLord plugin) {
        this.plugin = plugin;
    }

    @Override
    public void regenerateChunk(World world, int x, int z) {
        WorldEdit worldEdit = WorldEdit.getInstance();
        com.sk89q.worldedit.world.World weWorld = BukkitAdapter.adapt(world);

        PaperLib.getChunkAtAsync(world, x, z).thenAccept(chunk -> {
            IOwnedLand land = plugin.getWGManager().getRegion(chunk);
            String landName = land.getName();

            // heal all players so that they dont suffocate in case they have only half a heart left. later we port them up
            for (Entity entity : chunk.getEntities()) {
                if (entity.getType() == EntityType.PLAYER) {
                    plugin.getServer().getPlayer(entity.getName()).setHealth(20);
                }
            }

            Path path = plugin.getDataFolder().toPath().resolve("chunksaves").resolve(landName);

            if (Files.exists(path)) {
                ClipboardFormat format = BuiltInClipboardFormat.SPONGE_SCHEMATIC;

                try (EditSession editSession = worldEdit.newEditSession(weWorld);
                     ClipboardReader reader = format.getReader(Files.newInputStream(path))) {

                    Clipboard clipboard = reader.read();
                    Operation operation = new ClipboardHolder(clipboard)
                            .createPaste(editSession)
                            .to(BlockVector3.at(x << 4, land.getMinY(), z << 4))
                            .ignoreAirBlocks(false)
                            .build();

                    Operations.complete(operation);

                } catch (IOException | WorldEditException e) {
                    plugin.getLogger().log(Level.SEVERE, "WorldEdit failed to regenerate land " + landName, e);
                } catch (RuntimeException | LinkageError e) {
                    // e.g. NoSuchMethodError when the installed WorldEdit build does not match the running
                    // Paper version
                    plugin.getLogger().warning("WorldEdit failed to regenerate land " + landName
                            + " (" + e + "). If this keeps happening, your WorldEdit/FAWE build likely does "
                            + "not support this server version - please update it.");
                }
            }

            // Teleport players up so that they dont suffocate.
            for (Entity entity : chunk.getEntities()) {
                if (entity.getType() == EntityType.PLAYER) {
                    Player p = plugin.getServer().getPlayer(entity.getName());
                    p.setHealth(20);
                    PaperLib.teleportAsync(p, world.getHighestBlockAt(p.getLocation().add(0, 3, 0)).getLocation());
                }
            }
        });
    }
}

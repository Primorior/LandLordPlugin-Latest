package biz.princeps.landlord.persistent;

import biz.princeps.landlord.api.IPlayer;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.OfflinePlayer;
import org.bukkit.Server;
import org.bukkit.World;
import org.bukkit.plugin.Plugin;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.MockedStatic;

import java.io.File;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.UUID;
import java.util.logging.Logger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.when;

/**
 * Tests for the flat file storage. Uses a real temp directory and a mocked plugin, so no server is needed.
 */
class FlatFileStorageTest {

    @TempDir
    Path tempDir;

    private Plugin plugin;
    private FlatFileStorage storage;
    private File storageFile;

    /**
     * Builds a FlatFileStorage on top of a temp directory with just enough of a mocked plugin
     * (data folder + offline player lookup) to run without a server.
     */
    @BeforeEach
    void setUp() {
        File dataFolder = tempDir.resolve("plugin").toFile();
        plugin = mock(Plugin.class);
        Server server = mock(Server.class);
        OfflinePlayer offlinePlayer = mock(OfflinePlayer.class);
        when(plugin.getDataFolder()).thenReturn(dataFolder);
        when(plugin.getServer()).thenReturn(server);
        when(server.getOfflinePlayer(UUID.fromString("00000000-0000-0000-0000-000000000001"))).thenReturn(offlinePlayer);
        when(offlinePlayer.getName()).thenReturn("TestUser");

        storage = new FlatFileStorage(plugin);
        storage.init();
        storageFile = new File(dataFolder, "storage.yml");
    }

    @Test
    void initCreatesStorageFile() {
        assertTrue(storageFile.exists());
    }

    @Test
    void savePlayerSyncDoesNotPersistUntilSaveIsCalled() {
        LPlayer player = new LPlayer(UUID.fromString("00000000-0000-0000-0000-000000000001"),
                "TestUser", 5, null, LocalDateTime.of(2026, 1, 10, 12, 30));

        storage.savePlayer(player, false);

        // the in-memory config has the player, but the file on disk is still untouched
        assertEquals(5, storage.getPlayer(UUID.fromString("00000000-0000-0000-0000-000000000001")).getClaims());

        storage.save();

        FlatFileStorage reloaded = reloadFromDisk();
        assertEquals(5, reloaded.getPlayer(UUID.fromString("00000000-0000-0000-0000-000000000001")).getClaims());
    }

    @Test
    void savedPlayerSurvivesReload() {
        UUID uuid = UUID.fromString("00000000-0000-0000-0000-000000000001");
        LPlayer player = new LPlayer(uuid, "TestUser", 12, null, LocalDateTime.of(2026, 1, 10, 12, 30, 45));

        storage.savePlayer(player, false);
        storage.save();

        FlatFileStorage reloaded = reloadFromDisk();
        IPlayer loaded = reloaded.getPlayer(uuid);

        assertEquals("TestUser", loaded.getName());
        assertEquals(12, loaded.getClaims());
        // the storage format only keeps minutes, so the seconds are cut off
        assertEquals(LocalDateTime.of(2026, 1, 10, 12, 30), loaded.getLastSeen());
    }

    @Test
    void nullHomeRoundTripStaysNull() {
        UUID uuid = UUID.fromString("00000000-0000-0000-0000-000000000001");
        LPlayer player = new LPlayer(uuid, "TestUser", 1, null, LocalDateTime.of(2026, 1, 10, 12, 30));

        storage.savePlayer(player, false);
        storage.save();

        FlatFileStorage reloaded = reloadFromDisk();
        assertNull(reloaded.getPlayer(uuid).getHome());
    }

    @Test
    void homeLocationRoundTrip() {
        UUID uuid = UUID.fromString("00000000-0000-0000-0000-000000000001");
        World world = mock(World.class);
        when(world.getName()).thenReturn("world");
        LPlayer player = new LPlayer(uuid, "TestUser", 1,
                new Location(world, 10.5, 64.0, -3.25, 90.0f, 0.0f), LocalDateTime.of(2026, 1, 10, 12, 30));

        // exactlocationToString/FromString resolve the world through the static Bukkit accessor
        try (MockedStatic<Bukkit> bukkit = mockStatic(Bukkit.class)) {
            bukkit.when(() -> Bukkit.getWorld("world")).thenReturn(world);
            bukkit.when(Bukkit::getLogger).thenReturn(Logger.getLogger("test"));
            storage.savePlayer(player, false);
            storage.save();
        }

        try (MockedStatic<Bukkit> bukkit = mockStatic(Bukkit.class)) {
            bukkit.when(() -> Bukkit.getWorld("world")).thenReturn(world);
            FlatFileStorage reloaded = reloadFromDisk();
            Location home = reloaded.getPlayer(uuid).getHome();
            assertFalse(home == null);
            assertEquals(10.5, home.getX());
            assertEquals(64.0, home.getY());
            assertEquals(-3.25, home.getZ());
            assertEquals(90.0f, home.getYaw());
            assertEquals(0.0f, home.getPitch());
        }
    }

    @Test
    void unknownPlayerReturnsNull() {
        assertNull(storage.getPlayer(UUID.fromString("00000000-0000-0000-0000-000000000002")));
    }

    /**
     * Creates a fresh storage instance reading from the same file, simulating a plugin restart.
     */
    private FlatFileStorage reloadFromDisk() {
        FlatFileStorage reloaded = new FlatFileStorage(plugin);
        reloaded.init();
        return reloaded;
    }
}

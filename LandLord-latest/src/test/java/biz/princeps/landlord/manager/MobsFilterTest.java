package biz.princeps.landlord.manager;

import biz.princeps.landlord.api.ILandLord;
import org.bukkit.Server;
import org.bukkit.UnsafeValues;
import org.bukkit.configuration.file.YamlConfiguration;
import org.junit.jupiter.api.Test;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * Reproduces the "empty mob spawning gui" bug: replays the exact filter of AManage
 * (toggleableMobs list + permission) against the real MobsManager registration and the shipped config.
 */
class MobsFilterTest {

    @Test
    void shippedConfigPassesMobsThroughFilter() throws Exception {
        Server server = mock(Server.class);
        UnsafeValues unsafe = mock(UnsafeValues.class);
        // high data version: every register method in MobsManager runs
        when(unsafe.getDataVersion()).thenReturn(5000);
        when(server.getUnsafe()).thenReturn(unsafe);
        ILandLord plugin = mock(ILandLord.class);
        when(plugin.getServer()).thenReturn(server);

        // the shipped config.yml is on the test classpath via this module's main resources
        YamlConfiguration config = new YamlConfiguration();
        try (InputStream in = getClass().getResourceAsStream("/config.yml")) {
            assertTrue(in != null, "config.yml not on test classpath");
            config.loadFromString(new String(in.readAllBytes(), StandardCharsets.UTF_8));
        }

        MobsManager mobsManager = new MobsManager(plugin);

        Set<String> toggleMobs = new HashSet<>(
                config.getStringList("Manage.mob-spawning.toggleableMobs"));

        long matching = mobsManager.values().stream()
                .filter(m -> toggleMobs.contains(m.getName()))
                .count();

        assertTrue(matching > 0,
                "No mob passes the toggleableMobs filter, the gui would be empty! "
                        + "registered=" + mobsManager.values().size()
                        + ", toggleable=" + toggleMobs.size());
    }
}

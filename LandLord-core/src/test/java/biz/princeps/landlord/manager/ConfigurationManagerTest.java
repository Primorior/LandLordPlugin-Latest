package biz.princeps.landlord.manager;

import org.bukkit.configuration.file.YamlConfiguration;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ConfigurationManagerTest {

    private static YamlConfiguration fromYaml(String yaml) {
        YamlConfiguration config = new YamlConfiguration();
        try {
            config.loadFromString(yaml);
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
        return config;
    }

    @Test
    void addsMissingKeysAndKeepsExistingValues() {
        YamlConfiguration target = fromYaml(String.join("\n",
                "version: 34",
                "Autosave:",
                "  enabled: false",
                "language: myOwnValue",
                "oldSection:",
                "  oldKey: keepMe"));
        YamlConfiguration source = fromYaml(String.join("\n",
                "version: 35",
                "Autosave:",
                "  enabled: true",
                "  interval: 15",
                "language: en",
                "Multi:",
                "  hugeSize: '&cToo big! %max_size%!'",
                "ClaimHeight:",
                "  method: FULL",
                "oldSection:",
                "  oldKey: jarValue",
                "  newKey: added"));

        ConfigurationManager.mergeMissing(target, source);

        // existing values are kept, even when they differ from the shipped default
        assertEquals(false, target.getBoolean("Autosave.enabled"));
        assertEquals("myOwnValue", target.getString("language"));
        assertEquals("keepMe", target.getString("oldSection.oldKey"));

        // missing keys are added, also inside existing sections and as new sections
        assertEquals(15, target.getInt("Autosave.interval"));
        assertEquals("&cToo big! %max_size%!", target.getString("Multi.hugeSize"));
        assertEquals("FULL", target.getString("ClaimHeight.method"));
        assertEquals("added", target.getString("oldSection.newKey"));

        // version is not touched by the merge itself
        assertEquals(34, target.getInt("version"));
    }

    @Test
    void doesNotOverwriteExplicitlyUnsetNodes() {
        // worlds.world is present but empty in the shipped config; an old config without it
        // must not be blocked from receiving children
        YamlConfiguration target = fromYaml("version: 34\nother: x");
        YamlConfiguration source = fromYaml(String.join("\n",
                "version: 35",
                "worlds:",
                "  example:",
                "    ClaimHeight:",
                "      method: FIXED"));

        ConfigurationManager.mergeMissing(target, source);

        assertEquals("FIXED", target.getString("worlds.example.ClaimHeight.method"));
        assertEquals("x", target.getString("other"));
    }

    @Test
    void addsNothingWhenNothingIsMissing() {
        YamlConfiguration target = fromYaml("version: 35\na: 1\nb:\n  c: true");
        YamlConfiguration source = fromYaml("version: 35\na: 1\nb:\n  c: false");

        ConfigurationManager.mergeMissing(target, source);

        // b.c differs on purpose in the jar: existing values must never be overwritten
        assertEquals(true, target.getBoolean("b.c"));
        assertEquals(1, target.getInt("a"));
        assertFalse(target.isSet("b.d"));
        assertTrue(target.getKeys(true).size() >= 3);
    }
}

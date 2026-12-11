package biz.princeps.lib.util;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;

import java.util.ArrayList;
import java.util.List;

/**
 * Converts between legacy color-coded strings (both &amp; and § styles) and Adventure components.
 * Paper deprecated the String based ItemMeta and chat APIs in favor of components; this keeps the
 * rest of the codebase on plain strings.
 */
public final class LegacyText {

    private static final LegacyComponentSerializer SECTION_SERIALIZER = LegacyComponentSerializer.legacySection();

    private LegacyText() {
    }

    /**
     * Normalizes &amp;-style color codes to §-style, so a single serializer handles both inputs.
     * Ampersands that are not followed by a color/format code are kept as literal text.
     */
    public static String normalize(String legacy) {
        if (legacy == null) {
            return null;
        }
        return legacy.replaceAll("&(?=[0-9a-fk-orA-FK-OR])", "§");
    }

    public static List<String> normalize(List<String> legacy) {
        if (legacy == null) {
            return null;
        }
        List<String> lines = new ArrayList<>(legacy.size());
        for (String line : legacy) {
            lines.add(normalize(line));
        }
        return lines;
    }

    public static Component toComponent(String legacy) {
        if (legacy == null) {
            return null;
        }
        return SECTION_SERIALIZER.deserialize(normalize(legacy));
    }

    public static List<Component> toComponents(List<String> legacy) {
        if (legacy == null) {
            return null;
        }
        List<Component> components = new ArrayList<>(legacy.size());
        for (String line : legacy) {
            components.add(toComponent(line));
        }
        return components;
    }

    public static String toLegacy(Component component) {
        if (component == null) {
            return null;
        }
        return SECTION_SERIALIZER.serialize(component);
    }

    public static List<String> toLegacy(List<Component> components) {
        if (components == null) {
            return null;
        }
        List<String> lines = new ArrayList<>(components.size());
        for (Component component : components) {
            lines.add(toLegacy(component));
        }
        return lines;
    }
}

package com.github.einjerjar.mc.keymap.keys.layout;

import com.github.einjerjar.mc.keymap.Keymap;
import com.google.gson.Gson;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.io.IOException;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.*;

/**
 * Layout instance, and Registry of layouts for the mod
 * TODO: Separate the registry
 */
@ToString
@AllArgsConstructor
@Accessors(fluent = true)
public class KeyLayout {
    /**
     * Where the default layouts are located
     */
    private static final String LAYOUT_ROOT = "assets/keymap/layouts";
    /**
     * The default layout (en_us (iirc))
     * TODO: Check if this is even used at all
     */
    @Getter
    protected static KeyLayout layoutDefault;
    /**
     * The current layout
     * TODO: Check if this is even used at all
     */
    @Getter
    protected static KeyLayout layoutCurrent;
    /**
     * List of all registered layouts and their name codes
     */
    @Getter
    protected static HashMap<String, KeyLayout> layouts = new HashMap<>();

    /**
     * The metadata for this layout instance
     */
    @Getter
    @Setter
    protected KeyMeta meta;
    /**
     * The actual key groups
     */
    @Getter
    @Setter
    protected Keys keys;

    /**
     * Registers a layout
     *
     * @param layout The layout to register
     */
    public static void registerLayout(KeyLayout layout) {
        updateMouseKeys(layout.keys.mouse());
        updateMouseKeys(layout.keys.basic());
        updateMouseKeys(layout.keys.numpad());
        updateMouseKeys(layout.keys.extra());
        layouts.put(Objects.requireNonNull(layout.meta.code), layout);
    }

    /**
     * Assures all the items under the mouse group, that they are, indeed part of the mouse group
     *
     * @param rows The rows under the mouse group, or any other group for that matter
     */
    protected static void updateMouseKeys(List<KeyRow> rows) {
        for (KeyRow row : rows) {
            for (KeyData key : row.row) {
                if (key.code < 10) {
                    key.mouse(true);
                }
            }
        }
    }

    /**
     * Loads all the predefined layouts from the mod
     */
    public static void loadKeys() {
        Set<String> names = new LinkedHashSet<>();
        names.add("en_us.json");
        try (var index = resource("layouts.index")) {
            index.lines().filter(name -> name.endsWith(".json")).forEach(names::add);
        } catch (Exception error) {
            Keymap.logger().warn("Cannot read layout index", error);
        }

        Gson gson = new Gson();
        for (String name : names) {
            try (var reader = resource(name)) {
                registerLayout(gson.fromJson(reader, KeyLayout.class));
            } catch (Exception error) {
                Keymap.logger().warn("Cannot load keyboard layout {}", name, error);
            }
        }
        layoutDefault = getLayoutWithCode("en_us");
        layouts.putIfAbsent(layoutDefault.meta.code, layoutDefault);
    }

    private static BufferedReader resource(String name) throws IOException {
        var stream = KeyLayout.class.getResourceAsStream("/" + LAYOUT_ROOT + "/" + name);
        if (stream == null) throw new IOException("Missing layout resource " + name);
        return new BufferedReader(new InputStreamReader(stream, StandardCharsets.UTF_8));
    }

    /**
     * Should return the current layout, iirc is not used at all
     * TODO: Use or remove, prolly use, idk
     *
     * @return The current layout
     */
    public static KeyLayout getCurrentLayout() {
        return layoutCurrent;
    }

    /**
     * Gets a layout based on its name code
     *
     * @param code The name code of the layout
     *
     * @return The chosen layout, or english if not found
     */
    public static KeyLayout getLayoutWithCode(String code) {
        if (code != null && layouts.containsKey(code)) return layouts.get(code);
        Keymap.logger().warn("Cannot find layout for [{}], defaulting to en_us", code);
        if (layouts.containsKey("en_us")) return layouts.get("en_us");
        if (!layouts.isEmpty()) return layouts.values().iterator().next();
        if (layoutDefault == null) {
            layoutDefault = new KeyLayout(new KeyMeta("Keymap", "English (US)", "en_us"), new Keys());
        }
        return layoutDefault;
    }
}

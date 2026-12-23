package com.github.einjerjar.mc.keymap.cross;

import java.io.File;
import java.nio.file.Path;

public final class Services {
    private Services() {}

    private static Path directory;

    public static void initialize(Path configDir) {
        directory = configDir;
    }

    public static File config(String name) {
        return directory.resolve(name).toFile();
    }
}

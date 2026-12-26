package com.davidblackcn.lorianarchorbit.config;

import com.davidblackcn.lorianarchorbit.LorianArchOrbit;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

/** Completes the language-only options file a launcher can create before YOSBR runs. */
public final class FirstLaunchOptions {
    private static final System.Logger LOGGER = System.getLogger(LorianArchOrbit.MOD_ID + ".options");
    private static final Set<String> LAUNCHER_KEYS = Set.of("lang", "forceUnicodeFont");

    private FirstLaunchOptions() {}

    public static void initialize(Path gameDirectory, Path configDirectory) {
        Path options = gameDirectory.resolve("options.txt");
        Path template = configDirectory.resolve("yosbr/options.txt");
        Path marker = configDirectory.resolve(LorianArchOrbit.MOD_ID).resolve("first_launch_options.done");
        try {
            if (!Files.notExists(marker, LinkOption.NOFOLLOW_LINKS)
                    || !Files.isRegularFile(template, LinkOption.NOFOLLOW_LINKS)
                    || !Files.isRegularFile(options, LinkOption.NOFOLLOW_LINKS)) return;

            String defaults = Files.readString(template);
            if (defaults.isBlank()) return;
            Files.createDirectories(marker.getParent());
            String original = Files.readString(options);
            String merged = merge(original, defaults);
            if (merged != null) {
                replaceIfUnchanged(options, original, merged);
                LOGGER.log(System.Logger.Level.INFO, "Applied missing YOSBR options before first load");
            }
            // Existing player settings also finish the check. Never reapply on a later reset or upgrade.
            Files.createFile(marker);
        } catch (IOException | SecurityException error) {
            LOGGER.log(System.Logger.Level.WARNING, "Could not initialize first-launch options", error);
        }
    }

    private static String merge(String original, String defaults) {
        Map<String, String> existing = parse(original);
        if (existing == null || !LAUNCHER_KEYS.containsAll(existing.keySet())) return null;
        Map<String, String> combined = parse(defaults);
        if (combined == null || existing.keySet().containsAll(combined.keySet())) return null;

        combined.putAll(existing);
        StringBuilder result = new StringBuilder();
        combined.forEach((key, value) -> result.append(key).append(':').append(value).append('\n'));
        return result.toString();
    }

    private static Map<String, String> parse(String contents) {
        Map<String, String> entries = new LinkedHashMap<>();
        if (contents.startsWith("\uFEFF")) contents = contents.substring(1);
        for (String line : contents.lines().toList()) {
            if (line.isBlank()) continue;
            int separator = line.indexOf(':');
            if (separator <= 0 || line.indexOf('\0') >= 0) return null;
            String key = line.substring(0, separator);
            String value = line.substring(separator + 1);
            if (key.chars().anyMatch(Character::isWhitespace) || entries.putIfAbsent(key, value) != null) return null;
            if (key.equals("lang") && !value.matches("[A-Za-z0-9_-]+")) return null;
            if (key.equals("forceUnicodeFont") && !value.equals("true") && !value.equals("false")) return null;
        }
        return entries;
    }

    private static void replaceIfUnchanged(Path options, String original, String merged) throws IOException {
        Path temporary = Files.createTempFile(options.getParent(), "options.txt.", ".tmp");
        try {
            Files.writeString(temporary, merged);
            if (!Files.readString(options).equals(original)) {
                throw new IOException("options.txt changed during initialization");
            }
            // If atomic replacement is unavailable, leave the launcher's file intact.
            Files.move(temporary, options, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
        } finally {
            Files.deleteIfExists(temporary);
        }
    }
}

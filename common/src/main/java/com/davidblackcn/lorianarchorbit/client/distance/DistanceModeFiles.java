package com.davidblackcn.lorianarchorbit.client.distance;

import com.davidblackcn.lorianarchorbit.LorianArchOrbit;
import com.davidblackcn.lorianarchorbit.config.AtomicFileWriter;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.typesafe.config.ConfigFactory;
import com.typesafe.config.parser.ConfigDocumentFactory;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/** Third-party files are authoritative. Our own file holds only first-use and deferred selection. */
final class DistanceModeFiles {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();
    private static final List<String> VOXY_KEYS = List.of("enabled", "enable_rendering", "ingest_enabled");
    private final Path state;
    private final Path bobby;
    private final Path voxy;
    private final AtomicFileWriter writer;

    DistanceModeFiles(Path config, AtomicFileWriter writer) {
        state = config.resolve(LorianArchOrbit.MOD_ID).resolve("distance_mode.json");
        bobby = config.resolve("bobby.conf");
        voxy = config.resolve("voxy-config.json");
        this.writer = writer;
    }

    record State(boolean initialized, DistanceMode pending) {
        DistanceMode startupTarget(DistanceMode observed) {
            if (pending != null) return pending;
            return !initialized && observed == DistanceMode.CUSTOM ? DistanceMode.NORMAL : null;
        }
    }

    State load() throws IOException {
        if (Files.notExists(state)) return new State(false, null);
        JsonObject json = JsonParser.parseString(Files.readString(state)).getAsJsonObject();
        if (!json.has("initialized") || !json.getAsJsonPrimitive("initialized").isBoolean()) {
            throw new IOException("Invalid distance mode state: " + state);
        }
        DistanceMode pending = json.has("pending") ? DistanceMode.valueOf(json.get("pending").getAsString()) : null;
        if (pending == DistanceMode.CUSTOM) throw new IOException("Invalid pending distance mode");
        return new State(json.get("initialized").getAsBoolean(), pending);
    }

    void savePending(DistanceMode pending) throws IOException {
        if (pending == DistanceMode.CUSTOM) throw new IllegalArgumentException("Cannot select CUSTOM");
        JsonObject json = new JsonObject();
        json.addProperty("initialized", true);
        if (pending != null) json.addProperty("pending", pending.name());
        writer.write(state, encode(json).getBytes(StandardCharsets.UTF_8));
    }

    private record Change(Path path, String original, String updated) {}

    void apply(DistanceMode target, boolean hasBobby, boolean hasVoxy) throws IOException {
        if (target == DistanceMode.CUSTOM || target == DistanceMode.BOBBY && !hasBobby
                || target == DistanceMode.VOXY && !hasVoxy) {
            throw new IllegalArgumentException("Unavailable mode: " + target);
        }

        // Parse both originals before touching either one. Never replace a broken file with defaults.
        List<Change> changes = new ArrayList<>();
        if (hasVoxy) {
            String original = Files.readString(voxy);
            JsonObject json = JsonParser.parseString(original).getAsJsonObject();
            for (String key : VOXY_KEYS) {
                if (json.has(key) && !json.getAsJsonPrimitive(key).isBoolean()) {
                    throw new IOException("Invalid " + key + " in " + voxy);
                }
            }
            if (!matches(json, target == DistanceMode.VOXY)) {
                for (String key : VOXY_KEYS) json.addProperty(key, target == DistanceMode.VOXY);
                changes.add(new Change(voxy, original, encode(json)));
            }
        }
        if (hasBobby) {
            String original = Files.readString(bobby);
            String updated = BobbyDocument.withEnabled(original, target == DistanceMode.BOBBY);
            if (!original.equals(updated)) changes.add(new Change(bobby, original, updated));
        }

        List<Change> written = new ArrayList<>();
        try {
            for (Change change : changes) {
                if (!Files.readString(change.path).equals(change.original)) {
                    throw new IOException("Configuration changed while applying mode: " + change.path);
                }
                writer.write(change.path, change.updated.getBytes(StandardCharsets.UTF_8));
                written.add(change);
            }
            if (hasVoxy && !matches(JsonParser.parseString(Files.readString(voxy)).getAsJsonObject(),
                    target == DistanceMode.VOXY)) throw new IOException("Voxy configuration did not persist");
            if (hasBobby && BobbyDocument.enabled(Files.readString(bobby)) != (target == DistanceMode.BOBBY)) {
                throw new IOException("Bobby configuration did not persist");
            }
            savePending(null);
        } catch (IOException | RuntimeException | LinkageError failure) {
            for (Change change : written.reversed()) {
                try {
                    if (Files.readString(change.path).equals(change.updated)) {
                        writer.write(change.path, change.original.getBytes(StandardCharsets.UTF_8));
                    }
                } catch (IOException | RuntimeException rollbackFailure) {
                    failure.addSuppressed(rollbackFailure);
                }
            }
            throw failure;
        }
    }

    private static boolean matches(JsonObject json, boolean enabled) {
        return VOXY_KEYS.stream().allMatch(key -> json.has(key) && json.getAsJsonPrimitive(key).isBoolean()
                && json.get(key).getAsBoolean() == enabled);
    }

    private static String encode(JsonObject json) {
        return GSON.toJson(json) + System.lineSeparator();
    }

    // Keep optional HOCON classes out of the Voxy-only class loading path.
    private static final class BobbyDocument {
        static String withEnabled(String source, boolean enabled) {
            var config = ConfigFactory.parseString(source);
            if (config.hasPathOrNull("enabled") && config.getBoolean("enabled") == enabled) return source;
            return ConfigDocumentFactory.parseString(source)
                    .withValueText("enabled", Boolean.toString(enabled)).render();
        }

        static boolean enabled(String source) {
            return ConfigFactory.parseString(source).getBoolean("enabled");
        }
    }
}

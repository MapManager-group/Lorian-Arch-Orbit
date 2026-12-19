package com.davidblackcn.lorianarchorbit.client.distance;

import com.davidblackcn.lorianarchorbit.config.AtomicFileWriter;
import com.davidblackcn.lorianarchorbit.config.NioAtomicFileWriter;
import com.google.gson.JsonParser;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static com.davidblackcn.lorianarchorbit.client.distance.DistanceMode.*;
import static org.junit.jupiter.api.Assertions.*;

class DistanceModeTest {
    private static final String BOBBY_CONF = """
            # Keep this comment, too
            enabled = true # multiplayer
            no-block-entities = true
            max-render-distance = 96
            extra { enabled = true }
            """;
    private static final String VOXY_JSON = """
            {"enabled":false, "enable_rendering":false, "ingest_enabled":false,
             "section_render_distance":48.0, "future":{"key":"preserve me"}}
            """;
    @TempDir Path config;
    private final AtomicFileWriter writer = new NioAtomicFileWriter(System.getLogger("test"));

    @Test
    void classifiesAllSixteenSwitchCombinations() {
        for (int bits = 0; bits < 16; ++bits) {
            DistanceMode expected = switch (bits) {
                case 0 -> NORMAL;
                case 1 -> BOBBY;
                case 14 -> VOXY;
                default -> CUSTOM;
            };
            assertEquals(expected, DistanceMode.from((bits & 1) != 0, (bits & 2) != 0,
                    (bits & 4) != 0, (bits & 8) != 0));
        }
    }

    @Test
    void onlyFirstUseNormalizesConflictsAndDeferredSelectionWins() {
        var first = new DistanceModeFiles.State(false, null);
        for (DistanceMode valid : List.of(NORMAL, BOBBY, VOXY)) assertNull(first.startupTarget(valid));
        assertEquals(NORMAL, first.startupTarget(CUSTOM));
        assertNull(new DistanceModeFiles.State(true, null).startupTarget(CUSTOM));
        assertEquals(BOBBY, new DistanceModeFiles.State(true, BOBBY).startupTarget(CUSTOM));
    }

    @Test
    void switchingPreservesCommentsUnknownFieldsAndCaches() throws IOException {
        Path bobby = Files.writeString(config.resolve("bobby.conf"), BOBBY_CONF);
        Path voxy = Files.writeString(config.resolve("voxy-config.json"), VOXY_JSON);
        Path cache = Files.writeString(config.resolve("region.cache"), "visited");
        var files = new DistanceModeFiles(config, writer);
        for (DistanceMode target : List.of(VOXY, NORMAL, BOBBY)) {
            files.apply(target, true, true);
            String hocon = Files.readString(bobby);
            assertTrue(hocon.contains("enabled = " + (target == BOBBY) + " # multiplayer"), hocon);
            assertTrue(hocon.contains("# Keep this comment, too"));
            assertTrue(hocon.contains("extra { enabled = true }"));
            assertTrue(hocon.contains("no-block-entities = true"));
            assertTrue(hocon.contains("max-render-distance = 96"));
            var json = JsonParser.parseString(Files.readString(voxy)).getAsJsonObject();
            for (String name : List.of("enabled", "enable_rendering", "ingest_enabled")) {
                assertEquals(target == VOXY, json.get(name).getAsBoolean());
            }
            assertEquals(48, json.get("section_render_distance").getAsInt());
            assertEquals("preserve me", json.getAsJsonObject("future").get("key").getAsString());
            assertEquals("visited", Files.readString(cache));
        }
    }

    @Test
    void pendingCanBeReplacedCancelledOrAppliedAfterRelaunch() throws IOException {
        var files = new DistanceModeFiles(config, writer);
        assertFalse(files.load().initialized());
        Path bobby = Files.writeString(config.resolve("bobby.conf"), BOBBY_CONF);
        files.savePending(VOXY);
        files.savePending(NORMAL);
        assertEquals(NORMAL, new DistanceModeFiles(config, writer).load().pending());
        assertEquals(BOBBY_CONF, Files.readString(bobby));
        files.savePending(null);
        assertNull(files.load().pending());
        assertEquals(BOBBY_CONF, Files.readString(bobby));
        files.savePending(NORMAL);
        files.apply(files.load().pending(), true, false);
        assertEquals(new DistanceModeFiles.State(true, null), files.load());
        assertTrue(Files.readString(bobby).contains("enabled = false"));
        assertFalse(Files.exists(config.resolve("voxy-config.json")));
    }

    @Test
    void absentModsAndUnselectableModesNeverCreateFiles() throws IOException {
        var files = new DistanceModeFiles(config, writer);
        Files.writeString(config.resolve("voxy-config.json"), VOXY_JSON);
        assertThrows(IllegalArgumentException.class, () -> files.apply(BOBBY, false, true));
        assertThrows(IllegalArgumentException.class, () -> files.apply(VOXY, true, false));
        assertThrows(IllegalArgumentException.class, () -> files.apply(CUSTOM, true, true));
        files.apply(VOXY, false, true);
        assertFalse(Files.exists(config.resolve("bobby.conf")));
    }

    @Test
    void malformedConfigurationPreventsPartialUpdates() throws IOException {
        Path bobby = Files.writeString(config.resolve("bobby.conf"), "enabled={");
        Path voxy = Files.writeString(config.resolve("voxy-config.json"), VOXY_JSON);
        var files = new DistanceModeFiles(config, writer);
        assertThrows(RuntimeException.class, () -> files.apply(VOXY, true, true));
        assertEquals(VOXY_JSON, Files.readString(voxy));
        Files.writeString(bobby, BOBBY_CONF);
        Files.writeString(voxy, "{\"enabled\":\"invalid\"}");
        assertThrows(IOException.class, () -> files.apply(NORMAL, true, true));
        assertEquals(BOBBY_CONF, Files.readString(bobby));
        assertFalse(files.load().initialized());
    }

    @Test
    void failedSecondWriteOrStateWriteRestoresOriginalsAndRetainsPending() throws IOException {
        Path bobby = Files.writeString(config.resolve("bobby.conf"), BOBBY_CONF);
        Path voxy = Files.writeString(config.resolve("voxy-config.json"), VOXY_JSON);
        new DistanceModeFiles(config, writer).savePending(VOXY);
        for (String failingFile : List.of("bobby.conf", "distance_mode.json")) {
            var files = new DistanceModeFiles(config, (target, content) -> {
                if (target.getFileName().toString().equals(failingFile)) throw new IOException("read-only");
                writer.write(target, content);
            });
            assertThrows(IOException.class, () -> files.apply(VOXY, true, true));
            assertEquals(BOBBY_CONF, Files.readString(bobby));
            assertEquals(VOXY_JSON, Files.readString(voxy));
            assertEquals(VOXY, files.load().pending());
        }
    }
}

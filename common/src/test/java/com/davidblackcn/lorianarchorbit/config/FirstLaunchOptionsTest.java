package com.davidblackcn.lorianarchorbit.config;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

final class FirstLaunchOptionsTest {
    private static final String DEFAULTS = """
            lang:zh_cn
            gamma:1.0
            resourcePacks:["vanilla","file/汉化.zip","continuity:default","continuity:glass_pane_culling_fix"]
            key_key.advancements:key.keyboard.left.bracket
            """;

    @TempDir Path game;

    private Path options() {
        return game.resolve("options.txt");
    }

    private Path marker() {
        return game.resolve("config/lorian_arch_orbit/first_launch_options.done");
    }

    private void template(String contents) throws IOException {
        Path directory = Files.createDirectories(game.resolve("config/yosbr"));
        Files.writeString(directory.resolve("options.txt"), contents);
    }

    private void initialize() {
        FirstLaunchOptions.initialize(game, game.resolve("config"));
    }

    @Test
    void missingRootIsLeftToYosbr() throws IOException {
        template(DEFAULTS);
        initialize();
        assertFalse(Files.exists(options()));
        assertFalse(Files.exists(marker()));
    }

    @Test
    void missingOrBlankTemplateDoesNothing() throws IOException {
        Files.writeString(options(), "lang:en_us");
        initialize();
        assertFalse(Files.exists(marker()));
        template("\n");
        initialize();
        assertFalse(Files.exists(marker()));
        assertEquals("lang:en_us", Files.readString(options()));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", " \r\n", "\uFEFFlang:zh_cn\r\n", "\nlang:zh_cn"})
    void fillsMissingOptionsBeforeFirstRead(String launcher) throws IOException {
        template(DEFAULTS);
        Files.writeString(options(), launcher);
        initialize();
        assertEquals(DEFAULTS, Files.readString(options()));
        assertTrue(Files.exists(marker()));
    }

    @Test
    void launcherWinsAndTemplateOrderAndColonsArePreserved() throws IOException {
        template(DEFAULTS + "forceUnicodeFont:false\n");
        Files.writeString(options(), "\nlang:en_us\r\nforceUnicodeFont:true");
        initialize();
        assertEquals(DEFAULTS.replace("zh_cn", "en_us") + "forceUnicodeFont:true\n", Files.readString(options()));
    }

    @Test
    void neverRestoresDefaultsAfterPlayerEditsOrTemplateUpdates() throws IOException {
        template(DEFAULTS);
        Files.writeString(options(), "forceUnicodeFont:true");
        initialize();
        assertEquals(DEFAULTS + "forceUnicodeFont:true\n", Files.readString(options()));
        template(DEFAULTS.replace("gamma:1.0", "gamma:0.8"));
        for (String edited : new String[]{"key_key.advancements:key.keyboard.l\nresourcePacks:[]", "lang:de_de", ""}) {
            Files.writeString(options(), edited);
            initialize();
            assertEquals(edited, Files.readString(options()));
        }
    }

    @ParameterizedTest
    @ValueSource(strings = {"lang:zh_cn\ngamma:0.2", "key_key.advancements:key.keyboard.l",
            "resourcePacks:[]", "version:5023", "unknown:yes", "lang:en_us\nlang:zh_cn",
            "lang", ":true", "lang:", "lang:en_us:bad", "forceUnicodeFont:maybe"})
    void skipsExistingOrAmbiguousFilesEvenIfLaterReset(String original) throws IOException {
        template(DEFAULTS);
        Files.writeString(options(), original);
        initialize();
        assertEquals(original, Files.readString(options()));
        Files.writeString(options(), "");
        initialize();
        assertEquals("", Files.readString(options()));
    }

    @ParameterizedTest
    @ValueSource(strings = {"broken", "gamma:0.1\ngamma:1.0", "bad key:1", "forceUnicodeFont:on"})
    void rejectsWholeMalformedTemplate(String badLine) throws IOException {
        template(DEFAULTS + badLine);
        Files.writeString(options(), "lang:fr_fr");
        initialize();
        assertEquals("lang:fr_fr", Files.readString(options()));
    }

    @Test
    void invalidUtf8DoesNotReplacePlayerData() throws IOException {
        template(DEFAULTS);
        byte[] invalid = {(byte) 0xc3, 0x28};
        Files.write(options(), invalid);
        initialize();
        assertArrayEquals(invalid, Files.readAllBytes(options()));
    }
}

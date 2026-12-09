package com.davidblackcn.lorianarchorbit.palette.hueblocks;

import com.davidblackcn.lorianarchorbit.config.PalettePreset;
import com.davidblackcn.lorianarchorbit.palette.BuiltinPalettePresets;
import com.google.gson.JsonParser;
import net.minecraft.SharedConstants;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.item.BlockItem;
import org.junit.jupiter.api.Test;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import static org.junit.jupiter.api.Assertions.*;

class HueBlocksPresetTest {
    @Test
    void mappingsOnlyExposeRealBlockItemsAndExcludeSpecialStateTextures() throws Exception {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
        try (var input = getClass().getResourceAsStream("/assets/lorian_arch_orbit/hueblocks/texture_blocks.json")) {
            assertNotNull(input);
            var mapping = JsonParser.parseReader(new InputStreamReader(input, StandardCharsets.UTF_8)).getAsJsonObject();
            assertTrue(mapping.size() > 300);
            assertFalse(mapping.has("copper_bulb_lit.png"));
            assertTrue(mapping.getAsJsonArray("ancient_debris_side.png").asList().stream()
                    .anyMatch(value -> value.getAsString().equals("minecraft:ancient_debris")));
            for (var entry : mapping.entrySet()) {
                for (var value : entry.getValue().getAsJsonArray()) {
                    Identifier id = Identifier.parse(value.getAsString());
                    assertTrue(BuiltInRegistries.ITEM.containsKey(id), id.toString());
                    assertInstanceOf(BlockItem.class, BuiltInRegistries.ITEM.getValue(id), id.toString());
                }
            }
        }
    }

    @Test
    void colorPresetMembersExistInRegistry() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
        for (var group : BuiltinPalettePresets.groups(PalettePreset.COLOR_CATEGORIES)) {
            for (var member : group.members()) {
                Identifier id = Identifier.parse(member.itemId());
                assertTrue(BuiltInRegistries.ITEM.containsKey(id), member.itemId());
            }
        }
    }
}

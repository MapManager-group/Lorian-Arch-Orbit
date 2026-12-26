package com.davidblackcn.lorianarchorbit.fabric.client.compat.radial;

import com.davidblackcn.lorianarchorbit.LorianArchOrbit;
import com.davidblackcn.lorianarchorbit.client.ClientPaletteRuntime;
import dev.velolib.radial.RadialClient;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;

public final class RadialInputCompat {
    private static boolean disabled;

    private RadialInputCompat() {}

    public static void initialize() {
        // Radial consumes the open key at the end of the tick and releases its lock on key-up.
        ClientTickEvents.START_CLIENT_TICK.register(RadialInputCompat::onStartClientTick);
    }

    private static void onStartClientTick(Minecraft minecraft) {
        if (disabled) return;
        try {
            boolean palette = sharesPressedKey(ClientPaletteRuntime.wheelKey())
                    && ClientPaletteRuntime.shouldBlockRadialInput(minecraft);
            boolean temporary = sharesPressedKey(ClientPaletteRuntime.temporaryWheelKey())
                    && ClientPaletteRuntime.canHandleTemporaryInput(minecraft);
            if (palette || temporary) RadialClient.lockKey();
        } catch (LinkageError error) {
            // These hooks are public in Radial 3.3 but outside its slot API.
            disabled = true;
            System.getLogger(LorianArchOrbit.MOD_ID + ".compat.radial").log(System.Logger.Level.WARNING,
                    "Radial's key bindings are incompatible. Shared-key handling is disabled.", error);
        }
    }

    private static boolean sharesPressedKey(KeyMapping key) {
        return key != null && !key.isUnbound() && key.isDown() && key.same(RadialClient.OPEN_RADIAL);
    }
}

package com.davidblackcn.lorianarchorbit.fabric.client.compat.distance;

import com.davidblackcn.lorianarchorbit.client.distance.DistanceModeRuntime;
import de.johni0702.minecraft.bobby.Bobby;
import de.johni0702.minecraft.bobby.ext.ClientChunkCacheExt;
import net.minecraft.client.Minecraft;

public final class BobbyDistance implements DistanceModeRuntime.Bobby {
    @Override
    public boolean enabled() {
        return Bobby.getInstance().getConfig().isEnabled();
    }

    @Override
    public boolean hasManager() {
        var cache = Minecraft.getInstance().level.getChunkSource();
        return cache instanceof ClientChunkCacheExt ext && ext.bobby_getFakeChunkManager() != null;
    }
}

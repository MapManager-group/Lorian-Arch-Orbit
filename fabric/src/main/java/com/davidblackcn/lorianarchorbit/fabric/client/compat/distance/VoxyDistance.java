package com.davidblackcn.lorianarchorbit.fabric.client.compat.distance;

import com.davidblackcn.lorianarchorbit.client.distance.DistanceMode;
import com.davidblackcn.lorianarchorbit.client.distance.DistanceModeRuntime;
import me.cortex.voxy.client.config.VoxyConfig;
import me.cortex.voxy.client.core.util.IrisUtil;
import me.cortex.voxy.commonImpl.VoxyCommon;

public final class VoxyDistance implements DistanceModeRuntime.Voxy {
    @Override
    public boolean available() {
        return VoxyCommon.isAvailable();
    }

    @Override
    public DistanceMode read(boolean bobby) {
        VoxyConfig config = VoxyConfig.CONFIG;
        return DistanceMode.from(bobby, config.enabled, config.enableRendering, config.ingestEnabled);
    }

    @Override
    public boolean active() {
        return VoxyCommon.getInstance() != null && VoxyConfig.CONFIG.isRenderingEnabled();
    }

    @Override
    public void setEnabled(boolean enabled) {
        // Preserve the object held by Sodium's options page. Voxy creates the instance on login.
        VoxyConfig config = VoxyConfig.CONFIG;
        boolean refreshShaders = config.enabled != enabled || config.enableRendering != enabled;
        config.enabled = enabled;
        config.enableRendering = enabled;
        config.ingestEnabled = enabled;
        if (refreshShaders) IrisUtil.reload();
    }
}

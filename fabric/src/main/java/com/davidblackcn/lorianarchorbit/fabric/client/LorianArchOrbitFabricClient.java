package com.davidblackcn.lorianarchorbit.fabric.client;

import com.davidblackcn.lorianarchorbit.client.ClientConfigRuntime;
import com.davidblackcn.lorianarchorbit.client.connected.ConnectedTextureModelFixer;
import com.davidblackcn.lorianarchorbit.client.distance.DistanceModeRuntime;
import com.davidblackcn.lorianarchorbit.config.FirstLaunchOptions;
import com.davidblackcn.lorianarchorbit.fabric.client.compat.distance.BobbyDistance;
import com.davidblackcn.lorianarchorbit.fabric.client.compat.distance.VoxyDistance;
import com.davidblackcn.lorianarchorbit.fabric.client.compat.radial.RadialInputCompat;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.model.loading.v1.ModelLoadingPlugin;
import net.fabricmc.loader.api.FabricLoader;

public final class LorianArchOrbitFabricClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        // YOSBR has already copied missing files. Minecraft constructs Options after this hook.
        FabricLoader loader = FabricLoader.getInstance();
        if (loader.isModLoaded("yosbr")) {
            FirstLaunchOptions.initialize(loader.getGameDir(), loader.getConfigDir());
        }
        ModelLoadingPlugin.register(context -> {
            ConnectedTextureModelFixer.beginModelBake();
            context.modifyBlockModelAfterBake().register(
                    (model, modelContext) -> ConnectedTextureModelFixer.wrap(modelContext.state(), model)
            );
        });
        ClientConfigRuntime.initialize();
        DistanceModeRuntime.initialize(
                loader.isModLoaded("bobby") ? new BobbyDistance() : null,
                loader.isModLoaded("voxy") ? new VoxyDistance() : null
        );
        net.fabricmc.fabric.api.resource.v1.ResourceLoader.get(net.minecraft.server.packs.PackType.CLIENT_RESOURCES)
                .registerReloadListener(net.minecraft.resources.Identifier.fromNamespaceAndPath("lorian_arch_orbit", "local_colors"),
                        com.davidblackcn.lorianarchorbit.client.HueBlocksRuntime.reloadListener());
        if (loader.isModLoaded("radial")) {
            RadialInputCompat.initialize();
        }
    }
}

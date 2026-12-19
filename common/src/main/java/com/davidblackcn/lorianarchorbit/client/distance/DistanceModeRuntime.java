package com.davidblackcn.lorianarchorbit.client.distance;

import com.davidblackcn.lorianarchorbit.LorianArchOrbit;
import com.davidblackcn.lorianarchorbit.config.NioAtomicFileWriter;
import dev.architectury.event.events.client.ClientLifecycleEvent;
import dev.architectury.event.events.client.ClientTickEvent;
import dev.architectury.platform.Platform;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

import java.io.IOException;
import java.util.Locale;
import java.util.concurrent.TimeUnit;

/** All calls run on the client thread. Only the Fabric entrypoint supplies optional integrations. */
public final class DistanceModeRuntime {
    public interface Bobby {
        boolean enabled();
        boolean hasManager();
    }

    public interface Voxy {
        boolean available();
        DistanceMode read(boolean bobby);
        boolean active();
        void setEnabled(boolean enabled);
    }

    private enum Status {
        NOT_READY, IDLE, RECONNECT, SAVING, SAVED, NORMALIZED, RESTART, SINGLEPLAYER,
        REFRESH_REQUIRED, UNAVAILABLE, FAILED
    }

    private static final System.Logger LOGGER = System.getLogger(LorianArchOrbit.MOD_ID + ".distance");
    private static Bobby bobby;
    private static Voxy voxy;
    private static DistanceModeFiles files;
    private static DistanceMode current = DistanceMode.NORMAL;
    private static DistanceMode configuration = DistanceMode.NORMAL;
    private static DistanceMode pending;
    private static Status status = Status.NOT_READY;
    private static boolean inWorld;
    private static boolean ready;
    private static boolean normalizing;
    private static long verifyUntil;

    private DistanceModeRuntime() {}

    public static void initialize(Bobby bobbyClient, Voxy voxyClient) {
        if (bobbyClient == null && voxyClient == null) return;
        bobby = bobbyClient;
        voxy = voxyClient;
        files = new DistanceModeFiles(Platform.getConfigFolder(), new NioAtomicFileWriter(LOGGER));
        DistanceModeScreen.register();
        ClientLifecycleEvent.CLIENT_STARTED.register(client -> start());
        ClientTickEvent.CLIENT_POST.register(DistanceModeRuntime::tick);
    }

    private static void start() {
        try {
            // Voxy installs the instance factory during its own initialization.
            if (voxy != null && !voxy.available()) voxy = null;
            DistanceModeFiles.State state = files.load();
            ready = true;
            status = Status.IDLE;
            configuration = current = configured();
            DistanceMode target = state.startupTarget(current);
            if (target != null) {
                if (available(target)) {
                    normalizing = !state.initialized();
                    apply(target);
                } else {
                    files.savePending(null);
                    status = Status.UNAVAILABLE;
                }
            } else if (!state.initialized() && available(DistanceMode.NORMAL)) {
                files.savePending(null);
            }
        } catch (IOException | RuntimeException | LinkageError error) {
            ready = false;
            fail(error);
        }
    }

    public static boolean visible() {
        return files != null;
    }

    public static boolean available(DistanceMode mode) {
        return ready && switch (mode) {
            case NORMAL -> bobby != null || voxy != null;
            case BOBBY -> bobby != null;
            case VOXY -> voxy != null;
            case CUSTOM -> false;
        };
    }

    public static Component unavailableReason(DistanceMode mode) {
        if (!ready) return status();
        String name = mode == DistanceMode.BOBBY ? "Bobby" : "Voxy";
        boolean installed = Platform.isModLoaded(mode == DistanceMode.BOBBY ? "bobby" : "voxy");
        return Component.translatable("distance.lorian_arch_orbit." + (installed ? "unsupported" : "missing"), name);
    }

    public static DistanceMode current() { return current; }
    public static DistanceMode configuredMode() { return configuration; }
    public static DistanceMode pending() { return pending; }
    public static boolean busy() { return !ready || status == Status.SAVING; }
    public static boolean canCancel() { return pending != null && status != Status.RESTART && !busy(); }

    static boolean canExit(DistanceMode selected) {
        return switch (status) {
            case RECONNECT, RESTART -> selected == pending;
            case SAVED -> selected == configuration;
            default -> false;
        };
    }

    public static Component status() {
        return status == Status.IDLE ? Component.empty()
                : Component.translatable("distance.lorian_arch_orbit." + status.name().toLowerCase(Locale.ROOT));
    }

    private static DistanceMode configured() {
        boolean enabled = bobby != null && bobby.enabled();
        return voxy != null ? voxy.read(enabled) : DistanceMode.from(enabled, false, false, false);
    }

    public static void refresh() {
        if (busy()) return;
        try {
            configuration = current = configured();
            if (pending == null && (status == Status.SINGLEPLAYER || status == Status.REFRESH_REQUIRED
                    || status == Status.SAVED || inWorld && status == Status.NORMALIZED)) status = Status.IDLE;
            Minecraft client = Minecraft.getInstance();
            if (client.level != null && configuration != DistanceMode.CUSTOM) {
                boolean hasBobby = bobby != null && bobby.hasManager();
                boolean hasVoxy = voxy != null && voxy.active();
                current = DistanceMode.from(hasBobby, hasVoxy, hasVoxy, hasVoxy);
                if (current != configuration && pending == null && status != Status.FAILED) {
                    status = client.getSingleplayerServer() != null && configuration == DistanceMode.BOBBY
                            ? Status.SINGLEPLAYER : Status.REFRESH_REQUIRED;
                }
            }
        } catch (RuntimeException | LinkageError error) {
            fail(error);
        }
    }

    public static void apply(DistanceMode target) {
        if (busy() || !available(target)) return;
        try {
            if (Minecraft.getInstance().level != null) {
                // Bobby creates its manager only in the ClientChunkCache constructor. Delay both
                // file writes so that its configuration watcher cannot change a running session.
                files.savePending(target);
                pending = target;
                status = Status.RECONNECT;
                return;
            }
            files.apply(target, bobby != null, voxy != null);
        } catch (IOException | RuntimeException | LinkageError error) {
            fail(error);
            return;
        }

        pending = target;
        status = Status.SAVING;
        verifyUntil = System.nanoTime() + TimeUnit.SECONDS.toNanos(5);
        try {
            if (voxy != null) voxy.setEnabled(target == DistanceMode.VOXY);
        } catch (RuntimeException | LinkageError error) {
            requireRestart(error);
            return;
        }
        verify();
    }

    public static void cancelPending() {
        if (!canCancel()) return;
        try {
            files.savePending(null);
            pending = null;
            status = Status.IDLE;
            refresh();
        } catch (IOException | RuntimeException error) {
            fail(error);
        }
    }

    // Configurate's file watcher is asynchronous. Never block the render thread waiting for it.
    private static void verify() {
        try {
            if (configured() == pending) {
                configuration = current = pending;
                pending = null;
                status = normalizing ? Status.NORMALIZED : Status.SAVED;
                normalizing = false;
                if (inWorld) refresh();
            } else if (System.nanoTime() - verifyUntil >= 0) {
                requireRestart(new IllegalStateException("Runtime configuration did not update in time"));
            }
        } catch (RuntimeException | LinkageError error) {
            requireRestart(error);
        }
    }

    private static void tick(Minecraft client) {
        if (!ready) return;
        boolean connected = client.level != null;
        if (status == Status.SAVING) verify();
        if (connected == inWorld) return;
        inWorld = connected;
        if (!connected && canCancel()) {
            apply(pending);
        } else {
            refresh();
        }
    }

    private static void requireRestart(Throwable error) {
        LOGGER.log(System.Logger.Level.WARNING, "Saved distance settings require a restart", error);
        status = Status.RESTART;
        normalizing = false;
    }

    private static void fail(Throwable error) {
        LOGGER.log(System.Logger.Level.ERROR, "Could not apply distance settings", error);
        status = Status.FAILED;
        normalizing = false;
    }
}

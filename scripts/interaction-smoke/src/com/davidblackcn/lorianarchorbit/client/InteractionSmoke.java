package com.davidblackcn.lorianarchorbit.client;

import com.davidblackcn.lorianarchorbit.palette.PaletteGroup;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.input.MouseButtonInfo;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.GameType;

/** Opt-in real-client regression fixture; never included in release artifacts. */
public final class InteractionSmoke implements net.fabricmc.api.ClientModInitializer {
    private boolean ran;
    private int ticks;
    public void onInitializeClient() {
        net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (ran) return;
            if (++ticks > 2400) { ran = true; System.out.println("INTERACTION_SMOKE FAIL: world timeout"); client.stop(); return; }
            if (ticks == 100 && client.level == null) {
                System.out.println("INTERACTION_OPEN_WORLD from " + client.gui.screen());
                client.createWorldOpenFlows().openWorld("lorian-interaction-smoke", () -> client.stop());
                return;
            }
            if (ticks % 200 == 0) System.out.println("INTERACTION_WAIT " + client.gui.screen());
            if (client.player == null || client.level == null || client.gui.screen() != null || ticks < 120) return;
            if (!client.player.isCreative()) {
                var server = client.getSingleplayerServer();
                server.execute(() -> server.getPlayerList().getPlayers().forEach(player -> player.setGameMode(GameType.CREATIVE)));
                return;
            }
            ran = true;
            try { test(client); System.out.println("INTERACTION_SMOKE PASS"); }
            catch (Throwable ex) { System.out.println("INTERACTION_SMOKE FAIL"); ex.printStackTrace(); }
            finally { CreativeInventoryHelper.clearSession(); client.stop(); }
        });
    }
    private static void test(Minecraft c) throws Exception {
        require(c.player.isCreative(), "creative test world");
        if (net.fabricmc.loader.api.FabricLoader.getInstance().isModLoaded("radial")) {
            RadialInteractionSmoke.test(c);
        }
        var sessionConstructor = EditorSession.class.getDeclaredConstructor(net.minecraft.client.gui.screens.Screen.class);
        sessionConstructor.setAccessible(true);
        var session = sessionConstructor.newInstance((Object)null);
        var gradient = (HueGradientScreen) session.page("gradient"); c.setScreenAndShow(gradient);
        require(!gradient.candidates().isEmpty(), "building palette has candidates");
        require(HueBlocksRuntime.repository().data() != null, "local color data loaded");
        var summary = (Component) call(HueGradientScreen.class, gradient, "dataStatus", new Class<?>[]{boolean.class}, false);
        var detail = (Component) call(HueGradientScreen.class, gradient, "dataStatus", new Class<?>[]{boolean.class}, true);
        String skippedLabel = Component.translatable("hueblocks.lorian_arch_orbit.local_skipped").getString();
        require(!summary.getString().contains(skippedLabel), "summary hides skipped resources");
        require(HueBlocksRuntime.repository().skipped().isEmpty() || detail.getString().contains(skippedLabel), "detail retains skipped resources");
        var screen = session.wheel(); c.setScreenAndShow(screen);
        var bounds = (PaletteEditorLayout)call(PaletteEditorScreen.class, screen, "layout", new Class<?>[]{});
        require(!bounds.compact(), "wide editor fixture");
        click(screen, bounds.groupLeft()+6, bounds.groupTop()+6, InputConstants.MOUSE_BUTTON_LEFT);
        require(screen.selectedRef() != null, "left group selection");
        var before = (PaletteGroup)call(PaletteEditorScreen.class, screen, "selected", new Class<?>[]{});
        int count = before.members().size();
        click(screen, bounds.memberLeft()+6, bounds.memberTop()+6, InputConstants.MOUSE_BUTTON_LEFT);
        require(selected(screen).members().size()==count, "left click must not delete");
        call(PaletteEditorScreen.class, screen, "updateDragFeedback", new Class<?>[]{PaletteEditorLayout.class,int.class,int.class}, bounds,bounds.memberLeft()+6,bounds.memberTop()+24);
        screen.mouseReleased(event(screen,bounds.memberLeft()+6,bounds.memberTop()+24,InputConstants.MOUSE_BUTTON_LEFT));
        require(selected(screen).members().get(1).equals(before.members().getFirst()), "drag reorder");
        click(screen,bounds.memberLeft()+6,bounds.memberTop()+6,InputConstants.MOUSE_BUTTON_RIGHT);
        require(selected(screen).members().size()==count-1,"right click deletes exactly one member");
        click(screen,bounds.memberLeft()+6,bounds.memberTop()+6,InputConstants.MOUSE_BUTTON_MIDDLE);
        require(selected(screen).members().size()==count-1,"middle click does not delete");
        c.setScreenAndShow(null); // Discard the in-memory draft; do not save user configuration.
    }
    private static PaletteGroup selected(PaletteEditorScreen s) throws Exception { return (PaletteGroup)call(PaletteEditorScreen.class,s,"selected",new Class<?>[]{}); }
    private static void click(PaletteEditorScreen s,int x,int y,int button) throws Exception { s.mouseClicked(event(s,x,y,button),false); }
    private static MouseButtonEvent event(PaletteEditorScreen s,int x,int y,int button) throws Exception {
        var field=AdaptivePaletteScreen.class.getDeclaredField("viewport");field.setAccessible(true);
        var v=(PaletteViewport)field.get(s);
        return new MouseButtonEvent(v.guiX(x),v.guiY(y),new MouseButtonInfo(button,0));
    }
    static Object call(Class<?> type,Object owner,String name,Class<?>[] params,Object... args) throws Exception {
        var method=type.getDeclaredMethod(name,params); method.setAccessible(true); return method.invoke(owner,args);
    }
    static void require(boolean value,String label) { if (!value) throw new AssertionError(label); System.out.println("INTERACTION_CHECK " + label); }
}

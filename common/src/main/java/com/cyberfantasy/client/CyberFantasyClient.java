package com.cyberfantasy.client;

import com.cyberfantasy.network.Net;
import com.mojang.blaze3d.platform.InputConstants;
import dev.architectury.event.events.client.ClientGuiEvent;
import dev.architectury.event.events.client.ClientTickEvent;
import dev.architectury.networking.NetworkManager;
import dev.architectury.registry.client.keymappings.KeyMappingRegistry;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import org.lwjgl.glfw.GLFW;

public final class CyberFantasyClient {
    public static int chosen = -1, cdR, cdG;
    public static final int[] xp = new int[10];
    public static final int[] COLORS = {0xFF35E0FF, 0xFFFF5470, 0xFFFFC247, 0xFFB57BFF, 0xFF66E07A,
            0xFF9CE04B, 0xFFFF8A3D, 0xFF3D8BFF, 0xFFE05CC8, 0xFFC8D2E8};

    private static KeyMapping key(String name, int code) {
        KeyMapping mapping = new KeyMapping("key.cyberfantasy." + name, InputConstants.Type.KEYSYM, code, "category.cyberfantasy");
        KeyMappingRegistry.register(mapping);
        return mapping;
    }

    public static void init() {
        dev.architectury.registry.client.level.entity.EntityRendererRegistry.register(com.cyberfantasy.registry.ModBosses.GOLEM, net.minecraft.client.renderer.entity.IronGolemRenderer::new);
        dev.architectury.registry.client.level.entity.EntityRendererRegistry.register(com.cyberfantasy.registry.ModBosses.KNIGHT, net.minecraft.client.renderer.entity.WitherSkeletonRenderer::new);
        dev.architectury.registry.client.level.entity.EntityRendererRegistry.register(com.cyberfantasy.registry.ModBosses.ARCHITECT, net.minecraft.client.renderer.entity.EvokerRenderer::new);
        KeyMapping skill = key("skill", GLFW.GLFW_KEY_R);
        KeyMapping ultimate = key("ultimate", GLFW.GLFW_KEY_G);
        KeyMapping menu = key("menu", GLFW.GLFW_KEY_K);
        NetworkManager.registerReceiver(NetworkManager.Side.S2C, Net.Sync.TYPE, Net.Sync.CODEC, (s, ctx) -> ctx.queue(() -> {
            chosen = s.chosen();
            System.arraycopy(s.xp(), 0, xp, 0, Math.min(10, s.xp().length));
            cdR = s.cdR();
            cdG = s.cdG();
        }));
        ClientTickEvent.CLIENT_POST.register(mc -> {
            if (mc.player == null) return;
            if (cdR > 0 && !mc.isPaused()) cdR--;
            if (cdG > 0 && !mc.isPaused()) cdG--;
            while (skill.consumeClick()) NetworkManager.sendToServer(new Net.Action(10));
            while (ultimate.consumeClick()) NetworkManager.sendToServer(new Net.Action(11));
            while (menu.consumeClick()) mc.setScreen(new ClassScreen());
        });
        ClientGuiEvent.RENDER_HUD.register((g, delta) -> hud(g));
    }

    private static void hud(GuiGraphics g) {
        Minecraft mc = Minecraft.getInstance();
        if (chosen < 0 || mc.options.hideGui) return;
        int y = g.guiHeight() - 34;
        slot(g, mc, 8, y, "R", cdR, 200);
        slot(g, mc, 38, y, "G", cdG, 1200);
        g.drawString(mc.font, "Lv." + com.cyberfantasy.classes.ClassSystem.level(xp[chosen]), 8, y - 12, COLORS[chosen]);
    }

    private static void slot(GuiGraphics g, Minecraft mc, int x, int y, String label, int cd, int max) {
        g.fill(x, y, x + 26, y + 26, 0xC0101425);
        g.renderOutline(x, y, 26, 26, cd == 0 ? COLORS[chosen] : 0xFF555A70);
        g.fill(x + 1, y + 25 - 24 * cd / max, x + 25, y + 25, cd == 0 ? 0x30FFFFFF : 0x60FF4060);
        g.drawCenteredString(mc.font, cd == 0 ? label : String.valueOf((cd + 19) / 20), x + 13, y + 9, 0xFFFFFF);
    }
}

package com.cyberfantasy.client;

import com.cyberfantasy.classes.ClassSystem;
import com.cyberfantasy.network.Net;
import dev.architectury.networking.NetworkManager;
import net.minecraft.Util;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.ArrayList;
import java.util.List;

public class ClassScreen extends Screen {
    private static final int W = 76, H = 72, GAP = 6;
    private static final String[] IDS = {"sword", "axe", "shovel", "pickaxe", "hoe", "bow", "crossbow", "trident", "mace", "shield"};
    private static final Item[] ICONS = {Items.DIAMOND_SWORD, Items.DIAMOND_AXE, Items.DIAMOND_SHOVEL, Items.DIAMOND_PICKAXE,
            Items.DIAMOND_HOE, Items.BOW, Items.CROSSBOW, Items.TRIDENT, Items.MACE, Items.SHIELD};
    private final long opened = Util.getMillis();
    private final float[] lift = new float[10];

    public ClassScreen() {
        super(Component.translatable("screen.cyberfantasy.title"));
    }

    private int left(int i) {
        return width / 2 - (W * 5 + GAP * 4) / 2 + i % 5 * (W + GAP);
    }

    private int top(int i) {
        return height / 2 - H - GAP / 2 + i / 5 * (H + GAP);
    }

    private boolean over(int i, double mx, double my) {
        return mx >= left(i) && mx < left(i) + W && my >= top(i) && my < top(i) + H;
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partial) {
        long time = Util.getMillis() - opened;
        g.fillGradient(0, 0, width, height, 0xE0080A18, 0xE0180A2A);
        for (int i = 0; i < 50; i++) {
            int x = (i * 97) % width;
            int y = height - (int) ((time / (20 + i % 5 * 8) + i * 53L) % height);
            g.fill(x, y, x + 1, y + 1 + i % 3, 0x8035E0FF);
        }
        g.drawCenteredString(font, title, width / 2, top(0) - 20, 0xFFFFFF);
        int hovered = -1;
        for (int i = 0; i < 10; i++) {
            float t = Math.min(1f, Math.max(0f, (time - i * 45) / 300f));
            float ease = 1 - (1 - t) * (1 - t) * (1 - t);
            boolean hover = over(i, mouseX, mouseY);
            if (hover) hovered = i;
            lift[i] += ((hover ? 4 : 0) - lift[i]) * 0.2f;
            int x = left(i);
            int y = top(i) + (int) ((1 - ease) * height / 2 - lift[i]);
            int color = CyberFantasyClient.COLORS[i];
            boolean selected = CyberFantasyClient.chosen == i;
            g.fillGradient(x, y, x + W, y + H, 0xF0161A30, 0xF00B0D18);
            g.fillGradient(x, y, x + W, y + 34, (color & 0xFFFFFF) | 0x55000000, color & 0xFFFFFF);
            g.renderOutline(x, y, W, H, selected || hover ? color : (color & 0xFFFFFF) | 0x60000000);
            if (selected) {
                int pulse = 90 + (int) (80 * (1 + Math.sin(time / 250.0)));
                g.renderOutline(x - 2, y - 2, W + 4, H + 4, (color & 0xFFFFFF) | (pulse << 24));
            }
            g.pose().pushPose();
            g.pose().translate(x + W / 2f, y + 19 + (float) Math.sin(time / 300.0 + i) * 2, 0);
            g.pose().scale(1.7f, 1.7f, 1);
            g.renderItem(new ItemStack(ICONS[i]), -8, -8);
            g.pose().popPose();
            g.drawCenteredString(font, Component.translatable("class.cyberfantasy." + IDS[i]), x + W / 2, y + 39, color);
            int lv = ClassSystem.level(CyberFantasyClient.xp[i]);
            g.drawCenteredString(font, "Lv." + lv, x + W / 2, y + 52, 0xFFFFFF);
            g.fill(x + 7, y + H - 7, x + W - 7, y + H - 4, 0xFF2A2F48);
            g.fill(x + 7, y + H - 7, x + 7 + (int) ((W - 14) * lv / 50f * ease), y + H - 4, color);
        }
        g.drawCenteredString(font, Component.translatable("screen.cyberfantasy.hint"), width / 2, top(5) + H + 8, 0x8A90B0);
        if (hovered >= 0) {
            List<Component> lines = new ArrayList<>();
            lines.add(Component.translatable("class.cyberfantasy." + IDS[hovered]));
            for (int k = 1; k <= 5; k++) {
                lines.add(Component.literal("T" + k + "  ").append(Component.translatable("skill.cyberfantasy." + IDS[hovered] + "." + k)));
            }
            g.renderComponentTooltip(font, lines, mouseX, mouseY);
        }
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        for (int i = 0; i < 10; i++) {
            if (button == 0 && over(i, mx, my)) {
                NetworkManager.sendToServer(new Net.Action(i));
                return true;
            }
        }
        return super.mouseClicked(mx, my, button);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}

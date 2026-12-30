package com.cyberfantasy.client;

import com.cyberfantasy.classes.ClassSystem;
import com.cyberfantasy.network.Net;
import dev.architectury.networking.NetworkManager;
import net.minecraft.Util;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public class ClassScreen extends Screen {
    private static final int W = 96, H = 160, GAP = 10;
    private static final String[] IDS = {"sword", "axe", "shovel"};
    private final long opened = Util.getMillis();
    private final float[] lift = new float[3];

    public ClassScreen() {
        super(Component.translatable("screen.cyberfantasy.title"));
    }

    private int left(int i) {
        return width / 2 - (W * 3 + GAP * 2) / 2 + i * (W + GAP);
    }

    private int top() {
        return height / 2 - H / 2 + 8;
    }

    private boolean over(int i, double mx, double my) {
        return mx >= left(i) && mx < left(i) + W && my >= top() && my < top() + H;
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partial) {
        long time = Util.getMillis() - opened;
        g.fillGradient(0, 0, width, height, 0xE0080A18, 0xE0180A2A);
        for (int i = 0; i < 40; i++) {
            int x = (i * 97) % width;
            int y = height - (int) ((time / (20 + i % 5 * 8) + i * 53L) % height);
            g.fill(x, y, x + 1, y + 1 + i % 3, 0x8035E0FF);
        }
        g.drawCenteredString(font, title, width / 2, top() - 26, 0xFFFFFF);
        Item3[] icons = Item3.values();
        for (int i = 0; i < 3; i++) {
            float t = Math.min(1f, Math.max(0f, (time - i * 90) / 350f));
            float ease = 1 - (1 - t) * (1 - t) * (1 - t);
            boolean hover = over(i, mouseX, mouseY);
            lift[i] += ((hover ? 7 : 0) - lift[i]) * 0.2f;
            int x = left(i);
            int y = top() + (int) ((1 - ease) * height / 2 - lift[i]);
            int color = CyberFantasyClient.COLORS[i];
            boolean selected = CyberFantasyClient.chosen == i;
            int pulse = 90 + (int) (80 * (1 + Math.sin(time / 250.0 + i)));
            g.fillGradient(x, y, x + W, y + H, 0xF0161A30, 0xF00B0D18);
            g.fillGradient(x, y, x + W, y + 50, (color & 0xFFFFFF) | 0x55000000, color & 0xFFFFFF);
            g.renderOutline(x, y, W, H, selected || hover ? color : (color & 0xFFFFFF) | 0x60000000);
            if (selected) g.renderOutline(x - 2, y - 2, W + 4, H + 4, (color & 0xFFFFFF) | (pulse << 24));
            g.pose().pushPose();
            g.pose().translate(x + W / 2f, y + 28 + (float) Math.sin(time / 300.0 + i * 2) * 3, 0);
            g.pose().scale(2.2f, 2.2f, 1);
            g.renderItem(icons[i].stack(), -8, -8);
            g.pose().popPose();
            g.drawCenteredString(font, Component.translatable("class.cyberfantasy." + IDS[i]), x + W / 2, y + 54, color);
            for (int k = 1; k <= 5; k++) {
                g.drawString(font, Component.translatable("skill.cyberfantasy." + IDS[i] + "." + k), x + 7, y + 58 + k * 12, 0xC8CCE0);
            }
            int lv = ClassSystem.level(CyberFantasyClient.xp[i]);
            g.drawString(font, "Lv." + lv, x + 7, y + H - 24, 0xFFFFFF);
            g.fill(x + 7, y + H - 12, x + W - 7, y + H - 8, 0xFF2A2F48);
            g.fill(x + 7, y + H - 12, x + 7 + (int) ((W - 14) * lv / 50f * ease), y + H - 8, color);
        }
        g.drawCenteredString(font, Component.translatable("screen.cyberfantasy.hint"), width / 2, top() + H + 10, 0x8A90B0);
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        for (int i = 0; i < 3; i++) {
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

    private enum Item3 {
        SWORD, AXE, SHOVEL;
        ItemStack stack() {
            return new ItemStack(this == SWORD ? Items.DIAMOND_SWORD : this == AXE ? Items.DIAMOND_AXE : Items.DIAMOND_SHOVEL);
        }
    }
}

package com.cyberfantasy;

import com.cyberfantasy.registry.ModContent;

public final class CyberFantasy {
    public static final String MOD_ID = "cyberfantasy";

    public static void init() {
        ModContent.register();
        com.cyberfantasy.registry.ModBosses.register();
        com.cyberfantasy.network.Net.init();
        com.cyberfantasy.classes.ClassSystem.init();
    }
}

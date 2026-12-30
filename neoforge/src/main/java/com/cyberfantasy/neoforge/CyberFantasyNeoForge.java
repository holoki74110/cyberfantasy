package com.cyberfantasy.neoforge;

import com.cyberfantasy.CyberFantasy;
import net.neoforged.fml.common.Mod;

@Mod(CyberFantasy.MOD_ID)
public final class CyberFantasyNeoForge {
    public CyberFantasyNeoForge() {
        CyberFantasy.init();
        if (net.neoforged.fml.loading.FMLEnvironment.dist.isClient()) {
            com.cyberfantasy.client.CyberFantasyClient.init();
        }
    }
}

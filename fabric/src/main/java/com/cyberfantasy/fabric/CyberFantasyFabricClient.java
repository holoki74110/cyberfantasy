package com.cyberfantasy.fabric;

import com.cyberfantasy.client.CyberFantasyClient;
import net.fabricmc.api.ClientModInitializer;

public final class CyberFantasyFabricClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        CyberFantasyClient.init();
    }
}

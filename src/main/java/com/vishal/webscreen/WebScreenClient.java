package com.vishal.webscreen;

import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.block.entity.BlockEntityRendererFactories;

public class WebScreenClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        BlockEntityRendererFactories.register(WebScreenMod.WEB_SCREEN_ENTITY, WebScreenRenderer::new);

        ClientHooks.OPEN_CONFIG_HANDLER = entity -> {
            MinecraftClient client = MinecraftClient.getInstance();
            client.execute(() -> client.setScreen(new WebScreenConfigScreen(entity)));
        };

        ClientHooks.CLICK_HANDLER = WebBridgeClient::sendClick;

        WebBridgeClient.start();
    }
}

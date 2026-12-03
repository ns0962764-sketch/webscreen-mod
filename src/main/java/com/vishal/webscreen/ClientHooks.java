package com.vishal.webscreen;

import java.util.function.BiConsumer;
import java.util.function.Consumer;

public class ClientHooks {
    public static Consumer<WebScreenBlockEntity> OPEN_CONFIG_HANDLER = entity -> {};
    public static BiConsumer<Float, Float> CLICK_HANDLER = (x, y) -> {};

    public static void openConfigScreen(WebScreenBlockEntity entity) {
        OPEN_CONFIG_HANDLER.accept(entity);
    }

    public static void sendClick(float x, float y) {
        CLICK_HANDLER.accept(x, y);
    }
}

package com.vishal.webscreen;

import java.util.function.Consumer;

public class ClientHooks {
    public interface ClickHandler {
        void onClick(String screenId, float u, float v);
    }

    public static Consumer<WebScreenBlockEntity> OPEN_CONFIG_HANDLER = entity -> {};
    public static ClickHandler CLICK_HANDLER = (id, x, y) -> {};

    public static void openConfigScreen(WebScreenBlockEntity entity) {
        OPEN_CONFIG_HANDLER.accept(entity);
    }

    public static void sendClick(String screenId, float x, float y) {
        CLICK_HANDLER.onClick(screenId, x, y);
    }
}

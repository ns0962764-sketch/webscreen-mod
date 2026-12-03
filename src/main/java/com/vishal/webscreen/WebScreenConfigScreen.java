package com.vishal.webscreen;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;

public class WebScreenConfigScreen extends Screen {
    private final WebScreenBlockEntity entity;
    private TextFieldWidget urlField;
    private TextFieldWidget textField;

    public WebScreenConfigScreen(WebScreenBlockEntity entity) {
        super(Text.literal("WebScreen Mobile Controls"));
        this.entity = entity;
    }

    @Override
    protected void init() {
        int cx = this.width / 2;
        int y = 40;

        urlField = new TextFieldWidget(this.textRenderer, cx - 150, y, 230, 20, Text.literal("URL"));
        urlField.setMaxLength(512);
        urlField.setText(entity.getUrl());
        this.addDrawableChild(urlField);

        this.addDrawableChild(ButtonWidget.builder(Text.literal("Open"), btn -> {
            String u = urlField.getText();
            entity.setUrl(u);
            WebBridgeClient.loadUrl(u);
        }).dimensions(cx + 85, y, 65, 20).build());

        y += 28;
        this.addDrawableChild(ButtonWidget.builder(Text.literal("Back"), b -> WebBridgeClient.back())
                .dimensions(cx - 150, y, 56, 20).build());
        this.addDrawableChild(ButtonWidget.builder(Text.literal("Fwd"), b -> WebBridgeClient.forward())
                .dimensions(cx - 90, y, 56, 20).build());
        this.addDrawableChild(ButtonWidget.builder(Text.literal("Reload"), b -> WebBridgeClient.reload())
                .dimensions(cx - 30, y, 60, 20).build());
        this.addDrawableChild(ButtonWidget.builder(Text.literal("Scroll Up"), b -> WebBridgeClient.scroll(-300))
                .dimensions(cx + 34, y, 56, 20).build());
        this.addDrawableChild(ButtonWidget.builder(Text.literal("Scroll Dn"), b -> WebBridgeClient.scroll(300))
                .dimensions(cx + 94, y, 56, 20).build());

        y += 32;
        textField = new TextFieldWidget(this.textRenderer, cx - 150, y, 230, 20, Text.literal("Type text"));
        textField.setMaxLength(256);
        textField.setPlaceholder(Text.literal("Type into focused webpage input..."));
        this.addDrawableChild(textField);

        this.addDrawableChild(ButtonWidget.builder(Text.literal("Send"), btn -> {
            WebBridgeClient.sendText(textField.getText());
            textField.setText("");
        }).dimensions(cx + 85, y, 65, 20).build());

        y += 32;
        this.addDrawableChild(ButtonWidget.builder(Text.literal("1x1"), b -> entity.setScreenSize(1f, 1f))
                .dimensions(cx - 150, y, 70, 20).build());
        this.addDrawableChild(ButtonWidget.builder(Text.literal("3x2 (TV)"), b -> entity.setScreenSize(3f, 2f))
                .dimensions(cx - 75, y, 72, 20).build());
        this.addDrawableChild(ButtonWidget.builder(Text.literal("5x3 (Cinema)"), b -> entity.setScreenSize(5f, 3f))
                .dimensions(cx + 2, y, 78, 20).build());
        this.addDrawableChild(ButtonWidget.builder(Text.literal("Close"), b -> this.close())
                .dimensions(cx + 85, y, 65, 20).build());
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        String status = WebBridgeClient.isConnected()
                ? "Bridge: CONNECTED (127.0.0.1:8765)"
                : "Bridge: NOT RUNNING - Start WebView Bridge App first!";
        int color = WebBridgeClient.isConnected() ? 0x55FF55 : 0xFF5555;
        context.drawCenteredTextWithShadow(this.textRenderer, this.title, this.width / 2, 14, 0xFFFFFF);
        context.drawCenteredTextWithShadow(this.textRenderer, Text.literal(status), this.width / 2, 26, color);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}

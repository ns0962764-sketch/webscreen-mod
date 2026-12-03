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
    private TextFieldWidget widthField;
    private TextFieldWidget heightField;

    public WebScreenConfigScreen(WebScreenBlockEntity entity) {
        super(Text.literal("WebScreen Controls"));
        this.entity = entity;
    }

    private void applyCustomSize() {
        try {
            float w = Float.parseFloat(widthField.getText().trim());
            float h = Float.parseFloat(heightField.getText().trim());
            entity.setScreenSize(w, h);
            widthField.setText(String.valueOf((int) entity.getScreenWidth()));
            heightField.setText(String.valueOf((int) entity.getScreenHeight()));
            WebBridgeClient.syncAspectRatio(entity.getScreenWidth(), entity.getScreenHeight());
        } catch (NumberFormatException ignored) {
        }
    }

    @Override
    protected void init() {
        int cx = this.width / 2;
        int y = 36;

        // Row 1: URL + Open
        urlField = new TextFieldWidget(this.textRenderer, cx - 150, y, 230, 20, Text.literal("URL"));
        urlField.setMaxLength(512);
        urlField.setText(entity.getUrl());
        this.addDrawableChild(urlField);

        this.addDrawableChild(ButtonWidget.builder(Text.literal("Open"), btn -> {
            String u = urlField.getText();
            entity.setUrl(u);
            WebBridgeClient.loadUrl(u);
        }).dimensions(cx + 85, y, 65, 20).build());

        // Row 2: Browser controls
        y += 26;
        this.addDrawableChild(ButtonWidget.builder(Text.literal("Back"), b -> WebBridgeClient.back())
                .dimensions(cx - 150, y, 56, 20).build());
        this.addDrawableChild(ButtonWidget.builder(Text.literal("Fwd"), b -> WebBridgeClient.forward())
                .dimensions(cx - 90, y, 56, 20).build());
        this.addDrawableChild(ButtonWidget.builder(Text.literal("Reload"), b -> WebBridgeClient.reload())
                .dimensions(cx - 30, y, 60, 20).build());
        this.addDrawableChild(ButtonWidget.builder(Text.literal("Up"), b -> WebBridgeClient.scroll(-350))
                .dimensions(cx + 34, y, 56, 20).build());
        this.addDrawableChild(ButtonWidget.builder(Text.literal("Down"), b -> WebBridgeClient.scroll(350))
                .dimensions(cx + 94, y, 56, 20).build());

        // Row 3: Type text
        y += 26;
        textField = new TextFieldWidget(this.textRenderer, cx - 150, y, 230, 20, Text.literal("Type text"));
        textField.setMaxLength(256);
        textField.setPlaceholder(Text.literal("Type into focused webpage input..."));
        this.addDrawableChild(textField);

        this.addDrawableChild(ButtonWidget.builder(Text.literal("Send"), btn -> {
            WebBridgeClient.sendText(textField.getText());
            textField.setText("");
        }).dimensions(cx + 85, y, 65, 20).build());

        // Row 4: Custom Width & Height (Chodai x Uchai) + Auto-Fit
        y += 30;
        widthField = new TextFieldWidget(this.textRenderer, cx - 100, y, 42, 20, Text.literal("W"));
        widthField.setText(String.valueOf((int) entity.getScreenWidth()));
        this.addDrawableChild(widthField);

        heightField = new TextFieldWidget(this.textRenderer, cx - 18, y, 42, 20, Text.literal("H"));
        heightField.setText(String.valueOf((int) entity.getScreenHeight()));
        this.addDrawableChild(heightField);

        this.addDrawableChild(ButtonWidget.builder(Text.literal("Apply Size"), b -> applyCustomSize())
                .dimensions(cx + 32, y, 118, 20).build());

        // Row 5: Quick Presets + Close
        y += 26;
        this.addDrawableChild(ButtonWidget.builder(Text.literal("Shorts 2x4"), b -> {
            widthField.setText("2"); heightField.setText("4"); applyCustomSize();
        }).dimensions(cx - 150, y, 74, 20).build());
        this.addDrawableChild(ButtonWidget.builder(Text.literal("TV 4x2"), b -> {
            widthField.setText("4"); heightField.setText("2"); applyCustomSize();
        }).dimensions(cx - 72, y, 68, 20).build());
        this.addDrawableChild(ButtonWidget.builder(Text.literal("Cinema 6x3"), b -> {
            widthField.setText("6"); heightField.setText("3"); applyCustomSize();
        }).dimensions(cx, y, 80, 20).build());
        this.addDrawableChild(ButtonWidget.builder(Text.literal("Close"), b -> this.close())
                .dimensions(cx + 85, y, 65, 20).build());
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        int cx = this.width / 2;
        String status = WebBridgeClient.isConnected()
                ? "Bridge: CONNECTED (127.0.0.1:8765)"
                : "Bridge: NOT RUNNING - Start MC WebView Bridge!";
        int color = WebBridgeClient.isConnected() ? 0x55FF55 : 0xFF5555;
        context.drawCenteredTextWithShadow(this.textRenderer, this.title, cx, 10, 0xFFFFFF);
        context.drawCenteredTextWithShadow(this.textRenderer, Text.literal(status), cx, 22, color);

        // Labels for Width & Height boxes
        int sizeY = 36 + 26 + 26 + 30 + 6;
        context.drawTextWithShadow(this.textRenderer, Text.literal("W (1-16):"), cx - 150, sizeY, 0xDDDDDD);
        context.drawTextWithShadow(this.textRenderer, Text.literal("H (1-10):"), cx - 54, sizeY, 0xDDDDDD);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}

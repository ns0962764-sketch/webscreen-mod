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
    private ButtonWidget loopBtn;
    private ButtonWidget fsBtn;

    public WebScreenConfigScreen(WebScreenBlockEntity entity) {
        super(Text.literal("WebScreen Cinema Controls"));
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
        int y = 34;

        // Row 1: URL + Open
        urlField = new TextFieldWidget(this.textRenderer, cx - 155, y, 240, 20, Text.literal("URL"));
        urlField.setMaxLength(512);
        urlField.setText(entity.getUrl());
        this.addDrawableChild(urlField);

        this.addDrawableChild(ButtonWidget.builder(Text.literal("Open"), btn -> {
            String u = urlField.getText();
            entity.setUrl(u);
            WebBridgeClient.loadUrl(u);
        }).dimensions(cx + 90, y, 65, 20).build());

        // Row 2: Loop + Fullscreen Video + Browser nav
        y += 25;
        loopBtn = ButtonWidget.builder(
                Text.literal(WebBridgeClient.loopEnabled ? "Loop: ON" : "Loop: OFF"),
                b -> {
                    boolean next = !WebBridgeClient.loopEnabled;
                    WebBridgeClient.setLoop(next);
                    b.setMessage(Text.literal(next ? "Loop: ON" : "Loop: OFF"));
                }
        ).dimensions(cx - 155, y, 72, 20).build();
        this.addDrawableChild(loopBtn);

        fsBtn = ButtonWidget.builder(
                Text.literal(WebBridgeClient.fullscreenVideo ? "FullVid: ON" : "FullVid: OFF"),
                b -> {
                    boolean next = !WebBridgeClient.fullscreenVideo;
                    WebBridgeClient.setFullscreenVideo(next);
                    b.setMessage(Text.literal(next ? "FullVid: ON" : "FullVid: OFF"));
                }
        ).dimensions(cx - 80, y, 86, 20).build();
        this.addDrawableChild(fsBtn);

        this.addDrawableChild(ButtonWidget.builder(Text.literal("Back"), b -> WebBridgeClient.back())
                .dimensions(cx + 10, y, 44, 20).build());
        this.addDrawableChild(ButtonWidget.builder(Text.literal("Reload"), b -> WebBridgeClient.reload())
                .dimensions(cx + 58, y, 48, 20).build());
        this.addDrawableChild(ButtonWidget.builder(Text.literal("Dn"), b -> WebBridgeClient.scroll(350))
                .dimensions(cx + 110, y, 45, 20).build());

        // Row 3: Type text
        y += 25;
        textField = new TextFieldWidget(this.textRenderer, cx - 155, y, 240, 20, Text.literal("Type text"));
        textField.setMaxLength(256);
        textField.setPlaceholder(Text.literal("Type text into focused input..."));
        this.addDrawableChild(textField);

        this.addDrawableChild(ButtonWidget.builder(Text.literal("Send"), btn -> {
            WebBridgeClient.sendText(textField.getText());
            textField.setText("");
        }).dimensions(cx + 90, y, 65, 20).build());

        // Row 4: Custom Width & Height (clean spacing, no overlap!)
        y += 28;
        widthField = new TextFieldWidget(this.textRenderer, cx - 125, y, 46, 20, Text.literal("W"));
        widthField.setText(String.valueOf((int) entity.getScreenWidth()));
        this.addDrawableChild(widthField);

        heightField = new TextFieldWidget(this.textRenderer, cx - 45, y, 46, 20, Text.literal("H"));
        heightField.setText(String.valueOf((int) entity.getScreenHeight()));
        this.addDrawableChild(heightField);

        this.addDrawableChild(ButtonWidget.builder(Text.literal("Apply Size"), b -> applyCustomSize())
                .dimensions(cx + 10, y, 145, 20).build());

        // Row 5: Quick Presets + Close
        y += 25;
        this.addDrawableChild(ButtonWidget.builder(Text.literal("Shorts 2x4"), b -> {
            widthField.setText("2"); heightField.setText("4"); applyCustomSize();
        }).dimensions(cx - 155, y, 76, 20).build());
        this.addDrawableChild(ButtonWidget.builder(Text.literal("TV 4x2"), b -> {
            widthField.setText("4"); heightField.setText("2"); applyCustomSize();
        }).dimensions(cx - 75, y, 70, 20).build());
        this.addDrawableChild(ButtonWidget.builder(Text.literal("Cinema 6x3"), b -> {
            widthField.setText("6"); heightField.setText("3"); applyCustomSize();
        }).dimensions(cx - 1, y, 86, 20).build());
        this.addDrawableChild(ButtonWidget.builder(Text.literal("Close"), b -> this.close())
                .dimensions(cx + 90, y, 65, 20).build());
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        int cx = this.width / 2;
        String status = WebBridgeClient.isConnected()
                ? "Bridge: CONNECTED (127.0.0.1:8765)"
                : "Bridge: NOT RUNNING - Start MC WebView Bridge!";
        int color = WebBridgeClient.isConnected() ? 0x55FF55 : 0xFF5555;
        context.drawCenteredTextWithShadow(this.textRenderer, this.title, cx, 8, 0xFFFFFF);
        context.drawCenteredTextWithShadow(this.textRenderer, Text.literal(status), cx, 20, color);

        int sizeY = 34 + 25 + 25 + 28 + 6;
        context.drawTextWithShadow(this.textRenderer, Text.literal("W:"), cx - 145, sizeY, 0xDDDDDD);
        context.drawTextWithShadow(this.textRenderer, Text.literal("H:"), cx - 65, sizeY, 0xDDDDDD);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}

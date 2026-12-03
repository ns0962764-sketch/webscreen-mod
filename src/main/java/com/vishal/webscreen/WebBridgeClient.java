package com.vishal.webscreen;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.util.Identifier;

import java.io.ByteArrayInputStream;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

public class WebBridgeClient {
    public static final String BRIDGE_BASE = "http://127.0.0.1:8765";
    public static final Identifier DYNAMIC_TEX_ID = Identifier.of(WebScreenMod.MOD_ID, "dynamic_webscreen");

    private static final HttpClient HTTP = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(2))
            .build();

    private static final ScheduledExecutorService EXECUTOR = Executors.newSingleThreadScheduledExecutor(r -> {
        Thread t = new Thread(r, "WebScreen-FrameFetcher");
        t.setDaemon(true);
        return t;
    });

    private static NativeImageBackedTexture dynamicTexture;
    private static boolean textureRegistered = false;
    private static final AtomicBoolean fetching = new AtomicBoolean(false);
    private static volatile boolean connected = false;
    private static volatile long lastRenderTime = 0L;

    public static volatile boolean loopEnabled = true;
    public static volatile boolean fullscreenVideo = true;

    public static void start() {
        EXECUTOR.scheduleAtFixedRate(WebBridgeClient::pollFrame, 300, 60, TimeUnit.MILLISECONDS);
    }

    public static void markScreenVisible() {
        lastRenderTime = System.currentTimeMillis();
    }

    public static boolean isConnected() {
        return connected;
    }

    public static Identifier getTextureId() {
        return textureRegistered ? DYNAMIC_TEX_ID : Identifier.of(WebScreenMod.MOD_ID, "textures/block/web_screen_front.png");
    }

    private static void pollFrame() {
        if (System.currentTimeMillis() - lastRenderTime > 3000L) {
            return;
        }
        if (!fetching.compareAndSet(false, true)) {
            return;
        }
        try {
            HttpRequest req = HttpRequest.newBuilder()
                    .uri(URI.create(BRIDGE_BASE + "/frame"))
                    .timeout(Duration.ofSeconds(2))
                    .GET()
                    .build();
            HttpResponse<byte[]> resp = HTTP.send(req, HttpResponse.BodyHandlers.ofByteArray());
            if (resp.statusCode() == 200 && resp.body() != null && resp.body().length > 64) {
                connected = true;
                byte[] pngBytes = resp.body();
                NativeImage image = NativeImage.read(new ByteArrayInputStream(pngBytes));
                MinecraftClient client = MinecraftClient.getInstance();
                client.execute(() -> {
                    try {
                        if (dynamicTexture == null
                                || dynamicTexture.getImage() == null
                                || dynamicTexture.getImage().getWidth() != image.getWidth()
                                || dynamicTexture.getImage().getHeight() != image.getHeight()) {
                            if (dynamicTexture != null) {
                                dynamicTexture.close();
                            }
                            dynamicTexture = new NativeImageBackedTexture(image);
                            client.getTextureManager().registerTexture(DYNAMIC_TEX_ID, dynamicTexture);
                            textureRegistered = true;
                        } else {
                            dynamicTexture.setImage(image);
                            dynamicTexture.upload();
                        }
                    } catch (Exception e) {
                        image.close();
                    }
                });
            } else {
                connected = false;
            }
        } catch (Exception e) {
            connected = false;
        } finally {
            fetching.set(false);
        }
    }

    public static void sendCommandAsync(String pathAndQuery) {
        EXECUTOR.execute(() -> {
            try {
                HttpRequest req = HttpRequest.newBuilder()
                        .uri(URI.create(BRIDGE_BASE + pathAndQuery))
                        .timeout(Duration.ofSeconds(2))
                        .GET()
                        .build();
                HTTP.send(req, HttpResponse.BodyHandlers.discarding());
            } catch (Exception ignored) {
            }
        });
    }

    public static void loadUrl(String url) {
        String clean = url.trim();
        if (!clean.startsWith("http://") && !clean.startsWith("https://")) {
            clean = "https://" + clean;
        }
        String enc = URLEncoder.encode(clean, StandardCharsets.UTF_8);
        sendCommandAsync("/url?target=" + enc + "&fs=" + (fullscreenVideo ? "1" : "0") + "&loop=" + (loopEnabled ? "1" : "0"));
    }

    public static void setLoop(boolean on) {
        loopEnabled = on;
        sendCommandAsync("/loop?on=" + (on ? "1" : "0"));
    }

    public static void setFullscreenVideo(boolean on) {
        fullscreenVideo = on;
        sendCommandAsync("/fullscreen?on=" + (on ? "1" : "0"));
    }

    public static void sendClick(float u, float v) {
        float cx = Math.max(0f, Math.min(1f, u));
        float cy = Math.max(0f, Math.min(1f, v));
        sendCommandAsync("/click?x=" + cx + "&y=" + cy);
    }

    public static void scroll(int dy) { sendCommandAsync("/scroll?dy=" + dy); }
    public static void sendText(String text) { sendCommandAsync("/type?text=" + URLEncoder.encode(text, StandardCharsets.UTF_8)); }
    public static void syncAspectRatio(float blockW, float blockH) { sendCommandAsync("/resize?bw=" + blockW + "&bh=" + blockH); }
    public static void back() { sendCommandAsync("/back"); }
    public static void forward() { sendCommandAsync("/forward"); }
    public static void reload() { sendCommandAsync("/reload"); }
    public static void setVolume(float lvl) { sendCommandAsync("/volume?level=" + Math.max(0f, Math.min(1f, lvl))); }
}

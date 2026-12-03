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
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

public class WebBridgeClient {
    public static final String BRIDGE_BASE = "http://127.0.0.1:8765";
    private static final Identifier DEFAULT_TEX = Identifier.of(WebScreenMod.MOD_ID, "textures/block/web_screen_front.png");

    private static final HttpClient HTTP = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(2))
            .build();

    private static final ScheduledExecutorService EXECUTOR = Executors.newScheduledThreadPool(2, r -> {
        Thread t = new Thread(r, "WebScreen-Fetcher");
        t.setDaemon(true);
        return t;
    });

    private static class ScreenSlot {
        final String id;
        final Identifier texId;
        final AtomicBoolean fetching = new AtomicBoolean(false);
        volatile long lastRenderTime = 0L;
        volatile boolean registered = false;
        volatile boolean loopEnabled = true;
        volatile boolean fullscreenVideo = true;
        NativeImageBackedTexture texture;

        ScreenSlot(String id) {
            this.id = id;
            String safe = id.replace("-", "m").replaceAll("[^a-z0-9_]", "_");
            this.texId = Identifier.of(WebScreenMod.MOD_ID, "dyn_" + safe);
        }
    }

    private static final Map<String, ScreenSlot> SLOTS = new ConcurrentHashMap<>();
    private static volatile boolean connected = false;

    public static void start() {
        // 33ms interval = ~30 FPS polling!
        EXECUTOR.scheduleAtFixedRate(WebBridgeClient::pollAllVisible, 250, 33, TimeUnit.MILLISECONDS);
    }

    private static ScreenSlot slot(String id) {
        return SLOTS.computeIfAbsent(id, ScreenSlot::new);
    }

    public static void markScreenVisible(String id) {
        slot(id).lastRenderTime = System.currentTimeMillis();
    }

    public static boolean isConnected() { return connected; }
    public static boolean isLoopEnabled(String id) { return slot(id).loopEnabled; }
    public static boolean isFullscreenVideo(String id) { return slot(id).fullscreenVideo; }

    public static Identifier getTextureId(String id) {
        ScreenSlot s = slot(id);
        return s.registered ? s.texId : DEFAULT_TEX;
    }

    private static void pollAllVisible() {
        long now = System.currentTimeMillis();
        for (ScreenSlot s : SLOTS.values()) {
            if (now - s.lastRenderTime > 3000L) continue;
            if (!s.fetching.compareAndSet(false, true)) continue;
            EXECUTOR.execute(() -> fetchOne(s));
        }
    }

    private static void fetchOne(ScreenSlot s) {
        try {
            String encId = URLEncoder.encode(s.id, StandardCharsets.UTF_8);
            HttpRequest req = HttpRequest.newBuilder()
                    .uri(URI.create(BRIDGE_BASE + "/frame?id=" + encId))
                    .timeout(Duration.ofSeconds(2))
                    .GET()
                    .build();
            HttpResponse<byte[]> resp = HTTP.send(req, HttpResponse.BodyHandlers.ofByteArray());
            if (resp.statusCode() == 200 && resp.body() != null && resp.body().length > 64) {
                connected = true;
                NativeImage image = NativeImage.read(new ByteArrayInputStream(resp.body()));
                MinecraftClient client = MinecraftClient.getInstance();
                client.execute(() -> {
                    try {
                        if (s.texture == null
                                || s.texture.getImage() == null
                                || s.texture.getImage().getWidth() != image.getWidth()
                                || s.texture.getImage().getHeight() != image.getHeight()) {
                            if (s.texture != null) s.texture.close();
                            s.texture = new NativeImageBackedTexture(image);
                            client.getTextureManager().registerTexture(s.texId, s.texture);
                            s.registered = true;
                        } else {
                            s.texture.setImage(image);
                            s.texture.upload();
                        }
                    } catch (Exception e) {
                        image.close();
                    }
                });
            }
        } catch (Exception e) {
            connected = false;
        } finally {
            s.fetching.set(false);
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

    private static String enc(String s) { return URLEncoder.encode(s, StandardCharsets.UTF_8); }

    public static void loadUrl(String id, String url) {
        ScreenSlot s = slot(id);
        String clean = url.trim();
        if (!clean.startsWith("http://") && !clean.startsWith("https://")) clean = "https://" + clean;
        sendCommandAsync("/url?id=" + enc(id) + "&target=" + enc(clean)
                + "&fs=" + (s.fullscreenVideo ? "1" : "0") + "&loop=" + (s.loopEnabled ? "1" : "0"));
    }

    public static void setLoop(String id, boolean on) {
        slot(id).loopEnabled = on;
        sendCommandAsync("/loop?id=" + enc(id) + "&on=" + (on ? "1" : "0"));
    }

    public static void setFullscreenVideo(String id, boolean on) {
        slot(id).fullscreenVideo = on;
        sendCommandAsync("/fullscreen?id=" + enc(id) + "&on=" + (on ? "1" : "0"));
    }

    public static void sendClick(String id, float u, float v) {
        float cx = Math.max(0f, Math.min(1f, u));
        float cy = Math.max(0f, Math.min(1f, v));
        sendCommandAsync("/click?id=" + enc(id) + "&x=" + cx + "&y=" + cy);
    }

    public static void scroll(String id, int dy) { sendCommandAsync("/scroll?id=" + enc(id) + "&dy=" + dy); }
    public static void sendText(String id, String text) { sendCommandAsync("/type?id=" + enc(id) + "&text=" + enc(text)); }
    public static void syncAspectRatio(String id, float bw, float bh) { sendCommandAsync("/resize?id=" + enc(id) + "&bw=" + bw + "&bh=" + bh); }
    public static void back(String id) { sendCommandAsync("/back?id=" + enc(id)); }
    public static void forward(String id) { sendCommandAsync("/forward?id=" + enc(id)); }
    public static void reload(String id) { sendCommandAsync("/reload?id=" + enc(id)); }
    public static void setVolume(float lvl) { sendCommandAsync("/volume?level=" + Math.max(0f, Math.min(1f, lvl))); }
}

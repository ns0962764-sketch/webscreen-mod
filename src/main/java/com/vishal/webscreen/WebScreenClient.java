package com.vishal.webscreen;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.block.entity.BlockEntityRendererFactories;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.math.BlockPos;

public class WebScreenClient implements ClientModInitializer {
    private static int tickCounter = 0;
    private static float lastSentVol = -1f;
    private static long lastTapTime = 0L;

    @Override
    public void onInitializeClient() {
        BlockEntityRendererFactories.register(WebScreenMod.WEB_SCREEN_ENTITY, WebScreenRenderer::new);

        ClientHooks.OPEN_CONFIG_HANDLER = entity -> {
            MinecraftClient client = MinecraftClient.getInstance();
            client.execute(() -> client.setScreen(new WebScreenConfigScreen(entity)));
        };

        ClientHooks.CLICK_HANDLER = WebBridgeClient::sendClick;

        // Crosshair tap anywhere on the full 3x2 / 5x3 screen when right-clicking in air
        UseItemCallback.EVENT.register((player, world, hand) -> {
            if (world.isClient && !player.isSneaking() && !player.getStackInHand(hand).isOf(WebScreenMod.WEB_REMOTE_ITEM)) {
                MinecraftClient client = MinecraftClient.getInstance();
                float[] uv = WebScreenRaycast.raycast(client);
                if (uv != null && System.currentTimeMillis() - lastTapTime > 150L) {
                    lastTapTime = System.currentTimeMillis();
                    WebBridgeClient.sendClick(uv[0], uv[1]);
                    player.sendMessage(Text.literal("Tapped Screen!"), true);
                    return TypedActionResult.success(player.getStackInHand(hand));
                }
            }
            return TypedActionResult.pass(player.getStackInHand(hand));
        });

        // Crosshair tap when clicking on any block behind/on the screen
        UseBlockCallback.EVENT.register((player, world, hand, hitResult) -> {
            if (world.isClient && !player.isSneaking() && !player.getStackInHand(hand).isOf(WebScreenMod.WEB_REMOTE_ITEM)) {
                BlockState hitState = world.getBlockState(hitResult.getBlockPos());
                if (!hitState.isOf(WebScreenMod.WEB_SPEAKER_BLOCK)) {
                    MinecraftClient client = MinecraftClient.getInstance();
                    float[] uv = WebScreenRaycast.raycast(client);
                    if (uv != null && System.currentTimeMillis() - lastTapTime > 150L) {
                        lastTapTime = System.currentTimeMillis();
                        WebBridgeClient.sendClick(uv[0], uv[1]);
                        player.sendMessage(Text.literal("Tapped Screen!"), true);
                        return ActionResult.SUCCESS;
                    }
                }
            }
            return ActionResult.PASS;
        });

        // Speaker Block distance volume check every 15 ticks
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null || client.world == null) return;
            tickCounter++;
            if (tickCounter % 15 != 0) return;

            BlockPos p = client.player.getBlockPos();
            double minDistSq = Double.MAX_VALUE;
            int r = 12;
            BlockPos.Mutable m = new BlockPos.Mutable();
            for (int dx = -r; dx <= r; dx++) {
                for (int dy = -5; dy <= 5; dy++) {
                    for (int dz = -r; dz <= r; dz++) {
                        m.set(p.getX() + dx, p.getY() + dy, p.getZ() + dz);
                        BlockState bs = client.world.getBlockState(m);
                        if (bs.isOf(WebScreenMod.WEB_SPEAKER_BLOCK) && !bs.get(WebSpeakerBlock.MUTED)) {
                            double dSq = dx * dx + dy * dy + dz * dz;
                            if (dSq < minDistSq) minDistSq = dSq;
                        }
                    }
                }
            }

            float vol = (minDistSq < Double.MAX_VALUE)
                    ? Math.max(0.05f, 1.0f - (float) (Math.sqrt(minDistSq) / (double) r))
                    : 0.0f;
            if (Math.abs(vol - lastSentVol) > 0.05f) {
                lastSentVol = vol;
                WebBridgeClient.setVolume(vol);
            }
        });

        WebBridgeClient.start();
    }
}

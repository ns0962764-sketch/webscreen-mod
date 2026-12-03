package com.vishal.webscreen;

import net.minecraft.block.BlockState;
import net.minecraft.client.render.LightmapTextureManager;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.block.entity.BlockEntityRenderer;
import net.minecraft.client.render.block.entity.BlockEntityRendererFactory;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.RotationAxis;
import org.joml.Matrix4f;

public class WebScreenRenderer implements BlockEntityRenderer<WebScreenBlockEntity> {
    public WebScreenRenderer(BlockEntityRendererFactory.Context ctx) {}

    @Override
    public boolean rendersOutsideBoundingBox(WebScreenBlockEntity blockEntity) { return true; }

    @Override
    public void render(WebScreenBlockEntity entity, float tickDelta, MatrixStack matrices,
                       VertexConsumerProvider vertexConsumers, int light, int overlay) {
        String id = entity.getScreenId();
        WebBridgeClient.markScreenVisible(id);

        BlockState state = entity.getCachedState();
        Direction facing = state.contains(WebScreenBlock.FACING) ? state.get(WebScreenBlock.FACING) : Direction.NORTH;
        float w = entity.getScreenWidth();
        float h = entity.getScreenHeight();

        WebScreenRaycast.updateScreen(id, entity.getPos(), facing, w, h);

        matrices.push();
        matrices.translate(0.5f, 0.5f, 0.5f);
        float yRot = switch (facing) {
            case SOUTH -> 0f;
            case WEST  -> -90f;
            case NORTH -> 180f;
            case EAST  -> 90f;
            default -> 0f;
        };
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(yRot));

        float z = 0.505f;
        float halfW = w / 2.0f;
        float bottomY = -0.5f;
        float topY = bottomY + h;

        Identifier tex = WebBridgeClient.getTextureId(id);
        VertexConsumer vc = vertexConsumers.getBuffer(RenderLayer.getText(tex));
        Matrix4f mat = matrices.peek().getPositionMatrix();
        int fullBright = LightmapTextureManager.MAX_LIGHT_COORDINATE;

        vc.vertex(mat, -halfW, topY, z).color(255, 255, 255, 255).texture(0f, 0f).light(fullBright);
        vc.vertex(mat, -halfW, bottomY, z).color(255, 255, 255, 255).texture(0f, 1f).light(fullBright);
        vc.vertex(mat, halfW, bottomY, z).color(255, 255, 255, 255).texture(1f, 1f).light(fullBright);
        vc.vertex(mat, halfW, topY, z).color(255, 255, 255, 255).texture(1f, 0f).light(fullBright);

        matrices.pop();
    }
}

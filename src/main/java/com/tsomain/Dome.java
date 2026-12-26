package com.tsomain;

import com.mojang.blaze3d.systems.RenderSystem;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;

public class Dome {
    public static void render(WorldRenderContext ctx) {
        if (!Trailer.running) return;
        float t = Trailer.t + ctx.tickDelta();
        if (t < 270 || t >= 548) return;
        float radius = 24f * Math.min(1f, (t - 270) / 50f) + 0.5f;
        boolean red = t >= 390;
        Vec3d c = Trailer.at(5, 0, 0).subtract(ctx.camera().getPos());

        MatrixStack matrices = ctx.matrixStack();
        matrices.push();
        matrices.translate(c.x, c.y, c.z);
        Matrix4f m = matrices.peek().getPositionMatrix();

        RenderSystem.setShader(GameRenderer::getPositionColorProgram);
        RenderSystem.disableCull();
        RenderSystem.enableDepthTest();
        Tessellator tess = Tessellator.getInstance();
        BufferBuilder buf = tess.getBuffer();
        buf.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_COLOR);
        int lat = 24, lon = 48;
        for (int i = 0; i < lat; i++) {
            double a0 = -Math.PI / 2 + Math.PI * i / lat;
            double a1 = -Math.PI / 2 + Math.PI * (i + 1) / lat;
            for (int j = 0; j < lon; j++) {
                double b0 = 2 * Math.PI * j / lon;
                double b1 = 2 * Math.PI * (j + 1) / lon;
                int glow = (int) (25 + 25 * Math.sin(i * 0.9 - t * 0.15 + j * 0.26));
                if ((i + (int) (t / 4)) % 6 == 0) glow += 60;
                int r = red ? 60 + glow : 12 + glow / 2;
                int g = red ? 4 : 4;
                int b = red ? 12 : 30 + glow;
                vertex(buf, m, radius, a0, b0, r, g, b);
                vertex(buf, m, radius, a0, b1, r, g, b);
                vertex(buf, m, radius, a1, b1, r, g, b);
                vertex(buf, m, radius, a1, b0, r, g, b);
            }
        }
        tess.draw();
        RenderSystem.enableCull();
        matrices.pop();
    }

    private static void vertex(BufferBuilder buf, Matrix4f m, float radius, double a, double b, int r, int g, int bl) {
        float x = (float) (radius * Math.cos(a) * Math.cos(b));
        float y = (float) (radius * Math.sin(a));
        float z = (float) (radius * Math.cos(a) * Math.sin(b));
        buf.vertex(m, x, y, z).color(r, g, Math.min(255, bl), 255).next();
    }
}

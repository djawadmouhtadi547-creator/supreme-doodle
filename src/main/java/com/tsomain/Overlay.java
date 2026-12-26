package com.tsomain;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.RotationAxis;

public class Overlay {
    public static void draw(DrawContext ctx, float delta) {
        float t = Trailer.t + delta;
        int w = ctx.getScaledWindowWidth();
        int h = ctx.getScaledWindowHeight();

        if (t >= 450 && t < 520) {
            float age = (t - 450) % 7;
            int hit = (int) (t - 450) / 7;
            for (int k = 0; k < 3; k++) {
                int seed = hit * 7 + k * 13;
                line(ctx, w / 2f + (seed * 37 % 120) - 60, h / 2f + (seed * 53 % 80) - 40,
                        seed * 67 % 180, w * 0.7f, 1f + (6 - age) / 2);
            }
            if (age < 1) ctx.fill(0, 0, w, h, 0x55FFFFFF);
        }
        if (t >= 525 && t < 548) {
            line(ctx, w / 2f, h / 2f, 35, w, 4);
            if (t >= 532) line(ctx, w / 2f, h / 2f, -35, w, 4);
        }
        if (t >= 195 && t < 230) {
            line(ctx, w / 2f, h / 2f, 0, w * 0.45f * Math.min(1, (t - 195) / 10), 1);
        }

        int bar = h / 9;
        ctx.fill(0, 0, w, bar, 0xFF000000);
        ctx.fill(0, h - bar, w, h, 0xFF000000);

        if (t >= 275 && t < 330) title(ctx, "DOMAIN EXPANSION", h * 3 / 4, 3f, 0xFFFFFF);
        if (t >= 395 && t < 445) title(ctx, "TSUKUYOMI", h * 3 / 4, 3.5f, 0xFF4455);

        if (t >= 548 && t < 562) {
            int a = (int) (255 * (1 - (t - 548) / 14));
            if (a > 4) {
                ctx.fill(0, 0, w, h, 0xFF000000);
                ctx.fill(0, 0, w, h, (a << 24) | 0xFFFFFF);
            }
        }
        if (t >= 562) {
            ctx.fill(0, 0, w, h, 0xFF000000);
            if (t >= 575) title(ctx, "TSOMAIN MOD", h / 2 - 30, 4f, 0xFFFFFF);
            if (t >= 610) title(ctx, "COMING SOON", h / 2 + 20, 2f, 0xFFD650);
        }
    }

    private static void line(DrawContext ctx, float x, float y, float angle, float half, float thick) {
        MatrixStack m = ctx.getMatrices();
        m.push();
        m.translate(x, y, 0);
        m.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(angle));
        int l = (int) half;
        int th = Math.max(1, (int) thick);
        ctx.fill(-l, -th, l, th, 0x66FFFFFF);
        ctx.fill(-l, 0, l, 1, 0xFFFFFFFF);
        m.pop();
    }

    private static void title(DrawContext ctx, String text, int y, float scale, int color) {
        TextRenderer font = MinecraftClient.getInstance().textRenderer;
        float fit = Math.min(scale, ctx.getScaledWindowWidth() * 0.9f / font.getWidth(text));
        MatrixStack m = ctx.getMatrices();
        m.push();
        m.translate(ctx.getScaledWindowWidth() / 2f, y, 0);
        m.scale(fit, fit, 1);
        ctx.drawTextWithShadow(font, text, -font.getWidth(text) / 2, -4, color);
        m.pop();
    }
}

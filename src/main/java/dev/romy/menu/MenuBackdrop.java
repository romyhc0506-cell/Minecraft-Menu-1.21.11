package dev.romy.menu;

import net.minecraft.client.gui.DrawContext;

import java.util.Random;

/**
 * Lightweight animated pixel-art night lake backdrop.
 * Uses a fixed set of stars and shoreline blocks so rendering allocates
 * no per-frame collections or random generators.
 */
public final class MenuBackdrop {
    private static final int STAR_COUNT = 92;
    private static final float[] STAR_X = new float[STAR_COUNT];
    private static final float[] STAR_Y = new float[STAR_COUNT];
    private static final float[] STAR_PHASE = new float[STAR_COUNT];
    private static final float[] STAR_SIZE = new float[STAR_COUNT];

    static {
        Random random = new Random(0x4D435245L);
        for (int i = 0; i < STAR_COUNT; i++) {
            STAR_X[i] = random.nextFloat();
            STAR_Y[i] = random.nextFloat() * 0.56f;
            STAR_PHASE[i] = random.nextFloat() * 6.2831855f;
            STAR_SIZE[i] = random.nextFloat() > 0.87f ? 3.0f : 1.0f;
        }
    }

    private MenuBackdrop() {
    }

    public static void render(DrawContext context, int width, int height) {
        if (width <= 0 || height <= 0) return;

        final double time = System.nanoTime() / 1_000_000_000.0;
        final int skyBands = 72;

        // Deep blue-to-violet sky gradient, drawn in broad bands.
        for (int band = 0; band < skyBands; band++) {
            float p = band / (float) (skyBands - 1);
            int color = blend(0x080F25, 0x243D59, p);
            int y1 = band * height / skyBands;
            int y2 = (band + 1) * height / skyBands + 1;
            context.fill(0, y1, width, Math.min(height, y2), 0xFF000000 | color);
        }

        // Stars softly pulse at different phases.
        for (int i = 0; i < STAR_COUNT; i++) {
            float pulse = (float) (0.5 + 0.5 * Math.sin(time * 1.45 + STAR_PHASE[i]));
            int alpha = 68 + (int) (150 * pulse);
            int x = (int) (STAR_X[i] * width);
            int y = (int) (STAR_Y[i] * height);
            int size = (int) STAR_SIZE[i];
            context.fill(x, y, x + size, y + size, (alpha << 24) | 0xDCEBFF);
        }

        // Moon and small square craters.
        int moonX = (int) (width * 0.79);
        int moonY = (int) (height * 0.205);
        int moonR = Math.max(12, height / 23);
        context.fill(moonX - moonR, moonY - moonR, moonX + moonR, moonY + moonR, 0xFFE2EDFA);
        context.fill(moonX - moonR / 2, moonY - moonR / 2, moonX + moonR / 2, moonY + moonR / 2, 0xFFEAF2FB);
        context.fill(moonX + moonR / 3, moonY - moonR / 2, moonX + moonR * 2 / 3, moonY, 0xFFD2E0F0);
        context.fill(moonX - moonR / 2, moonY + moonR / 3, moonX - moonR / 5, moonY + moonR * 2 / 3, 0xFFD2E0F0);

        int shoreY = (int) (height * 0.565);

        // Distant ridge.
        context.fill(0, shoreY - height / 22, width, shoreY + 2, 0xFF142B36);
        for (int i = 0; i < 13; i++) {
            int x = (int) (i * width / 12.0);
            int ridgeTop = shoreY - height / 22 - (int) ((0.5 + 0.5 * Math.sin(i * 1.7)) * height / 18);
            context.fill(x, ridgeTop, Math.min(width, x + width / 10 + 1), shoreY + 2, 0xFF102631);
        }

        // Pixelated tree line on both banks.
        for (int i = 0; i < 30; i++) {
            int x = (int) ((i * 0.6180339 % 1.0) * width);
            int baseY = shoreY + (int) ((i % 4) * height * 0.008);
            int treeWidth = Math.max(10, width / 72 + (i % 3) * 3);
            int treeHeight = height / 9 + (i % 5) * height / 95;
            drawTree(context, x, baseY, treeWidth, treeHeight, i % 2 == 0 ? 0xFF071D1C : 0xFF0A2624);
        }

        // Lake body and layered blue reflections.
        context.fill(0, shoreY, width, height, 0xFF101F3F);
        for (int band = 0; band < 34; band++) {
            int y = shoreY + band * (height - shoreY) / 34;
            int tone = 26 + band * 2;
            int color = (0xFF << 24) | (tone / 2 << 16) | (tone << 8) | Math.min(115, tone + 52);
            context.fill(0, y, width, Math.min(height, y + Math.max(1, height / 110)), color);
        }

        // Long, gently drifting water glints.
        for (int i = 0; i < 42; i++) {
            double speed = 5.0 + (i % 7) * 2.4;
            double offset = (i * 83.0 + time * speed) % (width + 170.0);
            int x = (int) offset - 85;
            int y = shoreY + height / 22 + (i * 37 % Math.max(1, height - shoreY - height / 12));
            int lineWidth = 12 + (i * 19 % Math.max(16, width / 13));
            int alpha = 24 + (int) (28 * (0.5 + 0.5 * Math.sin(time + i)));
            int color = (alpha << 24) | 0x78B8E8;
            context.fill(x, y, x + lineWidth, y + 2, color);
        }

        // Small drifting fireflies around the shoreline.
        for (int i = 0; i < 16; i++) {
            int x = (int) ((i * 127 + time * (8 + i % 4)) % width);
            int y = shoreY - height / 18 + (int) (Math.sin(time * 1.2 + i) * height / 45);
            int alpha = 90 + (int) (120 * (0.5 + 0.5 * Math.sin(time * 2 + i * 0.9)));
            context.fill(x, y, x + 3, y + 3, (alpha << 24) | 0xA6FFD1);
        }

        // Subtle dark edge at the bottom keeps the menu readable.
        context.fill(0, height - Math.max(24, height / 12), width, height, 0x3510182B);
    }

    private static void drawTree(DrawContext context, int centerX, int baseY,
                                 int treeWidth, int treeHeight, int color) {
        int trunkWidth = Math.max(2, treeWidth / 5);
        context.fill(centerX - trunkWidth / 2, baseY - treeHeight / 3,
                centerX + trunkWidth / 2 + 1, baseY, 0xFF071713);

        for (int layer = 0; layer < 4; layer++) {
            int halfWidth = treeWidth * (4 - layer) / 5;
            int top = baseY - treeHeight + layer * treeHeight / 5;
            int bottom = top + Math.max(3, treeHeight / 3);
            context.fill(centerX - halfWidth, top, centerX + halfWidth + 1, bottom, color);
            context.fill(centerX - halfWidth / 2, top - 2, centerX + halfWidth / 2 + 1, bottom, color);
        }
    }

    private static int blend(int first, int second, float amount) {
        float t = Math.max(0.0f, Math.min(1.0f, amount));
        int r1 = (first >> 16) & 255;
        int g1 = (first >> 8) & 255;
        int b1 = first & 255;
        int r2 = (second >> 16) & 255;
        int g2 = (second >> 8) & 255;
        int b2 = second & 255;
        int r = r1 + (int) ((r2 - r1) * t);
        int g = g1 + (int) ((g2 - g1) * t);
        int b = b1 + (int) ((b2 - b1) * t);
        return (r << 16) | (g << 8) | b;
    }
}

package dev.romy.menu;

import net.minecraft.client.gui.DrawContext;

import java.util.Random;

/**
 * Animated Minecraft-style night forest lake.  All randomness is seeded once;
 * the render loop uses simple fills and trigonometry only.
 */
public final class MenuBackdrop {
    private static final int STAR_COUNT = 110;
    private static final int GLINT_COUNT = 74;
    private static final float[] STAR_X = new float[STAR_COUNT];
    private static final float[] STAR_Y = new float[STAR_COUNT];
    private static final float[] STAR_PHASE = new float[STAR_COUNT];
    private static final int[] STAR_SIZE = new int[STAR_COUNT];
    private static final float[] GLINT_X = new float[GLINT_COUNT];
    private static final float[] GLINT_Y = new float[GLINT_COUNT];
    private static final float[] GLINT_LENGTH = new float[GLINT_COUNT];
    private static final float[] GLINT_PHASE = new float[GLINT_COUNT];

    static {
        Random random = new Random(0x4D435245L);
        for (int i = 0; i < STAR_COUNT; i++) {
            STAR_X[i] = random.nextFloat();
            STAR_Y[i] = random.nextFloat() * 0.52f;
            STAR_PHASE[i] = random.nextFloat() * 6.2831855f;
            STAR_SIZE[i] = random.nextFloat() > 0.91f ? 3 : 1;
        }
        for (int i = 0; i < GLINT_COUNT; i++) {
            GLINT_X[i] = random.nextFloat();
            GLINT_Y[i] = random.nextFloat();
            GLINT_LENGTH[i] = 0.012f + random.nextFloat() * 0.06f;
            GLINT_PHASE[i] = random.nextFloat() * 6.2831855f;
        }
    }

    private MenuBackdrop() {
    }

    public static void render(DrawContext context, int width, int height) {
        if (width <= 0 || height <= 0) return;

        final double time = System.nanoTime() / 1_000_000_000.0;
        final int horizon = (int) (height * 0.565);

        drawSky(context, width, height, time);
        drawStars(context, width, height, time);
        drawMoon(context, width, height);
        drawAurora(context, width, height, time);
        drawMountains(context, width, horizon);
        drawForest(context, width, height, horizon, time);
        drawLake(context, width, height, horizon, time);
        drawForeground(context, width, height, horizon, time);

        // A gentle dark vignette improves contrast without covering the scene.
        int vignetteHeight = Math.max(28, height / 13);
        for (int i = 0; i < 9; i++) {
            int alpha = 3 + i * 2;
            int y = height - vignetteHeight + i * vignetteHeight / 9;
            context.fill(0, y, width, Math.min(height, y + vignetteHeight / 9 + 1),
                    (alpha << 24) | 0x020817);
        }
    }

    private static void drawSky(DrawContext context, int width, int height, double time) {
        final int bands = 110;
        for (int i = 0; i < bands; i++) {
            float p = i / (float) (bands - 1);
            // A slightly brighter band near the horizon gives the scene depth.
            float glow = (float) Math.pow(Math.max(0.0, 1.0 - Math.abs(p - 0.78) / 0.34), 2.0);
            int base = blend(0x050B1C, 0x142C42, smooth(p));
            int color = blend(base, 0x234B55, glow * 0.34f);
            int y1 = i * height / bands;
            int y2 = (i + 1) * height / bands + 1;
            context.fill(0, y1, width, Math.min(height, y2), 0xFF000000 | color);
        }
    }

    private static void drawStars(DrawContext context, int width, int height, double time) {
        for (int i = 0; i < STAR_COUNT; i++) {
            float pulse = (float) (0.5 + 0.5 * Math.sin(time * 1.15 + STAR_PHASE[i]));
            int alpha = 62 + (int) (156 * pulse);
            int x = (int) (STAR_X[i] * width);
            int y = (int) (STAR_Y[i] * height);
            int size = STAR_SIZE[i];
            int color = (alpha << 24) | (i % 7 == 0 ? 0xBDE9E7 : 0xDCEBFF);
            context.fill(x, y, x + size, y + size, color);
            if (size == 3 && alpha > 175) {
                context.fill(x - 2, y + 1, x + 5, y + 2, (alpha / 3 << 24) | 0xDCEBFF);
            }
        }
    }

    private static void drawMoon(DrawContext context, int width, int height) {
        int x = (int) (width * 0.79);
        int y = (int) (height * 0.205);
        int radius = Math.max(13, height / 25);

        // Square, low-opacity halo layers.
        context.fill(x - radius * 3, y - radius * 3, x + radius * 3, y + radius * 3, 0x092D79A0);
        context.fill(x - radius * 2, y - radius * 2, x + radius * 2, y + radius * 2, 0x142D78A0);
        context.fill(x - radius - 3, y - radius - 3, x + radius + 3, y + radius + 3, 0x2A8CA9C4);

        // Pixelated moon face.
        context.fill(x - radius, y - radius, x + radius, y + radius, 0xFFE0EAF0);
        context.fill(x - radius + 3, y - radius + 3, x + radius - 3, y + radius - 3, 0xFFEAF1F4);
        context.fill(x + radius / 3, y - radius / 2, x + radius * 2 / 3, y, 0xFFC9D8E0);
        context.fill(x - radius / 2, y + radius / 3, x - radius / 5, y + radius * 2 / 3, 0xFFC9D8E0);
        context.fill(x - radius / 3, y - radius / 2, x, y - radius / 4, 0xFFD4E0E7);
    }

    private static void drawAurora(DrawContext context, int width, int height, double time) {
        // Thin shifting columns form a restrained northern-light ribbon.
        for (int ribbon = 0; ribbon < 3; ribbon++) {
            for (int i = 0; i < 58; i++) {
                float p = i / 57.0f;
                double wave = Math.sin(p * 5.2 + time * 0.22 + ribbon * 1.7);
                double drift = Math.sin(time * 0.16 + ribbon) * width * 0.018;
                int x = (int) (width * (0.18 + ribbon * 0.23 + p * 0.08) + wave * width * 0.035 + drift);
                int y = (int) (height * (0.09 + p * 0.34));
                int w = Math.max(2, width / 250);
                int alpha = 5 + (int) (7 * (0.5 + 0.5 * Math.sin(time * 0.4 + i * 0.21 + ribbon)));
                int color = ribbon == 1 ? 0xFF62D9B3 : 0xFF4D9BBE;
                context.fill(x, y, x + w, y + Math.max(3, height / 95), (alpha << 24) | (color & 0xFFFFFF));
            }
        }
    }

    private static void drawMountains(DrawContext context, int width, int horizon) {
        int segment = Math.max(4, width / 100);
        int count = width / segment + 2;
        for (int i = 0; i < count; i++) {
            double p = i / (double) Math.max(1, count - 1);
            double ridge = Math.sin(p * 12.0 + 0.7) * 0.55 + Math.sin(p * 23.0) * 0.22;
            int top = horizon - 24 - (int) ((0.5 + ridge) * Math.max(16, horizon / 9));
            int x = i * segment;
            context.fill(x, top, x + segment + 1, horizon + 3, 0xFF122D35);
        }
        // A second, darker ridge separates the tree line from the sky.
        for (int i = 0; i < count; i++) {
            double p = i / (double) Math.max(1, count - 1);
            double ridge = Math.sin(p * 15.0 + 2.2) * 0.5 + Math.sin(p * 31.0) * 0.18;
            int top = horizon - 12 - (int) ((0.5 + ridge) * Math.max(12, horizon / 13));
            int x = i * segment;
            context.fill(x, top, x + segment + 1, horizon + 4, 0xFF0A2028);
        }
    }

    private static void drawForest(DrawContext context, int width, int height, int horizon, double time) {
        // Three overlapping rows of spruce trees create depth across the shore.
        for (int row = 0; row < 3; row++) {
            int trees = 22 + row * 7;
            for (int i = 0; i < trees; i++) {
                double position = (i + 0.5 * (row % 2)) / trees;
                int x = (int) (position * width);
                int variation = (i * 37 + row * 19) % 17;
                int treeHeight = height / (row == 0 ? 13 : row == 1 ? 10 : 8) + variation;
                int treeWidth = Math.max(9, width / (row == 0 ? 82 : row == 1 ? 66 : 52));
                int baseY = horizon + (row - 1) * Math.max(2, height / 110);
                int color = row == 0 ? 0xFF102E2B : row == 1 ? 0xFF092722 : 0xFF061B1C;
                drawSpruce(context, x, baseY, treeWidth, treeHeight, color, row);
            }
        }

        // Tiny warm-green fireflies drift in front of the distant trees.
        for (int i = 0; i < 19; i++) {
            int x = (int) ((i * 131.0 + time * (4.0 + i % 5)) % width);
            int y = horizon - height / 30 + (int) (Math.sin(time * 0.8 + i * 1.4) * height / 38);
            int alpha = 34 + (int) (82 * (0.5 + 0.5 * Math.sin(time * 1.7 + i)));
            context.fill(x, y, x + 2, y + 2, (alpha << 24) | 0xA4FFD0);
        }
    }

    private static void drawSpruce(DrawContext context, int centerX, int baseY,
                                   int treeWidth, int treeHeight, int color, int row) {
        int trunkWidth = Math.max(2, treeWidth / 5);
        int top = baseY - treeHeight;
        context.fill(centerX - trunkWidth / 2, baseY - treeHeight / 3,
                centerX + trunkWidth / 2 + 1, baseY + 2, 0xFF071613);

        for (int layer = 0; layer < 5; layer++) {
            int half = Math.max(2, treeWidth * (5 - layer) / 6);
            int layerTop = top + layer * treeHeight / 5;
            int layerBottom = Math.min(baseY, layerTop + Math.max(4, treeHeight / 3));
            context.fill(centerX - half, layerTop, centerX + half + 1, layerBottom, color);
            context.fill(centerX - half / 2, layerTop - 2, centerX + half / 2 + 1, layerBottom, color);
            if (row == 2 && layer == 3) {
                context.fill(centerX - half - 2, layerTop + 3, centerX - half + 1, layerBottom, 0xFF0B3028);
            }
        }
        // Sparse highlights on the lit side of the nearest tree silhouettes.
        if (row == 2) {
            context.fill(centerX + 1, top + treeHeight / 3, centerX + 3, baseY - treeHeight / 5, 0xFF12392E);
        }
    }

    private static void drawLake(DrawContext context, int width, int height, int horizon, double time) {
        final int waterHeight = height - horizon;
        context.fill(0, horizon, width, height, 0xFF071C32);

        // Smooth dark-teal-to-deep-blue water gradient with no harsh horizontal striping.
        final int bands = 100;
        for (int i = 0; i < bands; i++) {
            float p = i / (float) (bands - 1);
            float curve = smooth(p);
            int color = blend(0x173B48, 0x07182F, curve);
            int y1 = horizon + i * waterHeight / bands;
            int y2 = horizon + (i + 1) * waterHeight / bands + 1;
            context.fill(0, y1, width, Math.min(height, y2), 0xFF000000 | color);
        }

        // Long, soft moon path made of broken reflections that shimmer in place.
        int moonX = (int) (width * 0.79);
        for (int i = 0; i < 34; i++) {
            float p = i / 33.0f;
            int y = horizon + (int) (p * waterHeight);
            int spread = (int) (width * (0.012 + p * 0.12));
            int drift = (int) (Math.sin(time * 0.7 + i * 0.48) * width * 0.012);
            int x = moonX - spread / 2 + drift;
            int lineWidth = Math.max(3, spread * (i % 4 == 0 ? 3 : 1) / 4);
            int alpha = 10 + (int) (18 * (0.5 + 0.5 * Math.sin(time * 1.1 + i)));
            context.fill(x, y, x + lineWidth, y + Math.max(1, height / 260),
                    (alpha << 24) | 0x9CC9D1);
        }

        // Isolated ripples are deliberately irregular, rather than full-width bands.
        for (int i = 0; i < GLINT_COUNT; i++) {
            double drift = Math.sin(time * 0.32 + GLINT_PHASE[i]) * 0.025;
            double xNorm = (GLINT_X[i] + drift + 1.0) % 1.0;
            int x = (int) (xNorm * width);
            int y = horizon + (int) (GLINT_Y[i] * waterHeight);
            int length = Math.max(3, (int) (GLINT_LENGTH[i] * width));
            int alpha = 9 + (int) (23 * (0.5 + 0.5 * Math.sin(time * 0.8 + GLINT_PHASE[i])));
            int color = i % 3 == 0 ? 0xFF75B8C0 : 0xFF527FA1;
            context.fill(x, y, Math.min(width, x + length), y + 1,
                    (alpha << 24) | (color & 0xFFFFFF));
        }

        // A soft near-shore reflection gives the forest a visible water edge.
        context.fill(0, horizon, width, horizon + Math.max(2, height / 210), 0x443F9A82);
    }

    private static void drawForeground(DrawContext context, int width, int height, int horizon, double time) {
        // Dark framing trees and leaves at the outer edges, leaving the logo clear.
        int trunk = Math.max(7, width / 110);
        context.fill(0, horizon - height / 5, trunk, height, 0xFF061613);
        context.fill(width - trunk, horizon - height / 4, width, height, 0xFF061613);

        for (int i = 0; i < 9; i++) {
            int y = horizon - height / 5 + i * height / 28;
            int leftWidth = width / 18 + (i % 3) * width / 55;
            int rightWidth = width / 20 + ((i + 1) % 3) * width / 60;
            context.fill(0, y, leftWidth, y + height / 34, 0xD807261F);
            context.fill(width - rightWidth, y + height / 44, width, y + height / 26, 0xD807261F);
        }

        // A few reeds on the banks, softly swaying.
        for (int i = 0; i < 18; i++) {
            int x = (int) (i * width / 17.0);
            int baseY = horizon + height / 42 + (i % 3) * height / 80;
            int sway = (int) (Math.sin(time * 1.2 + i) * 3);
            int reedHeight = height / 20 + (i % 4) * height / 120;
            context.fill(x + sway, baseY - reedHeight, x + sway + 2, baseY, 0xA50A3329);
        }
    }

    private static float smooth(float value) {
        float t = Math.max(0.0f, Math.min(1.0f, value));
        return t * t * (3.0f - 2.0f * t);
    }

    private static int blend(int first, int second, float amount) {
        float t = Math.max(0.0f, Math.min(1.0f, amount));
        int r = ((first >> 16) & 255) + (int) ((((second >> 16) & 255) - ((first >> 16) & 255)) * t);
        int g = ((first >> 8) & 255) + (int) ((((second >> 8) & 255) - ((first >> 8) & 255)) * t);
        int b = (first & 255) + (int) (((second & 255) - (first & 255)) * t);
        return (r << 16) | (g << 8) | b;
    }
}

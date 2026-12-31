package dev.romy.menu;

import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.Identifier;

/** Draws the supplied sunrise scene as the full-screen menu background. */
public final class MenuBackdrop {
    private static final Identifier BACKGROUND =
            Identifier.of("minecraftmenu", "textures/gui/title_background.png");
    private static final int TEXTURE_WIDTH = 512;
    private static final int TEXTURE_HEIGHT = 288;

    private MenuBackdrop() {
    }

    public static void render(DrawContext context, int width, int height) {
        if (width <= 0 || height <= 0) return;

        // Crop the source centrally to fill the window without stretching.
        float screenAspect = width / (float) height;
        float textureAspect = TEXTURE_WIDTH / (float) TEXTURE_HEIGHT;
        int sourceX = 0;
        int sourceY = 0;
        int sourceWidth = TEXTURE_WIDTH;
        int sourceHeight = TEXTURE_HEIGHT;

        if (screenAspect > textureAspect) {
            sourceHeight = Math.max(1, Math.min(TEXTURE_HEIGHT,
                    Math.round(TEXTURE_WIDTH / screenAspect)));
            sourceY = (TEXTURE_HEIGHT - sourceHeight) / 2;
        } else if (screenAspect < textureAspect) {
            sourceWidth = Math.max(1, Math.min(TEXTURE_WIDTH,
                    Math.round(TEXTURE_HEIGHT * screenAspect)));
            sourceX = (TEXTURE_WIDTH - sourceWidth) / 2;
        }

        context.drawTexture(
                RenderPipelines.GUI_TEXTURED,
                BACKGROUND,
                0, 0,
                (float) sourceX, (float) sourceY,
                width, height,
                sourceWidth, sourceHeight,
                TEXTURE_WIDTH, TEXTURE_HEIGHT
        );
    }
}

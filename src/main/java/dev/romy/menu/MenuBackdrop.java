package dev.romy.menu;

import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.Identifier;

/** Draws the user-provided panorama as the complete title-screen background. */
public final class MenuBackdrop {
    private static final Identifier BACKGROUND =
            Identifier.of("minecraftmenu", "textures/gui/title_background.jpg");
    private static final int TEXTURE_WIDTH = 512;
    private static final int TEXTURE_HEIGHT = 288;

    private MenuBackdrop() {
    }

    public static void render(DrawContext context, int width, int height) {
        if (width <= 0 || height <= 0) return;

        // Draw the supplied full-frame image across the entire title screen.
        // The image is 16:9, matching the usual Minecraft window aspect ratio.
        context.drawTexture(
                RenderPipelines.GUI_TEXTURED,
                BACKGROUND,
                0, 0,
                0.0F, 0.0F,
                width, height,
                TEXTURE_WIDTH, TEXTURE_HEIGHT,
                TEXTURE_WIDTH, TEXTURE_HEIGHT
        );
    }
}

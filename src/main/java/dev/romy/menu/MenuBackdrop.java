package dev.romy.menu;

import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.Identifier;

/**
 * Draws the supplied sunrise countryside image as the title-screen background.
 * The former generated lake/sky scene is fully replaced by this texture.
 */
public final class MenuBackdrop {
    private static final Identifier BACKGROUND =
            Identifier.of("minecraftmenu", "textures/gui/title_background.jpg");
    private static final int TEXTURE_WIDTH = 384;
    private static final int TEXTURE_HEIGHT = 216;

    private MenuBackdrop() {
    }

    public static void render(DrawContext context, int width, int height) {
        if (width <= 0 || height <= 0) return;

        // One full-window draw: no old lake, stars, water bands or overlays remain.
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

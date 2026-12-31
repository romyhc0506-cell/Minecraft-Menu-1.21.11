package dev.romy.menu.mixin;

import dev.romy.menu.MenuBackdrop;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Reuses the custom menu background on no-world menu screens such as
 * Select World, Multiplayer and Options, but leaves in-world screens alone.
 */
@Mixin(Screen.class)
public abstract class ScreenMixin {
    @Inject(
        method = "renderBackground(Lnet/minecraft/client/gui/DrawContext;IIF)V",
        at = @At("HEAD"),
        cancellable = true
    )
    private void minecraftmenu$drawMenuBackground(
            DrawContext context, int mouseX, int mouseY, float deltaTicks, CallbackInfo ci) {
        MinecraftClient client = MinecraftClient.getInstance();

        // Never replace backgrounds while a player is inside a world.
        if (client.world != null) return;

        Screen screen = (Screen) (Object) this;
        MenuBackdrop.render(context, screen.width, screen.height);

        // Darken only submenus for readable world lists and settings controls.
        context.fill(0, 0, screen.width, screen.height, 0x66000000);
        ci.cancel();
    }
}

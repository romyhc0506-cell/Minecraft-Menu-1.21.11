package dev.romy.menu.mixin;

import dev.romy.menu.MenuBackdrop;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.Element;
import net.minecraft.client.gui.ParentElement;
import net.minecraft.client.gui.screen.SplashTextRenderer;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Locale;

@Mixin(TitleScreen.class)
public abstract class TitleScreenMixin {
    @Shadow
    private SplashTextRenderer splashText;

    @Shadow
    @Final
    @Mutable
    private static Text COPYRIGHT;

    @Inject(method = "<clinit>", at = @At("TAIL"))
    private static void minecraftmenu$hideCopyright(CallbackInfo ci) {
        COPYRIGHT = Text.empty();
    }

    @Inject(method = "render", at = @At("HEAD"))
    private void minecraftmenu$removeSplash(DrawContext context, int mouseX, int mouseY,
                                             float deltaTicks, CallbackInfo ci) {
        this.splashText = null;
    }

    @Inject(
        method = "renderBackground(Lnet/minecraft/client/gui/DrawContext;IIF)V",
        at = @At("HEAD"),
        cancellable = true
    )
    private void minecraftmenu$drawAnimatedBackground(DrawContext context, int mouseX, int mouseY,
                                                        float deltaTicks, CallbackInfo ci) {
        MenuBackdrop.render(context, ((TitleScreen) (Object) this).width,
                ((TitleScreen) (Object) this).height);
        ci.cancel();
    }

    @Inject(method = "isRealmsNotificationsGuiDisplayed", at = @At("HEAD"), cancellable = true)
    private void minecraftmenu$disableRealmsNotifications(
            org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable<Boolean> cir) {
        cir.setReturnValue(false);
    }

    @Inject(method = "init", at = @At("TAIL"))
    private void minecraftmenu$adjustTitleButtons(CallbackInfo ci) {
        for (Element element : ((ParentElement) (Object) this).children()) {
            if (!(element instanceof ButtonWidget button)) continue;

            String label = button.getMessage().getString().toLowerCase(Locale.ROOT);
            if (label.contains("realms")) {
                button.visible = false;
            } else if (label.contains("quit") || label.contains("выйти")) {
                button.setMessage(Text.literal("Хочешь ливнуть?").formatted(Formatting.RED));
            }
        }
    }
}

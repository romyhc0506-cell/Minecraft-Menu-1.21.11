package dev.romy.menu.mixin;

import net.minecraft.client.resource.language.LanguageDefinition;
import net.minecraft.client.resource.language.LanguageManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Map;
import java.util.SortedMap;
import java.util.TreeMap;

@Mixin(LanguageManager.class)
public abstract class LanguageManagerMixin {
    @Shadow
    private Map<String, LanguageDefinition> languageDefs;

    @Inject(method = "getAllLanguages", at = @At("HEAD"), cancellable = true)
    private void minecraftmenu$keepEnglishAndRussian(
            CallbackInfoReturnable<SortedMap<String, LanguageDefinition>> cir) {
        SortedMap<String, LanguageDefinition> choices = new TreeMap<>();
        LanguageDefinition english = languageDefs.get("en_us");
        LanguageDefinition russian = languageDefs.get("ru_ru");
        if (english != null) choices.put("en_us", english);
        if (russian != null) choices.put("ru_ru", russian);
        cir.setReturnValue(choices);
    }
}

package dev.romy.menu;

import net.fabricmc.api.ClientModInitializer;

/** Client entrypoint for the standalone menu mod. */
public final class MenuMod implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        // The title-screen changes are applied by the client mixins.
    }
}

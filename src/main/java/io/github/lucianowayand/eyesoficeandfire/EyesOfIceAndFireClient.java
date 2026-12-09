package io.github.lucianowayand.eyesoficeandfire;

import io.github.lucianowayand.eyesoficeandfire.client.EyesOfIceAndFireConfigScreen;
import net.minecraftforge.client.ConfigGuiHandler;
import net.minecraftforge.fml.ModLoadingContext;

public final class EyesOfIceAndFireClient {
    private EyesOfIceAndFireClient() {
    }

    public static void registerConfigScreen() {
        ModLoadingContext.get().registerExtensionPoint(
            ConfigGuiHandler.ConfigGuiFactory.class,
            () -> new ConfigGuiHandler.ConfigGuiFactory(
                (minecraft, parent) -> new EyesOfIceAndFireConfigScreen(parent)
            )
        );
    }
}

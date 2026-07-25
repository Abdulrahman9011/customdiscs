package net.customdiscs;

import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.resource.featuretoggle.FeatureSet;
import net.minecraft.screen.ScreenHandlerType;
import net.minecraft.util.Identifier;

public class ModScreenHandlers {

    public static final ScreenHandlerType<AutoJukeboxScreenHandler> AUTO_JUKEBOX = Registry.register(
            Registries.SCREEN_HANDLER,
            Identifier.of("customdiscs", "auto_jukebox"),
            new ScreenHandlerType<>(AutoJukeboxScreenHandler::new, FeatureSet.empty())
    );

    public static void initialize() {
        // Registration above happens on class-load; this just forces that to occur early.
    }
}

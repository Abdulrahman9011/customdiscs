package net.customdiscs;

import net.fabricmc.api.ModInitializer;

public class CustomDiscs implements ModInitializer {
    public static final String MOD_ID = "customdiscs";

    @Override
    public void onInitialize() {
        ModItems.initialize();
        ModBlocks.initialize();
        ModScreenHandlers.initialize();
    }
}

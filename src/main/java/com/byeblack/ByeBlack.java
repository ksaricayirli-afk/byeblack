package com.byeblack;

import net.fabricmc.api.ModInitializer;
import net.minecraft.util.Identifier;

public class ByeBlack implements ModInitializer {
    public static final String MOD_ID = "byeblack";

    public static Identifier id(String path) {
        return Identifier.of(MOD_ID, path);
    }

    @Override
    public void onInitialize() {
        ModEntities.register();
        DimensionManager.register();
    }
}

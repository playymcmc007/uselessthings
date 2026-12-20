package com.playymcmc007.uselessthings.world.biome;

import com.playymcmc007.uselessthings.UselessThings;
import terrablender.api.Regions;

public final class ModWorldGenBootstrap {

    private ModWorldGenBootstrap() {
    }

    private static final int OVERWORLD_REGION_WEIGHT = 2;

    public static void registerBiomes() {
        ModBiomes.bootstrap();

        Regions.register(new ModOverworldRegion(OVERWORLD_REGION_WEIGHT));
        ModSurfaceRules.register();

        UselessThings.LOGGER.info("[UselessThings] Registered biome {} (region weight {})",
                ModBiomes.CRACKED_PLAINS.location(), OVERWORLD_REGION_WEIGHT);
    }
}

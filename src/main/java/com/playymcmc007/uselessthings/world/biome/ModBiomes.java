package com.playymcmc007.uselessthings.world.biome;

import com.playymcmc007.uselessthings.UselessThings;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.biome.Biome;

public final class ModBiomes {

    private ModBiomes() {
    }

    public static final ResourceKey<Biome> CRACKED_PLAINS = ResourceKey.create(
            Registries.BIOME,
            new ResourceLocation(UselessThings.MODID, "cracked_plains"));

    public static void bootstrap() {
    }
}

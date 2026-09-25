package com.playymcmc007.uselessthings.world.biome;

import com.playymcmc007.uselessthings.UselessThings;
import com.mojang.datafixers.util.Pair;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.biome.Climate;
import terrablender.api.Region;
import terrablender.api.RegionType;

import java.util.function.Consumer;

public class ModOverworldRegion extends Region {

    public static final ResourceLocation REGION_NAME =
            new ResourceLocation(UselessThings.MODID, "cracked_plains_region");

    public ModOverworldRegion(int weight) {
        super(REGION_NAME, RegionType.OVERWORLD, weight);
    }

    @Override
    public void addBiomes(Registry<Biome> registry,
                          Consumer<Pair<Climate.ParameterPoint, net.minecraft.resources.ResourceKey<Biome>>> mapper) {
        super.addBiomes(registry, mapper);

        this.addBiomeSimilar(mapper, Biomes.PLAINS, ModBiomes.CRACKED_PLAINS);
    }
}

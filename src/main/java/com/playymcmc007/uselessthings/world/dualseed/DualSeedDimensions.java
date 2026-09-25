package com.playymcmc007.uselessthings.world.dualseed;

import com.playymcmc007.uselessthings.UselessThings;
import com.playymcmc007.uselessthings.mixins.MinecraftServerAccess;
import com.mojang.serialization.Lifecycle;
import net.minecraft.core.LayeredRegistryAccess;
import net.minecraft.core.MappedRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.RegistryLayer;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.dimension.LevelStem;
import net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public final class DualSeedDimensions {

    private DualSeedDimensions() {
    }

    public static void apply(MinecraftServer server) {
        LayeredRegistryAccess<RegistryLayer> registries = server.registries();
        Registry<LevelStem> stems = registries.compositeAccess().registryOrThrow(Registries.LEVEL_STEM);

        LevelStem overworld = stems.get(LevelStem.OVERWORLD);
        boolean dualSeedWorld = overworld != null
                && overworld.generator() instanceof DualSeedChunkGenerator;
        boolean extendToOthers = dualSeedWorld && DualSeedConfig.allDimensions();

        MappedRegistry<LevelStem> replacement =
                new MappedRegistry<>(Registries.LEVEL_STEM, Lifecycle.stable());
        List<String> wrapped = new ArrayList<>();
        List<String> restored = new ArrayList<>();

        for (Map.Entry<ResourceKey<LevelStem>, LevelStem> entry : stems.entrySet()) {
            boolean isOverworld = LevelStem.OVERWORLD.equals(entry.getKey());
            LevelStem stem = entry.getValue();
            ChunkGenerator generator = stem.generator();

            if (generator instanceof DualSeedChunkGenerator dual) {
                if (!isOverworld && !extendToOthers) {
                    generator = new NoiseBasedChunkGenerator(dual.getBiomeSource(), dual.generatorSettings());
                    restored.add(entry.getKey().location().toString());
                }
            } else if (extendToOthers && generator.getClass() == NoiseBasedChunkGenerator.class) {
                NoiseBasedChunkGenerator noise = (NoiseBasedChunkGenerator) generator;
                generator = new DualSeedChunkGenerator(noise.getBiomeSource(), noise.generatorSettings());
                wrapped.add(entry.getKey().location().toString());
            }

            replacement.register(entry.getKey(), new LevelStem(stem.type(), generator), Lifecycle.stable());
        }

        if (wrapped.isEmpty() && restored.isEmpty()) {
            return;
        }

        RegistryAccess.Frozen frozen =
                new RegistryAccess.ImmutableRegistryAccess(List.of(replacement.freeze())).freeze();
        ((MinecraftServerAccess) (Object) server)
                .dualSeed$setRegistries(registries.replaceFrom(RegistryLayer.DIMENSIONS, frozen));

        if (!wrapped.isEmpty()) {
            UselessThings.LOGGER.info("[DualSeed] 双种子世界：已把 {} 个维度一并包成双种子：{}",
                    wrapped.size(), wrapped);
        }
        if (!restored.isEmpty()) {
            UselessThings.LOGGER.info("[DualSeed] 当前世界不是双种子，已把 {} 个维度还原为普通生成器：{}",
                    restored.size(), restored);
        }
    }
}

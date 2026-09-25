package com.playymcmc007.uselessthings.world.dualseed;

import com.playymcmc007.uselessthings.UselessThings;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.chunk.ChunkGeneratorStructureState;
import net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.synth.NormalNoise;
import net.minecraftforge.event.server.ServerAboutToStartEvent;

import java.util.Optional;

public final class DualSeedStates {

    private DualSeedStates() {
    }

    private static volatile HolderLookup.Provider registryAccess;

    public static void onServerAboutToStart(ServerAboutToStartEvent event) {
        MinecraftServer server = event.getServer();
        DualSeedDimensions.apply(server);
        registryAccess = server.registryAccess();
        DualSeedConfig.ensureTemplate();
        validateDataPack();
    }

    private static void validateDataPack() {
        HolderLookup.Provider access = registryAccess;
        if (access == null) {
            return;
        }
        try {
            var presetRegistry = access.lookupOrThrow(Registries.WORLD_PRESET);
            String presetId = UselessThings.MODID + ":dual_seed";
            if (presetRegistry.get(ResourceKey.create(Registries.WORLD_PRESET,
                    new ResourceLocation(UselessThings.MODID, "dual_seed"))).isPresent()) {
                UselessThings.LOGGER.info("[DualSeed] 世界预设 {} 已加载", presetId);
            } else {
                UselessThings.LOGGER.error("[DualSeed] 世界预设 {} 缺失，创建世界界面里不会出现双种子选项", presetId);
            }

            String biomeId = UselessThings.MODID + ":cracked_plains";
            if (access.lookupOrThrow(Registries.BIOME).get(ResourceKey.create(Registries.BIOME,
                    new ResourceLocation(UselessThings.MODID, "cracked_plains"))).isPresent()) {
                UselessThings.LOGGER.info("[DualSeed] 生物群系 {} 已加载", biomeId);
            } else {
                UselessThings.LOGGER.error("[DualSeed] 生物群系 {} 缺失", biomeId);
            }

            var carverRegistry = access.lookupOrThrow(Registries.CONFIGURED_CARVER);
            for (String name : new String[]{"fissure", "fissure_small", "gully", "crevice"}) {
                boolean present = carverRegistry.get(ResourceKey.create(Registries.CONFIGURED_CARVER,
                        new ResourceLocation(UselessThings.MODID, name))).isPresent();
                if (!present) {
                    UselessThings.LOGGER.error("[DualSeed] 雕刻器 {}:{} 缺失", UselessThings.MODID, name);
                }
            }
        } catch (Exception e) {
            UselessThings.LOGGER.error("[DualSeed] 数据包校验异常: {}", e.toString());
        }

        if (net.minecraft.core.registries.BuiltInRegistries.CHUNK_GENERATOR.containsKey(
                new ResourceLocation(UselessThings.MODID, "dual_seed"))) {
            UselessThings.LOGGER.info("[DualSeed] 区块生成器 codec uselessthings:dual_seed 已注册");
        } else {
            UselessThings.LOGGER.error("[DualSeed] 区块生成器 codec uselessthings:dual_seed 未注册！");
        }
    }

    public static void clear() {
        registryAccess = null;
        // 后台群系搜索可能还抓着上一个存档的 RandomState，必须一起取消
        DualSeedBiomeScan.cancelAll();
    }

    public static RandomStates createDelegates(long levelSeed,
                                               NoiseBasedChunkGenerator a,
                                               NoiseBasedChunkGenerator b,
                                               Optional<Long> fixedSeedA,
                                               Optional<Long> fixedSeedB) {
        HolderLookup.Provider access = registryAccess;
        if (access == null) {
            return null;
        }
        HolderLookup.RegistryLookup<NormalNoise.NoiseParameters> noises = access.lookupOrThrow(Registries.NOISE);

        // 优先级：自定义界面填的 / level.dat 已存的 > config/uselessthings-dualseed.txt > 存档种子与随机
        Long fromFixedA = fixedSeedA.orElse(null);
        Long fromFixedB = fixedSeedB.orElse(null);
        SeedPair pair = DualSeedConfig.resolve(levelSeed, fromFixedA, fromFixedB);

        UselessThings.LOGGER.info(
                "[DualSeed] 存档世界种子={}；生效种子对 A={} / B={}，来源={}",
                levelSeed, pair.seedA(), pair.seedB(), pair.source());

        RandomState stateA = RandomState.create(
                a.generatorSettings().value(), noises, pair.seedA());
        RandomState stateB = RandomState.create(
                b.generatorSettings().value(), noises, pair.seedB());

        HolderLookup.RegistryLookup<net.minecraft.world.level.levelgen.structure.StructureSet> structureSets =
                access.lookupOrThrow(Registries.STRUCTURE_SET);
        ChunkGeneratorStructureState structureA = ChunkGeneratorStructureState.createForNormal(
                stateA, pair.seedA(), a.getBiomeSource(), structureSets);
        ChunkGeneratorStructureState structureB = ChunkGeneratorStructureState.createForNormal(
                stateB, pair.seedB(), b.getBiomeSource(), structureSets);

        return new RandomStates(stateA, stateB, structureA, structureB, pair);
    }
}

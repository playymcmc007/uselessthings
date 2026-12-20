package com.playymcmc007.uselessthings.world.dualseed;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.playymcmc007.uselessthings.UselessThings;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.SectionPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.NoiseColumn;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.biome.BiomeManager;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.chunk.ChunkGeneratorStructureState;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.LegacyRandomSource;
import net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator;
import net.minecraft.world.level.levelgen.NoiseGeneratorSettings;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.WorldgenRandom;
import net.minecraft.world.level.levelgen.blending.Blender;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureSet;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.levelgen.structure.placement.StructurePlacement;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;

public class DualSeedChunkGenerator extends ChunkGenerator {

    public static final Codec<DualSeedChunkGenerator> CODEC = RecordCodecBuilder.create(instance ->
            instance.group(
                    BiomeSource.CODEC.fieldOf("biome_source").forGetter(DualSeedChunkGenerator::getBiomeSource),
                    NoiseGeneratorSettings.CODEC.fieldOf("settings").forGetter(DualSeedChunkGenerator::generatorSettings),
                    // 世界创建界面填的两个种子。留空 = 未指定，走「存档种子 / 派生」的默认逻辑。
                    Codec.LONG.optionalFieldOf("seed_a").forGetter(DualSeedChunkGenerator::seedA),
                    Codec.LONG.optionalFieldOf("seed_b").forGetter(DualSeedChunkGenerator::seedB)
            ).apply(instance, DualSeedChunkGenerator::new));

    private final Holder<NoiseGeneratorSettings> settings;

    private Optional<Long> seedA;

    private Optional<Long> seedB;

    private final NoiseBasedChunkGenerator delegateA;

    private final NoiseBasedChunkGenerator delegateB;

    private long levelSeed;

    @Nullable
    private volatile RandomStates randomStates;

    public DualSeedChunkGenerator(BiomeSource biomeSource, Holder<NoiseGeneratorSettings> settings) {
        this(biomeSource, settings, Optional.empty(), Optional.empty());
    }

    public DualSeedChunkGenerator(BiomeSource biomeSource, Holder<NoiseGeneratorSettings> settings,
                                  Optional<Long> seedA, Optional<Long> seedB) {
        super(biomeSource);
        this.settings = settings;
        this.seedA = seedA;
        this.seedB = seedB;
        this.delegateA = new NoiseBasedChunkGenerator(biomeSource, settings);
        this.delegateB = new NoiseBasedChunkGenerator(biomeSource, settings);
    }

    public Optional<Long> seedA() {
        return this.seedA;
    }

    public Optional<Long> seedB() {
        return this.seedB;
    }

    public boolean hasSeedB() {
        return this.seedB.isPresent();
    }

    public void pinSeedB(long value) {
        this.seedB = Optional.of(value);
    }

    public RandomStates requireStates() {
        RandomStates local = this.randomStates;
        if (local == null) {
            local = states(null);
        }
        if (local == null) {
            throw new IllegalStateException("双种子状态尚未初始化（RegistryAccess 未就绪）");
        }
        return local;
    }

    public Holder<NoiseGeneratorSettings> generatorSettings() {
        return this.settings;
    }

    public long levelSeed() {
        return this.levelSeed;
    }

    public long worldSeedFor(int chunkX, int chunkZ) {
        RandomStates local = this.randomStates;
        if (local == null) {
            return this.levelSeed;
        }
        return local.isGroupA(chunkX, chunkZ)
                ? local.seedPair().seedA()
                : local.seedPair().seedB();
    }

    @Override
    public ChunkGeneratorStructureState createState(HolderLookup<StructureSet> structureSets,
                                                    RandomState randomState,
                                                    long levelSeed) {
        this.levelSeed = levelSeed;
        pinRandomSeedB();

        states(randomState);

        return super.createState(structureSets, randomState, levelSeed);
    }

    private void pinRandomSeedB() {
        if (!DualSeedConfig.seedBUnspecified(this.seedB.orElse(null))) {
            return;
        }
        long generated = DualSeedConfig.resolve(this.levelSeed, this.seedA.orElse(null), null).seedB();
        pinSeedB(generated);
        UselessThings.LOGGER.info(
                "[DualSeed] 未指定种子 B，已随机生成 B={} 并固定进存档（随 level.dat 持久化，重启不再变化）",
                generated);
    }

    private RandomStates states(RandomState fallback) {
        RandomStates local = this.randomStates;
        if (local != null) {
            return local;
        }
        synchronized (this) {
            local = this.randomStates;
            if (local == null) {
                local = DualSeedStates.createDelegates(
                        this.levelSeed, this.delegateA, this.delegateB, this.seedA, this.seedB);
                if (local == null) {
                    return null;
                }
                this.randomStates = local;
            }
        }
        return local;
    }

    private RandomState stateFor(int chunkX, int chunkZ, RandomState fallback) {
        RandomStates local = states(fallback);
        return local == null ? fallback : local.forChunk(chunkX, chunkZ);
    }

    private NoiseBasedChunkGenerator delegate() {
        return this.delegateA;
    }

    @Override
    protected Codec<? extends ChunkGenerator> codec() {
        return CODEC;
    }

    @Override
    public CompletableFuture<ChunkAccess> createBiomes(Executor executor, RandomState randomState, Blender blender,
                                                       StructureManager structureManager, ChunkAccess chunk) {
        ChunkPos pos = chunk.getPos();
        return delegate().createBiomes(
                executor, stateFor(pos.x, pos.z, randomState), blender, structureManager, chunk);
    }

    @Override
    public void applyCarvers(WorldGenRegion region, long seed, RandomState randomState, BiomeManager biomeManager,
                             StructureManager structureManager, ChunkAccess chunk, GenerationStep.Carving step) {
        ChunkPos pos = chunk.getPos();
        delegate().applyCarvers(
                region, seed, stateFor(pos.x, pos.z, randomState), biomeManager, structureManager, chunk, step);
    }

    @Override
    public CompletableFuture<ChunkAccess> fillFromNoise(Executor executor, Blender blender, RandomState randomState,
                                                        StructureManager structureManager, ChunkAccess chunk) {
        ChunkPos pos = chunk.getPos();
        return delegate().fillFromNoise(
                executor, blender, stateFor(pos.x, pos.z, randomState), structureManager, chunk);
    }

    @Override
    public void buildSurface(WorldGenRegion region, StructureManager structureManager, RandomState randomState,
                             ChunkAccess chunk) {
        ChunkPos pos = chunk.getPos();
        delegate().buildSurface(
                region, structureManager, stateFor(pos.x, pos.z, randomState), chunk);
    }

    @Override
    public void spawnOriginalMobs(WorldGenRegion region) {
        delegate().spawnOriginalMobs(region);
    }

    @Override
    public void createStructures(RegistryAccess registryAccess,
                                 ChunkGeneratorStructureState structureState,
                                 StructureManager structureManager,
                                 ChunkAccess chunk,
                                 StructureTemplateManager templateManager) {
        ChunkPos chunkPos = chunk.getPos();
        SectionPos sectionPos = SectionPos.bottomOf(chunk);

        RandomStates local = states(structureState.randomState());
        if (local == null) {
            super.createStructures(registryAccess, structureState, structureManager, chunk, templateManager);
            return;
        }

        ChunkGeneratorStructureState owner = local.structureForChunk(chunkPos.x, chunkPos.z);
        RandomState ownerState = local.forChunk(chunkPos.x, chunkPos.z);
        long ownerSeed = owner.getLevelSeed();
        WorldgenRandom random = new WorldgenRandom(new LegacyRandomSource(ownerSeed));

        for (Holder<StructureSet> setHolder : owner.possibleStructureSets()) {
            boolean alreadyStarted = false;
            for (StructureSet.StructureSelectionEntry entry : setHolder.value().structures()) {
                StructureStart existing = structureManager.getStartForStructure(
                        sectionPos, entry.structure().value(), chunk);
                if (existing != null && existing.isValid()) {
                    alreadyStarted = true;
                    break;
                }
            }
            if (alreadyStarted) {
                continue;
            }

            List<StructureSet.StructureSelectionEntry> candidates =
                    new ArrayList<>(setHolder.value().structures());

            while (!candidates.isEmpty()) {
                int totalWeight = 0;
                for (StructureSet.StructureSelectionEntry entry : candidates) {
                    totalWeight += entry.weight();
                }

                int pick = random.nextInt(totalWeight);
                int index = 0;
                for (StructureSet.StructureSelectionEntry entry : candidates) {
                    pick -= entry.weight();
                    if (pick < 0) {
                        break;
                    }
                    index++;
                }

                StructureSet.StructureSelectionEntry picked = candidates.get(index);
                StructurePlacement placement = setHolder.value().placement();

                if (placement.isStructureChunk(owner, chunkPos.x, chunkPos.z)
                        && tryGenerateStructure(picked, structureManager, registryAccess, ownerState,
                        templateManager, ownerSeed, chunk, chunkPos, sectionPos)) {
                    break;
                }

                candidates.remove(index);
            }
        }
    }

    private boolean tryGenerateStructure(StructureSet.StructureSelectionEntry entry,
                                         StructureManager structureManager,
                                         RegistryAccess registryAccess,
                                         RandomState ownerState,
                                         StructureTemplateManager templateManager,
                                         long ownerSeed,
                                         ChunkAccess chunk,
                                         ChunkPos chunkPos,
                                         SectionPos sectionPos) {
        Structure structure = entry.structure().value();

        StructureStart existing = structureManager.getStartForStructure(sectionPos, structure, chunk);
        int references = existing != null ? existing.getReferences() : 0;

        StructureStart start = structure.generate(
                registryAccess,
                this,
                this.biomeSource,
                ownerState,
                templateManager,
                ownerSeed,
                chunkPos,
                references,
                chunk,
                structure.biomes()::contains);

        if (start.isValid()) {
            structureManager.setStartForStructure(sectionPos, structure, start, chunk);
            return true;
        }
        return false;
    }

    @Override
    public int getBaseHeight(int x, int z, Heightmap.Types type, LevelHeightAccessor level, RandomState randomState) {
        int chunkX = SectionPos.blockToSectionCoord(x);
        int chunkZ = SectionPos.blockToSectionCoord(z);
        return delegate().getBaseHeight(
                x, z, type, level, stateFor(chunkX, chunkZ, randomState));
    }

    @Override
    public NoiseColumn getBaseColumn(int x, int z, LevelHeightAccessor level, RandomState randomState) {
        int chunkX = SectionPos.blockToSectionCoord(x);
        int chunkZ = SectionPos.blockToSectionCoord(z);
        return delegate().getBaseColumn(
                x, z, level, stateFor(chunkX, chunkZ, randomState));
    }

    @Override
    public void addDebugScreenInfo(List<String> lines, RandomState randomState, BlockPos pos) {
        int chunkX = SectionPos.blockToSectionCoord(pos.getX());
        int chunkZ = SectionPos.blockToSectionCoord(pos.getZ());

        RandomStates local = states(randomState);
        if (local == null) {
            lines.add(Component.translatable(
                    "message.uselessthings.dualseed.debug_uninitialised").getString());
        } else {
            SeedPair pair = local.seedPair();
            lines.add("DualSeed  A=" + SeedPair.shortSeed(pair.seedA())
                    + "  B=" + SeedPair.shortSeed(pair.seedB()));

            lines.add("DualSeed chunk [" + chunkX + ", " + chunkZ + "] -> "
                    + (local.isGroupA(chunkX, chunkZ) ? "A" : "B"));
        }

        delegate().addDebugScreenInfo(lines, stateFor(chunkX, chunkZ, randomState), pos);
    }

    @Override
    public int getGenDepth() {
        return this.delegateA.getGenDepth();
    }

    @Override
    public int getSeaLevel() {
        return this.delegateA.getSeaLevel();
    }

    @Override
    public int getMinY() {
        return this.delegateA.getMinY();
    }
}

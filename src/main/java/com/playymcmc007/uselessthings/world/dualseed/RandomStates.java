package com.playymcmc007.uselessthings.world.dualseed;

import net.minecraft.world.level.chunk.ChunkGeneratorStructureState;
import net.minecraft.world.level.levelgen.RandomState;

public record RandomStates(RandomState stateA,
                           RandomState stateB,
                           ChunkGeneratorStructureState structureA,
                           ChunkGeneratorStructureState structureB,
                           SeedPair seedPair) {

    public RandomState forChunk(int chunkX, int chunkZ) {
        return Math.floorMod((chunkX + chunkZ), 2) == 0 ? stateA : stateB;
    }

    public ChunkGeneratorStructureState structureForChunk(int chunkX, int chunkZ) {
        return Math.floorMod((chunkX + chunkZ), 2) == 0 ? structureA : structureB;
    }

    public boolean isGroupA(int chunkX, int chunkZ) {
        return Math.floorMod((chunkX + chunkZ), 2) == 0;
    }
}

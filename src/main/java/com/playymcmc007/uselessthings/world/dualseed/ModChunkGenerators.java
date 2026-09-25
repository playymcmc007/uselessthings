package com.playymcmc007.uselessthings.world.dualseed;

import com.playymcmc007.uselessthings.UselessThings;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;
import com.mojang.serialization.Codec;

public final class ModChunkGenerators {

    private ModChunkGenerators() {
    }

    public static final DeferredRegister<Codec<? extends ChunkGenerator>> CHUNK_GENERATORS =
            DeferredRegister.create(Registries.CHUNK_GENERATOR, UselessThings.MODID);

    public static final RegistryObject<Codec<DualSeedChunkGenerator>> DUAL_SEED =
            CHUNK_GENERATORS.register("dual_seed", () -> DualSeedChunkGenerator.CODEC);

    public static void register(IEventBus modEventBus) {
        CHUNK_GENERATORS.register(modEventBus);
    }
}

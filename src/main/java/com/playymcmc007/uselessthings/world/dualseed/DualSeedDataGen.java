package com.playymcmc007.uselessthings.world.dualseed;

import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraftforge.data.event.GatherDataEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import com.playymcmc007.uselessthings.UselessThings;

import java.util.concurrent.CompletableFuture;

@Mod.EventBusSubscriber(modid = UselessThings.MODID, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class DualSeedDataGen {

    private DualSeedDataGen() {
    }

    @SubscribeEvent
    public static void gatherData(GatherDataEvent event) {
        event.getGenerator().addProvider(event.includeServer(),
                new NoopProvider(event.getGenerator().getPackOutput()));
    }

    private record NoopProvider(PackOutput output) implements DataProvider {

        @Override
        public CompletableFuture<?> run(CachedOutput cache) {
            return CompletableFuture.completedFuture(null);
        }

        @Override
        public String getName() {
            return "UselessThings DualSeed (no-op)";
        }
    }
}

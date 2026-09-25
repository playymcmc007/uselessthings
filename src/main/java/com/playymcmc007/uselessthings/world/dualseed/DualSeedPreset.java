package com.playymcmc007.uselessthings.world.dualseed;

import com.playymcmc007.uselessthings.UselessThings;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.levelgen.presets.WorldPreset;

public final class DualSeedPreset {

    private DualSeedPreset() {
    }

    public static final ResourceKey<WorldPreset> KEY = ResourceKey.create(
            Registries.WORLD_PRESET,
            new ResourceLocation(UselessThings.MODID, "dual_seed"));

    public static final Component WARNING =
            Component.translatable("uselessthings.dualseed.preset_warning");
}

package com.playymcmc007.uselessthings.client;

import com.playymcmc007.uselessthings.world.dualseed.DualSeedPreset;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.worldselection.CreateWorldScreen;
import net.minecraft.client.gui.screens.worldselection.PresetEditor;
import net.minecraft.client.gui.screens.worldselection.WorldCreationContext;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class DualSeedPresetEditor implements PresetEditor {

    public static final net.minecraft.resources.ResourceKey<net.minecraft.world.level.levelgen.presets.WorldPreset> DUAL_SEED_PRESET =
            DualSeedPreset.KEY;

    @Override
    public Screen createEditScreen(CreateWorldScreen parent, WorldCreationContext context) {
        ChunkGenerator generator = context.selectedDimensions().overworld();
        return new DualSeedConfigScreen(parent, generator);
    }
}

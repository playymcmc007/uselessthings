package com.playymcmc007.uselessthings.client;

import com.playymcmc007.uselessthings.UselessThings;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterPresetEditorsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = UselessThings.MODID, bus = Mod.EventBusSubscriber.Bus.MOD,
        value = Dist.CLIENT)
public final class DualSeedPresetEditors {

    private DualSeedPresetEditors() {
    }

    @SubscribeEvent
    public static void registerPresetEditors(RegisterPresetEditorsEvent event) {
        event.register(DualSeedPresetEditor.DUAL_SEED_PRESET, new DualSeedPresetEditor());
    }
}

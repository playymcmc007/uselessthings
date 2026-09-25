package com.playymcmc007.uselessthings.sound;

import com.playymcmc007.uselessthings.UselessThings;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModSounds {

    public static final DeferredRegister<SoundEvent> SOUND_EVENTS =
            DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, UselessThings.MODID);

    public static final RegistryObject<SoundEvent> DEEPSEEK_IDLE = register("deepseek_idle");

    public static final RegistryObject<SoundEvent> DEEPSEEK_HURT = register("deepseek_hurt");

    public static final RegistryObject<SoundEvent> DEEPSEEK_DEATH = register("deepseek_death");

    private static RegistryObject<SoundEvent> register(String name) {
        return SOUND_EVENTS.register(name,
                () -> SoundEvent.createVariableRangeEvent(
                        new ResourceLocation(UselessThings.MODID, name)));
    }

    public static void register(IEventBus bus) {
        SOUND_EVENTS.register(bus);
    }
}

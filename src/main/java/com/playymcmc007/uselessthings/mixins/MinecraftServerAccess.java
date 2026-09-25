package com.playymcmc007.uselessthings.mixins;

import net.minecraft.core.LayeredRegistryAccess;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.RegistryLayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(MinecraftServer.class)
public interface MinecraftServerAccess {

    @Mutable
    @Accessor("registries")
    void dualSeed$setRegistries(LayeredRegistryAccess<RegistryLayer> registries);
}

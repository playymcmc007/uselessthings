package com.playymcmc007.uselessthings.mixins;

import com.playymcmc007.uselessthings.world.dualseed.DualSeedChunkGenerator;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.WorldGenRegion;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(WorldGenRegion.class)
public abstract class WorldGenRegionMixin {

    @Shadow
    @Final
    private ServerLevel level;

    @Inject(method = "getSeed", at = @At("HEAD"), cancellable = true)
    private void dualSeed$perSeedWorldSeed(CallbackInfoReturnable<Long> cir) {
        var generator = this.level.getChunkSource().getGenerator();
        if (generator instanceof DualSeedChunkGenerator dual) {
            var center = ((WorldGenRegion) (Object) this).getCenter();
            cir.setReturnValue(dual.worldSeedFor(center.x, center.z));
        }
    }
}

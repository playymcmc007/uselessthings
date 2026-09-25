package com.playymcmc007.uselessthings.mixins;

import com.playymcmc007.uselessthings.world.dualseed.DualSeedLocateRedirect;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.arguments.ResourceOrTagArgument;
import net.minecraft.commands.arguments.ResourceOrTagKeyArgument;
import net.minecraft.server.commands.LocateCommand;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.structure.Structure;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LocateCommand.class)
public class LocateCommandMixin {

    @Inject(method = "locateBiome(Lnet/minecraft/commands/CommandSourceStack;Lnet/minecraft/commands/arguments/ResourceOrTagArgument$Result;)I",
            at = @At("HEAD"), cancellable = true)
    private static void dualSeed$redirectBiome(CommandSourceStack source,
                                               ResourceOrTagArgument.Result<Biome> target,
                                               CallbackInfoReturnable<Integer> cir) {
        Integer handled = DualSeedLocateRedirect.biome(source, target);
        if (handled != null) {
            cir.setReturnValue(handled);
        }
    }

    @Inject(method = "locateStructure(Lnet/minecraft/commands/CommandSourceStack;Lnet/minecraft/commands/arguments/ResourceOrTagKeyArgument$Result;)I",
            at = @At("HEAD"), cancellable = true)
    private static void dualSeed$redirectStructure(CommandSourceStack source,
                                                   ResourceOrTagKeyArgument.Result<Structure> target,
                                                   CallbackInfoReturnable<Integer> cir) {
        Integer handled = DualSeedLocateRedirect.structure(source, target);
        if (handled != null) {
            cir.setReturnValue(handled);
        }
    }

    @Inject(method = "locatePoi(Lnet/minecraft/commands/CommandSourceStack;Lnet/minecraft/commands/arguments/ResourceOrTagArgument$Result;)I",
            at = @At("HEAD"), cancellable = true)
    private static void dualSeed$redirectPoi(CommandSourceStack source,
                                             ResourceOrTagArgument.Result<PoiType> target,
                                             CallbackInfoReturnable<Integer> cir) {
        Integer handled = DualSeedLocateRedirect.poi(source, target);
        if (handled != null) {
            cir.setReturnValue(handled);
        }
    }
}

package com.playymcmc007.uselessthings.mixins;

import com.playymcmc007.uselessthings.world.dualseed.DualSeedPreset;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.worldselection.WorldCreationUiState;
import net.minecraft.core.Holder;
import net.minecraft.world.level.levelgen.presets.WorldPreset;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "net.minecraft.client.gui.screens.worldselection.CreateWorldScreen$WorldTab")
public class CreateWorldScreenMixin {

    @Inject(method = "lambda$new$1(Lnet/minecraft/client/gui/components/CycleButton;Lnet/minecraft/client/gui/screens/worldselection/WorldCreationUiState;)V",
            at = @At("TAIL"))
    private void dualSeed$presetWarning(CycleButton<WorldCreationUiState.WorldTypeEntry> button,
                                        WorldCreationUiState uiState,
                                        CallbackInfo ci) {
        if (dualSeed$isDualSeedPreset(uiState.getWorldType())) {
            button.setTooltip(Tooltip.create(DualSeedPreset.WARNING));
        }
    }

    private static boolean dualSeed$isDualSeedPreset(WorldCreationUiState.WorldTypeEntry entry) {
        if (entry == null) {
            return false;
        }
        Holder<WorldPreset> preset = entry.preset();
        return preset != null
                && preset.unwrapKey().map(key -> key.equals(DualSeedPreset.KEY)).orElse(false);
    }
}

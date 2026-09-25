package com.playymcmc007.uselessthings.world.biome;

import com.playymcmc007.uselessthings.UselessThings;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.SurfaceRules;
import net.minecraft.world.level.levelgen.VerticalAnchor;
import net.minecraft.world.level.levelgen.placement.CaveSurface;
import terrablender.api.SurfaceRuleManager;

public final class ModSurfaceRules {

    private ModSurfaceRules() {
    }

    public static SurfaceRules.RuleSource build() {
        SurfaceRules.RuleSource surface =
                SurfaceRules.ifTrue(SurfaceRules.ON_FLOOR,
                        SurfaceRules.state(Blocks.GRASS_BLOCK.defaultBlockState()));

        SurfaceRules.RuleSource subSurface =
                SurfaceRules.ifTrue(SurfaceRules.stoneDepthCheck(0, false, 3, CaveSurface.FLOOR),
                        SurfaceRules.state(Blocks.DIRT.defaultBlockState()));

        SurfaceRules.RuleSource filler =
                SurfaceRules.ifTrue(SurfaceRules.stoneDepthCheck(0, false, 8, CaveSurface.FLOOR),
                        SurfaceRules.state(Blocks.STONE.defaultBlockState()));

        SurfaceRules.RuleSource bedrockFloor =
                SurfaceRules.ifTrue(
                        SurfaceRules.verticalGradient("bedrock_floor",
                                VerticalAnchor.bottom(), VerticalAnchor.aboveBottom(5)),
                        SurfaceRules.state(Blocks.BEDROCK.defaultBlockState()));

        SurfaceRules.RuleSource deepslate =
                SurfaceRules.ifTrue(
                        SurfaceRules.verticalGradient("deepslate",
                                VerticalAnchor.absolute(0), VerticalAnchor.absolute(8)),
                        SurfaceRules.state(Blocks.DEEPSLATE.defaultBlockState()));

        return SurfaceRules.sequence(bedrockFloor, deepslate, surface, subSurface, filler);
    }

    public static void register() {
        SurfaceRuleManager.addSurfaceRules(
                SurfaceRuleManager.RuleCategory.OVERWORLD,
                UselessThings.MODID,
                build());
    }
}

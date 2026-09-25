package com.playymcmc007.uselessthings.world.dualseed;

import com.playymcmc007.uselessthings.UselessThings;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.arguments.ResourceOrTagArgument;
import net.minecraft.commands.arguments.ResourceOrTagKeyArgument;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.structure.Structure;

import java.util.Optional;

public final class DualSeedLocateRedirect {

    private DualSeedLocateRedirect() {
    }

    public static Integer structure(CommandSourceStack source,
                                    ResourceOrTagKeyArgument.Result<Structure> target) {
        if (!isDualSeed(source)) {
            return null;
        }
        Optional<ResourceKey<Structure>> single = target.unwrap().left();
        if (single.isEmpty()) {
            return unsupported(source, "structure", target.asPrintable());
        }
        return redirect(source, "dualseed structure " + single.get().location());
    }

    public static Integer biome(CommandSourceStack source,
                                ResourceOrTagArgument.Result<Biome> target) {
        if (!isDualSeed(source)) {
            return null;
        }
        Optional<Holder.Reference<Biome>> single = target.unwrap().left();
        if (single.isEmpty()) {
            return unsupported(source, "biome", target.asPrintable());
        }
        return redirect(source, "dualseed biome " + single.get().key().location());
    }

    public static Integer poi(CommandSourceStack source,
                              ResourceOrTagArgument.Result<PoiType> target) {
        if (!isDualSeed(source)) {
            return null;
        }
        Optional<Holder.Reference<PoiType>> single = target.unwrap().left();
        if (single.isEmpty()) {
            return unsupported(source, "poi", target.asPrintable());
        }
        return redirect(source, "dualseed poi " + single.get().key().location());
    }

    private static boolean isDualSeed(CommandSourceStack source) {
        return source.getLevel().getChunkSource().getGenerator() instanceof DualSeedChunkGenerator;
    }

    private static int unsupported(CommandSourceStack source, String kind, String printable) {
        source.sendFailure(Component.literal(String.format(
                        "双种子世界：原版 /locate 按单一存档种子做全局查询，结果不可用，已拦截。"
                                + "但 %s 是标签（%s），/dualseed %s 只接受具体 ID —— 请指定其中一个再试。",
                        kind, printable, kind))
                .withStyle(ChatFormatting.YELLOW));
        return 0;
    }

    private static int redirect(CommandSourceStack source, String command) {
        source.sendSuccess(() -> Component.literal(
                        "双种子世界：原版 /locate 按单一存档种子查询，在逐区块双种子世界里不成立，已转发到 /"
                                + command)
                .withStyle(ChatFormatting.YELLOW), false);
        try {
            source.getServer().getCommands().performPrefixedCommand(source, command);
            return 1;
        } catch (Exception e) {
            UselessThings.LOGGER.error("[DualSeed] 转发 /{} 失败", command, e);
            source.sendFailure(Component.literal("转发到 /" + command + " 失败：" + e));
            return 0;
        }
    }
}

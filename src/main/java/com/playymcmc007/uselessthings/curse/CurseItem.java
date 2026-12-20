package com.playymcmc007.uselessthings.curse;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.List;

/**
 * 矛盾之咒的物品本体。
 * <p>
 * <b>本类刻意不实现任何 Curios 接口</b>。Curios 全部装备规则放在
 * {@link CurseRule}（只在 Curios 存在时才会被类加载），由
 * {@link CurseRegistration} 用 {@code CuriosApi.registerCurio} 挂上来。
 * 这样做的唯一目的是：没有安装 Curios 时，JVM 永远不会去解析任何 Curios 类型，
 * 模组可以照常加载，物品退化为一个没有任何效果的普通饰品。
 * <p>
 * 所有文案都走语言文件（assets/uselessthings/lang/*.json），不在代码里硬编码，
 * 这样翻译和改文案都不需要重新编译。
 */
public class CurseItem extends Item {

    /** 语言文件 key 的前缀。 */
    private static final String KEY = "tooltip.uselessthings.contradiction_curse.";

    public CurseItem() {
        super(new Item.Properties()
                .stacksTo(1)
                .rarity(Rarity.EPIC)
                .fireResistant());
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return true;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level,
                                List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable(KEY + "header")
                .withStyle(ChatFormatting.LIGHT_PURPLE));
        tooltip.add(Component.translatable(KEY + "stat")
                .withStyle(ChatFormatting.RED));
        tooltip.add(Component.translatable(KEY + "damage_taken")
                .withStyle(ChatFormatting.RED));
        tooltip.add(Component.translatable(KEY + "elements")
                .withStyle(ChatFormatting.RED));
        tooltip.add(Component.translatable(KEY + "food")
                .withStyle(ChatFormatting.RED));
        tooltip.add(Component.translatable(KEY + "food2")
                .withStyle(ChatFormatting.RED));
        tooltip.add(Component.translatable(KEY + "sleep")
                .withStyle(ChatFormatting.RED));
        tooltip.add(Component.translatable(KEY + "buffs")
                .withStyle(ChatFormatting.RED));
        tooltip.add(Component.translatable(KEY + "taming")
                .withStyle(ChatFormatting.RED));
        tooltip.add(Component.translatable(KEY + "hostility")
                .withStyle(ChatFormatting.RED));
        tooltip.add(Component.literal(""));
        tooltip.add(Component.translatable(KEY + "locked")
                .withStyle(ChatFormatting.DARK_PURPLE));
        tooltip.add(Component.translatable(KEY + "stacking")
                .withStyle(ChatFormatting.DARK_GRAY));
        super.appendHoverText(stack, level, tooltip, flag);
    }
}

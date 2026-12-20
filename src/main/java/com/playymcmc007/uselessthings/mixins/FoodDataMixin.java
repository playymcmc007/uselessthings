package com.playymcmc007.uselessthings.mixins;

import com.playymcmc007.uselessthings.curse.CurseManager;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodData;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * 矛盾之咒的食物规则，全部只作用于被诅咒玩家：
 * 1. 移除"饱食度 >= 18 时每 4 秒恢复 1 点生命"的慢速自然回血分支；
 * 2. 进食最多把饱食度提升至 10；已超过 10 时仅增加饱和度。
 */
@Mixin(FoodData.class)
public abstract class FoodDataMixin {

    @ModifyConstant(method = "tick", constant = @Constant(intValue = 18))
    private int uselessThings$disableSlowNaturalRegen(int original, Player player) {
        // 抬高到 21，超过饱食度上限 20，该分支对被诅咒玩家永不成立
        return CurseManager.isActive(player) ? 21 : original;
    }

    @Redirect(
            method = "eat(Lnet/minecraft/world/item/Item;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/entity/LivingEntity;)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/food/FoodData;eat(IF)V")
    )
    private void uselessThings$capFoodEating(FoodData food, int nutrition, float saturationModifier,
                                             Item item, ItemStack stack, LivingEntity entity) {
        if (!(entity instanceof Player player) || !CurseManager.isActive(player)) {
            food.eat(nutrition, saturationModifier);
            return;
        }

        int oldFoodLevel = food.getFoodLevel();
        // 只有进食受到 10 点上限约束；原值已超过 10 时保持原值，绝不向下压。
        int newFoodLevel = oldFoodLevel > 10
                ? oldFoodLevel
                : Math.min(oldFoodLevel + nutrition, 10);
        food.setFoodLevel(newFoodLevel);
        // 即使饱食度没有增加，食物提供的饱和度仍按原版公式正常结算。
        food.setSaturation(Math.min(
                food.getSaturationLevel() + nutrition * saturationModifier * 2.0F,
                newFoodLevel));
    }
}

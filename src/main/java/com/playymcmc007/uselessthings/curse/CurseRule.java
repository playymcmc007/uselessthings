package com.playymcmc007.uselessthings.curse;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.type.capability.ICurio;
import top.theillusivec4.curios.api.type.capability.ICurioItem;

/**
 * 矛盾之咒的 Curios 装备规则。
 * <p>
 * <b>这是本模组唯一实现 Curios 接口的类。</b>只有在 Curios 已加载时，
 * {@link CurseRegistration} 才会去引用并实例化它；Curios 缺席时本类永不被类加载，
 * 因此不会出现 {@code NoClassDefFoundError}。
 * <p>
 * 效果本体全部在 {@link CurseManager} 里，本类只负责"装备生命周期 + 不可摘除"这一层。
 */
public class CurseRule implements ICurioItem {

    @Override
    public boolean canEquip(SlotContext slotContext, ItemStack stack) {
        return true;
    }

    /**
     * 除非玩家处于创造模式（命令移除同样不经过这里），否则不允许摘下。
     * 这是第一道闸门；绕过它强行摘除的处置在 {@link CurseManager}。
     */
    @Override
    public boolean canUnequip(SlotContext slotContext, ItemStack stack) {
        if (slotContext.entity() instanceof Player player) {
            return player.isCreative();
        }
        // 非玩家佩戴者无从判定创造模式，一律锁死
        return false;
    }

    /** 是否允许右键自动戴上。 */
    @Override
    public boolean canEquipFromUse(SlotContext slotContext, ItemStack stack) {
        return true;
    }

    /** 佩戴时立即刷新诅咒状态，不必等下一个检测周期。 */
    @Override
    public void onEquip(SlotContext slotContext, ItemStack prevStack, ItemStack stack) {
        if (slotContext.entity() instanceof Player player && !player.level().isClientSide) {
            CurseManager.refresh(player);
        }
    }

    /** 摘下时立即刷新，合法摘除要立刻解除全部效果。 */
    @Override
    public void onUnequip(SlotContext slotContext, ItemStack newStack, ItemStack stack) {
        if (slotContext.entity() instanceof Player player && !player.level().isClientSide) {
            CurseManager.refresh(player);
        }
    }

    @Override
    public void curioTick(SlotContext slotContext, ItemStack stack) {
        // 全部效果逻辑集中在 CurseManager 的服务器 tick 里
        if (slotContext.entity() instanceof Player player && !player.level().isClientSide) {
            CurseManager.refresh(player);
        }
    }

    /** 死亡时不掉落，诅咒跟着玩家走；复活后由 CurseManager 重新补发。 */
    @Override
    public ICurio.DropRule getDropRule(SlotContext slotContext, DamageSource source,
                                       int lootingLevel, boolean recentlyHit, ItemStack stack) {
        return ICurio.DropRule.ALWAYS_KEEP;
    }
}

package com.playymcmc007.uselessthings.curse;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.items.IItemHandlerModifiable;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.SlotResult;
import top.theillusivec4.curios.api.type.capability.ICuriosItemHandler;
import top.theillusivec4.curios.api.type.inventory.ICurioStacksHandler;

import java.util.ArrayList;
import java.util.List;

/**
 * 矛盾之咒与 Curios API 之间的唯一接触面。
 * <p>
 * Curios 是非必要前置：所有入口都必须先过 {@link #isCuriosLoaded()}，
 * 只有返回 true 时才会触及 Curios 的类符号，因此缺失前置时本模组仍可正常加载。
 * <p>
 * 另一条纪律：读取类方法返回 {@code null} 表示“读不到”，绝不返回 0 冒充“没戴”。
 * 强行摘除的判死逻辑依赖这个区分，否则一次瞬时的 capability 异常就会误杀玩家。
 */
public final class CurseCuriosCompat {

    private CurseCuriosCompat() {
    }

    public static boolean isCuriosLoaded() {
        try {
            return ModList.get() != null && ModList.get().isLoaded("curios");
        } catch (Throwable t) {
            return false;
        }
    }

    private static ICuriosItemHandler handler(Player player) {
        return CuriosApi.getCuriosInventory(player).resolve().orElse(null);
    }

    /**
     * @return 佩戴数量；读不到饰品栏时返回 {@code null}（未知），不要当成 0
     */
    public static Integer countEquippedOrNull(Player player) {
        if (!isCuriosLoaded()) {
            return 0;
        }
        try {
            ICuriosItemHandler inv = handler(player);
            if (inv == null) {
                return null;
            }
            int total = 0;
            List<SlotResult> results = inv.findCurios(stack -> !stack.isEmpty());
            for (SlotResult result : results) {
                if (result.stack().getItem() instanceof CurseItem) {
                    total++;
                }
            }
            return total;
        } catch (Throwable t) {
            return null;
        }
    }

    /** 便利包装：读不到时按 0 处理，仅用于不涉及判死的场合。 */
    public static int countEquipped(Player player) {
        Integer count = countEquippedOrNull(player);
        return count == null ? 0 : count;
    }

    /**
     * 只在有空位时把物品塞进饰品栏，返回是否成功。
     * 注意本方法不会顶掉已有饰品，用于“给玩家一枚”的常规场景。
     */
    public static boolean placeIntoFreeSlot(Player player, ItemStack stack) {
        if (!isCuriosLoaded()) {
            return false;
        }
        try {
            ICuriosItemHandler inv = handler(player);
            if (inv == null) {
                return false;
            }
            for (String identifier : CuriosApi.getPlayerSlots(player).keySet()) {
                ICurioStacksHandler stacksHandler = inv.getStacksHandler(identifier).orElse(null);
                if (stacksHandler == null) {
                    continue;
                }
                IItemHandlerModifiable stacks = stacksHandler.getStacks();
                for (int index = 0; index < stacks.getSlots(); index++) {
                    if (!stacks.getStackInSlot(index).isEmpty()) {
                        continue;
                    }
                    if (!CuriosApi.isStackValid(new SlotContext(identifier, player, index, false, true), stack)) {
                        continue;
                    }
                    stacks.setStackInSlot(index, stack);
                    return true;
                }
            }
            return false;
        } catch (Throwable t) {
            return false;
        }
    }

    /**
     * 强行把物品装备进饰品栏：没有空位就顶掉第一个可用的已有饰品，
     * 被顶掉的饰品会尽量退回玩家背包，避免被吞掉。
     */
    /**
     * 把物品强行塞进饰品栏：先找空位，没有空位才顶掉<b>别的物品</b>。
     * <p>
     * 旧实现有个会导致物品丢失的缺陷：它总是从第一个可用槽开始扫描，
     * 于是往同一个槽里放第 2 枚同名饰品时，会把第 1 枚顶出来；而
     * {@code previous.getItem() != stack.getItem()} 因为两者同名而为 false，
     * 被顶出来的第 1 枚既不退回背包也不归还原位，<b>直接消失</b>。
     * 多枚叠加时必然丢件。
     * <p>
     * 现在分两步：第一轮只填空位，第二轮才顶替，并且<b>绝不顶掉同名物品</b>
     * （同名的一律跳过，交给调用方的空位轮次处理）。
     *
     * @param avoidItem 不允许被顶掉的物品（通常是本物品自身），可为 null
     */
    public static boolean forceEquip(Player player, ItemStack stack, Item avoidItem) {
        if (!isCuriosLoaded()) {
            return false;
        }
        try {
            ICuriosItemHandler inv = handler(player);
            if (inv == null) {
                return false;
            }
            // 第一轮：空位
            if (fillSlot(player, inv, stack, true, avoidItem)) {
                return true;
            }
            // 第二轮：顶替非同名物品，被顶下的退回背包
            return fillSlot(player, inv, stack, false, avoidItem);
        } catch (Throwable t) {
            return false;
        }
    }

    private static boolean fillSlot(Player player, ICuriosItemHandler inv, ItemStack stack,
                                    boolean emptyOnly, Item avoidItem) {
        for (String identifier : CuriosApi.getPlayerSlots(player).keySet()) {
            ICurioStacksHandler stacksHandler = inv.getStacksHandler(identifier).orElse(null);
            if (stacksHandler == null) {
                continue;
            }
            IItemHandlerModifiable stacks = stacksHandler.getStacks();
            for (int index = 0; index < stacks.getSlots(); index++) {
                if (!CuriosApi.isStackValid(
                        new SlotContext(identifier, player, index, false, true), stack)) {
                    continue;
                }
                ItemStack previous = stacks.getStackInSlot(index);
                if (emptyOnly) {
                    if (previous.isEmpty()) {
                        stacks.setStackInSlot(index, stack);
                        return true;
                    }
                    continue;
                }
                // 顶替轮：空位已被上一轮找过，这里跳过空位与同名物品
                if (previous.isEmpty()) {
                    continue;
                }
                if (avoidItem != null && previous.getItem() == avoidItem) {
                    continue;
                }
                // 先把旧的挪走，挪不动就放弃这个槽，绝不能凭空吞掉
                stacks.setStackInSlot(index, ItemStack.EMPTY);
                if (!player.getInventory().add(previous)) {
                    stacks.setStackInSlot(index, previous);
                    continue;
                }
                stacks.setStackInSlot(index, stack);
                return true;
            }
        }
        return false;
    }

    /**
     * 取出所有已装备的矛盾之咒，并记下它们各自所在的槽位。
     * <p>
     * 用于死亡复活时"原位归还"：把每枚放回它原来佩戴的那个槽，
     * 而不是随便找个空位戴上。
     *
     * @return 按发现顺序排列的（槽位, 物品）对；读不到时返回空列表
     */
    public static List<EquippedCurse> findEquippedCurses(Player player, Item curse) {
        if (!isCuriosLoaded()) {
            return List.of();
        }
        try {
            ICuriosItemHandler inv = handler(player);
            if (inv == null) {
                return List.of();
            }
            List<EquippedCurse> found = new ArrayList<>();
            for (SlotResult result : inv.findCurios(stack -> stack.getItem() == curse)) {
                SlotContext context = result.slotContext();
                found.add(new EquippedCurse(
                        new CurseSlot(context.identifier(), context.index()),
                        result.stack().copy()));
            }
            return found;
        } catch (Throwable t) {
            return List.of();
        }
    }

    /**
     * 把物品放回指定的槽位。
     * <p>
     * 该槽被别的饰品占着时，先把占位者退回背包，退不下就放弃（绝不吞掉它），
     * 返回 false 交给调用方决定后备方案。
     */
    public static boolean equipAt(Player player, CurseSlot slot, ItemStack stack, Item avoidItem) {
        if (!isCuriosLoaded()) {
            return false;
        }
        try {
            ICuriosItemHandler inv = handler(player);
            if (inv == null) {
                return false;
            }
            ICurioStacksHandler stacksHandler =
                    inv.getStacksHandler(slot.identifier()).orElse(null);
            if (stacksHandler == null) {
                return false;
            }
            IItemHandlerModifiable stacks = stacksHandler.getStacks();
            if (slot.index() < 0 || slot.index() >= stacks.getSlots()) {
                return false;
            }
            if (!CuriosApi.isStackValid(
                    new SlotContext(slot.identifier(), player, slot.index(), false, true), stack)) {
                return false;
            }
            ItemStack previous = stacks.getStackInSlot(slot.index());
            if (previous.isEmpty()) {
                stacks.setStackInSlot(slot.index(), stack);
                return true;
            }
            // 同种物品占位说明这里已经有一枚了，不要再塞第二枚
            if (avoidItem != null && previous.getItem() == avoidItem) {
                return false;
            }
            stacks.setStackInSlot(slot.index(), ItemStack.EMPTY);
            if (!player.getInventory().add(previous)) {
                stacks.setStackInSlot(slot.index(), previous);
                return false;
            }
            stacks.setStackInSlot(slot.index(), stack);
            return true;
        } catch (Throwable t) {
            return false;
        }
    }

    /** 已装备的诅咒：它在哪、以及那件物品本身。 */
    public record EquippedCurse(CurseSlot slot, ItemStack stack) {
    }

    /**
     * 只清掉饰品栏里的矛盾之咒，其余饰品原样保留。
     * 早期实现会把整个饰品栏清空，那样每次复活都会吞掉玩家的戒指项链，属于严重数据损失。
     *
     * @return 被清掉的数量
     */
    public static int clearCurseStacks(Player player, Item curse) {
        if (!isCuriosLoaded()) {
            return 0;
        }
        try {
            ICuriosItemHandler inv = handler(player);
            if (inv == null) {
                return 0;
            }
            int cleared = 0;
            IItemHandlerModifiable equipped = inv.getEquippedCurios();
            for (int i = 0; i < equipped.getSlots(); i++) {
                if (equipped.getStackInSlot(i).getItem() == curse) {
                    equipped.setStackInSlot(i, ItemStack.EMPTY);
                    cleared++;
                }
            }
            return cleared;
        } catch (Throwable t) {
            return 0;
        }
    }
}

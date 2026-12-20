package com.playymcmc007.uselessthings.event;

import com.playymcmc007.uselessthings.ModItems;
import com.playymcmc007.uselessthings.UselessThings;
import com.playymcmc007.uselessthings.entity.DeepSeekEntity;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.animal.Dolphin;
import net.minecraft.world.entity.animal.axolotl.Axolotl;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import javax.annotation.Nullable;

/**
 * DeepSeek 变形：沿用原有的材料条件——主手持有羽毛、背包里至少有 3 根羽毛和 1 个矿车时，
 * 对成年 DeepSeek 右键会消耗这些材料，DeepSeek 原地变成一只蓝色美西螈（50%）或一只海豚（50%），
 * 同时按原机制给予一个「骑自行车的鹈鹕」。
 *
 * <p>条件不满足时直接放行，不取消事件、不消耗材料，也不改变 DeepSeek 的任何状态。</p>
 *
 * <p>用 {@link PlayerInteractEvent.EntityInteract} 而不是给羽毛加行为，是为了不改动原版物品；
 * 事件在实体交互之前触发，取消后就不会再走 {@code DeepSeekEntity#mobInteract} 的小麦喂养分支。</p>
 */
@Mod.EventBusSubscriber(modid = UselessThings.MODID)
public class DeepSeekTransformHandler {

    /** 蓝色美西螈与海豚各占一半。 */
    private static final double AXOLOTL_CHANCE = 0.5D;

    /** 与旧机制一致：每次交互消耗 3 根羽毛和 1 个矿车，且主手必须拿着羽毛。 */
    private static final int REQUIRED_FEATHERS = 3;
    private static final int REQUIRED_MINECARTS = 1;

    @SubscribeEvent
    public static void onEntityInteract(PlayerInteractEvent.EntityInteract event) {
        // 只认主手，避免左右手各触发一次。
        if (event.getHand() != InteractionHand.MAIN_HAND) {
            return;
        }
        if (!(event.getTarget() instanceof DeepSeekEntity deepSeek)) {
            return;
        }
        // 只接受成年体，幼年体保持原有喂养/成长行为。
        if (deepSeek.isBaby()) {
            return;
        }

        Player player = event.getEntity();
        Level level = event.getLevel();
        // 恢复旧条件：主手必须是羽毛。
        if (!player.getItemInHand(InteractionHand.MAIN_HAND).is(Items.FEATHER)) {
            return;
        }
        // 恢复旧条件：背包（含副手与快捷栏）里羽毛至少 3 根、矿车至少 1 个（矿车按堆叠数量计）。
        if (!hasEnough(player, Items.FEATHER, REQUIRED_FEATHERS)
                || !hasEnough(player, Items.MINECART, REQUIRED_MINECARTS)) {
            return;
        }

        // 服务端负责判定、消耗与生成；客户端只同步成功结果，避免重复预测。
        if (level instanceof ServerLevel server) {
            // 只有真正转化成功才扣材料、发奖励：若两个目标实体都无法创建，玩家不白损失。
            if (transform(server, deepSeek, player)) {
                consume(player, Items.FEATHER, REQUIRED_FEATHERS);
                consume(player, Items.MINECART, REQUIRED_MINECARTS);
                // 掉落位置取 DeepSeek 消失时的坐标；deepSeek 已被移除，但坐标字段仍可读。
                dropPelicanBicycle(server, deepSeek.getX(), deepSeek.getY(), deepSeek.getZ());
            }
        }

        event.setCancellationResult(InteractionResult.sidedSuccess(level.isClientSide));
        event.setCanceled(true);
    }

    /**
     * 在 DeepSeek 原地生成替换实体并移除 DeepSeek；返回是否成功。
     */
    private static boolean transform(ServerLevel level, DeepSeekEntity deepSeek, Player player) {
        double x = deepSeek.getX();
        double y = deepSeek.getY();
        double z = deepSeek.getZ();
        float yaw = deepSeek.getYRot();

        // 使用世界随机源，50% 蓝色美西螈 / 50% 海豚。
        boolean axolotlChosen = level.getRandom().nextDouble() < AXOLOTL_CHANCE;
        Mob replacement = spawnReplacement(level, axolotlChosen);
        if (replacement == null) {
            // 极端情况（例如数据包禁用了该实体）：保底为另一半，避免 DeepSeek 白白消失。
            replacement = spawnReplacement(level, !axolotlChosen);
        }
        if (replacement == null) {
            return false;
        }

        replacement.moveTo(x, y, z, yaw, 0.0F);
        // 保持被反应过的个体永久存在，避免它因距离过远而被自然清除。
        replacement.setPersistenceRequired();
        // 原版转化流程：先结算生成数据，再加入世界。
        replacement.finalizeSpawn(level, level.getCurrentDifficultyAt(replacement.blockPosition()),
                MobSpawnType.CONVERSION, null, null);
        // Axolotl.finalizeSpawn 会随机覆盖 Variant，所以必须在它之后强制钉成蓝色变体。
        if (replacement instanceof Axolotl axolotl) {
            axolotl.setVariant(Axolotl.Variant.BLUE);
        }
        if (!level.addFreshEntity(replacement)) {
            // 添加失败则不入世，并把 DeepSeek 留着，不让玩家白点。
            replacement.discard();
            return false;
        }

        // 先确保替换实体已生成，再移除 DeepSeek；discard 不触发死亡音效与战利品。
        deepSeek.discard();

        level.sendParticles(ParticleTypes.POOF, x, y + 0.6D, z,
                28, 0.45D, 0.45D, 0.45D, 0.03D);
        level.sendParticles(ParticleTypes.CLOUD, x, y + 0.9D, z,
                16, 0.35D, 0.3D, 0.35D, 0.02D);
        player.playSound(SoundEvents.FIREWORK_ROCKET_LAUNCH, 0.8F, 1.2F);
        player.displayClientMessage(
                Component.translatable("message.uselessthings.deepseek_transformed",
                        replacement.getDisplayName()), true);
        return true;
    }

    /** 奖励：直接在 DeepSeek 消失的位置掉出一个鹈鹕自行车，不放进玩家背包。 */
    private static void dropPelicanBicycle(ServerLevel level, double x, double y, double z) {
        ItemEntity reward = new ItemEntity(level, x, y + 0.5D, z,
                new ItemStack(ModItems.PELICAN_BICYCLE.get()));
        // 轻微向上/随机初速度，避免物品卡在方块里或与转化特效重叠。
        reward.setDeltaMovement((level.random.nextDouble() - 0.5D) * 0.2D, 0.25D,
                (level.random.nextDouble() - 0.5D) * 0.2D);
        reward.setDefaultPickUpDelay();
        level.addFreshEntity(reward);
    }

    @Nullable
    private static Mob spawnReplacement(ServerLevel level, boolean axolotlChosen) {
        if (axolotlChosen) {
            return EntityType.AXOLOTL.create(level);
        }
        return EntityType.DOLPHIN.create(level);
    }

    /** 统计背包内某种物品的总数量，达到要求即返回。 */
    private static boolean hasEnough(Player player, Item item, int required) {
        int found = 0;
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack stack = player.getInventory().getItem(i);
            if (stack.is(item)) {
                found += stack.getCount();
                if (found >= required) {
                    return true;
                }
            }
        }
        return false;
    }

    /** 按旧机制从背包扣除指定数量，扣完通知客户端刷新。 */
    private static void consume(Player player, Item item, int amount) {
        int left = amount;
        for (int i = 0; i < player.getInventory().getContainerSize() && left > 0; i++) {
            ItemStack stack = player.getInventory().getItem(i);
            if (stack.is(item)) {
                int take = Math.min(left, stack.getCount());
                stack.shrink(take);
                left -= take;
            }
        }
        player.getInventory().setChanged();
    }
}

package com.playymcmc007.uselessthings.curse;

import com.playymcmc007.uselessthings.ModItems;
import com.playymcmc007.uselessthings.UselessThings;
import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterials;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingChangeTargetEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.living.MobEffectEvent;
import net.minecraft.world.level.block.BedBlock;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.entity.player.PlayerWakeUpEvent;
import net.minecraftforge.event.entity.player.SleepingTimeCheckEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.registries.ForgeRegistries;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

/**
 * 矛盾之咒的全部效果实现，服务端权威。
 * <p>
 * 1. 自身攻击力减半；2. 造成伤害减半；3. 无法睡觉；4. 三日不眠暴毙；
 * 5. 白天常燃；6. 夜晚常冻；7. 正面增益转为十分钟随机负面；
 * 8. 防御力减半；9. 承受伤害三倍；10. 无法驯服生物；
 * 11. 能伤人的生物皆与玩家敌对；12. 不可摘除，强行摘除判死并补发新品。
 * <p>
 * 其中 1 / 2 / 7 / 8 / 9 随佩戴数量叠加。
 */
public final class CurseManager {

    /** 三个游戏日 = 3 × 24000 刻。 */
    private static final long SLEEP_DEBT_THRESHOLD = 72_000L;
    /** 佩戴数量与属性的刷新周期。 */
    private static final int STATE_INTERVAL = 20;
    /** 宠物清除与索敌的刷新周期。 */
    private static final int SCAN_INTERVAL = 40;
    /** 转化为负面效果后的持续时间：10 分钟。 */
    private static final int DEBUFF_DURATION = 12_000;

    private static final int FLAG_BURNING = 1;
    private static final int FLAG_FROZEN = 2;

    private static final String NBT_LAST_SLEEP = "uselessthings_curse_last_sleep";
    private static final String NBT_SLEEP_TRACKED = "uselessthings_curse_sleep_tracked";

    /**
     * 仅用于"三日不眠暴毙"与"强行摘除判死"。
     * 着火与冰冻是<b>状态</b>，伤害由原版自己结算，不需要自定义伤害类型。
     */
    private static final ResourceKey<DamageType> DAMAGE_STARVATION = ResourceKey.create(
            Registries.DAMAGE_TYPE, new ResourceLocation(UselessThings.MODID, "curse_starvation"));

    /** 佩戴数量，用于各项叠加计算。 */
    private static final Map<UUID, Integer> EQUIPPED = new HashMap<>();
    /** 用于 HUD / 调试的状态图标位。 */
    private static final Map<UUID, Integer> FLAGS = new HashMap<>();
    /** 强行摘除后在复活时补发的数量。 */
    private static final Map<UUID, Integer> PENDING_RESPAWN = new HashMap<>();
    /** 强行摘除 / 死亡时记下的原始槽位，复活时原位归还。 */
    private static final Map<UUID, List<CurseSlot>> PENDING_SLOTS = new HashMap<>();
    /**
     * 最近一次核对周期读到的槽位快照。
     * <p>
     * 死亡瞬间的实时读取有可能失败（Curios 读死者饰品栏前要先 revive，
     * 依赖事件执行顺序），这时用上一周期的快照兜底，保证原位归还仍然可用。
     */
    private static final Map<UUID, List<CurseSlot>> LAST_KNOWN_SLOTS = new HashMap<>();
    /** 正在被本模组自己清空 / 补发饰品的玩家，用于区分合法摘除与强行摘除。 */
    private static final Set<UUID> INTERNAL_REMOVE = new HashSet<>();

    /** 防止“禁止增益 → 施加负面”递归触发自身。 */
    private static boolean applyingConvertedDebuff = false;

    private CurseManager() {
    }

    public static void register() {
        MinecraftForge.EVENT_BUS.register(CurseManager.class);
    }

    // ==================================================================
    // 供 CurseItem 调用
    // ==================================================================

    public static boolean isActive(Player player) {
        return count(player) > 0;
    }

    public static int count(Player player) {
        Integer value = EQUIPPED.get(player.getUUID());
        return value == null ? 0 : value;
    }

    /** 佩戴数量即叠加倍数：1 / 2 / 7 / 8 / 9 均以此为指数。 */
    public static int curseStacks(Player player) {
        return count(player);
    }

    /** 立即重新统计佩戴数量，装备与卸下时调用。 */
    public static void refresh(Player player) {
        if (player.level().isClientSide) {
            return;
        }
        applyCount(player, CurseCuriosCompat.countEquipped(player));
    }

    // ==================================================================
    // 服务端 tick
    // ==================================================================

    @SubscribeEvent
    public static void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        MinecraftServer server = event.getServer();
        if (server == null) {
            return;
        }
        for (ServerLevel level : server.getAllLevels()) {
            for (Player player : level.players()) {
                tickPlayer(player);
            }
        }
    }

    private static void tickPlayer(Player player) {
        UUID id = player.getUUID();
        long now = player.level().getGameTime();

        int stacks = count(player);
        // 每周期向 Curios 重新核对一次真实佩戴数，结果直接用于本刻的判定，
        // 不再走 applyCount 短路，否则摘除动作恰逢核对周期时会被误判为合法
        if (now % STATE_INTERVAL == 0) {
            Detected detected = detect(player, stacks);
            if (detected.removed()) {
                punishForcedRemoval(player, stacks, detected.equippedNow());
                return;
            }
            applyCount(player, detected.equippedNow());
            stacks = detected.equippedNow();
            // 顺手刷新槽位快照：死亡时若实时读取失败，用它兜底做原位归还
            if (stacks > 0) {
                LAST_KNOWN_SLOTS.put(id, slotsOf(player));
            }
        }

        if (stacks <= 0) {
            stripAttributes(player);
            FLAGS.remove(id);
            return;
        }

        int flags = 0;
        applyAttributes(player, stacks);

        // 3. 无法睡觉：万一人已经躺下，立刻拽起来。
        //    注意本方法是"戴着才有"的分支 —— 上面 stacks <= 0 时已经 return，
        //    所以没戴饰品的玩家绝不会走到这里，睡觉流程与原版完全一致。
        if (player.isSleeping()) {
            player.stopSleeping();
            denySleep(player);
        }

        // 4. 三个游戏日不睡即暴毙
        if (checkSleepDeath(player, now)) {
            return;
        }

        // 5 / 6. 白天常燃、夜晚常冻。
        //
        // 这里只负责"维持状态"，绝不自己算伤害——原版会替我们算：
        //   着火：每 20 刻 1 点火焰伤害
        //   冰冻：TicksFrozen 达到阈值后每 40 刻 1 点冰冻伤害
        // 早期版本在状态之外又手写了一套扣血，等于把伤害翻倍，而且绕过了原版
        // 的伤害管线（不吃无敌帧、不吃抗性提升），纯属多余，已移除。
        //
        // "常驻"的含义是"熄灭/解冻后下一刻立刻恢复"，而不是无视原版手段：
        // 水与雨依然能灭火，皮革护甲依然能免疫冰冻——两者都与原版一致。
        boolean day = isDaytime(player);
        if (day) {
            flags |= FLAG_BURNING;
            if (!player.fireImmune()) {
                player.setRemainingFireTicks(Math.max(player.getRemainingFireTicks(), 200));
            }
        } else if (canBeFrozen(player)) {
            flags |= FLAG_FROZEN;
            // 补足到冰冻伤害阈值，让原版的冰冻索敌与伤害判定自然生效
            player.setTicksFrozen(Math.max(player.getTicksRequiredToFreeze(), 200));
        } else if (player.getTicksFrozen() > 0) {
            // 火焰与岩浆会立即完全消除冰冻（原版规则），
            // 这里刻意不重新补上，否则白天着火时会出现"燃烧的冰雕"这种自相矛盾的状态
            player.setTicksFrozen(0);
        }
        FLAGS.put(id, flags);

        // 10 与 11 共用同一趟实体遍历，避免每个周期扫两遍全世界实体
        if (now % SCAN_INTERVAL == 0) {
            maintainWorldInteraction(player);
        }
    }
    /**
     * 核对一次佩戴状态。
     *
     * @param removed      是否发生了非本模组主动的摘除
     * @param equippedNow  当前（或摘除前最后一次已知的）佩戴数量
     */
    private record Detected(boolean removed, int equippedNow) {
    }

    private static Detected detect(Player player, int knownStacks) {
        UUID id = player.getUUID();
        Integer probe;
        try {
            probe = CurseCuriosCompat.countEquippedOrNull(player);
        } catch (Throwable t) {
            probe = null;
        }
        if (probe == null) {
            // 读不到就当没变化，绝不能把“未知”当成“已摘除”而误杀
            return new Detected(false, knownStacks);
        }
        if (probe < knownStacks && !INTERNAL_REMOVE.contains(id) && !player.isDeadOrDying()) {
            return new Detected(true, probe);
        }
        return new Detected(false, probe);
    }

    private static boolean isDaytime(Player player) {
        try {
            return player.level().isDay();
        } catch (Throwable t) {
            // 固定时间的维度（下界 / 末地）回退到主世界时间
            if (player.level() instanceof ServerLevel serverLevel
                    && serverLevel.getServer() != null) {
                return serverLevel.getServer().overworld().isDay();
            }
            return true;
        }
    }

    /**
     * 能否被冰冻，与原版细雪的判定对齐（Minecraft Wiki「冰冻」）：
     * <ul>
     *     <li>不能是 {@code freeze_immune_entity_types} 标签内的生物（雪傀儡、北极熊、流浪者等）</li>
     *     <li><b>装备了任意一件皮革盔甲的生物不会被细雪冰冻</b> —— 皮革是原版的耐寒材料</li>
     * </ul>
     * 这是本模组自己实现的判定：原版 {@code Entity#canFreeze()} 只查标签，
     * Forge 的 {@code IForgeEntity} 也没有冰冻扩展点，皮革那一层只能自己写。
     */
    private static boolean canBeFrozen(Player player) {
        return player.canFreeze() && !wearsLeather(player);
    }

    /** 任意一件皮革护甲即可御寒，与细雪的"任意皮革盔甲"规则一致。 */
    private static boolean wearsLeather(Player player) {
        for (EquipmentSlot slot : LEATHER_SLOTS) {
            if (player.getItemBySlot(slot).getItem() instanceof ArmorItem armor
                    && armor.getMaterial() == ArmorMaterials.LEATHER) {
                return true;
            }
        }
        return false;
    }

    private static final EquipmentSlot[] LEATHER_SLOTS = {
            EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET
    };

    private static void applyCount(Player player, int newCount) {
        UUID id = player.getUUID();
        Integer old = EQUIPPED.get(id);
        int previous = old == null ? 0 : old;
        if (previous == newCount) {
            return;
        }
        EQUIPPED.put(id, newCount);
        if (newCount <= 0) {
            // 诅咒完全脱离：立刻归还全部属性。
            // 这里直接对齐修饰符状态，不依赖任何记账表，避免"记账说摘了、属性还留着"。
            stripAttributes(player);
            PENDING_RESPAWN.remove(id);
            if (previous > 0) {
                player.displayClientMessage(Component.translatable("message.uselessthings.curse.removed")
                        .withStyle(ChatFormatting.GRAY), false);
            }
        } else if (previous <= 0) {
            player.displayClientMessage(Component.translatable("message.uselessthings.curse.applied")
                    .withStyle(ChatFormatting.DARK_PURPLE, ChatFormatting.BOLD), false);
        } else if (newCount > previous) {
            player.displayClientMessage(Component.translatable("message.uselessthings.curse.stacked", newCount)
                    .withStyle(ChatFormatting.DARK_PURPLE, ChatFormatting.BOLD), false);
        }
    }

    // ==================================================================
    // 1 / 2 / 8. 属性类效果（可叠加）
    // ==================================================================

    /** 9 的叠加结果：承受伤害 ×3^n。 */
    public static float damageTakenMultiplier(int stacks) {
        if (stacks <= 0) {
            return 1.0F;
        }
        return (float) Math.pow(3.0D, stacks);
    }

    /**
     * 需求 2 的叠加结果：<b>命中之后</b>落到生物身上的伤害 ×0.5^n。
     * <p>
     * 这是<b>第二层</b>减伤，与 {@link #applyAttributes} 里的攻击力乘算（第一层）
     * 是两处独立逻辑，会叠乘。空手普通一击的链路：
     * <pre>
     *   1.0（原版空手基准）
     *     × 0.5^n   ← 第一层：自身攻击力（ATTACK_DAMAGE 属性）
     *     × 蓄力系数 × 暴击倍率
     *     × 0.5^n   ← 第二层：本方法，命中后减伤
     * </pre>
     * 1 枚诅咒、蓄满、不暴击 = 1.0 × 0.5 × 1.0 × 0.5 = 0.25。
     */
    public static float damageDealtMultiplier(int stacks) {
        if (stacks <= 0) {
            return 1.0F;
        }
        return (float) Math.pow(0.5D, stacks);
    }

    private static void applyAttributes(Player player, int stacks) {
        // 1. 自身攻击力 ×0.5^n（乘算，不是减固定值）。
        //    必须乘算：加法 −0.5 只在空手（基准 1.0）时看着像"减半"，
        //    拿铁剑（+5）时 6.0→5.5 只减了 8%，拿武器这条效果就废了。
        //    乘算则对任何基准都成立：空手 0.5、铁剑 3.0、下界合金剑 4.0。
        //
        //    注意这一层和第 2 层是两处独立逻辑，会叠乘：
        //      第 1 层 = 自身攻击力减半（本方法，改的是"打出去的力量"）
        //      第 2 层 = 命中后伤害再减半（onLivingHurt，改的是"落到生物身上的伤害"）
        //    合起来空手普通一击 = 1.0 × 0.5 × 0.5 = 0.25。
        syncModifier(player, Attributes.ATTACK_DAMAGE, stacks, -0.5D * stacks,
                AttributeModifier.Operation.MULTIPLY_TOTAL);
        // 8. 防御力：同样按乘算扣掉 50% × 叠加数，护甲值整体减半而非直接归零。
        syncModifier(player, Attributes.ARMOR, stacks, -0.5D * stacks,
                AttributeModifier.Operation.MULTIPLY_TOTAL);
    }

    /**
     * 彻底归还诅咒占用过的属性。摘下诅咒、非法摘除判死、玩家下线都会走这里。
     */
    private static void stripAttributes(Player player) {
        syncModifier(player, Attributes.ATTACK_DAMAGE, 0, 0.0D,
                AttributeModifier.Operation.MULTIPLY_TOTAL);
        syncModifier(player, Attributes.ARMOR, 0, 0.0D,
                AttributeModifier.Operation.MULTIPLY_TOTAL);
    }

    /**
     * 把某个属性上的诅咒修饰符<b>对齐</b>到目标状态。
     * <p>
     * 关键设计：每个属性只用<b>一个固定 UUID</b>，不随叠加数变化。
     * 早期版本把叠加数编进 UUID，于是"摘除时算出的 UUID"和"当初施加的 UUID"
     * 只要有一处对不上，修饰符就会永久残留在玩家身上——玩家摘下诅咒后攻击力
     * 依然只有一半，且再也不会复原。
     * <p>
     * 现在改成每周期都拿 {@code getModifier(uuid)} 核对真实状态，任何不一致
     * （数量变了、被别的模组清了、残留了旧值）都会在本方法里被纠正，
     * 不依赖"摘除事件一定被调用过"这个前提。
     */
    private static void syncModifier(Player player, Attribute attribute, int stacks,
                                     double amount, AttributeModifier.Operation operation) {
        AttributeInstance instance = player.getAttribute(attribute);
        if (instance == null) {
            return;
        }
        UUID uuid = modifierUuid(attribute);
        AttributeModifier existing = instance.getModifier(uuid);

        if (stacks <= 0) {
            if (existing != null) {
                instance.removeModifier(existing);
            }
            return;
        }
        // 已经在位且数值一致 → 什么都不做，避免每周期重建导致属性抖动
        if (existing != null
                && existing.getOperation() == operation
                && existing.getAmount() == amount) {
            return;
        }
        if (existing != null) {
            instance.removeModifier(existing);
        }
        instance.addTransientModifier(new AttributeModifier(
                uuid, "contradiction_curse", amount, operation));
    }

    /** 每个属性一个固定 UUID，与叠加数无关。 */
    private static UUID modifierUuid(Attribute attribute) {
        String key = "uselessthings.contradiction_curse." + attributeKey(attribute);
        return UUID.nameUUIDFromBytes(key.getBytes(StandardCharsets.UTF_8));
    }

    private static String attributeKey(Attribute attribute) {
        ResourceLocation id = ForgeRegistries.ATTRIBUTES.getKey(attribute);
        return id == null ? "unknown" : id.getPath();
    }

    // ==================================================================
    // 2 / 9. 承受与造成伤害
    // ==================================================================

    @SubscribeEvent
    public static void onLivingHurt(LivingHurtEvent event) {
        DamageSource source = event.getSource();
        Entity attacker = source.getEntity();

        // 2. 被诅咒的玩家造成的伤害减半（×0.5^n）——在受害者一侧判定，
        //    无论打的是生物还是玩家都成立
        if (attacker instanceof Player dealer && dealer != event.getEntity()
                && !dealer.level().isClientSide) {
            int dealerStacks = count(dealer);
            if (dealerStacks > 0) {
                event.setAmount(event.getAmount() * damageDealtMultiplier(dealerStacks));
            }
        }

        if (!(event.getEntity() instanceof Player victim) || victim.level().isClientSide) {
            return;
        }
        int stacks = count(victim);
        if (stacks <= 0) {
            return;
        }
        // 9. 承受的任何来源伤害 ×3^n
        // 注意：原版结算的着火 / 冰冻伤害同样走这里，一并被放大——这正是需求所要的，
        // 不要为它们开豁免。真正由本模组判死的伤害走 setHealth(0) + die()，
        // 根本不经过 LivingHurtEvent，不需要在这里特判。
        event.setAmount(event.getAmount() * damageTakenMultiplier(stacks));
    }

    // ==================================================================
    // 7. 正面增益一律转化为十分钟随机负面
    // ==================================================================

    @SubscribeEvent
    public static void onPotionApplicable(MobEffectEvent.Applicable event) {
        if (applyingConvertedDebuff) {
            return;
        }
        if (!(event.getEntity() instanceof Player player) || player.level().isClientSide) {
            return;
        }
        MobEffectInstance instance = event.getEffectInstance();
        if (instance == null || instance.getEffect().getCategory() != MobEffectCategory.BENEFICIAL) {
            return;
        }
        int stacks = count(player);
        if (stacks <= 0) {
            return;
        }
        event.setResult(Event.Result.DENY);
        List<MobEffect> pool = harmfulPool();
        try {
            applyingConvertedDebuff = true;
            for (int i = 0; i < stacks; i++) {
                MobEffect debuff = pool.get(ThreadLocalRandom.current().nextInt(pool.size()));
                strengthenDebuff(player, debuff);
            }
        } finally {
            applyingConvertedDebuff = false;
        }
        player.displayClientMessage(Component.translatable("message.uselessthings.curse.buff_converted")
                .withStyle(ChatFormatting.DARK_PURPLE), true);
    }

    private static void strengthenDebuff(Player player, MobEffect debuff) {
        MobEffectInstance existing = player.getEffect(debuff);
        if (existing == null) {
            player.addEffect(new MobEffectInstance(debuff, DEBUFF_DURATION, 0, false, true));
            return;
        }
        // 叠加：时长取更久者，等级 +1，上限 IV 以免数值彻底失控
        player.addEffect(new MobEffectInstance(debuff,
                Math.max(existing.getDuration(), DEBUFF_DURATION),
                Math.min(3, existing.getAmplifier() + 1), false, true));
    }

    private static List<MobEffect> harmfulPool() {
        List<MobEffect> pool = new ArrayList<>();
        pool.add(MobEffects.MOVEMENT_SLOWDOWN);
        pool.add(MobEffects.DIG_SLOWDOWN);
        pool.add(MobEffects.CONFUSION);
        pool.add(MobEffects.BLINDNESS);
        pool.add(MobEffects.HUNGER);
        pool.add(MobEffects.WEAKNESS);
        pool.add(MobEffects.POISON);
        pool.add(MobEffects.WITHER);
        pool.add(MobEffects.UNLUCK);
        pool.add(MobEffects.DARKNESS);
        pool.add(MobEffects.LEVITATION);
        return pool;
    }

    // ==================================================================
    // 3 / 4. 睡眠
    // ==================================================================

    /**
     * 阻止入睡的<b>主闸门</b>：直接取消玩家对床的右键交互。
     * <p>
     * 为什么不用 {@code PlayerSleepInBedEvent} + {@code setResult(NOT_POSSIBLE_NOW)}：
     * 那条路径会让原版把 {@code block.minecraft.bed.no_sleep} 的文案甩到聊天栏，
     * 而且原版那句在中文里是误导性的（玩家会以为是有怪物，或被要求等到晚上），
     * 与我们真正的理由"矛盾之咒"完全无关。原版文案是硬编码的 lang key，
     * 除非用资源包覆盖，否则改不掉；所以这里改成干脆不让交互发生，
     * 这样原版根本没机会显示任何提示，只会看到我们自己的文案。
     * <p>
     * 副作用：与入睡同时发生的"设置重生点"也会一并被阻止。
     * 这本来就是原行为——原版在时间检查通过之前就已经返回失败，
     * 重生点同样不会被设置。
     */
    @SubscribeEvent
    public static void onRightClickBed(PlayerInteractEvent.RightClickBlock event) {
        Player player = event.getEntity();
        if (player.level().isClientSide || count(player) <= 0) {
            return;
        }
        if (!(event.getLevel().getBlockState(event.getPos()).getBlock()
                instanceof BedBlock)) {
            return;
        }
        event.setCanceled(true);
        denySleep(player);
    }

    /**
     * 兜底闸门：拒绝"现在是睡觉时间"。
     * <p>
     * 万一有人绕过右键交互（插件直接让玩家入睡、别的模组自己调 startSleeping），
     * 这道检查会让<b>已经躺下</b>的玩家立刻被唤醒。
     * 它只返回布尔值、不产生任何原版文案，所以不会带来上面那个误导提示问题。
     */
    @SubscribeEvent
    public static void onSleepingTimeCheck(SleepingTimeCheckEvent event) {
        Player player = event.getEntity();
        if (player.level().isClientSide || count(player) <= 0) {
            return;
        }
        event.setResult(Event.Result.DENY);
    }

    /** 统一的自定义提示，取代原版那两句误导文案。三处拦截共用这一处文案。 */
    private static void denySleep(Player player) {
        player.displayClientMessage(Component.translatable("message.uselessthings.curse.deny_sleep")
                .withStyle(ChatFormatting.DARK_PURPLE), true);
    }

    @SubscribeEvent
    public static void onWakeUp(PlayerWakeUpEvent event) {
        Player player = event.getEntity();
        if (player.level().isClientSide) {
            return;
        }
        // 只有真正睡到天亮才算休息过：被打断、被唤醒、或戴咒时起身都不重置
        if (count(player) > 0 || event.wakeImmediately() || !event.updateLevel()) {
            return;
        }
        CompoundTag data = player.getPersistentData();
        data.putLong(NBT_LAST_SLEEP, player.level().getGameTime());
        data.putBoolean(NBT_SLEEP_TRACKED, true);
    }

    /**
     * @return true 表示玩家已因不眠暴毙，本刻不再继续处理。
     * <p>
     * 计时只在真正睡过一觉后归零（见 {@link #onWakeUp}）。死亡不算睡觉，
     * 所以戴上矛盾之咒后只要一直没能入睡，三个游戏日一到必定暴毙，且无法靠刷死亡规避。
     */
    private static boolean checkSleepDeath(Player player, long now) {
        if (player.isDeadOrDying() || player.isCreative() || player.isSpectator()) {
            return false;
        }
        CompoundTag data = player.getPersistentData();
        if (!data.getBoolean(NBT_SLEEP_TRACKED)) {
            // 首次统计：从现在开始起算，避免老存档一进游戏就暴毙
            data.putLong(NBT_LAST_SLEEP, now);
            data.putBoolean(NBT_SLEEP_TRACKED, true);
            return false;
        }
        if (now - data.getLong(NBT_LAST_SLEEP) < SLEEP_DEBT_THRESHOLD) {
            return false;
        }
        player.displayClientMessage(Component.translatable("message.uselessthings.curse.death_sleepless")
                .withStyle(ChatFormatting.DARK_RED, ChatFormatting.BOLD), false);
        kill(player, DAMAGE_STARVATION);
        // 不重置计时：死亡不是休息，戴咒者复活后依旧在债务里
        return true;
    }

    // ==================================================================
    // 10. 无法驯服生物
    // ==================================================================

    @SubscribeEvent
    public static void onEntityInteract(PlayerInteractEvent.EntityInteract event) {
        Player player = event.getEntity();
        if (player.level().isClientSide || count(player) <= 0) {
            return;
        }
        if (isTamable(event.getTarget())) {
            event.setCanceled(true);
            player.displayClientMessage(Component.translatable("message.uselessthings.curse.deny_tame")
                    .withStyle(ChatFormatting.DARK_PURPLE), true);
        }
    }

    private static boolean isTamable(Entity entity) {
        return entity instanceof TamableAnimal || entity instanceof AbstractHorse;
    }

    /** 已有宠物：解除驯服关系，让它自行离弃。 */
    private static void stripOwnedPet(Player player, Entity entity, boolean[] anyStripped) {
        if (!(entity instanceof LivingEntity living) || living == player) {
            return;
        }
        boolean owned = false;
        if (living instanceof TamableAnimal tamable) {
            owned = tamable.isTame() && tamable.isOwnedBy(player);
            if (owned) {
                tamable.setTame(false);
                tamable.setOwnerUUID(null);
            }
        } else if (living instanceof AbstractHorse horse) {
            // AbstractHorse 没有 isOwnedBy，只能按 OwnerUUID 比对
            owned = horse.isTamed() && player.getUUID().equals(horse.getOwnerUUID());
            if (owned) {
                horse.setTamed(false);
                horse.setOwnerUUID(null);
            }
        }
        if (owned) {
            anyStripped[0] = true;
        }
    }

    // ==================================================================
    // 11. 任何能伤人的生物都对玩家敌对
    // ==================================================================

    @SubscribeEvent
    public static void onLivingChangeTarget(LivingChangeTargetEvent event) {
        LivingEntity attacker = event.getEntity();
        if (attacker.level().isClientSide || countIfPlayer(attacker) > 0) {
            return;
        }
        if (!isHostileCapable(attacker)) {
            return;
        }
        if (event.getNewTarget() instanceof Player current && count(current) > 0) {
            return;
        }
        Player victim = nearestCursedPlayer(attacker, attacker.level());
        if (victim != null) {
            event.setNewTarget(victim);
        }
    }

    private static int countIfPlayer(LivingEntity entity) {
        return entity instanceof Player player ? count(player) : 0;
    }

    /**
     * “带有伤害能力的生物”：敌对怪物，或任何非玩家的 {@link Mob}（狼、铁傀儡等中立单位也在此列）。
     * 牛羊之类没有攻击目标的 Mob 会被赋上目标但永远不会真的动手，属于可接受的近似。
     */
    private static boolean isHostileCapable(LivingEntity entity) {
        return !(entity instanceof Player) && (entity instanceof Enemy || entity instanceof Mob);
    }

    /** 10 与 11 合并成同一趟实体遍历：清宠物 + 强制索敌。 */
    private static void maintainWorldInteraction(Player player) {
        boolean[] anyStripped = new boolean[1];
        for (Entity entity : allEntities(player.level())) {
            stripOwnedPet(player, entity, anyStripped);
            if (!(entity instanceof Mob mob) || !isHostileCapable(mob)) {
                continue;
            }
            double distance = mob.distanceToSqr(player);
            LivingEntity current = mob.getTarget();
            // 已经有别的目标：只有当那个目标也是被诅咒的玩家、或者距离太远时才抢过来
            if (current != null && current != player && countIfPlayer(current) > 0) {
                if (mob.distanceToSqr(current) <= 128.0D * 128.0D) {
                    continue;
                }
            }
            if (current != player && distance <= 64.0D * 64.0D) {
                mob.setTarget(player);
            }
        }
        if (anyStripped[0]) {
            player.displayClientMessage(Component.translatable("message.uselessthings.curse.pets_left")
                    .withStyle(ChatFormatting.DARK_PURPLE), true);
        }
    }

    private static Player nearestCursedPlayer(Entity from, Level level) {
        if (!(level instanceof ServerLevel serverLevel)) {
            return null;
        }
        Player best = null;
        double bestDistance = Double.MAX_VALUE;
        for (Player candidate : serverLevel.players()) {
            if (count(candidate) <= 0) {
                continue;
            }
            double distance = candidate.distanceToSqr(from);
            if (distance < bestDistance) {
                bestDistance = distance;
                best = candidate;
            }
        }
        return bestDistance <= 128.0D * 128.0D ? best : null;
    }

    // ==================================================================
    // 12. 不可摘除 / 强行摘除判死并补发
    // ==================================================================

    /**
     * 处置一次非法的强行摘除：判死，并记下复活后要补发的数量。
     * 创造模式与命令属于合法豁免——它们会先把佩戴数降到 0 并清掉记账，
     * 于是下一周期 {@link #count} 已经是 0，根本走不到这里。
     */
    private static void punishForcedRemoval(Player player, int previousCount, int equippedNow) {
        UUID id = player.getUUID();
        EQUIPPED.put(id, 0);
        stripAttributes(player);
        FLAGS.remove(id);
        PENDING_RESPAWN.put(id, previousCount);
        // 强行摘除时物品已经被拿走了，无从得知它原本在哪个槽，
        // 所以清掉槽位记录，补发时退化为"找任意可用饰品栏"。
        // （正常死亡那条路径会记下槽位，能原位归还。）
        PENDING_SLOTS.remove(id);
        player.displayClientMessage(Component.translatable("message.uselessthings.curse.punish_removal")
                .withStyle(ChatFormatting.DARK_RED, ChatFormatting.BOLD), false);
        kill(player, DAMAGE_STARVATION);
    }

    /**
     * 死亡时记下每枚诅咒所在的槽位，供复活时原位归还。
     * <p>
     * 用 {@code EventPriority.LOWEST} 是<b>必须的</b>：Curios 自己的
     * {@code CuriosEventHandler#playerClone} 也要监听这个事件，它内部会先
     * {@code oldPlayer.revive()} 才能读到死者的饰品栏。若我们在它之前执行，
     * 读到的槽位信息就是空的，原位归还直接退化成"随便找个空位"。
     * 同为默认优先级时执行顺序不确定，所以显式降到最低，确保跑在 Curios 之后。
     */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onClone(PlayerEvent.Clone event) {
        Player original = event.getOriginal();
        Player player = event.getEntity();
        // 直接数真实佩戴数，不信缓存：EQUIPPED 是每 20 刻才刷新的，
        // 玩家可能在两次刷新之间死亡，缓存值会偏小
        int realCount = CurseCuriosCompat.countEquipped(original);
        int cached = count(original);
        int stacks = Math.max(realCount, cached);
        List<CurseSlot> slots = slotsOf(original);
        if (slots.isEmpty()) {
            // 实时读取失败（Curios 读死者饰品栏前要先 revive，依赖事件执行顺序），
            // 用上一周期的快照兜底 —— 没有它原位归还就会退化成"随便找个空位"
            List<CurseSlot> cachedSlots = LAST_KNOWN_SLOTS.get(original.getUUID());
            if (cachedSlots != null && !cachedSlots.isEmpty()) {
                slots = new ArrayList<>(cachedSlots);
            }
            UselessThings.LOGGER.info(
                    "[Curse] death: live slot read returned empty, using snapshot {}",
                    describeSlots(slots));
        }
        if (stacks > 0) {
            PENDING_RESPAWN.put(player.getUUID(), stacks);
            PENDING_SLOTS.put(player.getUUID(), slots);
        }
        UselessThings.LOGGER.info(
                "[Curse] death: realCurios={} cached={} -> pending={} slots={}",
                realCount, cached, stacks, describeSlots(slots));
        // 注意：不眠计时不因死亡重置 —— 死亡不是睡觉。
        // 计时会在玩家真正睡过一觉后才归零（CurseManager#onWakeUp）。
    }

    /** 记下玩家当前每枚诅咒所在的槽位。 */
    private static List<CurseSlot> slotsOf(Player player) {
        List<CurseSlot> slots = new ArrayList<>();
        for (CurseCuriosCompat.EquippedCurse equipped
                : CurseCuriosCompat.findEquippedCurses(player, ModItems.CONTRADICTION_CURSE.get())) {
            slots.add(equipped.slot());
        }
        return slots;
    }

    private static String describeSlots(List<CurseSlot> slots) {
        if (slots.isEmpty()) {
            return "[]";
        }
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < slots.size(); i++) {
            if (i > 0) {
                sb.append(", ");
            }
            sb.append(slots.get(i).identifier()).append('#').append(slots.get(i).index());
        }
        return sb.append(']').toString();
    }

    /** 复活后清掉遗留的旧咒并补发全新的，数量与死亡时一致（至少一枚）。 */
    @SubscribeEvent
    public static void onPlayerRespawn(PlayerEvent.PlayerRespawnEvent event) {
        reanchor(event.getEntity());
    }

    @SubscribeEvent
    public static void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        Player player = event.getEntity();
        if (player.level().isClientSide) {
            return;
        }
        // 登录时先无条件对齐一次属性：
        // 旧版本把叠加数编进修饰符 UUID，导致摘除后攻击力永久停在 0.5。
        // 这里用固定 UUID 重新对齐，等于把历史残留一并清掉——
        // 受影响的存档进游戏即自愈，不需要玩家做任何事。
        EQUIPPED.remove(player.getUUID());
        stripAttributes(player);
        applyCount(player, CurseCuriosCompat.countEquipped(player));
        PENDING_RESPAWN.remove(player.getUUID());
        PENDING_SLOTS.remove(player.getUUID());
    }

    @SubscribeEvent
    public static void onChangedDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        Player player = event.getEntity();
        if (!player.level().isClientSide) {
            applyCount(player, CurseCuriosCompat.countEquipped(player));
        }
    }

    /** 玩家离线：清掉全部以 UUID 为键的临时状态，避免长时间运行下无限增长。 */
    @SubscribeEvent
    public static void onPlayerLoggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        Player player = event.getEntity();
        UUID id = player.getUUID();
        EQUIPPED.remove(id);
        FLAGS.remove(id);
        INTERNAL_REMOVE.remove(id);
        LAST_KNOWN_SLOTS.remove(id);
        // PENDING_RESPAWN / PENDING_SLOTS 必须留到复活时用，不能在这里清。
        // 属性修饰符是 transient 的，会随实体下线消失，不需要在这里处理。
    }

    private static void reanchor(Player player) {
        if (player.level().isClientSide) {
            return;
        }
        UUID id = player.getUUID();
        Integer pending = PENDING_RESPAWN.remove(id);
        List<CurseSlot> wantedSlots = PENDING_SLOTS.remove(id);
        int target = pending == null ? 0 : pending;
        int hasCurseNow = CurseCuriosCompat.countEquipped(player);
        if (target <= 0 && hasCurseNow <= 0) {
            return;
        }
        int wanted = Math.max(Math.max(target, hasCurseNow), 1);
        if (wantedSlots == null) {
            wantedSlots = List.of();
        }

        INTERNAL_REMOVE.add(id);
        try {
            // 先把身上（饰品栏 + 背包）现有的矛盾之咒全部收走，稍后统一补发，
            // 避免旧的和新补的一起留在身上越积越多
            CurseCuriosCompat.clearCurseStacks(player, ModItems.CONTRADICTION_CURSE.get());
            int hadInBackpack = 0;
            for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
                if (player.getInventory().getItem(i).getItem() == ModItems.CONTRADICTION_CURSE.get()) {
                    player.getInventory().setItem(i, ItemStack.EMPTY);
                    hadInBackpack++;
                }
            }

            // 补发。顺序很重要：
            //   1) 先按死亡时记下的槽位原位归还 —— 这才是预期行为
            //   2) 原槽位不可用（被别的饰品占了且退不下背包、槽位被插件改没了）才找空位
            //   3) 最后才顶替别的饰品
            //   4) 饰品栏实在放不下，退到背包（不算"佩戴中"，但至少不丢）
            int placed = 0;
            int restored = 0;
            for (int i = 0; i < wanted; i++) {
                ItemStack fresh = new ItemStack(ModItems.CONTRADICTION_CURSE.get());
                boolean done = false;

                if (i < wantedSlots.size()) {
                    CurseSlot slot = wantedSlots.get(i);
                    if (CurseCuriosCompat.equipAt(
                            player, slot, fresh, ModItems.CONTRADICTION_CURSE.get())) {
                        restored++;
                        done = true;
                    }
                }
                if (!done && CurseCuriosCompat.placeIntoFreeSlot(player, fresh)) {
                    done = true;
                }
                if (!done && CurseCuriosCompat.forceEquip(
                        player, fresh, ModItems.CONTRADICTION_CURSE.get())) {
                    done = true;
                }
                if (!done && player.getInventory().add(fresh)) {
                    done = true;
                }
                if (done) {
                    placed++;
                }
            }

            int equippedNow = CurseCuriosCompat.countEquipped(player);
            // 打印"目标槽位 vs 实际落点"，两者不一致就说明原位归还没有真正生效
            List<CurseSlot> actualSlots =
                    slotsOf(player);
            UselessThings.LOGGER.info(
                    "[Curse] respawn: pending={} hasCurseNow={} hadInBackpack={} wanted={} "
                            + "placed={} restoredToSameSlot={} equipped={} targetSlots={} actualSlots={}",
                    target, hasCurseNow, hadInBackpack, wanted, placed, restored,
                    equippedNow, describeSlots(wantedSlots), describeSlots(actualSlots));

            if (placed > 0) {
                player.displayClientMessage(Component.translatable("message.uselessthings.curse.reanchored")
                        .withStyle(ChatFormatting.DARK_PURPLE, ChatFormatting.BOLD), false);
            }
            applyCount(player, equippedNow);
        } finally {
            INTERNAL_REMOVE.remove(id);
        }
    }

    // ==================================================================
    // 工具方法
    // ==================================================================

    /** 强行判死。加害者为空，死亡消息走通用变体，绝不显示成"被自己打死"。 */
    private static void kill(Player player, ResourceKey<DamageType> type) {
        DamageSource source = damageSource(player, type);
        player.setHealth(0.0F);
        player.die(source);
        UselessThings.LOGGER.debug("Curse of Contradiction killed {}",
                player.getGameProfile() == null ? "unknown" : player.getGameProfile().getName());
    }

    /**
     * 1.20.1 里 {@code DamageSources#source} 是私有的（Forge 只把它开放给 mixin 数据包注册），
     * 自定义伤害类型必须自己用注册表里的 Holder 构造 DamageSource。
     * <p>
     * 这里刻意不传加害者/直接来源：本诅咒的伤害全部来自物件本身，而不是某个生物，
     * 传玩家进去会让死亡消息变成"在与自己战斗时……"。
     */
    private static DamageSource damageSource(Player player, ResourceKey<DamageType> type) {
        if (player.level() instanceof ServerLevel serverLevel) {
            var holder = serverLevel.registryAccess()
                    .registryOrThrow(Registries.DAMAGE_TYPE)
                    .getHolder(type)
                    .orElse(null);
            if (holder != null) {
                return new DamageSource(holder, null, null);
            }
        }
        // 注册表尚未就绪时退化为普通魔法伤害，保证判死逻辑不会静默失效
        return player.damageSources().magic();
    }

    private static Iterable<Entity> allEntities(Level level) {
        if (level instanceof ServerLevel serverLevel) {
            return serverLevel.getAllEntities();
        }
        return Collections.emptyList();
    }
}

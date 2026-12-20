package com.playymcmc007.uselessthings.world.dualseed;

import com.playymcmc007.uselessthings.UselessThings;
import net.minecraft.network.chat.Component;
import net.minecraft.util.RandomSource;

import javax.annotation.Nullable;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class DualSeedConfig {

    private DualSeedConfig() {
    }

    /**
     * 取某个种子来源标签在当前语言下的纯文本。
     * <p>
     * 这里刻意要求传入<b>完整 key</b>而不是短名再拼前缀：
     * 拼出来的 key 无法被静态扫描（tools/_check_lang_keys.py），
     * 漏一个 key 就会在游戏里显示成裸 key 名。
     */
    private static String tr(String fullKey) {
        return Component.translatable(fullKey).getString();
    }

    public static final String FILE_NAME = "config/uselessthings-dualseed.txt";

    private static long cachedStamp = Long.MIN_VALUE;
    private static boolean cachedExists = false;
    private static String cachedA = "";
    private static String cachedB = "";

    private record Raw(String a, String b, String allDimensions) {
    }

    private static Raw readCached() {
        Path path = Path.of(FILE_NAME);
        boolean exists = Files.isRegularFile(path);
        long stamp = Long.MIN_VALUE;
        if (exists) {
            try {
                stamp = Files.getLastModifiedTime(path).toMillis();
            } catch (IOException ignored) {
                stamp = Long.MIN_VALUE;
            }
        }
        if (stamp == cachedStamp && exists == cachedExists) {
            return new Raw(cachedA, cachedB, cachedAllDimensions);
        }

        String a = "";
        String b = "";
        String all = "";
        if (exists) {
            try {
                List<String> lines = Files.readAllLines(path, StandardCharsets.UTF_8);
                for (String raw : lines) {
                    String line = raw.trim();
                    if (line.isEmpty() || line.startsWith("#")) {
                        continue;
                    }
                    int eq = line.indexOf('=');
                    if (eq < 0) {
                        continue;
                    }
                    String key = line.substring(0, eq).trim().toLowerCase();
                    String value = line.substring(eq + 1).trim();
                    if (value.startsWith("\"") && value.endsWith("\"") && value.length() >= 2) {
                        value = value.substring(1, value.length() - 1);
                    }
                    if (key.equals("seed_a")) {
                        a = value;
                    } else if (key.equals("seed_b")) {
                        b = value;
                    } else if (key.equals("all_dimensions")) {
                        all = value;
                    }
                }
            } catch (IOException e) {
                UselessThings.LOGGER.warn("[DualSeed] 读取 {} 失败：{}", FILE_NAME, e.toString());
            }
        }

        cachedStamp = stamp;
        cachedExists = exists;
        cachedA = a;
        cachedB = b;
        cachedAllDimensions = all;
        return new Raw(a, b, all);
    }

    public static boolean allDimensions() {
        String value = readCached().allDimensions();
        if (value.isEmpty()) {
            return true;
        }
        return !value.equalsIgnoreCase("false") && !value.equals("0") && !value.equalsIgnoreCase("no");
    }

    private static String cachedAllDimensions = "";

    private static final Map<Long, Long> RANDOM_SEED_B = new ConcurrentHashMap<>();

    private static final int MAX_CACHED_SEEDS = 256;

    public static long randomSeedB(long levelSeed) {
        Long cached = RANDOM_SEED_B.get(levelSeed);
        if (cached != null) {
            return cached;
        }
        long generated = RandomSource.create().nextLong();
        // 避免随机出 0（0 在部分逻辑里有特殊含义），也避免与 A 撞成同一个值
        if (generated == 0L || generated == levelSeed) {
            generated ^= 0x5DEECE66DL;
        }
        if (RANDOM_SEED_B.size() >= MAX_CACHED_SEEDS) {
            RANDOM_SEED_B.clear();
        }
        RANDOM_SEED_B.put(levelSeed, generated);
        UselessThings.LOGGER.info("[DualSeed] 存档种子 {} 未指定种子 B，已随机生成 B={}",
                levelSeed, generated);
        return generated;
    }

    public static boolean seedBUnspecified(@Nullable Long fromGenerator) {
        return fromGenerator == null && readCached().b().isEmpty();
    }

    public static SeedPair resolve(long levelSeed) {
        return resolve(levelSeed, null, null);
    }

    public static SeedPair resolve(long levelSeed, @Nullable Long fixedSeedA, @Nullable Long fixedSeedB) {
        RandomSource random = RandomSource.create();
        Raw raw = readCached();
        String aText = raw.a();
        String bText = raw.b();

        long a;
        String sourceA;
        if (fixedSeedA != null) {
            a = fixedSeedA;
            sourceA = tr("message.uselessthings.dualseed.source_fixed");
        } else if (!aText.isEmpty()) {
            a = parse(aText, levelSeed, "seed_a", random);
            sourceA = tr("message.uselessthings.dualseed.source_config_a");
        } else {
            a = levelSeed;
            sourceA = tr("message.uselessthings.dualseed.source_level_seed");
        }

        long b;
        String sourceB;
        if (fixedSeedB != null) {
            b = fixedSeedB;
            sourceB = tr("message.uselessthings.dualseed.source_fixed");
        } else if (!bText.isEmpty()) {
            b = parse(bText, levelSeed, "seed_b", random);
            sourceB = tr("message.uselessthings.dualseed.source_config_b");
        } else {
            b = randomSeedB(levelSeed);
            sourceB = tr("message.uselessthings.dualseed.source_random");
        }

        return SeedPair.of(a, b, sourceA + " / " + sourceB);
    }

    static long parse(String text, long fallback, String label, RandomSource random) {
        try {
            return Long.parseLong(text);
        } catch (NumberFormatException ignored) {
        }
        if (text.matches("-?\\d+")) {
            UselessThings.LOGGER.warn("[DualSeed] {} = {} 超出 long 范围，已按字符串种子处理", label, text);
        }
        int hash = text.hashCode();
        if (hash == 0) {
            UselessThings.LOGGER.warn("[DualSeed] {} = \"{}\" 的哈希为 0，已改用随机种子", label, text);
            return random.nextLong();
        }
        return hash;
    }

    private static final String TEMPLATE = """
            # 双种子世界（Dual-Seed World）配置
            #
            # 一套世界由两个种子拼成，按网格交替：
            #   偶数区块列（chunkX + chunkZ 为偶数） -> 种子 A
            #   奇数区块列（chunkX + chunkZ 为奇数） -> 种子 B
            #
            # 种子 A 就是「这个世界的种子」：不填时直接取原版创建界面里
            # 那个种子框的值，所以平时根本不用改这里。
            #
            # 种子 B 是第二套地形。不填时会【随机生成】—— 和原版种子框留空的行为一致：
            # 随机一次，然后记在存档里（写入 level.dat 的 seed_b），
            # 此后每次加载都用同一个 B，不会撕裂世界，也不需要你手动抄下来。
            # 想换一套 B：在创建世界界面选「双种子世界」->「自定义」重新填一个。
            #
            # 优先级：自定义界面 / level.dat 里已存的值 > 本文件 > 随机
            #   （本文件填的值不会被写进 level.dat，所以任何时候改这里都仍然生效）
            #
            # 取值支持任意十进制整数；非数字的文本会按 Minecraft 的
            # 「文本种子」规则转换（String.hashCode）。
            # 修改后需重启服务器 / 重进存档才会生效。

            seed_a=
            seed_b=
            # 是否所有维度都用双种子（默认 true）。
            # 世界预设只能管到主世界；打开这个开关后，服务器启动时会把
            # 其余维度（下界、末地、以及模组自己定义的维度）里所有噪声生成器
            # 也一并包成双种子，这样进哪个维度都是棋盘格交替。
            # 想恢复「只有主世界是双种子」就改成 false。
            all_dimensions=true
            """;

    public static void ensureTemplate() {
        Path path = Path.of(FILE_NAME);
        if (Files.isRegularFile(path) && hasUserSettings(path)) {
            return;
        }
        try {
            Path parent = path.getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
            Files.writeString(path, TEMPLATE, StandardCharsets.UTF_8);
            cachedStamp = Long.MIN_VALUE;
            UselessThings.LOGGER.info("[DualSeed] 已写出配置模板 {}", FILE_NAME);
        } catch (IOException e) {
            UselessThings.LOGGER.warn("[DualSeed] 无法写出配置模板 {}：{}", FILE_NAME, e.toString());
        }
    }

    private static boolean hasUserSettings(Path path) {
        try {
            for (String raw : Files.readAllLines(path, StandardCharsets.UTF_8)) {
                String line = raw.trim();
                if (line.isEmpty() || line.startsWith("#")) {
                    continue;
                }
                int eq = line.indexOf('=');
                if (eq >= 0 && !line.substring(eq + 1).trim().isEmpty()) {
                    return true;
                }
            }
        } catch (IOException e) {
            // 读不出来就当它有设置，宁可不动也不要覆盖用户的东西
            return true;
        }
        return false;
    }
}


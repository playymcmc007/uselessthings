package com.playymcmc007.uselessthings.world.dualseed;

import com.playymcmc007.uselessthings.UselessThings;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.core.QuartPos;
import net.minecraft.core.SectionPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.levelgen.DensityFunction;
import net.minecraft.world.level.levelgen.RandomState;

import javax.annotation.Nullable;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.RejectedExecutionException;

final class DualSeedBiomeScan {

    private DualSeedBiomeScan() {
    }

    private static final int MIN_STEP_BLOCKS = 8;
    private static final int MAX_STEP_BLOCKS = 64;

    private static final int GRID_HALF_WIDTH = 200;

    private static final int VERTICAL_STEP = 32;
    private static final int MAX_VERTICAL_PROBES = 6;
    private static final int LADDER_PROBES = 4;
    private static final int LADDER_DIVISOR = 4;
    private static final int REFERENCE_BLOCK_Y = 64;

    private static final long PROGRESS_INTERVAL_MS = 5_000L;

    private static final long MAX_SCAN_MILLIS = 240_000L;

    private static final ExecutorService WORKER = Executors.newSingleThreadExecutor(task -> {
        Thread thread = new Thread(task, "uselessthings-dualseed-biome-scan");
        thread.setDaemon(true);
        return thread;
    });

    private static final Map<UUID, Job> RUNNING = new ConcurrentHashMap<>();

    static void start(CommandSourceStack source,
                      ServerLevel level,
                      UUID playerId,
                      BlockPos origin,
                      DualSeedChunkGenerator generator,
                      RandomStates states,
                      Biome target,
                      String biomeId,
                      int radius,
                      @Nullable Boolean groupA) {
        LevelHeightAccessor bounds =
                LevelHeightAccessor.create(level.getMinBuildHeight(), level.getHeight());

        Job job = new Job(source, source.getServer(), bounds, generator.getBiomeSource(), states,
                target, biomeId, origin, radius, groupA);

        Job previous = RUNNING.put(playerId, job);
        if (previous != null) {
            previous.cancelled = true;
        }

        source.sendSuccess(() -> Component.translatable(
                        "message.uselessthings.dualseed.biome_start",
                        biomeId, radius, radius * 16, groupLabel(groupA),
                        previous != null
                                ? Component.translatable(
                                        "message.uselessthings.dualseed.biome_previous_cancelled")
                                        .getString()
                                : "")
                .withStyle(ChatFormatting.GRAY), false);

        try {
            WORKER.execute(() -> {
                try {
                    job.run();
                } finally {
                    RUNNING.remove(playerId, job);
                }
            });
        } catch (RejectedExecutionException e) {
            RUNNING.remove(playerId, job);
            UselessThings.LOGGER.warn("[DualSeed] 群系搜索线程不可用：{}", e.toString());
            source.sendFailure(Component.translatable(
                    "message.uselessthings.dualseed.biome_scan_unavailable"));
        }
    }

    static void cancelAll() {
        for (Job job : RUNNING.values()) {
            job.cancelled = true;
        }
        RUNNING.clear();
    }

    private static String groupLabel(@Nullable Boolean groupA) {
        if (groupA == null) {
            return Component.translatable("message.uselessthings.dualseed.group_both").getString();
        }
        return groupA ? "A" : "B";
    }

    private static final class Column implements DensityFunction.FunctionContext {
        private int x;
        private int y;
        private int z;

        Column at(int x, int y, int z) {
            this.x = x;
            this.y = y;
            this.z = z;
            return this;
        }

        @Override
        public int blockX() {
            return this.x;
        }

        @Override
        public int blockY() {
            return this.y;
        }

        @Override
        public int blockZ() {
            return this.z;
        }
    }

    private static final class Job {

        private final CommandSourceStack source;
        private final MinecraftServer server;
        private final LevelHeightAccessor bounds;
        private final BiomeSource biomeSource;
        private final RandomStates states;
        private final Biome target;
        private final String biomeId;
        private final BlockPos origin;
        private final int radius;
        @Nullable
        private final Boolean groupA;

        private double depthSlope = Double.NaN;
        private boolean slopeUsable;
        private boolean slopeMeasured;
        private final Column column = new Column();

        private int lastRing = -1;
        private int lastTotalRings = 1;

        private volatile boolean cancelled;
        private long lastProgressAt = System.currentTimeMillis();

        Job(CommandSourceStack source, MinecraftServer server, LevelHeightAccessor bounds,
            BiomeSource biomeSource, RandomStates states, Biome target, String biomeId,
            BlockPos origin, int radius, @Nullable Boolean groupA) {
            this.source = source;
            this.server = server;
            this.bounds = bounds;
            this.biomeSource = biomeSource;
            this.states = states;
            this.target = target;
            this.biomeId = biomeId;
            this.origin = origin;
            this.radius = radius;
            this.groupA = groupA;
        }

        void run() {
            long startedAt = System.currentTimeMillis();
            DualSeedCommand.SearchResult result = new DualSeedCommand.SearchResult();
            int scanned = 0;

            try {
                if (this.groupA == null || this.groupA) {
                    scanned += search(this.states.stateA(), true, result, startedAt);
                }
                if (!this.cancelled && (this.groupA == null || !this.groupA)) {
                    scanned += search(this.states.stateB(), false, result, startedAt);
                }
            } catch (Throwable t) {
                UselessThings.LOGGER.error("[DualSeed] 群系搜索异常", t);
                this.post(() -> this.source.sendFailure(Component.translatable(
                    "message.uselessthings.dualseed.biome_failed", String.valueOf(t))));
                return;
            }

            if (this.cancelled) {
                return;
            }

            long elapsed = System.currentTimeMillis() - startedAt;
            // note 现在存的是语言 key，写日志前要翻成当前语言的文本
            String hitText = result.best == null
                    ? Component.translatable("message.uselessthings.dualseed.note_none").getString()
                    : String.format("[%d, %d, %d] %s",
                    result.best.pos().getX(), result.best.pos().getY(),
                    result.best.pos().getZ(),
                    Component.translatable(result.best.note()).getString());
            UselessThings.LOGGER.info(
                    "[DualSeed] 群系 {} 后台搜索结束：采样 {} 个网格点，覆盖到第 {} / {} 圈（半径 {} 区块），耗时 {} ms，命中点={}",
                    this.biomeId, scanned, this.lastRing, this.lastTotalRings, this.radius, elapsed,
                    hitText);

            final int scannedFinal = scanned;
            final int ringFinal = this.lastRing;
            final int ringsFinal = this.lastTotalRings;
            final boolean timedOut = elapsed >= MAX_SCAN_MILLIS;
            this.post(() -> this.finish(result, scannedFinal, ringFinal, ringsFinal, timedOut, elapsed));
        }

        private int search(RandomState state, boolean groupA, DualSeedCommand.SearchResult out,
                           long startedAt) {
            int radiusBlocks = this.radius * 16;
            int step = Mth.clamp(radiusBlocks / GRID_HALF_WIDTH, MIN_STEP_BLOCKS, MAX_STEP_BLOCKS);
            if (step % 32 == 0) {
                step += 16;
            }
            int rings = Math.max(1, radiusBlocks / step);
            this.lastTotalRings = rings;

            int ox = this.origin.getX();
            int oz = this.origin.getZ();
            int scanned = 0;

            for (int ring = 0; ring <= rings; ring++) {
                if (this.cancelled) {
                    break;
                }
                this.lastRing = ring;

                boolean foundInRing = false;
                for (int dx = -ring; dx <= ring; dx++) {
                    for (int dz = -ring; dz <= ring; dz++) {
                        if (Math.abs(dx) != ring && Math.abs(dz) != ring) {
                            continue;
                        }
                        int x = ox + dx * step;
                        int z = oz + dz * step;
                        // 这个点落在哪个区块就归哪个种子 —— 与生成时的网格规则同源
                        int cx = SectionPos.blockToSectionCoord(x);
                        int cz = SectionPos.blockToSectionCoord(z);
                        if ((Math.floorMod(cx + cz, 2) == 0) != groupA) {
                            continue;
                        }
                        if (this.cancelled) {
                            return scanned;
                        }

                        scanned++;
                        if (probe(state, x, z, out)) {
                            foundInRing = true;
                        }

                        long now = System.currentTimeMillis();
                        if (now - startedAt >= MAX_SCAN_MILLIS) {
                            return scanned;
                        }
                        if (now - this.lastProgressAt >= PROGRESS_INTERVAL_MS) {
                            this.lastProgressAt = now;
                            this.postProgress(scanned, ring, rings);
                        }
                    }
                }
                if (foundInRing) {
                    return scanned;
                }
            }
            return scanned;
        }

        private boolean probe(RandomState state, int x, int z, DualSeedCommand.SearchResult out) {
            int minY = this.bounds.getMinBuildHeight() + 1;
            int maxY = this.bounds.getMaxBuildHeight() - 1;
            ChunkPos chunkPos = new ChunkPos(
                    SectionPos.blockToSectionCoord(x), SectionPos.blockToSectionCoord(z));

            prepareDepth(state.sampler().depth());

            if (this.slopeUsable) {
                int surfaceY = Mth.clamp(this.climateSurfaceY(state, x, z), minY, maxY);
                if (matches(state, x, surfaceY, z)) {
                    out.offer(this.origin, new DualSeedCommand.Hit(
                            new BlockPos(x, surfaceY, z), null,
                            "message.uselessthings.dualseed.sample_surface", chunkPos));
                    return true;
                }
                return descend(state, x, z, surfaceY - VERTICAL_STEP, minY, MAX_VERTICAL_PROBES,
                        "message.uselessthings.dualseed.sample_underground", chunkPos, out);
            }

            int span = Math.max(1, maxY - minY);
            int top = minY + span / LADDER_DIVISOR;
            return descend(state, x, z, top, minY, LADDER_PROBES,
                    "message.uselessthings.dualseed.sample_altitude", chunkPos, out);
        }

        private boolean descend(RandomState state, int x, int z, int fromY, int minY, int maxProbes,
                                String note, ChunkPos chunkPos, DualSeedCommand.SearchResult out) {
            int probes = 0;
            for (int y = fromY; y > minY && probes < maxProbes; y -= VERTICAL_STEP, probes++) {
                if (this.cancelled) {
                    return false;
                }
                if (matches(state, x, y, z)) {
                    out.offer(this.origin, new DualSeedCommand.Hit(
                            new BlockPos(x, y, z), null, note, chunkPos));
                    return true;
                }
            }
            return false;
        }

        private void prepareDepth(DensityFunction depth) {
            if (this.slopeMeasured) {
                return;
            }
            this.slopeMeasured = true;

            int low = this.bounds.getMinBuildHeight() + 1;
            int high = this.bounds.getMaxBuildHeight() - 1;
            int x = this.origin.getX();
            int z = this.origin.getZ();
            double lowValue = depth.compute(this.column.at(x, low, z));
            double highValue = depth.compute(this.column.at(x, high, z));
            double slope = (highValue - lowValue) / (double) (high - low);

            this.depthSlope = slope;
            this.slopeUsable = slope < -1.0E-6D;
            if (!this.slopeUsable) {
                UselessThings.LOGGER.info(
                        "[DualSeed] 维度 {} 的 depth 与 Y 无关（斜率 {}），改用固定高度阶梯采样",
                        this.biomeId, slope);
            }
        }

        private int climateSurfaceY(RandomState state, int x, int z) {
            DensityFunction depth = state.sampler().depth();
            prepareDepth(depth);
            double value = depth.compute(this.column.at(x, REFERENCE_BLOCK_Y, z));
            double zero = REFERENCE_BLOCK_Y - value / this.depthSlope;
            return (int) Math.round(zero);
        }

        private boolean matches(RandomState state, int x, int y, int z) {
            return this.biomeSource.getNoiseBiome(
                    QuartPos.fromBlock(x), QuartPos.fromBlock(y), QuartPos.fromBlock(z),
                    state.sampler()).value() == this.target;
        }

        private void finish(DualSeedCommand.SearchResult result, int scanned, int reachedRing,
                            int totalRings, boolean timedOut, long elapsed) {
            if (result.best == null) {
                String covered = reachedRing >= 0 && reachedRing < totalRings
                        ? Component.translatable("message.uselessthings.dualseed.covered_partial",
                                scanned, reachedRing, totalRings).getString()
                        : Component.translatable("message.uselessthings.dualseed.covered_full",
                                scanned).getString();
                String reason = timedOut
                        ? Component.translatable("message.uselessthings.dualseed.biome_timeout",
                                MAX_SCAN_MILLIS / 1000, covered).getString()
                        : Component.translatable("message.uselessthings.dualseed.biome_not_found",
                                this.radius, this.radius * 16, groupLabel(this.groupA), covered,
                                DualSeedCommand.MAX_RADIUS).getString();
                this.source.sendFailure(Component.literal(reason));
                return;
            }
            DualSeedCommand.report(this.source, this.states, this.biomeId, this.origin,
                    result.best,
                    Component.translatable("message.uselessthings.dualseed.kind_biome").getString());
            this.source.sendSuccess(() -> Component.translatable(
                            "message.uselessthings.dualseed.biome_done",
                            scanned, elapsed / 1000.0D)
                    .withStyle(ChatFormatting.DARK_GRAY), false);
        }

        private void postProgress(int scanned, int ring, int rings) {
            this.post(() -> this.source.sendSuccess(() -> Component.translatable(
                            "message.uselessthings.dualseed.biome_progress",
                            scanned, ring, rings)
                    .withStyle(ChatFormatting.DARK_GRAY), false));
        }

        private void post(Runnable action) {
            if (this.cancelled || !this.server.isRunning()) {
                return;
            }
            try {
                this.server.execute(() -> {
                    try {
                        action.run();
                    } catch (Exception e) {
                        UselessThings.LOGGER.warn("[DualSeed] 发送搜索结果失败：{}", e.toString());
                    }
                });
            } catch (RejectedExecutionException ignored) {
                // 服务器正在关闭
            }
        }
    }
}

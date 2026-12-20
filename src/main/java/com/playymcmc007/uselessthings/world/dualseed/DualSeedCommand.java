package com.playymcmc007.uselessthings.world.dualseed;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import com.playymcmc007.uselessthings.UselessThings;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.ResourceLocationArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.SectionPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.chunk.ChunkGeneratorStructureState;
import net.minecraft.world.level.chunk.ChunkStatus;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureCheckResult;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.levelgen.structure.placement.ConcentricRingsStructurePlacement;
import net.minecraft.world.level.levelgen.structure.placement.RandomSpreadStructurePlacement;
import net.minecraft.world.level.levelgen.structure.placement.StructurePlacement;
import net.minecraftforge.event.RegisterCommandsEvent;

import javax.annotation.Nullable;
import java.util.List;
import java.util.Locale;
import java.util.function.Predicate;

public final class DualSeedCommand {

    private DualSeedCommand() {
    }

    private static final int DEFAULT_RADIUS = 400;

    private static final int DEFAULT_STRUCTURE_RADIUS = 100;

    static final int MAX_RADIUS = 1024;

    private static final int DEFAULT_POI_RADIUS = 8;

    private static final int MAX_POI_RADIUS = 32;

    private static final SimpleCommandExceptionType NOT_DUAL_SEED = new SimpleCommandExceptionType(
            Component.translatable("message.uselessthings.dualseed.not_preset")
                    .withStyle(ChatFormatting.RED));

    private static final SimpleCommandExceptionType UNKNOWN_TARGET = new SimpleCommandExceptionType(
            Component.translatable("message.uselessthings.dualseed.unknown_target")
                    .withStyle(ChatFormatting.RED));

    private static final com.mojang.brigadier.exceptions.Dynamic2CommandExceptionType INTERNAL_ERROR =
            new com.mojang.brigadier.exceptions.Dynamic2CommandExceptionType(
                    (type, detail) -> Component.translatable(
                                    "message.uselessthings.dualseed.internal_error", type, detail)
                            .withStyle(ChatFormatting.RED));

    public static void onRegisterCommands(RegisterCommandsEvent event) {
        CommandDispatcher<CommandSourceStack> dispatcher = event.getDispatcher();
        register(dispatcher);
        overrideSeedCommand(dispatcher);
    }

    private static void overrideSeedCommand(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("seed")
                .requires(source -> source.hasPermission(2))
                .executes(safe(ctx -> showSeed(ctx.getSource()))));
    }

    private static int showSeed(CommandSourceStack source) {
        if (!(source.getLevel().getChunkSource().getGenerator() instanceof DualSeedChunkGenerator dual)) {
            long seed = source.getLevel().getSeed();
            source.sendSuccess(() -> Component.translatable("commands.seed.success", seed), false);
            return (int) seed;
        }

        RandomStates states = dual.requireStates();
        SeedPair pair = states.seedPair();
        source.sendSuccess(() -> Component.translatable("message.uselessthings.dualseed.seed_header")
                .withStyle(ChatFormatting.WHITE), false);
        source.sendSuccess(() -> Component.translatable("message.uselessthings.dualseed.seed_a",
                pair.seedA(), pair.sourceA()).withStyle(ChatFormatting.GREEN), false);
        source.sendSuccess(() -> Component.translatable("message.uselessthings.dualseed.seed_b",
                pair.seedB(), pair.sourceB()).withStyle(ChatFormatting.GREEN), false);
        source.sendSuccess(() -> Component.translatable("message.uselessthings.dualseed.seed_note",
                dual.levelSeed()).withStyle(ChatFormatting.GRAY), false);
        return (int) pair.seedA();
    }

    private static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("dualseed")
                .requires(source -> source.hasPermission(2))
                .then(Commands.literal("structure")
                        .then(param("structure",
                                ResourceLocationArgument.id(),
                                (ctx, b) -> SharedSuggestionProvider.suggestResource(
                                        ctx.getSource().getServer().registryAccess()
                                                .registryOrThrow(Registries.STRUCTURE).keySet(), b),
                                ctx -> id(ctx, "structure"),
                                DEFAULT_STRUCTURE_RADIUS, MAX_RADIUS,
                                DualSeedCommand::queryStructure)))
                .then(Commands.literal("biome")
                        .then(param("biome",
                                ResourceLocationArgument.id(),
                                (ctx, b) -> SharedSuggestionProvider.suggestResource(
                                        ctx.getSource().getServer().registryAccess()
                                                .registryOrThrow(Registries.BIOME).keySet(), b),
                                ctx -> id(ctx, "biome"),
                                DEFAULT_RADIUS, MAX_RADIUS,
                                DualSeedCommand::queryBiome)))
                .then(Commands.literal("poi")
                        .then(param("poi",
                                ResourceLocationArgument.id(),
                                (ctx, b) -> SharedSuggestionProvider.suggestResource(
                                        BuiltInRegistries.POINT_OF_INTEREST_TYPE.keySet(), b),
                                ctx -> id(ctx, "poi"),
                                DEFAULT_POI_RADIUS, MAX_POI_RADIUS,
                                DualSeedCommand::queryPoi))));
    }

    private interface Query {
        int run(CommandContext<CommandSourceStack> ctx,
                ResourceLocation target, int radius, @Nullable Boolean groupA) throws CommandSyntaxException;
    }

    private static ResourceLocation id(CommandContext<CommandSourceStack> ctx, String name) {
        return ResourceLocationArgument.getId(ctx, name);
    }

    private static <T> com.mojang.brigadier.builder.RequiredArgumentBuilder<CommandSourceStack, T> param(
            String name,
            com.mojang.brigadier.arguments.ArgumentType<T> type,
            com.mojang.brigadier.suggestion.SuggestionProvider<CommandSourceStack> suggestions,
            java.util.function.Function<CommandContext<CommandSourceStack>, ResourceLocation> reader,
            int defaultRadius,
            int maxRadius,
            Query query) {

        return Commands.argument(name, type)
                .suggests(suggestions)
                .executes(safe(ctx -> query.run(ctx, reader.apply(ctx), defaultRadius, null)))
                .then(Commands.argument("radius", IntegerArgumentType.integer(1, maxRadius))
                        .executes(safe(ctx -> query.run(ctx, reader.apply(ctx),
                                IntegerArgumentType.getInteger(ctx, "radius"), null)))
                        .then(Commands.argument("group", StringArgumentType.word())
                                .suggests((ctx, b) -> SharedSuggestionProvider.suggest(
                                        new String[]{"a", "b"}, b))
                                .executes(safe(ctx -> query.run(ctx, reader.apply(ctx),
                                        IntegerArgumentType.getInteger(ctx, "radius"),
                                        groupOf(ctx))))));
    }

    private interface Body {
        int run(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException;
    }

    private static com.mojang.brigadier.Command<CommandSourceStack> safe(Body body) {
        return ctx -> {
            try {
                return body.run(ctx);
            } catch (CommandSyntaxException e) {
                throw e;
            } catch (Throwable t) {
                UselessThings.LOGGER.error("[DualSeed] 查询命令执行失败", t);
                String detail = t.getMessage() == null
                        ? Component.translatable("message.uselessthings.dualseed.source_none").getString()
                        : t.getMessage();
                throw INTERNAL_ERROR.create(t.getClass().getSimpleName(), detail);
            }
        };
    }

    @Nullable
    private static Boolean groupOf(CommandContext<CommandSourceStack> ctx) {
        String raw = StringArgumentType.getString(ctx, "group").toLowerCase(Locale.ROOT);
        return switch (raw) {
            case "a" -> Boolean.TRUE;
            case "b" -> Boolean.FALSE;
            default -> null;
        };
    }

    private static DualSeedChunkGenerator requireDualSeed(CommandSourceStack source)
            throws CommandSyntaxException {
        ServerLevel level;
        try {
            level = source.getLevel();
        } catch (Exception e) {
            throw NOT_DUAL_SEED.create();
        }
        if (level == null) {
            throw NOT_DUAL_SEED.create();
        }
        ChunkGenerator generator = level.getChunkSource().getGenerator();
        if (!(generator instanceof DualSeedChunkGenerator dual)) {
            throw NOT_DUAL_SEED.create();
        }
        return dual;
    }

    private static final java.util.UUID CONSOLE_SOURCE = new java.util.UUID(0L, 0L);

    private static java.util.UUID sourceKey(CommandSourceStack source) {
        return source.getEntity() instanceof ServerPlayer player ? player.getUUID() : CONSOLE_SOURCE;
    }

    private static int queryStructure(CommandContext<CommandSourceStack> ctx,
                                      ResourceLocation id,
                                      int radius,
                                      @Nullable Boolean groupA) throws CommandSyntaxException {
        CommandSourceStack source = ctx.getSource();
        DualSeedChunkGenerator generator = requireDualSeed(source);
        ServerLevel level = source.getLevel();

        Structure structure = level.registryAccess()
                .registryOrThrow(Registries.STRUCTURE)
                .get(ResourceKey.create(Registries.STRUCTURE, id));
        if (structure == null) {
            throw UNKNOWN_TARGET.create();
        }
        Holder<Structure> target = level.registryAccess()
                .registryOrThrow(Registries.STRUCTURE).wrapAsHolder(structure);

        RandomStates states = generator.requireStates();
        BlockPos origin = BlockPos.containing(source.getPosition());
        StructureManager structureManager = level.structureManager();
        SearchResult result = new SearchResult();

        if (groupA == null || groupA) {
            searchStructure(level, structureManager, states.structureA(), target, origin, radius, result);
        }
        if (groupA == null || !groupA) {
            searchStructure(level, structureManager, states.structureB(), target, origin, radius, result);
        }

        if (result.best == null) {
            if (result.nearestUnverified != null) {
                Hit far = result.nearestUnverified;
                BlockPos p = far.pos();
                MutableComponent tip = Component.translatable(
                                "message.uselessthings.dualseed.no_structure_nearby")
                        .append(coordinates(p, ChatFormatting.YELLOW))
                        .append(Component.translatable(
                                "message.uselessthings.dualseed.far_unverified",
                                Math.sqrt(origin.distSqr(p))));
                source.sendSuccess(() -> tip.withStyle(ChatFormatting.YELLOW), false);
            }
            source.sendFailure(Component.translatable(
                    "message.uselessthings.dualseed.structure_not_found",
                    radius, groupLabel(groupA), MAX_RADIUS));
            return 0;
        }

        report(source, states,
                target.unwrapKey().map(Object::toString).orElse(id.toString()),
                origin, result.best,
                Component.translatable("message.uselessthings.dualseed.kind_structure").getString());
        return 1;
    }

    private static void searchStructure(ServerLevel level,
                                        StructureManager structureManager,
                                        ChunkGeneratorStructureState state,
                                        Holder<Structure> target,
                                        BlockPos origin,
                                        int radius,
                                        SearchResult out) {
        long seed = state.getLevelSeed();
        int ox = SectionPos.blockToSectionCoord(origin.getX());
        int oz = SectionPos.blockToSectionCoord(origin.getZ());

        for (StructurePlacement placement : state.getPlacementsForStructure(target)) {
            if (placement instanceof RandomSpreadStructurePlacement spread) {
                searchSpread(level, structureManager, target, origin, radius, out, spread, seed, ox, oz);
            } else if (placement instanceof ConcentricRingsStructurePlacement rings) {
                searchRings(level, structureManager, target, origin, radius, out, state, rings, ox, oz);
            }
        }
    }

    private static void searchSpread(ServerLevel level,
                                     StructureManager structureManager,
                                     Holder<Structure> target,
                                     BlockPos origin,
                                     int radius,
                                     SearchResult out,
                                     RandomSpreadStructurePlacement spread,
                                     long seed,
                                     int ox, int oz) {
        int spacing = Math.max(spread.spacing(), 1);
        int maxRing = radius / spacing + 3;

        for (int ring = 0; ring <= maxRing; ring++) {
            boolean foundInRing = false;
            for (int dx = -ring; dx <= ring; dx++) {
                for (int dz = -ring; dz <= ring; dz++) {
                    if (Math.abs(dx) != ring && Math.abs(dz) != ring) {
                        continue;
                    }
                    ChunkPos candidate = spread.getPotentialStructureChunk(
                            seed, ox + spacing * dx, oz + spacing * dz);

                    if (!withinRadius(candidate, ox, oz, radius + spacing)) {
                        continue;
                    }

                    Hit hit = structureHit(level, structureManager, target, spread, candidate);
                    if (hit != null) {
                        out.offer(origin, hit);
                        foundInRing = true;
                    }
                }
            }
            if (foundInRing) {
                return;
            }
        }
    }

    private static void searchRings(ServerLevel level,
                                    StructureManager structureManager,
                                    Holder<Structure> target,
                                    BlockPos origin,
                                    int radius,
                                    SearchResult out,
                                    ChunkGeneratorStructureState state,
                                    ConcentricRingsStructurePlacement rings,
                                    int ox, int oz) {
        List<ChunkPos> positions;
        try {
            positions = state.getRingPositionsFor(rings);
        } catch (Exception e) {
            return;
        }
        if (positions == null || positions.isEmpty()) {
            return;
        }

        ChunkPos nearestOverall = null;
        double nearestOverallDistance = Double.MAX_VALUE;

        for (ChunkPos candidate : positions) {
            double distance = origin.distSqr(candidate.getMiddleBlockPosition(0));
            if (distance < nearestOverallDistance) {
                nearestOverallDistance = distance;
                nearestOverall = candidate;
            }
            if (withinRadius(candidate, ox, oz, radius)) {
                Hit hit = structureHit(level, structureManager, target, rings, candidate);
                if (hit != null) {
                    out.offer(origin, hit);
                }
            }
        }

        if (out.best == null && nearestOverall != null) {
            out.nearestUnverified = new Hit(rings.getLocatePos(nearestOverall), null,
                    "message.uselessthings.dualseed.nearest_ring_outer", nearestOverall);
        }
    }

    private static boolean withinRadius(ChunkPos candidate, int ox, int oz, int radius) {
        return Math.abs(candidate.x - ox) <= radius && Math.abs(candidate.z - oz) <= radius;
    }

    @Nullable
    private static Hit structureHit(ServerLevel level,
                                    StructureManager structureManager,
                                    Holder<Structure> target,
                                    StructurePlacement placement,
                                    ChunkPos chunkPos) {
        StructureCheckResult check;
        try {
            check = structureManager.checkStructurePresence(chunkPos, target.value(), false);
        } catch (Exception e) {
            return null;
        }
        if (check == StructureCheckResult.START_NOT_PRESENT) {
            return null;
        }

        BlockPos locatePos = placement.getLocatePos(chunkPos);
        if (check == StructureCheckResult.START_PRESENT) {
            return new Hit(locatePos, null, "message.uselessthings.dualseed.note_generated_ref", chunkPos);
        }

        // 需要读区块才能确认结构是否真的落地
        try {
            ChunkAccess chunk = level.getChunk(chunkPos.x, chunkPos.z, ChunkStatus.STRUCTURE_STARTS);
            StructureStart start = structureManager.getStartForStructure(
                    SectionPos.bottomOf(chunk), target.value(), chunk);
            if (start != null && start.isValid()) {
                return new Hit(locatePos, start.getBoundingBox().getCenter(),
                        "message.uselessthings.dualseed.note_generated", chunkPos);
            }
        } catch (Exception e) {
            // 区块生成失败就当作尚未落地
        }
        return new Hit(locatePos, null, "message.uselessthings.dualseed.note_candidate", chunkPos);
    }

    private static int queryBiome(CommandContext<CommandSourceStack> ctx,
                                  ResourceLocation id,
                                  int radius,
                                  @Nullable Boolean groupA) throws CommandSyntaxException {
        CommandSourceStack source = ctx.getSource();
        DualSeedChunkGenerator generator = requireDualSeed(source);
        // 不要求发起者必须是玩家：原版 /locate 支持控制台，而 /locate 会被转发到这里。
        ServerLevel level = source.getLevel();
        BlockPos origin = BlockPos.containing(source.getPosition());

        Biome biome = level.registryAccess()
                .registryOrThrow(Registries.BIOME)
                .get(ResourceKey.create(Registries.BIOME, id));
        if (biome == null) {
            throw UNKNOWN_TARGET.create();
        }

        RandomStates states = generator.requireStates();

        DualSeedBiomeScan.start(source, level, sourceKey(source), origin,
                generator, states, biome, id.toString(), radius, groupA);
        return 1;
    }

    private static int queryPoi(CommandContext<CommandSourceStack> ctx,
                                ResourceLocation id,
                                int radius,
                                @Nullable Boolean groupA) throws CommandSyntaxException {
        CommandSourceStack source = ctx.getSource();
        requireDualSeed(source);
        ServerLevel level = source.getLevel();

        PoiType poiType = BuiltInRegistries.POINT_OF_INTEREST_TYPE.get(id);
        if (poiType == null) {
            throw UNKNOWN_TARGET.create();
        }
        Predicate<Holder<PoiType>> match = h -> h.value() == poiType;

        BlockPos origin = BlockPos.containing(source.getPosition());
        PoiManager poiManager = level.getPoiManager();
        int ox = SectionPos.blockToSectionCoord(origin.getX());
        int oz = SectionPos.blockToSectionCoord(origin.getZ());

        SearchResult result = new SearchResult();
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
                int cx = ox + dx;
                int cz = oz + dz;
                if (groupA != null && (Math.floorMod(cx + cz, 2) == 0) != groupA) {
                    continue;
                }
                // POI 只登记在已加载的区块里，未加载的区块查询会得到空结果（这里刻意不主动加载区块）
                if (!level.hasChunk(cx, cz)) {
                    continue;
                }

                ChunkPos chunkPos = new ChunkPos(cx, cz);
                try (var stream = poiManager.getInChunk(match, chunkPos, PoiManager.Occupancy.ANY)) {
                    for (var record : stream.toList()) {
                        BlockPos pos = record.getPos();
                        boolean isA = Math.floorMod(cx + cz, 2) == 0;
                        result.offer(origin, new Hit(pos, null,
                                isA ? "message.uselessthings.dualseed.note_group_a"
                                        : "message.uselessthings.dualseed.note_group_b",
                                chunkPos));
                    }
                } catch (Exception e) {
                }
            }
        }

        if (result.best == null) {
            source.sendFailure(Component.translatable(
                    "message.uselessthings.dualseed.poi_not_found",
                    radius, groupLabel(groupA), MAX_POI_RADIUS));
            return 0;
        }

        report(source, null, id.toString(), origin, result.best,
                Component.translatable("message.uselessthings.dualseed.kind_poi").getString());
        return 1;
    }

    private static Component coordinates(BlockPos pos, ChatFormatting color) {
        return ComponentUtils.wrapInSquareBrackets(
                        Component.translatable("chat.coordinates", pos.getX(), pos.getY(), pos.getZ()))
                .withStyle(style -> style.withColor(color)
                        .withClickEvent(new ClickEvent(ClickEvent.Action.SUGGEST_COMMAND,
                                "/tp @s " + pos.getX() + " " + pos.getY() + " " + pos.getZ()))
                        .withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT,
                                Component.translatable("chat.coordinates.tooltip"))));
    }

    static void report(CommandSourceStack source, @Nullable RandomStates states,
                       String id, BlockPos origin, Hit hit, String kind) {
        int cx = hit.chunkPos().x;
        int cz = hit.chunkPos().z;
        boolean isA = Math.floorMod(cx + cz, 2) == 0;
        BlockPos pos = hit.pos();

        MutableComponent line = Component.literal(kind + " " + id + "  |  ")
                .append(coordinates(pos, ChatFormatting.GREEN))
                .append(Component.translatable("message.uselessthings.dualseed.report_line",
                        cx, cz, isA ? "A" : "B", Math.sqrt(origin.distSqr(pos)), noteComponent(hit)));
        if (hit.anchor() != null && !hit.anchor().equals(pos)) {
            line.append(Component.translatable("message.uselessthings.dualseed.report_anchor"))
                    .append(coordinates(hit.anchor(), ChatFormatting.AQUA));
        }

        source.sendSuccess(() -> line.withStyle(ChatFormatting.GREEN), false);
        if (states != null) {
            SeedPair pair = states.seedPair();
            source.sendSuccess(() -> Component.translatable(
                            "message.uselessthings.dualseed.report_seeds",
                            pair.seedA(), pair.seedB(), pair.source())
                    .withStyle(ChatFormatting.GRAY), false);
        }
    }

    /**
     * {@code Hit.note} 存的是语言 key；这里翻成 Component 供 %s 使用。
     * <p>
     * <b>不能直接把 Component 塞进 translatable 的 %s 参数</b>：
     * Minecraft 对非 String/Number 的参数会走 {@code String.valueOf}，
     * 结果输出成 {@code translation{key='...'}} 这种鬼东西。
     * 所以这里先取当前语言的纯文本，再作为字符串传进去。
     */
    private static String noteComponent(Hit hit) {
        return Component.translatable(hit.note()).getString();
    }

    /** A / B / A 与 B 的分组标签，供命令反馈文本使用。 */
    private static String groupLabel(@Nullable Boolean groupA) {
        if (groupA == null) {
            return Component.translatable("message.uselessthings.dualseed.group_both").getString();
        }
        return groupA ? "A" : "B";
    }

    record Hit(BlockPos pos, @Nullable BlockPos anchor, String note, ChunkPos chunkPos) {
    }

    static final class SearchResult {
        @Nullable
        Hit best;
        @Nullable
        Hit nearestUnverified;
        double bestDistance = Double.MAX_VALUE;

        void offer(BlockPos origin, Hit hit) {
            double distance = origin.distSqr(hit.pos());
            if (distance < bestDistance) {
                bestDistance = distance;
                best = hit;
            }
        }
    }
}

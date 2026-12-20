package com.playymcmc007.uselessthings.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import javax.annotation.Nullable;

/**
 * 骑自行车的鹈鹕 —— 占 1x2x3 共 6 格的装饰方块，放置与破坏逻辑参考床。
 *
 * <p>模型原始尺寸 11.6 x 29.65 x 33.6 px，按 16px 体素网格切成 6 个切片，
 * 每个切片独占一个方块位置，共用同一张纹理。切面上不补新贴图 —— 两个切片的
 * 截面在方块内背靠背贴合，正常视角看不到。</p>
 *
 * <p>{@code noOcclusion} 是必须的：切片模型不满格，不设的话相邻方块会把接触面
 * 当成被遮挡而剔除，模型上会出现空洞。</p>
 */
public class PelicanBicycleBlock extends Block {
    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
    public static final EnumProperty<Part> PART = EnumProperty.create("part", Part.class);

    /**
     * 六个切片。{@code dz} 沿 facing 的反方向递增，达到 facing 的世界坐标
     * 由 {@link #offset(Direction)} 换算。
     *
     * <p>{@code LOW_MID} 是放置点本身（点击的那一格，即前车轮所在格），
     * {@code LOW_FRONT} 在它的前方一格，{@code LOW_BACK} 在后方一格。</p>
     */
    public enum Part implements StringRepresentable {
        LOW_FRONT("low_front", 0, 0, -1),
        LOW_MID("low_mid", 0, 0, 0),
        LOW_BACK("low_back", 0, 0, 1),
        HIGH_FRONT("high_front", 0, 1, -1),
        HIGH_MID("high_mid", 0, 1, 0),
        HIGH_BACK("high_back", 0, 1, 1);

        private final String name;
        private final int dx;
        private final int dy;
        private final int dz;

        Part(String name, int dx, int dy, int dz) {
            this.name = name;
            this.dx = dx;
            this.dy = dy;
            this.dz = dz;
        }

        @Override
        public String getSerializedName() {
            return name;
        }

        /** 相对主方块（{@link #LOW_FRONT}）的世界偏移。facing 为模型正面朝向。 */
        public BlockPos offset(Direction facing) {
            return switch (facing) {
                case EAST -> new BlockPos(-dz, dy, dx);
                case SOUTH -> new BlockPos(-dx, dy, -dz);
                case WEST -> new BlockPos(dz, dy, -dx);
                default -> new BlockPos(dx, dy, dz);
            };
        }
    }

    /**
     * 每个切片在方块内的包围盒（16px 归一化），取自该切片实际元素范围，
     * 不逐元素贴合但覆盖最宽跨度。顺序与 {@link Part} 的 ordinal 一致。
     */
    private static final double[][][] BOXES = {
            {{0.4562, 0.7875, 0.7125, 0.5437, 0.8625, 1.0}, {0.4562, 0.8125, 0.75, 0.5437, 0.9, 1.0}, {0.4437, 0.775, 0.5813, 0.5563, 0.9563, 0.6813}, {0.4625, 0.425, 0.6, 0.5375, 0.875, 0.675}, {0.175, 0.9125, 0.55, 0.825, 0.9938, 0.6312}, {0.1375, 0.975, 0.5563, 0.225, 1.0, 0.6375}, {0.775, 0.975, 0.5563, 0.8625, 1.0, 0.6375}, {0.3937, 0.375, 0.9437, 0.6062, 0.45, 1.0}, {0.3625, 0.2625, 0.9812, 0.4, 0.4125, 1.0}, {0.25, 0.2375, 0.9187, 0.375, 0.2875, 1.0}, {0.6, 0.4125, 0.9812, 0.6375, 0.5625, 1.0}, {0.625, 0.5375, 0.9187, 0.75, 0.5875, 1.0}, {0.3, 0.9938, 0.5875, 0.375, 1.0, 0.6625}, {0.2188, 0.975, 0.8, 0.2938, 1.0, 1.0}, {0.7063, 0.975, 0.8, 0.7812, 1.0, 1.0}, {0.25, 0.2875, 0.9062, 0.3625, 0.3625, 1.0}, {0.6375, 0.5875, 0.9062, 0.75, 0.6625, 1.0}, {0.425, 0.8125, 0.5156, 0.575, 0.9, 0.5781}, {0.4344, 0.3594, 0.9031, 0.5656, 0.4906, 1.0}, {0.4344, 0.4906, 0.8769, 0.5656, 0.6219, 1.0}, {0.4344, 0.6025, 0.8025, 0.5656, 0.7338, 0.9337}, {0.4344, 0.6769, 0.6906, 0.5656, 0.8081, 0.8219}, {0.4344, 0.7031, 0.5594, 0.5656, 0.8344, 0.6906}, {0.4344, 0.6769, 0.4281, 0.5656, 0.8081, 0.5594}, {0.4344, 0.6025, 0.3162, 0.5656, 0.7338, 0.4475}, {0.4344, 0.4906, 0.2419, 0.5656, 0.6219, 0.3731}, {0.4344, 0.3594, 0.2156, 0.5656, 0.4906, 0.3469}, {0.4344, 0.2281, 0.2419, 0.5656, 0.3594, 0.3731}, {0.4344, 0.1163, 0.3162, 0.5656, 0.2475, 0.4475}, {0.4344, 0.0419, 0.4281, 0.5656, 0.1731, 0.5594}, {0.4344, 0.0156, 0.5594, 0.5656, 0.1469, 0.6906}, {0.4344, 0.0419, 0.6906, 0.5656, 0.1731, 0.8219}, {0.4344, 0.1163, 0.8025, 0.5656, 0.2475, 0.9337}, {0.4344, 0.2281, 0.8769, 0.5656, 0.3594, 1.0}, {0.425, 0.3688, 0.55, 0.575, 0.4813, 0.7}, {0.4688, 0.425, 0.5938, 0.5312, 0.7063, 0.6562}, {0.4688, 0.1437, 0.5938, 0.5312, 0.425, 0.6562}, {0.4688, 0.3937, 0.3438, 0.5312, 0.4562, 0.55}, {0.4688, 0.3937, 0.7, 0.5312, 0.4562, 0.9062}, {0.7125, 0.975, 0.5875, 0.8063, 1.0, 0.8125}, {0.1938, 0.975, 0.5875, 0.2875, 1.0, 0.8125}, {0.3175, 0.2875, 0.9094, 0.3325, 0.2956, 0.9469}, {0.2988, 0.2875, 0.9094, 0.3137, 0.2956, 0.9469}, {0.28, 0.2875, 0.9094, 0.295, 0.2956, 0.9469}, {0.6675, 0.5875, 0.9094, 0.6825, 0.5956, 0.9469}, {0.6863, 0.5875, 0.9094, 0.7013, 0.5956, 0.9469}, {0.705, 0.5875, 0.9094, 0.72, 0.5956, 0.9469}}, // low_front
            {{0.4562, 0.6875, 0.2313, 0.5437, 0.85, 0.3187}, {0.4562, 0.7875, 0.0, 0.5437, 0.8625, 0.2625}, {0.4562, 0.8125, 0.0, 0.5437, 0.9, 0.2}, {0.4562, 0.7625, 0.275, 0.5437, 0.85, 0.7125}, {0.4625, 0.375, 0.0, 0.5375, 0.45, 0.5}, {0.4125, 0.8469, 0.1, 0.5875, 0.9094, 0.2125}, {0.3563, 0.8438, 0.2, 0.6438, 0.9187, 0.475}, {0.3937, 0.375, 0.0, 0.6062, 0.45, 0.0563}, {0.3625, 0.2625, 0.0, 0.4, 0.4125, 0.0187}, {0.25, 0.2375, 0.0, 0.375, 0.2875, 0.0813}, {0.6, 0.4125, 0.0, 0.6375, 0.5625, 0.0187}, {0.625, 0.5375, 0.0, 0.75, 0.5875, 0.0813}, {0.4688, 0.4531, 0.0125, 0.5312, 0.5156, 0.4875}, {0.2188, 0.975, 0.0, 0.2938, 1.0, 0.0375}, {0.7063, 0.975, 0.0, 0.7812, 1.0, 0.0375}, {0.3625, 0.6875, 0.125, 0.4375, 1.0, 0.2375}, {0.2938, 0.3625, 0.0312, 0.35, 0.6875, 0.1313}, {0.25, 0.2875, 0.0, 0.3625, 0.3625, 0.0938}, {0.5625, 0.8125, 0.1, 0.675, 1.0, 0.2125}, {0.65, 0.6625, 0.0312, 0.7063, 0.8375, 0.1313}, {0.6375, 0.5875, 0.0, 0.75, 0.6625, 0.0938}, {0.2875, 0.9375, 0.075, 0.7125, 1.0, 0.5875}, {0.35, 0.95, 0.5625, 0.65, 1.0, 0.6875}, {0.4344, 0.3594, 0.7781, 0.5656, 0.4906, 0.9094}, {0.4344, 0.4906, 0.7519, 0.5656, 0.6219, 0.8831}, {0.4344, 0.6025, 0.6775, 0.5656, 0.7338, 0.8087}, {0.4344, 0.6769, 0.5656, 0.5656, 0.8081, 0.6969}, {0.4344, 0.7031, 0.4344, 0.5656, 0.8344, 0.5656}, {0.4344, 0.6769, 0.3031, 0.5656, 0.8081, 0.4344}, {0.4344, 0.6025, 0.1913, 0.5656, 0.7338, 0.3225}, {0.4344, 0.4906, 0.1169, 0.5656, 0.6219, 0.2481}, {0.4344, 0.3594, 0.0906, 0.5656, 0.4906, 0.2219}, {0.4344, 0.2281, 0.1169, 0.5656, 0.3594, 0.2481}, {0.4344, 0.1163, 0.1913, 0.5656, 0.2475, 0.3225}, {0.4344, 0.0419, 0.3031, 0.5656, 0.1731, 0.4344}, {0.4344, 0.0156, 0.4344, 0.5656, 0.1469, 0.5656}, {0.4344, 0.0419, 0.5656, 0.5656, 0.1731, 0.6969}, {0.4344, 0.1163, 0.6775, 0.5656, 0.2475, 0.8087}, {0.4344, 0.2281, 0.7519, 0.5656, 0.3594, 0.8831}, {0.425, 0.3688, 0.425, 0.575, 0.4813, 0.575}, {0.4688, 0.425, 0.4688, 0.5312, 0.7063, 0.5312}, {0.4688, 0.1437, 0.4688, 0.5312, 0.425, 0.5312}, {0.4688, 0.3937, 0.2188, 0.5312, 0.4562, 0.425}, {0.4688, 0.3937, 0.575, 0.5312, 0.4562, 0.7812}, {0.4344, 0.3594, 0.0, 0.5656, 0.4906, 0.0344}, {0.4344, 0.4906, 0.0, 0.5656, 0.6219, 0.0081}, {0.4344, 0.2281, 0.0, 0.5656, 0.3594, 0.0081}}, // low_mid
            {}, // low_back
            {{0.1375, 0.0, 0.5563, 0.225, 0.0625, 0.6375}, {0.775, 0.0, 0.5563, 0.8625, 0.0625, 0.6375}, {0.3, 0.0, 0.5875, 0.375, 0.0625, 0.6625}, {0.3688, 0.7625, 0.6937, 0.6312, 0.8375, 0.8562}, {0.225, 0.0375, 0.8625, 0.3, 0.225, 1.0}, {0.2188, 0.0, 0.8, 0.2938, 0.0875, 1.0}, {0.7, 0.0375, 0.8625, 0.775, 0.225, 1.0}, {0.7063, 0.0, 0.8, 0.7812, 0.0875, 1.0}, {0.3875, 0.4813, 0.9563, 0.6125, 0.6062, 1.0}, {0.3937, 0.55, 0.8313, 0.6062, 0.675, 0.9938}, {0.4, 0.5875, 0.7188, 0.6, 0.7, 0.8562}, {0.4, 0.6062, 0.0125, 0.6, 0.6687, 0.075}, {0.4375, 0.5469, 0.0125, 0.5625, 0.6094, 0.0875}, {0.3125, 0.0125, 0.9, 0.6875, 0.35, 1.0}, {0.375, 0.05, 0.85, 0.625, 0.275, 0.9375}, {0.3125, 0.525, 0.5563, 0.6875, 0.8, 0.8313}, {0.3812, 0.775, 0.8187, 0.4688, 0.8688, 0.9187}, {0.5312, 0.775, 0.8187, 0.6188, 0.8688, 0.9187}, {0.2894, 0.6562, 0.625, 0.3519, 0.725, 0.7125}, {0.6481, 0.6562, 0.625, 0.7106, 0.725, 0.7125}, {0.3812, 0.5875, 0.0688, 0.6188, 0.6625, 0.3187}, {0.3812, 0.6125, 0.3063, 0.6188, 0.6937, 0.5938}, {0.45, 0.6562, 0.2062, 0.55, 0.7188, 0.5437}, {0.3781, 0.5469, 0.0813, 0.6219, 0.6094, 0.5875}, {0.3875, 0.3875, 0.0813, 0.6125, 0.5938, 0.3187}, {0.4125, 0.325, 0.0688, 0.5875, 0.5, 0.1938}, {0.4, 0.275, 0.2562, 0.6, 0.55, 0.6687}, {0.7125, 0.0, 0.5875, 0.8063, 0.075, 0.8125}, {0.1938, 0.0, 0.5875, 0.2875, 0.075, 0.8125}, {0.775, 0.0688, 0.5687, 0.8562, 0.1313, 0.6312}, {0.1437, 0.0688, 0.5687, 0.225, 0.1313, 0.6312}}, // high_front
            {{0.2562, 0.35, 0.225, 0.3187, 0.5375, 0.5125}, {0.2375, 0.2125, 0.05, 0.3125, 0.4, 0.2875}, {0.225, 0.0375, 0.0, 0.3, 0.225, 0.0875}, {0.2188, 0.0, 0.0, 0.2938, 0.0875, 0.0375}, {0.6813, 0.35, 0.225, 0.7438, 0.5375, 0.5125}, {0.6875, 0.2125, 0.05, 0.7625, 0.4, 0.2875}, {0.7, 0.0375, 0.0, 0.775, 0.225, 0.0875}, {0.7063, 0.0, 0.0, 0.7812, 0.0875, 0.0375}, {0.3625, 0.0, 0.125, 0.4375, 0.0125, 0.2375}, {0.5625, 0.0, 0.1, 0.675, 0.025, 0.2125}, {0.35, 0.0625, 0.6687, 0.65, 0.1625, 0.8812}, {0.3812, 0.1375, 0.8625, 0.6188, 0.2375, 1.0}, {0.3812, 0.425, 0.0625, 0.6188, 0.5375, 0.2375}, {0.3875, 0.4813, 0.0, 0.6125, 0.6062, 0.1187}, {0.2875, 0.0, 0.075, 0.7125, 0.2375, 0.5875}, {0.3187, 0.2375, 0.1625, 0.6813, 0.425, 0.525}, {0.3438, 0.4125, 0.1875, 0.6562, 0.5125, 0.45}, {0.3125, 0.0125, 0.0, 0.6875, 0.35, 0.1375}, {0.35, 0.0, 0.5625, 0.65, 0.175, 0.6875}, {0.3125, 0.2125, 0.0, 0.4125, 0.3125, 0.1375}, {0.5875, 0.2125, 0.0, 0.6875, 0.3125, 0.1375}}, // high_mid
            {{0.3812, 0.1375, 0.0, 0.6188, 0.2375, 0.0125}, {0.4125, 0.2188, 0.0, 0.5875, 0.3187, 0.0875}, {0.4313, 0.1969, 0.0125, 0.5687, 0.2594, 0.125}}, // high_back
    };

    /** [part][facing.get2DDataValue()] */
    private static final VoxelShape[][] SHAPES = new VoxelShape[6][4];

    static {
        for (int i = 0; i < BOXES.length; i++) {
            for (Direction f : Direction.Plane.HORIZONTAL) {
                SHAPES[i][f.get2DDataValue()] = rotateBoxes(BOXES[i], f);
            }
        }
    }

    /** 把方块局部 AABB 按 facing 旋转 90 度的整数倍（绕 0.5 中心）。 */
    /** 把切片内多个局部 AABB 按 facing 旋转 90 度后合并（0.5 归一化） */
    private static VoxelShape rotateBoxes(double[][] bs, Direction f) {
        if (bs == null || bs.length == 0) {
            return Shapes.empty();
        }
        VoxelShape shape = Shapes.empty();
        for (double[] b : bs) {
            shape = Shapes.or(shape, rotatedBox(b, f));
        }
        return shape;
    }

    private static VoxelShape rotatedBox(double[] b, Direction f) {
        double x0 = b[0], y0 = b[1], z0 = b[2], x1 = b[3], y1 = b[4], z1 = b[5];
        return switch (f) {
            case EAST -> Shapes.box(1 - z1, y0, x0, 1 - z0, y1, x1);
            case SOUTH -> Shapes.box(1 - x1, y0, 1 - z1, 1 - x0, y1, 1 - z0);
            case WEST -> Shapes.box(z0, y0, 1 - x1, z1, y1, 1 - x0);
            default -> Shapes.box(x0, y0, z0, x1, y1, z1);
        };
    }

    public PelicanBicycleBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any()
                .setValue(FACING, Direction.NORTH)
                .setValue(PART, Part.LOW_MID));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, PART);
    }

    /** 六个位置必须全部可替换，否则整个放置取消。 */
    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Direction facing = context.getHorizontalDirection().getOpposite();
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        for (Part part : Part.values()) {
            BlockPos target = pos.offset(part.offset(facing));
            if (target.equals(pos)) {
                continue;
            }
            if (!level.getBlockState(target).canBeReplaced(context)) {
                return null;
            }
        }
        // 点击格就是前车轮所在格：LOW_MID 的偏移已改为 0,0,0，主方块必须是它。
        // LOW_FRONT 在其前方一格（dz=-1），LOW_BACK 在后方一格（dz=+1）。
        return defaultBlockState().setValue(FACING, facing).setValue(PART, Part.LOW_MID);
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state,
                            @Nullable LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        // 两端都放：客户端预测同步补齐，避免先冒出主方块再补五块的闪现。
        Direction facing = state.getValue(FACING);
        Part master = state.getValue(PART);
        for (Part part : Part.values()) {
            if (part == master) {
                continue;
            }
            level.setBlock(pos.offset(part.offset(facing)),
                    defaultBlockState().setValue(FACING, facing).setValue(PART, part), 3);
        }
    }

    /** 打碎任意一块，其余五块一起消失；反推出的主方块位置保证打哪块都一样。 */
    @Override
    public void playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        if (!level.isClientSide) {
            Direction facing = state.getValue(FACING);
            BlockPos master = pos.offset(state.getValue(PART).offset(facing).multiply(-1));
            for (Part part : Part.values()) {
                BlockPos target = master.offset(part.offset(facing));
                if (!target.equals(pos) && level.getBlockState(target).is(this)) {
                    // false = 不触发第二次破坏与掉落
                    level.removeBlock(target, false);
                }
            }
        }
        super.playerWillDestroy(level, pos, state, player);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos,
                               CollisionContext context) {
        return SHAPES[state.getValue(PART).ordinal()][state.getValue(FACING).get2DDataValue()];
    }
}

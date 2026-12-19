package LT.hotmod.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CraftingTableBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Двухблочный верстак. Обе половины твёрдые и открывают крафт.
 * Не ломаем пару в updateShape при установке (сначала LEFT, потом RIGHT).
 */
public class HeavyWorkbenchBlock extends CraftingTableBlock {
    // FACING — куда повёрнут верстак; PART — левая или правая половина двойного блока.
    public static final EnumProperty<Direction> FACING = BlockStateProperties.HORIZONTAL_FACING;
    public static final EnumProperty<Part> PART = EnumProperty.create("part", Part.class);
    // Форма — полный куб (и для коллизии, и для выделения).
    private static final VoxelShape FULL = Shapes.block();

    // Две половины верстака.
    public enum Part implements StringRepresentable {
        LEFT("left"), RIGHT("right");
        private final String name;
        Part(String name) { this.name = name; }
        @Override public String getSerializedName() { return name; }
    }

    public HeavyWorkbenchBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState()
                .setValue(FACING, Direction.NORTH)
                .setValue(PART, Part.LEFT));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, PART);
    }

    // В какую сторону от левой половины стоит правая (по часовой от направления взгляда).
    public static Direction pairedOffset(Direction facing) {
        return facing.getClockWise();
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return FULL;
    }

    @Override
    protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return FULL;
    }

    @Override
    protected VoxelShape getOcclusionShape(BlockState state) {
        return FULL;
    }

    // Установка возможна, только если место для второй половины свободно.
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Direction facing = context.getHorizontalDirection();
        Direction offset = pairedOffset(facing);
        BlockPos pos = context.getClickedPos();
        BlockPos other = pos.relative(offset);
        Level level = context.getLevel();
        if (!level.getBlockState(other).canBeReplaced(context)) {
            return null;
        }
        return defaultBlockState().setValue(FACING, facing).setValue(PART, Part.LEFT);
    }

    // После установки левой половины ставим правую.
    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
        if (!level.isClientSide()) {
            Direction offset = pairedOffset(state.getValue(FACING));
            BlockPos other = pos.relative(offset);
            level.setBlock(other, state.setValue(PART, Part.RIGHT), 3);
        }
    }

    // Когда ломают одну половину, вторая тоже убирается.
    @Override
    public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        if (!level.isClientSide()) {
            Part part = state.getValue(PART);
            Direction facing = state.getValue(FACING);
            Direction offset = pairedOffset(facing);
            BlockPos other = part == Part.LEFT ? pos.relative(offset) : pos.relative(offset.getOpposite());
            BlockState otherState = level.getBlockState(other);
            if (otherState.is(this) && otherState.getValue(PART) != part) {
                level.setBlock(other, Blocks.AIR.defaultBlockState(), 35);
                level.levelEvent(player, 2001, other, Block.getId(otherState));
            }
        }
        return super.playerWillDestroy(level, pos, state, player);
    }

    /** Не уничтожаем пару при обычном neighbor update — только если сосед явно не наш блок. */
    @Override
    protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess ticks,
                                     BlockPos pos, Direction direction, BlockPos neighborPos,
                                     BlockState neighborState, RandomSource random) {
        Direction facing = state.getValue(FACING);
        Part part = state.getValue(PART);
        Direction offset = pairedOffset(facing);
        Direction expected = part == Part.LEFT ? offset : offset.getOpposite();
        if (direction == expected) {
            // If neighbor is air because we're still placing — ignore
            if (neighborState.isAir()) {
                return state;
            }
            if (!(neighborState.is(this)
                    && neighborState.getValue(FACING) == facing
                    && neighborState.getValue(PART) != part)) {
                return Blocks.AIR.defaultBlockState();
            }
        }
        return super.updateShape(state, level, ticks, pos, direction, neighborPos, neighborState, random);
    }

    /** Явно открываем верстак (ванильный крафт). */
    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        return super.useWithoutItem(state, level, pos, player, hit);
    }

    // Поворот и отражение блока — меняем FACING.
    @Override
    protected BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    protected BlockState mirror(BlockState state, Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(FACING)));
    }
}

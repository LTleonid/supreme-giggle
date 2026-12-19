package LT.hotmod.block;

import LT.hotmod.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

// Труба для предметов: узел, к которому автоматически тянутся «руки» к соседним трубам,
// предметным портам и хранилищу (по 6 сторонам).
public class ItemPipeBlock extends Block {
    // Флаги: есть ли соединение с соседом в каждую из 6 сторон.
    public static final BooleanProperty NORTH = BooleanProperty.create("north");
    public static final BooleanProperty EAST = BooleanProperty.create("east");
    public static final BooleanProperty SOUTH = BooleanProperty.create("south");
    public static final BooleanProperty WEST = BooleanProperty.create("west");
    public static final BooleanProperty UP = BooleanProperty.create("up");
    public static final BooleanProperty DOWN = BooleanProperty.create("down");
    // Форма: центральный куб 6×6×6 и «рука» в каждую сторону, где есть соединение.
    private static final VoxelShape CENTER = box(5, 5, 5, 11, 11, 11);
    private static final VoxelShape[] ARMS = {
            box(5, 5, 0, 11, 11, 8), box(8, 5, 5, 16, 11, 11), box(5, 5, 8, 11, 11, 16),
            box(0, 5, 5, 8, 11, 11), box(5, 8, 5, 11, 16, 11), box(5, 0, 5, 11, 8, 11)
    };

    // noOcclusion — труба не загораживает соседние грани; по умолчанию соединений нет.
    public ItemPipeBlock(Properties properties) {
        super(properties.noOcclusion());
        registerDefaultState(stateDefinition.any()
                .setValue(NORTH, false).setValue(EAST, false).setValue(SOUTH, false)
                .setValue(WEST, false).setValue(UP, false).setValue(DOWN, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(NORTH, EAST, SOUTH, WEST, UP, DOWN);
    }

    // К чему можно присоединяться: предметный порт, другая труба, хранилище
    // и скрытая часть собранной машины вида 'p' (предметный порт).
    public static boolean isItemConnectable(BlockState state) {
        if (state.is(ModBlocks.ITEM_PORT) || state.is(ModBlocks.ITEM_PIPE) || state.is(ModBlocks.STORAGE)) return true;
        if (state.is(ModBlocks.HIDDEN_PART)) {
            char k = HiddenPartBlock.KINDS.charAt(state.getValue(HiddenPartBlock.KIND));
            return k == 'p';
        }
        return false;
    }

    // Соединяемся с такими же трубами и предметными объектами.
    private boolean connects(BlockState state) {
        return state.is(this) || isItemConnectable(state);
    }

    // Направление → соответствующее свойство.
    private BooleanProperty prop(Direction d) {
        return switch (d) {
            case NORTH -> NORTH;
            case EAST -> EAST;
            case SOUTH -> SOUTH;
            case WEST -> WEST;
            case UP -> UP;
            case DOWN -> DOWN;
        };
    }

    // Пересчитывает все 6 соединений по соседним блокам.
    private BlockState connections(BlockState state, LevelReader level, BlockPos pos) {
        for (Direction d : Direction.values()) {
            state = state.setValue(prop(d), connects(level.getBlockState(pos.relative(d))));
        }
        return state;
    }

    // При установке сразу подключаем соседей.
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext c) {
        return connections(defaultBlockState(), c.getLevel(), c.getClickedPos());
    }

    // При изменении соседа обновляем соединение именно с этой стороны.
    @Override
    protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess ticks,
                                     BlockPos pos, Direction direction, BlockPos neighborPos,
                                     BlockState neighborState, RandomSource random) {
        return state.setValue(prop(direction), connects(neighborState));
    }

    // Собираем форму из центра и подключённых рук.
    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
        VoxelShape shape = CENTER;
        if (state.getValue(NORTH)) shape = Shapes.or(shape, ARMS[0]);
        if (state.getValue(EAST)) shape = Shapes.or(shape, ARMS[1]);
        if (state.getValue(SOUTH)) shape = Shapes.or(shape, ARMS[2]);
        if (state.getValue(WEST)) shape = Shapes.or(shape, ARMS[3]);
        if (state.getValue(UP)) shape = Shapes.or(shape, ARMS[4]);
        if (state.getValue(DOWN)) shape = Shapes.or(shape, ARMS[5]);
        return shape;
    }
}

package LT.hotmod.block;

import LT.hotmod.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Fluid pipe node. Arms connect automatically to other pipes and fluid ports. */
public class PipeBlock extends Block {
    // Флаги соединений по 6 сторонам (все объявлены в одной строке).
    public static final BooleanProperty NORTH=BooleanProperty.create("north"), EAST=BooleanProperty.create("east"), SOUTH=BooleanProperty.create("south"), WEST=BooleanProperty.create("west"), UP=BooleanProperty.create("up"), DOWN=BooleanProperty.create("down");
    // Форма: центр 6×6×6 и 6 «рук» (север, восток, юг, запад, вверх, вниз).
    private static final VoxelShape CENTER=box(5,5,5,11,11,11);
    private static final VoxelShape[] ARMS={box(5,5,0,11,11,8),box(8,5,5,16,11,11),box(5,5,8,11,11,16),box(0,5,5,8,11,11),box(5,8,5,11,16,11),box(5,0,5,11,8,11)};
    // Конструктор: блок не загораживает соседей (noOcclusion), все соединения выключены.
    public PipeBlock(Properties p){super(p.noOcclusion()); registerDefaultState(stateDefinition.any().setValue(NORTH,false).setValue(EAST,false).setValue(SOUTH,false).setValue(WEST,false).setValue(UP,false).setValue(DOWN,false));}
    // Регистрируем свойства состояния блока.
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b){b.add(NORTH,EAST,SOUTH,WEST,UP,DOWN);}
    private boolean connects(BlockState s){return s.is(this)||s.is(ModBlocks.FLUID_PORT);}
    // Пересчёт всех соединений по соседям.
    private BlockState connections(BlockState s, net.minecraft.world.level.LevelReader level, BlockPos pos){for(Direction d:Direction.values())s=s.setValue(prop(d),connects(level.getBlockState(pos.relative(d))));return s;}
    // Направление → соответствующее свойство.
    private BooleanProperty prop(Direction d){return switch(d){case NORTH->NORTH;case EAST->EAST;case SOUTH->SOUTH;case WEST->WEST;case UP->UP;case DOWN->DOWN;};}
    // При установке сразу подключаем соседей.
    @Override public BlockState getStateForPlacement(BlockPlaceContext c){return connections(defaultBlockState(),c.getLevel(),c.getClickedPos());}
    @Override protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess ticks, BlockPos pos, Direction direction, BlockPos neighborPos, BlockState neighborState, RandomSource random) {
        return state.setValue(prop(direction), connects(neighborState));
    }
    // Форма «руки» для направления.
    private VoxelShape arm(Direction d){return switch(d){case NORTH->ARMS[0];case EAST->ARMS[1];case SOUTH->ARMS[2];case WEST->ARMS[3];case UP->ARMS[4];case DOWN->ARMS[5];};}
    // Общая форма = центр + подключённые руки.
    @Override protected VoxelShape getShape(BlockState s,BlockGetter w,BlockPos p,CollisionContext c){VoxelShape v=CENTER;for(Direction d:Direction.values())if(s.getValue(prop(d)))v=Shapes.or(v,arm(d));return v;}
    @Override protected VoxelShape getCollisionShape(BlockState s,BlockGetter w,BlockPos p,CollisionContext c){return getShape(s,w,p,c);}
}

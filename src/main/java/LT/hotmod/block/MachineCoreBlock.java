package LT.hotmod.block;

import LT.hotmod.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** «Блок внутренностей машины». Является якорем: именно в нём хранится состояние собранной структуры. */
public class MachineCoreBlock extends BaseEntityBlock {
    // Свойство состояния: собрана ли структура. Если да — сам блок не рисуется, вместо него наложенная модель.
    public static final BooleanProperty FORMED = BooleanProperty.create("formed");
    public MachineCoreBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(FORMED, false));
    }
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FORMED);
    }
    // Собранное ядро невидимо, несобранное рисуется как обычный блок.
    @Override protected RenderShape getRenderShape(BlockState state) {
        return state.getValue(FORMED) ? RenderShape.INVISIBLE : RenderShape.MODEL;
    }

    // ПКМ по собранному ядру открывает GUI (только на сервере).
    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide() && state.getValue(FORMED)
                && level.getBlockEntity(pos) instanceof MachineCoreBlockEntity be
                && player instanceof ServerPlayer sp) {
            sp.openMenu(be);
        }
        return InteractionResult.SUCCESS;
    }

    // Создаёт блок-сущность, в которой хранится состояние структуры.
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new MachineCoreBlockEntity(pos, state);
    }

    // Тикер только на сервере: раз в секунду проверяет, цела ли структура.
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (level.isClientSide()) {
            return null;
        }
        return createTickerHelper(type, ModBlockEntities.MACHINE_CORE, MachineCoreBlockEntity::serverTick);
    }
}

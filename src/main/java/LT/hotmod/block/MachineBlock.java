package LT.hotmod.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

/** Технический блок с GUI и обработкой предметов. */
public class MachineBlock extends Block {
    // Горизонтальное направление, куда «смотрит» станция.
    public static final EnumProperty<Direction> FACING = BlockStateProperties.HORIZONTAL_FACING;

    // Тип станции (id): от него зависят рецепты и GUI.
    private final String machineId;

    public MachineBlock(Properties properties, String machineId) {
        super(properties);
        this.machineId = machineId;
        registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH));
    }

    public String machineId() {
        return machineId;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    // При установке станция поворачивается лицом к игроку.
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    // Поворот и отражение блока (структуры, команды, инструменты) — меняем FACING.
    @Override
    protected BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    protected BlockState mirror(BlockState state, Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(FACING)));
    }

    // ПКМ открывает GUI станции на сервере.
    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide() && level.getBlockEntity(pos) instanceof MachineBlockEntity be
                && player instanceof ServerPlayer serverPlayer) {
            serverPlayer.openMenu(be);
        }
        return InteractionResult.SUCCESS;
    }

    // Версия блока с блок-сущностью (MachineBlockEntity): именно она хранит предметы, прогресс, ресурсы и тикает на сервере.
    public static class AsEntity extends MachineBlock implements EntityBlock {
        public AsEntity(Properties properties, String machineId) {
            super(properties, machineId);
        }

        // Создаёт блок-сущность с типом станции.
        @Override
        public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
            return new MachineBlockEntity(pos, state, machineId());
        }

        // Тикер только на сервере: вызывает MachineBlockEntity.serverTick.
        @Nullable
        @Override
        public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
            return level.isClientSide() ? null
                    : (lvl, p, s, be) -> {
                        if (be instanceof MachineBlockEntity machine) {
                            MachineBlockEntity.serverTick(lvl, p, s, machine);
                        }
                    };
        }

        @Override
        protected RenderShape getRenderShape(BlockState state) {
            return RenderShape.MODEL;
        }
    }
}

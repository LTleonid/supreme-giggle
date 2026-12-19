package LT.hotmod.block;

import LT.hotmod.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;

/** Invisible solid replacement; kind preserves the original block for validation and restoration. */
public class HiddenPartBlock extends Block {
    // KINDS — символы схем (c,i,e,f,p,n,g,b,m); KIND хранит индекс символа, то есть каким блоком эта часть была до сборки.
    public static final String KINDS = "ciefpngbm";
    public static final IntegerProperty KIND = IntegerProperty.create("kind", 0, KINDS.length() - 1);

    public HiddenPartBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(KIND);
    }

    // Часть не рисуется: вместо неё игрок видит наложенную модель.
    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.INVISIBLE;
    }

    /** ПКМ по любой части собранной машины открывает GUI ядра. */
    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (level.isClientSide()) {
            return InteractionResult.SUCCESS;
        }
        if (player instanceof ServerPlayer sp) {
            MachineCoreBlockEntity core = findCore(level, pos);
            if (core != null && core.isFormed()) {
                sp.openMenu(core);
                return InteractionResult.SUCCESS;
            }
        }
        return InteractionResult.PASS;
    }

    // Ищет ближайшее собранное ядро в радиусе 4 блока (структуры небольшие).
    private static MachineCoreBlockEntity findCore(Level level, BlockPos origin) {
        // Search nearby for formed machine core (structures are small, ~5 block radius).
        for (int dy = -4; dy <= 4; dy++) {
            for (int dx = -4; dx <= 4; dx++) {
                for (int dz = -4; dz <= 4; dz++) {
                    BlockPos at = origin.offset(dx, dy, dz);
                    if (level.getBlockEntity(at) instanceof MachineCoreBlockEntity core && core.isFormed()) {
                        return core;
                    }
                }
            }
        }
        return null;
    }

    // Создаёт невидимую часть, «запоминающую» исходный блок по символу схемы.
    public static BlockState hidden(char symbol) {
        int index = KINDS.indexOf(symbol);
        if (index < 0) throw new IllegalArgumentException("Unknown part " + symbol);
        return ModBlocks.HIDDEN_PART.defaultBlockState().setValue(KIND, index);
    }

    // Обратное преобразование: по невидимой части возвращает исходный блок (для проверки структуры и разборки).
    public static BlockState original(BlockState state) {
        if (!state.is(ModBlocks.HIDDEN_PART)) return state;
        return switch (KINDS.charAt(state.getValue(KIND))) {
            case 'm' -> ModBlocks.MACHINE_CORE.defaultBlockState();
            case 'c' -> ModBlocks.COPPER_CASING.defaultBlockState();
            case 'i' -> ModBlocks.IRON_CASING.defaultBlockState();
            case 'e' -> ModBlocks.ENERGY_PORT.defaultBlockState();
            case 'f' -> ModBlocks.FLUID_PORT.defaultBlockState();
            case 'p' -> ModBlocks.ITEM_PORT.defaultBlockState();
            case 'n' -> Blocks.PISTON.defaultBlockState().setValue(BlockStateProperties.FACING, Direction.UP);
            case 'g' -> Blocks.GLASS.defaultBlockState();
            case 'b' -> Blocks.BLUE_ICE.defaultBlockState();
            default -> throw new IllegalStateException("Unknown part");
        };
    }
}

package LT.hotmod.multiblock;

import LT.hotmod.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Predicate;

/** Реестр структур и правил символов. Схемы взяты из файлов «слои многоблочки.txt». */
public final class Structures {
    /*
     * c - медный корпус      i - железный корпус
     * e - энерго порт        f - жидкостный порт     p - предметный порт
     * m - внутренности машины (якорь)
     * n - поршень, смотрящий вверх    g - стекло    b - синий лёд
     */
    private static final Map<Character, Predicate<BlockState>> RULES = Map.of(
            'c', s -> s.is(ModBlocks.COPPER_CASING),
            'i', s -> s.is(ModBlocks.IRON_CASING),
            'e', s -> s.is(ModBlocks.ENERGY_PORT),
            'f', s -> s.is(ModBlocks.FLUID_PORT),
            'p', s -> s.is(ModBlocks.ITEM_PORT),
            'm', s -> s.is(ModBlocks.MACHINE_CORE),
            // Поршень подходит только смотрящий вверх и не выдвинутый.
            'n', s -> s.is(Blocks.PISTON)
                    && s.getValue(BlockStateProperties.FACING) == Direction.UP
                    && !s.getValue(BlockStateProperties.EXTENDED),
            'g', s -> s.is(Blocks.GLASS),
            'b', s -> s.is(Blocks.BLUE_ICE)
    );

    /** Мешалка: слои снизу вверх, строки как в исходной схеме. */
    public static final MultiblockStructure CRYO_MIXER = new MultiblockStructure("cryo_mixer", 2, 'm', new String[][]{
            {"pf", "ef"},
            {"im", "mi"}
    });

    /** Насосная станция: слои снизу вверх. */
    public static final MultiblockStructure PUMP_STATION = new MultiblockStructure("pump_station", 1, 'm', new String[][]{
            {"cec", "fmf", "cec"},
            {"igi", "gmg", "igi"},
            {"igi", "gng", "igi"},
            {"iii", "iii", "iii"}
    });

    /** Охлаждающая станция: слои снизу вверх. */
    public static final MultiblockStructure COOLING_STATION = new MultiblockStructure("cooling_station", 0, 'm', new String[][]{
            {"cec", "fmf", "cec"},
            {"ibi", "bmb", "ibi"},
            {"ibi", "bbb", "ibi"}
    });

    // Паровая турбина: слои снизу вверх.
    public static final MultiblockStructure STEAM_TURBINE = new MultiblockStructure("steam_turbine", 1, 'm', new String[][]{
            {"cec", "fmf", "cec"},
            {"iii", "imi", "iii"},
            {"iei", "iii", "iei"}
    });

    // Список всех структур: по нему ищем структуру при ударе молотком и листаем чертёж.
    public static final List<MultiblockStructure> ALL = List.of(CRYO_MIXER, PUMP_STATION, COOLING_STATION, STEAM_TURBINE);

    private Structures() {
    }

    // Правило для символа схемы; для неизвестного символа бросает ошибку (опечатка в схеме).
    public static Predicate<BlockState> rule(char symbol) {
        Predicate<BlockState> rule = RULES.get(symbol);
        if (rule == null) {
            throw new IllegalStateException("Нет правила для символа '" + symbol + "'");
        }
        return rule;
    }

    /** Тип порта для символа схемы или null, если это не порт. */
    public static PortType portType(char symbol) {
        return switch (symbol) {
            case 'e' -> PortType.ENERGY;
            case 'f' -> PortType.FLUID;
            case 'p' -> PortType.ITEM;
            default -> null;
        };
    }

    // Находит структуру по id (ядро берёт её по сохранённому id при загрузке мира).
    public static MultiblockStructure byId(String id) {
        for (MultiblockStructure structure : ALL) {
            if (structure.id().equals(id)) {
                return structure;
            }
        }
        return null;
    }

    /** Блок мода, который может быть частью структуры (для сообщения «собрано неверно»). */
    public static boolean isModStructureBlock(BlockState state) {
        return state.is(ModBlocks.COPPER_CASING) || state.is(ModBlocks.IRON_CASING)
                || state.is(ModBlocks.ENERGY_PORT) || state.is(ModBlocks.FLUID_PORT)
                || state.is(ModBlocks.ITEM_PORT) || state.is(ModBlocks.MACHINE_CORE);
    }

    /**
     * Ищет структуру, в которую входит кликнутый блок: перебираются все структуры, 4 поворота и каждая
     * клетка схемы, подходящая под кликнутый блок. Поэтому по молотку можно бить в любой блок конструкции.
     */
    public static Optional<StructureMatch> find(Level level, BlockPos clicked) {
        BlockState clickedState = level.getBlockState(clicked);
        for (MultiblockStructure structure : ALL) {
            for (int turns = 0; turns < 4; turns++) {
                for (MultiblockStructure.Cell cell : structure.cells()) {
                    if (!rule(cell.symbol()).test(clickedState)) {
                        continue;
                    }
                    int[] r = MultiblockStructure.rotate(cell.dx(), cell.dz(), turns);
                    BlockPos anchor = clicked.offset(-r[0], -cell.dy(), -r[1]);
                    if (structure.checkAt(level, anchor, turns, false)) {
                        return Optional.of(new StructureMatch(structure, anchor, turns));
                    }
                }
            }
        }
        return Optional.empty();
    }
    /** Ближайший по числу совпавших клеток вариант; не изменяет мир. */
    public static String diagnose(Level level, BlockPos clicked) {
        BlockState clickedState = level.getBlockState(clicked);
        // best — максимум совпавших клеток. По нему выбираем самый похожий вариант
        // и пишем игроку, чего именно не хватает.
        int best = -1;
        String result = "Нет подходящего шаблона";
        for (MultiblockStructure structure : ALL) {
            for (int turns = 0; turns < 4; turns++) {
                for (MultiblockStructure.Cell cell : structure.cells()) {
                    if (!rule(cell.symbol()).test(clickedState)) continue;
                    int[] r = MultiblockStructure.rotate(cell.dx(), cell.dz(), turns);
                    BlockPos anchor = clicked.offset(-r[0], -cell.dy(), -r[1]);
                    int score = 0;
                    String mismatch = "";
                    for (MultiblockStructure.Cell expected : structure.cells()) {
                        BlockPos at = structure.worldPos(anchor, expected, turns);
                        if (level.hasChunkAt(at) && rule(expected.symbol()).test(level.getBlockState(at))) {
                            score++;
                        } else if (mismatch.isEmpty()) {
                            mismatch = "ожидается '" + expected.symbol() + "' в " + at.toShortString()
                                    + ", найдено " + (level.hasChunkAt(at) ? level.getBlockState(at).getBlock().getName().getString() : "незагруженный чанк");
                        }
                    }
                    if (score > best) {
                        best = score;
                        result = structure.id() + " (" + score + "/" + structure.cells().size() + "): " + mismatch;
                    }
                }
            }
        }
        return result;
    }

}

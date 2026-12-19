package LT.hotmod;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;

/**
 * Послойное описание мультиблочной структуры.
 * Слои задаются строками (каждая строка — ряд по Z, символ — блок по X).
 * Контроллер (MainBlockChar) — точка отсчёта; координаты остальных клеток
 * пересчитываются относительно него при {@link #compile()}.
 *
 * <pre>
 * MultiblockBuilder b = new MultiblockBuilder()
 *     .controller('m')
 *     .addRule('c', ModBlocks.COPPER_CASING)
 *     .addRule('m', ModBlocks.MACHINE_CORE)
 *     .addRule(' ', "air", s -> s.isAir())
 *     .addLayer("ccc", "cmc", "ccc")
 *     .compile();
 * b.check(level, corePos); // true если структура собрана
 * </pre>
 */
public class MultiblockBuilder {

    // Правило для символа: имя (для сообщений) и проверка состояния блока.
    public record BlockRule(String name, Predicate<BlockState> predicate) {}

    /** Относительная клетка после compile (0,0,0 = контроллер). */
    public record Cell(int dx, int dy, int dz, BlockRule rule, char symbol) {}

    // Данные построителя: слои, правила символов, символ контроллера, смещение контроллера и скомпилированные клетки.
    private final List<String[]> layerArray = new ArrayList<>();
    private final Map<Character, BlockRule> rules = new HashMap<>();
    private char mainBlockChar = 'm';
    private BlockPos mainBlockPosOffset;
    private final List<Cell> cells = new ArrayList<>();
    private boolean compiled = false;
    private String id = "unnamed";

    public MultiblockBuilder id(String id) {
        this.id = id;
        return this;
    }

    public String id() {
        return id;
    }

    /** Символ контроллера (якоря) в паттерне. */
    public MultiblockBuilder controller(char symbol) {
        this.mainBlockChar = symbol;
        return this;
    }

    // Добавляет слой: каждая строка — ряд по Z, символ — блок по X.
    public MultiblockBuilder addLayer(String... rows) {
        this.layerArray.add(rows);
        return this;
    }

    // Привязывает символ к произвольному условию проверки блока.
    public MultiblockBuilder addRule(char symbol, String name, Predicate<BlockState> predicate) {
        rules.put(symbol, new BlockRule(name, predicate));
        return this;
    }

    public MultiblockBuilder addRule(char symbol, Block block) {
        return addRule(symbol, block.getDescriptionId(), state -> state.is(block));
    }

    /** Любой блок (wildcard). */
    public MultiblockBuilder any(char symbol) {
        return addRule(symbol, "any", s -> true);
    }

    /** Воздух / заменяемый. */
    public MultiblockBuilder air(char symbol) {
        return addRule(symbol, "air", BlockState::isAir);
    }

    // Разбирает слои в клетки, ищет контроллер и пересчитывает координаты так, чтобы контроллер был (0,0,0).
    // Бросает ошибку при неизвестном символе или отсутствии контроллера.
    public MultiblockBuilder compile() {
        cells.clear();
        mainBlockPosOffset = null;
        for (int y = 0; y < layerArray.size(); y++) {
            String[] rows = layerArray.get(y);
            for (int z = 0; z < rows.length; z++) {
                String row = rows[z];
                for (int x = 0; x < row.length(); x++) {
                    char block = row.charAt(x);
                    if (!rules.containsKey(block)) {
                        throw new IllegalStateException("Multiblock '" + id + "': нет правила для символа '" + block + "'");
                    }
                    if (block == mainBlockChar) {
                        mainBlockPosOffset = new BlockPos(x, y, z);
                    }
                    cells.add(new Cell(x, y, z, rules.get(block), block));
                }
            }
        }
        if (mainBlockPosOffset == null) {
            throw new IllegalStateException("Multiblock '" + id + "': в паттерне нет контроллера '" + mainBlockChar + "'");
        }
        // Пересчёт относительно контроллера
        List<Cell> relative = new ArrayList<>();
        for (Cell c : cells) {
            relative.add(new Cell(
                    c.dx - mainBlockPosOffset.getX(),
                    c.dy - mainBlockPosOffset.getY(),
                    c.dz - mainBlockPosOffset.getZ(),
                    c.rule,
                    c.symbol
            ));
        }
        cells.clear();
        cells.addAll(relative);
        compiled = true;
        return this;
    }

    // Копия списка клеток (при необходимости сначала компилирует).
    public List<Cell> cells() {
        ensureCompiled();
        return List.copyOf(cells);
    }

    /** Проверка без поворота. */
    public boolean check(Level level, BlockPos controllerPos) {
        return check(level, controllerPos, 0);
    }

    /**
     * Проверка с поворотом вокруг Y (0..3 = 0°..270° по часовой).
     * Поворот применяется к dx/dz относительно контроллера.
     */
    public boolean check(Level level, BlockPos controllerPos, int turns) {
        ensureCompiled();
        turns &= 3;
        for (Cell cell : cells) {
            int[] r = rotate(cell.dx, cell.dz, turns);
            BlockPos pos = controllerPos.offset(r[0], cell.dy, r[1]);
            if (!level.hasChunkAt(pos)) {
                return false;
            }
            if (!cell.rule.predicate().test(level.getBlockState(pos))) {
                return false;
            }
        }
        return true;
    }

    /** Поворот (dx, dz) на turns*90° по часовой (вид сверху). */
    public static int[] rotate(int dx, int dz, int turns) {
        turns &= 3;
        return switch (turns) {
            case 1 -> new int[]{-dz, dx};
            case 2 -> new int[]{-dx, -dz};
            case 3 -> new int[]{dz, -dx};
            default -> new int[]{dx, dz};
        };
    }

    // Лениво компилирует схему при первом обращении.
    private void ensureCompiled() {
        if (!compiled) {
            compile();
        }
    }
}

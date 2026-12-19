package LT.hotmod.multiblock;

import net.minecraft.core.BlockPos;
import LT.hotmod.block.HiddenPartBlock;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.List;

/**
 * Описание одной структуры по слоям (как в файлах «слои многоблочки.txt»).
 *
 * <p>Схема читается как ВИД СВЕРХУ: строка слоя идёт с севера на юг, столбец — с запада на восток.
 * Слои перечисляются снизу вверх. Пробел в схеме = «здесь может быть что угодно».
 *
 * <p>Одни и те же клетки (с учётом поворота) используются и для проверки сборки, и для списка портов
 * готовой конструкции, и для ориентации наложенной модели — поэтому порты всегда совпадают.
 */
public final class MultiblockStructure {
    /** Клетка структуры относительно якоря (dx — на восток, dz — на юг, dy — вверх). */
    public record Cell(int dx, int dy, int dz, char symbol) {
    }

    /** Порт готовой конструкции. */
    public record Port(PortType type, BlockPos pos) {
    }

    // Поля: id, доворот модели, размеры схемы, позиция якоря в схеме (колонка, ряд, слой) и список клеток.
    private final String id;
    private final int modelTurns;
    private final int cols;
    private final int rows;
    private final int anchorCol;
    private final int anchorRow;
    private final int anchorLayer;
    private final List<Cell> cells = new ArrayList<>();

    /**
     * @param id          идентификатор (совпадает с именем модели/текстуры и ключом перевода)
     * @param modelTurns  на сколько четвертей по часовой повернуть модель, чтобы её порты совпали со схемой
     * @param anchorSymbol символ якоря (блок внутренностей); берётся первый по слоям снизу вверх
     * @param layers      layers[y][строка]
     */
    public MultiblockStructure(String id, int modelTurns, char anchorSymbol, String[][] layers) {
        this.id = id;
        this.modelTurns = modelTurns & 3;
        this.rows = layers[0].length;
        this.cols = layers[0][0].length();

        // Ищем якорь: первая клетка с символом якоря, перебирая слои снизу вверх.
        int ac = -1;
        int ar = -1;
        int al = -1;
        for (int y = 0; y < layers.length && al < 0; y++) {
            for (int r = 0; r < layers[y].length && al < 0; r++) {
                int c = layers[y][r].indexOf(anchorSymbol);
                if (c >= 0) {
                    ac = c;
                    ar = r;
                    al = y;
                }
            }
        }
        if (al < 0) {
            throw new IllegalArgumentException("Структура " + id + ": нет якоря '" + anchorSymbol + "'");
        }
        this.anchorCol = ac;
        this.anchorRow = ar;
        this.anchorLayer = al;

        // Переводим схему в список клеток со смещениями относительно якоря (пробелы пропускаем),
        // заодно проверяем, что все слои одного размера.
        for (int y = 0; y < layers.length; y++) {
            if (layers[y].length != rows) {
                throw new IllegalArgumentException("Структура " + id + ": слой " + y + " другой высоты");
            }
            for (int r = 0; r < rows; r++) {
                if (layers[y][r].length() != cols) {
                    throw new IllegalArgumentException("Структура " + id + ": слой " + y + " строка " + r + " другой длины");
                }
                for (int c = 0; c < cols; c++) {
                    char symbol = layers[y][r].charAt(c);
                    if (symbol != ' ') {
                        cells.add(new Cell(c - anchorCol, y - anchorLayer, r - anchorRow, symbol));
                    }
                }
            }
        }
    }

    // Геттеры: id структуры, доворот модели и список клеток.
    public String id() {
        return id;
    }

    public int modelTurns() {
        return modelTurns;
    }

    public List<Cell> cells() {
        return cells;
    }

    /** Поворот вектора (dx, dz) на {@code turns} четвертей по часовой стрелке (вид сверху, z — на юг). */
    public static int[] rotate(int dx, int dz, int turns) {
        for (int i = 0; i < (turns & 3); i++) {
            int t = dx;
            dx = -dz;
            dz = t;
        }
        return new int[]{dx, dz};
    }

    /** Позиция клетки в мире при данном якоре и повороте. */
    public BlockPos worldPos(BlockPos anchor, Cell cell, int turns) {
        int[] r = rotate(cell.dx(), cell.dz(), turns);
        return anchor.offset(r[0], cell.dy(), r[1]);
    }

    /**
     * Проверка структуры вокруг якоря.
     *
     * @param lenient если true, незагруженные чанки считаются «в порядке» (для периодической проверки)
     */
    public boolean checkAt(Level level, BlockPos anchor, int turns, boolean lenient) {
        for (Cell cell : cells) {
            // Для каждой клетки смотрим реальный блок в мире; скрытые части (HiddenPartBlock) приводим к исходному блоку.
            BlockPos pos = worldPos(anchor, cell, turns);
            if (!level.hasChunkAt(pos)) {
                if (lenient) {
                    continue;
                }
                return false;
            }
            if (!Structures.rule(cell.symbol()).test(HiddenPartBlock.original(level.getBlockState(pos)))) {
                return false;
            }
        }
        return true;
    }

    /** Порты (энерго/жидкостные/предметные) готовой конструкции. */
    public List<Port> ports(BlockPos anchor, int turns) {
        List<Port> result = new ArrayList<>();
        for (Cell cell : cells) {
            PortType type = Structures.portType(cell.symbol());
            if (type != null) {
                result.add(new Port(type, worldPos(anchor, cell, turns)));
            }
        }
        return result;
    }

    /**
     * Где рисовать наложенную модель относительно блока-якоря:
     * {x в половинках блока, y в блоках, z в половинках блока}. Точка — центр основания структуры.
     */
    public int[] modelOffset(int turns) {
        // Считаем центр основания схемы относительно якоря (в половинках блока), затем поворачиваем.
        int cx2 = (cols - 1) - 2 * anchorCol;
        int cz2 = (rows - 1) - 2 * anchorRow;
        int[] r = rotate(cx2, cz2, turns);
        return new int[]{r[0] + 1, -anchorLayer, r[1] + 1};
    }
}

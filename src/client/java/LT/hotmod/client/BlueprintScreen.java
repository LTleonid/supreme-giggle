package LT.hotmod.client;

import LT.hotmod.multiblock.MultiblockStructure;
import LT.hotmod.multiblock.Structures;
import LT.hotmod.registry.ModBlocks;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/** Client-only layer guide. Uses the exact cells and anchor of the formation checker. */
public class BlueprintScreen extends Screen {
    // Что показываем: номер структуры, номер слоя и поворот.
    private int machine = 0;
    private int layer = 0;
    private int rotation = 0;

    public BlueprintScreen() {
        super(Component.translatable("item.hotmod.blueprint"));
    }

    // Перестраивает кнопки после изменения выбора.
    private void refresh() {
        rebuildWidgets();
    }

    // Нижний и верхний слои (dy) выбранной структуры.
    private int minY() {
        return Structures.ALL.get(machine).cells().stream().mapToInt(MultiblockStructure.Cell::dy).min().orElse(0);
    }

    private int maxY() {
        return Structures.ALL.get(machine).cells().stream().mapToInt(MultiblockStructure.Cell::dy).max().orElse(0);
    }

    // Переведённое название выбранной структуры.
    private String name() {
        return Component.translatable("multiblock.hotmod." + Structures.ALL.get(machine).id()).getString();
    }

    // Название блока для подписи ячейки.
    private static String blockLabel(char symbol) {
        Block block = switch (symbol) {
            case 'c' -> ModBlocks.COPPER_CASING;
            case 'i' -> ModBlocks.IRON_CASING;
            case 'e' -> ModBlocks.ENERGY_PORT;
            case 'f' -> ModBlocks.FLUID_PORT;
            case 'p' -> ModBlocks.ITEM_PORT;
            case 'm' -> ModBlocks.MACHINE_CORE;
            case 'n' -> Blocks.PISTON;
            case 'g' -> Blocks.GLASS;
            case 'b' -> Blocks.BLUE_ICE;
            default -> Blocks.STONE;
        };
        return Component.translatable(block.getDescriptionId()).getString();
    }

    // Вспомогательный метод: добавляет кнопку на экран.
    private void button(String text, int x, int y, int w, int h, Runnable action) {
        addRenderableWidget(Button.builder(Component.literal(text), b -> action.run()).bounds(x, y, w, h).build());
    }

    // Строит экран: переключатели структуры, слоя и поворота, сетку выбранного слоя (вид сверху)
    // и кнопки «Проекция», «Убрать», «Закрыть».
    @Override
    protected void init() {
        int cx = width / 2;
        int top = Math.max(8, height / 2 - 105);
        button("<", cx - 130, top, 24, 20, () -> {
            machine = (machine + Structures.ALL.size() - 1) % Structures.ALL.size();
            layer = 0;
            refresh();
        });
        button(name(), cx - 102, top, 204, 20, () -> {});
        button(">", cx + 106, top, 24, 20, () -> {
            machine = (machine + 1) % Structures.ALL.size();
            layer = 0;
            refresh();
        });
        button("-", cx - 130, top + 24, 24, 20, () -> {
            layer = Math.max(0, layer - 1);
            refresh();
        });
        button("Слой " + (layer + 1) + "/" + (maxY() - minY() + 1), cx - 102, top + 24, 100, 20, () -> {});
        button("+", cx + 2, top + 24, 24, 20, () -> {
            layer = Math.min(maxY() - minY(), layer + 1);
            refresh();
        });
        button("↻ " + (rotation * 90) + "°", cx + 30, top + 24, 100, 20, () -> {
            rotation = (rotation + 1) % 4;
            refresh();
        });

        // Считаем границы схемы с учётом поворота, чтобы расположить сетку по центру.
        var cells = Structures.ALL.get(machine).cells();
        int minX = 0, maxX = 0, minZ = 0, maxZ = 0;
        for (var c : cells) {
            int[] r = MultiblockStructure.rotate(c.dx(), c.dz(), rotation);
            minX = Math.min(minX, r[0]);
            maxX = Math.max(maxX, r[0]);
            minZ = Math.min(minZ, r[1]);
            maxZ = Math.max(maxZ, r[1]);
        }
        int size = Math.min(48, Math.max(20, (height - 125) / Math.max(1, maxZ - minZ + 1)));
        int left = cx - (maxX - minX + 1) * size / 2;
        for (var c : cells) {
            if (c.dy() != minY() + layer) continue;
            int[] r = MultiblockStructure.rotate(c.dx(), c.dz(), rotation);
            boolean anchor = c.dx() == 0 && c.dy() == 0 && c.dz() == 0;
            String label = (anchor ? "* " : "") + blockLabel(c.symbol());
            // Truncate long names to fit the cell
            if (label.length() > 10) {
                label = label.substring(0, 9) + "…";
            }
            button(label, left + (r[0] - minX) * size, top + 50 + (r[1] - minZ) * size, size - 1, size - 1, () -> {});
        }

        // «Проекция» включает режим размещения подсветки в мире, «Убрать» — выключает.
        button("Проекция", cx - 130, top + 206, 84, 20, () -> {
            BlueprintProjection.arm(Structures.ALL.get(machine), rotation);
            onClose();
        });
        button("Убрать", cx - 42, top + 206, 84, 20, () -> {
            BlueprintProjection.clear();
            onClose();
        });
        button("Закрыть", cx + 46, top + 206, 84, 20, this::onClose);
    }

    // Игра не ставится на паузу, пока открыт чертёж.
    @Override
    public boolean isPauseScreen() {
        return false;
    }
}

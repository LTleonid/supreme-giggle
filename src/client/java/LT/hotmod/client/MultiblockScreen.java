package LT.hotmod.client;

import LT.hotmod.machine.MultiblockMenu;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

/** GUI собранной многоблочной конструкции — статус и ресурсы. */
public class MultiblockScreen extends AbstractContainerScreen<MultiblockMenu> {

    // Размер окна 176×186.
    public MultiblockScreen(MultiblockMenu menu, Inventory inv, Component title) {
        super(menu, inv, title, 176, 186);
    }

    // Рисует GUI собранной машины: индикатор «собрана», три шкалы (энергия, жидкость, крио),
    // цветную полосу типа структуры и инвентарь игрока.
    @Override
    public void extractBackground(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
        int x = (width - imageWidth) / 2;
        int y = (height - imageHeight) / 2;
        String id = menu.structureId();
        int accent = switch (id) {
            case "cryo_mixer" -> 0xFF60E8FF;
            case "pump_station" -> 0xFF2090E0;
            case "cooling_station" -> 0xFF40C0A0;
            case "steam_turbine" -> 0xFFFFCC40;
            default -> 0xFF80FF80;
        };

        // Frame
        g.fill(x, y, x + imageWidth, y + imageHeight, 0xFF12121A);
        g.fill(x + 1, y + 1, x + imageWidth - 1, y + imageHeight - 1, 0xFF2A2A38);
        g.fill(x + 3, y + 3, x + imageWidth - 3, y + imageHeight - 3, 0xFF1C1C28);

        // Header
        g.fill(x + 4, y + 4, x + imageWidth - 4, y + 18, 0xFF0A0A12);
        g.fill(x + 4, y + 18, x + imageWidth - 4, y + 19, accent);

        // Status panel
        g.fill(x + 8, y + 24, x + imageWidth - 8, y + 96, 0xFF181822);

        // Formed indicator
        int statusColor = menu.formed() ? 0xFF40FF80 : 0xFFFF4040;
        g.fill(x + 14, y + 30, x + 22, y + 38, statusColor);

        // Three big resource bars
        bar(g, x + 30, y + 30, 16, 58, menu.energy(), menu.maxEnergy(), 0xFFE8C010, 0xFF4A3A00);
        bar(g, x + 60, y + 30, 16, 58, menu.fluid(), menu.maxFluid(), 0xFF2090E0, 0xFF0A2848);
        bar(g, x + 90, y + 30, 16, 58, menu.cryo(), menu.maxCryo(), 0xFF60E8FF, 0xFF184858);

        // Accent strip for structure type
        g.fill(x + 120, y + 30, x + imageWidth - 14, y + 88, accent & 0x40FFFFFF | 0x20000000);
        g.fill(x + 120, y + 30, x + 122, y + 88, accent);

        // Player inventory
        g.fill(x + 6, y + 100, x + imageWidth - 6, y + imageHeight - 6, 0xFF181822);
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                slot(g, x + 7 + col * 18, y + 103 + row * 18);
            }
        }
        for (int col = 0; col < 9; col++) {
            slot(g, x + 7 + col * 18, y + 161);
        }
    }

    // Вертикальная шкала: значение v из max.
    private static void bar(GuiGraphicsExtractor g, int x, int y, int w, int h, int v, int max, int fill, int empty) {
        g.fill(x, y, x + w, y + h, 0xFF0A0A10);
        g.fill(x + 1, y + 1, x + w - 1, y + h - 1, empty);
        int fh = max > 0 ? (int) ((long) v * (h - 2) / max) : 0;
        if (fh > 0) g.fill(x + 1, y + h - 1 - fh, x + w - 1, y + h - 1, fill);
    }

    // Рамка слота.
    private static void slot(GuiGraphicsExtractor g, int x, int y) {
        g.fill(x, y, x + 18, y + 18, 0xFF0A0A10);
        g.fill(x + 1, y + 1, x + 17, y + 17, 0xFF2A2A38);
    }
}

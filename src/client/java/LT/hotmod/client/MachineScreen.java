package LT.hotmod.client;

import LT.hotmod.machine.MachineMenu;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

/** Кастомный промышленный GUI без текстуры печки. */
public class MachineScreen extends AbstractContainerScreen<MachineMenu> {

    // Размер окна 176×166.
    public MachineScreen(MachineMenu menu, Inventory inv, Component title) {
        super(menu, inv, title, 176, 166);
    }

    // Рисует GUI станции без текстур: рамка, шапка, шкалы ресурсов (только нужные этой станции),
    // слоты, полоса прогресса, инвентарь игрока.
    @Override
    public void extractBackground(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
        int x = (width - imageWidth) / 2;
        int y = (height - imageHeight) / 2;
        String id = menu.machineId();
        int accent = accent(id);

        // Outer
        g.fill(x, y, x + imageWidth, y + imageHeight, 0xFF1E1E28);
        g.fill(x + 1, y + 1, x + imageWidth - 1, y + imageHeight - 1, 0xFF3A3A48);
        g.fill(x + 3, y + 3, x + imageWidth - 3, y + imageHeight - 3, 0xFF2C2C38);

        // Header
        g.fill(x + 4, y + 4, x + imageWidth - 4, y + 16, 0xFF15151C);
        g.fill(x + 4, y + 16, x + imageWidth - 4, y + 17, accent);

        // Machine zone
        g.fill(x + 6, y + 20, x + imageWidth - 6, y + 78, 0xFF222230);

        // Resource bars
        int bx = x + 10;
        int by = y + 24;
        if (hasEnergy(id)) {
            bar(g, bx, by, 12, 48, menu.energy(), menu.maxEnergy(), 0xFFE8C010, 0xFF4A3A00);
            bx += 18;
        }
        if (hasFluid(id)) {
            bar(g, bx, by, 12, 48, menu.fluid(), menu.maxFluid(), 0xFF2090E0, 0xFF0A2848);
            bx += 18;
        }
        if (hasCryo(id)) {
            bar(g, bx, by, 12, 48, menu.cryo(), menu.maxCryo(), 0xFF60E8FF, 0xFF184858);
        }

        // Input / output slot frames at menu positions
        slotFrame(g, x + 55, y + 34, accent);
        slotFrame(g, x + 115, y + 34, accent);

        // Progress bar between slots
        int max = menu.maxProgress();
        int p = menu.progress();
        int trackX = x + 79, trackY = y + 40;
        g.fill(trackX, trackY, trackX + 30, trackY + 8, 0xFF101018);
        int pw = max > 0 ? p * 30 / max : 0;
        if (pw > 0) g.fill(trackX, trackY, trackX + pw, trackY + 8, accent);
        // arrow tip
        g.fill(trackX + 30, trackY + 1, trackX + 34, trackY + 7, 0xFF101018);

        // Player inventory zone
        g.fill(x + 6, y + 82, x + imageWidth - 6, y + imageHeight - 6, 0xFF222230);
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                slotFrame(g, x + 7 + col * 18, y + 83 + row * 18, 0xFF555566);
            }
        }
        for (int col = 0; col < 9; col++) {
            slotFrame(g, x + 7 + col * 18, y + 141, 0xFF555566);
        }
    }

    // Цвет акцента для каждого типа станции.
    private static int accent(String id) {
        return switch (id) {
            case "crusher" -> 0xFFAAAAAA;
            case "alloy_smelter" -> 0xFFFF8020;
            case "steam_generator_lv1", "boiler" -> 0xFFFFCC40;
            case "fluid_condenser", "air_conditioner" -> 0xFF40C0FF;
            default -> 0xFF80FF80;
        };
    }

    // Какие шкалы показывать у какой станции: энергия, жидкость, крио.
    private static boolean hasEnergy(String id) {
        return id.equals("crusher") || id.equals("alloy_smelter")
                || id.equals("steam_generator_lv1") || id.equals("boiler");
    }
    private static boolean hasFluid(String id) {
        return id.equals("boiler") || id.equals("steam_generator_lv1")
                || id.equals("fluid_condenser") || id.equals("air_conditioner");
    }
    private static boolean hasCryo(String id) {
        return id.equals("air_conditioner");
    }

    // Вертикальная шкала: значение v из max; fill — цвет заполненной части, empty — пустой.
    private static void bar(GuiGraphicsExtractor g, int x, int y, int w, int h, int v, int max, int fill, int empty) {
        g.fill(x, y, x + w, y + h, 0xFF0A0A10);
        g.fill(x + 1, y + 1, x + w - 1, y + h - 1, empty);
        int fh = max > 0 ? (int) ((long) v * (h - 2) / max) : 0;
        if (fh > 0) g.fill(x + 1, y + h - 1 - fh, x + w - 1, y + h - 1, fill);
    }

    // Рамка слота с цветным кантом.
    private static void slotFrame(GuiGraphicsExtractor g, int x, int y, int border) {
        g.fill(x, y, x + 18, y + 18, 0xFF0A0A10);
        g.fill(x + 1, y + 1, x + 17, y + 17, 0xFF3A3A48);
        g.fill(x, y, x + 18, y + 1, border);
        g.fill(x, y + 17, x + 18, y + 18, border);
        g.fill(x, y, x + 1, y + 18, border);
        g.fill(x + 17, y, x + 18, y + 18, border);
    }
}

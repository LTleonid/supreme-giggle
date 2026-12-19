package LT.hotmod.client;

import LT.hotmod.machine.HeavyWorkbenchMenu;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

/** Индустриальный GUI продвинутого верстака — тот же стиль, что у рабочих станций. */
public class HeavyWorkbenchScreen extends AbstractContainerScreen<HeavyWorkbenchMenu> {

    // Размер окна 176×166, как у ванильных GUI.
    public HeavyWorkbenchScreen(HeavyWorkbenchMenu menu, Inventory inv, Component title) {
        super(menu, inv, title, 176, 166);
    }

    // Рисует фон GUI прямоугольниками (без текстуры): рамка, шапка, зона крафта, рамки слотов, зона инвентаря.
    @Override
    public void extractBackground(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
        int x = (width - imageWidth) / 2;
        int y = (height - imageHeight) / 2;
        int accent = 0xFF8080A0;

        // Outer
        g.fill(x, y, x + imageWidth, y + imageHeight, 0xFF1E1E28);
        g.fill(x + 1, y + 1, x + imageWidth - 1, y + imageHeight - 1, 0xFF3A3A48);
        g.fill(x + 3, y + 3, x + imageWidth - 3, y + imageHeight - 3, 0xFF2C2C38);

        // Header
        g.fill(x + 4, y + 4, x + imageWidth - 4, y + 16, 0xFF15151C);
        g.fill(x + 4, y + 16, x + imageWidth - 4, y + 17, accent);

        // Machine zone
        g.fill(x + 6, y + 20, x + imageWidth - 6, y + 78, 0xFF222230);

        // 3x3 crafting slot frames
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 3; col++) {
                slotFrame(g, x + 29 + col * 18, y + 16 + row * 18, accent);
            }
        }

        // Arrow / progress style separator
        int trackX = x + 90, trackY = y + 40;
        g.fill(trackX, trackY, trackX + 22, trackY + 8, 0xFF101018);
        g.fill(trackX + 22, trackY + 1, trackX + 26, trackY + 7, 0xFF101018);

        // Result slot frame
        slotFrame(g, x + 123, y + 34, accent);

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

    // Рисует рамку одного слота 18×18.
    private static void slotFrame(GuiGraphicsExtractor g, int x, int y, int border) {
        g.fill(x, y, x + 18, y + 18, 0xFF0A0A10);
        g.fill(x + 1, y + 1, x + 17, y + 17, 0xFF2A2A38);
        // subtle border tint
        g.fill(x, y, x + 18, y + 1, border & 0x60FFFFFF | 0x20000000);
        g.fill(x, y + 17, x + 18, y + 18, border & 0x60FFFFFF | 0x20000000);
        g.fill(x, y, x + 1, y + 18, border & 0x60FFFFFF | 0x20000000);
        g.fill(x + 17, y, x + 18, y + 18, border & 0x60FFFFFF | 0x20000000);
    }
}

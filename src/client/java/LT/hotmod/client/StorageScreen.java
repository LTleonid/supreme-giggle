package LT.hotmod.client;

import LT.hotmod.machine.StorageMenu;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

// Экран хранилища (27 слотов). Примечание: в HotmodClient он пока не зарегистрирован через MenuScreens.register.
public class StorageScreen extends AbstractContainerScreen<StorageMenu> {
    public StorageScreen(StorageMenu menu, Inventory inv, Component title) {
        super(menu, inv, title, 176, 168);
    }

    // Рисует фон: рамка, зона 27 слотов хранилища и инвентарь игрока.
    @Override
    public void extractBackground(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
        int x = (width - imageWidth) / 2;
        int y = (height - imageHeight) / 2;
        int accent = 0xFF71D98A;

        g.fill(x, y, x + imageWidth, y + imageHeight, 0xFF1E1E28);
        g.fill(x + 1, y + 1, x + imageWidth - 1, y + imageHeight - 1, 0xFF3A3A48);
        g.fill(x + 3, y + 3, x + imageWidth - 3, y + imageHeight - 3, 0xFF2C2C38);
        g.fill(x + 4, y + 4, x + imageWidth - 4, y + 16, 0xFF15151C);
        g.fill(x + 4, y + 16, x + imageWidth - 4, y + 17, accent);

        g.fill(x + 6, y + 18, x + imageWidth - 6, y + 74, 0xFF222230);
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                slotFrame(g, x + 7 + col * 18, y + 17 + row * 18);
            }
        }

        g.fill(x + 6, y + 84, x + imageWidth - 6, y + imageHeight - 6, 0xFF222230);
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                slotFrame(g, x + 7 + col * 18, y + 85 + row * 18);
            }
        }
        for (int col = 0; col < 9; col++) {
            slotFrame(g, x + 7 + col * 18, y + 143);
        }
    }

    // Рамка слота.
    private static void slotFrame(GuiGraphicsExtractor g, int x, int y) {
        g.fill(x, y, x + 18, y + 18, 0xFF0A0A10);
        g.fill(x + 1, y + 1, x + 17, y + 17, 0xFF2A2A38);
    }
}

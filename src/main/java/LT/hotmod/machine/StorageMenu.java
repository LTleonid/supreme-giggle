package LT.hotmod.machine;

import LT.hotmod.registry.ModMenus;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

// Меню хранилища: 27 слотов блока + инвентарь игрока.
public class StorageMenu extends AbstractContainerMenu {
    private final Container container;

    // Клиентский конструктор: пустой контейнер на 27 слотов.
    public StorageMenu(int syncId, Inventory playerInv) {
        this(syncId, playerInv, new SimpleContainer(27));
    }

    // Серверный конструктор: подключает настоящий инвентарь блока и расставляет слоты.
    public StorageMenu(int syncId, Inventory playerInv, Container container) {
        super(ModMenus.STORAGE, syncId);
        this.container = container;
        checkContainerSize(container, 27);
        // Сообщаем контейнеру, что его открыл игрок.
        container.startOpen(playerInv.player);

        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                addSlot(new Slot(container, col + row * 9, 8 + col * 18, 18 + row * 18));
            }
        }
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                addSlot(new Slot(playerInv, col + row * 9 + 9, 8 + col * 18, 84 + row * 18));
            }
        }
        for (int col = 0; col < 9; col++) {
            addSlot(new Slot(playerInv, col, 8 + col * 18, 142));
        }
    }

    // Shift+клик: из хранилища — игроку, от игрока — в хранилище.
    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        ItemStack result = ItemStack.EMPTY;
        Slot slot = slots.get(index);
        if (slot != null && slot.hasItem()) {
            ItemStack stack = slot.getItem();
            result = stack.copy();
            if (index < 27) {
                if (!moveItemStackTo(stack, 27, slots.size(), true)) return ItemStack.EMPTY;
            } else if (!moveItemStackTo(stack, 0, 27, false)) {
                return ItemStack.EMPTY;
            }
            if (stack.isEmpty()) slot.setByPlayer(ItemStack.EMPTY);
            else slot.setChanged();
        }
        return result;
    }

    @Override
    public boolean stillValid(Player player) {
        return container.stillValid(player);
    }

    // При закрытии сообщаем контейнеру об этом.
    @Override
    public void removed(Player player) {
        super.removed(player);
        container.stopOpen(player);
    }
}

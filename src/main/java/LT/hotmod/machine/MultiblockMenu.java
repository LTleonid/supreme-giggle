package LT.hotmod.machine;

import LT.hotmod.block.MachineCoreBlockEntity;
import LT.hotmod.registry.ModMenus;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/**
 * GUI собранной многоблочной машины.
 * Data: 0 energy, 1 maxEnergy, 2 fluid, 3 maxFluid, 4 cryo, 5 maxCryo, 6 structureKind, 7 formed
 */
public class MultiblockMenu extends AbstractContainerMenu {
    private final ContainerData data;

    // Клиентский конструктор: данные заполнит сервер.
    public MultiblockMenu(int syncId, Inventory playerInv) {
        this(syncId, playerInv, new SimpleContainerData(8));
    }

    // Серверный конструктор: слоты только инвентаря игрока (своих слотов у машины нет).
    public MultiblockMenu(int syncId, Inventory playerInv, ContainerData data) {
        super(ModMenus.MULTIBLOCK, syncId);
        this.data = data;
        // Player inventory only
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                this.addSlot(new Slot(playerInv, col + row * 9 + 9, 8 + col * 18, 104 + row * 18));
            }
        }
        for (int col = 0; col < 9; col++) {
            this.addSlot(new Slot(playerInv, col, 8 + col * 18, 162));
        }
        addDataSlots(data);
    }

    // Геттеры синхронизируемых значений.
    public int energy() { return data.get(0); }
    public int maxEnergy() { return Math.max(1, data.get(1)); }
    public int fluid() { return data.get(2); }
    public int maxFluid() { return Math.max(1, data.get(3)); }
    public int cryo() { return data.get(4); }
    public int maxCryo() { return Math.max(1, data.get(5)); }
    public int structureKind() { return data.get(6); }
    public boolean formed() { return data.get(7) != 0; }

    // Код типа → id структуры.
    public String structureId() {
        return switch (structureKind()) {
            case 1 -> "cryo_mixer";
            case 2 -> "pump_station";
            case 3 -> "cooling_station";
            case 4 -> "steam_turbine";
            default -> "unknown";
        };
    }

    // Shift+клик ничего не делает (в машине нет слотов).
    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        return ItemStack.EMPTY;
    }

    // Меню всегда доступно.
    @Override
    public boolean stillValid(Player player) {
        return true;
    }
}

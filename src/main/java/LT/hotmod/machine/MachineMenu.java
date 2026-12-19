package LT.hotmod.machine;

import LT.hotmod.block.MachineBlockEntity;
import LT.hotmod.registry.ModMenus;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

// Меню (GUI) станции: слот входа, слот выхода и инвентарь игрока.
// Числа (прогресс, ресурсы) приходят с сервера через ContainerData.
public class MachineMenu extends AbstractContainerMenu {
    private final Container container;
    private final ContainerData data;
    private final String machineId;

    // Клиентский конструктор: пустые контейнеры, значения заполнит сервер.
    public MachineMenu(int syncId, Inventory playerInv) {
        this(syncId, playerInv, new SimpleContainer(MachineBlockEntity.SLOT_COUNT),
                new SimpleContainerData(MachineBlockEntity.DATA_COUNT), "machine");
    }

    // Серверный конструктор: подключает настоящий инвентарь блока.
    public MachineMenu(int syncId, Inventory playerInv, Container container, ContainerData data, String machineId) {
        super(ModMenus.MACHINE, syncId);
        this.container = container;
        this.data = data;
        this.machineId = machineId == null ? "machine" : machineId; // server-side; client reads kind from data
        checkContainerSize(container, MachineBlockEntity.SLOT_COUNT);

        this.addSlot(new Slot(container, MachineBlockEntity.SLOT_INPUT, 56, 35));
        // Слот выхода: класть нельзя, только забирать.
        this.addSlot(new Slot(container, MachineBlockEntity.SLOT_OUTPUT, 116, 35) {
            @Override public boolean mayPlace(ItemStack stack) { return false; }
        });

        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                this.addSlot(new Slot(playerInv, col + row * 9 + 9, 8 + col * 18, 84 + row * 18));
            }
        }
        for (int col = 0; col < 9; col++) {
            this.addSlot(new Slot(playerInv, col, 8 + col * 18, 142));
        }
        addDataSlots(data);
    }

    public String machineId() {
        // On client, machineId string is default; use synced kind.
        return switch (data.get(8)) {
            case 1 -> "crusher";
            case 2 -> "steam_generator_lv1";
            case 3 -> "fluid_condenser";
            case 4 -> "air_conditioner";
            case 5 -> "boiler";
            case 6 -> "alloy_smelter";
            default -> machineId;
        };
    }

    // Геттеры синхронизируемых значений. Максимумы не меньше 1, чтобы GUI не делил на ноль.
    public int machineKind() { return data.get(8); }
    public int progress() { return data.get(0); }
    public int maxProgress() { return Math.max(1, data.get(1)); }
    public int energy() { return data.get(2); }
    public int maxEnergy() { return Math.max(1, data.get(3)); }
    public int fluid() { return data.get(4); }
    public int maxFluid() { return Math.max(1, data.get(5)); }
    public int cryo() { return data.get(6); }
    public int maxCryo() { return Math.max(1, data.get(7)); }

    // Shift+клик: из станции — в инвентарь игрока, из инвентаря — во входной слот.
    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        ItemStack result = ItemStack.EMPTY;
        Slot slot = this.slots.get(index);
        if (slot != null && slot.hasItem()) {
            ItemStack stack = slot.getItem();
            result = stack.copy();
            if (index < MachineBlockEntity.SLOT_COUNT) {
                if (!this.moveItemStackTo(stack, MachineBlockEntity.SLOT_COUNT, this.slots.size(), true)) {
                    return ItemStack.EMPTY;
                }
            } else if (!this.moveItemStackTo(stack, 0, 1, false)) {
                return ItemStack.EMPTY;
            }
            if (stack.isEmpty()) slot.setByPlayer(ItemStack.EMPTY);
            else slot.setChanged();
        }
        return result;
    }

    // Меню действительно, пока игрок может пользоваться блоком.
    @Override
    public boolean stillValid(Player player) {
        return container.stillValid(player);
    }
}

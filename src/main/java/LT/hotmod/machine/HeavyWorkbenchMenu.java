package LT.hotmod.machine;

import LT.hotmod.registry.ModMenus;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.inventory.TransientCraftingContainer;
import net.minecraft.world.inventory.ResultContainer;
import net.minecraft.world.inventory.CraftingContainer;

// Меню «тяжёлого» верстака: сетка крафта 3×3, слот результата и инвентарь игрока.
// Примечание: рецепт здесь не вычисляется, а блок сейчас открывает ванильный крафт (см. HeavyWorkbenchBlock).
public class HeavyWorkbenchMenu extends AbstractContainerMenu {
    // craftSlots — сетка 3×3, resultSlots — результат, access — доступ к миру (нужен для возврата предметов при закрытии).
    private final CraftingContainer craftSlots = new TransientCraftingContainer(this, 3, 3);
    private final ResultContainer resultSlots = new ResultContainer();
    private final ContainerLevelAccess access;

    // Клиентский конструктор (без позиции в мире).
    public HeavyWorkbenchMenu(int syncId, Inventory playerInv) {
        this(syncId, playerInv, ContainerLevelAccess.NULL);
    }

    // Основной конструктор: расставляет слоты (результат, сетка 3×3, инвентарь, хотбар).
    public HeavyWorkbenchMenu(int syncId, Inventory playerInv, ContainerLevelAccess access) {
        super(ModMenus.HEAVY_WORKBENCH, syncId);
        this.access = access;

        // Слот результата: класть в него предметы нельзя.
        addSlot(new Slot(resultSlots, 0, 124, 35) {
            @Override public boolean mayPlace(ItemStack stack) { return false; }
        });
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 3; col++) {
                addSlot(new Slot(craftSlots, col + row * 3, 30 + col * 18, 17 + row * 18));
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

    // Shift+клик пока не реализован (ничего не двигает).
    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        return ItemStack.EMPTY;
    }

    // Меню всегда доступно.
    @Override
    public boolean stillValid(Player player) {
        return true;
    }

    // При закрытии возвращаем игроку предметы из сетки крафта.
    @Override
    public void removed(Player player) {
        super.removed(player);
        access.execute((level, pos) -> clearContainer(player, craftSlots));
    }
}

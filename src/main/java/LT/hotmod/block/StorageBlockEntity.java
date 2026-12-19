package LT.hotmod.block;

import LT.hotmod.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.network.chat.Component;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import LT.hotmod.machine.StorageMenu;

// Инвентарь хранилища: 27 слотов, сохраняется в мир.
public class StorageBlockEntity extends BaseContainerBlockEntity {
    // Содержимое слотов.
    private NonNullList<ItemStack> items = NonNullList.withSize(27, ItemStack.EMPTY);

    public StorageBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.STORAGE, pos, state);
    }

    // Название по умолчанию в GUI.
    @Override
    protected Component getDefaultName() {
        return Component.translatable("block.hotmod.storage");
    }

    @Override
    protected NonNullList<ItemStack> getItems() {
        return items;
    }

    @Override
    protected void setItems(NonNullList<ItemStack> items) {
        this.items = items;
    }

    // Создаёт GUI хранилища.
    @Override
    protected AbstractContainerMenu createMenu(int syncId, Inventory inventory) {
        return new StorageMenu(syncId, inventory, this);
    }

    @Override
    public int getContainerSize() {
        return 27;
    }

    // Сохранение предметов в мир.
    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        ContainerHelper.saveAllItems(output, items);
    }

    // Загрузка предметов из мира.
    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        items = NonNullList.withSize(getContainerSize(), ItemStack.EMPTY);
        ContainerHelper.loadAllItems(input, items);
    }
}

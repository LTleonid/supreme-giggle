package LT.hotmod.block;

import LT.hotmod.machine.MachineMenu;
import LT.hotmod.machine.MachineRecipes;
import LT.hotmod.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.Containers;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jetbrains.annotations.Nullable;

/**
 * Техническая станция: предметы + прогресс + ресурсы (энергия / вода / криогенка).
 * ContainerData:
 * 0 progress, 1 maxProgress, 2 energy, 3 maxEnergy, 4 fluid, 5 maxFluid, 6 cryo, 7 maxCryo
 */
public class MachineBlockEntity extends BlockEntity implements MenuProvider, Container {
    // Слоты: вход (0) и выход (1). DATA_COUNT — сколько значений синхронизируется с GUI.
    public static final int SLOT_INPUT = 0;
    public static final int SLOT_OUTPUT = 1;
    public static final int SLOT_COUNT = 2;
    public static final int DATA_COUNT = 9;

    // Тип станции (crusher, boiler …): от него зависят рецепты, лимиты и расход ресурсов.
    private final String machineId;
    private final NonNullList<ItemStack> items = NonNullList.withSize(SLOT_COUNT, ItemStack.EMPTY);
    // Состояние работы: прогресс текущего рецепта и ресурсы (энергия, жидкость, криогенка) с максимумами.
    private int progress;
    private int maxProgress = 100;
    private int energy;
    private int maxEnergy = 10000;
    private int fluid;
    private int maxFluid = 8000;
    private int cryo;
    private int maxCryo = 4000;

    // Синхронизация с GUI: 0 прогресс, 1 макс. прогресс, 2-3 энергия, 4-5 жидкость, 6-7 крио, 8 код типа станции.
    private final ContainerData data = new ContainerData() {
        @Override public int get(int i) {
            return switch (i) {
                case 0 -> progress;
                case 1 -> maxProgress;
                case 2 -> energy;
                case 3 -> maxEnergy;
                case 4 -> fluid;
                case 5 -> maxFluid;
                case 6 -> cryo;
                case 7 -> maxCryo;
                case 8 -> switch (machineId) {
                    case "crusher" -> 1;
                    case "steam_generator_lv1" -> 2;
                    case "fluid_condenser" -> 3;
                    case "air_conditioner" -> 4;
                    case "boiler" -> 5;
                    case "alloy_smelter" -> 6;
                    default -> 0;
                };
                default -> 0;
            };
        }
        @Override public void set(int i, int v) {
            switch (i) {
                case 0 -> progress = v;
                case 1 -> maxProgress = v;
                case 2 -> energy = v;
                case 3 -> maxEnergy = v;
                case 4 -> fluid = v;
                case 5 -> maxFluid = v;
                case 6 -> cryo = v;
                case 7 -> maxCryo = v;
            }
        }
        @Override public int getCount() { return DATA_COUNT; }
    };

    public MachineBlockEntity(BlockPos pos, BlockState state) {
        this(pos, state, "machine");
    }

    // Основной конструктор: задаёт лимиты ресурсов в зависимости от типа станции.
    public MachineBlockEntity(BlockPos pos, BlockState state, String machineId) {
        super(ModBlockEntities.MACHINE, pos, state);
        this.machineId = machineId;
        // defaults per machine type
        switch (machineId) {
            case "steam_generator_lv1", "boiler" -> { maxEnergy = 20000; maxFluid = 16000; }
            case "fluid_condenser", "air_conditioner" -> { maxFluid = 12000; maxCryo = 8000; }
            case "alloy_smelter", "crusher" -> { maxEnergy = 15000; }
            default -> {}
        }
    }

    public String machineId() { return machineId; }
    public ContainerData data() { return data; }

    // Серверный тик: ищем рецепт для предмета во входном слоте, проверяем ресурсы и место на выходе,
    // копим прогресс и по завершении выдаём результат.
    // Генераторы (steam_generator_lv1, boiler) при работе добавляют энергию.
    public static void serverTick(Level level, BlockPos pos, BlockState state, MachineBlockEntity be) {
        ItemStack input = be.items.get(SLOT_INPUT);
        if (input.isEmpty()) {
            be.progress = 0;
            return;
        }
        var recipe = MachineRecipes.find(be.machineId, input);
        if (recipe.isEmpty()) {
            be.progress = 0;
            return;
        }
        MachineRecipes.Recipe r = recipe.get();
        be.maxProgress = r.time();

        // Resource cost by machine type (simple simulation)
        int needEnergy = switch (be.machineId) {
            case "crusher", "alloy_smelter" -> 5;
            default -> 0;
        };
        int needFluid = switch (be.machineId) {
            case "boiler", "steam_generator_lv1", "fluid_condenser" -> 2;
            default -> 0;
        };
        int needCryo = switch (be.machineId) {
            case "air_conditioner" -> 2;
            default -> 0;
        };
        // fluid_condenser: no cryo scale
        if (be.energy < needEnergy || be.fluid < needFluid || be.cryo < needCryo) {
            return;
        }

        ItemStack out = be.items.get(SLOT_OUTPUT);
        ItemStack result = r.output().copy();
        if (!out.isEmpty() && (!ItemStack.isSameItemSameComponents(out, result)
                || out.getCount() + result.getCount() > out.getMaxStackSize())) {
            return;
        }
        be.progress++;
        be.energy = Math.max(0, be.energy - needEnergy);
        be.fluid = Math.max(0, be.fluid - needFluid);
        be.cryo = Math.max(0, be.cryo - needCryo);

        // Generators produce resources
        if (be.machineId.equals("steam_generator_lv1") || be.machineId.equals("boiler")) {
            be.energy = Math.min(be.maxEnergy, be.energy + 20);
        }
        // fluid_condenser does not use cryo bar

        if (be.progress >= be.maxProgress) {
            be.progress = 0;
            input.shrink(1);
            if (out.isEmpty()) be.items.set(SLOT_OUTPUT, result);
            else out.grow(result.getCount());
            be.setChanged();
        }
    }

    // Выбрасывает содержимое слотов при поломке блока.
    public void drops(Level level, BlockPos pos) {
        Containers.dropContents(level, pos, this);
    }

    // Название в GUI: перевод block.hotmod.<id>.
    @Override public Component getDisplayName() {
        return Component.translatable("block.hotmod." + machineId);
    }

    @Nullable
    @Override public AbstractContainerMenu createMenu(int syncId, Inventory playerInv, Player player) {
        return new MachineMenu(syncId, playerInv, this, data, machineId);
    }

    // Дальше — стандартная реализация интерфейса Container (инвентарь на 2 слота):
    // размер, пустота, чтение/удаление/установка предметов, проверка доступности и очистка.
    @Override public int getContainerSize() { return SLOT_COUNT; }
    @Override public boolean isEmpty() {
        for (ItemStack s : items) if (!s.isEmpty()) return false;
        return true;
    }
    @Override public ItemStack getItem(int slot) { return items.get(slot); }
    @Override public ItemStack removeItem(int slot, int amount) {
        ItemStack r = ContainerHelper.removeItem(items, slot, amount);
        if (!r.isEmpty()) setChanged();
        return r;
    }
    @Override public ItemStack removeItemNoUpdate(int slot) {
        return ContainerHelper.takeItem(items, slot);
    }
    @Override public void setItem(int slot, ItemStack stack) {
        items.set(slot, stack);
        if (stack.getCount() > getMaxStackSize()) stack.setCount(getMaxStackSize());
        setChanged();
    }
    @Override public boolean stillValid(Player player) {
        return Container.stillValidBlockEntity(this, player);
    }
    @Override public void clearContent() { items.clear(); }

    // Сохранение в мир: предметы, прогресс и ресурсы.
    @Override
    protected void saveAdditional(ValueOutput output) {
        ContainerHelper.saveAllItems(output, items);
        output.putInt("Progress", progress);
        output.putInt("Energy", energy);
        output.putInt("Fluid", fluid);
        output.putInt("Cryo", cryo);
        super.saveAdditional(output);
    }

    // Загрузка из мира.
    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        ContainerHelper.loadAllItems(input, items);
        progress = input.getIntOr("Progress", 0);
        energy = input.getIntOr("Energy", 0);
        fluid = input.getIntOr("Fluid", 0);
        cryo = input.getIntOr("Cryo", 0);
    }
}

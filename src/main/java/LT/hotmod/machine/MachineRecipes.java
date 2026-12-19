package LT.hotmod.machine;

import LT.hotmod.registry.ModBlocks;
import LT.hotmod.registry.ModItems;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Простые рецепты технических станций (для GUI + JEI). */
public final class MachineRecipes {
    // Рецепт: на какой станции, какой вход, какой выход и сколько тиков.
    public record Recipe(String machineId, Item input, ItemStack output, int time) {}

    // Все рецепты станций (заполняются ниже в static-блоке).
    private static final List<Recipe> ALL = new ArrayList<>();

    // Заполнение рецептов по станциям: add(станция, вход, выход, время в тиках).
    static {
        // Дробилка
        add("crusher", Items.COBBLESTONE, new ItemStack(Items.GRAVEL), 80);
        add("crusher", Items.GRAVEL, new ItemStack(Items.SAND), 80);
        add("crusher", Items.IRON_ORE, new ItemStack(ModItems.IRON_DUST, 2), 100);
        add("crusher", Items.COPPER_ORE, new ItemStack(ModItems.COPPER_DUST, 2), 100);
        add("crusher", Items.GOLD_ORE, new ItemStack(ModItems.GOLDEN_DUST, 2), 100);
        add("crusher", Items.DIAMOND_ORE, new ItemStack(ModItems.DIAMOND_DUST, 2), 120);
        add("crusher", Items.LAPIS_ORE, new ItemStack(ModItems.LUPIS_DUST, 4), 100);
        add("crusher", Items.RAW_IRON, new ItemStack(ModItems.IRON_DUST), 60);
        add("crusher", Items.RAW_COPPER, new ItemStack(ModItems.COPPER_DUST), 60);
        add("crusher", Items.RAW_GOLD, new ItemStack(ModItems.GOLDEN_DUST), 60);

        // Паровой генератор — «топливо» → энергия-заглушка (уголь → пыль как побочный продукт)
        add("steam_generator_lv1", Items.COAL, new ItemStack(Items.REDSTONE, 2), 200);
        add("steam_generator_lv1", Items.CHARCOAL, new ItemStack(Items.REDSTONE, 2), 200);
        add("steam_generator_lv1", Items.COAL_BLOCK, new ItemStack(Items.REDSTONE, 18), 800);

        // Конденсатор жидкости
        add("fluid_condenser", Items.WATER_BUCKET, new ItemStack(Items.ICE), 150);
        add("fluid_condenser", Items.LAVA_BUCKET, new ItemStack(Items.OBSIDIAN), 200);
        add("fluid_condenser", Items.SNOWBALL, new ItemStack(Items.ICE), 40);

        // Кондиционер (охлаждение)
        add("air_conditioner", Items.ICE, new ItemStack(Items.PACKED_ICE), 100);
        add("air_conditioner", Items.PACKED_ICE, new ItemStack(Items.BLUE_ICE), 150);

        // Котёл (новый)
        add("boiler", Items.WATER_BUCKET, new ItemStack(Items.BUCKET), 100);
        add("boiler", Items.COAL, new ItemStack(Items.REDSTONE), 80);

        // Сплавщик (новый)
        add("alloy_smelter", Items.IRON_INGOT, new ItemStack(ModItems.IRON_PLASTINA), 120);
        add("alloy_smelter", Items.COPPER_INGOT, new ItemStack(ModItems.COPPER_PLASTINA), 100);
        add("alloy_smelter", ModItems.IRON_DUST, new ItemStack(Items.IRON_INGOT), 80);
        add("alloy_smelter", ModItems.COPPER_DUST, new ItemStack(Items.COPPER_INGOT), 80);
        add("alloy_smelter", ModItems.GOLDEN_DUST, new ItemStack(Items.GOLD_INGOT), 80);
    }

    // Добавляет рецепт в общий список.
    private static void add(String machine, Item input, ItemStack output, int time) {
        ALL.add(new Recipe(machine, input, output, time));
    }

    // Ищет рецепт станции по предмету на входе.
    public static Optional<Recipe> find(String machineId, ItemStack input) {
        if (input.isEmpty()) return Optional.empty();
        for (Recipe r : ALL) {
            if (r.machineId().equals(machineId) && input.is(r.input())) {
                return Optional.of(r);
            }
        }
        return Optional.empty();
    }

    // Копия списка всех рецептов (для GUI и JEI).
    public static List<Recipe> all() {
        return List.copyOf(ALL);
    }

    // Рецепты только одной станции.
    public static List<Recipe> forMachine(String machineId) {
        List<Recipe> list = new ArrayList<>();
        for (Recipe r : ALL) {
            if (r.machineId().equals(machineId)) list.add(r);
        }
        return list;
    }

    private MachineRecipes() {}
}

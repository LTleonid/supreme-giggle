package LT.hotmod.registry;

import LT.hotmod.HotmodIds;
import LT.hotmod.block.FacingMachineBlock;
import LT.hotmod.block.HeavyWorkbenchBlock;
import LT.hotmod.block.HiddenPartBlock;
import LT.hotmod.block.IronScrewBlock;
import LT.hotmod.block.MachineBlock;
import LT.hotmod.block.MachineCoreBlock;
import LT.hotmod.block.PipeBlock;
import LT.hotmod.block.ItemPipeBlock;
import LT.hotmod.block.StorageBlock;
import LT.hotmod.block.WireBlock;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;

import java.util.function.Function;

public final class ModBlocks {
    // Простые блоки: корпуса и порты — «кирпичики» многоблочных машин.
    public static final Block COPPER_CASING = register("copper_casing", Block::new);
    public static final Block IRON_CASING = register("iron_casing", Block::new);
    public static final Block ENERGY_PORT = register("energy_port", Block::new);
    public static final Block FLUID_PORT = register("fluid_port", Block::new);
    public static final Block ITEM_PORT = register("item_port", Block::new);
    // Ядро машины (якорь структуры), трубы, провода, верстак, хранилище и винт турбины.
    public static final Block MACHINE_CORE = register("machine_core", MachineCoreBlock::new);
    public static final Block PIPE = register("pipe", PipeBlock::new);
    public static final Block ITEM_PIPE = register("item_pipe", ItemPipeBlock::new);
    public static final Block WIRE = register("wire", WireBlock::new);
    public static final Block HEAVY_WORKBENCH = register("heavy_workbench", HeavyWorkbenchBlock::new);
    public static final Block STORAGE = register("storage", StorageBlock::new);
    public static final Block IRON_SCREW = register("iron_screw", IronScrewBlock::new);

    // Технические станции с GUI и рецептами (дробилка, конденсатор, кондиционер, генератор, котёл, плавильня).
    public static final Block CRUSHER = registerMachine("crusher");
    public static final Block FLUID_CONDENSER = registerMachine("fluid_condenser");
    public static final Block AIR_CONDITIONER = registerMachine("air_conditioner");
    public static final Block STEAM_GENERATOR_LV1 = registerMachine("steam_generator_lv1");
    public static final Block SOLAR_PANEL = register("solar_panel", FacingMachineBlock::new);
    public static final Block BOILER = registerMachine("boiler");
    public static final Block ALLOY_SMELTER = registerMachine("alloy_smelter");

    // Невидимая часть собранной машины (предмета у неё нет).
    public static final Block HIDDEN_PART = registerHidden();

    // Регистрирует скрытый блок только как блок — без предмета, в инвентаре его быть не должно.
    private static Block registerHidden() {
        Identifier id = HotmodIds.id("hidden_part");
        ResourceKey<Block> key = ResourceKey.create(Registries.BLOCK, id);
        return Registry.register(BuiltInRegistries.BLOCK, key,
                new HiddenPartBlock(BlockBehaviour.Properties.of().strength(3.0F, 6.0F).setId(key)));
    }

    private ModBlocks() {}

    // Регистрирует станцию: общий класс MachineBlock.AsEntity, различаются по имени (id).
    private static Block registerMachine(String name) {
        return register(name, p -> new MachineBlock.AsEntity(p, name));
    }

    // Общая регистрация: свойства блока (прочность, звук металла, id), сам блок и его предмет (BlockItem).
    private static Block register(String name, Function<BlockBehaviour.Properties, Block> factory) {
        Identifier id = HotmodIds.id(name);
        ResourceKey<Block> blockKey = ResourceKey.create(Registries.BLOCK, id);
        ResourceKey<Item> itemKey = ResourceKey.create(Registries.ITEM, id);

        BlockBehaviour.Properties props = BlockBehaviour.Properties.of()
                .strength(3.0F, 6.0F)
                .sound(SoundType.METAL)
                .setId(blockKey);
        // Для блоков со сложной формой выключаем «загораживание» соседних граней (noOcclusion).
        if (name.equals("pipe") || name.equals("wire") || name.equals("solar_panel")
                || name.equals("crusher") || name.equals("steam_generator_lv1")
                || name.equals("fluid_condenser") || name.equals("air_conditioner")
                || name.equals("heavy_workbench") || name.equals("machine_core")
                || name.equals("boiler") || name.equals("alloy_smelter") || name.equals("iron_screw")) {
            props = props.noOcclusion();
        }
        Block block = factory.apply(props);
        Registry.register(BuiltInRegistries.BLOCK, blockKey, block);
        BlockItem item = new BlockItem(block, new Item.Properties().useBlockDescriptionPrefix().setId(itemKey));
        Registry.register(BuiltInRegistries.ITEM, itemKey, item);
        return block;
    }

    // Пустой метод: вызов нужен, чтобы загрузить класс и выполнить регистрацию статических полей.
    public static void init() {}
}

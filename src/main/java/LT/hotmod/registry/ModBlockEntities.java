package LT.hotmod.registry;

import LT.hotmod.HotmodIds;
import LT.hotmod.block.MachineBlockEntity;
import LT.hotmod.block.MachineCoreBlockEntity;
import LT.hotmod.block.SolarPanelBlockEntity;
import LT.hotmod.block.StorageBlockEntity;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.entity.BlockEntityType;

public final class ModBlockEntities {
    // Тип блок-сущности ядра многоблочной машины (хранит состояние сборки).
    public static final BlockEntityType<MachineCoreBlockEntity> MACHINE_CORE =
            Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, HotmodIds.id("machine_core"),
                    FabricBlockEntityTypeBuilder.create(MachineCoreBlockEntity::new, ModBlocks.MACHINE_CORE).build());

    // Один тип на все станции; конкретный id берётся из блока (machineId).
    public static final BlockEntityType<MachineBlockEntity> MACHINE =
            Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, HotmodIds.id("machine"),
                    FabricBlockEntityTypeBuilder.create(
                            (pos, state) -> {
                                String id = "machine";
                                if (state.getBlock() instanceof LT.hotmod.block.MachineBlock mb) {
                                    id = mb.machineId();
                                }
                                return new MachineBlockEntity(pos, state, id);
                            },
                            ModBlocks.CRUSHER,
                            ModBlocks.STEAM_GENERATOR_LV1,
                            ModBlocks.FLUID_CONDENSER,
                            ModBlocks.AIR_CONDITIONER,
                            ModBlocks.BOILER,
                            ModBlocks.ALLOY_SMELTER
                    ).build());

    // Солнечная панель (пока заглушка).
    public static final BlockEntityType<SolarPanelBlockEntity> SOLAR_PANEL =
            Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, HotmodIds.id("solar_panel"),
                    FabricBlockEntityTypeBuilder.create(SolarPanelBlockEntity::new, ModBlocks.SOLAR_PANEL).build());

    // Хранилище на 27 слотов.
    public static final BlockEntityType<StorageBlockEntity> STORAGE =
            Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, HotmodIds.id("storage"),
                    FabricBlockEntityTypeBuilder.create(StorageBlockEntity::new, ModBlocks.STORAGE).build());

    private ModBlockEntities() {}
    // Пустой метод: нужен только для загрузки класса и регистрации.
    public static void init() {}
}

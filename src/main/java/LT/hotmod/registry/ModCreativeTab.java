package LT.hotmod.registry;

import LT.hotmod.HotmodIds;
import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;

public final class ModCreativeTab {
    // Идентификатор вкладки креатива.
    public static final ResourceKey<CreativeModeTab> KEY =
            ResourceKey.create(Registries.CREATIVE_MODE_TAB, HotmodIds.id("main"));

    // Вкладка: название из lang (creativeTab.hotmod), иконка — ядро машины, дальше список содержимого.
    public static final CreativeModeTab TAB = Registry.register(
            BuiltInRegistries.CREATIVE_MODE_TAB, KEY,
            FabricCreativeModeTab.builder()
                    .title(Component.translatable("creativeTab.hotmod"))
                    .icon(() -> new ItemStack(ModBlocks.MACHINE_CORE))
                    .displayItems((params, output) -> {
                        // Предметы: инструмент, чертёж, материалы.
                        output.accept(ModItems.HAMMER);
                        output.accept(ModItems.BLUEPRINT);
                        output.accept(ModItems.BAK_KRIOGENKI);
                        output.accept(ModItems.COPPER_DUST);
                        output.accept(ModItems.COPPER_PLASTINA);
                        output.accept(ModItems.COPPER_PROVOLKA);
                        output.accept(ModItems.COPPER_SHESTERNYA);
                        output.accept(ModItems.DIAMOND_DUST);
                        output.accept(ModItems.GOLDEN_DUST);
                        output.accept(ModItems.IRON_DUST);
                        output.accept(ModItems.IRON_PALKA);
                        output.accept(ModItems.IRON_PLASTINA);
                        output.accept(ModItems.IRON_SHESTERNYA);
                        output.accept(ModItems.LUPIS_DUST);
                        output.accept(ModItems.MOTORCHIK);

                        // Блоки. Примечание: item_pipe, storage и iron_screw в вкладку пока не добавлены.
                        output.accept(ModBlocks.COPPER_CASING);
                        output.accept(ModBlocks.IRON_CASING);
                        output.accept(ModBlocks.ENERGY_PORT);
                        output.accept(ModBlocks.FLUID_PORT);
                        output.accept(ModBlocks.ITEM_PORT);
                        output.accept(ModBlocks.MACHINE_CORE);
                        output.accept(ModBlocks.PIPE);
                        output.accept(ModBlocks.WIRE);
                        output.accept(ModBlocks.HEAVY_WORKBENCH);
                        output.accept(ModBlocks.CRUSHER);
                        output.accept(ModBlocks.FLUID_CONDENSER);
                        output.accept(ModBlocks.AIR_CONDITIONER);
                        output.accept(ModBlocks.STEAM_GENERATOR_LV1);
                        output.accept(ModBlocks.SOLAR_PANEL);
                        output.accept(ModBlocks.BOILER);
                        output.accept(ModBlocks.ALLOY_SMELTER);
                    })
                    .build());

    private ModCreativeTab() {}
    // Пустой метод: нужен только для загрузки класса и регистрации.
    public static void init() {}
}

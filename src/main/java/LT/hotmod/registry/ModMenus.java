package LT.hotmod.registry;

import LT.hotmod.HotmodIds;
import LT.hotmod.machine.HeavyWorkbenchMenu;
import LT.hotmod.machine.MachineMenu;
import LT.hotmod.machine.MultiblockMenu;
import LT.hotmod.machine.StorageMenu;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;

public final class ModMenus {
    // Типы меню (GUI). Фабрика (Класс::new) создаёт клиентскую копию меню, когда сервер открывает GUI игроку.
    public static final MenuType<MachineMenu> MACHINE = Registry.register(
            BuiltInRegistries.MENU,
            HotmodIds.id("machine"),
            new MenuType<>(MachineMenu::new, FeatureFlags.VANILLA_SET)
    );

    // GUI собранной многоблочной машины.
    public static final MenuType<MultiblockMenu> MULTIBLOCK = Registry.register(
            BuiltInRegistries.MENU,
            HotmodIds.id("multiblock"),
            new MenuType<>(MultiblockMenu::new, FeatureFlags.VANILLA_SET)
    );

    // GUI «тяжёлого» верстака.
    public static final MenuType<HeavyWorkbenchMenu> HEAVY_WORKBENCH = Registry.register(
            BuiltInRegistries.MENU,
            HotmodIds.id("heavy_workbench"),
            new MenuType<>(HeavyWorkbenchMenu::new, FeatureFlags.VANILLA_SET)
    );

    // GUI хранилища.
    public static final MenuType<StorageMenu> STORAGE = Registry.register(
            BuiltInRegistries.MENU,
            HotmodIds.id("storage"),
            new MenuType<>(StorageMenu::new, FeatureFlags.VANILLA_SET)
    );

    private ModMenus() {}
    // Пустой метод: нужен только для загрузки класса и регистрации.
    public static void init() {}
}

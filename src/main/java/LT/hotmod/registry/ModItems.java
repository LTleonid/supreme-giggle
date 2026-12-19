package LT.hotmod.registry;

import LT.hotmod.HotmodIds;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;

public final class ModItems {
    // Ключ реестра для молота (в 26.x id нужно задавать в свойствах предмета через setId).
    private static final ResourceKey<Item> HAMMER_KEY = ResourceKey.create(Registries.ITEM, HotmodIds.id("hammer"));

    /** Молот: ПКМ по собранной структуре превращает её в готовую машину. */
    public static final Item HAMMER = Registry.register(
            BuiltInRegistries.ITEM, HAMMER_KEY,
            new Item(new Item.Properties().setId(HAMMER_KEY).stacksTo(1)));

    // Регистрирует простой предмет без особых свойств.
    private static Item register(String name) {
        ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, HotmodIds.id(name));
        return Registry.register(BuiltInRegistries.ITEM, key, new Item(new Item.Properties().setId(key)));
    }

    // Чертёж: ПКМ открывает экран слоёв и режим проекции структуры (см. HotmodClient).
    public static final Item BLUEPRINT = register("blueprint");

    // Материалы и детали: бак криогенки, пыли, пластины, проволока, шестерни, палка, моторчик.
    public static final Item BAK_KRIOGENKI = register("bak_kriogenki");
    public static final Item COPPER_DUST = register("copper_dust");
    public static final Item COPPER_PLASTINA = register("copper_plastina");
    public static final Item COPPER_PROVOLKA = register("copper_provolka");
    public static final Item COPPER_SHESTERNYA = register("copper_shesternya");
    public static final Item DIAMOND_DUST = register("diamond_dust");
    public static final Item GOLDEN_DUST = register("golden_dust");
    public static final Item IRON_DUST = register("iron_dust");
    public static final Item IRON_PALKA = register("iron_palka");
    public static final Item IRON_PLASTINA = register("iron_plastina");
    public static final Item IRON_SHESTERNYA = register("iron_shesternya");
    public static final Item LUPIS_DUST = register("lupis_dust");
    public static final Item MOTORCHIK = register("motorchik");

    private ModItems() {
    }

    // Пустой метод: нужен только для загрузки класса и регистрации.
    public static void init() {
    }
}

package LT.hotmod.registry;

import LT.hotmod.multiblock.HammerHandler;

/** Единая точка регистрации нового контента. Вызывается из Hotmod.onInitialize(). */
public final class ModContent {
    private ModContent() {
    }

    public static void init() {
        // Порядок важен: сначала блоки, затем предметы, потом блок-сущности (они ссылаются на блоки).
        ModBlocks.init();
        ModItems.init();
        ModBlockEntities.init();
        ModMenus.init();
        ModCreativeTab.init();
        // Подписка на ПКМ молотком (сборка многоблочных машин).
        HammerHandler.init();
    }
}

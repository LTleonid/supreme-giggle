package LT.hotmod;

import LT.hotmod.registry.ModContent;
import LT.hotmod.worldgen.MultiblockWorldgen;
import net.fabricmc.api.ModInitializer;

// Главная точка входа мода (Fabric), общая для клиента и сервера.
// Fabric вызывает onInitialize() один раз при старте игры (указано в fabric.mod.json → "main").
public class Hotmod implements ModInitializer {

    @Override
    public void onInitialize() {
        // Регистрируем все блоки, предметы, блок-сущности, меню, вкладку креатива и обработчик молотка.
        ModContent.init();
        // Подключаем генерацию руин (структуры из data/hotmod/structure/*.nbt) в новых чанках.
        MultiblockWorldgen.init();
        // Событие ДО разрушения блока. Если ломают часть собранной машины — разбираем всю машину,
        // чтобы не остались невидимые блоки. Возврат true = ломать разрешено.
        net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents.BEFORE.register((level, player, pos, state, entity) -> {
            // Ломают само ядро (якорь): просто разбираем структуру.
            if (entity instanceof LT.hotmod.block.MachineCoreBlockEntity core && core.isFormed()) {
                core.unform();
            } else if (state.is(LT.hotmod.registry.ModBlocks.HIDDEN_PART)) {
                // Find the owning anchor using the same rotated offsets as formation.
                for (var structure : LT.hotmod.multiblock.Structures.ALL) {
                    for (int turns = 0; turns < 4; turns++) {
                        for (var cell : structure.cells()) {
                            var r = LT.hotmod.multiblock.MultiblockStructure.rotate(cell.dx(), cell.dz(), turns);
                            var anchor = pos.offset(-r[0], -cell.dy(), -r[1]);
                            if (!level.hasChunkAt(anchor)) continue;
                            if (level.getBlockEntity(anchor) instanceof LT.hotmod.block.MachineCoreBlockEntity core
                                    && core.isFormed() && core.getTurns() == turns && core.getStructureId().equals(structure.id())) {
                                core.unform();
                                return true;
                            }
                        }
                    }
                }
            }
            return true;
        });
    }
}

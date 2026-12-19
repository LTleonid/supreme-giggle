package LT.hotmod.multiblock;

import LT.hotmod.block.MachineCoreBlockEntity;
import LT.hotmod.registry.ModItems;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;

import java.util.Optional;

/** ПКМ молотком по собранной из блоков конструкции — включает наложение модели. */
public final class HammerHandler {
    private HammerHandler() {
    }

    // Подписываемся на «использовать предмет на блоке» (ПКМ).
    public static void init() {
        UseBlockCallback.EVENT.register((player, level, hand, hit) -> {
            // Реагируем только на основную руку и не на наблюдателей.
            if (hand != InteractionHand.MAIN_HAND || player.isSpectator()) {
                return InteractionResult.PASS;
            }
            // Работаем только когда в руке молот.
            if (!player.getItemInHand(hand).is(ModItems.HAMMER)) {
                return InteractionResult.PASS;
            }

            var pos = hit.getBlockPos();
            // Проверяем только на сервере: клиент может иметь неполное состояние чанков.
            if (level.isClientSide()) {
                return InteractionResult.SUCCESS;
            }
            // Ищем собранную по схеме структуру вокруг кликнутого блока (на сервере).
            Optional<StructureMatch> match = Structures.find(level, pos);
            if (match.isEmpty()) {
                // Кликнули по блоку мода, но структура не найдена: сообщаем «собрано неверно» и подсказку, чего не хватает.
                if (Structures.isModStructureBlock(level.getBlockState(pos))) {
                    if (!level.isClientSide()) {
                        player.sendSystemMessage(Component.translatable("message.hotmod.not_formed"));
                        player.sendSystemMessage(Component.literal(Structures.diagnose(level, pos)));
                    }
                    return InteractionResult.SUCCESS;
                }
                return InteractionResult.PASS;
            }

            if (!level.isClientSide()) {
                // Структура найдена: просим ядро собраться — оно скроет блоки и включит наложенную модель.
                StructureMatch m = match.get();
                if (level.getBlockEntity(m.anchor()) instanceof MachineCoreBlockEntity core) {
                    core.form(m.structure(), m.turns());
                    player.sendSystemMessage(Component.translatable("message.hotmod.formed",
                            Component.translatable("multiblock.hotmod." + m.structure().id())));
                }
            }
            return InteractionResult.SUCCESS;
        });
    }
}

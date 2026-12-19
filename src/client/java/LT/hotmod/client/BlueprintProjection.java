package LT.hotmod.client;

import LT.hotmod.multiblock.*;
import LT.hotmod.registry.ModBlocks;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.gizmos.GizmoStyle;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.AABB;

/** Client-only preview; never places or changes blocks. */
public final class BlueprintProjection {
    // Состояние проекции: выбранная структура, поворот, позиция якоря и мир (чтобы сбросить при его смене).
    private static MultiblockStructure selected;
    private static int turns;
    private static BlockPos anchor;
    private static Object world;
    private BlueprintProjection() {}

    // «Вооружить» проекцию: запоминаем структуру и поворот и ждём клика по блоку, куда её поставить.
    public static void arm(MultiblockStructure structure, int rotation) {
        selected = structure;
        turns = rotation & 3;
        anchor = null;
        world = Minecraft.getInstance().level;
    }
    // pending — выбрано, но место ещё не указано; active — место указано, проекция рисуется.
    public static boolean pending() { return selected != null && anchor == null; }
    public static boolean active() { return selected != null && anchor != null; }
    // Фиксирует позицию якоря проекции.
    public static void place(BlockPos pos) { anchor = pos.immutable(); }
    // Убирает проекцию.
    public static void clear() { selected = null; anchor = null; world = null; }

    // Какой блок нужен для символа схемы (по нему подсвечиваем верно и неверно стоящие блоки).
    private static Block blockForSymbol(char symbol) {
        return switch (symbol) {
            case 'c' -> ModBlocks.COPPER_CASING;
            case 'i' -> ModBlocks.IRON_CASING;
            case 'e' -> ModBlocks.ENERGY_PORT;
            case 'f' -> ModBlocks.FLUID_PORT;
            case 'p' -> ModBlocks.ITEM_PORT;
            case 'm' -> ModBlocks.MACHINE_CORE;
            case 'n' -> Blocks.PISTON;
            case 'g' -> Blocks.GLASS;
            case 'b' -> Blocks.BLUE_ICE;
            default -> Blocks.STONE;
        };
    }

    /** Compatibility overload for older local mixin sources. */
    public static void render(Minecraft ignored) { render(); }

    // Рисует проекцию каждый кадр. Сбрасывается, если сменился мир или чертёж не в руках.
    // Для каждой клетки рисует каркас: зелёный — стоит правильный блок, цветной — блок ещё нужно поставить.
    public static void render() {
        Minecraft mc = Minecraft.getInstance();
        if (selected == null) return;
        if (mc.level == null || mc.level != world || mc.player == null
                || (!mc.player.getMainHandItem().is(LT.hotmod.registry.ModItems.BLUEPRINT)
                && !mc.player.getOffhandItem().is(LT.hotmod.registry.ModItems.BLUEPRINT))) {
            clear();
            return;
        }
        if (anchor == null) return;

        for (var cell : selected.cells()) {
            BlockPos pos = selected.worldPos(anchor, cell, turns);
            Block required = blockForSymbol(cell.symbol());
            boolean correct = mc.level.getBlockState(pos).is(required);

            // Цвет подсветки по типу блока.
            int color = switch (cell.symbol()) {
                case 'c' -> 0xFFE59B63;
                case 'i' -> 0xFFB8C3D0;
                case 'e' -> 0xFFFFD34D;
                case 'f' -> 0xFF50B9FF;
                case 'p' -> 0xFF71D98A;
                case 'm' -> 0xFFB17CFF;
                case 'n' -> 0xFFECBA70;
                case 'g' -> 0xFF9CE8F4;
                case 'b' -> 0xFF77A6FF;
                default -> 0xFFFFFFFF;
            };

            // Правильные клетки — зелёный контур и слабая заливка; неправильные — цвет блока.
            int outline = correct ? 0xFF00FF66 : color;
            int fill = correct
                    ? ((color & 0xFFFFFF) | 0x28000000)
                    : ((color & 0xFFFFFF) | 0x55000000);

            // Рисуем рамку (gizmo) вокруг клетки.
            Gizmos.cuboid(new AABB(pos).inflate(correct ? -0.01 : -0.003),
                    GizmoStyle.strokeAndFill(outline, correct ? 2.0F : 1.5F, fill));
        }
    }
}

package LT.hotmod.machine;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

import java.util.Iterator;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** Активные охлаждающие купола: позиция источника → радиус. */
public final class CoolingDomes {
    // Купола: позиция источника → радиус. ConcurrentHashMap — безопасно при доступе из разных потоков.
    private static final Map<BlockPos, Integer> DOMES = new ConcurrentHashMap<>();

    private CoolingDomes() {}

    // Регистрирует или обновляет купол.
    public static void set(BlockPos pos, int radius) {
        DOMES.put(pos.immutable(), radius);
    }

    // Убирает купол.
    public static void remove(BlockPos pos) {
        DOMES.remove(pos);
    }

    // Очищает все купола (например, при смене мира).
    public static void clearLevel() {
        DOMES.clear();
    }

    /** true если блок внутри хотя бы одного купола. */
    public static boolean isCooled(BlockPos pos) {
        for (Map.Entry<BlockPos, Integer> e : DOMES.entrySet()) {
            if (e.getKey().closerThan(pos, e.getValue() + 0.5)) {
                return true;
            }
        }
        return false;
    }

    // Все активные купола.
    public static Map<BlockPos, Integer> all() {
        return DOMES;
    }

    /** Множитель скорости: 1.0 в куполе, 0.3 снаружи. */
    public static float speedFactor(BlockPos pos) {
        return isCooled(pos) ? 1.0f : 0.3f;
    }
}

package LT.hotmod.worldgen;

import LT.hotmod.HotmodIds;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerChunkEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;

import java.util.ArrayDeque;
import java.util.Iterator;
import java.util.List;
import java.util.Optional;

/**
 * Генерация структур из data/hotmod/structure/*.nbt (Minecraft 26.3).
 *
 * ВАЖНО: в событии CHUNK_LOAD ничего тяжёлого не делаем — только ставим структуру в очередь.
 * Саму постановку выполняем в конце серверного тика, и только когда все чанки под структурой
 * уже загружены. Иначе placeInWorld запрашивает соседние чанки изнутри загрузки чанка,
 * и мир зависает на "Подготовка зоны появления" (мир не создаётся).
 */
public final class MultiblockWorldgen {
    // Имена .nbt-структур из data/hotmod/structure/ (без расширения).
    private static final List<String> STRUCTURES = List.of(
            "desert_house", "base", "bunker", "industrial_mine"
    );
    private static final int MAX_TRIES = 600; // ~30 секунд ожидания соседних чанков

    // Элемент очереди: в каком мире, где и какую структуру поставить; tries[0] — сколько раз уже ждали соседние чанки.
    private record Pending(ServerLevel level, BlockPos surface, String name, long seed, int[] tries) {}

    private static final ArrayDeque<Pending> QUEUE = new ArrayDeque<>();

    private MultiblockWorldgen() {}

    // Подписываемся на загрузку чанков и на конец каждого тика сервера.
    public static void init() {
        ServerChunkEvents.CHUNK_LOAD.register(MultiblockWorldgen::onChunkLoad);
        ServerTickEvents.END_SERVER_TICK.register(server -> processQueue());
    }

    // Загрузка чанка: берём только новые чанки Верхнего мира; с шансом 1/64 ставим структуру в очередь.
    // Тяжёлую работу здесь не делаем — иначе мир зависает при создании.
    private static void onChunkLoad(ServerLevel level, LevelChunk chunk, boolean newlyGenerated) {
        if (!newlyGenerated) return;
        if (level.dimension() != ServerLevel.OVERWORLD) return;

        int cx = chunk.getPos().x();
        int cz = chunk.getPos().z();
        long seed = level.getSeed() ^ (cx * 341873128712L) ^ (cz * 132897987541L);
        RandomSource random = RandomSource.create(seed);

        if (random.nextInt(64) != 0) return;

        String name = STRUCTURES.get(random.nextInt(STRUCTURES.size()));
        BlockPos at = new BlockPos(cx * 16 + 8, 0, cz * 16 + 8);
        synchronized (QUEUE) {
            QUEUE.add(new Pending(level, at, name, seed, new int[]{0}));
        }
    }

    // Каждый тик пробуем поставить ожидающие структуры (не больше одной за тик, чтобы не лагало).
    private static void processQueue() {
        synchronized (QUEUE) {
            if (QUEUE.isEmpty()) return;
            // не больше одной структуры за тик, чтобы не фризить сервер
            Iterator<Pending> it = QUEUE.iterator();
            while (it.hasNext()) {
                Pending p = it.next();
                Result r = tryPlace(p);
                if (r == Result.WAIT && ++p.tries()[0] < MAX_TRIES) continue;
                it.remove();
                if (r == Result.PLACED) return;
            }
        }
    }

    // PLACED — поставлена; WAIT — ждём загрузки соседних чанков; DROP — отказались.
    private enum Result { PLACED, WAIT, DROP }

    // Постановка: берём шаблон, считаем поворот и позицию, проверяем что все чанки под структурой загружены
    // и поверхность подходит (не воздух и не жидкость), затем ставим.
    private static Result tryPlace(Pending p) {
        ServerLevel level = p.level();
        if (!level.hasChunkAt(p.surface())) return Result.WAIT;

        StructureTemplateManager manager = resolveStructureManager(level);
        if (manager == null) return Result.DROP;
        Optional<StructureTemplate> opt = manager.get(HotmodIds.id(p.name()));
        if (opt.isEmpty()) return Result.DROP;
        StructureTemplate template = opt.get();

        RandomSource random = RandomSource.create(p.seed());
        // Повторяем те же вызовы генератора, что в onChunkLoad, чтобы получить тот же выбор структуры и тот же поворот.
        random.nextInt(64);
        random.nextInt(STRUCTURES.size());
        Rotation rotation = Rotation.getRandom(random);
        Vec3i size = template.getSize(rotation);

        int x = p.surface().getX();
        int z = p.surface().getZ();
        int y = level.getHeight(Heightmap.Types.WORLD_SURFACE_WG, x, z);
        BlockPos surface = new BlockPos(x, y, z);

        BlockPos placePos = surface.offset(-size.getX() / 2, 0, -size.getZ() / 2);
        // Бункер и шахта заглубляются в землю.
        if (p.name().equals("bunker") || p.name().equals("industrial_mine")) {
            placePos = placePos.below(Math.min(8, Math.max(1, size.getY() / 3)));
        }

        // все чанки под структурой должны быть уже загружены
        for (int cx = placePos.getX() >> 4; cx <= (placePos.getX() + size.getX()) >> 4; cx++) {
            for (int cz = placePos.getZ() >> 4; cz <= (placePos.getZ() + size.getZ()) >> 4; cz++) {
                if (!level.hasChunkAt(new BlockPos(cx * 16, 0, cz * 16))) return Result.WAIT;
            }
        }

        var ground = level.getBlockState(surface.below());
        if (ground.isAir() || !ground.getFluidState().isEmpty()) return Result.DROP;
        if (!level.getBlockState(surface).getFluidState().isEmpty()) return Result.DROP;

        StructurePlaceSettings settings = new StructurePlaceSettings()
                .setRotation(rotation)
                .setIgnoreEntities(true);
        template.placeInWorld(level, placePos, placePos, settings, random, 2);
        return Result.PLACED;
    }

    // Достаёт менеджер шаблонов структур у сервера или мира через reflection (имя метода в 26.3 заранее неизвестно).
    private static StructureTemplateManager resolveStructureManager(ServerLevel level) {
        // В 26.3 имя метода может отличаться — ищем через reflection
        Object server = level.getServer();
        for (String methodName : new String[]{"getStructureManager", "getStructureTemplateManager", "structureManager"}) {
            try {
                var m = server.getClass().getMethod(methodName);
                Object result = m.invoke(server);
                if (result instanceof StructureTemplateManager stm) return stm;
            } catch (ReflectiveOperationException ignored) {}
            try {
                var m = level.getClass().getMethod(methodName);
                Object result = m.invoke(level);
                if (result instanceof StructureTemplateManager stm) return stm;
            } catch (ReflectiveOperationException ignored) {}
        }
        return null;
    }
}

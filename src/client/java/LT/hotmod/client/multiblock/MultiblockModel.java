package LT.hotmod.client.multiblock;

import LT.hotmod.HotmodIds;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

/**
 * Модель наложения, «запечённая» из .bbmodel в готовые четырёхугольники
 * (assets/hotmod/multiblock/&lt;id&gt;.json). Координаты в пикселях модели: 16 пикселей = 1 блок,
 * начало координат — центр основания структуры.
 *
 * <p>Каждый квад: 4 вершины по (x, y, z, u, v) и нормаль (nx, ny, nz) = 23 числа.
 */
public final class MultiblockModel {
    // Кэш загруженных моделей по id и размер записи одного квада (4 вершины × 5 чисел + нормаль 3 = 23).
    private static final Map<String, MultiblockModel> CACHE = new HashMap<>();
    private static final int STRIDE = 23;

    // Текстура модели и массив квадов.
    private final Identifier texture;
    private final float[][] quads;

    private MultiblockModel(Identifier texture, float[][] quads) {
        this.texture = texture;
        this.quads = quads;
    }

    // Возвращает модель по id, загружая её при первом обращении.
    public static synchronized MultiblockModel get(String id) {
        return CACHE.computeIfAbsent(id, MultiblockModel::load);
    }

    // Читает assets/hotmod/multiblock/<id>.json: имя текстуры и список квадов.
    private static MultiblockModel load(String id) {
        String path = "/assets/" + HotmodIds.MOD_ID + "/multiblock/" + id + ".json";
        try (InputStream in = MultiblockModel.class.getResourceAsStream(path)) {
            if (in == null) {
                throw new IllegalStateException("Не найдена модель " + path);
            }
            JsonObject root = JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonObject();
            Identifier texture = HotmodIds.id(root.get("tex").getAsString());
            JsonArray array = root.getAsJsonArray("quads");
            float[][] quads = new float[array.size()][];
            for (int i = 0; i < array.size(); i++) {
                JsonArray q = array.get(i).getAsJsonArray();
                float[] data = new float[STRIDE];
                for (int j = 0; j < STRIDE; j++) {
                    data[j] = q.get(j).getAsFloat();
                }
                quads[i] = data;
            }
            return new MultiblockModel(texture, quads);
        } catch (IOException e) {
            throw new IllegalStateException("Не удалось прочитать " + path, e);
        }
    }

    // Текстура модели.
    public Identifier texture() {
        return texture;
    }

    /** Отправляет все квады в буфер. Вершины переводятся из пикселей в блоки (деление на 16). */
    public void emit(PoseStack.Pose pose, VertexConsumer consumer, int light) {
        for (float[] q : quads) {
            float nx = q[20];
            float ny = q[21];
            float nz = q[22];
            for (int v = 0; v < 4; v++) {
                int o = v * 5;
                consumer.addVertex(pose, q[o] / 16.0F, q[o + 1] / 16.0F, q[o + 2] / 16.0F)
                        .setColor(255, 255, 255, 255)
                        .setUv(q[o + 3], q[o + 4])
                        .setOverlay(OverlayTexture.NO_OVERLAY)
                        .setLight(light)
                        .setNormal(pose, nx, ny, nz);
            }
        }
    }
}

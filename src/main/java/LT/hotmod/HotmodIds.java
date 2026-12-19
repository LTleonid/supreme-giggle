package LT.hotmod;

import net.minecraft.resources.Identifier;

/** Общие идентификаторы мода (новый файл, старый код не затронут). */
public final class HotmodIds {
    // Идентификатор мода (namespace). Совпадает с id в fabric.mod.json и с папками assets/hotmod, data/hotmod.
    public static final String MOD_ID = "hotmod";

    private HotmodIds() {
    }

    // Создаёт идентификатор вида "hotmod:<path>".
    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }
}

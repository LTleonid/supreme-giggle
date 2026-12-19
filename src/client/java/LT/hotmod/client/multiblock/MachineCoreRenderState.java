package LT.hotmod.client.multiblock;

import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;

// Данные для отрисовки: копия состояния блок-сущности (собрана ли, структура, поворот, смещение).
// Рендер в 26.x делится на два шага: extract (сбор данных) и submit (отрисовка).
public class MachineCoreRenderState extends BlockEntityRenderState {
    public boolean formed;
    public String structureId = "";
    public int turns;
    public int offsetX2;
    public int offsetY;
    public int offsetZ2;
}

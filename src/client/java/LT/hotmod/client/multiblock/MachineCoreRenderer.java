package LT.hotmod.client.multiblock;

import LT.hotmod.block.MachineCoreBlockEntity;
import LT.hotmod.multiblock.MultiblockStructure;
import LT.hotmod.multiblock.Structures;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.world.phys.Vec3;

/**
 * Рисует готовую модель машины поверх блоков структуры, когда она «собрана молотом».
 * Рендерер висит на блоке-якоре; модель повёрнута ровно так же, как найденная при сборке схема.
 */
public class MachineCoreRenderer implements BlockEntityRenderer<MachineCoreBlockEntity, MachineCoreRenderState> {
    public MachineCoreRenderer(BlockEntityRendererProvider.Context context) {
    }

    // Создаёт пустой объект состояния рендера.
    @Override
    public MachineCoreRenderState createRenderState() {
        return new MachineCoreRenderState();
    }

    // Шаг 1: копируем нужные данные из блок-сущности в состояние рендера.
    @Override
    public void extractRenderState(MachineCoreBlockEntity blockEntity, MachineCoreRenderState state, float tickProgress,
                                   Vec3 cameraPos, ModelFeatureRenderer.CrumblingOverlay crumblingOverlay) {
        BlockEntityRenderer.super.extractRenderState(blockEntity, state, tickProgress, cameraPos, crumblingOverlay);
        state.formed = blockEntity.isFormed();
        state.structureId = blockEntity.getStructureId();
        state.turns = blockEntity.getTurns();
        state.offsetX2 = blockEntity.getOffsetX2();
        state.offsetY = blockEntity.getOffsetY();
        state.offsetZ2 = blockEntity.getOffsetZ2();
    }

    // Шаг 2: если структура собрана — рисуем модель: сдвиг к центру основания, поворот и вывод четырёхугольников.
    @Override
    public void submit(MachineCoreRenderState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState cameraState) {
        if (!state.formed) {
            return;
        }
        MultiblockStructure structure = Structures.byId(state.structureId);
        if (structure == null) {
            return;
        }
        MultiblockModel model = MultiblockModel.get(structure.id());

        poseStack.pushPose();
        // Центр основания структуры относительно блока-якоря.
        poseStack.translate(state.offsetX2 / 2.0, state.offsetY, state.offsetZ2 / 2.0);
        // Поворот структуры в мире + доворот модели, чтобы её порты совпали со схемой. Положительный
        // угол вокруг Y — против часовой (вид сверху), а turns считаются по часовой, поэтому минус.
        int turns = (state.turns + structure.modelTurns()) & 3;
        if (turns != 0) {
            poseStack.rotateDegrees(Axis.YP, -90.0F * turns);
        }

        // Якорь стоит внутри структуры, там темно — рисуем полной яркостью.
        // (Чтобы модель темнела ночью, можно взять свет над структурой: LevelRenderer.getLightCoords.)
        int light = 0xF000F0; // полная яркость (раньше LightTexture.FULL_BRIGHT, в 26.x класс переименован)
        RenderType renderType = RenderTypes.entityCutout(model.texture());
        collector.submitCustomGeometry(poseStack, renderType, (pose, consumer) -> model.emit(pose, consumer, light));
        poseStack.popPose();
    }
}

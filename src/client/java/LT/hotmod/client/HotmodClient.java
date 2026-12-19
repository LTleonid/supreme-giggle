package LT.hotmod.client;

import LT.hotmod.client.multiblock.MachineCoreRenderer;
import LT.hotmod.registry.ModBlockEntities;
import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;

// Клиентская точка входа (fabric.mod.json → "client"): экраны, рендер и события чертежа.
public class HotmodClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        // ПКМ чертежом в воздухе открывает экран чертежа.
        net.fabricmc.fabric.api.event.player.UseItemCallback.EVENT.register((player, level, hand) -> {
            if (!player.getItemInHand(hand).is(LT.hotmod.registry.ModItems.BLUEPRINT)) {
                return net.minecraft.world.InteractionResult.PASS;
            }
            if (level.isClientSide()) {
                net.minecraft.client.Minecraft.getInstance().setScreenAndShow(new BlueprintScreen());
            }
            return net.minecraft.world.InteractionResult.SUCCESS;
        });
        // ПКМ чертежом по блоку, пока проекция ждёт места, ставит проекцию у кликнутой грани.
        net.fabricmc.fabric.api.event.player.UseBlockCallback.EVENT.register((player, level, hand, hit) -> {
            if (!level.isClientSide() || !player.getItemInHand(hand).is(LT.hotmod.registry.ModItems.BLUEPRINT) || !BlueprintProjection.pending()) {
                return net.minecraft.world.InteractionResult.PASS;
            }
            BlueprintProjection.place(hit.getBlockPos().relative(hit.getDirection()));
            return net.minecraft.world.InteractionResult.SUCCESS;
        });
        // Fabric 26.3 render hook. It runs immediately before the frame's gizmos
        // are collected, so blueprint preview gizmos are included in this frame.
        net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents.BEFORE_GIZMOS
                .register(context -> BlueprintProjection.render());

        // Подключаем рендер наложенной модели для ядра машины.
        BlockEntityRenderers.register(ModBlockEntities.MACHINE_CORE, MachineCoreRenderer::new);

        // Привязываем GUI-экраны к меню. Сейчас привязаны только станции и многоблочные машины
        // (для хранилища и тяжёлого верстака экраны пока не зарегистрированы).
        net.minecraft.client.gui.screens.MenuScreens.register(
                LT.hotmod.registry.ModMenus.MACHINE, MachineScreen::new);
        net.minecraft.client.gui.screens.MenuScreens.register(
                LT.hotmod.registry.ModMenus.MULTIBLOCK, MultiblockScreen::new);
    }
}

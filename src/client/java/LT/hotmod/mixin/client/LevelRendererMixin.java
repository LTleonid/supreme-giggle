package LT.hotmod.mixin.client;

import net.minecraft.client.renderer.LevelRenderer;
import org.spongepowered.asm.mixin.Mixin;

/**
 * Compatibility stub only. Blueprint rendering is registered through
 * Fabric LevelRenderEvents.BEFORE_GIZMOS in HotmodClient.
 */
@Mixin(LevelRenderer.class)
public abstract class LevelRendererMixin {
}

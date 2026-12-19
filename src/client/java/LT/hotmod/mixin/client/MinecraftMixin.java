package LT.hotmod.mixin.client;

import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;

/**
 * Compatibility stub only. Do not render from Minecraft's main render loop.
 * Blueprint rendering is registered through Fabric LevelRenderEvents.
 */
@Mixin(Minecraft.class)
public abstract class MinecraftMixin {
}

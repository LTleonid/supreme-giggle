package LT.hotmod.multiblock;

import net.minecraft.core.BlockPos;

/** Результат поиска: какая структура, где её якорь и как она повёрнута. */
public record StructureMatch(MultiblockStructure structure, BlockPos anchor, int turns) {
}

package LT.hotmod.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Железный винт (пропеллер) паровой турбины.
 * Занимает 1 блок позиции, но визуально и коллизией 3×3×1.
 */
public class IronScrewBlock extends Block {
    // 3x3x1 shape centered on the block (from -1 to +2 in X/Z relative to the placed block)
    private static final VoxelShape SHAPE = Block.box(-16, 0, -16, 32, 16, 32);

    public IronScrewBlock(Properties properties) {
        super(properties);
    }

    // Форма и коллизия 3×3×1 (выходят за границы одного блока).
    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    // Не загораживает свет и соседние грани.
    @Override
    protected VoxelShape getOcclusionShape(BlockState state) {
        return Shapes.empty();
    }

    // Пропускает солнечный свет вниз.
    @Override
    protected boolean propagatesSkylightDown(BlockState state) {
        return true;
    }
}

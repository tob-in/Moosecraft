package net.tobin.moosecraft.mixin;

import net.minecraft.block.AbstractBlock;
import net.minecraft.block.BlockState;
import net.minecraft.block.EntityShapeContext;
import net.minecraft.block.LeavesBlock;
import net.minecraft.block.ShapeContext;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.world.BlockView;
import net.tobin.moosecraft.entity.custom.MooseEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Mixin that removes collision of overhead leaves for moose.
 *
 * Leaves must be 2+ blocks above the moose's feet
 * and have two blocks underneath of non-collision blocks
 */
@Mixin(AbstractBlock.class)
public class MooseLeavesCollisionMixin {

    @Inject(method = "getCollisionShape", at = @At("HEAD"), cancellable = true)
    private void moosecraft$passThroughOverheadLeaves(BlockState state, BlockView world, BlockPos pos,
                                                       ShapeContext context, CallbackInfoReturnable<VoxelShape> cir) {
        if (state.getBlock() instanceof LeavesBlock
                && context instanceof EntityShapeContext entityContext
                && entityContext.getEntity() instanceof MooseEntity moose
                && moose.isOnGround()
                && pos.getY() >= moose.getBlockY() + 2
                && moosecraft$hasTwoNonCollidingBlocksBelow(world, pos, context)) {
            cir.setReturnValue(VoxelShapes.empty());
        }
    }

    private boolean moosecraft$hasTwoNonCollidingBlocksBelow(BlockView world, BlockPos pos, ShapeContext context) {
        BlockPos firstBelow = pos.down();
        BlockPos secondBelow = pos.down(2);
        return world.getBlockState(firstBelow).getCollisionShape(world, firstBelow, context).isEmpty()
                && world.getBlockState(secondBelow).getCollisionShape(world, secondBelow, context).isEmpty();
    }
}

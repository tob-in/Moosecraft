package net.tobin.moosecraft.mixin;

import net.minecraft.block.LeavesBlock;
import net.minecraft.entity.ai.pathing.LandPathNodeMaker;
import net.minecraft.entity.ai.pathing.NavigationType;
import net.minecraft.entity.ai.pathing.PathContext;
import net.minecraft.entity.ai.pathing.PathNodeType;
import net.minecraft.util.math.BlockPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Mixin that allows moose to pathfind through overhead leaves.
 */
@Mixin(LandPathNodeMaker.class)
public class MooseLeavesPathfindingMixin {

    @Inject(
            method = "getDefaultNodeType(Lnet/minecraft/entity/ai/pathing/PathContext;III)Lnet/minecraft/entity/ai/pathing/PathNodeType;",
            at = @At("RETURN"),
            cancellable = true
    )
    private void moosecraft$allowPathThroughOverheadLeaves(PathContext context, int x, int y, int z,
                                                            CallbackInfoReturnable<PathNodeType> cir) {
        BlockPos leavesPos = new BlockPos(x, y, z);
        if (y >= context.getEntityPos().getY() + 2
                && context.getBlockState(leavesPos).getBlock() instanceof LeavesBlock
                && moosecraft$isPathfindable(context, leavesPos.down())
                && moosecraft$isPathfindable(context, leavesPos.down(2))) {
            cir.setReturnValue(PathNodeType.WALKABLE);
        }
    }

    private boolean moosecraft$isPathfindable(PathContext context, BlockPos pos) {
        var state = context.getBlockState(pos);
        return state.isAir() || state.canPathfindThrough(NavigationType.LAND);
    }
}

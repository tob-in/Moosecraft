package net.tobin.moosecraft.mixin;

import net.minecraft.block.Blocks;
import net.minecraft.entity.ai.pathing.LandPathNodeMaker;
import net.minecraft.entity.ai.pathing.PathContext;
import net.minecraft.entity.ai.pathing.PathNodeType;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.util.math.BlockPos;
import net.tobin.moosecraft.util.ModTags;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Mixin that makes entities in the sweet_berry_bush_immune_entity_types tag
 * able to pathfind through sweet berry bushes
 */
@Mixin(LandPathNodeMaker.class)
public class SweetBerryBushPathfindingMixin {

    @Inject(
            method = "getNodeType(Lnet/minecraft/entity/ai/pathing/PathContext;IIILnet/minecraft/entity/mob/MobEntity;)Lnet/minecraft/entity/ai/pathing/PathNodeType;",
            at = @At("HEAD"),
            cancellable = true
    )
    private void moosecraft$allowTaggedEntitiesThroughBerryBushes(
            PathContext context, int x, int y, int z, MobEntity mob,
            CallbackInfoReturnable<PathNodeType> cir
    ) {
        if (mob.getType().isIn(ModTags.EntityTypes.SWEET_BERRY_BUSH_IMMUNE)
                && context.getBlockState(new BlockPos(x, y, z)).isOf(Blocks.SWEET_BERRY_BUSH)) {
            cir.setReturnValue(PathNodeType.WALKABLE);
        }
    }
}

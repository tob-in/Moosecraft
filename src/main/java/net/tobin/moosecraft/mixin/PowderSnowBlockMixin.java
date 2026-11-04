package net.tobin.moosecraft.mixin;

import net.minecraft.block.PowderSnowBlock;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.Vec3d;
import net.tobin.moosecraft.entity.custom.MooseEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Mixin that removes the movement penalty applied by powder snow for moose.
 */
@Mixin(PowderSnowBlock.class)
public class PowderSnowBlockMixin {

    @Redirect(
            method = "onEntityCollision",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/entity/Entity;slowMovement(Lnet/minecraft/block/BlockState;Lnet/minecraft/util/math/Vec3d;)V"
            )
    )

    private void moosecraft$preventMooseSlowdown(Entity entity, net.minecraft.block.BlockState state, Vec3d multiplier) {
        if (!(entity instanceof MooseEntity)) {
            entity.slowMovement(state, multiplier);
        }
    }
}

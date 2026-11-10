package net.tobin.moosecraft.mixin;

import net.minecraft.block.BlockState;
import net.minecraft.block.SweetBerryBushBlock;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.tobin.moosecraft.util.ModTags;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Mixin that makes entities in the sweet_berry_bush_immune_entity_types tag
 * immune to sweet berry bush damage
 */
@Mixin(SweetBerryBushBlock.class)
public class SweetBerryBushDamageMixin {

    @Inject(method = "onEntityCollision", at = @At("HEAD"), cancellable = true)
    private void moosecraft$makeTaggedEntitiesImmune(
            BlockState state, World world, BlockPos pos, Entity entity, CallbackInfo ci
    ) {
        if (entity.getType().isIn(ModTags.EntityTypes.SWEET_BERRY_BUSH_IMMUNE)) {
            ci.cancel();
        }
    }
}

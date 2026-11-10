package net.tobin.moosecraft.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.passive.WolfEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.tobin.moosecraft.entity.custom.MooseEntity;
import net.tobin.moosecraft.util.ModTags;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import java.util.function.Predicate;

/**
 * Mixin that makse wolves hunt moose and allows wolves to be tamed with any item in the wolf_tameable tag, rather than just bones.
 */
@Mixin(WolfEntity.class)
public class WolfEntityMixin {

    //wolves tamed with wolf_tameable tag
    @WrapOperation(
        method = "interactMob",
        at = @At(
                value = "INVOKE",
                target = "Lnet/minecraft/item/ItemStack;isOf(Lnet/minecraft/item/Item;)Z"
        )
)
    private boolean moosecraft$useTameableTag(ItemStack stack, Item item, Operation<Boolean> original) {
        if (item == Items.BONE) {
            return stack.isIn(ModTags.Items.WOLF_TAMEABLE);
        }
        return original.call(stack, item);
    }

    //wolves hunt moose
    @Shadow
    @Final
    @Mutable
    public static Predicate<LivingEntity> FOLLOW_TAMED_PREDICATE;

    @Inject(method = "<clinit>", at = @At("TAIL"))
    private static void moosecraft$addMooseToHuntingTargets(CallbackInfo ci) {
        FOLLOW_TAMED_PREDICATE = FOLLOW_TAMED_PREDICATE.or(
                entity -> entity instanceof MooseEntity
        );
    }
}